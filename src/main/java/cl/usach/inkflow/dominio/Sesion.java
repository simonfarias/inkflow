package cl.usach.inkflow.dominio;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/** Atención de un trabajo en un bloque reservado (glosario). */
@Entity
public class Sesion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trabajo_id")
    private Trabajo trabajo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bloque_id")
    private Bloque bloque;

    /**
     * Copia del id del bloque solo mientras la sesión está vigente; si no, queda en null.
     * Tiene un índice único en la base: es la restricción que garantiza RN03 y RNF02 aunque dos
     * transacciones lleguen a la vez (cambio 4 del LAB4, "índice único sobre las sesiones vigentes").
     */
    @Column(name = "bloque_vigente", unique = true)
    private Long bloqueVigente;

    @Enumerated(EnumType.STRING)
    private EstadoSesion estado;

    private LocalDateTime fechaAceptacionCondiciones;

    @Column(length = 1000)
    private String observaciones;

    protected Sesion() {
    }

    Sesion(Trabajo trabajo, Bloque bloque, EstadoSesion estado, LocalDateTime fechaAceptacionCondiciones) {
        this.trabajo = trabajo;
        this.bloque = bloque;
        this.estado = estado;
        this.fechaAceptacionCondiciones = fechaAceptacionCondiciones;
        this.bloqueVigente = bloque.getId();
    }

    public boolean estaVigente() {
        return estado.esVigente();
    }

    void confirmar() {
        if (estado == EstadoSesion.PRERRESERVADA) {
            estado = EstadoSesion.CONFIRMADA;
        }
    }

    /** Cancela la sesión y libera su bloque. La consecuencia para el abono la decide el servicio (RN06). */
    public void cancelar() {
        if (!estaVigente()) {
            throw new ReglaNegocioException("La sesión ya no está pendiente.");
        }
        estado = EstadoSesion.CANCELADA;
        bloqueVigente = null;
    }

    /** RF08.4: el cliente no llegó. */
    public void marcarInasistencia() {
        if (!estaVigente()) {
            throw new ReglaNegocioException("La sesión ya no está pendiente.");
        }
        estado = EstadoSesion.INASISTENCIA;
        bloqueVigente = null;
    }

    /** RF08.3: libera el bloque anterior y ocupa el nuevo en una sola operación. */
    public void moverA(Bloque nuevo) {
        if (!estaVigente()) {
            throw new ReglaNegocioException("La sesión ya no está pendiente.");
        }
        if (!nuevo.getTatuador().esElMismoQue(bloque.getTatuador())) {
            throw new ReglaNegocioException("Solo se puede reagendar con el mismo tatuador.");
        }
        if (!nuevo.cabe(trabajo.duracionSesionHoras())) {
            throw new ReglaNegocioException("La sesión no cabe en esa hora.");
        }
        if (!nuevo.estaLibre()) {
            throw new BloqueNoDisponibleException();
        }
        bloque.quitarSesion(this);
        bloque = nuevo;
        bloqueVigente = nuevo.getId();
        nuevo.agregarSesion(this);
    }

    public LocalDateTime inicio() {
        return bloque.inicio();
    }

    public Long getId() {
        return id;
    }

    public Trabajo getTrabajo() {
        return trabajo;
    }

    public Bloque getBloque() {
        return bloque;
    }

    public EstadoSesion getEstado() {
        return estado;
    }

    public LocalDateTime getFechaAceptacionCondiciones() {
        return fechaAceptacionCondiciones;
    }

    public String getObservaciones() {
        return observaciones;
    }
}
