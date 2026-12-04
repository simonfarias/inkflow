package cl.usach.inkflow.servicio;

import static cl.usach.inkflow.servicio.DatosPrueba.HOY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.Abono;
import cl.usach.inkflow.dominio.AccesoDenegadoException;
import cl.usach.inkflow.dominio.Bloque;
import cl.usach.inkflow.dominio.Cliente;
import cl.usach.inkflow.dominio.EstadoAbono;
import cl.usach.inkflow.dominio.EstadoSesion;
import cl.usach.inkflow.dominio.EstadoTrabajo;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.dominio.Sesion;
import cl.usach.inkflow.dominio.Trabajo;

/** CU03 Validar abono (RF03, RN02, RN05). */
@PruebaDeIntegracion
@Transactional
class ServicioAbonoTest {

    @Autowired
    ServicioAbono servicio;
    @Autowired
    ServicioReserva reservas;
    @Autowired
    DatosPrueba datos;

    Cliente camila;
    Personal juanPablo;
    Personal recepcion;
    Trabajo trabajo;
    Sesion prerreserva;

    @BeforeEach
    void conComprobantePorValidar() {
        camila = datos.cliente("Camila Rojas");
        juanPablo = datos.tatuador();
        recepcion = datos.recepcion();
        trabajo = datos.aceptado(camila, juanPablo);
        Bloque b = datos.bloqueEn(juanPablo, 72, 3);
        prerreserva = reservas.reservar(camila, trabajo.getId(), b.getId(), true, DatosPrueba.pdf());
    }

    private Abono pendiente() {
        return trabajo.getAbonos().get(0);
    }

    @Test
    void laRecepcionVeTodosLosComprobantesPorValidar() {
        assertThat(servicio.porValidar(recepcion)).extracting(Abono::getId).contains(pendiente().getId());
    }

    @Test
    void elTatuadorSoloVeLosComprobantesDeSusTrabajos() {
        assertThat(servicio.porValidar(juanPablo)).extracting(Abono::getId).containsExactly(pendiente().getId());
        assertThat(servicio.porValidar(datos.tatuador())).isEmpty();
    }

    @Test
    void validarPasaElTrabajoAConAbonoConfirmaLaSesionYActualizaElSaldo() {
        servicio.validar(recepcion, pendiente().getId());

        assertThat(pendiente().getEstado()).isEqualTo(EstadoAbono.VALIDADO);
        assertThat(pendiente().getValidadoPor().getId()).isEqualTo(recepcion.getId());
        assertThat(trabajo.getEstado()).isEqualTo(EstadoTrabajo.CON_ABONO);
        assertThat(prerreserva.getEstado()).isEqualTo(EstadoSesion.CONFIRMADA);
        assertThat(trabajo.saldoPendiente()).isEqualTo(200_000 - 30_000);
    }

    @Test
    void elTatuadorAsignadoTambienPuedeValidar() {
        servicio.validar(juanPablo, pendiente().getId());
        assertThat(pendiente().getEstado()).isEqualTo(EstadoAbono.VALIDADO);
    }

    @Test
    void rechazarAnulaLaPrerreservaYLiberaElBloque() {
        servicio.rechazar(recepcion, pendiente().getId(), "No llegó la transferencia");
        assertThat(pendiente().getEstado()).isEqualTo(EstadoAbono.RECHAZADO);
        assertThat(prerreserva.getEstado()).isEqualTo(EstadoSesion.CANCELADA);
        assertThat(prerreserva.getBloque().estaLibre()).isTrue();
    }

    @Test
    void unClienteNoPuedeValidarAbonos() {
        assertThatThrownBy(() -> servicio.validar(camila, pendiente().getId())).isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void otroTatuadorNoPuedeValidar() {
        assertThatThrownBy(() -> servicio.validar(datos.tatuador(), pendiente().getId()))
                .isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void laRecepcionRegistraUnAbonoRecibidoPorOtroMedio() {
        Trabajo otro = datos.aceptado(datos.cliente("Diego"), juanPablo);
        Abono a = servicio.registrar(recepcion, otro.getId(), 25_000, HOY.minusDays(1), DatosPrueba.jpg());
        assertThat(a.getEstado()).isEqualTo(EstadoAbono.VALIDADO);
        assertThat(otro.getEstado()).isEqualTo(EstadoTrabajo.CON_ABONO);
        assertThat(otro.saldoPendiente()).isEqualTo(175_000);
    }

    @Test
    void noSeRegistraUnAbonoEnUnTrabajoCotizado() {
        Trabajo cotizado = datos.cotizado(datos.cliente("Diego"), juanPablo);
        assertThatThrownBy(() -> servicio.registrar(recepcion, cotizado.getId(), 25_000, HOY, DatosPrueba.jpg()))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("Cotizado");
    }

    @Test
    void elAbonoRegistradoExigeComprobante() {
        Trabajo otro = datos.aceptado(datos.cliente("Diego"), juanPablo);
        assertThatThrownBy(() -> servicio.registrar(recepcion, otro.getId(), 25_000, HOY, null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("comprobante");
    }
}
