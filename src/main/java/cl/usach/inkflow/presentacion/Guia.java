package cl.usach.inkflow.presentacion;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Component;

import cl.usach.inkflow.dominio.EstadoSesion;
import cl.usach.inkflow.dominio.Rol;
import cl.usach.inkflow.dominio.Sesion;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.Usuario;

/**
 * Principio de guía al usuario (LAB4): cada ficha dice en qué va el trabajo y cuál es el siguiente
 * paso, con las palabras del estudio. Se usa desde Thymeleaf como ${@guia.siguientePaso(t, yo)}.
 */
@Component("guia")
public class Guia {

    private final Clock reloj;
    private final Formato fmt;

    public Guia(Clock reloj, Formato fmt) {
        this.reloj = reloj;
        this.fmt = fmt;
    }

    public String siguientePaso(Trabajo t, Usuario yo) {
        return yo.esCliente() ? paraCliente(t) : paraPersonal(t, yo);
    }

    private String paraCliente(Trabajo t) {
        String tatuador = t.getTatuador().getNombreCorto();
        return switch (t.getEstado()) {
            case SOLICITADO -> "Tu solicitud está con " + tatuador + ". Aquí verás su cotización apenas te responda.";
            case COTIZADO -> "Revisa la cotización de " + tatuador + ". Si la aceptas, podrás reservar tu primera sesión.";
            case ACEPTADO, CON_ABONO, EN_CURSO -> conSesiones(t, true);
            case TERMINADO -> "Tu trabajo está terminado. ¡Gracias por confiar en el estudio!";
            case CANCELADO -> "Este trabajo está cancelado.";
        };
    }

    private String paraPersonal(Trabajo t, Usuario yo) {
        boolean asignado = t.getTatuador().esElMismoQue(yo) && yo.tieneRol(Rol.TATUADOR);
        return switch (t.getEstado()) {
            case SOLICITADO -> asignado ? "Responde la cotización: el cliente está esperando tu precio."
                    : "Esperando la cotización de " + t.getTatuador().getNombreCorto() + ".";
            case COTIZADO -> "Esperando que " + t.getCliente().getNombreCorto() + " acepte o rechace la cotización.";
            case ACEPTADO, CON_ABONO, EN_CURSO -> conSesiones(t, false);
            case TERMINADO -> "Trabajo terminado.";
            case CANCELADO -> "Trabajo cancelado.";
        };
    }

    private String conSesiones(Trabajo t, boolean cliente) {
        Optional<Sesion> proxima = t.proximaSesion(LocalDateTime.now(reloj));
        if (proxima.isPresent() && proxima.get().getEstado() == EstadoSesion.PRERRESERVADA) {
            return cliente ? "Tu hora está prerreservada. Se confirma cuando el estudio valide tu abono."
                    : "Hay un comprobante por validar: la hora está prerreservada.";
        }
        if (proxima.isPresent()) {
            return (cliente ? "Tu próxima sesión es el " : "Próxima sesión: ") + fmt.sesion(proxima.get()) + ".";
        }
        if (t.tieneAbonoPendiente()) {
            return cliente ? "El estudio está revisando tu comprobante." : "Hay un comprobante por validar.";
        }
        if (t.tieneAbonoVigente()) {
            return cliente ? "Tu abono está validado: reserva tu próxima sesión." : "Abono vigente, sin sesión reservada.";
        }
        return cliente ? "Reserva tu sesión. La hora se confirma cuando el estudio valide tu abono."
                : "Esperando que " + t.getCliente().getNombreCorto() + " reserve y pague el abono.";
    }
}
