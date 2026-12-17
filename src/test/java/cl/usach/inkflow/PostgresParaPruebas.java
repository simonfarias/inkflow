package cl.usach.inkflow;

import java.io.IOException;
import java.io.UncheckedIOException;

import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.LauncherSessionListener;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;

/**
 * Permite correr las pruebas contra PostgreSQL 16 en vez de H2 (RNF06), sin instalar nada ni usar Docker:
 * <pre>./mvnw test -Dinkflow.pruebas.bd=postgres -DexcludedGroups=sistema</pre>
 * Al abrir la sesión de JUnit arranca un servidor PostgreSQL embebido en un puerto libre y apunta la
 * conexión de Spring a él (las propiedades del sistema tienen prioridad sobre application-test.properties).
 * Sin esa propiedad no hace nada y las pruebas usan H2, como siempre.
 */
public class PostgresParaPruebas implements LauncherSessionListener {

    public static final String PROPIEDAD = "inkflow.pruebas.bd";

    private EmbeddedPostgres servidor;

    public static boolean activo() {
        return "postgres".equalsIgnoreCase(System.getProperty(PROPIEDAD));
    }

    @Override
    public void launcherSessionOpened(LauncherSession session) {
        if (!activo()) {
            return;
        }
        try {
            servidor = EmbeddedPostgres.builder().start();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo arrancar PostgreSQL embebido", e);
        }
        System.setProperty("spring.datasource.url", servidor.getJdbcUrl("postgres", "postgres"));
        System.setProperty("spring.datasource.username", "postgres");
        System.setProperty("spring.datasource.password", "");
        System.setProperty("spring.datasource.driver-class-name", "org.postgresql.Driver");
        // "create" en vez de "create-drop": al cerrar la JVM el servidor ya se detuvo y no hay tablas que borrar.
        System.setProperty("spring.jpa.hibernate.ddl-auto", "create");
        System.out.println("[InkFlow] Pruebas contra PostgreSQL embebido: " + servidor.getJdbcUrl("postgres", "postgres"));
    }

    @Override
    public void launcherSessionClosed(LauncherSession session) {
        if (servidor != null) {
            try {
                servidor.close();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }
}
