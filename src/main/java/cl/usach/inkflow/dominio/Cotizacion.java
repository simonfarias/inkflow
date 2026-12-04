package cl.usach.inkflow.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * Respuesta del tatuador a una solicitud (RF02.2). Se guarda dentro de Trabajo porque es una
 * composición 1 a 0..1 sin identidad propia (LAB3).
 */
@Embeddable
public class Cotizacion {

    /** Límites de la entrada; se usan también en las particiones de equivalencia del plan de pruebas. */
    public static final int MAX_SESIONES = 20;
    public static final double MAX_HORAS_SESION = 10.0;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_precio")
    private TipoPrecio tipoPrecio;

    @Column(name = "valor")
    private Integer valor;

    @Column(name = "sesiones_estimadas")
    private Integer sesionesEstimadas;

    @Column(name = "duracion_sesion_horas")
    private Double duracionSesionHoras;

    @Column(name = "monto_abono")
    private Integer montoAbono;

    protected Cotizacion() {
    }

    public Cotizacion(TipoPrecio tipoPrecio, int valor, int sesionesEstimadas, double duracionSesionHoras,
            int montoAbono) {
        this.tipoPrecio = tipoPrecio;
        this.valor = valor;
        this.sesionesEstimadas = sesionesEstimadas;
        this.duracionSesionHoras = duracionSesionHoras;
        this.montoAbono = montoAbono;
    }

    /** Verifica RF02.2 y el flujo alternativo 5a de CU02. */
    void validar(int abonoMinimo) {
        if (tipoPrecio == null) {
            throw new ReglaNegocioException("Elige el tipo de precio.");
        }
        if (valor == null || valor <= 0) {
            throw new ReglaNegocioException("El valor debe ser un monto positivo.");
        }
        if (sesionesEstimadas == null || sesionesEstimadas < 1 || sesionesEstimadas > MAX_SESIONES) {
            throw new ReglaNegocioException("Las sesiones estimadas deben estar entre 1 y " + MAX_SESIONES + ".");
        }
        if (duracionSesionHoras == null || duracionSesionHoras <= 0 || duracionSesionHoras > MAX_HORAS_SESION) {
            throw new ReglaNegocioException(
                    "La duración de cada sesión debe ser mayor que 0 y de hasta " + (int) MAX_HORAS_SESION + " horas.");
        }
        if (montoAbono == null || montoAbono < abonoMinimo) {
            throw new ReglaNegocioException("El abono no puede ser menor al mínimo del estudio ($"
                    + String.format("%,d", abonoMinimo).replace(',', '.') + ").");
        }
        if (montoAbono > valorAcordado()) {
            throw new ReglaNegocioException("El abono no puede superar el valor del trabajo.");
        }
    }

    /** Valor total: el precio cerrado, o el precio por sesión por las sesiones estimadas. */
    public int valorAcordado() {
        return tipoPrecio == TipoPrecio.POR_SESION ? valor * sesionesEstimadas : valor;
    }

    public TipoPrecio getTipoPrecio() {
        return tipoPrecio;
    }

    public Integer getValor() {
        return valor;
    }

    public Integer getSesionesEstimadas() {
        return sesionesEstimadas;
    }

    public Double getDuracionSesionHoras() {
        return duracionSesionHoras;
    }

    public Integer getMontoAbono() {
        return montoAbono;
    }
}
