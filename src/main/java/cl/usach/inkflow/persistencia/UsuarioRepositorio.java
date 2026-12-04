package cl.usach.inkflow.persistencia;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.usach.inkflow.dominio.NoEncontradoException;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.Rol;
import cl.usach.inkflow.dominio.Usuario;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    default Usuario buscarPorId(Long id) {
        return findById(id).orElseThrow(() -> new NoEncontradoException("el usuario"));
    }

    @Query("select distinct p from Personal p join p.roles r where r = :rol and p.activo = true order by p.nombre")
    List<Personal> personalActivoConRol(@Param("rol") Rol rol);
}
