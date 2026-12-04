package cl.usach.inkflow.dominio;

public enum TipoPrecio {
    CERRADO("Precio cerrado"),
    POR_SESION("Precio por sesión");

    private final String etiqueta;

    TipoPrecio(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
