package cl.usach.inkflow.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.OrderColumn;

/**
 * Proyecto de tatuaje de un cliente con un tatuador asignado (RN01). Es la clase central del modelo:
 * se compone de su cotización, sus abonos y sus sesiones, por eso calcula el saldo y decide si una
 * reserva queda confirmada o prerreservada (patrones Experto y Creador del LAB4).
 */
@Entity
public class Trabajo {

    public static final int MAX_REFERENCIAS = 5;
    public static final int TAMANO_MIN_CM = 1;
    public static final int TAMANO_MAX_CM = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tatuador_id")
    private Personal tatuador;

    @Column(length = 2000, nullable = false)
    private String idea;

    @Enumerated(EnumType.STRING)
    private ZonaCuerpo zona;

    private int tamanoCm;

    @Enumerated(EnumType.STRING)
    private EstadoTrabajo estado;

    private LocalDateTime fechaSolicitud;

    @Embedded
    private Cotizacion cotizacion;

    /** Rutas de las imágenes de referencia en el almacén de archivos (hasta 5, RF01.1). */
    @ElementCollection
    @CollectionTable(name = "trabajo_referencia", joinColumns = @JoinColumn(name = "trabajo_id"))
    @OrderColumn(name = "posicion")
    @Column(name = "ruta")
    private List<String> referencias = new ArrayList<>();

    @OneToMany(mappedBy = "trabajo", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<Sesion> sesiones = new ArrayList<>();

    @OneToMany(mappedBy = "trabajo", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<Abono> abonos = new ArrayList<>();

    @OneToOne(mappedBy = "trabajo", cascade = CascadeType.ALL)
    private Consentimiento consentimiento;

    protected Trabajo() {
    }

    /** RF01.2: la solicitud crea el trabajo en estado Solicitado, con su cliente y su tatuador. */
    public Trabajo(Cliente cliente, Personal tatuador, String idea, ZonaCuerpo zona, int tamanoCm,
            LocalDateTime fechaSolicitud) {
        this.cliente = cliente;
        this.tatuador = tatuador;
        this.idea = idea;
        this.zona = zona;
        this.tamanoCm = tamanoCm;
        this.fechaSolicitud = fechaSolicitud;
        this.estado = EstadoTrabajo.SOLICITADO;
    }

    // ---------------------------------------------------------------- cotización (RF02, RF15)

    /** RF02.2 y RF02.3. */
    public void cotizar(Cotizacion nueva, int abonoMinimo) {
        exigirEstado(EstadoTrabajo.SOLICITADO, "responder la cotización");
        nueva.validar(abonoMinimo);
        this.cotizacion = nueva;
        this.estado = EstadoTrabajo.COTIZADO;
    }

    /** RF15.2. */
    public void aceptarCotizacion() {
        exigirEstado(EstadoTrabajo.COTIZADO, "aceptar la cotización");
        estado = EstadoTrabajo.ACEPTADO;
    }

    /** RF15.3. */
    public void rechazarCotizacion() {
        exigirEstado(EstadoTrabajo.COTIZADO, "rechazar la cotización");
        estado = EstadoTrabajo.CANCELADO;
    }

    public double duracionSesionHoras() {
        return cotizacion == null ? 0 : cotizacion.getDuracionSesionHoras();
    }

    public int valorAcordado() {
        return cotizacion == null ? 0 : cotizacion.valorAcordado();
    }

    // ---------------------------------------------------------------- abonos (RF03, RN02, RN05)

    /** Abonos y reservas solo desde que el cliente aceptó la cotización (RF03.2, CU03 4a). */
    public boolean admiteAbonos() {
        return estado == EstadoTrabajo.ACEPTADO || estado == EstadoTrabajo.CON_ABONO
                || estado == EstadoTrabajo.EN_CURSO;
    }

    /** RN05: valor acordado menos los abonos validados o descontados. */
    public int saldoPendiente() {
        int pagado = abonos.stream().filter(Abono::cuentaParaElSaldo).mapToInt(Abono::getMonto).sum();
        return valorAcordado() - pagado;
    }

    public boolean tieneAbonoVigente() {
        return abonoVigente().isPresent();
    }

    public Optional<Abono> abonoVigente() {
        return abonos.stream().filter(Abono::estaVigente).findFirst();
    }

    public boolean tieneAbonoPendiente() {
        return abonos.stream().anyMatch(a -> a.getEstado() == EstadoAbono.PENDIENTE);
    }

    /** CU18: el cliente sube su comprobante, que queda por validar. */
    public Abono registrarAbonoPendiente(int monto, String comprobante, LocalDateTime ahora) {
        exigirQueAdmitaAbonos();
        Abono a = new Abono(this, monto, comprobante, ahora.toLocalDate(), ahora);
        abonos.add(a);
        return a;
    }

    /** RF03.2: abono recibido por otro medio, que el personal registra ya validado. */
    public Abono registrarAbonoValidado(int monto, LocalDate fechaTransferencia, String comprobante,
            Personal quien, LocalDateTime ahora) {
        exigirQueAdmitaAbonos();
        if (fechaTransferencia == null || fechaTransferencia.isAfter(ahora.toLocalDate())) {
            throw new ReglaNegocioException("La fecha de la transferencia no puede ser futura.");
        }
        Abono a = new Abono(this, monto, comprobante, fechaTransferencia, ahora);
        abonos.add(a);
        a.validar(quien, ahora);
        alRecibirAbono();
        return a;
    }

    /** CU03 paso 4. */
    public void validarAbono(Abono a, Personal quien, LocalDateTime ahora) {
        exigirPropio(a);
        a.validar(quien, ahora);
        alRecibirAbono();
    }

    /** CU03 3a y RF07.5: sin abono vigente, la prerreserva se anula y el bloque queda libre. */
    public void rechazarAbono(Abono a, String motivo) {
        exigirPropio(a);
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("Indica el motivo del rechazo.");
        }
        a.rechazar(motivo);
        if (!tieneAbonoVigente() && !tieneAbonoPendiente()) {
            sesiones.stream().filter(s -> s.getEstado() == EstadoSesion.PRERRESERVADA).forEach(Sesion::cancelar);
        }
    }

    /** RN06: el cliente pierde el abono (cancelación tardía o inasistencia). */
    public void perderAbonoVigente() {
        abonoVigente().ifPresent(Abono::perder);
        if (estado == EstadoTrabajo.CON_ABONO) {
            estado = EstadoTrabajo.ACEPTADO;
        }
    }

    /** RN06: se reagendó conservando el abono vigente (una vez por abono). */
    public void registrarReagendamiento() {
        abonoVigente().ifPresent(Abono::registrarReagendamiento);
    }

    /** RF03.3: con el primer abono el trabajo pasa a Con abono y se confirman las prerreservas (RN02). */
    private void alRecibirAbono() {
        if (estado == EstadoTrabajo.ACEPTADO) {
            estado = EstadoTrabajo.CON_ABONO;
        }
        sesiones.stream().filter(s -> s.getEstado() == EstadoSesion.PRERRESERVADA).forEach(Sesion::confirmar);
    }

    // ---------------------------------------------------------------- sesiones (RF07, RN02, RN03)

    /**
     * Crea la sesión en el bloque elegido. Si hay abono vigente queda confirmada; si no, prerreservada
     * hasta que se valide el comprobante (RN02). El bloque deja de estar libre (RN03).
     */
    public Sesion reservarSesion(Bloque b, LocalDateTime aceptacionCondiciones) {
        if (!admiteAbonos()) {
            throw new ReglaNegocioException("Para reservar, primero hay que aceptar la cotización.");
        }
        if (!b.getTatuador().esElMismoQue(tatuador)) {
            throw new ReglaNegocioException("Esa hora es de otro tatuador.");
        }
        if (b.inicio().isBefore(aceptacionCondiciones)) {
            throw new ReglaNegocioException("Esa hora ya pasó.");
        }
        if (!b.cabe(duracionSesionHoras())) {
            throw new ReglaNegocioException("Tu sesión no cabe en esa hora.");
        }
        if (tieneSesionPrerreservada()) {
            throw new ReglaNegocioException(
                    "Ya tienes una hora prerreservada: espera a que el estudio valide tu abono antes de reservar otra.");
        }
        if (!b.estaLibre()) {
            throw new BloqueNoDisponibleException();
        }
        EstadoSesion estadoInicial = tieneAbonoVigente() ? EstadoSesion.CONFIRMADA : EstadoSesion.PRERRESERVADA;
        Sesion s = new Sesion(this, b, estadoInicial, aceptacionCondiciones);
        sesiones.add(s);
        b.agregarSesion(s);
        return s;
    }

    /** Una sola prerreserva a la vez: la hora queda tomada hasta que se valide o rechace el comprobante. */
    public boolean tieneSesionPrerreservada() {
        return sesiones.stream().anyMatch(s -> s.getEstado() == EstadoSesion.PRERRESERVADA);
    }

    public Optional<Sesion> proximaSesion(LocalDateTime ahora) {
        return sesiones.stream()
                .filter(Sesion::estaVigente)
                .filter(s -> !s.inicio().isBefore(ahora))
                .min(Comparator.comparing(Sesion::inicio));
    }

    /** Sesiones pendientes (prerreservadas o confirmadas), de la más cercana a la más lejana. */
    public List<Sesion> sesionesVigentes() {
        return sesiones.stream().filter(Sesion::estaVigente).sorted(Comparator.comparing(Sesion::inicio)).toList();
    }

    // ---------------------------------------------------------------- apoyo a la interfaz

    /** Línea de estados de la ficha (RN11), sin Cancelado. */
    public List<EstadoTrabajo> lineaDeEstados() {
        return Arrays.stream(EstadoTrabajo.values()).filter(e -> e != EstadoTrabajo.CANCELADO).toList();
    }

    public boolean alcanzo(EstadoTrabajo e) {
        return estado != EstadoTrabajo.CANCELADO && e.ordinal() <= estado.ordinal();
    }

    public void agregarReferencia(String ruta) {
        if (referencias.size() >= MAX_REFERENCIAS) {
            throw new ReglaNegocioException("Puedes adjuntar hasta " + MAX_REFERENCIAS + " imágenes de referencia.");
        }
        referencias.add(ruta);
    }

    public boolean tieneArchivo(String ruta) {
        return referencias.contains(ruta) || abonos.stream().anyMatch(a -> ruta.equals(a.getComprobante()));
    }

    private void exigirEstado(EstadoTrabajo esperado, String accion) {
        if (estado != esperado) {
            throw new ReglaNegocioException("No se puede " + accion + ": el trabajo está en estado "
                    + estado.getEtiqueta() + ".");
        }
    }

    /** CU03 4a: en Solicitado o Cotizado no se registran abonos. */
    public void exigirQueAdmitaAbonos() {
        if (!admiteAbonos()) {
            throw new ReglaNegocioException("No se pueden registrar abonos: el trabajo está en estado "
                    + estado.getEtiqueta() + ".");
        }
    }

    private void exigirPropio(Abono a) {
        if (!abonos.contains(a)) {
            throw new ReglaNegocioException("El abono no pertenece a este trabajo.");
        }
    }

    // ---------------------------------------------------------------- getters

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Personal getTatuador() {
        return tatuador;
    }

    public String getIdea() {
        return idea;
    }

    public ZonaCuerpo getZona() {
        return zona;
    }

    public int getTamanoCm() {
        return tamanoCm;
    }

    public EstadoTrabajo getEstado() {
        return estado;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public Cotizacion getCotizacion() {
        return cotizacion;
    }

    public List<String> getReferencias() {
        return List.copyOf(referencias);
    }

    public List<Sesion> getSesiones() {
        return List.copyOf(sesiones);
    }

    public List<Abono> getAbonos() {
        return List.copyOf(abonos);
    }

    public Consentimiento getConsentimiento() {
        return consentimiento;
    }

    void setConsentimiento(Consentimiento consentimiento) {
        this.consentimiento = consentimiento;
    }
}
