package cl.usach.inkflow.dominio;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;

/** Tatuadores, recepción y dueño. Una persona puede tener varios roles (sección 4 del documento). */
@Entity
@DiscriminatorValue("PERSONAL")
public class Personal extends Usuario {

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "personal_rol", joinColumns = @JoinColumn(name = "personal_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "rol")
    private Set<Rol> roles = new HashSet<>();

    protected Personal() {
    }

    public Personal(String nombre, String correo, String telefono, String hashClave, Set<Rol> roles) {
        super(nombre, correo, telefono, hashClave);
        this.roles = roles.isEmpty() ? new HashSet<>() : EnumSet.copyOf(roles);
    }

    @Override
    public boolean tieneRol(Rol rol) {
        return roles.contains(rol);
    }

    @Override
    public boolean esCliente() {
        return false;
    }

    public Set<Rol> getRoles() {
        return Set.copyOf(roles);
    }
}
