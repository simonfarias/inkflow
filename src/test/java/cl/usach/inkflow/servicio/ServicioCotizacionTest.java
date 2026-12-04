package cl.usach.inkflow.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.AccesoDenegadoException;
import cl.usach.inkflow.dominio.Cliente;
import cl.usach.inkflow.dominio.Cotizacion;
import cl.usach.inkflow.dominio.EstadoTrabajo;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.dominio.TipoPrecio;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.ZonaCuerpo;
import cl.usach.inkflow.persistencia.Archivo;
import cl.usach.inkflow.servicio.ServicioCotizacion.SolicitudCotizacion;

/** CU01, CU02 y CU15. */
@PruebaDeIntegracion
@Transactional
class ServicioCotizacionTest {

    @Autowired
    ServicioCotizacion servicio;
    @Autowired
    DatosPrueba datos;

    Cliente camila;
    Personal juanPablo;

    @BeforeEach
    void preparar() {
        camila = datos.cliente("Camila Rojas");
        juanPablo = datos.tatuador();
    }

    private SolicitudCotizacion solicitud(String idea, ZonaCuerpo zona, Integer tamano, Long tatuador, List<Archivo> refs) {
        return new SolicitudCotizacion(idea, zona, tamano, tatuador, refs);
    }

    @Test
    void solicitarCreaElTrabajoEnEstadoSolicitadoConSusReferencias() {
        Trabajo t = servicio.solicitar(camila,
                solicitud("Golondrina tradicional", ZonaCuerpo.MANO, 8, juanPablo.getId(), List.of(DatosPrueba.jpg())));
        assertThat(t.getId()).isNotNull();
        assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.SOLICITADO);
        assertThat(t.getTatuador().getId()).isEqualTo(juanPablo.getId());
        assertThat(t.getReferencias()).hasSize(1);
    }

    @Test
    void sinIdeaIndicaCualDatoFalta() {
        assertThatThrownBy(() -> servicio.solicitar(camila,
                solicitud("   ", ZonaCuerpo.MANO, 8, juanPablo.getId(), List.of())))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("idea");
    }

    @Test
    void sinTatuadorIndicaCualDatoFalta() {
        assertThatThrownBy(() -> servicio.solicitar(camila, solicitud("Golondrina", ZonaCuerpo.MANO, 8, null, List.of())))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("tatuador");
    }

    /** Particiones del tamaño: [1, 100] válido; menor que 1, mayor que 100 o vacío, inválido. */
    @ParameterizedTest(name = "tamaño {0} cm es válido")
    @ValueSource(ints = { 1, 2, 50, 99, 100 })
    void aceptaTamanosEntre1Y100(int tamano) {
        Trabajo t = servicio.solicitar(camila, solicitud("Golondrina", ZonaCuerpo.MANO, tamano, juanPablo.getId(), List.of()));
        assertThat(t.getTamanoCm()).isEqualTo(tamano);
    }

    @ParameterizedTest(name = "tamaño {0} cm es inválido")
    @ValueSource(ints = { -5, 0, 101, 500 })
    void rechazaTamanosFueraDeRango(int tamano) {
        assertThatThrownBy(() -> servicio.solicitar(camila,
                solicitud("Golondrina", ZonaCuerpo.MANO, tamano, juanPablo.getId(), List.of())))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("tamaño");
    }

    @Test
    void rechazaElTamanoVacio() {
        assertThatThrownBy(() -> servicio.solicitar(camila,
                solicitud("Golondrina", ZonaCuerpo.MANO, null, juanPablo.getId(), List.of())))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("tamaño");
    }

    @Test
    void aceptaExactamenteCincoReferencias() {
        List<Archivo> cinco = Collections.nCopies(5, DatosPrueba.jpg());
        Trabajo t = servicio.solicitar(camila, solicitud("Golondrina", ZonaCuerpo.MANO, 8, juanPablo.getId(), cinco));
        assertThat(t.getReferencias()).hasSize(5);
    }

    @Test
    void rechazaMasDeCincoReferencias() {
        List<Archivo> seis = Collections.nCopies(6, DatosPrueba.jpg());
        assertThatThrownBy(() -> servicio.solicitar(camila, solicitud("Golondrina", ZonaCuerpo.MANO, 8, juanPablo.getId(), seis)))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("5");
    }

    @Test
    void elTatuadorSoloVeLasSolicitudesQueTieneAsignadas() {
        Personal otro = datos.tatuador();
        Trabajo mio = datos.solicitado(camila, juanPablo);
        datos.solicitado(camila, otro);
        datos.cotizado(camila, juanPablo);

        assertThat(servicio.solicitudesPendientes(juanPablo)).extracting(Trabajo::getId).containsExactly(mio.getId());
    }

    @Test
    void elTatuadorAsignadoRespondeYElTrabajoQuedaCotizado() {
        Trabajo t = datos.solicitado(camila, juanPablo);
        servicio.responder(juanPablo, t.getId(), new Cotizacion(TipoPrecio.CERRADO, 60_000, 1, 2.0, 20_000));
        assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.COTIZADO);
    }

    @Test
    void otroTatuadorNoPuedeResponderLaCotizacion() {
        Trabajo t = datos.solicitado(camila, juanPablo);
        Personal otro = datos.tatuador();
        assertThatThrownBy(() -> servicio.responder(otro, t.getId(), new Cotizacion(TipoPrecio.CERRADO, 60_000, 1, 2.0, 20_000)))
                .isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void elAbonoSugeridoEsElMinimoDeLaPolitica() {
        assertThat(servicio.abonoMinimo()).isEqualTo(20_000);
    }

    @Test
    void elClienteAceptaSuCotizacion() {
        Trabajo t = datos.cotizado(camila, juanPablo);
        servicio.aceptar(camila, t.getId());
        assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.ACEPTADO);
    }

    @Test
    void elClienteRechazaSuCotizacion() {
        Trabajo t = datos.cotizado(camila, juanPablo);
        servicio.rechazar(camila, t.getId());
        assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.CANCELADO);
    }

    @Test
    void otroClienteNoPuedeAceptarUnaCotizacionAjena() {
        Trabajo t = datos.cotizado(camila, juanPablo);
        Cliente diego = datos.cliente("Diego");
        assertThatThrownBy(() -> servicio.aceptar(diego, t.getId())).isInstanceOf(AccesoDenegadoException.class);
    }
}
