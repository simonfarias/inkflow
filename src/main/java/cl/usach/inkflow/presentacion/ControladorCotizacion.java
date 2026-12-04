package cl.usach.inkflow.presentacion;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import cl.usach.inkflow.dominio.Cotizacion;
import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.dominio.TipoPrecio;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.Usuario;
import cl.usach.inkflow.dominio.ZonaCuerpo;
import cl.usach.inkflow.servicio.ServicioCotizacion;
import cl.usach.inkflow.servicio.ServicioCotizacion.SolicitudCotizacion;

/** CU01 Solicitar cotización, CU02 Responder cotización y CU15 Aceptar o rechazar cotización. */
@Controller
public class ControladorCotizacion {

    private final ServicioCotizacion servicio;
    private final UsuarioActual actual;

    public ControladorCotizacion(ServicioCotizacion servicio, UsuarioActual actual) {
        this.servicio = servicio;
        this.actual = actual;
    }

    // ------------------------------------------------------------------ CU01 (cliente)

    @GetMapping("/trabajos/nuevo")
    public String nueva(Model model) {
        prepararSolicitud(model);
        return "cotizaciones/nueva";
    }

    /** CU01 paso 4; 3a y 4a: si algo falla, se indica qué y se conservan los datos escritos. */
    @PostMapping("/trabajos/nuevo")
    public String solicitar(@RequestParam(required = false) String idea, @RequestParam(required = false) ZonaCuerpo zona,
            @RequestParam(required = false) Integer tamanoCm, @RequestParam(required = false) Long idTatuador,
            @RequestParam(required = false) List<MultipartFile> referencias, Model model, RedirectAttributes flash) {
        try {
            Trabajo t = servicio.solicitar(actual.obtener(),
                    new SolicitudCotizacion(idea, zona, tamanoCm, idTatuador, Archivos.de(referencias)));
            flash.addFlashAttribute("exito", "Listo: tu solicitud quedó enviada a " + t.getTatuador().getNombreCorto() + ".");
            return "redirect:/trabajos/" + t.getId();
        } catch (ReglaNegocioException e) {
            prepararSolicitud(model);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("idea", idea);
            model.addAttribute("zona", zona);
            model.addAttribute("tamanoCm", tamanoCm);
            model.addAttribute("idTatuador", idTatuador);
            return "cotizaciones/nueva";
        }
    }

    private void prepararSolicitud(Model model) {
        model.addAttribute("tatuadores", servicio.tatuadores());
        model.addAttribute("zonas", ZonaCuerpo.values());
    }

    // ------------------------------------------------------------------ CU02 (tatuador)

    @GetMapping("/solicitudes")
    public String solicitudes(Model model) {
        model.addAttribute("solicitudes", servicio.solicitudesPendientes(actual.obtener()));
        return "cotizaciones/solicitudes";
    }

    @GetMapping("/solicitudes/{id}")
    public String responderForm(@PathVariable Long id, Model model) {
        Trabajo t = servicio.solicitudPara(actual.obtener(), id);
        prepararRespuesta(model, t);
        model.addAttribute("tipoPrecio", TipoPrecio.CERRADO);
        model.addAttribute("sesiones", 1);
        model.addAttribute("montoAbono", servicio.abonoMinimo()); // CU02 paso 4: abono precargado
        return "cotizaciones/responder";
    }

    @PostMapping("/solicitudes/{id}")
    public String responder(@PathVariable Long id, @RequestParam(required = false) TipoPrecio tipoPrecio,
            @RequestParam(required = false) Integer valor, @RequestParam(required = false) Integer sesiones,
            @RequestParam(required = false) Double duracionHoras, @RequestParam(required = false) Integer montoAbono,
            Model model, RedirectAttributes flash) {
        Usuario yo = actual.obtener();
        try {
            if (tipoPrecio == null || valor == null || sesiones == null || duracionHoras == null || montoAbono == null) {
                throw new ReglaNegocioException("Completa el tipo de precio, el valor, las sesiones, la duración y el abono.");
            }
            servicio.responder(yo, id, new Cotizacion(tipoPrecio, valor, sesiones, duracionHoras, montoAbono));
            flash.addFlashAttribute("exito", "Cotización enviada. El cliente ya puede verla en su ficha.");
            return "redirect:/trabajos/" + id;
        } catch (ReglaNegocioException e) { // CU02 5a: indica el error y vuelve al paso 4
            prepararRespuesta(model, servicio.solicitudPara(yo, id));
            model.addAttribute("error", e.getMessage());
            model.addAttribute("tipoPrecio", tipoPrecio);
            model.addAttribute("valor", valor);
            model.addAttribute("sesiones", sesiones);
            model.addAttribute("duracionHoras", duracionHoras);
            model.addAttribute("montoAbono", montoAbono);
            return "cotizaciones/responder";
        }
    }

    private void prepararRespuesta(Model model, Trabajo t) {
        model.addAttribute("t", t);
        model.addAttribute("tipos", TipoPrecio.values());
        model.addAttribute("abonoMinimo", servicio.abonoMinimo());
        model.addAttribute("maxSesiones", Cotizacion.MAX_SESIONES);
        model.addAttribute("maxHoras", (int) Cotizacion.MAX_HORAS_SESION);
    }

    // ------------------------------------------------------------------ CU15 (cliente)

    @PostMapping("/trabajos/{id}/aceptar")
    public String aceptar(@PathVariable Long id, RedirectAttributes flash) {
        servicio.aceptar(actual.obtener(), id);
        flash.addFlashAttribute("exito", "Aceptaste la cotización. Ya puedes reservar tu sesión.");
        return "redirect:/trabajos/" + id;
    }

    /** CU15 3a: antes de rechazar, el sistema pide confirmación. */
    @GetMapping("/trabajos/{id}/rechazar")
    public String confirmarRechazo(@PathVariable Long id, Model model) {
        model.addAttribute("id", id);
        return "cotizaciones/rechazar";
    }

    @PostMapping("/trabajos/{id}/rechazar")
    public String rechazar(@PathVariable Long id, RedirectAttributes flash) {
        servicio.rechazar(actual.obtener(), id);
        flash.addFlashAttribute("exito", "Rechazaste la cotización. El trabajo quedó cancelado.");
        return "redirect:/trabajos/" + id;
    }
}
