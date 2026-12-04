package cl.usach.inkflow.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** El estudio y su política (composición 1 a 1 del LAB3). El prototipo maneja un solo estudio. */
@Entity
public class Estudio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    /** Banco, tipo y número de cuenta, titular y RUT: lo que el cliente ve en CU18. */
    @Column(length = 500)
    private String datosTransferencia;

    @Embedded
    private PoliticaEstudio politica;

    protected Estudio() {
    }

    public Estudio(String nombre, String datosTransferencia, PoliticaEstudio politica) {
        this.nombre = nombre;
        this.datosTransferencia = datosTransferencia;
        this.politica = politica;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDatosTransferencia() {
        return datosTransferencia;
    }

    public PoliticaEstudio getPolitica() {
        return politica;
    }
}
