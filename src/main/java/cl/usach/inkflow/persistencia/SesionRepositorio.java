package cl.usach.inkflow.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.usach.inkflow.dominio.NoEncontradoException;
import cl.usach.inkflow.dominio.Sesion;

public interface SesionRepositorio extends JpaRepository<Sesion, Long> {

    default Sesion buscarPorId(Long id) {
        return findById(id).orElseThrow(() -> new NoEncontradoException("la sesión"));
    }

    @Query("select count(s) from Sesion s where s.bloque.id = :bloqueId and s.estado in "
            + "(cl.usach.inkflow.dominio.EstadoSesion.PRERRESERVADA, cl.usach.inkflow.dominio.EstadoSesion.CONFIRMADA)")
    long contarVigentesDelBloque(@Param("bloqueId") Long bloqueId);
}
