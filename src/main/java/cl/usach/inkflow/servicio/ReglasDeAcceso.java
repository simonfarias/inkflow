package cl.usach.inkflow.servicio;

import cl.usach.inkflow.dominio.AccesoDenegadoException;
import cl.usach.inkflow.dominio.Cliente;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.Rol;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.Usuario;

/**
 * Quién puede hacer qué sobre un trabajo (RNF04, RF08.1, RF13.2, RF13.3). Está en un solo lugar para
 * que todos los servicios apliquen las mismas reglas: es el "punto único de control" del LAB4.
 */
final class ReglasDeAcceso {

    private ReglasDeAcceso() {
    }

    static boolean esElCliente(Usuario u, Trabajo t) {
        return u.esCliente() && t.getCliente().esElMismoQue(u);
    }

    static boolean esElTatuadorAsignado(Usuario u, Trabajo t) {
        return u.tieneRol(Rol.TATUADOR) && t.getTatuador().esElMismoQue(u);
    }

    /** Ficha: el cliente la suya; el tatuador las de sus trabajos; la recepción y el dueño todas. */
    static boolean puedeVer(Usuario u, Trabajo t) {
        return esElCliente(u, t) || esElTatuadorAsignado(u, t) || u.tieneRol(Rol.RECEPCION) || u.tieneRol(Rol.DUENO);
    }

    /** RF08.1: cancelar o reagendar. */
    static boolean puedeGestionarSesiones(Usuario u, Trabajo t) {
        return esElCliente(u, t) || esElTatuadorAsignado(u, t) || u.tieneRol(Rol.RECEPCION);
    }

    /** RF03: validar comprobantes o registrar abonos. */
    static boolean puedeGestionarAbonos(Usuario u, Trabajo t) {
        return esElTatuadorAsignado(u, t) || u.tieneRol(Rol.RECEPCION);
    }

    static void exigir(boolean permitido) {
        if (!permitido) {
            throw new AccesoDenegadoException("No tienes acceso a este trabajo.");
        }
    }

    static Cliente comoCliente(Usuario u) {
        if (u instanceof Cliente c) {
            return c;
        }
        throw new AccesoDenegadoException("Esta acción es solo para clientes.");
    }

    static Personal comoTatuador(Usuario u) {
        if (u instanceof Personal p && p.tieneRol(Rol.TATUADOR)) {
            return p;
        }
        throw new AccesoDenegadoException("Esta acción es solo para tatuadores.");
    }

    static Personal comoPersonal(Usuario u) {
        if (u instanceof Personal p) {
            return p;
        }
        throw new AccesoDenegadoException("Esta acción es solo para el personal del estudio.");
    }
}
