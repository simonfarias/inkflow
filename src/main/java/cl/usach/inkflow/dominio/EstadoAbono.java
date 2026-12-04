package cl.usach.inkflow.dominio;

public enum EstadoAbono {
    PENDIENTE("Por validar"),
    VALIDADO("Validado"),
    RECHAZADO("Rechazado"),
    PERDIDO("Perdido"),
    DESCONTADO("Descontado");

    private final String etiqueta;

    EstadoAbono(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
