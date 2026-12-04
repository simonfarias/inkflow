package cl.usach.inkflow.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/** Pago por transferencia que reserva la hora (glosario, RF03). */
@Entity
public class Abono {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trabajo_id")
    private Trabajo trabajo;

    private int monto;

    /** Ruta del comprobante dentro del almacén de archivos (nunca una URL pública, RNF07). */
    private String comprobante;

    private LocalDate fechaTransferencia;

    @Enumerated(EnumType.STRING)
    private EstadoAbono estado;

    private LocalDateTime fechaRegistro;

    private LocalDateTime fechaValidacion;

    /** RF03.4: quién validó o registró el abono. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validado_por_id")
    private Personal validadoPor;

    private String motivoRechazo;

    /** RN06: cuántas veces se reagendó conservando este abono. */
    private int reagendamientosUsados;

    protected Abono() {
    }

    Abono(Trabajo trabajo, int monto, String comprobante, LocalDate fechaTransferencia, LocalDateTime ahora) {
        if (monto <= 0) {
            throw new ReglaNegocioException("El monto del abono debe ser positivo.");
        }
        this.trabajo = trabajo;
        this.monto = monto;
        this.comprobante = comprobante;
        this.fechaTransferencia = fechaTransferencia;
        this.fechaRegistro = ahora;
        this.estado = EstadoAbono.PENDIENTE;
    }

    void validar(Personal quien, LocalDateTime ahora) {
        if (estado != EstadoAbono.PENDIENTE) {
            throw new ReglaNegocioException("Este comprobante ya fue revisado.");
        }
        estado = EstadoAbono.VALIDADO;
        validadoPor = quien;
        fechaValidacion = ahora;
    }

    void rechazar(String motivo) {
        if (estado != EstadoAbono.PENDIENTE) {
            throw new ReglaNegocioException("Este comprobante ya fue revisado.");
        }
        estado = EstadoAbono.RECHAZADO;
        motivoRechazo = motivo.trim();
    }

    void perder() {
        estado = EstadoAbono.PERDIDO;
    }

    void registrarReagendamiento() {
        reagendamientosUsados++;
    }

    /** Validado y todavía respalda las reservas (glosario: abono vigente). */
    public boolean estaVigente() {
        return estado == EstadoAbono.VALIDADO;
    }

    /** Cuenta para el saldo (RN05): validado o ya descontado; no los pendientes, rechazados ni perdidos. */
    boolean cuentaParaElSaldo() {
        return estado == EstadoAbono.VALIDADO || estado == EstadoAbono.DESCONTADO;
    }

    public Long getId() {
        return id;
    }

    public Trabajo getTrabajo() {
        return trabajo;
    }

    public int getMonto() {
        return monto;
    }

    public String getComprobante() {
        return comprobante;
    }

    public LocalDate getFechaTransferencia() {
        return fechaTransferencia;
    }

    public EstadoAbono getEstado() {
        return estado;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public LocalDateTime getFechaValidacion() {
        return fechaValidacion;
    }

    public Personal getValidadoPor() {
        return validadoPor;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    public int getReagendamientosUsados() {
        return reagendamientosUsados;
    }
}
