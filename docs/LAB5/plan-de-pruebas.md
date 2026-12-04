# LAB5 · Esbozo del plan de pruebas

InkFlow · FISO 2-2026 · Simón Farías, Franklin Miranda

Repositorio: <https://github.com/simonfarias/inkflow>

Este esbozo es la base del plan de pruebas completo del LAB6. Tiene dos partes:

- Casos de prueba basados en los requerimientos implementados en el prototipo (RF01, RF02, RF03, RF06, RF07, RF08, RF13 y RF15).
- Particiones de equivalencia con valores límite sobre las entradas más relevantes.

Casi todos los casos ya están automatizados con JUnit 5. La columna "Prueba automatizada" indica la clase y el método.

## 1. Alcance y enfoque

| Nivel | Qué cubre | Herramienta | Clases de prueba |
|---|---|---|---|
| Unidad (dominio) | Reglas de negocio sin base de datos: estados (RN11), saldo (RN05), abono vigente (RN02), superposición (RN04), plazo de 48 h (RN06) | JUnit 5 + AssertJ | `TrabajoTest`, `BloqueTest`, `PoliticaEstudioTest` |
| Integración (servicios) | Cada caso de uso con Spring, JPA y H2: transacciones, permisos por rol, archivos | `@SpringBootTest` con perfil `test` | `Servicio*Test`, `ValidadorArchivosTest` |
| Concurrencia | Dos reservas simultáneas del mismo bloque (RNF02) | Dos hilos con `CountDownLatch`, repetida 5 veces | `ConcurrenciaReservaTest` |
| Presentación | Cada pantalla se dibuja para su rol y se niega a los demás (RNF04) | MockMvc + Spring Security Test | `PantallasTest` |
| Manual | Recorrido de los flujos en un navegador de 360 px (RNF03) | Navegador con vista de celular | Sección 5 |

Rutas de las clases: `src/test/java/cl/usach/inkflow/{dominio,servicio,presentacion}`.

**Entorno.**

- **Base de datos.** H2 en memoria, perfil `test`.
- **Reloj fijo.** Las pruebas de servicio usan un reloj fijo en el lunes 7 de diciembre de 2026 a las 10:00 (`DatosPrueba.RelojFijo`), para que los plazos no dependan del día en que se corren.
- **Datos.** Cada prueba crea sus propios datos con `DatosPrueba`. `PantallasTest` usa los datos de demostración.

**Ejecución.** `./mvnw test`.

**Criterio de aprobación.** Un caso pasa si el sistema produce el resultado esperado y el estado del trabajo, la sesión, el bloque o el abono queda como indica la tabla. Las reglas que rechazan algo deben hacerlo con un mensaje que explique el motivo, y sin cambiar nada.

## 2. Casos de prueba basados en requerimientos

Formato de los ID: CP-RFxx-nn. Todos los casos automatizados pasan en la ejecución del 3 de diciembre de 2026 (sección 6).

### RF01 · Solicitar cotización (CU01)

| ID | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|
| CP-RF01-01 | RF01.1, RF01.2 | Cliente con sesión iniciada | Idea "Golondrina tradicional", zona Mano, 8 cm, tatuador Juan Pablo, 1 JPG | Se crea el trabajo en estado Solicitado, asignado a Juan Pablo, con 1 referencia | `ServicioCotizacionTest.solicitarCreaElTrabajoEnEstadoSolicitadoConSusReferencias` |
| CP-RF01-02 | RF01.3 | Ídem | Idea en blanco | Mensaje que nombra la idea; no se crea el trabajo | `ServicioCotizacionTest.sinIdeaIndicaCualDatoFalta` |
| CP-RF01-03 | RF01.3 | Ídem | Sin tatuador elegido | Mensaje que nombra al tatuador; no se crea el trabajo | `ServicioCotizacionTest.sinTatuadorIndicaCualDatoFalta` |
| CP-RF01-04 | RF01.1, CU01 3a | Ídem | Referencia PDF o un archivo `.jpg` que no es imagen | Se rechaza con el motivo y el formulario conserva lo escrito | `ValidadorArchivosTest.rechazaPdfComoReferencia`, `rechazaUnArchivoQueSoloTieneExtensionDeImagen` |

### RF02 · Responder cotización (CU02)

| ID | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|
| CP-RF02-01 | RF02.1 | Dos solicitudes, una para cada tatuador | Juan Pablo abre "Solicitudes" | Solo ve la suya | `ServicioCotizacionTest.elTatuadorSoloVeLasSolicitudesQueTieneAsignadas` |
| CP-RF02-02 | RF02.2, RF02.3 | Trabajo Solicitado asignado al tatuador | Precio cerrado $60.000, 1 sesión de 2 h, abono $20.000 | El trabajo pasa a Cotizado | `ServicioCotizacionTest.elTatuadorAsignadoRespondeYElTrabajoQuedaCotizado` |
| CP-RF02-03 | RF02.2, RF12.1 | Ídem; abono mínimo $20.000 | Abono $19.999 | Rechazo "El abono no puede ser menor al mínimo"; sigue Solicitado | `TrabajoTest.unAbonoMenorAlMinimoDeLaPoliticaSeRechaza` |
| CP-RF02-04 | CU02 5a | Ídem | Precio cerrado $30.000 con abono $30.001; o valor $0 | Rechazo con el motivo | `TrabajoTest.enPrecioCerradoElAbonoNoPuedeSuperarElValor`, `unValorNoPositivoSeRechaza` |
| CP-RF02-05 | RNF04 | Solicitud asignada a otro tatuador | Valentina intenta responderla | Acceso denegado | `ServicioCotizacionTest.otroTatuadorNoPuedeResponderLaCotizacion` |

### RF15 · Aceptar o rechazar cotización (CU15)

| ID | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|
| CP-RF15-01 | RF15.1, RF15.2 | Trabajo Cotizado del cliente | El cliente acepta | Pasa a Aceptado y la ficha ofrece "Reservar sesión" | `ServicioCotizacionTest.elClienteAceptaSuCotizacion` |
| CP-RF15-02 | RF15.3 | Ídem | El cliente rechaza y confirma | Pasa a Cancelado | `ServicioCotizacionTest.elClienteRechazaSuCotizacion` |
| CP-RF15-03 | RNF04 | Trabajo Cotizado de otro cliente | Otro cliente intenta aceptarlo | Acceso denegado | `ServicioCotizacionTest.otroClienteNoPuedeAceptarUnaCotizacionAjena` |
| CP-RF15-04 | RN11 | Trabajo Solicitado (sin cotizar) | Aceptar | Rechazo; el estado no cambia | `TrabajoTest.noSePuedeAceptarUnTrabajoSinCotizar` |

### RF06 · Definir disponibilidad (CU06)

| ID | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|
| CP-RF06-01 | RF06.1 | Tatuador sin horas ese día | Martes 8 dic, 11:00 a 14:00 | La hora queda creada y libre | `ServicioDisponibilidadTest.creaUnBloqueLibre` |
| CP-RF06-02 | RF06.2, RN04 | Hora 11:00–14:00 existente | 13:00 a 16:00 el mismo día | Rechazo que indica la hora en conflicto ("11:00") | `ServicioDisponibilidadTest.rechazaUnBloqueQueSeSuperponeEIndicaConCual` |
| CP-RF06-03 | CU06 3a | — | Fecha pasada, u hora de hoy que ya pasó | Rechazo con el motivo | `ServicioDisponibilidadTest.rechazaUnaFechaPasada`, `rechazaUnaHoraDeHoyQueYaPaso` |
| CP-RF06-04 | RF06.3 | Hora libre | Eliminar | Se elimina | `ServicioDisponibilidadTest.eliminaUnBloqueLibre` |
| CP-RF06-05 | RF06.3, CU06 3b | Hora con sesión reservada | Eliminar | Rechazo que dice que hay que cancelar o reagendar | `ServicioDisponibilidadTest.noEliminaUnBloqueReservado` |
| CP-RF06-06 | RNF04 | Hora de otro tatuador | Eliminar | Acceso denegado | `ServicioDisponibilidadTest.noEliminaElBloqueDeOtroTatuador` |

### RF07 · Reservar sesión (CU07, CU16, CU18)

| ID | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|
| CP-RF07-01 | RF07.1, CU16 | Sesiones de 3 h; el tatuador tiene horas libres de 3 h, 5 h y 2 h, más una ocupada; otro tatuador tiene una de 3 h | Ver horas de la semana | Aparecen solo las de 3 h y 5 h del tatuador asignado: no la de 2 h (no cabe), ni la ocupada, ni la del otro tatuador | `ServicioReservaTest.soloOfreceBloquesLibresFuturosDelTatuadorDondeCabeLaSesion` |
| CP-RF07-02 | RF07.2, RF07.3 | Trabajo con abono vigente | Elegir hora y aceptar las condiciones | Sesión Confirmada, hora ocupada, fecha de aceptación guardada | `ServicioReservaTest.conAbonoVigenteLaSesionQuedaConfirmadaYGuardaLaAceptacion` |
| CP-RF07-03 | RF07.2, CU18 | Trabajo Aceptado sin abono | Elegir hora, aceptar y subir un JPG | Sesión Prerreservada y abono Pendiente | `ServicioReservaTest.sinAbonoVigenteSubeElComprobanteYLaHoraQuedaPrerreservada` |
| CP-RF07-04 | CU18 2a | Ídem | Confirmar sin comprobante | Rechazo; no se reserva | `ServicioReservaTest.sinAbonoNiComprobanteNoReserva` |
| CP-RF07-05 | RF07.3, CU07 5a | Ídem | No aceptar las condiciones | No se reserva | `ServicioReservaTest.sinAceptarLasCondicionesNoReserva` |
| CP-RF07-06 | RF07.4, RN03 | Hora ya tomada por otro cliente | Reservarla | "Esa hora ya no está disponible"; vuelve a elegir | `ServicioReservaTest.unBloqueYaTomadoNoSeReservaDeNuevo` |
| CP-RF07-07 | RF07.4, RNF02 | Una hora libre y dos clientes | Ambos confirman al mismo tiempo | Una sola sesión vigente; el otro recibe el aviso | `ConcurrenciaReservaTest.dosReservasSimultaneasDelMismoBloqueSoloConfirmanUna` |
| CP-RF07-08 | RF07.5 | Sesión prerreservada | Recepción rechaza el comprobante | Sesión Cancelada y la hora vuelve a estar libre | `TrabajoTest.rechazarElComprobanteAnulaLaPrerreservaYLiberaElBloque` |
| CP-RF07-09 | RN02 | Ya hay una hora prerreservada | Intentar reservar otra | Rechazo hasta que se valide el abono | `TrabajoTest.noSePuedeReservarOtraHoraMientrasHayUnaPrerreservada` |
| CP-RF07-10 | RNF04 | Trabajo de otro cliente | Reservar | Acceso denegado | `ServicioReservaTest.unClienteNoPuedeReservarEnUnTrabajoAjeno` |

### RF03 · Validar abono (CU03)

| ID | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|
| CP-RF03-01 | RF03.1 | Comprobantes de trabajos de dos tatuadores | Abrir "Abonos" como recepción y como tatuador | Recepción ve todos; el tatuador, solo los de sus trabajos | `ServicioAbonoTest.laRecepcionVeTodosLosComprobantesPorValidar`, `elTatuadorSoloVeLosComprobantesDeSusTrabajos` |
| CP-RF03-02 | RF03.3, RF03.5 | Comprobante de $30.000 y sesión prerreservada; valor $200.000 | Validar | Abono Validado (con quién y cuándo); trabajo Con abono; sesión Confirmada; saldo $170.000 | `ServicioAbonoTest.validarPasaElTrabajoAConAbonoConfirmaLaSesionYActualizaElSaldo` |
| CP-RF03-03 | RF03.1, CU03 3a | Ídem | Rechazar con el motivo "No llegó" | Abono Rechazado con motivo; prerreserva anulada; hora libre | `ServicioAbonoTest.rechazarAnulaLaPrerreservaYLiberaElBloque` |
| CP-RF03-04 | RF03.1 | Ídem | Rechazar sin motivo | Rechazo "Indica el motivo" | `TrabajoTest.rechazarExigeUnMotivo` |
| CP-RF03-05 | RF03.2, CU03 1a | Trabajo Aceptado sin comprobante | Recepción registra $40.000 de hoy con un PDF | Abono Validado al tiro y trabajo Con abono | `ServicioAbonoTest.laRecepcionRegistraUnAbonoRecibidoPorOtroMedio` |
| CP-RF03-06 | CU03 4a | Trabajo Cotizado | Registrar un abono | Rechazo que indica el estado | `ServicioAbonoTest.noSeRegistraUnAbonoEnUnTrabajoCotizado` |
| CP-RF03-07 | RF03.2 | Trabajo Aceptado | Registrar sin comprobante | Rechazo | `ServicioAbonoTest.elAbonoRegistradoExigeComprobante` |
| CP-RF03-08 | RNF04 | — | Un cliente, u otro tatuador, intenta validar | Acceso denegado | `ServicioAbonoTest.unClienteNoPuedeValidarAbonos`, `otroTatuadorNoPuedeValidar` |

### RF08 · Cancelar o reagendar sesión (CU08)

| ID | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|
| CP-RF08-01 | RF08.2 | Sesión confirmada en 30 h | Abrir "Cancelar sesión" | Muestra "Faltan 30 horas" y que se pierde el abono | `ServicioReservaTest.laConsecuenciaAvisaQueSePierdeElAbonoConMenosDe48Horas` |
| CP-RF08-02 | RF08.2, RN06 | Sesión confirmada en 48 h exactas ◆ | Cancelar | Sesión Cancelada, hora libre, abono vigente | `ServicioReservaTest.cancelarCon48HorasOMasConservaElAbono` |
| CP-RF08-03 | RF08.2, RN06 | Sesión confirmada en 47 h ◆ | Cancelar | Abono Perdido; trabajo vuelve a Aceptado | `ServicioReservaTest.cancelarConMenosDe48HorasPierdeElAbono` |
| CP-RF08-04 | RF08.3, RN06 | Sesión confirmada en 72 h | Reagendar dos veces | La primera mueve la sesión y libera la hora anterior; la segunda se rechaza | `ServicioReservaTest.reagendarUnaVezConservaElAbonoYLaSegundaSeRechaza` |
| CP-RF08-05 | RF08.1 | Sesión confirmada | La recepción cancela "por el estudio" | El cliente conserva el abono | `ServicioReservaTest.siCancelaElEstudioElClienteConservaElAbono` |
| CP-RF08-06 | RF08.1, RNF04 | Ídem | El cliente marca "por el estudio", u otro tatuador cancela | Acceso denegado | `ServicioReservaTest.unClienteNoPuedeDecirQueCancelaElEstudio`, `otroTatuadorNoPuedeCancelarLaSesion` |
| CP-RF08-07 | RF08.4 | Sesión confirmada | Marcar inasistencia antes de la hora / después | Antes: rechazo. Después: Inasistencia y abono Perdido | `ServicioReservaTest.laInasistenciaNoSeMarcaAntesDeLaHora`, `laInasistenciaHacePerderElAbono` |

### RF13 · Consultar ficha del trabajo (CU13)

| ID | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|
| CP-RF13-01 | RF13.2 | Trabajos de dos tatuadores y dos clientes | Abrir la lista con cada rol | Recepción ve todos; tatuador y cliente, solo los suyos | `ServicioTrabajoTest.laRecepcionVeTodosLosTrabajos`, `elTatuadorSoloVeSusTrabajos`, `elClienteSoloVeSusTrabajos` |
| CP-RF13-02 | RF13.4 | Ídem | Buscar "camila" (minúsculas) y filtrar por estado | Coinciden solo los trabajos correspondientes | `ServicioTrabajoTest.seBuscaPorNombreDelClienteSinImportarMayusculas`, `seFiltraPorEstado` |
| CP-RF13-03 | RF13.1, RF13.3 | Datos de demostración | Abrir la ficha como cliente y como personal | Se dibuja sin errores; el cliente ve la ficha reducida | `PantallasTest.elClienteVeSusPantallas`, `elTatuadorVeSusPantallas`, `recepcionYDuenoVenSusPantallas` |
| CP-RF13-04 | CU13 4a | Ficha de otro cliente | Abrirla con el enlace | 403 "Sin acceso" | `ServicioTrabajoTest.nadieAbreUnaFichaAjenaAunqueTengaElEnlace`, `PantallasTest.cadaRolQuedaFueraDeLoQueNoLeCorresponde` |
| CP-RF13-05 | RF13.5, RNF01 | Trabajo con cuestionario | Abrirlo como tatuador asignado y como dueño | Se muestra y queda un `RegistroAcceso` con usuario, recurso y hora | `ServicioTrabajoTest.elTatuadorAsignadoVeElCuestionarioYQuedaRegistrado`, `elDuenoVeElCuestionario` |
| CP-RF13-06 | RF13.5, RNF01 | Ídem | Abrirlo como recepción y como cliente | 403 | `ServicioTrabajoTest.laRecepcionNoVeElCuestionarioDeSalud`, `PantallasTest.cadaRolQuedaFueraDeLoQueNoLeCorresponde` |
| CP-RF13-07 | RNF07 | Comprobante del trabajo A | El cliente del trabajo B pide el archivo por URL | Acceso denegado | `ServicioTrabajoTest.elClienteNoVeArchivosDeOtroTrabajo`, `noSeSirveUnArchivoQueNoEsDelTrabajo` |

## 3. Particiones de equivalencia y valores límite

Notación: CV = clase válida, CI = clase inválida. Los valores marcados con ◆ son casos límite.

### 3.1 Tamaño aproximado del tatuaje (RF01.1)

Entrada: entero en centímetros. Regla: obligatorio, de 1 a 100 cm.

| Clase | Descripción | Valores probados | Resultado esperado |
|---|---|---|---|
| CI-1 | Vacío | `null` | Rechazo "tamaño" |
| CI-2 | Menor que 1 | −5, 0 ◆ | Rechazo "El tamaño debe estar entre 1 y 100 cm" |
| CV-1 | De 1 a 100 | 1 ◆, 2 ◆, 50, 99 ◆, 100 ◆ | Se crea el trabajo con ese tamaño |
| CI-3 | Mayor que 100 | 101 ◆, 500 | Rechazo |

Pruebas: `ServicioCotizacionTest.aceptaTamanosEntre1Y100` (parametrizada), `rechazaTamanosFueraDeRango` (parametrizada) y `rechazaElTamanoVacio`. También se probó en el navegador con 101 (rechazo, conservando los datos escritos) y con 100 (aceptado).

### 3.2 Archivo subido: tamaño y formato (RF01.1, CU18, RF03.2)

Tamaño. Regla: de 1 byte a 10 MB (10 485 760 bytes).

| Clase | Descripción | Valores probados | Resultado esperado |
|---|---|---|---|
| CI-1 | Vacío | 0 bytes ◆ | Rechazo |
| CV-1 | De 1 byte a 10 MB | JPG de pocos bytes, 10 485 760 bytes ◆ | Aceptado |
| CI-2 | Más de 10 MB | 10 485 761 bytes ◆ | Rechazo "10 MB" |

Formato. El formato se reconoce por los primeros bytes del archivo, no por su nombre.

| Clase | Uso | Valores probados | Resultado esperado |
|---|---|---|---|
| CV-2 | Referencia o comprobante | JPG, PNG | Aceptado |
| CV-3 | Solo comprobante | PDF | Aceptado como comprobante |
| CI-3 | Referencia | PDF | Rechazo "JPG o PNG" |
| CI-4 | Cualquiera | GIF | Rechazo |
| CI-5 | Cualquiera | `foto.jpg` cuyo contenido no es imagen | Rechazo |

Pruebas: `ValidadorArchivosTest`, con 8 casos (`aceptaExactamente10Mb`, `rechazaUnByteSobre10Mb`, `rechazaUnArchivoVacio`, …).

### 3.3 Cantidad de referencias (RF01.1)

| Clase | Valores | Resultado esperado | Prueba |
|---|---|---|---|
| CV-1 | 0 (opcional), 1, 5 ◆ | Aceptado | `solicitarCreaElTrabajo…`, `aceptaExactamenteCincoReferencias` |
| CI-1 | 6 ◆ | Rechazo "hasta 5" | `rechazaMasDeCincoReferencias` |

### 3.4 Anticipación al cancelar o reagendar (RN06, RF08.2)

Entrada: tiempo entre el momento de la acción y el inicio de la sesión. Plazo de la política: 48 h.

| Clase | Descripción | Valores probados | Resultado esperado |
|---|---|---|---|
| CV-1 | 48 h o más | 48 h exactas ◆, 72 h, 5 días | Conserva el abono; puede reagendar una vez |
| CV-2 | Menos de 48 h, sesión futura | 47 h 59 min ◆, 47 h, 30 h | Pierde el abono; no puede reagendar |
| CV-3 | Sesión ya pasada | −1 h | No conserva el abono (inasistencia) |

Pruebas: `PoliticaEstudioTest.conExactamente48HorasSeConservaElAbono`, `conUnMinutoMenosDe48HorasSePierdeElAbono`, `unaSesionYaPasadaNoConservaElAbono`, `noPermiteReagendarConMenosDe48Horas`, y las de `ServicioReservaTest.CancelarYReagendar`. En el navegador, la sesión de Diego (13 h antes) mostró "pierdes el abono de $30.000" y, al confirmar, el abono quedó Perdido.

### 3.5 Monto del abono en la cotización (RF02.2, RF12.1, CU02 5a)

Regla: abono ≥ mínimo de la política ($20.000) y, en precio cerrado, abono ≤ valor.

| Clase | Valores (valor / abono) | Resultado esperado | Prueba |
|---|---|---|---|
| CI-1 | 80.000 / 19.999 ◆ | Rechazo "mínimo" | `TrabajoTest.unAbonoMenorAlMinimoDeLaPoliticaSeRechaza` |
| CV-1 | 20.000 / 20.000 ◆ (igual al mínimo y al valor) | Cotizado | `TrabajoTest.unAbonoIgualAlMinimoYAlValorSeAcepta` |
| CI-2 | 30.000 / 30.001 ◆ | Rechazo | `TrabajoTest.enPrecioCerradoElAbonoNoPuedeSuperarElValor` |
| CI-3 | Valor 0 ◆ | Rechazo "monto positivo" | `TrabajoTest.unValorNoPositivoSeRechaza` |

### 3.6 Superposición de horas (RN04, RF06.2)

Hora existente de 11:00 a 14:00, contra una hora nueva el mismo día.

| Clase | Valores probados | Resultado esperado |
|---|---|---|
| CV-1 Antes, sin tocarse | 8–10 | Se permite |
| CV-2 Toca el borde inicial | 8–11 ◆ | Se permite |
| CI-1 Se cruza o queda contenida | 10–12, 12–13, 11–14 (idéntica), 13–16, 10–15 (la contiene) | Rechazo |
| CV-3 Toca el borde final | 14–16 ◆ | Se permite |
| CV-4 Otro día u otro tatuador | Mismo horario | Se permite |

Pruebas: `BloqueTest.detectaSuperposicionConOtroBloqueDelMismoDia` (8 casos), `bloquesDeDistintoDiaNoSeSuperponen`, `ServicioDisponibilidadTest.permiteBloquesSeguidosQueSoloCompartenElBorde` y `otroTatuadorPuedeUsarElMismoHorario`.

### 3.7 Duración de la sesión frente a la hora libre (RF07.1)

Hora libre de 3 h.

| Clase | Sesión de | Resultado esperado |
|---|---|---|
| CV-1 Cabe | 2,5 h, 3 h ◆ | Se ofrece y se puede reservar |
| CI-1 No cabe | 3,5 h ◆ | No se ofrece; reservarla directamente se rechaza |

Pruebas: `BloqueTest.indicaSiCabeUnaSesion` (parametrizada), `TrabajoTest.unBloqueDondeNoCabeLaSesionSeRechaza`.

## 4. Requerimientos no funcionales cubiertos en esta etapa

| RNF | Caso | Cómo se verifica | Estado |
|---|---|---|---|
| RNF01 | CP-RF13-05 y CP-RF13-06 | Automatizado | Pasa |
| RNF02 | CP-RF07-07 | Automatizado, 5 repeticiones con dos hilos | Pasa |
| RNF03 | Recorrido a 360 px (sección 5); validar un abono toma 2 pasos y registrar uno, 3 | Manual | Pasa |
| RNF04 | Casos marcados RNF04 en la sección 2, `PantallasTest` y contraseñas guardadas con BCrypt (`PantallasTest.lasContrasenasSeGuardanConHash`) | Automatizado | Pasa |
| RNF07 | CP-RF13-07; los archivos se sirven solo desde el controlador, con `no-store` | Automatizado y manual | Pasa |
| RNF05 | Ficha y agenda en menos de 3 s con red 4G | Pendiente para el LAB6 | — |

## 5. Recorrido manual realizado (3 de diciembre de 2026)

En el navegador con vista de celular de 360 × 740 px y los datos de demostración, sin desplazamiento horizontal en ninguna pantalla:

1. **Camila (cliente).**
   - Pidió una cotización con tamaño 101: se rechazó y se conservaron la idea, el tatuador y la zona.
   - Con 100 cm y una referencia JPG, el trabajo se creó como Solicitado.
   - Reservó una hora para el manga. Sin comprobante y con un `.jpg` falso recibió los errores; con un PNG la hora quedó prerreservada.
   - En la ficha del mandala, que tenía una prerreserva, no aparece "Reservar sesión".
2. **Juan Pablo (tatuador).**
   - Respondió una cotización con abono $19.999 (rechazo, datos conservados) y luego con $50.000 (Cotizado).
   - En "Mi horario": agregó una hora que chocaba ("Se superpone con tu hora de 12:00 a 15:00"), creó otra válida y la eliminó.
   - Intentó eliminar una hora reservada y recibió el aviso.
   - Abrió el cuestionario de Diego.
3. **Recepción.**
   - Rechazó un comprobante sin motivo (aviso) y luego con motivo: la prerreserva se liberó.
   - Validó el comprobante del manga: sesión confirmada y saldo de $560.000.
   - Registró un abono con fecha futura (rechazo) y luego con fecha de hoy y PDF (validado).
   - Al abrir el cuestionario de salud recibió "Sin acceso" (403), y al abrir un trabajo inexistente, "No encontrado" (404).
4. **Diego (cliente).**
   - Aceptó la cotización del lettering.
   - En la sesión de mañana, "Reagendar" indicó que no se puede conservar el abono, y "Cancelar" avisó que faltan 13 horas y que pierde el abono de $30.000.
   - Al confirmar, el abono quedó Perdido y el trabajo volvió a Aceptado.

## 6. Resultado de la ejecución automatizada

`./mvnw test` del 3 de diciembre de 2026: **141 pruebas, 0 fallas, 0 errores**.

| Clase | Pruebas |
|---|---|
| `TrabajoTest` | 28 |
| `ServicioCotizacionTest` | 22 |
| `ServicioReservaTest` | 17 |
| `BloqueTest` | 15 |
| `ServicioTrabajoTest` | 12 |
| `ServicioAbonoTest` | 10 |
| `ServicioDisponibilidadTest` | 10 |
| `ValidadorArchivosTest` | 8 |
| `PantallasTest` | 7 |
| `PoliticaEstudioTest` | 6 |
| `ConcurrenciaReservaTest` | 5 |
| `InkFlowApplicationTests` | 1 |

## 7. Pendiente para el plan completo (LAB6)

- **RNF05.** Medir con las herramientas del navegador y la red limitada a 4G, con 15 trabajos activos por tatuador.
- **RNF03 en celulares reales.** Repetir la sección 5 en Android e iOS, contando los pasos de CU03.
- **PostgreSQL.** Correr la suite con el perfil `postgres` para verificar el índice único de RNF02 en PostgreSQL.
- **Particiones de las fechas.** Agregar la fecha de transferencia del abono (hoy ◆ / mañana ◆) y las sesiones estimadas (1 ◆, 20 ◆, 21 ◆).
- **Requerimientos nuevos.** Agregar casos para los RF que se implementen después (RF04, RF05, RF09 a RF12, RF14), con la misma estructura.
