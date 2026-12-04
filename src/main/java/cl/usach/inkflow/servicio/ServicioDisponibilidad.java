package cl.usach.inkflow.servicio;

import static cl.usach.inkflow.servicio.ReglasDeAcceso.comoTatuador;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.AccesoDenegadoException;
import cl.usach.inkflow.dominio.Bloque;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.dominio.Usuario;
import cl.usach.inkflow.persistencia.BloqueRepositorio;

/** CU06 Definir disponibilidad (RF06, RN04). */
@Service
@Transactional
public class ServicioDisponibilidad {

    private final BloqueRepositorio bloques;
    private final Clock reloj;

    public ServicioDisponibilidad(BloqueRepositorio bloques, Clock reloj) {
        this.bloques = bloques;
        this.reloj = reloj;
    }

    /** CU06 paso 2: la semana del tatuador (lunes a domingo) que contiene la fecha indicada. */
    @Transactional(readOnly = true)
    public List<Bloque> semana(Usuario u, LocalDate fecha) {
        Personal tatuador = comoTatuador(u);
        LocalDate lunes = fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return bloques.findByTatuadorIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(tatuador.getId(), lunes,
                lunes.plusDays(6));
    }

    /** RF06.1 y RF06.2. */
    public Bloque crear(Usuario u, LocalDate fecha, LocalTime inicio, LocalTime termino) {
        Personal tatuador = comoTatuador(u);
        Bloque nuevo = new Bloque(tatuador, fecha, inicio, termino); // CU06 3a: término posterior al inicio
        LocalDateTime ahora = LocalDateTime.now(reloj);
        if (fecha.isBefore(ahora.toLocalDate())) {
            throw new ReglaNegocioException("La fecha ya pasó.");
        }
        if (nuevo.inicio().isBefore(ahora)) {
            throw new ReglaNegocioException("La hora de inicio ya pasó.");
        }
        bloques.findByTatuadorIdAndFecha(tatuador.getId(), fecha).stream()
                .filter(nuevo::seSuperponeCon)
                .findFirst()
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Se superpone con tu hora de " + otro.getHoraInicio() + " a "
                            + otro.getHoraTermino() + "."); // CU06 4a: señala el bloque en conflicto
                });
        return bloques.save(nuevo);
    }

    /** RF06.3: solo bloques libres y propios. */
    public void eliminar(Usuario u, Long idBloque) {
        Personal tatuador = comoTatuador(u);
        Bloque b = bloques.buscarPorId(idBloque);
        if (!b.getTatuador().esElMismoQue(tatuador)) {
            throw new AccesoDenegadoException("Esa hora es de otro tatuador.");
        }
        if (!b.estaLibre()) {
            throw new ReglaNegocioException(
                    "Esa hora está reservada: para liberarla hay que cancelar o reagendar la sesión.");
        }
        if (b.tieneHistorial()) {
            throw new ReglaNegocioException("Esa hora tiene sesiones anteriores registradas y no se puede eliminar.");
        }
        bloques.delete(b);
    }
}
