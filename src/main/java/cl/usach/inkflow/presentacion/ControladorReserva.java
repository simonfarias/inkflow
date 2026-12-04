package cl.usach.inkflow.presentacion;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import cl.usach.inkflow.dominio.Bloque;
import cl.usach.inkflow.dominio.BloqueNoDisponibleException;
import cl.usach.inkflow.dominio.EstadoSesion;
import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.dominio.Sesion;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.Usuario;
import cl.usach.inkflow.servicio.ServicioEstudio;
import cl.usach.inkflow.servicio.ServicioReserva;
import cl.usach.inkflow.servicio.ServicioTrabajo;

/**
 * CU07 Reservar sesión en tres pantallas, como en los wireframes del LAB4: (B) elegir la hora y aceptar
 * las condiciones, (C) confirmar y, si no hay abono vigente, subir el comprobante (CU18). Y CU08 Cancelar o
 * reagendar, con el aviso de RN06 antes de confirmar. Cambio 1 del LAB4: el controlador solo traduce la
 * solicitud web; la regla y la transacción están en ServicioReserva.
 */
@Controller
public class ControladorReserva {

    private final ServicioReserva servicio;
    private final ServicioTrabajo trabajos;
    private final ServicioEstudio estudio;
    private final UsuarioActual actual;
    private final Clock reloj;

    public ControladorReserva(ServicioReserva servicio, ServicioTrabajo trabajos, ServicioEstudio estudio,
            UsuarioActual actual, Clock reloj) {
        this.servicio = servicio;
        this.trabajos = trabajos;
        this.estudio = estudio;
        this.actual = actual;
        this.reloj = reloj;
    }

    // ------------------------------------------------------------------ CU07 + CU16: pantalla B

    @GetMapping("/trabajos/{id}/reservar")
    public String verBloques(@PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate semana, Model model) {
        Usuario yo = actual.obtener();
        Trabajo t = trabajos.fichaPara(yo, id);
        LocalDate lunes = lunes(semana);
        List<Bloque> libres = servicio.bloquesDisponibles(yo, id, lunes);
        model.addAttribute("t", t);
        agregarSemana(model, lunes, libres);
        model.addAttribute("condiciones", estudio.politica().getTextoCondiciones());
        return "reservas/elegir";
    }

    // ------------------------------------------------------------------ CU07 + CU18: pantalla C

    @GetMapping("/trabajos/{id}/reservar/confirmar")
    public String confirmar(@PathVariable Long id, @RequestParam(required = false) Long bloque,
            @RequestParam(defaultValue = "false") boolean acepta, Model model, RedirectAttributes flash) {
        Usuario yo = actual.obtener();
        if (bloque == null) {
            flash.addFlashAttribute("error", "Elige una hora.");
            return "redirect:/trabajos/" + id + "/reservar";
        }
        if (!acepta) { // CU07 5a
            flash.addFlashAttribute("error", "Para reservar debes aceptar las condiciones de cancelación.");
            return "redirect:/trabajos/" + id + "/reservar";
        }
        Trabajo t = trabajos.fichaPara(yo, id);
        Bloque b;
        try {
            b = servicio.bloqueElegido(yo, id, bloque);
        } catch (ReglaNegocioException e) { // 6a anticipado: alguien la tomó mientras elegía
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/trabajos/" + id + "/reservar";
        }
        model.addAttribute("t", t);
        model.addAttribute("b", b);
        model.addAttribute("estudio", estudio.estudio());
        return "reservas/confirmar";
    }

    @PostMapping("/trabajos/{id}/reservar")
    public String reservar(@PathVariable Long id, @RequestParam Long bloque,
            @RequestParam(defaultValue = "false") boolean acepta,
            @RequestParam(required = false) MultipartFile comprobante, RedirectAttributes flash) {
        try {
            Sesion s = servicio.reservar(actual.obtener(), id, bloque, acepta, Archivos.de(comprobante));
            flash.addFlashAttribute("exito", s.getEstado() == EstadoSesion.CONFIRMADA
                    ? "¡Listo! Tu sesión quedó confirmada."
                    : "Tu hora quedó prerreservada. Se confirma cuando el estudio valide tu abono.");
            return "redirect:/trabajos/" + id;
        } catch (BloqueNoDisponibleException e) { // CU07 6a: vuelve al paso 2
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/trabajos/" + id + "/reservar";
        } catch (ReglaNegocioException e) { // CU18 2a: pide el archivo de nuevo
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/trabajos/" + id + "/reservar/confirmar?bloque=" + bloque + "&acepta=" + acepta;
        }
    }

    // ------------------------------------------------------------------ CU08

    /** RF08.2: antes de confirmar, muestra cuántas horas faltan y qué pasa con el abono (pantalla D). */
    @GetMapping("/sesiones/{id}/cancelar")
    public String confirmarCancelacion(@PathVariable Long id, Model model) {
        Usuario yo = actual.obtener();
        model.addAttribute("s", servicio.sesionPara(yo, id));
        model.addAttribute("c", servicio.consecuencia(yo, id));
        return "reservas/cancelar";
    }

    @PostMapping("/sesiones/{id}/cancelar")
    public String cancelar(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean porElEstudio,
            RedirectAttributes flash) {
        Usuario yo = actual.obtener();
        Long idTrabajo = servicio.sesionPara(yo, id).getTrabajo().getId();
        ServicioReserva.Consecuencia c = servicio.consecuencia(yo, id);
        servicio.cancelar(yo, id, porElEstudio);
        boolean pierde = !c.prerreservada() && !c.conservaAbono() && !porElEstudio;
        flash.addFlashAttribute("exito", "La sesión quedó cancelada y la hora se liberó."
                + (pierde ? " El abono se perdió según las condiciones del estudio." : ""));
        return "redirect:/trabajos/" + idTrabajo;
    }

    @GetMapping("/sesiones/{id}/reagendar")
    public String verReagendar(@PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate semana, Model model) {
        Usuario yo = actual.obtener();
        Sesion s = servicio.sesionPara(yo, id);
        LocalDate lunes = lunes(semana == null ? s.getBloque().getFecha() : semana);
        model.addAttribute("s", s);
        model.addAttribute("c", servicio.consecuencia(yo, id));
        agregarSemana(model, lunes, servicio.bloquesParaReagendar(yo, id, lunes));
        return "reservas/reagendar";
    }

    @PostMapping("/sesiones/{id}/reagendar")
    public String reagendar(@PathVariable Long id, @RequestParam Long bloque,
            @RequestParam(defaultValue = "false") boolean porElEstudio, RedirectAttributes flash) {
        Usuario yo = actual.obtener();
        try {
            Sesion s = servicio.reagendar(yo, id, bloque, porElEstudio);
            flash.addFlashAttribute("exito", "Sesión reagendada.");
            return "redirect:/trabajos/" + s.getTrabajo().getId();
        } catch (BloqueNoDisponibleException e) { // CU08 5a: vuelve a elegir
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/sesiones/" + id + "/reagendar";
        }
    }

    /** RF08.4. */
    @PostMapping("/sesiones/{id}/inasistencia")
    public String inasistencia(@PathVariable Long id, RedirectAttributes flash) {
        Usuario yo = actual.obtener();
        Long idTrabajo = servicio.sesionPara(yo, id).getTrabajo().getId();
        servicio.marcarInasistencia(yo, id);
        flash.addFlashAttribute("exito", "Se registró la inasistencia. El abono se perdió según la política del estudio.");
        return "redirect:/trabajos/" + idTrabajo;
    }

    // ------------------------------------------------------------------ apoyo

    private LocalDate lunes(LocalDate semana) {
        LocalDate hoy = LocalDate.now(reloj);
        LocalDate base = semana == null || semana.isBefore(hoy) ? hoy : semana;
        return base.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** CU16 pasos 1 y 2: la semana agrupada por día, con avance y retroceso. */
    private void agregarSemana(Model model, LocalDate lunes, List<Bloque> libres) {
        Map<LocalDate, List<Bloque>> porDia = libres.stream()
                .collect(Collectors.groupingBy(Bloque::getFecha, LinkedHashMap::new, Collectors.toList()));
        LocalDate esteLunes = LocalDate.now(reloj).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        model.addAttribute("porDia", porDia);
        model.addAttribute("lunes", lunes);
        model.addAttribute("domingo", lunes.plusDays(6));
        model.addAttribute("semanaAnterior", lunes.isAfter(esteLunes) ? lunes.minusWeeks(1) : null);
        model.addAttribute("semanaSiguiente", lunes.plusWeeks(1));
    }
}
