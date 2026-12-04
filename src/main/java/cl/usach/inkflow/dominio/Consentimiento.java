package cl.usach.inkflow.dominio;

import java.time.LocalDateTime;
import java.util.Map;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

/**
 * Aceptación del consentimiento informado (cambio 2 del LAB4: separado de CuestionarioSalud).
 * El formulario para completarlo (RF09) no está en el prototipo; los datos de ejemplo se precargan
 * para poder mostrar la regla de privacidad de la ficha (RF13.5, RNF01).
 */
@Entity
public class Consentimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "trabajo_id", unique = true)
    private Trabajo trabajo;

    private LocalDateTime fechaAceptacion;

    @OneToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "cuestionario_id")
    private CuestionarioSalud cuestionario;

    protected Consentimiento() {
    }

    public static Consentimiento firmar(Trabajo trabajo, Map<String, String> respuestasSalud, LocalDateTime ahora) {
        Consentimiento c = new Consentimiento();
        c.trabajo = trabajo;
        c.fechaAceptacion = ahora;
        c.cuestionario = new CuestionarioSalud(c, respuestasSalud);
        trabajo.setConsentimiento(c);
        return c;
    }

    public Long getId() {
        return id;
    }

    public Trabajo getTrabajo() {
        return trabajo;
    }

    public LocalDateTime getFechaAceptacion() {
        return fechaAceptacion;
    }

    public CuestionarioSalud getCuestionario() {
        return cuestionario;
    }
}
