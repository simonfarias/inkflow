package cl.usach.inkflow.servicio;

import static cl.usach.inkflow.servicio.DatosPrueba.HOY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.AccesoDenegadoException;
import cl.usach.inkflow.dominio.Bloque;
import cl.usach.inkflow.dominio.BloqueNoDisponibleException;
import cl.usach.inkflow.dominio.Cliente;
import cl.usach.inkflow.dominio.EstadoAbono;
import cl.usach.inkflow.dominio.EstadoSesion;
import cl.usach.inkflow.dominio.EstadoTrabajo;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.dominio.Sesion;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.servicio.ServicioReserva.Consecuencia;

/** CU07, CU16, CU18 y CU08 (RF07, RF08, RN02, RN03, RN06). */
@PruebaDeIntegracion
@Transactional
class ServicioReservaTest {

    @Autowired
    ServicioReserva servicio;
    @Autowired
    DatosPrueba datos;

    Cliente camila;
    Personal juanPablo;
    Personal recepcion;

    @BeforeEach
    void preparar() {
        camila = datos.cliente("Camila Rojas");
        juanPablo = datos.tatuador();
        recepcion = datos.recepcion();
    }

    @Nested
    class Reservar {

        @Test
        void soloOfreceBloquesLibresFuturosDelTatuadorDondeCabeLaSesion() {
            Trabajo t = datos.aceptado(camila, juanPablo); // sesiones de 3 h
            Bloque sirve = datos.bloqueEn(juanPablo, 24, 3);
            Bloque largo = datos.bloqueEn(juanPablo, 48, 5);
            datos.bloqueEn(juanPablo, 72, 2); // no cabe
            datos.bloqueEn(datos.tatuador(), 24, 3); // de otro tatuador
            Bloque ocupado = datos.bloqueEn(juanPablo, 96, 3);
            servicio.reservar(camila, datos.conAbono(camila, juanPablo, recepcion).getId(), ocupado.getId(), true, null);

            assertThat(servicio.bloquesDisponibles(camila, t.getId(), HOY))
                    .extracting(Bloque::getId)
                    .containsExactly(sirve.getId(), largo.getId());
        }

        @Test
        void conAbonoVigenteLaSesionQuedaConfirmadaYGuardaLaAceptacion() {
            Trabajo t = datos.conAbono(camila, juanPablo, recepcion);
            Bloque b = datos.bloqueEn(juanPablo, 72, 3);

            Sesion s = servicio.reservar(camila, t.getId(), b.getId(), true, null);

            assertThat(s.getEstado()).isEqualTo(EstadoSesion.CONFIRMADA);
            assertThat(s.getFechaAceptacionCondiciones()).isEqualTo(DatosPrueba.AHORA);
            assertThat(b.estaLibre()).isFalse();
        }

        @Test
        void sinAbonoVigenteSubeElComprobanteYLaHoraQuedaPrerreservada() {
            Trabajo t = datos.aceptado(camila, juanPablo);
            Bloque b = datos.bloqueEn(juanPablo, 72, 3);

            Sesion s = servicio.reservar(camila, t.getId(), b.getId(), true, DatosPrueba.pdf());

            assertThat(s.getEstado()).isEqualTo(EstadoSesion.PRERRESERVADA);
            assertThat(t.getAbonos()).singleElement().satisfies(a -> {
                assertThat(a.getEstado()).isEqualTo(EstadoAbono.PENDIENTE);
                assertThat(a.getMonto()).isEqualTo(30_000);
                assertThat(a.getComprobante()).isNotBlank();
            });
        }

        @Test
        void sinAbonoNiComprobanteNoReserva() {
            Trabajo t = datos.aceptado(camila, juanPablo);
            Bloque b = datos.bloqueEn(juanPablo, 72, 3);
            assertThatThrownBy(() -> servicio.reservar(camila, t.getId(), b.getId(), true, null))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("comprobante");
            assertThat(b.estaLibre()).isTrue();
        }

        @Test
        void sinAceptarLasCondicionesNoReserva() {
            Trabajo t = datos.conAbono(camila, juanPablo, recepcion);
            Bloque b = datos.bloqueEn(juanPablo, 72, 3);
            assertThatThrownBy(() -> servicio.reservar(camila, t.getId(), b.getId(), false, null))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("condiciones");
        }

        @Test
        void unBloqueYaTomadoNoSeReservaDeNuevo() {
            Bloque b = datos.bloqueEn(juanPablo, 72, 3);
            Trabajo primero = datos.conAbono(camila, juanPablo, recepcion);
            servicio.reservar(camila, primero.getId(), b.getId(), true, null);

            Cliente diego = datos.cliente("Diego");
            Trabajo segundo = datos.conAbono(diego, juanPablo, recepcion);
            assertThatThrownBy(() -> servicio.reservar(diego, segundo.getId(), b.getId(), true, null))
                    .isInstanceOf(BloqueNoDisponibleException.class);
        }

        @Test
        void unClienteNoPuedeReservarEnUnTrabajoAjeno() {
            Trabajo t = datos.conAbono(camila, juanPablo, recepcion);
            Bloque b = datos.bloqueEn(juanPablo, 72, 3);
            Cliente diego = datos.cliente("Diego");
            assertThatThrownBy(() -> servicio.reservar(diego, t.getId(), b.getId(), true, null))
                    .isInstanceOf(AccesoDenegadoException.class);
        }
    }

    @Nested
    class CancelarYReagendar {

        Trabajo trabajo;

        @BeforeEach
        void conSesionConfirmada() {
            trabajo = datos.conAbono(camila, juanPablo, recepcion);
        }

        private Sesion sesionEn(int horasDesdeAhora) {
            Bloque b = datos.bloqueEn(juanPablo, horasDesdeAhora, 3);
            return servicio.reservar(camila, trabajo.getId(), b.getId(), true, null);
        }

        @Test
        void laConsecuenciaAvisaQueSePierdeElAbonoConMenosDe48Horas() {
            Sesion s = sesionEn(30);
            Consecuencia c = servicio.consecuencia(camila, s.getId());
            assertThat(c.horasQueFaltan()).isEqualTo(30);
            assertThat(c.conservaAbono()).isFalse();
            assertThat(c.puedeReagendar()).isFalse();
            assertThat(c.montoAbono()).isEqualTo(30_000);
        }

        @Test
        void cancelarCon48HorasOMasConservaElAbono() {
            Sesion s = sesionEn(48);
            servicio.cancelar(camila, s.getId(), false);
            assertThat(s.getEstado()).isEqualTo(EstadoSesion.CANCELADA);
            assertThat(s.getBloque().estaLibre()).isTrue();
            assertThat(trabajo.tieneAbonoVigente()).isTrue();
        }

        @Test
        void cancelarConMenosDe48HorasPierdeElAbono() {
            Sesion s = sesionEn(47);
            servicio.cancelar(camila, s.getId(), false);
            assertThat(trabajo.tieneAbonoVigente()).isFalse();
            assertThat(trabajo.getAbonos().get(0).getEstado()).isEqualTo(EstadoAbono.PERDIDO);
            assertThat(trabajo.getEstado()).isEqualTo(EstadoTrabajo.ACEPTADO);
        }

        @Test
        void siCancelaElEstudioElClienteConservaElAbono() {
            Sesion s = sesionEn(10);
            servicio.cancelar(juanPablo, s.getId(), true);
            assertThat(trabajo.tieneAbonoVigente()).isTrue();
        }

        @Test
        void unClienteNoPuedeDecirQueCancelaElEstudio() {
            Sesion s = sesionEn(10);
            assertThatThrownBy(() -> servicio.cancelar(camila, s.getId(), true)).isInstanceOf(AccesoDenegadoException.class);
        }

        @Test
        void otroTatuadorNoPuedeCancelarLaSesion() {
            Sesion s = sesionEn(72);
            assertThatThrownBy(() -> servicio.cancelar(datos.tatuador(), s.getId(), false))
                    .isInstanceOf(AccesoDenegadoException.class);
        }

        @Test
        void reagendarUnaVezConservaElAbonoYLaSegundaSeRechaza() {
            Sesion s = sesionEn(72);
            Bloque original = s.getBloque();
            Bloque nuevo = datos.bloqueEn(juanPablo, 120, 3);
            Bloque otroMas = datos.bloqueEn(juanPablo, 144, 3);

            servicio.reagendar(camila, s.getId(), nuevo.getId(), false);

            assertThat(s.getBloque().getId()).isEqualTo(nuevo.getId());
            assertThat(original.estaLibre()).isTrue();
            assertThat(nuevo.estaLibre()).isFalse();
            assertThat(trabajo.tieneAbonoVigente()).isTrue();
            assertThatThrownBy(() -> servicio.reagendar(camila, s.getId(), otroMas.getId(), false))
                    .isInstanceOf(ReglaNegocioException.class);
        }

        @Test
        void conMenosDe48HorasNoSePuedeReagendar() {
            Sesion s = sesionEn(30);
            Bloque nuevo = datos.bloqueEn(juanPablo, 120, 3);
            assertThatThrownBy(() -> servicio.reagendar(camila, s.getId(), nuevo.getId(), false))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("48");
        }

        @Test
        void laInasistenciaNoSeMarcaAntesDeLaHora() {
            Sesion futura = sesionEn(72);
            assertThatThrownBy(() -> servicio.marcarInasistencia(recepcion, futura.getId()))
                    .isInstanceOf(ReglaNegocioException.class);
        }

        @Test
        void laInasistenciaHacePerderElAbono() {
            // Sesión reservada hace tres días para hoy a las 06:00 (ya pasó).
            Bloque pasado = datos.bloqueEn(juanPablo, -4, 3);
            Sesion s = trabajo.reservarSesion(pasado, DatosPrueba.AHORA.minusDays(3));
            em.flush();

            servicio.marcarInasistencia(recepcion, s.getId());

            assertThat(s.getEstado()).isEqualTo(EstadoSesion.INASISTENCIA);
            assertThat(trabajo.tieneAbonoVigente()).isFalse();
        }

        @Autowired
        jakarta.persistence.EntityManager em;
    }
}
