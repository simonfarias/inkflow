package cl.usach.inkflow.dominio;

import java.time.Duration;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Condiciones que define el dueño (glosario). En el prototipo quedan fijas en los datos iniciales,
 * porque RF12 (configurarlas) no está en el alcance del LAB5.
 */
@Embeddable
public class PoliticaEstudio {

    @Column(name = "abono_minimo")
    private int abonoMinimo;

    @Column(name = "horas_anticipacion")
    private int horasAnticipacion;

    @Column(name = "reagendamientos_por_abono")
    private int reagendamientosPorAbono;

    @Column(name = "texto_condiciones", length = 1000)
    private String textoCondiciones;

    protected PoliticaEstudio() {
    }

    public PoliticaEstudio(int abonoMinimo, int horasAnticipacion, int reagendamientosPorAbono,
            String textoCondiciones) {
        this.abonoMinimo = abonoMinimo;
        this.horasAnticipacion = horasAnticipacion;
        this.reagendamientosPorAbono = reagendamientosPorAbono;
        this.textoCondiciones = textoCondiciones;
    }

    /** RN06: con la anticipación mínima o más (48 h), el cliente conserva el abono. */
    public boolean conservaAbono(LocalDateTime ahora, LocalDateTime inicioSesion) {
        return Duration.between(ahora, inicioSesion).compareTo(Duration.ofHours(horasAnticipacion)) >= 0;
    }

    /** RN06: reagendar conservando el abono, una sola vez por abono. */
    public boolean permiteReagendar(LocalDateTime ahora, LocalDateTime inicioSesion, int reagendamientosUsados) {
        return conservaAbono(ahora, inicioSesion) && reagendamientosUsados < reagendamientosPorAbono;
    }

    public long horasQueFaltan(LocalDateTime ahora, LocalDateTime inicioSesion) {
        return Duration.between(ahora, inicioSesion).toHours();
    }

    public int getAbonoMinimo() {
        return abonoMinimo;
    }

    public int getHorasAnticipacion() {
        return horasAnticipacion;
    }

    public int getReagendamientosPorAbono() {
        return reagendamientosPorAbono;
    }

    public String getTextoCondiciones() {
        return textoCondiciones;
    }
}
