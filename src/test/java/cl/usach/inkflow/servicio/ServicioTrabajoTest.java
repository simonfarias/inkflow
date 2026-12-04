package cl.usach.inkflow.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.AccesoDenegadoException;
import cl.usach.inkflow.dominio.Cliente;
import cl.usach.inkflow.dominio.EstadoTrabajo;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.Rol;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.persistencia.RegistroAccesoRepositorio;

/** CU13 Consultar ficha del trabajo (RF13, RNF01, RNF04, RNF07). */
@PruebaDeIntegracion
@Transactional
class ServicioTrabajoTest {

    @Autowired
    ServicioTrabajo servicio;
    @Autowired
    ServicioCotizacion cotizaciones;
    @Autowired
    RegistroAccesoRepositorio registros;
    @Autowired
    DatosPrueba datos;

    Cliente camila;
    Cliente diego;
    Personal juanPablo;
    Personal valentina;
    Personal recepcion;
    Trabajo deCamila;
    Trabajo deDiego;

    @BeforeEach
    void preparar() {
        camila = datos.cliente("Camila Rojas");
        diego = datos.cliente("Diego Soto");
        juanPablo = datos.tatuador();
        valentina = datos.tatuador();
        recepcion = datos.recepcion();
        deCamila = datos.aceptado(camila, juanPablo);
        deDiego = datos.solicitado(diego, valentina);
    }

    @Test
    void laRecepcionVeTodosLosTrabajos() {
        assertThat(servicio.trabajosVisibles(recepcion, null, null)).extracting(Trabajo::getId)
                .contains(deCamila.getId(), deDiego.getId());
    }

    @Test
    void elTatuadorSoloVeSusTrabajos() {
        assertThat(servicio.trabajosVisibles(juanPablo, null, null)).extracting(Trabajo::getId)
                .containsExactly(deCamila.getId());
    }

    @Test
    void elClienteSoloVeSusTrabajos() {
        assertThat(servicio.trabajosVisibles(diego, null, null)).extracting(Trabajo::getId)
                .containsExactly(deDiego.getId());
    }

    @Test
    void seBuscaPorNombreDelClienteSinImportarMayusculas() {
        assertThat(servicio.trabajosVisibles(recepcion, "camila", null)).extracting(Trabajo::getId)
                .contains(deCamila.getId())
                .doesNotContain(deDiego.getId());
    }

    @Test
    void seFiltraPorEstado() {
        assertThat(servicio.trabajosVisibles(recepcion, null, EstadoTrabajo.SOLICITADO)).extracting(Trabajo::getId)
                .contains(deDiego.getId())
                .doesNotContain(deCamila.getId());
    }

    @Test
    void elTatuadorAsignadoYLaRecepcionAbrenLaFicha() {
        assertThat(servicio.fichaPara(juanPablo, deCamila.getId()).getId()).isEqualTo(deCamila.getId());
        assertThat(servicio.fichaPara(recepcion, deCamila.getId()).getId()).isEqualTo(deCamila.getId());
        assertThat(servicio.fichaPara(camila, deCamila.getId()).getId()).isEqualTo(deCamila.getId());
    }

    @Test
    void nadieAbreUnaFichaAjenaAunqueTengaElEnlace() {
        assertThatThrownBy(() -> servicio.fichaPara(diego, deCamila.getId())).isInstanceOf(AccesoDenegadoException.class);
        assertThatThrownBy(() -> servicio.fichaPara(valentina, deCamila.getId())).isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void elTatuadorAsignadoVeElCuestionarioYQuedaRegistrado() {
        datos.conConsentimiento(deCamila);
        long antes = registros.count();

        var cuestionario = servicio.cuestionarioPara(juanPablo, deCamila.getId());

        assertThat(cuestionario.getRespuestas()).containsKey("Alergias");
        assertThat(registros.count()).isEqualTo(antes + 1);
    }

    @Test
    void elDuenoVeElCuestionario() {
        datos.conConsentimiento(deCamila);
        Personal dueno = datos.personal("Dueño", Rol.DUENO);
        assertThat(servicio.cuestionarioPara(dueno, deCamila.getId())).isNotNull();
    }

    @Test
    void laRecepcionNoVeElCuestionarioDeSalud() {
        datos.conConsentimiento(deCamila);
        assertThatThrownBy(() -> servicio.cuestionarioPara(recepcion, deCamila.getId()))
                .isInstanceOf(AccesoDenegadoException.class);
        assertThat(servicio.puedeVerCuestionario(recepcion, deCamila)).isFalse();
    }

    @Test
    void elClienteNoVeArchivosDeOtroTrabajo() {
        Trabajo conReferencia = cotizaciones.solicitar(camila, new ServicioCotizacion.SolicitudCotizacion(
                "Golondrina", cl.usach.inkflow.dominio.ZonaCuerpo.MANO, 5, juanPablo.getId(),
                java.util.List.of(DatosPrueba.png())));
        String ruta = conReferencia.getReferencias().get(0);

        assertThat(servicio.archivoPara(camila, conReferencia.getId(), ruta).contenido()).isNotEmpty();
        assertThatThrownBy(() -> servicio.archivoPara(diego, conReferencia.getId(), ruta))
                .isInstanceOf(AccesoDenegadoException.class);
    }

    @Test
    void noSeSirveUnArchivoQueNoEsDelTrabajo() {
        assertThatThrownBy(() -> servicio.archivoPara(camila, deCamila.getId(), "../../etc/passwd"))
                .isInstanceOf(AccesoDenegadoException.class);
    }
}
