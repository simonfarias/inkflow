package cl.usach.inkflow.persistencia;

/** Archivo que sube un usuario (referencia o comprobante), ya leído en memoria. */
public record Archivo(String nombreOriginal, String tipoContenido, byte[] contenido) {

    public long tamano() {
        return contenido == null ? 0 : contenido.length;
    }
}
