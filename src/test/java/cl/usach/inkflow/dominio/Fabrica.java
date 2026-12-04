package cl.usach.inkflow.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

/** Objetos de dominio listos para las pruebas unitarias (sin base de datos). */
final class Fabrica {

    static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 7, 10, 0);

    private Fabrica() {
    }

    static Cliente cliente() {
        return new Cliente("Camila Rojas", "camila@cliente.cl", "+56911111111", "hash",
                LocalDate.of(1998, 5, 10));
    }

    static Personal tatuador() {
        return new Personal("Juan Pablo", "juanpablo@alterego.cl", "+56922222222", "hash",
                Set.of(Rol.TATUADOR));
    }

    static Personal recepcion() {
        return new Personal("Recepción", "recepcion@alterego.cl", "+56933333333", "hash",
                Set.of(Rol.RECEPCION));
    }

    static Trabajo trabajoSolicitado() {
        return trabajoSolicitado(tatuador());
    }

    static Trabajo trabajoSolicitado(Personal tatuador) {
        return new Trabajo(cliente(), tatuador, "Manga japonesa con olas", ZonaCuerpo.BRAZO, 40, AHORA);
    }

    /** Trabajo cotizado por sesión: 5 sesiones de 3 h a $120.000, abono $40.000. */
    static Trabajo trabajoAceptado() {
        return trabajoAceptado(tatuador());
    }

    static Trabajo trabajoAceptado(Personal tatuador) {
        Trabajo t = trabajoSolicitado(tatuador);
        t.cotizar(new Cotizacion(TipoPrecio.POR_SESION, 120_000, 5, 3.0, 40_000), 20_000);
        t.aceptarCotizacion();
        return t;
    }

    static Bloque bloque(Personal tatuador, int diasDesdeHoy, int horaInicio, int horaTermino) {
        return new Bloque(tatuador, AHORA.toLocalDate().plusDays(diasDesdeHoy),
                LocalTime.of(horaInicio, 0), LocalTime.of(horaTermino, 0));
    }
}
