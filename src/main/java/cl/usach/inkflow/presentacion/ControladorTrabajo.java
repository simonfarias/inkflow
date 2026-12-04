package cl.usach.inkflow.presentacion;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import cl.usach.inkflow.dominio.EstadoTrabajo;
import cl.usach.inkflow.dominio.Rol;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.Usuario;
import cl.usach.inkflow.persistencia.Archivo;
import cl.usach.inkflow.servicio.ServicioTrabajo;

/** CU13 Consultar ficha del trabajo: lista con búsqueda y filtro, ficha según el rol y archivos protegidos. */
@Controller
public class ControladorTrabajo {

    private final ServicioTrabajo servicio;
    private final UsuarioActual actual;
    private final Clock reloj;

    public ControladorTrabajo(ServicioTrabajo servicio, UsuarioActual actual, Clock reloj) {
        this.servicio = servicio;
        this.actual = actual;
        this.reloj = reloj;
    }

    /** CU13 pasos 1 y 2 (RF13.2 a RF13.4). */
    @GetMapping("/trabajos")
    public String lista(@RequestParam(required = false) String q, @RequestParam(required = false) EstadoTrabajo estado,
            Model model) {
        Usuario yo = actual.obtener();
        model.addAttribute("trabajos", servicio.trabajosVisibles(yo, q, estado));
        model.addAttribute("q", q);
        model.addAttribute("estado", estado);
        model.addAttribute("estados", EstadoTrabajo.values());
        model.addAttribute("filtrando", (q != null && !q.isBlank()) || estado != null);
        return "trabajos/lista";
    }

    /** CU13 pasos 3 y 4: ficha completa para el personal, reducida para el cliente (RF13.1, RF13.3). */
    @GetMapping("/trabajos/{id}")
    public String ficha(@PathVariable Long id, Model model) {
        Usuario yo = actual.obtener();
        Trabajo t = servicio.fichaPara(yo, id);
        boolean asignado = yo.tieneRol(Rol.TATUADOR) && t.getTatuador().esElMismoQue(yo);
        model.addAttribute("t", t);
        model.addAttribute("proxima", servicio.proximaSesion(t).orElse(null));
        model.addAttribute("esAsignado", asignado);
        model.addAttribute("puedeAbonos", asignado || yo.tieneRol(Rol.RECEPCION));
        model.addAttribute("puedeSesiones", yo.esCliente() || asignado || yo.tieneRol(Rol.RECEPCION));
        model.addAttribute("puedeVerArchivos", yo.esCliente() || asignado || yo.tieneRol(Rol.RECEPCION));
        model.addAttribute("puedeVerCuestionario", servicio.puedeVerCuestionario(yo, t));
        model.addAttribute("ahora", LocalDateTime.now(reloj));
        return "trabajos/ficha";
    }

    /** RF13.5 y RNF01: cada visita queda registrada. */
    @GetMapping("/trabajos/{id}/cuestionario")
    public String cuestionario(@PathVariable Long id, Model model) {
        Usuario yo = actual.obtener();
        model.addAttribute("cuestionario", servicio.cuestionarioPara(yo, id));
        model.addAttribute("t", servicio.fichaPara(yo, id));
        return "trabajos/cuestionario";
    }

    /** RNF07: las imágenes y comprobantes solo se sirven aquí, después de revisar permisos. */
    @GetMapping("/trabajos/{id}/archivos/{ruta}")
    public ResponseEntity<byte[]> archivo(@PathVariable Long id, @PathVariable String ruta) {
        Archivo a = servicio.archivoPara(actual.obtener(), id, ruta);
        MediaType tipo = a.tipoContenido() == null ? MediaType.APPLICATION_OCTET_STREAM
                : MediaType.parseMediaType(a.tipoContenido());
        return ResponseEntity.ok()
                .contentType(tipo)
                .cacheControl(CacheControl.noStore())
                .header("X-Content-Type-Options", "nosniff")
                .body(a.contenido());
    }
}
