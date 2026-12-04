package cl.usach.inkflow.servicio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;

import cl.usach.inkflow.dominio.Bloque;
import cl.usach.inkflow.dominio.BloqueNoDisponibleException;
import cl.usach.inkflow.dominio.Cliente;
import cl.usach.inkflow.dominio.Personal;
import cl.usach.inkflow.dominio.Trabajo;
import cl.usach.inkflow.persistencia.SesionRepositorio;

/**
 * RNF02: dos clientes intentan reservar el mismo bloque al mismo tiempo. Solo una reserva se confirma,
 * la otra recibe el aviso y el bloque queda con una sola sesión. Sin @Transactional, para que cada hilo
 * tenga su propia transacción, como dos solicitudes web reales.
 */
@PruebaDeIntegracion
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class ConcurrenciaReservaTest {

    @Autowired
    ServicioReserva servicio;
    @Autowired
    SesionRepositorio sesiones;
    @Autowired
    DatosPrueba datos;

    @RepeatedTest(5)
    void dosReservasSimultaneasDelMismoBloqueSoloConfirmanUna() throws Exception {
        Personal tatuador = datos.tatuador();
        Personal recepcion = datos.recepcion();
        Cliente camila = datos.cliente("Camila");
        Cliente diego = datos.cliente("Diego");
        Trabajo t1 = datos.conAbono(camila, tatuador, recepcion);
        Trabajo t2 = datos.conAbono(diego, tatuador, recepcion);
        Bloque bloque = datos.bloqueEn(tatuador, 72, 3);

        CountDownLatch largada = new CountDownLatch(1);
        ExecutorService hilos = Executors.newFixedThreadPool(2);
        List<Future<String>> resultados = new ArrayList<>();
        for (Callable<Object> reserva : List.<Callable<Object>>of(
                () -> servicio.reservar(camila, t1.getId(), bloque.getId(), true, null),
                () -> servicio.reservar(diego, t2.getId(), bloque.getId(), true, null))) {
            resultados.add(hilos.submit(() -> {
                largada.await();
                try {
                    reserva.call();
                    return "reservada";
                } catch (BloqueNoDisponibleException e) {
                    return "aviso";
                }
            }));
        }
        largada.countDown();
        List<String> obtenidos = new ArrayList<>();
        for (Future<String> f : resultados) {
            obtenidos.add(f.get());
        }
        hilos.shutdown();

        assertThat(obtenidos).containsExactlyInAnyOrder("reservada", "aviso");
        assertThat(sesiones.contarVigentesDelBloque(bloque.getId())).isEqualTo(1);
    }
}
