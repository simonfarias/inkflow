package cl.usach.inkflow.sistema;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;

/** Pruebas de sistema del flujo de cotización: CU01 → CU02 → CU15 (RF01, RF02, RF15). */
class FlujoCotizacionSistemaTest extends PruebaDeSistema {

    @Test
    @DisplayName("CP-SIS-01 · Camila pide una cotización, Valentina la responde y Camila la acepta")
    void cotizacionDePuntaAPunta() {
        // CU01: la clienta pide la cotización con una referencia JPG.
        Page camila = entrarComo(CAMILA);
        camila.navigate(url("/trabajos/nuevo"));
        camila.fill("#idea", "Ballena en línea fina sobre el tobillo, con algunas olas pequeñas.");
        camila.selectOption("#idTatuador", new SelectOption().setLabel("Valentina Muñoz"));
        camila.selectOption("#zona", "PIE");
        camila.fill("#tamanoCm", "12");
        camila.setInputFiles("input[name=referencias]", imagen("ballena.jpg", "jpg"));
        camila.waitForNavigation(() -> camila.click("text=Enviar solicitud"));

        assertThat(camila.locator(".aviso.exito")).containsText("tu solicitud quedó enviada a Valentina");
        assertThat(camila.locator(".linea .actual")).hasText("Solicitado");
        String ficha = camila.url();
        String id = ficha.substring(ficha.lastIndexOf('/') + 1);
        evidencia(camila, "CP-SIS-01a_solicitud_enviada");

        // CU02: la tatuadora ve la solicitud y responde con precio cerrado.
        Page valentina = entrarComo(VALENTINA);
        valentina.navigate(url("/solicitudes"));
        assertThat(valentina.locator("main")).containsText("Ballena en línea fina");
        valentina.navigate(url("/solicitudes/" + id));
        valentina.check("input[name=tipoPrecio][value=CERRADO]");
        valentina.fill("#valor", "80000");
        valentina.fill("#montoAbono", "20000");
        valentina.fill("#sesiones", "1");
        valentina.fill("#duracionHoras", "2");
        // El navegador debe aceptar montos en miles; si un campo queda inválido, el formulario no se envía.
        assertThat(camposInvalidos(valentina)).isEmpty();
        valentina.waitForNavigation(() -> valentina.click("text=Enviar cotización"));
        assertThat(valentina.locator(".aviso.exito")).containsText("Cotización enviada");
        evidencia(valentina, "CP-SIS-01b_cotizacion_enviada");

        // CU15: la clienta ve la cotización en su ficha y la acepta.
        camila.navigate(ficha);
        assertThat(camila.locator(".linea .actual")).hasText("Cotizado");
        assertThat(camila.locator("main")).containsText("$80.000");
        camila.waitForNavigation(() -> camila.click("text=Aceptar cotización"));
        assertThat(camila.locator(".aviso.exito")).containsText("Aceptaste la cotización");
        assertThat(camila.locator(".linea .actual")).hasText("Aceptado");
        assertThat(camila.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Reservar sesión"))).isVisible();
        evidencia(camila, "CP-SIS-01c_cotizacion_aceptada");
    }

    @Test
    @DisplayName("CP-SIS-02 · Diego rechaza la cotización del lettering y el trabajo queda cancelado")
    void clienteRechazaCotizacion() {
        Page diego = entrarComo(DIEGO);
        diego.navigate(url("/trabajos/" + LETTERING));
        diego.click("a.boton.contorno:has-text(\"Rechazar\")");
        diego.waitForURL(Pattern.compile(".*/trabajos/" + LETTERING + "/rechazar"));
        evidencia(diego, "CP-SIS-02a_confirmar_rechazo");
        diego.waitForNavigation(() -> diego.locator("main form button[type=submit]").click());

        assertThat(diego.locator(".aviso.exito")).containsText("El trabajo quedó cancelado");
        assertThat(diego.locator("main")).containsText("Cancelado");
        assertThat(diego.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Aceptar cotización")))
                .hasCount(0);
        evidencia(diego, "CP-SIS-02b_trabajo_cancelado");
    }
}
