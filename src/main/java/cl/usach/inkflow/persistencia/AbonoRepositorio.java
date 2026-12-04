package cl.usach.inkflow.persistencia;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.usach.inkflow.dominio.Abono;
import cl.usach.inkflow.dominio.EstadoAbono;
import cl.usach.inkflow.dominio.NoEncontradoException;

public interface AbonoRepositorio extends JpaRepository<Abono, Long> {

    default Abono buscarPorId(Long id) {
        return findById(id).orElseThrow(() -> new NoEncontradoException("el abono"));
    }

    List<Abono> findByEstadoOrderByFechaRegistroAsc(EstadoAbono estado);

    List<Abono> findByEstadoAndTrabajoTatuadorIdOrderByFechaRegistroAsc(EstadoAbono estado, Long tatuadorId);
}
