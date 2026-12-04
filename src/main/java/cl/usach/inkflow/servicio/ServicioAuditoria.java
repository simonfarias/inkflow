package cl.usach.inkflow.servicio;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.RegistroAcceso;
import cl.usach.inkflow.dominio.Usuario;
import cl.usach.inkflow.persistencia.RegistroAccesoRepositorio;

/** RNF01: registra cada acceso a datos sensibles (cambio 3 del LAB4). */
@Service
public class ServicioAuditoria {

    private final RegistroAccesoRepositorio registros;
    private final Clock reloj;

    public ServicioAuditoria(RegistroAccesoRepositorio registros, Clock reloj) {
        this.registros = registros;
        this.reloj = reloj;
    }

    @Transactional
    public void registrarAcceso(Usuario u, String recurso) {
        registros.guardar(new RegistroAcceso(u, recurso, LocalDateTime.now(reloj)));
    }
}
