package cl.usach.inkflow.servicio;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.persistencia.Archivo;
import cl.usach.inkflow.servicio.ValidadorArchivos.Uso;

/**
 * Particiones de equivalencia sobre el archivo que sube el usuario (RF01.1, CU01 3a, CU18 2a).
 * Clases válidas: JPG o PNG (referencia), JPG, PNG o PDF (comprobante), de 1 byte a 10 MB.
 * Clases inválidas: otro formato, archivo vacío, más de 10 MB, extensión que no coincide con el contenido.
 */
class ValidadorArchivosTest {

    private static final long DIEZ_MB = 10L * 1024 * 1024;

    @Test
    void aceptaJpgYPngComoReferencia() {
        assertThatCode(() -> ValidadorArchivos.validar(DatosPrueba.jpg(), Uso.REFERENCIA)).doesNotThrowAnyException();
        assertThatCode(() -> ValidadorArchivos.validar(DatosPrueba.png(), Uso.REFERENCIA)).doesNotThrowAnyException();
    }

    @Test
    void rechazaPdfComoReferencia() {
        assertThatThrownBy(() -> ValidadorArchivos.validar(DatosPrueba.pdf(), Uso.REFERENCIA))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("JPG o PNG");
    }

    @Test
    void aceptaPdfComoComprobante() {
        assertThatCode(() -> ValidadorArchivos.validar(DatosPrueba.pdf(), Uso.COMPROBANTE)).doesNotThrowAnyException();
    }

    @Test
    void rechazaUnFormatoNoPermitido() {
        Archivo gif = new Archivo("animacion.gif", "image/gif", "GIF89a....".getBytes());
        assertThatThrownBy(() -> ValidadorArchivos.validar(gif, Uso.COMPROBANTE)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void rechazaUnArchivoQueSoloTieneExtensionDeImagen() {
        Archivo disfrazado = new Archivo("foto.jpg", "image/jpeg", "MZ ejecutable".getBytes());
        assertThatThrownBy(() -> ValidadorArchivos.validar(disfrazado, Uso.REFERENCIA)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void rechazaUnArchivoVacio() {
        Archivo vacio = new Archivo("vacio.jpg", "image/jpeg", new byte[0]);
        assertThatThrownBy(() -> ValidadorArchivos.validar(vacio, Uso.REFERENCIA)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void aceptaExactamente10Mb() {
        assertThatCode(() -> ValidadorArchivos.validar(DatosPrueba.jpgDeTamano(DIEZ_MB), Uso.REFERENCIA))
                .doesNotThrowAnyException();
    }

    @Test
    void rechazaUnByteSobre10Mb() {
        assertThatThrownBy(() -> ValidadorArchivos.validar(DatosPrueba.jpgDeTamano(DIEZ_MB + 1), Uso.REFERENCIA))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("10 MB");
    }
}
