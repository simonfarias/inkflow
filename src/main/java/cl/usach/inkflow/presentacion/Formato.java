package cl.usach.inkflow.presentacion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Component;

import cl.usach.inkflow.dominio.Bloque;
import cl.usach.inkflow.dominio.Sesion;

/**
 * Formatos chilenos para las vistas ($120.000, "martes 24 de noviembre", "3 h"). Se usa desde
 * Thymeleaf como ${@fmt.pesos(...)}. Principio de familiaridad: fechas y montos como los escribe el estudio.
 */
@Component("fmt")
public class Formato {

    private static final Locale ES = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", ES);
    private static final DateTimeFormatter DIA_CORTO = DateTimeFormatter.ofPattern("EEE d MMM", ES);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("d MMM yyyy", ES);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("d MMM, HH:mm", ES);

    public String pesos(Integer monto) {
        return monto == null ? "—" : "$" + String.format("%,d", monto).replace(',', '.');
    }

    public String dia(LocalDate f) {
        return f == null ? "" : DIA.format(f);
    }

    public String diaCorto(LocalDate f) {
        return f == null ? "" : DIA_CORTO.format(f).replace(".", "");
    }

    public String fecha(LocalDate f) {
        return f == null ? "" : FECHA.format(f).replace(".", "");
    }

    public String fechaHora(LocalDateTime f) {
        return f == null ? "" : FECHA_HORA.format(f).replace(".", "");
    }

    public String hora(LocalTime h) {
        return h == null ? "" : HORA.format(h);
    }

    public String horas(Double h) {
        if (h == null) {
            return "";
        }
        return (h == Math.floor(h) ? String.valueOf(h.intValue()) : String.valueOf(h).replace('.', ',')) + " h";
    }

    public String rango(Bloque b) {
        return hora(b.getHoraInicio()) + " a " + hora(b.getHoraTermino());
    }

    /** "martes 24 de noviembre, 11:00 a 14:00" */
    public String sesion(Sesion s) {
        return dia(s.getBloque().getFecha()) + ", " + rango(s.getBloque());
    }

    public String bloque(Bloque b) {
        return dia(b.getFecha()) + ", " + rango(b);
    }
}
