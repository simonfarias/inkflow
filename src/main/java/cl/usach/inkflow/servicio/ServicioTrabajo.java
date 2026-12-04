package cl.usach.inkflow.servicio;

import static cl.usach.inkflow.servicio.ReglasDeAcceso.exigir;
import static cl.usach.inkflow.servicio.ReglasDeAcceso.puedeGestionarSesiones;
import static cl.usach.inkflow.servicio.ReglasDeAcceso.puedeVer;

import java.text.Normalizer;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.AccesoDenegadoException;
import cl.usach.inkflow.dominio.CuestionarioSalud;
import cl.usach.inkflow.dominio.EstadoTrabajo;
import cl.usach.inkflow.dominio.NoEncontradoException;
import cl.usach.inkflow.dominio.Rol;
import cl.usach.inkflow.dominio.Sesion;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.Usuario;
import cl.usach.inkflow.persistencia.AlmacenArchivos;
import cl.usach.inkflow.persistencia.Archivo;
import cl.usach.inkflow.persistencia.TrabajoRepositorio;

/** CU13 Consultar ficha del trabajo (RF13) con las reglas de privacidad RNF01, RNF04 y RNF07. */
@Service
@Transactional(readOnly = true)
public class ServicioTrabajo {

    private final TrabajoRepositorio trabajos;
    private final ServicioAuditoria auditoria;
    private final AlmacenArchivos almacen;
    private final Clock reloj;

    public ServicioTrabajo(TrabajoRepositorio trabajos, ServicioAuditoria auditoria, AlmacenArchivos almacen,
            Clock reloj) {
        this.trabajos = trabajos;
        this.auditoria = auditoria;
        this.almacen = almacen;
        this.reloj = reloj;
    }

    /** RF13.2, RF13.3 y RF13.4: los trabajos que el usuario puede ver, con búsqueda y filtro. */
    public List<Trabajo> trabajosVisibles(Usuario u, String textoCliente, EstadoTrabajo estado) {
        List<Trabajo> base;
        if (u.esCliente()) {
            base = trabajos.findByClienteIdOrderByFechaSolicitudDesc(u.getId());
        } else if (u.tieneRol(Rol.RECEPCION) || u.tieneRol(Rol.DUENO)) {
            base = trabajos.findAllByOrderByFechaSolicitudDesc();
        } else if (u.tieneRol(Rol.TATUADOR)) {
            base = trabajos.findByTatuadorIdOrderByFechaSolicitudDesc(u.getId());
        } else {
            base = List.of();
        }
        String buscado = normalizar(textoCliente);
        return base.stream()
                .filter(t -> estado == null || t.getEstado() == estado)
                .filter(t -> buscado.isEmpty() || normalizar(t.getCliente().getNombre()).contains(buscado))
                .toList();
    }

    /** CU13 paso 4; 4a: niega el acceso a un trabajo ajeno aunque se abra con un enlace. */
    public Trabajo fichaPara(Usuario u, Long idTrabajo) {
        Trabajo t = trabajos.buscarPorId(idTrabajo);
        exigir(puedeVer(u, t));
        return t;
    }

    public Optional<Sesion> proximaSesion(Trabajo t) {
        return t.proximaSesion(LocalDateTime.now(reloj));
    }

    /** RF13.5: el cuestionario solo aparece a quienes autoriza RNF01. */
    public boolean puedeVerCuestionario(Usuario u, Trabajo t) {
        return t.getConsentimiento() != null && t.getConsentimiento().getCuestionario().puedeVerlo(u);
    }

    /** RNF01: cada acceso al cuestionario queda registrado con usuario, fecha y hora. */
    @Transactional
    public CuestionarioSalud cuestionarioPara(Usuario u, Long idTrabajo) {
        Trabajo t = fichaPara(u, idTrabajo);
        if (t.getConsentimiento() == null) {
            throw new NoEncontradoException("el cuestionario de salud de este trabajo");
        }
        CuestionarioSalud c = t.getConsentimiento().getCuestionario();
        if (!c.puedeVerlo(u)) {
            throw new AccesoDenegadoException("El cuestionario de salud solo lo ven el tatuador asignado y el dueño.");
        }
        auditoria.registrarAcceso(u, "Cuestionario de salud del trabajo " + idTrabajo);
        return c;
    }

    /**
     * RNF07: referencias y comprobantes solo para su cliente, su tatuador y la recepción, y solo si el
     * archivo pertenece a ese trabajo (así una ruta inventada no sirve para leer otro archivo).
     */
    public Archivo archivoPara(Usuario u, Long idTrabajo, String ruta) {
        Trabajo t = trabajos.buscarPorId(idTrabajo);
        exigir(puedeGestionarSesiones(u, t));
        if (ruta == null || !t.tieneArchivo(ruta)) {
            throw new AccesoDenegadoException("Ese archivo no pertenece a este trabajo.");
        }
        return almacen.leer(ruta);
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase(Locale.ROOT).trim();
    }
}
