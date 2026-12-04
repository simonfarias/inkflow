package cl.usach.inkflow.presentacion;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import cl.usach.inkflow.config.Seguridad.UsuarioAutenticado;
import cl.usach.inkflow.dominio.Usuario;
import cl.usach.inkflow.persistencia.UsuarioRepositorio;

/** Entrega a los controladores el usuario que inició sesión, ya cargado desde la base. */
@Component
public class UsuarioActual {

    private final UsuarioRepositorio usuarios;

    public UsuarioActual(UsuarioRepositorio usuarios) {
        this.usuarios = usuarios;
    }

    /** null si nadie inició sesión (por ejemplo, en la página de ingreso). */
    public Usuario obtenerSiHay() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UsuarioAutenticado u) {
            return usuarios.buscarPorId(u.getId());
        }
        return null;
    }

    public Usuario obtener() {
        Usuario u = obtenerSiHay();
        if (u == null) {
            throw new IllegalStateException("No hay un usuario autenticado");
        }
        return u;
    }
}
