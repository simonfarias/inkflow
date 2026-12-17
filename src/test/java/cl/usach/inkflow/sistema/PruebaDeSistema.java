package cl.usach.inkflow.sistema;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.annotation.DirtiesContext.ClassMode;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

import cl.usach.inkflow.config.DatosIniciales;
import cl.usach.inkflow.servicio.DatosPrueba;

/**
 * Base de las pruebas de sistema (LAB6). Levanta la aplicación completa en un puerto libre, con H2 y los
 * datos de demostración, y la recorre con un navegador Chromium real en una pantalla de celular de
 * 360 × 740 px (RNF03), igual que la usaría el estudio.
 * <p>
 * Cada prueba parte de una base recién creada (DirtiesContext), así ninguna depende del orden ni de lo que
 * hizo otra. Los trabajos de la demostración tienen siempre los mismos números:
 * 1 manga (Camila, aceptado sin abono), 2 golondrina (Camila, solicitado), 3 rosa (Diego, sesión mañana),
 * 4 lettering (Diego, cotizado) y 5 mandala (Camila, prerreservado con comprobante por validar).
 * <p>
 * El reloj del servidor queda fijo en el lunes 7 de diciembre de 2026 a las 10:00 (el mismo de las pruebas de
 * integración), así las horas de la demostración y los plazos de RN06 son siempre los mismos.
 * <p>
 * Al terminar cada paso importante se guarda una captura en target/evidencia-sistema como evidencia de
 * ejecución.
 */
@Tag("sistema")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = {
        "inkflow.datos-demo=true",
        "spring.datasource.url=jdbc:h2:mem:sistema-${random.uuid};DB_CLOSE_DELAY=-1" })
@ActiveProfiles("test")
@Import(DatosPrueba.RelojFijo.class)
@DirtiesContext(classMode = ClassMode.BEFORE_EACH_TEST_METHOD)
abstract class PruebaDeSistema {

    static final long MANGA = 1, GOLONDRINA = 2, ROSA = 3, LETTERING = 4, MANDALA = 5;

    static final String CAMILA = "camila@inkflow.cl";
    static final String DIEGO = "diego@inkflow.cl";
    static final String JUAN_PABLO = "juanpablo@alterego.cl";
    static final String VALENTINA = "valentina@alterego.cl";
    static final String RECEPCION = "recepcion@alterego.cl";
    static final String DUENO = "dueno@alterego.cl";

    static final Path EVIDENCIA = Paths.get("target", "evidencia-sistema");

    private static Playwright playwright;
    static Browser navegador;

    private final List<BrowserContext> contextos = new ArrayList<>();

    @LocalServerPort
    int puerto;

    @BeforeAll
    static void abrirNavegador() throws IOException {
        Files.createDirectories(EVIDENCIA);
        playwright = Playwright.create();
        navegador = playwright.chromium().launch(new BrowserType.LaunchOptions().setArgs(List.of("--lang=es-CL")));
    }

    @AfterAll
    static void cerrarNavegador() {
        if (navegador != null) {
            navegador.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    @AfterEach
    void cerrarContextos() {
        contextos.forEach(BrowserContext::close);
        contextos.clear();
    }

    String url(String ruta) {
        return "http://localhost:" + puerto + ruta;
    }

    /** Abre un navegador de celular sin sesión iniciada. */
    Page celular() {
        BrowserContext ctx = navegador.newContext(new Browser.NewContextOptions()
                .setViewportSize(360, 740)
                .setLocale("es-CL")
                .setTimezoneId("America/Santiago"));
        contextos.add(ctx);
        return ctx.newPage();
    }

    /** Abre un navegador de celular e inicia sesión con una cuenta de la demostración. */
    Page entrarComo(String correo) {
        Page p = celular();
        p.navigate(url("/login"));
        p.fill("#correo", correo);
        p.fill("#clave", DatosIniciales.CLAVE_DEMO);
        p.waitForNavigation(() -> p.click("form button[type=submit]"));
        return p;
    }

    /** Guarda una captura de la pantalla completa como evidencia de ejecución. */
    void evidencia(Page p, String nombre) {
        p.screenshot(new Page.ScreenshotOptions().setPath(EVIDENCIA.resolve(nombre + ".png")).setFullPage(true));
    }

    /** Ancho del documento menos el de la ventana: mayor que 0 significa desplazamiento horizontal. */
    static int desbordeHorizontal(Page p) {
        Object px = p.evaluate("() => document.documentElement.scrollWidth - document.documentElement.clientWidth");
        return ((Number) px).intValue();
    }

    /**
     * CU07 + CU16: abre "Reservar sesión", avanza de semana hasta encontrar una hora libre, la elige, acepta
     * las condiciones y continúa a la confirmación. Devuelve el número del bloque elegido.
     */
    String elegirPrimeraHora(Page p, long trabajo) {
        p.navigate(url("/trabajos/" + trabajo + "/reservar"));
        for (int semanas = 0; p.locator("input[name=bloque]").count() == 0 && semanas < 3; semanas++) {
            p.waitForNavigation(() -> p.click("[aria-label='Semana siguiente']"));
        }
        String bloque = p.locator("input[name=bloque]").first().getAttribute("value");
        p.locator("label.hora").first().click();
        p.locator("label.aceptar").click();
        p.waitForNavigation(() -> p.click("#continuar"));
        return bloque;
    }

    /** CU18: sube el comprobante en la pantalla de confirmación y confirma la reserva. */
    void subirComprobanteYConfirmar(Page p, Path comprobante) {
        p.setInputFiles("input[name=comprobante]", comprobante);
        p.waitForNavigation(() -> p.click("main form button[type=submit]"));
    }

    /**
     * Campos del formulario que el navegador considera inválidos, con su mensaje. Si la lista no está vacía,
     * el navegador no envía el formulario y el usuario queda bloqueado.
     */
    @SuppressWarnings("unchecked")
    static List<String> camposInvalidos(Page p) {
        return (List<String>) p.evaluate("""
                () => [...document.querySelectorAll('main form input, main form select, main form textarea')]
                        .filter(e => !e.checkValidity())
                        .map(e => (e.id || e.name) + ': ' + e.validationMessage)""");
    }

    /** Crea una imagen real (PNG o JPG) en una carpeta temporal, para subirla como referencia o comprobante. */
    static Path imagen(String nombre, String formato) {
        BufferedImage img = new BufferedImage(200, 120, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 200, 120);
        g.setColor(Color.BLACK);
        g.drawString("Transferencia de prueba", 20, 60);
        g.dispose();
        try {
            Path dir = Files.createDirectories(Paths.get("target", "archivos-sistema"));
            Path archivo = dir.resolve(nombre);
            ImageIO.write(img, formato, archivo.toFile());
            return archivo;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Un archivo con extensión .jpg que en realidad es texto (comprobante falso). */
    static Path jpgFalso() {
        try {
            Path dir = Files.createDirectories(Paths.get("target", "archivos-sistema"));
            return Files.writeString(dir.resolve("falso.jpg"), "esto no es una imagen");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
