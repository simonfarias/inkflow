package cl.usach.inkflow.presentacion;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import cl.usach.inkflow.dominio.Bloque;
import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.dominio.Usuario;
import cl.usach.inkflow.servicio.ServicioDisponibilidad;

/** CU06 Definir disponibilidad: la semana del tatuador, con sus horas libres y reservadas. */
@Controller
public class ControladorDisponibilidad {

    private final ServicioDisponibilidad servicio;
    private final UsuarioActual actual;
    private final Clock reloj;

    public ControladorDisponibilidad(ServicioDisponibilidad servicio, UsuarioActual actual, Clock reloj) {
        this.servicio = servicio;
        this.actual = actual;
        this.reloj = reloj;
    }

    @GetMapping("/disponibilidad")
    public String semana(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate semana,
            Model model) {
        preparar(model, semana);
        return "disponibilidad/semana";
    }

    /** CU06 pasos 3 y 4; 3a y 4a: el error se muestra en la misma semana, con los datos escritos. */
    @PostMapping("/disponibilidad")
    public String crear(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime termino,
            Model model, RedirectAttributes flash) {
        Usuario yo = actual.obtener();
        try {
            Bloque b = servicio.crear(yo, fecha, inicio, termino);
            flash.addFlashAttribute("exito", "Hora agregada: los clientes ya pueden reservarla.");
            return "redirect:/disponibilidad?semana=" + b.getFecha();
        } catch (ReglaNegocioException e) {
            preparar(model, fecha);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("fecha", fecha);
            model.addAttribute("inicio", inicio);
            model.addAttribute("termino", termino);
            return "disponibilidad/semana";
        }
    }

    /** CU06 3b. */
    @PostMapping("/disponibilidad/{id}/eliminar")
    public String eliminar(@PathVariable Long id, @RequestParam(required = false) String semana,
            RedirectAttributes flash) {
        servicio.eliminar(actual.obtener(), id);
        flash.addFlashAttribute("exito", "Hora eliminada.");
        return "redirect:/disponibilidad" + (semana == null ? "" : "?semana=" + semana);
    }

    private void preparar(Model model, LocalDate semana) {
        Usuario yo = actual.obtener();
        LocalDate hoy = LocalDate.now(reloj);
        LocalDate base = semana == null ? hoy : semana;
        LocalDate lunes = base.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<Bloque> bloques = servicio.semana(yo, lunes);
        Map<LocalDate, List<Bloque>> porDia = new LinkedHashMap<>();
        for (int i = 0; i < 7; i++) {
            LocalDate dia = lunes.plusDays(i);
            porDia.put(dia, bloques.stream().filter(b -> b.getFecha().equals(dia)).toList());
        }
        model.addAttribute("porDia", porDia);
        model.addAttribute("lunes", lunes);
        model.addAttribute("domingo", lunes.plusDays(6));
        model.addAttribute("semanaAnterior", lunes.minusWeeks(1));
        model.addAttribute("semanaSiguiente", lunes.plusWeeks(1));
        model.addAttribute("hoy", hoy);
        model.addAttribute("fecha", lunes.isBefore(hoy) ? hoy : lunes);
    }
}
