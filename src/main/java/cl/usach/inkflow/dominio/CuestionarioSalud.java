package cl.usach.inkflow.dominio;

import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OneToOne;

/** Respuestas de salud del cliente: datos sensibles (RNF01, Ley 21.719). */
@Entity
public class CuestionarioSalud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(mappedBy = "cuestionario")
    private Consentimiento consentimiento;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "cuestionario_respuesta", joinColumns = @JoinColumn(name = "cuestionario_id"))
    @MapKeyColumn(name = "pregunta")
    @Column(name = "respuesta", length = 500)
    private Map<String, String> respuestas = new LinkedHashMap<>();

    protected CuestionarioSalud() {
    }

    CuestionarioSalud(Consentimiento consentimiento, Map<String, String> respuestas) {
        this.consentimiento = consentimiento;
        this.respuestas = new LinkedHashMap<>(respuestas);
    }

    /** RNF01: solo el tatuador asignado al trabajo y el dueño. La recepción no. */
    public boolean puedeVerlo(Usuario u) {
        return u.tieneRol(Rol.DUENO) || consentimiento.getTrabajo().getTatuador().esElMismoQue(u);
    }

    public Long getId() {
        return id;
    }

    public Map<String, String> getRespuestas() {
        return Map.copyOf(respuestas);
    }
}
