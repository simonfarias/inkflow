package cl.usach.inkflow.dominio;

public class NoEncontradoException extends RuntimeException {

    public NoEncontradoException(String que) {
        super("No se encontró " + que + ".");
    }
}
