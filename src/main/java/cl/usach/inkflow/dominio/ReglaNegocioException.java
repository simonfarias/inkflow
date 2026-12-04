package cl.usach.inkflow.dominio;

/**
 * Se lanza cuando una operación viola un requerimiento o una regla de negocio.
 * El mensaje está escrito para mostrárselo al usuario tal cual.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
