package cl.usach.inkflow.servicio;

import static cl.usach.inkflow.servicio.DatosPrueba.HOY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.AccesoDenegadoException;
import cl.usach.inkflow.dominio.Bloque;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.dominio.Trabajo;

/** CU06 Definir disponibilidad (RF06, RN04). */
@PruebaDeIntegracion
@Transactional
class ServicioDisponibilidadTest {

    @Autowired
    ServicioDisponibilidad servicio;
    @Autowired
    ServicioReserva reservas;
    @Autowired
    DatosPrueba datos;

    Personal juanPablo;

    @BeforeEach
    void preparar() {
        juanPablo = datos.tatuador();
    }

    @Test
    void creaUnBloqueLibre() {
        Bloque b = servicio.crear(juanPablo, HOY.plusDays(1), LocalTime.of(11, 0), LocalTime.of(14, 0));
        assertThat(b.getId()).isNotNull();
        assertThat(b.estaLibre()).isTrue();
        assertThat(servicio.semana(juanPablo, HOY)).extracting(Bloque::getId).contains(b.getId());
    }

    @Test
    void rechazaUnBloqueQueSeSuperponeEIndicaConCual() {
        servicio.crear(juanPablo, HOY.plusDays(1), LocalTime.of(11, 0), LocalTime.of(14, 0));
        assertThatThrownBy(() -> servicio.crear(juanPablo, HOY.plusDays(1), LocalTime.of(13, 0), LocalTime.of(16, 0)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("11:00");
    }

    @Test
    void permiteBloquesSeguidosQueSoloCompartenElBorde() {
        servicio.crear(juanPablo, HOY.plusDays(1), LocalTime.of(11, 0), LocalTime.of(14, 0));
        Bloque b = servicio.crear(juanPablo, HOY.plusDays(1), LocalTime.of(14, 0), LocalTime.of(16, 0));
        assertThat(b.getId()).isNotNull();
    }

    @Test
    void otroTatuadorPuedeUsarElMismoHorario() {
        servicio.crear(juanPablo, HOY.plusDays(1), LocalTime.of(11, 0), LocalTime.of(14, 0));
        Bloque b = servicio.crear(datos.tatuador(), HOY.plusDays(1), LocalTime.of(11, 0), LocalTime.of(14, 0));
        assertThat(b.getId()).isNotNull();
    }

    @Test
    void rechazaUnaFechaPasada() {
        assertThatThrownBy(() -> servicio.crear(juanPablo, HOY.minusDays(1), LocalTime.of(11, 0), LocalTime.of(14, 0)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void rechazaUnaHoraDeHoyQueYaPaso() {
        assertThatThrownBy(() -> servicio.crear(juanPablo, HOY, LocalTime.of(8, 0), LocalTime.of(9, 0)))
                .isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void soloUnTatuadorPuedeCrearBloques() {
        assertThatThrownBy(() -> servicio.crear(datos.recepcion(), HOY.plusDays(1), LocalTime.of(11, 0), LocalTime.of(14, 0)))
                .isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void eliminaUnBloqueLibre() {
        Bloque b = servicio.crear(juanPablo, HOY.plusDays(1), LocalTime.of(11, 0), LocalTime.of(14, 0));
        servicio.eliminar(juanPablo, b.getId());
        assertThat(servicio.semana(juanPablo, HOY)).isEmpty();
    }

    @Test
    void noEliminaUnBloqueReservado() {
        Bloque b = servicio.crear(juanPablo, HOY.plusDays(3), LocalTime.of(11, 0), LocalTime.of(14, 0));
        Personal recepcion = datos.recepcion();
        var camila = datos.cliente("Camila");
        Trabajo t = datos.conAbono(camila, juanPablo, recepcion);
        reservas.reservar(camila, t.getId(), b.getId(), true, null);

        assertThatThrownBy(() -> servicio.eliminar(juanPablo, b.getId()))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("cancelar");
    }

    @Test
    void noEliminaElBloqueDeOtroTatuador() {
        Bloque b = servicio.crear(juanPablo, HOY.plusDays(1), LocalTime.of(11, 0), LocalTime.of(14, 0));
        assertThatThrownBy(() -> servicio.eliminar(datos.tatuador(), b.getId())).isInstanceOf(AccesoDenegadoException.class);
    }
}
