package cl.usach.inkflow.servicio;

import static cl.usach.inkflow.servicio.ReglasDeAcceso.comoCliente;
import static cl.usach.inkflow.servicio.ReglasDeAcceso.comoTatuador;
import static cl.usach.inkflow.servicio.ReglasDeAcceso.esElCliente;
import static cl.usach.inkflow.servicio.ReglasDeAcceso.esElTatuadorAsignado;
import static cl.usach.inkflow.servicio.ReglasDeAcceso.exigir;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.Cliente;
import cl.usach.inkflow.dominio.Cotizacion;
import cl.usach.inkflow.dominio.EstadoTrabajo;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.dominio.Rol;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.Usuario;
import cl.usach.inkflow.dominio.ZonaCuerpo;
import cl.usach.inkflow.persistencia.AlmacenArchivos;
import cl.usach.inkflow.persistencia.Archivo;
import cl.usach.inkflow.persistencia.TrabajoRepositorio;
import cl.usach.inkflow.persistencia.UsuarioRepositorio;
import cl.usach.inkflow.servicio.ValidadorArchivos.Uso;

/** CU01 Solicitar cotización, CU02 Responder cotización y CU15 Aceptar o rechazar cotización. */
@Service
@Transactional
public class ServicioCotizacion {

    /** Datos del formulario de CU01. Los campos pueden venir vacíos: el servicio dice cuál falta (RF01.3). */
    public record SolicitudCotizacion(String idea, ZonaCuerpo zona, Integer tamanoCm, Long idTatuador,
            List<Archivo> referencias) {
    }

    public static final int MAX_LARGO_IDEA = 2000;

    private final TrabajoRepositorio trabajos;
    private final UsuarioRepositorio usuarios;
    private final AlmacenArchivos almacen;
    private final ServicioEstudio estudio;
    private final Clock reloj;

    public ServicioCotizacion(TrabajoRepositorio trabajos, UsuarioRepositorio usuarios, AlmacenArchivos almacen,
            ServicioEstudio estudio, Clock reloj) {
        this.trabajos = trabajos;
        this.usuarios = usuarios;
        this.almacen = almacen;
        this.estudio = estudio;
        this.reloj = reloj;
    }

    /** RF01: crea el trabajo en estado Solicitado (RF01.2) o indica qué dato falta (RF01.3). */
    public Trabajo solicitar(Usuario u, SolicitudCotizacion s) {
        Cliente cliente = comoCliente(u);
        if (s.idea() == null || s.idea().isBlank()) {
            throw new ReglaNegocioException("Falta describir tu idea.");
        }
        if (s.idea().length() > MAX_LARGO_IDEA) {
            throw new ReglaNegocioException("La idea puede tener hasta " + MAX_LARGO_IDEA + " caracteres.");
        }
        if (s.zona() == null) {
            throw new ReglaNegocioException("Falta elegir la zona del cuerpo.");
        }
        if (s.tamanoCm() == null) {
            throw new ReglaNegocioException("Falta indicar el tamaño aproximado.");
        }
        if (s.tamanoCm() < Trabajo.TAMANO_MIN_CM || s.tamanoCm() > Trabajo.TAMANO_MAX_CM) {
            throw new ReglaNegocioException("El tamaño debe estar entre " + Trabajo.TAMANO_MIN_CM + " y "
                    + Trabajo.TAMANO_MAX_CM + " cm.");
        }
        if (s.idTatuador() == null) {
            throw new ReglaNegocioException("Falta elegir el tatuador.");
        }
        Personal tatuador = usuarios.findById(s.idTatuador())
                .filter(p -> p.tieneRol(Rol.TATUADOR) && p.isActivo())
                .map(Personal.class::cast)
                .orElseThrow(() -> new ReglaNegocioException("El tatuador elegido no está disponible."));
        if (!cliente.esMayorDeEdad(LocalDate.now(reloj))) {
            throw new ReglaNegocioException("El estudio solo atiende a mayores de 18 años."); // RN09
        }
        List<Archivo> referencias = s.referencias() == null ? List.of()
                : s.referencias().stream().filter(a -> a != null && a.tamano() > 0).toList();
        if (referencias.size() > Trabajo.MAX_REFERENCIAS) {
            throw new ReglaNegocioException("Puedes adjuntar hasta " + Trabajo.MAX_REFERENCIAS + " imágenes de referencia.");
        }
        // Se revisan todas antes de guardar alguna, para no dejar archivos sueltos si una falla (CU01 3a).
        referencias.forEach(a -> ValidadorArchivos.validar(a, Uso.REFERENCIA));

        Trabajo t = new Trabajo(cliente, tatuador, s.idea().trim(), s.zona(), s.tamanoCm(), LocalDateTime.now(reloj));
        referencias.forEach(a -> t.agregarReferencia(almacen.guardar(a)));
        return trabajos.guardar(t);
    }

    @Transactional(readOnly = true)
    public List<Personal> tatuadores() {
        return usuarios.personalActivoConRol(Rol.TATUADOR);
    }

    /** RF02.1: solicitudes pendientes del tatuador, de la más antigua a la más nueva. */
    @Transactional(readOnly = true)
    public List<Trabajo> solicitudesPendientes(Usuario u) {
        Personal tatuador = comoTatuador(u);
        return trabajos.findByTatuadorIdAndEstadoOrderByFechaSolicitudAsc(tatuador.getId(), EstadoTrabajo.SOLICITADO);
    }

    /** Solicitud que el tatuador va a responder; solo la suya. */
    @Transactional(readOnly = true)
    public Trabajo solicitudPara(Usuario u, Long idTrabajo) {
        Personal tatuador = comoTatuador(u);
        Trabajo t = trabajos.buscarPorId(idTrabajo);
        exigir(esElTatuadorAsignado(tatuador, t));
        return t;
    }

    /** RF02.2 y RF02.3. */
    public void responder(Usuario u, Long idTrabajo, Cotizacion cotizacion) {
        Trabajo t = solicitudPara(u, idTrabajo);
        t.cotizar(cotizacion, abonoMinimo());
    }

    /** Monto con que se precarga el abono en el formulario de CU02 (paso 4). */
    @Transactional(readOnly = true)
    public int abonoMinimo() {
        return estudio.politica().getAbonoMinimo();
    }

    /** RF15.2. */
    public void aceptar(Usuario u, Long idTrabajo) {
        delCliente(u, idTrabajo).aceptarCotizacion();
    }

    /** RF15.3. */
    public void rechazar(Usuario u, Long idTrabajo) {
        delCliente(u, idTrabajo).rechazarCotizacion();
    }

    private Trabajo delCliente(Usuario u, Long idTrabajo) {
        Cliente c = comoCliente(u);
        Trabajo t = trabajos.buscarPorId(idTrabajo);
        exigir(esElCliente(c, t));
        return t;
    }
}
