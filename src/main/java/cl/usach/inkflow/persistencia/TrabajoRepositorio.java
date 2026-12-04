package cl.usach.inkflow.persistencia;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.usach.inkflow.dominio.EstadoTrabajo;
import cl.usach.inkflow.dominio.NoEncontradoException;
import cl.usach.inkflow.dominio.Trabajo;

public interface TrabajoRepositorio extends JpaRepository<Trabajo, Long> {

    default Trabajo buscarPorId(Long id) {
        return findById(id).orElseThrow(() -> new NoEncontradoException("el trabajo"));
    }

    default Trabajo guardar(Trabajo t) {
        return save(t);
    }

    List<Trabajo> findByClienteIdOrderByFechaSolicitudDesc(Long clienteId);

    List<Trabajo> findByTatuadorIdOrderByFechaSolicitudDesc(Long tatuadorId);

    List<Trabajo> findAllByOrderByFechaSolicitudDesc();

    List<Trabajo> findByTatuadorIdAndEstadoOrderByFechaSolicitudAsc(Long tatuadorId, EstadoTrabajo estado);
}
