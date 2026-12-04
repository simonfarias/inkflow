package cl.usach.inkflow.persistencia;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import cl.usach.inkflow.dominio.NoEncontradoException;

/** Implementación sobre una carpeta del servidor (en producción, el volumen persistente del LAB4). */
@Component
public class AlmacenArchivosLocal implements AlmacenArchivos {

    private final Path raiz;

    public AlmacenArchivosLocal(@Value("${inkflow.archivos.directorio}") String directorio) {
        this.raiz = Path.of(directorio).toAbsolutePath().normalize();
        try {
            Files.createDirectories(raiz);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo crear la carpeta de archivos " + raiz, e);
        }
    }

    @Override
    public String guardar(Archivo archivo) {
        // El nombre lo genera el sistema: el del usuario nunca se usa como ruta.
        String ruta = UUID.randomUUID() + extension(archivo.nombreOriginal());
        try {
            Files.write(raiz.resolve(ruta), archivo.contenido());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar el archivo", e);
        }
        return ruta;
    }

    @Override
    public Archivo leer(String ruta) {
        Path archivo = raiz.resolve(ruta).normalize();
        if (!archivo.startsWith(raiz) || !Files.isRegularFile(archivo)) {
            throw new NoEncontradoException("el archivo");
        }
        try {
            return new Archivo(ruta, Files.probeContentType(archivo), Files.readAllBytes(archivo));
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el archivo", e);
        }
    }

    private static String extension(String nombre) {
        if (nombre == null || !nombre.contains(".")) {
            return "";
        }
        String ext = nombre.substring(nombre.lastIndexOf('.')).toLowerCase(Locale.ROOT);
        return ext.matches("\\.(jpg|jpeg|png|pdf)") ? ext : "";
    }
}
