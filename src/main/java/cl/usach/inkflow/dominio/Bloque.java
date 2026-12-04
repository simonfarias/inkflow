package cl.usach.inkflow.dominio;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

/**
 * Intervalo en que un tatuador puede atender (RF06). Cambio 4 del LAB4: no guarda un atributo
 * estado; está libre si no tiene una sesión vigente, así hay una sola fuente de verdad.
 */
@Entity
public class Bloque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tatuador_id")
    private Personal tatuador;

    private LocalDate fecha;

    private LocalTime horaInicio;

    private LocalTime horaTermino;

    @OneToMany(mappedBy = "bloque")
    private List<Sesion> sesiones = new ArrayList<>();

    protected Bloque() {
    }

    public Bloque(Personal tatuador, LocalDate fecha, LocalTime horaInicio, LocalTime horaTermino) {
        if (fecha == null || horaInicio == null || horaTermino == null) {
            throw new ReglaNegocioException("Indica la fecha, la hora de inicio y la hora de término.");
        }
        if (!horaTermino.isAfter(horaInicio)) {
            throw new ReglaNegocioException("La hora de término debe ser posterior a la de inicio.");
        }
        this.tatuador = tatuador;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaTermino = horaTermino;
    }

    /** Libre = ninguna de sus sesiones está prerreservada ni confirmada (RN03). */
    public boolean estaLibre() {
        return sesiones.stream().noneMatch(Sesion::estaVigente);
    }

    /** Tuvo sesiones (canceladas, realizadas o con inasistencia) que se conservan en el historial. */
    public boolean tieneHistorial() {
        return !sesiones.isEmpty();
    }

    public double duracionHoras() {
        return Duration.between(horaInicio, horaTermino).toMinutes() / 60.0;
    }

    /** RF07.1: la sesión cabe si dura lo mismo o menos que el bloque. */
    public boolean cabe(double horasSesion) {
        return duracionHoras() >= horasSesion;
    }

    /** RN04. Dos bloques que solo comparten el borde (14:00) no se superponen. */
    public boolean seSuperponeCon(Bloque otro) {
        return fecha.equals(otro.fecha)
                && horaInicio.isBefore(otro.horaTermino)
                && otro.horaInicio.isBefore(horaTermino);
    }

    public LocalDateTime inicio() {
        return LocalDateTime.of(fecha, horaInicio);
    }

    void agregarSesion(Sesion s) {
        sesiones.add(s);
    }

    void quitarSesion(Sesion s) {
        sesiones.remove(s);
    }

    public Long getId() {
        return id;
    }

    public Personal getTatuador() {
        return tatuador;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraTermino() {
        return horaTermino;
    }

    /** Sesión vigente que ocupa el bloque, si la hay (para mostrar la agenda del tatuador). */
    public Sesion getSesionVigente() {
        return sesiones.stream().filter(Sesion::estaVigente).findFirst().orElse(null);
    }
}
