package cl.usach.inkflow.persistencia;

/**
 * Guarda y lee imágenes y PDF fuera de la carpeta pública (RNF07). Los servicios dependen de esta
 * interfaz y no de una implementación, para poder cambiar el disco local por otro almacenamiento.
 */
public interface AlmacenArchivos {

    /** Guarda el archivo y devuelve la ruta con la que se vuelve a leer. */
    String guardar(Archivo archivo);

    Archivo leer(String ruta);
}
