package cl.usach.inkflow.servicio;

import java.util.Arrays;
import java.util.Set;

import cl.usach.inkflow.dominio.ReglaNegocioException;
import cl.usach.inkflow.persistencia.Archivo;

/**
 * Revisa los archivos que suben los usuarios (RF01.1, CU01 3a, CU18 2a). El formato se reconoce por
 * los primeros bytes del contenido y no por la extensión, que el usuario puede cambiar.
 */
public final class ValidadorArchivos {

    public static final long TAMANO_MAXIMO = 10L * 1024 * 1024;

    public enum Formato {
        JPG, PNG, PDF
    }

    public enum Uso {
        REFERENCIA(Set.of(Formato.JPG, Formato.PNG), "Las referencias deben ser imágenes JPG o PNG."),
        COMPROBANTE(Set.of(Formato.JPG, Formato.PNG, Formato.PDF), "El comprobante debe ser una foto (JPG o PNG) o un PDF.");

        private final Set<Formato> permitidos;
        private final String mensaje;

        Uso(Set<Formato> permitidos, String mensaje) {
            this.permitidos = permitidos;
            this.mensaje = mensaje;
        }
    }

    private static final byte[] FIRMA_JPG = { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF };
    private static final byte[] FIRMA_PNG = { (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A };
    private static final byte[] FIRMA_PDF = { '%', 'P', 'D', 'F' };

    private ValidadorArchivos() {
    }

    public static void validar(Archivo archivo, Uso uso) {
        if (archivo == null || archivo.tamano() == 0) {
            throw new ReglaNegocioException("El archivo está vacío.");
        }
        if (archivo.tamano() > TAMANO_MAXIMO) {
            throw new ReglaNegocioException("El archivo \"" + archivo.nombreOriginal() + "\" pesa más de 10 MB.");
        }
        Formato formato = detectar(archivo.contenido());
        if (formato == null || !uso.permitidos.contains(formato)) {
            throw new ReglaNegocioException(uso.mensaje);
        }
    }

    static Formato detectar(byte[] contenido) {
        if (empiezaCon(contenido, FIRMA_JPG)) {
            return Formato.JPG;
        }
        if (empiezaCon(contenido, FIRMA_PNG)) {
            return Formato.PNG;
        }
        if (empiezaCon(contenido, FIRMA_PDF)) {
            return Formato.PDF;
        }
        return null;
    }

    private static boolean empiezaCon(byte[] contenido, byte[] firma) {
        return contenido.length >= firma.length && Arrays.equals(contenido, 0, firma.length, firma, 0, firma.length);
    }
}
