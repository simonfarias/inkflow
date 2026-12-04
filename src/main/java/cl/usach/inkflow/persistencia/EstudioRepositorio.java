package cl.usach.inkflow.persistencia;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.usach.inkflow.dominio.Estudio;

public interface EstudioRepositorio extends JpaRepository<Estudio, Long> {

    /** El prototipo maneja un solo estudio. */
    Optional<Estudio> findFirstByOrderByIdAsc();
}
