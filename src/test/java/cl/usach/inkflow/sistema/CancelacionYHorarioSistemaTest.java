package cl.usach.inkflow.sistema;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;

/** Pruebas de sistema de la cancelación (CU08, RN06) y del horario del tatuador (CU06, RN04). */
class CancelacionYHorarioSistemaTest extends PruebaDeSistema {

    @Test
    @DisplayName("CP-SIS-07 · Diego cancela con menos de 48 horas: se le avisa antes y pierde el abono (RN06)")
    void clienteCancelaConMenosDe48Horas() {
        Page diego = entrarComo(DIEGO);
        diego.navigate(url("/trabajos/" + ROSA));
        diego.click("text=Cancelar sesión");

        // RF08.2: la consecuencia se muestra antes de confirmar. Reloj: lunes 10:00; sesión: martes 8:00.
        assertThat(diego.locator("[role=alertdialog]")).containsText("Faltan 22 horas");
        assertThat(diego.locator("[role=alertdialog]")).containsText("pierdes el abono de $30.000");
        evidencia(diego, "CP-SIS-07a_aviso_antes_de_cancelar");

        diego.waitForNavigation(() -> diego.click("text=Cancelar de todos modos"));
        assertThat(diego.locator(".aviso.exito")).containsText("La sesión quedó cancelada");
        assertThat(diego.locator("main")).containsText("Perdido");
        assertThat(diego.locator("main")).containsText("Cancelada");
        assertThat(diego.locator(".linea .actual")).hasText("Aceptado");
        evidencia(diego, "CP-SIS-07b_abono_perdido");
    }

    @Test
    @DisplayName("CP-SIS-08 · Si el estudio cancela, Diego conserva el abono y reserva otra hora confirmada al tiro")
    void estudioCancelaYClienteConservaAbono() {
        Page juanPablo = entrarComo(JUAN_PABLO);
        juanPablo.navigate(url("/trabajos/" + ROSA));
        juanPablo.click("text=Cancelar sesión");
        juanPablo.locator("label.aceptar").click(); // "La cancela el estudio"
        juanPablo.waitForNavigation(() -> juanPablo.click("text=Cancelar de todos modos"));
        assertThat(juanPablo.locator(".aviso.exito")).containsText("La sesión quedó cancelada");
        assertThat(juanPablo.locator("main")).containsText("Validado");
        evidencia(juanPablo, "CP-SIS-08a_cancela_el_estudio");

        // Con el abono vigente, la nueva reserva no pide comprobante y queda confirmada (RN02).
        Page diego = entrarComo(DIEGO);
        elegirPrimeraHora(diego, ROSA);
        assertThat(diego.locator(".aviso.exito")).containsText("Tu abono está validado");
        assertThat(diego.locator("input[name=comprobante]")).hasCount(0);
        diego.waitForNavigation(() -> diego.click("main form button[type=submit]"));
        assertThat(diego.locator(".aviso.exito")).containsText("Tu sesión quedó confirmada");
        evidencia(diego, "CP-SIS-08b_nueva_sesion_confirmada");
    }

    @Test
    @DisplayName("CP-SIS-09 · Juan Pablo agrega horas: la superpuesta se rechaza y la válida la ve el cliente (RN04)")
    void tatuadorAgregaHorasYClienteLasVe() {
        Page juanPablo = entrarComo(JUAN_PABLO);
        juanPablo.navigate(url("/disponibilidad"));

        // Martes 8: ya tiene una hora de 12:00 a 15:00.
        agregarHora(juanPablo, "2026-12-08", "13:00", "14:00");
        assertThat(juanPablo.locator(".aviso.error")).containsText("Se superpone con tu hora de 12:00 a 15:00");
        evidencia(juanPablo, "CP-SIS-09a_hora_superpuesta");

        // Lunes 14: día sin horas.
        agregarHora(juanPablo, "2026-12-14", "10:00", "13:00");
        assertThat(juanPablo.locator(".aviso.exito")).containsText("Hora agregada");
        evidencia(juanPablo, "CP-SIS-09b_hora_agregada");

        Page camila = entrarComo(CAMILA);
        camila.navigate(url("/trabajos/" + MANGA + "/reservar?semana=2026-12-14"));
        assertThat(camila.locator("main")).containsText("lunes 14 de diciembre");
        assertThat(camila.locator("main")).containsText("10:00 a 13:00");
        evidencia(camila, "CP-SIS-09c_cliente_ve_la_hora");
    }

    private void agregarHora(Page p, String fecha, String inicio, String termino) {
        p.fill("#fecha", fecha);
        p.fill("#inicio", inicio);
        p.fill("#termino", termino);
        assertThat(camposInvalidos(p)).isEmpty();
        p.waitForNavigation(() -> p.click("main form button[type=submit]"));
    }
}
