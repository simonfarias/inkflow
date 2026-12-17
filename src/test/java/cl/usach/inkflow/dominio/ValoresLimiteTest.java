package cl.usach.inkflow.dominio;

import static cl.usach.inkflow.dominio.Fabrica.AHORA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Particiones de equivalencia y valores límite que quedaron pendientes en el LAB5 (secciones 3.8 a 3.10 del
 * plan de pruebas). Son pruebas unitarias del dominio, sin base de datos. Reloj: lunes 7 de diciembre de 2026.
 */
class ValoresLimiteTest {

    private static final int ABONO_MINIMO = 20_000;

    @Nested
    @DisplayName("3.8 · Fecha de la transferencia de un abono registrado (RF03.2)")
    class FechaTransferencia {

        private final LocalDate hoy = AHORA.toLocalDate();

        @Test
        @DisplayName("CP-VL-01 · ayer: válida")
        void ayerEsValida() {
            Trabajo t = Fabrica.trabajoAceptado();
            Abono a = t.registrarAbonoValidado(30_000, hoy.minusDays(1), "c.pdf", Fabrica.recepcion(), AHORA);
            assertThat(a.getEstado()).isEqualTo(EstadoAbono.VALIDADO);
        }

        @Test
        @DisplayName("CP-VL-02 · hoy (límite): válida")
        void hoyEsValida() {
            Trabajo t = Fabrica.trabajoAceptado();
            Abono a = t.registrarAbonoValidado(30_000, hoy, "c.pdf", Fabrica.recepcion(), AHORA);
            assertThat(a.getFechaTransferencia()).isEqualTo(hoy);
            assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.CON_ABONO);
        }

        @Test
        @DisplayName("CP-VL-03 · mañana (primer valor inválido): se rechaza y no se registra nada")
        void mananaSeRechaza() {
            Trabajo t = Fabrica.trabajoAceptado();
            assertThatThrownBy(() -> t.registrarAbonoValidado(30_000, hoy.plusDays(1), "c.pdf", Fabrica.recepcion(), AHORA))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("no puede ser futura");
            assertThat(t.getAbonos()).isEmpty();
            assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.ACEPTADO);
        }

        @Test
        @DisplayName("CP-VL-04 · sin fecha: se rechaza")
        void sinFechaSeRechaza() {
            Trabajo t = Fabrica.trabajoAceptado();
            assertThatThrownBy(() -> t.registrarAbonoValidado(30_000, null, "c.pdf", Fabrica.recepcion(), AHORA))
                    .isInstanceOf(ReglaNegocioException.class);
        }
    }

    @Nested
    @DisplayName("3.9 · Sesiones estimadas de la cotización (RF02.2): de 1 a 20")
    class SesionesEstimadas {

        @ParameterizedTest(name = "CP-VL-05 · {0} sesiones: válido")
        @ValueSource(ints = { 1, 2, 19, 20 })
        void dentroDelRango(int sesiones) {
            Trabajo t = Fabrica.trabajoSolicitado();
            assertThatNoException().isThrownBy(() -> t.cotizar(cotizacion(sesiones, 3.0), ABONO_MINIMO));
            assertThat(t.getCotizacion().getSesionesEstimadas()).isEqualTo(sesiones);
        }

        @ParameterizedTest(name = "CP-VL-06 · {0} sesiones: se rechaza")
        @ValueSource(ints = { -1, 0, 21 })
        void fueraDelRango(int sesiones) {
            Trabajo t = Fabrica.trabajoSolicitado();
            assertThatThrownBy(() -> t.cotizar(cotizacion(sesiones, 3.0), ABONO_MINIMO))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("entre 1 y 20");
            assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.SOLICITADO);
        }
    }

    @Nested
    @DisplayName("3.10 · Horas por sesión de la cotización (RF02.2): más de 0 y hasta 10")
    class HorasPorSesion {

        @ParameterizedTest(name = "CP-VL-07 · {0} h: válido")
        @ValueSource(doubles = { 0.5, 1.0, 9.5, 10.0 })
        void dentroDelRango(double horas) {
            Trabajo t = Fabrica.trabajoSolicitado();
            assertThatNoException().isThrownBy(() -> t.cotizar(cotizacion(1, horas), ABONO_MINIMO));
        }

        @ParameterizedTest(name = "CP-VL-08 · {0} h: se rechaza")
        @ValueSource(doubles = { 0.0, -1.0, 10.5 })
        void fueraDelRango(double horas) {
            Trabajo t = Fabrica.trabajoSolicitado();
            assertThatThrownBy(() -> t.cotizar(cotizacion(1, horas), ABONO_MINIMO))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("hasta 10 horas");
        }
    }

    private static Cotizacion cotizacion(int sesiones, double horas) {
        return new Cotizacion(TipoPrecio.CERRADO, 100_000, sesiones, horas, 20_000);
    }
}
