package cl.usach.inkflow.dominio;

import static cl.usach.inkflow.dominio.Fabrica.AHORA;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

/** RN06 con la política vigente del estudio: 48 horas y un reagendamiento por abono. */
class PoliticaEstudioTest {

    private final PoliticaEstudio politica = new PoliticaEstudio(20_000, 48, 1, "Condiciones");

    @Test
    void conExactamente48HorasSeConservaElAbono() {
        assertThat(politica.conservaAbono(AHORA, AHORA.plusHours(48))).isTrue();
    }

    @Test
    void conUnMinutoMenosDe48HorasSePierdeElAbono() {
        assertThat(politica.conservaAbono(AHORA, AHORA.plusHours(48).minusMinutes(1))).isFalse();
    }

    @Test
    void unaSesionYaPasadaNoConservaElAbono() {
        assertThat(politica.conservaAbono(AHORA, AHORA.minusHours(1))).isFalse();
    }

    @Test
    void permiteReagendarUnaVezConAnticipacionSuficiente() {
        LocalDateTime sesion = AHORA.plusDays(5);
        assertThat(politica.permiteReagendar(AHORA, sesion, 0)).isTrue();
        assertThat(politica.permiteReagendar(AHORA, sesion, 1)).isFalse();
    }

    @Test
    void noPermiteReagendarConMenosDe48Horas() {
        assertThat(politica.permiteReagendar(AHORA, AHORA.plusHours(30), 0)).isFalse();
    }

    @Test
    void calculaLasHorasQueFaltan() {
        assertThat(politica.horasQueFaltan(AHORA, AHORA.plusHours(30).plusMinutes(40))).isEqualTo(30);
    }
}
