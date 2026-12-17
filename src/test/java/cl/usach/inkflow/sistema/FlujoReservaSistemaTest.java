package cl.usach.inkflow.sistema;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import cl.usach.inkflow.dominio.Cliente;
import cl.usach.inkflow.dominio.Cotizacion;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.TipoPrecio;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.ZonaCuerpo;
import cl.usach.inkflow.persistencia.TrabajoRepositorio;
import cl.usach.inkflow.persistencia.UsuarioRepositorio;
import cl.usach.inkflow.servicio.DatosPrueba;

/** Pruebas de sistema de la reserva y el abono: CU07, CU16, CU18 y CU03 (RF07, RF03, RNF02). */
class FlujoReservaSistemaTest extends PruebaDeSistema {

    @Autowired
    UsuarioRepositorio usuarios;

    @Autowired
    TrabajoRepositorio trabajos;

    @Test
    @DisplayName("CP-SIS-03 · Camila reserva con comprobante, recepción valida el abono y la sesión queda confirmada")
    void reservaConComprobanteYValidacion() {
        // CU07 + CU18: la clienta elige una hora y sube el comprobante → prerreserva.
        Page camila = entrarComo(CAMILA);
        elegirPrimeraHora(camila, MANGA);
        evidencia(camila, "CP-SIS-03a_subir_comprobante");
        subirComprobanteYConfirmar(camila, imagen("comprobante.png", "png"));

        assertThat(camila.locator(".aviso.exito")).containsText("Tu hora quedó prerreservada");
        assertThat(camila.locator("main")).containsText("Prerreservada");
        assertThat(camila.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Reservar sesión")))
                .hasCount(0);
        evidencia(camila, "CP-SIS-03b_prerreservada");

        // CU03: recepción revisa el comprobante y lo valida en dos pasos (RNF03).
        Page recepcion = entrarComo(RECEPCION);
        recepcion.navigate(url("/abonos"));
        Locator tarjeta = recepcion.locator("main section", new Page.LocatorOptions().setHasText("Manga japonesa"));
        assertThat(tarjeta).containsText("$40.000");
        evidencia(recepcion, "CP-SIS-03c_comprobantes_por_validar");
        recepcion.waitForNavigation(() -> tarjeta.locator("text=Validar abono").click());
        assertThat(recepcion.locator(".aviso.exito")).containsText("Abono validado");
        assertThat(recepcion.locator("main")).not().containsText("Manga japonesa");

        // La clienta ve la sesión confirmada y el saldo: $120.000 × 5 sesiones − $40.000 (RN05).
        camila.navigate(url("/trabajos/" + MANGA));
        assertThat(camila.locator("main")).containsText("Confirmada");
        assertThat(camila.locator("main")).containsText("Validado");
        assertThat(camila.locator("main")).containsText("$560.000");
        evidencia(camila, "CP-SIS-03d_sesion_confirmada");
    }

    @Test
    @DisplayName("CP-SIS-04 · Un comprobante falso (texto con extensión .jpg) se rechaza y no se reserva nada")
    void comprobanteFalsoSeRechaza() {
        Page camila = entrarComo(CAMILA);
        elegirPrimeraHora(camila, MANGA);
        subirComprobanteYConfirmar(camila, jpgFalso());

        assertThat(camila).hasURL(Pattern.compile(".*/trabajos/" + MANGA + "/reservar/confirmar.*"));
        assertThat(camila.locator(".aviso.error")).isVisible();
        evidencia(camila, "CP-SIS-04_comprobante_falso");

        camila.navigate(url("/trabajos/" + MANGA));
        assertThat(camila.locator("main")).containsText("Todavía no hay sesiones reservadas");
    }

    @Test
    @DisplayName("CP-SIS-05 · Recepción rechaza el comprobante del mandala con motivo y la hora queda libre")
    void rechazoDeComprobanteLiberaLaHora() {
        Page recepcion = entrarComo(RECEPCION);
        recepcion.navigate(url("/abonos"));
        Locator tarjeta = recepcion.locator("main section", new Page.LocatorOptions().setHasText("Mandala"));
        tarjeta.locator("summary").click();
        tarjeta.locator("input[name=motivo]").fill("La transferencia no ha llegado a la cuenta");
        recepcion.waitForNavigation(() -> tarjeta.locator("text=Rechazar comprobante").click());
        assertThat(recepcion.locator(".aviso.exito")).containsText("La hora prerreservada quedó libre");
        evidencia(recepcion, "CP-SIS-05a_comprobante_rechazado");

        Page camila = entrarComo(CAMILA);
        camila.navigate(url("/trabajos/" + MANDALA));
        assertThat(camila.locator("main")).containsText("Rechazado");
        assertThat(camila.locator("main")).containsText("La transferencia no ha llegado a la cuenta");
        assertThat(camila.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Reservar sesión"))).isVisible();
        evidencia(camila, "CP-SIS-05b_ficha_con_motivo");
    }

    @Test
    @DisplayName("CP-SIS-06 · Si otro cliente toma la hora mientras Camila confirma, Camila recibe el aviso (RNF02, CU07 6a)")
    void horaTomadaPorOtroCliente() {
        // Diego tiene otro trabajo aceptado con Juan Pablo, de 3 horas como el manga de Camila.
        Cliente diego = (Cliente) usuarios.findByCorreoIgnoreCase(DIEGO).orElseThrow();
        Personal juanPablo = (Personal) usuarios.findByCorreoIgnoreCase(JUAN_PABLO).orElseThrow();
        Trabajo otro = new Trabajo(diego, juanPablo, "Ancla tradicional en el hombro.", ZonaCuerpo.HOMBRO, 10,
                DatosPrueba.AHORA.minusDays(1));
        otro.cotizar(new Cotizacion(TipoPrecio.CERRADO, 90_000, 1, 3.0, 30_000), 20_000);
        otro.aceptarCotizacion();
        long idOtro = trabajos.save(otro).getId();

        // Camila elige la primera hora y queda en la pantalla de confirmación.
        Page camila = entrarComo(CAMILA);
        String bloque = elegirPrimeraHora(camila, MANGA);

        // Mientras tanto, Diego reserva esa misma hora.
        Page diegoNav = entrarComo(DIEGO);
        diegoNav.navigate(url("/trabajos/" + idOtro + "/reservar/confirmar?bloque=" + bloque + "&acepta=true"));
        subirComprobanteYConfirmar(diegoNav, imagen("comprobante-diego.png", "png"));
        assertThat(diegoNav.locator(".aviso.exito")).containsText("prerreservada");

        // Camila confirma con su comprobante: la hora ya no está y vuelve a elegir.
        subirComprobanteYConfirmar(camila, imagen("comprobante.png", "png"));
        assertThat(camila).hasURL(Pattern.compile(".*/trabajos/" + MANGA + "/reservar"));
        assertThat(camila.locator(".aviso.error")).containsText("Esa hora ya no está disponible");
        assertThat(camila.locator("input[name=bloque][value='" + bloque + "']")).hasCount(0);
        evidencia(camila, "CP-SIS-06_hora_tomada");
    }
}
