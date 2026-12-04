package cl.usach.inkflow.dominio;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/** Cada acceso a un dato sensible queda registrado con usuario, fecha y hora (RNF01, cambio 3 del LAB4). */
@Entity
public class RegistroAcceso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    private String recurso;

    private LocalDateTime fechaHora;

    protected RegistroAcceso() {
    }

    public RegistroAcceso(Usuario usuario, String recurso, LocalDateTime fechaHora) {
        this.usuario = usuario;
        this.recurso = recurso;
        this.fechaHora = fechaHora;
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getRecurso() {
        return recurso;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }
}
