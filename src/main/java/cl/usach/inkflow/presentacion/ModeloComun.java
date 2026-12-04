package cl.usach.inkflow.presentacion;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.support.RequestContextUtils;

import cl.usach.inkflow.dominio.AccesoDenegadoException;
import cl.usach.inkflow.dominio.NoEncontradoException;
import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.dominio.Rol;
import cl.usach.inkflow.dominio.Usuario;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Datos que usan todas las vistas (quién está conectado y su rol, para armar el menú) y manejo
 * común de errores: un error de regla de negocio en un formulario vuelve a la misma pantalla con el
 * mensaje (principio de recuperabilidad), y un acceso indebido muestra una página 403 (RNF04).
 */
@ControllerAdvice
public class ModeloComun {

    private final UsuarioActual actual;

    public ModeloComun(UsuarioActual actual) {
        this.actual = actual;
    }

    @ModelAttribute
    public void agregarUsuario(Model model) {
        Usuario yo = actual.obtenerSiHay();
        model.addAttribute("yo", yo);
        model.addAttribute("esCliente", yo != null && yo.esCliente());
        model.addAttribute("esTatuador", yo != null && yo.tieneRol(Rol.TATUADOR));
        model.addAttribute("esRecepcion", yo != null && yo.tieneRol(Rol.RECEPCION));
        model.addAttribute("esDueno", yo != null && yo.tieneRol(Rol.DUENO));
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public String reglaDeNegocio(ReglaNegocioException e, HttpServletRequest req, Model model) {
        return volverConMensaje(e.getMessage(), req, model);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String archivoMuyGrande(HttpServletRequest req, Model model) {
        return volverConMensaje("Un archivo pesa más de 10 MB. Elige uno más liviano.", req, model);
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public String accesoDenegado(AccesoDenegadoException e, HttpServletResponse resp, Model model) {
        resp.setStatus(HttpStatus.FORBIDDEN.value());
        agregarUsuario(model);
        model.addAttribute("titulo", "Sin acceso");
        model.addAttribute("mensaje", e.getMessage());
        return "error";
    }

    @ExceptionHandler(NoEncontradoException.class)
    public String noEncontrado(NoEncontradoException e, HttpServletResponse resp, Model model) {
        resp.setStatus(HttpStatus.NOT_FOUND.value());
        agregarUsuario(model);
        model.addAttribute("titulo", "No encontrado");
        model.addAttribute("mensaje", e.getMessage());
        return "error";
    }

    /** En un POST vuelve a la pantalla anterior con el aviso; en un GET muestra la página de error. */
    private String volverConMensaje(String mensaje, HttpServletRequest req, Model model) {
        String anterior = rutaLocal(req.getHeader("Referer"));
        if ("POST".equals(req.getMethod()) && anterior != null) {
            RequestContextUtils.getOutputFlashMap(req).put("error", mensaje);
            return "redirect:" + anterior;
        }
        agregarUsuario(model);
        model.addAttribute("titulo", "No se pudo completar");
        model.addAttribute("mensaje", mensaje);
        return "error";
    }

    /** Solo la ruta y la consulta del Referer, para no redirigir nunca a otro sitio. */
    private static String rutaLocal(String referer) {
        if (referer == null) {
            return null;
        }
        try {
            URI uri = URI.create(referer);
            String ruta = uri.getRawPath();
            if (ruta == null || !ruta.startsWith("/") || ruta.startsWith("//")) {
                return null;
            }
            return uri.getRawQuery() == null ? ruta : ruta + "?" + uri.getRawQuery();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
