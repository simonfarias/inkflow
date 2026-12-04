package cl.usach.inkflow.persistencia;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.usach.inkflow.dominio.RegistroAcceso;

public interface RegistroAccesoRepositorio extends JpaRepository<RegistroAcceso, Long> {

    default RegistroAcceso guardar(RegistroAcceso r) {
        return save(r);
    }
}
