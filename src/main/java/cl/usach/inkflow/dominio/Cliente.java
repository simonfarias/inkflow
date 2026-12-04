package cl.usach.inkflow.dominio;

import java.time.LocalDate;
import java.time.Period;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CLIENTE")
public class Cliente extends Usuario {

    private LocalDate fechaNacimiento;

    private String rutOPasaporte;

    private String contactoEmergencia;

    protected Cliente() {
    }

    public Cliente(String nombre, String correo, String telefono, String hashClave, LocalDate fechaNacimiento) {
        super(nombre, correo, telefono, hashClave);
        this.fechaNacimiento = fechaNacimiento;
    }

    /** RN09: solo se atiende a mayores de 18 años. */
    public boolean esMayorDeEdad(LocalDate hoy) {
        return fechaNacimiento != null && Period.between(fechaNacimiento, hoy).getYears() >= 18;
    }

    @Override
    public boolean esCliente() {
        return true;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public String getRutOPasaporte() {
        return rutOPasaporte;
    }

    public String getContactoEmergencia() {
        return contactoEmergencia;
    }
}
