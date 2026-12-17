package cl.usach.inkflow.sistema;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.google.gson.JsonObject;
import com.microsoft.playwright.CDPSession;
import com.microsoft.playwright.Page;

import cl.usach.inkflow.dominio.Bloque;
import cl.usach.inkflow.dominio.Cliente;
import cl.usach.inkflow.dominio.Cotizacion;
import cl.usach.inkflow.dominio.EstadoTrabajo;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.TipoPrecio;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.ZonaCuerpo;
import cl.usach.inkflow.persistencia.BloqueRepositorio;
import cl.usach.inkflow.persistencia.TrabajoRepositorio;
import cl.usach.inkflow.persistencia.UsuarioRepositorio;
import cl.usach.inkflow.servicio.DatosPrueba;

/**
 * RNF05 · Tiempo de respuesta: la ficha del trabajo y las vistas semanales cargan en menos de 3 segundos en
 * un celular con 4G, con 15 trabajos activos por tatuador.
 * <p>
 * La red se limita desde el propio Chromium (protocolo DevTools) con el perfil "4G lento" que usa Lighthouse
 * para celulares: 150 ms de latencia, 1,6 Mbps de bajada y 750 kbps de subida, sin caché. Cada pantalla se
 * carga 5 veces y se toma el tiempo hasta el evento load (HTML, CSS e imágenes).
 */
class RendimientoSistemaTest extends PruebaDeSistema {

    static final int LIMITE_MS = 3000;
    static final int REPETICIONES = 5;
    static final int TRABAJOS_ACTIVOS = 15;

    @Autowired
    UsuarioRepositorio usuarios;

    @Autowired
    TrabajoRepositorio trabajos;

    @Autowired
    BloqueRepositorio bloques;

    @Test
    @DisplayName("CP-SIS-14 · Ficha y vistas semanales en menos de 3 s con red 4G y 15 trabajos por tatuador (RNF05)")
    void tiemposConRed4G() throws IOException {
        completarTrabajosActivos(JUAN_PABLO);
        completarTrabajosActivos(VALENTINA);

        Map<String, String> pantallas = new LinkedHashMap<>();
        pantallas.put("Ficha del trabajo (tatuador)", "/trabajos/" + ROSA);
        pantallas.put("Mi horario, semana (tatuador)", "/disponibilidad");
        pantallas.put("Lista de trabajos (tatuador)", "/trabajos");
        Map<String, String> deCliente = new LinkedHashMap<>();
        deCliente.put("Ficha del trabajo (cliente)", "/trabajos/" + MANGA);
        deCliente.put("Elegir hora, semana (cliente)", "/trabajos/" + MANGA + "/reservar");

        List<String> informe = new ArrayList<>(List.of("pantalla;red;mediana_ms;maximo_ms;limite_ms;cumple"));
        List<String> lentas = new ArrayList<>();
        medir(entrarComo(JUAN_PABLO), pantallas, informe, lentas);
        medir(entrarComo(CAMILA), deCliente, informe, lentas);

        Files.write(EVIDENCIA.resolve("rnf05_tiempos.csv"), informe);
        informe.forEach(System.out::println);
        assertThat(lentas).as("pantallas sobre %d ms con 4G", LIMITE_MS).isEmpty();
    }

    private void medir(Page p, Map<String, String> pantallas, List<String> informe, List<String> lentas) {
        CDPSession cdp = p.context().newCDPSession(p);
        cdp.send("Network.enable");
        JsonObject sinCache = new JsonObject();
        sinCache.addProperty("cacheDisabled", true);
        cdp.send("Network.setCacheDisabled", sinCache);

        for (var e : pantallas.entrySet()) {
            // Referencia sin límite de red, para mostrar que el límite de 4G realmente se aplicó.
            red(cdp, false);
            long[] local = tiempos(p, url(e.getValue()));
            red(cdp, true);
            long[] con4g = tiempos(p, url(e.getValue()));
            informe.add(fila(e.getKey(), "sin límite", local));
            informe.add(fila(e.getKey(), "4G lento", con4g));
            if (con4g[1] >= LIMITE_MS) {
                lentas.add(e.getKey() + ": " + con4g[1] + " ms");
            }
        }
        red(cdp, false);
    }

    private static void red(CDPSession cdp, boolean limitar) {
        JsonObject c = new JsonObject();
        c.addProperty("offline", false);
        c.addProperty("latency", limitar ? 150 : 0);
        c.addProperty("downloadThroughput", limitar ? 1.6 * 1024 * 1024 / 8 : -1);
        c.addProperty("uploadThroughput", limitar ? 750 * 1024 / 8 : -1);
        cdp.send("Network.emulateNetworkConditions", c);
    }

    /** Carga la pantalla varias veces y devuelve {mediana, máximo} del tiempo hasta load, en ms. */
    private static long[] tiempos(Page p, String url) {
        List<Long> ms = new ArrayList<>();
        for (int i = 0; i < REPETICIONES; i++) {
            p.navigate(url);
            Object t = p.evaluate("() => performance.getEntriesByType('navigation')[0].loadEventEnd");
            ms.add(Math.round(((Number) t).doubleValue()));
        }
        ms.sort(null);
        return new long[] { ms.get(ms.size() / 2), ms.get(ms.size() - 1) };
    }

    private static String fila(String pantalla, String red, long[] t) {
        return String.join(";", pantalla, red, String.valueOf(t[0]), String.valueOf(t[1]), String.valueOf(LIMITE_MS),
                t[1] < LIMITE_MS ? "sí" : "no");
    }

    /**
     * Completa hasta 15 trabajos activos para el tatuador, con estados variados: cotizados, aceptados y con
     * abono validado y sesión reservada (los que más datos muestran en la ficha y en la semana).
     */
    private void completarTrabajosActivos(String correoTatuador) {
        Personal tatuador = (Personal) usuarios.findByCorreoIgnoreCase(correoTatuador).orElseThrow();
        Personal recepcion = (Personal) usuarios.findByCorreoIgnoreCase(RECEPCION).orElseThrow();
        Cliente cliente = (Cliente) usuarios.findByCorreoIgnoreCase(DIEGO).orElseThrow();
        long activos = trabajos.findAll().stream()
                .filter(t -> t.getTatuador().getId().equals(tatuador.getId()))
                .filter(t -> t.getEstado() != EstadoTrabajo.CANCELADO && t.getEstado() != EstadoTrabajo.TERMINADO)
                .count();
        for (int i = (int) activos; i < TRABAJOS_ACTIVOS; i++) {
            Trabajo t = new Trabajo(cliente, tatuador, "Trabajo de carga " + (i + 1) + ": diseño de prueba para RNF05.",
                    ZonaCuerpo.values()[i % ZonaCuerpo.values().length], 10 + i, DatosPrueba.AHORA.minusDays(i));
            t.cotizar(new Cotizacion(TipoPrecio.POR_SESION, 100_000, 3, 3.0, 30_000), 20_000);
            if (i % 3 != 0) {
                t.aceptarCotizacion();
            }
            if (i % 3 == 2) {
                t.registrarAbonoValidado(30_000, DatosPrueba.HOY.minusDays(1), "comprobante.pdf", recepcion,
                        DatosPrueba.AHORA.minusDays(1));
                LocalDate dia = DatosPrueba.HOY.plusDays(1 + i);
                Bloque b = bloques.save(new Bloque(tatuador, dia, LocalTime.of(8, 0), LocalTime.of(11, 0)));
                t.reservarSesion(b, DatosPrueba.AHORA.minusDays(1));
            }
            trabajos.save(t);
        }
    }
}
