package cl.usach.inkflow.dominio;

import static cl.usach.inkflow.dominio.Fabrica.AHORA;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class TrabajoTest {

    @Nested
    @DisplayName("Cotización (RF01, RF02, RF15)")
    class Cotizacion_ {

        @Test
        void unaSolicitudNuevaQuedaEnEstadoSolicitado() {
            assertThat(Fabrica.trabajoSolicitado().getEstado()).isEqualTo(EstadoTrabajo.SOLICITADO);
        }

        @Test
        void responderLaCotizacionPasaElTrabajoACotizado() {
            Trabajo t = Fabrica.trabajoSolicitado();
            t.cotizar(new Cotizacion(TipoPrecio.CERRADO, 80_000, 1, 2.0, 20_000), 20_000);
            assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.COTIZADO);
        }

        @Test
        void unAbonoMenorAlMinimoDeLaPoliticaSeRechaza() {
            Trabajo t = Fabrica.trabajoSolicitado();
            assertThatThrownBy(() -> t.cotizar(new Cotizacion(TipoPrecio.CERRADO, 80_000, 1, 2.0, 19_999), 20_000))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("mínimo");
            assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.SOLICITADO);
        }

        @Test
        void unAbonoIgualAlMinimoYAlValorSeAcepta() {
            Trabajo t = Fabrica.trabajoSolicitado();
            t.cotizar(new Cotizacion(TipoPrecio.CERRADO, 20_000, 1, 2.0, 20_000), 20_000);
            assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.COTIZADO);
        }

        @Test
        void enPrecioCerradoElAbonoNoPuedeSuperarElValor() {
            Trabajo t = Fabrica.trabajoSolicitado();
            assertThatThrownBy(() -> t.cotizar(new Cotizacion(TipoPrecio.CERRADO, 30_000, 1, 2.0, 30_001), 20_000))
                    .isInstanceOf(ReglaNegocioException.class);
        }

        @Test
        void unValorNoPositivoSeRechaza() {
            Trabajo t = Fabrica.trabajoSolicitado();
            assertThatThrownBy(() -> t.cotizar(new Cotizacion(TipoPrecio.CERRADO, 0, 1, 2.0, 20_000), 20_000))
                    .isInstanceOf(ReglaNegocioException.class);
        }

        @Test
        void soloSePuedeCotizarUnTrabajoSolicitado() {
            Trabajo t = Fabrica.trabajoAceptado();
            assertThatThrownBy(() -> t.cotizar(new Cotizacion(TipoPrecio.CERRADO, 80_000, 1, 2.0, 20_000), 20_000))
                    .isInstanceOf(ReglaNegocioException.class);
        }

        @Test
        void aceptarLaCotizacionPasaAAceptado() {
            assertThat(Fabrica.trabajoAceptado().getEstado()).isEqualTo(EstadoTrabajo.ACEPTADO);
        }

        @Test
        void rechazarLaCotizacionPasaACancelado() {
            Trabajo t = Fabrica.trabajoSolicitado();
            t.cotizar(new Cotizacion(TipoPrecio.CERRADO, 80_000, 1, 2.0, 20_000), 20_000);
            t.rechazarCotizacion();
            assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.CANCELADO);
        }

        @Test
        void noSePuedeAceptarUnTrabajoSinCotizar() {
            Trabajo t = Fabrica.trabajoSolicitado();
            assertThatThrownBy(t::aceptarCotizacion).isInstanceOf(ReglaNegocioException.class);
        }
    }

    @Nested
    @DisplayName("Abonos y saldo (RF03, RN02, RN05)")
    class Abonos {

        @Test
        void elValorAcordadoPorSesionEsValorPorSesionesEstimadas() {
            assertThat(Fabrica.trabajoAceptado().valorAcordado()).isEqualTo(600_000);
        }

        @Test
        void sinAbonosElSaldoEsElValorAcordado() {
            assertThat(Fabrica.trabajoAceptado().saldoPendiente()).isEqualTo(600_000);
        }

        @Test
        void unAbonoPendienteNoDescuentaSaldo() {
            Trabajo t = Fabrica.trabajoAceptado();
            t.registrarAbonoPendiente(40_000, "c.pdf", AHORA);
            assertThat(t.saldoPendiente()).isEqualTo(600_000);
            assertThat(t.tieneAbonoVigente()).isFalse();
        }

        @Test
        void validarElPrimerAbonoPasaAConAbonoYDescuentaElSaldo() {
            Trabajo t = Fabrica.trabajoAceptado();
            Abono a = t.registrarAbonoPendiente(40_000, "c.pdf", AHORA);
            t.validarAbono(a, Fabrica.recepcion(), AHORA);
            assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.CON_ABONO);
            assertThat(t.tieneAbonoVigente()).isTrue();
            assertThat(t.saldoPendiente()).isEqualTo(560_000);
            assertThat(a.getValidadoPor()).isNotNull();
            assertThat(a.getFechaValidacion()).isEqualTo(AHORA);
        }

        @Test
        void validarElAbonoConfirmaLaSesionPrerreservada() {
            Trabajo t = Fabrica.trabajoAceptado();
            Bloque b = Fabrica.bloque(t.getTatuador(), 3, 11, 14);
            Abono a = t.registrarAbonoPendiente(40_000, "c.pdf", AHORA);
            Sesion s = t.reservarSesion(b, AHORA);
            assertThat(s.getEstado()).isEqualTo(EstadoSesion.PRERRESERVADA);

            t.validarAbono(a, Fabrica.recepcion(), AHORA);

            assertThat(s.getEstado()).isEqualTo(EstadoSesion.CONFIRMADA);
        }

        @Test
        void rechazarElComprobanteAnulaLaPrerreservaYLiberaElBloque() {
            Trabajo t = Fabrica.trabajoAceptado();
            Bloque b = Fabrica.bloque(t.getTatuador(), 3, 11, 14);
            Abono a = t.registrarAbonoPendiente(40_000, "c.pdf", AHORA);
            Sesion s = t.reservarSesion(b, AHORA);

            t.rechazarAbono(a, "La transferencia no llegó");

            assertThat(a.getEstado()).isEqualTo(EstadoAbono.RECHAZADO);
            assertThat(a.getMotivoRechazo()).isEqualTo("La transferencia no llegó");
            assertThat(s.getEstado()).isEqualTo(EstadoSesion.CANCELADA);
            assertThat(b.estaLibre()).isTrue();
        }

        @Test
        void noSePuedeReservarOtraHoraMientrasHayUnaPrerreservada() {
            Trabajo t = Fabrica.trabajoAceptado();
            t.registrarAbonoPendiente(40_000, "c.pdf", AHORA);
            t.reservarSesion(Fabrica.bloque(t.getTatuador(), 3, 11, 14), AHORA);

            assertThat(t.tieneSesionPrerreservada()).isTrue();
            assertThatThrownBy(() -> t.reservarSesion(Fabrica.bloque(t.getTatuador(), 4, 11, 14), AHORA))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("prerreservada");
        }

        @Test
        void rechazarExigeUnMotivo() {
            Trabajo t = Fabrica.trabajoAceptado();
            Abono a = t.registrarAbonoPendiente(40_000, "c.pdf", AHORA);
            assertThatThrownBy(() -> t.rechazarAbono(a, "  ")).isInstanceOf(ReglaNegocioException.class);
        }

        @Test
        void noSeRegistranAbonosEnUnTrabajoSolicitadoOCotizado() {
            Trabajo t = Fabrica.trabajoSolicitado();
            assertThatThrownBy(() -> t.registrarAbonoPendiente(40_000, "c.pdf", AHORA))
                    .isInstanceOf(ReglaNegocioException.class)
                    .hasMessageContaining("Solicitado");
        }

        @Test
        void unAbonoRegistradoPorOtroMedioQuedaValidadoAlTiro() {
            Trabajo t = Fabrica.trabajoAceptado();
            Abono a = t.registrarAbonoValidado(40_000, AHORA.toLocalDate(), "c.pdf", Fabrica.recepcion(), AHORA);
            assertThat(a.getEstado()).isEqualTo(EstadoAbono.VALIDADO);
            assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.CON_ABONO);
        }

        @Test
        void perderElAbonoVigenteDevuelveElTrabajoAAceptado() {
            Trabajo t = Fabrica.trabajoAceptado();
            t.registrarAbonoValidado(40_000, AHORA.toLocalDate(), "c.pdf", Fabrica.recepcion(), AHORA);
            t.perderAbonoVigente();
            assertThat(t.tieneAbonoVigente()).isFalse();
            assertThat(t.getEstado()).isEqualTo(EstadoTrabajo.ACEPTADO);
            assertThat(t.saldoPendiente()).isEqualTo(600_000);
        }
    }

    @Nested
    @DisplayName("Reservas (RF07, RN02, RN03)")
    class Reservas {

        @Test
        void conAbonoVigenteLaSesionQuedaConfirmada() {
            Trabajo t = Fabrica.trabajoAceptado();
            t.registrarAbonoValidado(40_000, AHORA.toLocalDate(), "c.pdf", Fabrica.recepcion(), AHORA);
            Sesion s = t.reservarSesion(Fabrica.bloque(t.getTatuador(), 3, 11, 14), AHORA);
            assertThat(s.getEstado()).isEqualTo(EstadoSesion.CONFIRMADA);
            assertThat(s.getFechaAceptacionCondiciones()).isEqualTo(AHORA);
        }

        @Test
        void sinAbonoVigenteLaSesionQuedaPrerreservada() {
            Trabajo t = Fabrica.trabajoAceptado();
            Sesion s = t.reservarSesion(Fabrica.bloque(t.getTatuador(), 3, 11, 14), AHORA);
            assertThat(s.getEstado()).isEqualTo(EstadoSesion.PRERRESERVADA);
        }

        @Test
        void reservarOcupaElBloque() {
            Trabajo t = Fabrica.trabajoAceptado();
            Bloque b = Fabrica.bloque(t.getTatuador(), 3, 11, 14);
            t.reservarSesion(b, AHORA);
            assertThat(b.estaLibre()).isFalse();
        }

        @Test
        void unBloqueOcupadoNoSePuedeReservarDeNuevo() {
            Trabajo t = Fabrica.trabajoAceptado();
            Bloque b = Fabrica.bloque(t.getTatuador(), 3, 11, 14);
            t.reservarSesion(b, AHORA);
            Trabajo otro = Fabrica.trabajoAceptado(t.getTatuador());
            assertThatThrownBy(() -> otro.reservarSesion(b, AHORA)).isInstanceOf(BloqueNoDisponibleException.class);
        }

        @Test
        void unBloqueDondeNoCabeLaSesionSeRechaza() {
            Trabajo t = Fabrica.trabajoAceptado(); // sesiones de 3 h
            Bloque corto = Fabrica.bloque(t.getTatuador(), 3, 11, 13);
            assertThatThrownBy(() -> t.reservarSesion(corto, AHORA)).isInstanceOf(ReglaNegocioException.class);
        }

        @Test
        void noSePuedeReservarAntesDeAceptarLaCotizacion() {
            Trabajo t = Fabrica.trabajoSolicitado();
            Bloque b = Fabrica.bloque(t.getTatuador(), 3, 11, 14);
            assertThatThrownBy(() -> t.reservarSesion(b, AHORA)).isInstanceOf(ReglaNegocioException.class);
        }

        @Test
        void laProximaSesionEsLaVigenteMasCercana() {
            Trabajo t = Fabrica.trabajoAceptado();
            t.validarAbono(t.registrarAbonoPendiente(40_000, "c.pdf", AHORA), Fabrica.recepcion(), AHORA);
            Sesion lejana = t.reservarSesion(Fabrica.bloque(t.getTatuador(), 10, 11, 14), AHORA);
            Sesion cercana = t.reservarSesion(Fabrica.bloque(t.getTatuador(), 3, 11, 14), AHORA);
            assertThat(t.proximaSesion(AHORA)).containsSame(cercana);
            cercana.cancelar();
            assertThat(t.proximaSesion(AHORA)).containsSame(lejana);
        }
    }
}
