package cl.usach.inkflow.servicio;

import static cl.usach.inkflow.servicio.ReglasDeAcceso.comoCliente;
import static cl.usach.inkflow.servicio.ReglasDeAcceso.comoPersonal;
import static cl.usach.inkflow.servicio.ReglasDeAcceso.esElCliente;
import static cl.usach.inkflow.servicio.ReglasDeAcceso.esElTatuadorAsignado;
import static cl.usach.inkflow.servicio.ReglasDeAcceso.exigir;
import static cl.usach.inkflow.servicio.ReglasDeAcceso.puedeGestionarSesiones;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.Abono;
import cl.usach.inkflow.dominio.AccesoDenegadoException;
import cl.usach.inkflow.dominio.Bloque;
import cl.usach.inkflow.dominio.BloqueNoDisponibleException;
import cl.usach.inkflow.dominio.Cliente;
import cl.usach.inkflow.dominio.EstadoSesion;
import cl.usach.inkflow.dominio.PoliticaEstudio;
import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.dominio.Rol;
import cl.usach.inkflow.dominio.Sesion;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.Usuario;
import cl.usach.inkflow.persistencia.AlmacenArchivos;
import cl.usach.inkflow.persistencia.Archivo;
import cl.usach.inkflow.persistencia.BloqueRepositorio;
import cl.usach.inkflow.persistencia.SesionRepositorio;
import cl.usach.inkflow.persistencia.TrabajoRepositorio;
import cl.usach.inkflow.servicio.ValidadorArchivos.Uso;

/**
 * CU07 Reservar sesión (incluye CU16 y lo extiende CU18) y CU08 Cancelar o reagendar sesión.
 * Cambio 1 del LAB4: el controlador solo recibe la solicitud web y este servicio coordina la regla,
 * dentro de una transacción.
 */
@Service
@Transactional
public class ServicioReserva {

    /** Lo que se le muestra al usuario antes de confirmar una cancelación o un cambio de hora (RF08.2). */
    public record Consecuencia(long horasQueFaltan, boolean conservaAbono, boolean puedeReagendar, int montoAbono,
            boolean prerreservada, int horasDePlazo) {
    }

    private final TrabajoRepositorio trabajos;
    private final BloqueRepositorio bloques;
    private final SesionRepositorio sesiones;
    private final AlmacenArchivos almacen;
    private final ServicioEstudio estudio;
    private final Clock reloj;

    public ServicioReserva(TrabajoRepositorio trabajos, BloqueRepositorio bloques, SesionRepositorio sesiones,
            AlmacenArchivos almacen, ServicioEstudio estudio, Clock reloj) {
        this.trabajos = trabajos;
        this.bloques = bloques;
        this.sesiones = sesiones;
        this.almacen = almacen;
        this.estudio = estudio;
        this.reloj = reloj;
    }

    // ------------------------------------------------------------------ CU16 y CU07

    /**
     * CU16 / RF07.1: horas libres del tatuador asignado, en la semana que contiene la fecha indicada,
     * que todavía no pasan y donde cabe la sesión.
     */
    @Transactional(readOnly = true)
    public List<Bloque> bloquesDisponibles(Usuario u, Long idTrabajo, LocalDate semana) {
        Trabajo t = trabajos.buscarPorId(idTrabajo);
        exigir(puedeGestionarSesiones(u, t));
        t.exigirQueAdmitaAbonos();
        return libresDeLaSemana(t, semana);
    }

    /**
     * Pantalla C de la reserva: la hora elegida en CU16, revisada otra vez por si alguien la tomó mientras
     * el cliente leía las condiciones (se adelanta el aviso del flujo 6a).
     */
    @Transactional(readOnly = true)
    public Bloque bloqueElegido(Usuario u, Long idTrabajo, Long idBloque) {
        Trabajo t = trabajos.buscarPorId(idTrabajo);
        exigir(esElCliente(u, t));
        Bloque b = bloques.buscarPorId(idBloque);
        if (!b.getTatuador().esElMismoQue(t.getTatuador()) || !b.cabe(t.duracionSesionHoras())) {
            throw new ReglaNegocioException("Esa hora no sirve para este trabajo. Elige otra.");
        }
        if (!b.estaLibre() || b.inicio().isBefore(LocalDateTime.now(reloj))) {
            throw new BloqueNoDisponibleException();
        }
        return b;
    }

    /**
     * RF07: reserva el bloque. Todo ocurre en una transacción: el bloque se lee con bloqueo de fila
     * (buscarPorIdParaActualizar) y, además, el índice único de Sesion.bloqueVigente impide dos
     * sesiones vigentes en el mismo bloque aunque dos solicitudes lleguen a la vez (RN03, RNF02).
     */
    public Sesion reservar(Usuario u, Long idTrabajo, Long idBloque, boolean aceptaCondiciones, Archivo comprobante) {
        Cliente cliente = comoCliente(u);
        Trabajo t = trabajos.buscarPorId(idTrabajo);
        exigir(esElCliente(cliente, t));
        if (!t.admiteAbonos()) {
            throw new ReglaNegocioException("Para reservar, primero hay que aceptar la cotización.");
        }
        if (!aceptaCondiciones) {
            throw new ReglaNegocioException("Para reservar debes aceptar las condiciones de cancelación."); // CU07 5a
        }
        boolean subeComprobante = !t.tieneAbonoVigente() && comprobante != null && comprobante.tamano() > 0;
        if (!t.tieneAbonoVigente() && !subeComprobante && !t.tieneAbonoPendiente()) {
            throw new ReglaNegocioException("Sube el comprobante de tu abono para reservar la hora.");
        }
        if (subeComprobante) {
            ValidadorArchivos.validar(comprobante, Uso.COMPROBANTE); // CU18 2a
        }
        LocalDateTime ahora = LocalDateTime.now(reloj);
        Bloque bloque = bloques.buscarPorIdParaActualizar(idBloque);

        Sesion sesion = t.reservarSesion(bloque, ahora); // RN02: confirmada o prerreservada
        if (subeComprobante) { // «extend» CU18
            t.registrarAbonoPendiente(t.getCotizacion().getMontoAbono(), almacen.guardar(comprobante), ahora);
        }
        guardarDetectandoChoque(t);
        return sesion;
    }

    // ------------------------------------------------------------------ CU08

    @Transactional(readOnly = true)
    public Sesion sesionPara(Usuario u, Long idSesion) {
        Sesion s = sesiones.buscarPorId(idSesion);
        exigir(puedeGestionarSesiones(u, s.getTrabajo()));
        return s;
    }

    /** RF08.2: calcula la anticipación y qué pasará con el abono, antes de confirmar. */
    @Transactional(readOnly = true)
    public Consecuencia consecuencia(Usuario u, Long idSesion) {
        Sesion s = pendiente(u, idSesion);
        Trabajo t = s.getTrabajo();
        PoliticaEstudio p = estudio.politica();
        LocalDateTime ahora = LocalDateTime.now(reloj);
        boolean prerreservada = s.getEstado() == EstadoSesion.PRERRESERVADA;
        int usados = t.abonoVigente().map(Abono::getReagendamientosUsados).orElse(0);
        int monto = t.abonoVigente().map(Abono::getMonto).orElse(t.getCotizacion().getMontoAbono());
        return new Consecuencia(
                p.horasQueFaltan(ahora, s.inicio()),
                prerreservada || p.conservaAbono(ahora, s.inicio()),
                prerreservada || p.permiteReagendar(ahora, s.inicio(), usados),
                monto,
                prerreservada,
                p.getHorasAnticipacion());
    }

    /**
     * RF08 y RN06. Si cancela el cliente (o la recepción a su pedido) con menos de 48 horas, se pierde
     * el abono. Si la cancela el estudio (por ejemplo, el tatuador se enfermó), el cliente lo conserva.
     */
    public void cancelar(Usuario u, Long idSesion, boolean porElEstudio) {
        Sesion s = pendiente(u, idSesion);
        exigirPersonalSiEsPorElEstudio(u, porElEstudio);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        boolean pierdeAbono = s.getEstado() == EstadoSesion.CONFIRMADA && !porElEstudio
                && !estudio.politica().conservaAbono(ahora, s.inicio());
        s.cancelar();
        if (pierdeAbono) {
            s.getTrabajo().perderAbonoVigente();
        }
    }

    /** CU16 para reagendar: horas libres del mismo tatuador, sin contar la actual. */
    @Transactional(readOnly = true)
    public List<Bloque> bloquesParaReagendar(Usuario u, Long idSesion, LocalDate semana) {
        Sesion s = pendiente(u, idSesion);
        return libresDeLaSemana(s.getTrabajo(), semana);
    }

    /** RF08.3: libera el bloque anterior y ocupa el nuevo en una sola operación; RN06 una vez por abono. */
    public Sesion reagendar(Usuario u, Long idSesion, Long idBloqueNuevo, boolean porElEstudio) {
        Sesion s = pendiente(u, idSesion);
        exigirPersonalSiEsPorElEstudio(u, porElEstudio);
        Trabajo t = s.getTrabajo();
        PoliticaEstudio p = estudio.politica();
        LocalDateTime ahora = LocalDateTime.now(reloj);
        boolean confirmada = s.getEstado() == EstadoSesion.CONFIRMADA;

        if (confirmada && !porElEstudio) {
            int usados = t.abonoVigente().map(Abono::getReagendamientosUsados).orElse(0);
            if (!p.conservaAbono(ahora, s.inicio())) {
                throw new ReglaNegocioException("Faltan " + p.horasQueFaltan(ahora, s.inicio())
                        + " horas para la sesión: con menos de " + p.getHorasAnticipacion()
                        + " horas ya no se puede reagendar conservando el abono.");
            }
            if (!p.permiteReagendar(ahora, s.inicio(), usados)) {
                throw new ReglaNegocioException("Ya se reagendó una vez con este abono. Para cambiar la hora de nuevo,"
                        + " hay que cancelar y volver a abonar.");
            }
        }
        Bloque nuevo = bloques.buscarPorIdParaActualizar(idBloqueNuevo);
        if (nuevo.inicio().isBefore(ahora)) {
            throw new ReglaNegocioException("Esa hora ya pasó.");
        }
        s.moverA(nuevo);
        if (confirmada && !porElEstudio) {
            t.registrarReagendamiento();
        }
        guardarDetectandoChoque(t);
        return s;
    }

    /** RF08.4: pasada la hora, la recepción o el tatuador marcan que el cliente no llegó (pierde el abono). */
    public void marcarInasistencia(Usuario u, Long idSesion) {
        comoPersonal(u);
        Sesion s = sesiones.buscarPorId(idSesion);
        Trabajo t = s.getTrabajo();
        exigir(esElTatuadorAsignado(u, t) || u.tieneRol(Rol.RECEPCION));
        if (s.inicio().isAfter(LocalDateTime.now(reloj))) {
            throw new ReglaNegocioException("Todavía no llega la hora de la sesión.");
        }
        boolean confirmada = s.getEstado() == EstadoSesion.CONFIRMADA;
        s.marcarInasistencia();
        if (confirmada) {
            t.perderAbonoVigente();
        }
    }

    // ------------------------------------------------------------------ apoyo

    private Sesion pendiente(Usuario u, Long idSesion) {
        Sesion s = sesionPara(u, idSesion);
        if (!s.estaVigente()) {
            throw new ReglaNegocioException("La sesión ya no está pendiente.");
        }
        return s;
    }

    private List<Bloque> libresDeLaSemana(Trabajo t, LocalDate semana) {
        LocalDate lunes = semana.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDateTime ahora = LocalDateTime.now(reloj);
        double horas = t.duracionSesionHoras();
        return bloques.findByTatuadorIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(t.getTatuador().getId(), lunes,
                lunes.plusDays(6)).stream()
                .filter(b -> !b.inicio().isBefore(ahora))
                .filter(Bloque::estaLibre)
                .filter(b -> b.cabe(horas))
                .toList();
    }

    private static void exigirPersonalSiEsPorElEstudio(Usuario u, boolean porElEstudio) {
        if (porElEstudio && u.esCliente()) {
            throw new AccesoDenegadoException("Solo el personal del estudio puede registrar una cancelación del estudio.");
        }
    }

    /** Si el índice único detecta otra sesión vigente en el bloque, se informa como en el flujo 6a. */
    private void guardarDetectandoChoque(Trabajo t) {
        try {
            trabajos.flush(); // t ya está administrado: basta con enviar los cambios a la base
        } catch (DataIntegrityViolationException e) {
            throw new BloqueNoDisponibleException();
        }
    }
}
