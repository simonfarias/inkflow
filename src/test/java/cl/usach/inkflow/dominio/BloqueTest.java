package cl.usach.inkflow.dominio;

import static cl.usach.inkflow.dominio.Fabrica.AHORA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BloqueTest {

    private final Personal tatuador = Fabrica.tatuador();

    @Test
    void laHoraDeTerminoDebeSerPosteriorALaDeInicio() {
        assertThatThrownBy(() -> new Bloque(tatuador, AHORA.toLocalDate(), LocalTime.of(14, 0), LocalTime.of(14, 0)))
                .isInstanceOf(ReglaNegocioException.class);
        assertThatThrownBy(() -> new Bloque(tatuador, AHORA.toLocalDate(), LocalTime.of(15, 0), LocalTime.of(14, 0)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void laDuracionSeCalculaEnHoras() {
        assertThat(new Bloque(tatuador, AHORA.toLocalDate(), LocalTime.of(11, 0), LocalTime.of(14, 30)).duracionHoras())
                .isEqualTo(3.5);
    }

    /** RN04. Los bloques que solo se tocan en el borde no se superponen. */
    @ParameterizedTest(name = "[{0}-{1}] contra [11-14] -> {2}")
    @CsvSource({
            "8, 10, false",
            "8, 11, false",
            "10, 12, true",
            "12, 13, true",
            "11, 14, true",
            "13, 16, true",
            "14, 16, false",
            "10, 15, true"
    })
    void detectaSuperposicionConOtroBloqueDelMismoDia(int inicio, int termino, boolean esperado) {
        Bloque base = Fabrica.bloque(tatuador, 1, 11, 14);
        Bloque otro = Fabrica.bloque(tatuador, 1, inicio, termino);
        assertThat(base.seSuperponeCon(otro)).isEqualTo(esperado);
    }

    @Test
    void bloquesDeDistintoDiaNoSeSuperponen() {
        assertThat(Fabrica.bloque(tatuador, 1, 11, 14).seSuperponeCon(Fabrica.bloque(tatuador, 2, 11, 14))).isFalse();
    }

    /** RF07.1: solo sirven bloques donde cabe la duración de la sesión. */
    @ParameterizedTest(name = "bloque de 3 h, sesión de {0} h -> {1}")
    @CsvSource({ "2.5, true", "3.0, true", "3.5, false" })
    void indicaSiCabeUnaSesion(double horas, boolean esperado) {
        assertThat(Fabrica.bloque(tatuador, 1, 11, 14).cabe(horas)).isEqualTo(esperado);
    }

    @Test
    void unBloqueNuevoEstaLibreYVuelveAEstarloSiSeCancelaSuSesion() {
        Trabajo t = Fabrica.trabajoAceptado();
        Bloque b = Fabrica.bloque(t.getTatuador(), 3, 11, 14);
        assertThat(b.estaLibre()).isTrue();
        Sesion s = t.reservarSesion(b, AHORA);
        assertThat(b.estaLibre()).isFalse();
        s.cancelar();
        assertThat(b.estaLibre()).isTrue();
    }
}
