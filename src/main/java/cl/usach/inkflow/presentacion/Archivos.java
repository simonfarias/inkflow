package cl.usach.inkflow.presentacion;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import cl.usach.inkflow.persistencia.Archivo;

/** Convierte los archivos del formulario web al tipo que usan los servicios. */
final class Archivos {

    private Archivos() {
    }

    /** null si el usuario no eligió archivo. */
    static Archivo de(MultipartFile f) {
        if (f == null || f.isEmpty()) {
            return null;
        }
        try {
            return new Archivo(f.getOriginalFilename(), f.getContentType(), f.getBytes());
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el archivo subido", e);
        }
    }

    static List<Archivo> de(List<MultipartFile> archivos) {
        return archivos == null ? List.of() : archivos.stream().map(Archivos::de).filter(a -> a != null).toList();
    }
}
