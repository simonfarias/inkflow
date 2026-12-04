package cl.usach.inkflow.presentacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.EstadoSesion;
import cl.usach.inkflow.dominio.Sesion;
import cl.usach.inkflow.persistencia.SesionRepositorio;
import cl.usach.inkflow.persistencia.UsuarioRepositorio;

/**
 * Prueba de humo de la capa de presentación: con los datos de demostración, cada pantalla del prototipo
 * se dibuja sin errores para el rol que la usa, y las que no le corresponden quedan bloqueadas (RNF04).
 * Las plantillas Thymeleaf solo fallan al dibujarse, así que esta prueba las cubre.
 * Trabajos de la demo: 1 manga (Camila), 2 golondrina (Camila), 3 rosa (Diego), 4 lettering (Diego),
 * 5 mandala (Camila, prerreservada).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "inkflow.datos-demo=true")
@Transactional
class PantallasTest {

    private static final String CAMILA = "camila@inkflow.cl";
    private static final String DIEGO = "diego@inkflow.cl";
    private static final String JUAN_PABLO = "juanpablo@alterego.cl";
    private static final String RECEPCION = "recepcion@alterego.cl";
    private static final String DUENO = "dueno@alterego.cl";

    @Autowired
    MockMvc mvc;

    @Autowired
    UserDetailsService usuarios;

    @Autowired
    SesionRepositorio sesiones;

    @Autowired
    UsuarioRepositorio cuentas;

    @Test
    void elClienteVeSusPantallas() throws Exception {
        Long prerreservada = sesionDelTrabajo(5L);
        abre(CAMILA, "/trabajos");
        abre(CAMILA, "/trabajos?q=manga&estado=ACEPTADO");
        abre(CAMILA, "/trabajos/nuevo");
        abre(CAMILA, "/trabajos/1");
        abre(CAMILA, "/trabajos/2");
        abre(CAMILA, "/trabajos/5");
        abre(CAMILA, "/trabajos/1/reservar");
        abre(CAMILA, "/trabajos/1/reservar?semana=" + LocalDate.now().plusWeeks(1));
        abre(CAMILA, "/sesiones/" + prerreservada + "/cancelar");
        abre(CAMILA, "/sesiones/" + prerreservada + "/reagendar");
    }

    @Test
    void elClienteVeLaCotizacionYElAvisoDeMenosDe48Horas() throws Exception {
        Long manana = sesionDelTrabajo(3L);
        abre(DIEGO, "/trabajos/4");
        abre(DIEGO, "/trabajos/4/rechazar");
        abre(DIEGO, "/trabajos/3");
        mvc.perform(como(DIEGO, "/sesiones/" + manana + "/cancelar"))
                .andExpect(status().isOk())
                .andExpect(content().string(Matchers.containsString("pierdes el abono")));
    }

    @Test
    void elTatuadorVeSusPantallas() throws Exception {
        abre(JUAN_PABLO, "/trabajos");
        abre(JUAN_PABLO, "/solicitudes");
        abre(JUAN_PABLO, "/solicitudes/2");
        abre(JUAN_PABLO, "/disponibilidad");
        abre(JUAN_PABLO, "/disponibilidad?semana=" + LocalDate.now().plusWeeks(1));
        abre(JUAN_PABLO, "/trabajos/3");
        abre(JUAN_PABLO, "/trabajos/3/cuestionario");
        abre(JUAN_PABLO, "/abonos");
        abre(JUAN_PABLO, "/trabajos/1/abonos/nuevo");
    }

    @Test
    void recepcionYDuenoVenSusPantallas() throws Exception {
        abre(RECEPCION, "/trabajos");
        abre(RECEPCION, "/abonos");
        abre(RECEPCION, "/trabajos/3");
        abre(RECEPCION, "/trabajos/5");
        abre(RECEPCION, "/trabajos/5/abonos/nuevo");
        abre(DUENO, "/trabajos");
        abre(DUENO, "/trabajos/3/cuestionario");
    }

    @Test
    void cadaRolQuedaFueraDeLoQueNoLeCorresponde() throws Exception {
        prohibido(CAMILA, "/trabajos/3");            // ficha de otro cliente
        prohibido(CAMILA, "/solicitudes");           // pantalla de tatuador
        prohibido(CAMILA, "/abonos");
        prohibido(DIEGO, "/trabajos/3/cuestionario"); // RF13.5: ni el propio cliente lo consulta aquí
        prohibido(RECEPCION, "/trabajos/3/cuestionario");
        prohibido(RECEPCION, "/disponibilidad");
        prohibido(JUAN_PABLO, "/trabajos/nuevo");
    }

    /** RNF04: ninguna contraseña queda en texto plano; se guardan con BCrypt. */
    @Test
    void lasContrasenasSeGuardanConHash() {
        assertThat(cuentas.findAll()).isNotEmpty().allSatisfy(u -> {
            assertThat(u.getHashClave()).startsWith("$2").isNotEqualTo("inkflow123");
        });
    }

    @Test
    void sinSesionSeVaAlIngreso() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/trabajos")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // ------------------------------------------------------------------ apoyo

    private MockHttpServletRequestBuilder como(String correo, String url) {
        return get(url).with(user(usuarios.loadUserByUsername(correo)));
    }

    private void abre(String correo, String url) throws Exception {
        mvc.perform(como(correo, url)).andExpect(status().isOk());
    }

    private void prohibido(String correo, String url) throws Exception {
        mvc.perform(como(correo, url)).andExpect(status().isForbidden());
    }

    private Long sesionDelTrabajo(Long idTrabajo) {
        return sesiones.findAll().stream()
                .filter(s -> s.getTrabajo().getId().equals(idTrabajo))
                .filter(s -> s.getEstado() != EstadoSesion.CANCELADA)
                .map(Sesion::getId)
                .findFirst().orElseThrow();
    }
}
