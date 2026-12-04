package cl.usach.inkflow.dominio;

/** El usuario intenta ver o modificar algo que no le corresponde (RNF01, RNF04, RNF07). */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
