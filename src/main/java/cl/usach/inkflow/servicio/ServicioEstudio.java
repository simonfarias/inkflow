package cl.usach.inkflow.servicio;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.Estudio;
import cl.usach.inkflow.dominio.PoliticaEstudio;
import cl.usach.inkflow.persistencia.EstudioRepositorio;

/** Acceso de solo lectura a los datos del estudio y su política (RF12 queda fuera del prototipo). */
@Service
@Transactional(readOnly = true)
public class ServicioEstudio {

    private final EstudioRepositorio estudios;

    public ServicioEstudio(EstudioRepositorio estudios) {
        this.estudios = estudios;
    }

    public Estudio estudio() {
        return estudios.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException("Falta configurar el estudio (DatosIniciales)."));
    }

    public PoliticaEstudio politica() {
        return estudio().getPolitica();
    }
}
