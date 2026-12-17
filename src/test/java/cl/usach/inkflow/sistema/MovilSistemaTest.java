package cl.usach.inkflow.sistema;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

/**
 * RNF03 · Uso en celular: cada pantalla de cada rol, a 360 × 740 px, sin desplazamiento horizontal y con
 * controles de al menos 44 px de alto para tocarlos con el dedo (tamaño mínimo recomendado por Apple y
 * Material Design; WCAG 2.5.5). Los enlaces dentro de un texto quedan fuera, como permite WCAG. Los campos
 * de archivo se miden por su zona de toque (label.subir), que es lo que el usuario toca.
 */
class MovilSistemaTest extends PruebaDeSistema {

    static final int ALTO_MINIMO_PX = 44;

    /** Controles que se tocan: botones, campos y enlaces con forma de botón o de opción. */
    private static final String MEDIR = """
            () => [...document.querySelectorAll(
                    'main .boton, main button, main input:not([type=hidden]):not([type=radio]):not([type=checkbox]):not([type=file]),'
                  + ' main select, main textarea, main label.hora, main label.opcion, main label.aceptar, main label.subir,'
                  + ' main summary, nav.menu a, header a')]
                .filter(e => e.offsetParent !== null)
                .map(e => ({ control: (e.innerText || e.name || e.id || e.tagName).trim().split('\\n')[0].slice(0, 40),
                             alto: Math.round(e.getBoundingClientRect().height) }))""";

    @Test
    @DisplayName("CP-SIS-13 · Todas las pantallas caben en 360 px y sus controles miden al menos 44 px (RNF03)")
    void pantallasEnCelular() throws IOException {
        Map<String, List<String>> pantallas = new LinkedHashMap<>();
        pantallas.put(CAMILA, List.of("/trabajos", "/trabajos/nuevo", "/trabajos/" + MANGA,
                "/trabajos/" + MANGA + "/reservar", "/trabajos/" + MANDALA));
        pantallas.put(DIEGO, List.of("/trabajos/" + ROSA, "/trabajos/" + LETTERING,
                "/trabajos/" + LETTERING + "/rechazar"));
        pantallas.put(JUAN_PABLO, List.of("/trabajos", "/solicitudes", "/solicitudes/" + GOLONDRINA,
                "/disponibilidad", "/trabajos/" + ROSA, "/trabajos/" + ROSA + "/cuestionario"));
        pantallas.put(RECEPCION, List.of("/trabajos", "/abonos", "/trabajos/" + MANGA + "/abonos/nuevo",
                "/trabajos/" + ROSA + "/cuestionario"));
        pantallas.put(DUENO, List.of("/trabajos"));

        List<String> informe = new ArrayList<>(List.of("usuario;pantalla;desborde_px;control;alto_px;cumple"));
        List<String> problemas = new ArrayList<>();

        Page sinSesion = celular();
        sinSesion.navigate(url("/login"));
        revisar(sinSesion, "sin sesión", "/login", informe, problemas);

        for (var e : pantallas.entrySet()) {
            Page p = entrarComo(e.getKey());
            for (String ruta : e.getValue()) {
                p.navigate(url(ruta));
                revisar(p, e.getKey(), ruta, informe, problemas);
            }
            // CU08 se abre desde la ficha: la pantalla de cancelar también se revisa.
            if (e.getKey().equals(DIEGO)) {
                p.navigate(url("/trabajos/" + ROSA));
                p.click("text=Cancelar sesión");
                revisar(p, DIEGO, "/sesiones/…/cancelar", informe, problemas);
            }
        }

        Files.write(EVIDENCIA.resolve("rnf03_pantallas.csv"), informe);
        assertThat(problemas).as("pantallas con desborde o controles chicos (detalle en rnf03_pantallas.csv)").isEmpty();
    }

    @SuppressWarnings("unchecked")
    private void revisar(Page p, String usuario, String ruta, List<String> informe, List<String> problemas) {
        int desborde = desbordeHorizontal(p);
        if (desborde > 0) {
            problemas.add(usuario + " " + ruta + ": desborde horizontal de " + desborde + " px");
        }
        for (Map<String, Object> c : (List<Map<String, Object>>) p.evaluate(MEDIR)) {
            int alto = ((Number) c.get("alto")).intValue();
            boolean cumple = alto >= ALTO_MINIMO_PX;
            informe.add(String.join(";", usuario, ruta, String.valueOf(desborde), String.valueOf(c.get("control")),
                    String.valueOf(alto), cumple ? "sí" : "no"));
            if (!cumple) {
                problemas.add(usuario + " " + ruta + ": \"" + c.get("control") + "\" mide " + alto + " px");
            }
        }
    }
}
