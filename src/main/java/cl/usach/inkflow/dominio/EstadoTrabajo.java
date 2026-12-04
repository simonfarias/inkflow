package cl.usach.inkflow.dominio;

/** Etapas de un trabajo (RN11). El orden de declaración es el orden de la línea de estados. */
public enum EstadoTrabajo {
    SOLICITADO("Solicitado"),
    COTIZADO("Cotizado"),
    ACEPTADO("Aceptado"),
    CON_ABONO("Con abono"),
    EN_CURSO("En curso"),
    TERMINADO("Terminado"),
    CANCELADO("Cancelado");

    private final String etiqueta;

    EstadoTrabajo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
