package cl.usach.inkflow.servicio;

import static cl.usach.inkflow.servicio.ReglasDeAcceso.comoPersonal;
import static cl.usach.inkflow.servicio.ReglasDeAcceso.exigir;
import static cl.usach.inkflow.servicio.ReglasDeAcceso.puedeGestionarAbonos;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.Abono;
import cl.usach.inkflow.dominio.AccesoDenegadoException;
import cl.usach.inkflow.dominio.EstadoAbono;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.dominio.Rol;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.Usuario;
import cl.usach.inkflow.persistencia.AbonoRepositorio;
import cl.usach.inkflow.persistencia.AlmacenArchivos;
import cl.usach.inkflow.persistencia.Archivo;
import cl.usach.inkflow.persistencia.TrabajoRepositorio;
import cl.usach.inkflow.servicio.ValidadorArchivos.Uso;

/** CU03 Validar abono (RF03). Lo usan la recepción y el tatuador asignado (validación, Anexo C). */
@Service
@Transactional
public class ServicioAbono {

    private final AbonoRepositorio abonos;
    private final TrabajoRepositorio trabajos;
    private final AlmacenArchivos almacen;
    private final Clock reloj;

    public ServicioAbono(AbonoRepositorio abonos, TrabajoRepositorio trabajos, AlmacenArchivos almacen, Clock reloj) {
        this.abonos = abonos;
        this.trabajos = trabajos;
        this.almacen = almacen;
        this.reloj = reloj;
    }

    /** CU03 paso 1: la recepción ve todos; el tatuador, los de sus trabajos. */
    @Transactional(readOnly = true)
    public List<Abono> porValidar(Usuario u) {
        Personal p = comoPersonal(u);
        if (p.tieneRol(Rol.RECEPCION)) {
            return abonos.findByEstadoOrderByFechaRegistroAsc(EstadoAbono.PENDIENTE);
        }
        if (p.tieneRol(Rol.TATUADOR)) {
            return abonos.findByEstadoAndTrabajoTatuadorIdOrderByFechaRegistroAsc(EstadoAbono.PENDIENTE, p.getId());
        }
        throw new AccesoDenegadoException("Esta acción es para la recepción y los tatuadores.");
    }

    /** CU03 pasos 3 y 4 (RF03.1, RF03.3, RF03.4). */
    public void validar(Usuario u, Long idAbono) {
        Personal p = comoPersonal(u);
        Abono a = abonos.buscarPorId(idAbono);
        exigir(puedeGestionarAbonos(p, a.getTrabajo()));
        a.getTrabajo().validarAbono(a, p, LocalDateTime.now(reloj));
    }

    /** CU03 3a: se rechaza con motivo y se libera la prerreserva (RF07.5). */
    public void rechazar(Usuario u, Long idAbono, String motivo) {
        Personal p = comoPersonal(u);
        Abono a = abonos.buscarPorId(idAbono);
        exigir(puedeGestionarAbonos(p, a.getTrabajo()));
        a.getTrabajo().rechazarAbono(a, motivo);
    }

    /** CU03 1a / RF03.2: abono recibido por otro medio, con monto, fecha y comprobante. */
    public Abono registrar(Usuario u, Long idTrabajo, int monto, LocalDate fechaTransferencia, Archivo comprobante) {
        Personal p = comoPersonal(u);
        Trabajo t = trabajos.buscarPorId(idTrabajo);
        exigir(puedeGestionarAbonos(p, t));
        t.exigirQueAdmitaAbonos();
        if (comprobante == null || comprobante.tamano() == 0) {
            throw new ReglaNegocioException("Adjunta el comprobante de la transferencia (foto o PDF).");
        }
        ValidadorArchivos.validar(comprobante, Uso.COMPROBANTE);
        if (monto <= 0) {
            throw new ReglaNegocioException("El monto del abono debe ser positivo.");
        }
        Abono a = t.registrarAbonoValidado(monto, fechaTransferencia, almacen.guardar(comprobante), p,
                LocalDateTime.now(reloj));
        trabajos.flush();
        return a;
    }

    @Transactional(readOnly = true)
    public Trabajo trabajoPara(Usuario u, Long idTrabajo) {
        Personal p = comoPersonal(u);
        Trabajo t = trabajos.buscarPorId(idTrabajo);
        exigir(puedeGestionarAbonos(p, t));
        return t;
    }
}
