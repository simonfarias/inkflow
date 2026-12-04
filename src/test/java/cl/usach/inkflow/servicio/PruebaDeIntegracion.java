package cl.usach.inkflow.servicio;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Contexto completo de Spring con H2, perfil de pruebas y reloj fijo. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest
@ActiveProfiles("test")
@Import({ DatosPrueba.class, DatosPrueba.RelojFijo.class })
public @interface PruebaDeIntegracion {
}
