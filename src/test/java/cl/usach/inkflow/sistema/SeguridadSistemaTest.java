package cl.usach.inkflow.sistema;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;

/** Pruebas de sistema de seguridad y privacidad: RNF04 (acceso por rol), RNF01 (salud) y RNF07 (archivos). */
class SeguridadSistemaTest extends PruebaDeSistema {

    @Test
    @DisplayName("CP-SIS-10 · Sin sesión no se entra, y con la contraseña incorrecta tampoco (RNF04)")
    void sinCredencialesNoSeEntra() {
        Page p = celular();
        p.navigate(url("/trabajos/" + ROSA));
        assertThat(p).hasURL(Pattern.compile(".*/login$"));

        p.fill("#correo", DIEGO);
        p.fill("#clave", "otra-clave");
        p.waitForNavigation(() -> p.click("form button[type=submit]"));
        assertThat(p).hasURL(Pattern.compile(".*/login\\?error$"));
        assertThat(p.locator(".aviso.error")).containsText("El correo o la contraseña no son correctos");
        evidencia(p, "CP-SIS-10_clave_incorrecta");
    }

    @Test
    @DisplayName("CP-SIS-11 · El cuestionario de salud lo ve el tatuador asignado, no la recepción (RNF01)")
    void cuestionarioSoloParaElTatuador() {
        Page juanPablo = entrarComo(JUAN_PABLO);
        Response r = juanPablo.navigate(url("/trabajos/" + ROSA + "/cuestionario"));
        assertThat(r.status()).isEqualTo(200);
        assertThat(juanPablo.locator("main")).containsText("Alergia al látex");
        evidencia(juanPablo, "CP-SIS-11a_cuestionario_tatuador");

        Page recepcion = entrarComo(RECEPCION);
        r = recepcion.navigate(url("/trabajos/" + ROSA + "/cuestionario"));
        assertThat(r.status()).isEqualTo(403);
        assertThat(recepcion.locator("main")).containsText("Sin acceso");
        assertThat(recepcion.locator("main")).not().containsText("Alergia al látex");
        evidencia(recepcion, "CP-SIS-11b_cuestionario_recepcion");

        Page valentina = entrarComo(VALENTINA); // tatuadora, pero no de este trabajo
        r = valentina.navigate(url("/trabajos/" + ROSA + "/cuestionario"));
        assertThat(r.status()).isEqualTo(403);
    }

    @Test
    @DisplayName("CP-SIS-12 · Un cliente no ve trabajos ni comprobantes ajenos ni pantallas del personal (RNF04, RNF07)")
    void clienteNoVeLoAjeno() {
        // El tatuador asignado abre el comprobante de Diego: se sirve sin guardarse en caché (RNF07).
        Page juanPablo = entrarComo(JUAN_PABLO);
        juanPablo.navigate(url("/trabajos/" + ROSA));
        String comprobante = juanPablo.locator("text=ver comprobante").first().getAttribute("href");
        Response r = juanPablo.navigate(url(comprobante));
        assertThat(r.status()).isEqualTo(200);
        assertThat(r.headerValue("cache-control")).contains("no-store");

        Page camila = entrarComo(CAMILA);
        assertThat(camila.navigate(url(comprobante)).status()).isEqualTo(403);
        assertThat(camila.navigate(url("/trabajos/" + ROSA)).status()).isEqualTo(403);
        assertThat(camila.locator("main")).containsText("Sin acceso");
        assertThat(camila.locator("main")).not().containsText("Rosa con espinas");
        evidencia(camila, "CP-SIS-12_trabajo_ajeno");
        assertThat(camila.navigate(url("/abonos")).status()).isEqualTo(403);
        assertThat(camila.navigate(url("/solicitudes")).status()).isEqualTo(403);
        assertThat(camila.navigate(url("/disponibilidad")).status()).isEqualTo(403);
    }
}
