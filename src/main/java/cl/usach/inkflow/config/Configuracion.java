package cl.usach.inkflow.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Configuracion {

    /** Hora oficial de Chile. Los servicios piden la hora al reloj para que las pruebas puedan fijarla. */
    @Bean
    public Clock reloj() {
        return Clock.system(ZoneId.of("America/Santiago"));
    }
}
