package cl.usach.inkflow.presentacion;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.dominio.Usuario;
import cl.usach.inkflow.servicio.ServicioAbono;

/**
 * CU03 Validar abono. RNF03: validar toma dos pasos (Abonos, Validar) y registrar un abono recibido por
 * otro medio, tres (ficha, Registrar abono, Guardar).
 */
@Controller
public class ControladorAbono {

    private final ServicioAbono servicio;
    private final UsuarioActual actual;
    private final Clock reloj;

    public ControladorAbono(ServicioAbono servicio, UsuarioActual actual, Clock reloj) {
        this.servicio = servicio;
        this.actual = actual;
        this.reloj = reloj;
    }

    /** CU03 pasos 1 y 2: cada comprobante con el valor acordado, los abonos anteriores y el saldo. */
    @GetMapping("/abonos")
    public String porValidar(Model model) {
        model.addAttribute("abonos", servicio.porValidar(actual.obtener()));
        return "abonos/pendientes";
    }

    @PostMapping("/abonos/{id}/validar")
    public String validar(@PathVariable Long id, RedirectAttributes flash) {
        servicio.validar(actual.obtener(), id);
        flash.addFlashAttribute("exito", "Abono validado. Si había una hora prerreservada, quedó confirmada.");
        return "redirect:/abonos";
    }

    @PostMapping("/abonos/{id}/rechazar")
    public String rechazar(@PathVariable Long id, @RequestParam(required = false) String motivo,
            RedirectAttributes flash) {
        servicio.rechazar(actual.obtener(), id, motivo);
        flash.addFlashAttribute("exito", "Comprobante rechazado. La hora prerreservada quedó libre.");
        return "redirect:/abonos";
    }

    /** CU03 1a / RF03.2. */
    @GetMapping("/trabajos/{id}/abonos/nuevo")
    public String registrarForm(@PathVariable Long id, Model model) {
        prepararRegistro(model, id);
        model.addAttribute("fecha", LocalDate.now(reloj));
        model.addAttribute("monto", servicio.trabajoPara(actual.obtener(), id).getCotizacion().getMontoAbono());
        return "abonos/registrar";
    }

    @PostMapping("/trabajos/{id}/abonos/nuevo")
    public String registrar(@PathVariable Long id, @RequestParam(required = false) Integer monto,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) MultipartFile comprobante, Model model, RedirectAttributes flash) {
        Usuario yo = actual.obtener();
        try {
            if (monto == null || fecha == null) {
                throw new ReglaNegocioException("Indica el monto y la fecha de la transferencia.");
            }
            servicio.registrar(yo, id, monto, fecha, Archivos.de(comprobante));
            flash.addFlashAttribute("exito", "Abono registrado y validado.");
            return "redirect:/trabajos/" + id;
        } catch (ReglaNegocioException e) {
            prepararRegistro(model, id);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("monto", monto);
            model.addAttribute("fecha", fecha);
            return "abonos/registrar";
        }
    }

    private void prepararRegistro(Model model, Long id) {
        model.addAttribute("t", servicio.trabajoPara(actual.obtener(), id));
        model.addAttribute("hoy", LocalDate.now(reloj));
    }
}
