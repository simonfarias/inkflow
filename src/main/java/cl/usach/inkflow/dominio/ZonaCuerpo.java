package cl.usach.inkflow.dominio;

/** Lista de opciones de la solicitud de cotización (RF01.1). */
public enum ZonaCuerpo {
    BRAZO("Brazo"),
    ANTEBRAZO("Antebrazo"),
    MANO("Mano o muñeca"),
    HOMBRO("Hombro"),
    PECHO("Pecho"),
    ESPALDA("Espalda"),
    ABDOMEN("Abdomen o costillas"),
    CUELLO("Cuello"),
    PIERNA("Pierna"),
    PIE("Pie o tobillo"),
    OTRA("Otra zona");

    private final String etiqueta;

    ZonaCuerpo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
