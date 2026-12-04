package cl.usach.inkflow.dominio;

/** Otro usuario tomó el bloque antes (RN03, RNF02, flujo alternativo 6a de CU07). */
public class BloqueNoDisponibleException extends ReglaNegocioException {

    public BloqueNoDisponibleException() {
        super("Esa hora ya no está disponible: alguien la reservó recién. Elige otra hora.");
    }
}
