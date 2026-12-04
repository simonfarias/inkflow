package cl.usach.inkflow.config;

import java.util.Collection;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.Usuario;
import cl.usach.inkflow.persistencia.UsuarioRepositorio;

/**
 * RNF04: cada usuario entra con credenciales propias, solo a las funciones de su rol, y las
 * contraseñas se guardan con BCrypt. Es el "filtro de seguridad único" de la capa de presentación
 * (LAB4, sección 2.1): ninguna solicitud llega a un controlador sin pasar por aquí. Las reglas finas
 * (qué trabajo puede ver cada uno) las aplican los servicios.
 */
@Configuration
public class Seguridad {

    @Bean
    public SecurityFilterChain filtro(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/login", "/css/**", "/img/**", "/error", "/favicon.ico").permitAll()
                        .requestMatchers("/trabajos/nuevo").hasRole("CLIENTE")
                        .requestMatchers("/solicitudes/**", "/disponibilidad/**").hasRole("TATUADOR")
                        .requestMatchers("/abonos/**").hasAnyRole("TATUADOR", "RECEPCION")
                        .anyRequest().authenticated())
                .formLogin(f -> f
                        .loginPage("/login")
                        .usernameParameter("correo")
                        .passwordParameter("clave")
                        .defaultSuccessUrl("/trabajos", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(l -> l.logoutSuccessUrl("/login?salir").permitAll())
                .exceptionHandling(e -> e.accessDeniedPage("/acceso-denegado"));
        return http.build();
    }

    @Bean
    public PasswordEncoder codificador() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService usuariosDeInkFlow(UsuarioRepositorio usuarios) {
        return correo -> usuarios.findByCorreoIgnoreCase(correo.trim())
                .map(UsuarioAutenticado::new)
                .orElseThrow(() -> new UsernameNotFoundException("Correo no registrado"));
    }

    /** Lo que Spring Security guarda en la sesión: solo el id y los roles, nunca la entidad. */
    public static final class UsuarioAutenticado implements UserDetails {

        private final Long id;
        private final String correo;
        private final String hashClave;
        private final boolean activo;
        private final List<GrantedAuthority> roles;

        UsuarioAutenticado(Usuario u) {
            this.id = u.getId();
            this.correo = u.getCorreo();
            this.hashClave = u.getHashClave();
            this.activo = u.isActivo();
            this.roles = u instanceof Personal p
                    ? p.getRoles().stream().map(r -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + r.name())).toList()
                    : List.of(new SimpleGrantedAuthority("ROLE_CLIENTE"));
        }

        public Long getId() {
            return id;
        }

        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            return roles;
        }

        @Override
        public String getPassword() {
            return hashClave;
        }

        @Override
        public String getUsername() {
            return correo;
        }

        @Override
        public boolean isEnabled() {
            return activo;
        }
    }
}
