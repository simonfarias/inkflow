package cl.usach.inkflow.persistencia;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.usach.inkflow.dominio.Bloque;
import cl.usach.inkflow.dominio.NoEncontradoException;

import jakarta.persistence.LockModeType;

public interface BloqueRepositorio extends JpaRepository<Bloque, Long> {

    /**
     * Lee el bloque y lo bloquea en la base hasta el fin de la transacción (SELECT ... FOR UPDATE).
     * Si dos clientes reservan el mismo bloque, el segundo espera y luego lo encuentra ocupado (RNF02).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Bloque b where b.id = :id")
    Optional<Bloque> findByIdParaActualizar(@Param("id") Long id);

    default Bloque buscarPorIdParaActualizar(Long id) {
        return findByIdParaActualizar(id).orElseThrow(() -> new NoEncontradoException("la hora elegida"));
    }

    default Bloque buscarPorId(Long id) {
        return findById(id).orElseThrow(() -> new NoEncontradoException("la hora"));
    }

    List<Bloque> findByTatuadorIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(Long tatuadorId, LocalDate desde,
            LocalDate hasta);

    List<Bloque> findByTatuadorIdAndFecha(Long tatuadorId, LocalDate fecha);
}
