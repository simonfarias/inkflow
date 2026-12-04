package cl.usach.inkflow.servicio;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import cl.usach.inkflow.dominio.Bloque;
import cl.usach.inkflow.dominio.Cliente;
import cl.usach.inkflow.dominio.Consentimiento;
import cl.usach.inkflow.dominio.Cotizacion;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.Rol;
import cl.usach.inkflow.dominio.TipoPrecio;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.ZonaCuerpo;
import cl.usach.inkflow.persistencia.Archivo;
import cl.usach.inkflow.persistencia.BloqueRepositorio;
import cl.usach.inkflow.persistencia.TrabajoRepositorio;
import cl.usach.inkflow.persistencia.UsuarioRepositorio;

/**
 * Datos para las pruebas de integración. El reloj queda fijo en el lunes 7 de diciembre de 2026 a las
 * 10:00, para que los cálculos de anticipación (RN06) sean siempre iguales.
 */
@Component
public class DatosPrueba {

    public static final ZoneId ZONA = ZoneId.of("America/Santiago");
    public static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 7, 10, 0);
    public static final LocalDate HOY = AHORA.toLocalDate();

    private static final AtomicInteger SECUENCIA = new AtomicInteger();

    private final UsuarioRepositorio usuarios;
    private final TrabajoRepositorio trabajos;
    private final BloqueRepositorio bloques;

    public DatosPrueba(UsuarioRepositorio usuarios, TrabajoRepositorio trabajos, BloqueRepositorio bloques) {
        this.usuarios = usuarios;
        this.trabajos = trabajos;
        this.bloques = bloques;
    }

    @TestConfiguration
    public static class RelojFijo {
        @Bean
        @Primary
        Clock relojDePrueba() {
            return Clock.fixed(AHORA.atZone(ZONA).toInstant(), ZONA);
        }
    }

    private static String correo(String base) {
        return base + SECUENCIA.incrementAndGet() + "@prueba.cl";
    }

    public Cliente cliente(String nombre) {
        return usuarios.save(new Cliente(nombre, correo("cliente"), "+56900000000", "x", LocalDate.of(1995, 1, 1)));
    }

    public Personal personal(String nombre, Rol... roles) {
        return usuarios.save(new Personal(nombre, correo("personal"), "+56900000000", "x", Set.copyOf(Arrays.asList(roles))));
    }

    public Personal tatuador() {
        return personal("Tatuador de prueba", Rol.TATUADOR);
    }

    public Personal recepcion() {
        return personal("Recepción de prueba", Rol.RECEPCION);
    }

    /**
     * Guarda un trabajo nuevo. Si ya está guardado y hay una transacción abierta, solo envía sus cambios
     * (un merge crearía copias de las sesiones y abonos nuevos). Sin transacción, el objeto está separado
     * y se usa merge.
     */
    private Trabajo guardar(Trabajo t) {
        if (t.getId() == null || !TransactionSynchronizationManager.isActualTransactionActive()) {
            return trabajos.save(t);
        }
        trabajos.flush();
        return t;
    }

    public Trabajo solicitado(Cliente c, Personal tatuador) {
        return guardar(new Trabajo(c, tatuador, "Rosa con espinas", ZonaCuerpo.ANTEBRAZO, 15, AHORA));
    }

    /** Cotizado por sesión: 2 sesiones de 3 h a $100.000, abono $30.000. */
    public Trabajo cotizado(Cliente c, Personal tatuador) {
        Trabajo t = solicitado(c, tatuador);
        t.cotizar(new Cotizacion(TipoPrecio.POR_SESION, 100_000, 2, 3.0, 30_000), 20_000);
        return guardar(t);
    }

    public Trabajo aceptado(Cliente c, Personal tatuador) {
        Trabajo t = cotizado(c, tatuador);
        t.aceptarCotizacion();
        return guardar(t);
    }

    public Trabajo conAbono(Cliente c, Personal tatuador, Personal quienValida) {
        Trabajo t = aceptado(c, tatuador);
        t.registrarAbonoValidado(30_000, HOY, "comprobante.pdf", quienValida, AHORA);
        return guardar(t);
    }

    public Trabajo conConsentimiento(Trabajo t) {
        Consentimiento.firmar(t, Map.of("Alergias", "Ninguna", "Medicamentos", "Anticoagulantes"), AHORA);
        return guardar(t);
    }

    /** Bloque que empieza dentro de las horas indicadas desde AHORA y dura la cantidad de horas indicada. */
    public Bloque bloqueEn(Personal tatuador, int horasDesdeAhora, int duracionHoras) {
        LocalDateTime inicio = AHORA.plusHours(horasDesdeAhora);
        return bloques.save(new Bloque(tatuador, inicio.toLocalDate(), inicio.toLocalTime(),
                inicio.toLocalTime().plusHours(duracionHoras)));
    }

    // ------------------------------------------------------------------ archivos de prueba

    public static Archivo jpg() {
        return new Archivo("referencia.jpg", "image/jpeg", conCabecera(new byte[] { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF }, 100));
    }

    public static Archivo png() {
        return new Archivo("referencia.png", "image/png",
                conCabecera(new byte[] { (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A }, 100));
    }

    public static Archivo pdf() {
        return new Archivo("comprobante.pdf", "application/pdf", conCabecera("%PDF-1.7".getBytes(), 100));
    }

    public static Archivo jpgDeTamano(long bytes) {
        return new Archivo("grande.jpg", "image/jpeg", conCabecera(new byte[] { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF }, (int) bytes));
    }

    private static byte[] conCabecera(byte[] cabecera, int largo) {
        byte[] b = new byte[Math.max(largo, cabecera.length)];
        System.arraycopy(cabecera, 0, b, 0, cabecera.length);
        return b;
    }
}
