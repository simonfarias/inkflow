package cl.usach.inkflow.config;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import cl.usach.inkflow.dominio.Abono;
import cl.usach.inkflow.dominio.Bloque;
import cl.usach.inkflow.dominio.Cliente;
import cl.usach.inkflow.dominio.Consentimiento;
import cl.usach.inkflow.dominio.Cotizacion;
import cl.usach.inkflow.dominio.Estudio;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.PoliticaEstudio;
import cl.usach.inkflow.dominio.Rol;
import cl.usach.inkflow.dominio.TipoPrecio;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.dominio.ZonaCuerpo;
import cl.usach.inkflow.persistencia.AlmacenArchivos;
import cl.usach.inkflow.persistencia.Archivo;
import cl.usach.inkflow.persistencia.BloqueRepositorio;
import cl.usach.inkflow.persistencia.EstudioRepositorio;
import cl.usach.inkflow.persistencia.TrabajoRepositorio;
import cl.usach.inkflow.persistencia.UsuarioRepositorio;

/**
 * Al arrancar: crea el estudio con su política (siempre) y, si inkflow.datos-demo=true, usuarios
 * precargados (RF14 queda fuera del prototipo), horas libres y trabajos en distintos estados para
 * recorrer cada caso de uso. Las fechas se calculan desde hoy, así la demostración sirve cualquier día.
 */
@Component
public class DatosIniciales implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DatosIniciales.class);

    /** Contraseña de todas las cuentas de demostración (solo para el prototipo local). */
    public static final String CLAVE_DEMO = "inkflow123";

    private final EstudioRepositorio estudios;
    private final UsuarioRepositorio usuarios;
    private final TrabajoRepositorio trabajos;
    private final BloqueRepositorio bloques;
    private final AlmacenArchivos almacen;
    private final PasswordEncoder codificador;
    private final Clock reloj;
    private final boolean cargarDemo;

    public DatosIniciales(EstudioRepositorio estudios, UsuarioRepositorio usuarios, TrabajoRepositorio trabajos,
            BloqueRepositorio bloques, AlmacenArchivos almacen, PasswordEncoder codificador, Clock reloj,
            @Value("${inkflow.datos-demo:false}") boolean cargarDemo) {
        this.estudios = estudios;
        this.usuarios = usuarios;
        this.trabajos = trabajos;
        this.bloques = bloques;
        this.almacen = almacen;
        this.codificador = codificador;
        this.reloj = reloj;
        this.cargarDemo = cargarDemo;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (estudios.count() == 0) {
            estudios.save(new Estudio("Alter Ego Tattoo",
                    "Banco Estado · Cuenta Vista N.° 12345678 · Titular: Alter Ego SpA · RUT 76.123.456-7 · "
                            + "pagos@alterego.cl",
                    new PoliticaEstudio(20_000, 48, 1,
                            "Con 48 horas o más de anticipación puedes reagendar una vez y conservas tu abono. "
                                    + "Con menos de 48 horas, o si no vienes, pierdes el abono y para tomar otra hora "
                                    + "tienes que abonar de nuevo.")));
        }
        if (cargarDemo && usuarios.count() == 0) {
            cargarDemostracion();
        }
    }

    private void cargarDemostracion() {
        String hash = codificador.encode(CLAVE_DEMO);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        LocalDate hoy = ahora.toLocalDate();

        Cliente camila = usuarios.save(new Cliente("Camila Rojas", "camila@inkflow.cl", "+56 9 8765 4321", hash,
                LocalDate.of(1998, 5, 10)));
        Cliente diego = usuarios.save(new Cliente("Diego Soto", "diego@inkflow.cl", "+56 9 7654 3210", hash,
                LocalDate.of(1993, 11, 2)));
        Personal juanPablo = usuarios.save(new Personal("Juan Pablo Vera", "juanpablo@alterego.cl", "+56 9 6543 2109",
                hash, Set.of(Rol.TATUADOR)));
        Personal valentina = usuarios.save(new Personal("Valentina Muñoz", "valentina@alterego.cl", "+56 9 5432 1098",
                hash, Set.of(Rol.TATUADOR)));
        Personal recepcion = usuarios.save(new Personal("Francisca Leiva", "recepcion@alterego.cl", "+56 9 4321 0987",
                hash, Set.of(Rol.RECEPCION)));
        usuarios.save(new Personal("Rodrigo Alvear", "dueno@alterego.cl", "+56 9 3210 9876", hash, Set.of(Rol.DUENO)));

        // Horas libres de las próximas tres semanas (RF06). Juan Pablo: martes, jueves y sábado; Valentina: lunes, miércoles y viernes.
        for (int d = 1; d <= 21; d++) {
            LocalDate dia = hoy.plusDays(d);
            DayOfWeek dow = dia.getDayOfWeek();
            if (dow == DayOfWeek.TUESDAY || dow == DayOfWeek.THURSDAY || dow == DayOfWeek.SATURDAY) {
                bloque(juanPablo, dia, 12, 15);
                bloque(juanPablo, dia, 16, 20);
            }
            if (dow == DayOfWeek.MONDAY || dow == DayOfWeek.WEDNESDAY || dow == DayOfWeek.FRIDAY) {
                bloque(valentina, dia, 11, 15);
                bloque(valentina, dia, 15, 18);
            }
        }

        // 1. Camila, manga con Juan Pablo: cotización aceptada y sin abono (es el flujo de los wireframes).
        Trabajo manga = new Trabajo(camila, juanPablo,
                "Manga japonesa con olas y peonías, en el brazo izquierdo, del hombro al codo.", ZonaCuerpo.BRAZO, 45,
                ahora.minusDays(12));
        manga.cotizar(new Cotizacion(TipoPrecio.POR_SESION, 120_000, 5, 3.0, 40_000), 20_000);
        manga.aceptarCotizacion();
        trabajos.save(manga);

        // 2. Camila, golondrina: solicitud nueva que Juan Pablo debe responder (CU02).
        trabajos.save(new Trabajo(camila, juanPablo, "Golondrina tradicional pequeña, a color, en la muñeca derecha.",
                ZonaCuerpo.MANO, 6, ahora.minusHours(20)));

        // 3. Diego, rosa con Juan Pablo: abono validado y sesión confirmada mañana temprano (menos de 48 horas, CU08).
        Trabajo rosa = new Trabajo(diego, juanPablo, "Rosa con espinas en línea fina, en el antebrazo.",
                ZonaCuerpo.ANTEBRAZO, 15, ahora.minusDays(9));
        rosa.cotizar(new Cotizacion(TipoPrecio.CERRADO, 90_000, 1, 3.0, 30_000), 20_000);
        rosa.aceptarCotizacion();
        rosa.registrarAbonoValidado(30_000, hoy.minusDays(5), almacen.guardar(comprobante("Diego Soto", 30_000)),
                recepcion, ahora.minusDays(5));
        Bloque manana = bloque(juanPablo, hoy.plusDays(1), 8, 11);
        rosa.reservarSesion(manana, ahora.minusDays(5));
        Map<String, String> salud = new LinkedHashMap<>();
        salud.put("Alergias", "Alergia al látex");
        salud.put("Problemas de cicatrización o coagulación", "No");
        salud.put("Medicamentos", "Ninguno");
        salud.put("Enfermedades", "Asma leve");
        salud.put("Alcohol o drogas en las últimas 24 horas", "No");
        Consentimiento.firmar(rosa, salud, ahora.minusDays(5));
        trabajos.save(rosa);

        // 4. Diego, lettering con Valentina: cotizado, esperando que Diego acepte o rechace (CU15).
        Trabajo lettering = new Trabajo(diego, valentina, "Lettering \"memento\" en las costillas, letra gótica.",
                ZonaCuerpo.ABDOMEN, 20, ahora.minusDays(3));
        lettering.cotizar(new Cotizacion(TipoPrecio.CERRADO, 70_000, 1, 2.0, 20_000), 20_000);
        trabajos.save(lettering);

        // 5. Camila, mandala con Valentina: hora prerreservada con un comprobante por validar (CU03).
        Trabajo mandala = new Trabajo(camila, valentina, "Mandala geométrico en la parte alta de la espalda.",
                ZonaCuerpo.ESPALDA, 30, ahora.minusDays(6));
        mandala.cotizar(new Cotizacion(TipoPrecio.POR_SESION, 100_000, 2, 4.0, 30_000), 20_000);
        mandala.aceptarCotizacion();
        Bloque proxima = bloques.findByTatuadorIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(valentina.getId(),
                hoy.plusDays(3), hoy.plusDays(21)).stream().filter(b -> b.cabe(4.0)).findFirst().orElseThrow();
        mandala.reservarSesion(proxima, ahora.minusHours(3));
        Abono pendiente = mandala.registrarAbonoPendiente(30_000, almacen.guardar(comprobante("Camila Rojas", 30_000)),
                ahora.minusHours(3));
        trabajos.save(mandala);

        LOG.info("Datos de demostración cargados: 6 usuarios (clave \"{}\"), {} trabajos, {} horas. Abono por validar: {}",
                CLAVE_DEMO, trabajos.count(), bloques.count(), pendiente.getMonto());
    }

    private Bloque bloque(Personal tatuador, LocalDate dia, int desde, int hasta) {
        return bloques.save(new Bloque(tatuador, dia, LocalTime.of(desde, 0), LocalTime.of(hasta, 0)));
    }

    /** Dibuja un comprobante de transferencia de ejemplo (PNG) para la demostración. */
    private static Archivo comprobante(String nombre, int monto) {
        BufferedImage img = new BufferedImage(360, 220, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 360, 220);
        g.setColor(new Color(0x22, 0x22, 0x22));
        g.setStroke(new BasicStroke(2));
        g.drawRect(8, 8, 343, 203);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        g.drawString("Transferencia exitosa", 24, 44);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        g.drawString("Monto: $" + String.format("%,d", monto).replace(',', '.'), 24, 84);
        g.drawString("Desde: " + nombre, 24, 110);
        g.drawString("Para: Alter Ego SpA", 24, 136);
        g.drawString("Comprobante de ejemplo (demo InkFlow)", 24, 186);
        g.dispose();
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(img, "png", out);
            return new Archivo("comprobante.png", "image/png", out.toByteArray());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
