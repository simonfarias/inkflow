package cl.usach.inkflow.dominio;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * Cuenta de cualquier persona que usa InkFlow (LAB3). La contraseña se guarda solo como hash (RNF04);
 * el hash lo calcula la capa de servicios con BCrypt.
 */
@Entity
@Table(name = "usuario")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, unique = true)
    private String correo;

    private String telefono;

    @Column(name = "hash_clave", nullable = false)
    private String hashClave;

    private boolean activo = true;

    protected Usuario() {
    }

    protected Usuario(String nombre, String correo, String telefono, String hashClave) {
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.hashClave = hashClave;
    }

    /** Compara por id cuando ambos están guardados; si no, por identidad (útil en pruebas sin base). */
    public boolean esElMismoQue(Usuario otro) {
        if (otro == null) {
            return false;
        }
        // Se usan los getters y no los campos: con Hibernate, "otro" puede ser un proxy perezoso.
        Long mio = getId();
        Long suyo = otro.getId();
        if (mio != null && suyo != null) {
            return mio.equals(suyo);
        }
        return this == otro;
    }

    public abstract boolean esCliente();

    public boolean tieneRol(Rol rol) {
        return false;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getHashClave() {
        return hashClave;
    }

    public boolean isActivo() {
        return activo;
    }

    /** Primer nombre, para saludos y textos cortos de la interfaz. */
    public String getNombreCorto() {
        return nombre.split(" ")[0];
    }
}
