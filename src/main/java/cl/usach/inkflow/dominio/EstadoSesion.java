package cl.usach.inkflow.dominio;

public enum EstadoSesion {
    PRERRESERVADA("Prerreservada"),
    CONFIRMADA("Confirmada"),
    REALIZADA("Realizada"),
    CANCELADA("Cancelada"),
    INASISTENCIA("Inasistencia");

    private final String etiqueta;

    EstadoSesion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Una sesión vigente ocupa su bloque (RN03). */
    public boolean esVigente() {
        return this == PRERRESERVADA || this == CONFIRMADA;
    }
}
