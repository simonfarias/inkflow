package cl.usach.inkflow.servicio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * RNF06 y RNF02 en PostgreSQL: el esquema que genera Hibernate en el motor de producción tiene el índice
 * único que impide dos sesiones vigentes en el mismo bloque. Solo corre con -Dinkflow.pruebas.bd=postgres
 * (ver PostgresParaPruebas); con H2 se salta.
 */
@PruebaDeIntegracion
@EnabledIfSystemProperty(named = "inkflow.pruebas.bd", matches = "(?i)postgres")
class EsquemaPostgresTest {

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void laBaseEsPostgreSQL16() {
        assertThat(jdbc.queryForObject("select version()", String.class)).startsWith("PostgreSQL 16");
    }

    @Test
    void elBloqueVigenteTieneIndiceUnico() {
        List<String> indices = jdbc.queryForList(
                "select indexdef from pg_indexes where tablename = 'sesion' and indexdef ilike '%unique%'", String.class);
        assertThat(indices).anyMatch(d -> d.contains("bloque_vigente"));
    }
}
