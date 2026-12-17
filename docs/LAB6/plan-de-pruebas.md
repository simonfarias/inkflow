# LAB6 · Plan de pruebas y evidencia de ejecución

InkFlow · FISO 2-2026 · Simón Farías, Franklin Miranda

Repositorio: <https://github.com/simonfarias/inkflow>

Este plan completa el esbozo del LAB5 (`docs/LAB5/plan-de-pruebas.md`). Respecto de él, agrega:

- **Pruebas de sistema.** Un navegador Chromium real recorre la aplicación levantada en un puerto, en una pantalla de celular de 360 px.
- **Priorización por riesgo.** Los casos se ordenan según la criticidad de lo que protegen.
- **Pruebas en PostgreSQL 16.** La suite corre contra el motor de producción (RNF06).
- **Medición de RNF05.** Tiempos con la red limitada a 4G y 15 trabajos activos por tatuador.
- **Valores límite pendientes.** Los que quedaron abiertos en el LAB5.
- **Registro de defectos.** Cada defecto encontrado, con su corrección y la nueva ejecución.

## 1. Alcance

**Qué se prueba.** Los 8 requerimientos funcionales del prototipo, con sus casos de uso:

| RF | Caso de uso | Nombre |
|---|---|---|
| RF01 | CU01 | Solicitar cotización |
| RF02 | CU02 | Responder cotización |
| RF15 | CU15 | Aceptar o rechazar cotización |
| RF06 | CU06 | Definir disponibilidad |
| RF07 | CU07, CU16, CU18 | Reservar sesión, elegir hora y subir comprobante |
| RF03 | CU03 | Validar abono |
| RF08 | CU08 | Cancelar o reagendar sesión |
| RF13 | CU13 | Consultar ficha del trabajo |

También se prueban las reglas de negocio que usan (RN02 a RN06 y RN11) y los requerimientos no funcionales que se pueden verificar con el prototipo: RNF01 a RNF07.

**Qué queda fuera.** Los requerimientos que no están implementados no se prueban: RF04, RF05, RF09 a RF12 y RF14 (versiones del diseño, consentimiento, cierre de sesiones, agenda del estudio, política y registro de clientes). La sección 10 indica cómo agregarlos.

## 2. Estrategia: niveles de prueba

Se siguen los niveles de Sommerville (capítulo 8): pruebas de desarrollo (unidad y componentes), pruebas de sistema y pruebas de usuario. Cada nivel encuentra errores que el anterior no ve.

Un ejemplo de este laboratorio: DEF-02 (sección 8) pasó por todas las pruebas de servicio y de MockMvc, porque esas pruebas envían la petición directo al servidor. Solo apareció al probar con un navegador, que aplica las reglas del formulario HTML antes de enviar.

| Nivel | Qué verifica | Herramienta | Clases de prueba | Casos |
|---|---|---|---|---|
| Unidad | Reglas del dominio sin base de datos ni Spring: estados (RN11), saldo (RN05), abono vigente (RN02), superposición (RN04), plazo de 48 h (RN06), archivos y valores límite | JUnit 5 + AssertJ | `TrabajoTest`, `BloqueTest`, `PoliticaEstudioTest`, `ValoresLimiteTest`, `ValidadorArchivosTest` | 75 |
| Integración | Cada caso de uso a través de los servicios, con Spring, JPA y la base de datos: transacciones, permisos por rol, archivos y concurrencia. También cada pantalla dibujada por Thymeleaf para su rol (MockMvc) | `@SpringBootTest` con H2 y, aparte, con PostgreSQL 16 embebido | `Servicio*Test`, `ConcurrenciaReservaTest`, `PantallasTest`, `EsquemaPostgresTest`, `InkFlowApplicationTests` | 86 |
| Sistema | La aplicación completa en un puerto real, recorrida por un navegador como la usaría cada rol: flujos de punta a punta entre roles, seguridad, celular (RNF03) y tiempos con 4G (RNF05) | Playwright para Java + Chromium, pantalla de 360 × 740 px | Paquete `sistema`: `*SistemaTest` | 14 |
| Aceptación (manual) | Recorrido de los flujos en celulares reales y revisión con el estudio | Celular Android y iPhone, pauta de la sección 6.4 | — | 3 |

**Entorno.**

- **Java.** Java 17 como objetivo de compilación; las ejecuciones se hicieron con JDK 25 y el Maven Wrapper del repositorio, en Windows 11.
- **Base de datos.** H2 en memoria con el perfil `test`. Para la ejecución en PostgreSQL, un PostgreSQL 16.16 embebido (`io.zonky.test:embedded-postgres`) que arranca solo, sin Docker ni instalación (clase `PostgresParaPruebas`).
- **Reloj fijo.** Todas las pruebas que usan la hora la fijan en el lunes 7 de diciembre de 2026 a las 10:00 (`DatosPrueba.RelojFijo`), así los plazos de RN06 dan siempre lo mismo.
- **Datos.**
  - Las pruebas de servicio crean sus propios datos con `DatosPrueba`.
  - Las de sistema parten de los datos de demostración, en una base nueva para cada prueba. Los trabajos tienen siempre los mismos números:

    | N.º | Trabajo | Cliente | Estado al empezar |
    |---|---|---|---|
    | 1 | Manga | Camila | Aceptado |
    | 2 | Golondrina | Camila | Solicitado |
    | 3 | Rosa | Diego | Sesión mañana a las 8:00 |
    | 4 | Lettering | Diego | Cotizado |
    | 5 | Mandala | Camila | Prerreservado |

**Criterio de aprobación de un caso.**

- El sistema produce el resultado esperado.
- El estado del trabajo, la sesión, la hora o el abono queda como indica la tabla.
- Si una regla rechaza algo, el mensaje explica el motivo y no se cambia nada.

**Criterio de término.**

- Todos los casos automatizados pasan, con H2 y con PostgreSQL.
- No quedan defectos de severidad alta o media abiertos.
- Los casos manuales quedan ejecutados y registrados.

## 3. Análisis de riesgo y priorización

No todos los errores cuestan lo mismo. Por eso los casos se priorizan según el riesgo que cubren, y el riesgo se estima con dos factores:

- **Probabilidad.** Qué tan probable es que la funcionalidad falle: complejidad, concurrencia, reglas con plazos.
- **Impacto.** Qué pasa si falla: dinero del estudio o del cliente, datos sensibles, una hora perdida, o solo una molestia.

| ID | Riesgo | Probabilidad | Impacto | Prioridad | Requerimientos | Casos que lo cubren |
|---|---|---|---|---|---|---|
| R1 | Dos clientes quedan con la misma hora | Media (concurrencia) | Alto: un cliente llega y no hay sesión | **Alta** | RNF02, RN03, RF07.4 | CP-RF07-06, CP-RF07-07 (H2 y PostgreSQL), CP-SIS-06, CP-BD-02 |
| R2 | El abono o el saldo quedan mal: se pierde un abono que debía conservarse, o al revés | Media (reglas con plazos) | Alto: dinero y confianza del cliente | **Alta** | RF03, RF08, RN05, RN06 | CP-RF03-*, CP-RF08-*, sección 4.2 (3.4, 3.5, 3.8), CP-SIS-03, 05, 07 y 08 |
| R3 | Alguien sin permiso ve el cuestionario de salud | Baja | Muy alto: datos sensibles (Ley 21.719) | **Alta** | RNF01, RF13.5 | CP-RF13-05, CP-RF13-06, CP-SIS-11 |
| R4 | Un usuario ve o modifica trabajos, comprobantes o pantallas que no le corresponden | Media | Alto | **Alta** | RNF04, RNF07 | Casos marcados RNF04 en la sección 4.1, CP-RF13-04, CP-RF13-07, CP-SIS-10, CP-SIS-12 |
| R5 | Un flujo principal no se puede completar (cotizar, aceptar, reservar, validar) | Media | Alto: el estudio vuelve a WhatsApp | **Alta** | RF01, RF02, RF15, RF07, RF03 | CP-SIS-01 a CP-SIS-05, CP-SIS-09 |
| R6 | La aplicación se comporta distinto en PostgreSQL que en H2 | Media | Alto en producción | **Media** | RNF06 | CP-BD-01, CP-BD-02 |
| R7 | Datos de entrada mal validados: tamaños, archivos, montos, fechas | Media | Medio: datos incorrectos, corregibles | **Media** | RF01.1, RF02.2, RF03.2, RF06.2 | Sección 4.2 (3.1 a 3.10), CP-RF01-*, CP-RF02-03, CP-RF02-04, CP-RF06-* |
| R8 | La aplicación es incómoda o se corta en el celular | Media | Medio: errores al tocar, abandono | **Media** | RNF03 | CP-SIS-13, CP-MAN-01 a CP-MAN-03 |
| R9 | La ficha o la semana tardan con 4G | Baja | Medio | **Baja** | RNF05 | CP-SIS-14 |
| R10 | La lista o la búsqueda de trabajos muestra algo incompleto | Baja | Bajo | **Baja** | RF13.2, RF13.4 | CP-RF13-01 a CP-RF13-03 |

**Cómo se usa la prioridad.**

1. **Profundidad.** Los riesgos de prioridad alta tienen pruebas en los tres niveles automatizados: la regla en la unidad, el caso de uso en la integración y el flujo en el navegador. Los de prioridad baja tienen un solo nivel.
2. **Orden de ejecución.** La suite completa tarda unos 40 segundos y se corre entera antes de cada entrega. Si hay que elegir, por ejemplo al revisar un cambio pequeño o en la prueba manual, se ejecutan primero los casos de prioridad alta.
3. **Defectos.** Un defecto hereda la prioridad del riesgo que afecta y se corrige antes que los de menor prioridad.

La columna **Prioridad** de las tablas de casos usa esta escala.

## 4. Casos de prueba de unidad e integración

Formato de los ID: CP-RFxx-nn. La columna **Nivel** indica U (unidad) o I (integración); cuando un caso tiene pruebas en los dos niveles, se indican ambos. Los 51 casos vienen del esbozo del LAB5 y se mantienen; esta versión agrega el nivel y la prioridad.

### 4.1 Casos por requerimiento

#### RF01 · Solicitar cotización (CU01)

| ID | Nivel | Prioridad | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|---|---|
| CP-RF01-01 | I | Media | RF01.1, RF01.2 | Cliente con sesión iniciada | Idea "Golondrina tradicional", zona Mano, 8 cm, tatuador Juan Pablo, 1 JPG | Se crea el trabajo en estado Solicitado, asignado a Juan Pablo, con 1 referencia | `ServicioCotizacionTest.solicitarCreaElTrabajoEnEstadoSolicitadoConSusReferencias` |
| CP-RF01-02 | I | Media | RF01.3 | Ídem | Idea en blanco | Mensaje que nombra la idea; no se crea el trabajo | `ServicioCotizacionTest.sinIdeaIndicaCualDatoFalta` |
| CP-RF01-03 | I | Media | RF01.3 | Ídem | Sin tatuador elegido | Mensaje que nombra al tatuador; no se crea el trabajo | `ServicioCotizacionTest.sinTatuadorIndicaCualDatoFalta` |
| CP-RF01-04 | U | Media | RF01.1, CU01 3a | Ídem | Referencia PDF o un archivo `.jpg` que no es imagen | Se rechaza con el motivo y el formulario conserva lo escrito | `ValidadorArchivosTest.rechazaPdfComoReferencia`, `rechazaUnArchivoQueSoloTieneExtensionDeImagen` |

#### RF02 · Responder cotización (CU02)

| ID | Nivel | Prioridad | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|---|---|
| CP-RF02-01 | I | Media | RF02.1 | Dos solicitudes, una para cada tatuador | Juan Pablo abre "Solicitudes" | Solo ve la suya | `ServicioCotizacionTest.elTatuadorSoloVeLasSolicitudesQueTieneAsignadas` |
| CP-RF02-02 | I | Media | RF02.2, RF02.3 | Trabajo Solicitado asignado al tatuador | Precio cerrado $60.000, 1 sesión de 2 h, abono $20.000 | El trabajo pasa a Cotizado | `ServicioCotizacionTest.elTatuadorAsignadoRespondeYElTrabajoQuedaCotizado` |
| CP-RF02-03 | U | Media | RF02.2, RF12.1 | Ídem; abono mínimo $20.000 | Abono $19.999 | Rechazo "El abono no puede ser menor al mínimo"; sigue Solicitado | `TrabajoTest.unAbonoMenorAlMinimoDeLaPoliticaSeRechaza` |
| CP-RF02-04 | U | Media | CU02 5a | Ídem | Precio cerrado $30.000 con abono $30.001; o valor $0 | Rechazo con el motivo | `TrabajoTest.enPrecioCerradoElAbonoNoPuedeSuperarElValor`, `unValorNoPositivoSeRechaza` |
| CP-RF02-05 | I | Alta | RNF04 | Solicitud asignada a otro tatuador | Valentina intenta responderla | Acceso denegado | `ServicioCotizacionTest.otroTatuadorNoPuedeResponderLaCotizacion` |

#### RF15 · Aceptar o rechazar cotización (CU15)

| ID | Nivel | Prioridad | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|---|---|
| CP-RF15-01 | I | Media | RF15.1, RF15.2 | Trabajo Cotizado del cliente | El cliente acepta | Pasa a Aceptado y la ficha ofrece "Reservar sesión" | `ServicioCotizacionTest.elClienteAceptaSuCotizacion` |
| CP-RF15-02 | I | Media | RF15.3 | Ídem | El cliente rechaza y confirma | Pasa a Cancelado | `ServicioCotizacionTest.elClienteRechazaSuCotizacion` |
| CP-RF15-03 | I | Alta | RNF04 | Trabajo Cotizado de otro cliente | Otro cliente intenta aceptarlo | Acceso denegado | `ServicioCotizacionTest.otroClienteNoPuedeAceptarUnaCotizacionAjena` |
| CP-RF15-04 | U | Media | RN11 | Trabajo Solicitado (sin cotizar) | Aceptar | Rechazo; el estado no cambia | `TrabajoTest.noSePuedeAceptarUnTrabajoSinCotizar` |

#### RF06 · Definir disponibilidad (CU06)

| ID | Nivel | Prioridad | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|---|---|
| CP-RF06-01 | I | Media | RF06.1 | Tatuador sin horas ese día | Martes 8 dic, 11:00 a 14:00 | La hora queda creada y libre | `ServicioDisponibilidadTest.creaUnBloqueLibre` |
| CP-RF06-02 | I | Media | RF06.2, RN04 | Hora 11:00–14:00 existente | 13:00 a 16:00 el mismo día | Rechazo que indica la hora en conflicto ("11:00") | `ServicioDisponibilidadTest.rechazaUnBloqueQueSeSuperponeEIndicaConCual` |
| CP-RF06-03 | I | Media | CU06 3a | — | Fecha pasada, u hora de hoy que ya pasó | Rechazo con el motivo | `ServicioDisponibilidadTest.rechazaUnaFechaPasada`, `rechazaUnaHoraDeHoyQueYaPaso` |
| CP-RF06-04 | I | Media | RF06.3 | Hora libre | Eliminar | Se elimina | `ServicioDisponibilidadTest.eliminaUnBloqueLibre` |
| CP-RF06-05 | I | Media | RF06.3, CU06 3b | Hora con sesión reservada | Eliminar | Rechazo que dice que hay que cancelar o reagendar | `ServicioDisponibilidadTest.noEliminaUnBloqueReservado` |
| CP-RF06-06 | I | Alta | RNF04 | Hora de otro tatuador | Eliminar | Acceso denegado | `ServicioDisponibilidadTest.noEliminaElBloqueDeOtroTatuador` |

#### RF07 · Reservar sesión (CU07, CU16, CU18)

| ID | Nivel | Prioridad | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|---|---|
| CP-RF07-01 | I | Alta | RF07.1, CU16 | Sesiones de 3 h; el tatuador tiene horas libres de 3 h, 5 h y 2 h, más una ocupada; otro tatuador tiene una de 3 h | Ver horas de la semana | Aparecen solo las de 3 h y 5 h del tatuador asignado: no la de 2 h (no cabe), ni la ocupada, ni la del otro tatuador | `ServicioReservaTest.soloOfreceBloquesLibresFuturosDelTatuadorDondeCabeLaSesion` |
| CP-RF07-02 | I | Alta | RF07.2, RF07.3 | Trabajo con abono vigente | Elegir hora y aceptar las condiciones | Sesión Confirmada, hora ocupada, fecha de aceptación guardada | `ServicioReservaTest.conAbonoVigenteLaSesionQuedaConfirmadaYGuardaLaAceptacion` |
| CP-RF07-03 | I | Alta | RF07.2, CU18 | Trabajo Aceptado sin abono | Elegir hora, aceptar y subir un JPG | Sesión Prerreservada y abono Pendiente | `ServicioReservaTest.sinAbonoVigenteSubeElComprobanteYLaHoraQuedaPrerreservada` |
| CP-RF07-04 | I | Alta | CU18 2a | Ídem | Confirmar sin comprobante | Rechazo; no se reserva | `ServicioReservaTest.sinAbonoNiComprobanteNoReserva` |
| CP-RF07-05 | I | Alta | RF07.3, CU07 5a | Ídem | No aceptar las condiciones | No se reserva | `ServicioReservaTest.sinAceptarLasCondicionesNoReserva` |
| CP-RF07-06 | I | Alta | RF07.4, RN03 | Hora ya tomada por otro cliente | Reservarla | "Esa hora ya no está disponible"; vuelve a elegir | `ServicioReservaTest.unBloqueYaTomadoNoSeReservaDeNuevo` |
| CP-RF07-07 | I | Alta | RF07.4, RNF02 | Una hora libre y dos clientes | Ambos confirman al mismo tiempo | Una sola sesión vigente; el otro recibe el aviso | `ConcurrenciaReservaTest.dosReservasSimultaneasDelMismoBloqueSoloConfirmanUna` |
| CP-RF07-08 | U | Alta | RF07.5 | Sesión prerreservada | Recepción rechaza el comprobante | Sesión Cancelada y la hora vuelve a estar libre | `TrabajoTest.rechazarElComprobanteAnulaLaPrerreservaYLiberaElBloque` |
| CP-RF07-09 | U | Alta | RN02 | Ya hay una hora prerreservada | Intentar reservar otra | Rechazo hasta que se valide el abono | `TrabajoTest.noSePuedeReservarOtraHoraMientrasHayUnaPrerreservada` |
| CP-RF07-10 | I | Alta | RNF04 | Trabajo de otro cliente | Reservar | Acceso denegado | `ServicioReservaTest.unClienteNoPuedeReservarEnUnTrabajoAjeno` |

#### RF03 · Validar abono (CU03)

| ID | Nivel | Prioridad | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|---|---|
| CP-RF03-01 | I | Alta | RF03.1 | Comprobantes de trabajos de dos tatuadores | Abrir "Abonos" como recepción y como tatuador | Recepción ve todos; el tatuador, solo los de sus trabajos | `ServicioAbonoTest.laRecepcionVeTodosLosComprobantesPorValidar`, `elTatuadorSoloVeLosComprobantesDeSusTrabajos` |
| CP-RF03-02 | I | Alta | RF03.3, RF03.5 | Comprobante de $30.000 y sesión prerreservada; valor $200.000 | Validar | Abono Validado (con quién y cuándo); trabajo Con abono; sesión Confirmada; saldo $170.000 | `ServicioAbonoTest.validarPasaElTrabajoAConAbonoConfirmaLaSesionYActualizaElSaldo` |
| CP-RF03-03 | I | Alta | RF03.1, CU03 3a | Ídem | Rechazar con el motivo "No llegó" | Abono Rechazado con motivo; prerreserva anulada; hora libre | `ServicioAbonoTest.rechazarAnulaLaPrerreservaYLiberaElBloque` |
| CP-RF03-04 | U | Alta | RF03.1 | Ídem | Rechazar sin motivo | Rechazo "Indica el motivo" | `TrabajoTest.rechazarExigeUnMotivo` |
| CP-RF03-05 | I | Alta | RF03.2, CU03 1a | Trabajo Aceptado sin comprobante | Recepción registra $40.000 de hoy con un PDF | Abono Validado al tiro y trabajo Con abono | `ServicioAbonoTest.laRecepcionRegistraUnAbonoRecibidoPorOtroMedio` |
| CP-RF03-06 | I | Alta | CU03 4a | Trabajo Cotizado | Registrar un abono | Rechazo que indica el estado | `ServicioAbonoTest.noSeRegistraUnAbonoEnUnTrabajoCotizado` |
| CP-RF03-07 | I | Alta | RF03.2 | Trabajo Aceptado | Registrar sin comprobante | Rechazo | `ServicioAbonoTest.elAbonoRegistradoExigeComprobante` |
| CP-RF03-08 | I | Alta | RNF04 | — | Un cliente, u otro tatuador, intenta validar | Acceso denegado | `ServicioAbonoTest.unClienteNoPuedeValidarAbonos`, `otroTatuadorNoPuedeValidar` |

#### RF08 · Cancelar o reagendar sesión (CU08)

| ID | Nivel | Prioridad | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|---|---|
| CP-RF08-01 | I | Alta | RF08.2 | Sesión confirmada en 30 h | Abrir "Cancelar sesión" | Muestra "Faltan 30 horas" y que se pierde el abono | `ServicioReservaTest.laConsecuenciaAvisaQueSePierdeElAbonoConMenosDe48Horas` |
| CP-RF08-02 | I | Alta | RF08.2, RN06 | Sesión confirmada en 48 h exactas ◆ | Cancelar | Sesión Cancelada, hora libre, abono vigente | `ServicioReservaTest.cancelarCon48HorasOMasConservaElAbono` |
| CP-RF08-03 | I | Alta | RF08.2, RN06 | Sesión confirmada en 47 h ◆ | Cancelar | Abono Perdido; trabajo vuelve a Aceptado | `ServicioReservaTest.cancelarConMenosDe48HorasPierdeElAbono` |
| CP-RF08-04 | I | Alta | RF08.3, RN06 | Sesión confirmada en 72 h | Reagendar dos veces | La primera mueve la sesión y libera la hora anterior; la segunda se rechaza | `ServicioReservaTest.reagendarUnaVezConservaElAbonoYLaSegundaSeRechaza` |
| CP-RF08-05 | I | Alta | RF08.1 | Sesión confirmada | La recepción cancela "por el estudio" | El cliente conserva el abono | `ServicioReservaTest.siCancelaElEstudioElClienteConservaElAbono` |
| CP-RF08-06 | I | Alta | RF08.1, RNF04 | Ídem | El cliente marca "por el estudio", u otro tatuador cancela | Acceso denegado | `ServicioReservaTest.unClienteNoPuedeDecirQueCancelaElEstudio`, `otroTatuadorNoPuedeCancelarLaSesion` |
| CP-RF08-07 | I | Alta | RF08.4 | Sesión confirmada | Marcar inasistencia antes de la hora / después | Antes: rechazo. Después: Inasistencia y abono Perdido | `ServicioReservaTest.laInasistenciaNoSeMarcaAntesDeLaHora`, `laInasistenciaHacePerderElAbono` |

#### RF13 · Consultar ficha del trabajo (CU13)

| ID | Nivel | Prioridad | Req. | Precondición | Entrada / pasos | Resultado esperado | Prueba automatizada |
|---|---|---|---|---|---|---|---|
| CP-RF13-01 | I | Baja | RF13.2 | Trabajos de dos tatuadores y dos clientes | Abrir la lista con cada rol | Recepción ve todos; tatuador y cliente, solo los suyos | `ServicioTrabajoTest.laRecepcionVeTodosLosTrabajos`, `elTatuadorSoloVeSusTrabajos`, `elClienteSoloVeSusTrabajos` |
| CP-RF13-02 | I | Baja | RF13.4 | Ídem | Buscar "camila" (minúsculas) y filtrar por estado | Coinciden solo los trabajos correspondientes | `ServicioTrabajoTest.seBuscaPorNombreDelClienteSinImportarMayusculas`, `seFiltraPorEstado` |
| CP-RF13-03 | I | Baja | RF13.1, RF13.3 | Datos de demostración | Abrir la ficha como cliente y como personal | Se dibuja sin errores; el cliente ve la ficha reducida | `PantallasTest.elClienteVeSusPantallas`, `elTatuadorVeSusPantallas`, `recepcionYDuenoVenSusPantallas` |
| CP-RF13-04 | I | Alta | CU13 4a | Ficha de otro cliente | Abrirla con el enlace | 403 "Sin acceso" | `ServicioTrabajoTest.nadieAbreUnaFichaAjenaAunqueTengaElEnlace`, `PantallasTest.cadaRolQuedaFueraDeLoQueNoLeCorresponde` |
| CP-RF13-05 | I | Alta | RF13.5, RNF01 | Trabajo con cuestionario | Abrirlo como tatuador asignado y como dueño | Se muestra y queda un `RegistroAcceso` con usuario, recurso y hora | `ServicioTrabajoTest.elTatuadorAsignadoVeElCuestionarioYQuedaRegistrado`, `elDuenoVeElCuestionario` |
| CP-RF13-06 | I | Alta | RF13.5, RNF01 | Ídem | Abrirlo como recepción y como cliente | 403 | `ServicioTrabajoTest.laRecepcionNoVeElCuestionarioDeSalud`, `PantallasTest.cadaRolQuedaFueraDeLoQueNoLeCorresponde` |
| CP-RF13-07 | I | Alta | RNF07 | Comprobante del trabajo A | El cliente del trabajo B pide el archivo por URL | Acceso denegado | `ServicioTrabajoTest.elClienteNoVeArchivosDeOtroTrabajo`, `noSeSirveUnArchivoQueNoEsDelTrabajo` |

### 4.2 Particiones de equivalencia y valores límite

Notación: CV = clase válida, CI = clase inválida. Los valores marcados con ◆ son casos límite. Las secciones 3.1 a 3.7 vienen del LAB5; las 3.8 a 3.10 son nuevas y cierran lo que quedó pendiente.

#### 3.1 Tamaño aproximado del tatuaje (RF01.1)

Entrada: entero en centímetros. Regla: obligatorio, de 1 a 100 cm.

| Clase | Descripción | Valores probados | Resultado esperado |
|---|---|---|---|
| CI-1 | Vacío | `null` | Rechazo "tamaño" |
| CI-2 | Menor que 1 | −5, 0 ◆ | Rechazo "El tamaño debe estar entre 1 y 100 cm" |
| CV-1 | De 1 a 100 | 1 ◆, 2 ◆, 50, 99 ◆, 100 ◆ | Se crea el trabajo con ese tamaño |
| CI-3 | Mayor que 100 | 101 ◆, 500 | Rechazo |

Pruebas: `ServicioCotizacionTest.aceptaTamanosEntre1Y100` (parametrizada), `rechazaTamanosFueraDeRango` (parametrizada) y `rechazaElTamanoVacio`. También se probó en el navegador con 101 (rechazo, conservando los datos escritos) y con 100 (aceptado).

#### 3.2 Archivo subido: tamaño y formato (RF01.1, CU18, RF03.2)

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

#### 3.3 Cantidad de referencias (RF01.1)

| Clase | Valores | Resultado esperado | Prueba |
|---|---|---|---|
| CV-1 | 0 (opcional), 1, 5 ◆ | Aceptado | `solicitarCreaElTrabajo…`, `aceptaExactamenteCincoReferencias` |
| CI-1 | 6 ◆ | Rechazo "hasta 5" | `rechazaMasDeCincoReferencias` |

#### 3.4 Anticipación al cancelar o reagendar (RN06, RF08.2)

Entrada: tiempo entre el momento de la acción y el inicio de la sesión. Plazo de la política: 48 h.

| Clase | Descripción | Valores probados | Resultado esperado |
|---|---|---|---|
| CV-1 | 48 h o más | 48 h exactas ◆, 72 h, 5 días | Conserva el abono; puede reagendar una vez |
| CV-2 | Menos de 48 h, sesión futura | 47 h 59 min ◆, 47 h, 30 h | Pierde el abono; no puede reagendar |
| CV-3 | Sesión ya pasada | −1 h | No conserva el abono (inasistencia) |

Pruebas: `PoliticaEstudioTest.conExactamente48HorasSeConservaElAbono`, `conUnMinutoMenosDe48HorasSePierdeElAbono`, `unaSesionYaPasadaNoConservaElAbono`, `noPermiteReagendarConMenosDe48Horas`, y las de `ServicioReservaTest.CancelarYReagendar`. En el navegador, la sesión de Diego (13 h antes) mostró "pierdes el abono de $30.000" y, al confirmar, el abono quedó Perdido.

#### 3.5 Monto del abono en la cotización (RF02.2, RF12.1, CU02 5a)

Regla: abono ≥ mínimo de la política ($20.000) y, en precio cerrado, abono ≤ valor.

| Clase | Valores (valor / abono) | Resultado esperado | Prueba |
|---|---|---|---|
| CI-1 | 80.000 / 19.999 ◆ | Rechazo "mínimo" | `TrabajoTest.unAbonoMenorAlMinimoDeLaPoliticaSeRechaza` |
| CV-1 | 20.000 / 20.000 ◆ (igual al mínimo y al valor) | Cotizado | `TrabajoTest.unAbonoIgualAlMinimoYAlValorSeAcepta` |
| CI-2 | 30.000 / 30.001 ◆ | Rechazo | `TrabajoTest.enPrecioCerradoElAbonoNoPuedeSuperarElValor` |
| CI-3 | Valor 0 ◆ | Rechazo "monto positivo" | `TrabajoTest.unValorNoPositivoSeRechaza` |

#### 3.6 Superposición de horas (RN04, RF06.2)

Hora existente de 11:00 a 14:00, contra una hora nueva el mismo día.

| Clase | Valores probados | Resultado esperado |
|---|---|---|
| CV-1 Antes, sin tocarse | 8–10 | Se permite |
| CV-2 Toca el borde inicial | 8–11 ◆ | Se permite |
| CI-1 Se cruza o queda contenida | 10–12, 12–13, 11–14 (idéntica), 13–16, 10–15 (la contiene) | Rechazo |
| CV-3 Toca el borde final | 14–16 ◆ | Se permite |
| CV-4 Otro día u otro tatuador | Mismo horario | Se permite |

Pruebas: `BloqueTest.detectaSuperposicionConOtroBloqueDelMismoDia` (8 casos), `bloquesDeDistintoDiaNoSeSuperponen`, `ServicioDisponibilidadTest.permiteBloquesSeguidosQueSoloCompartenElBorde` y `otroTatuadorPuedeUsarElMismoHorario`.

#### 3.7 Duración de la sesión frente a la hora libre (RF07.1)

Hora libre de 3 h.

| Clase | Sesión de | Resultado esperado |
|---|---|---|
| CV-1 Cabe | 2,5 h, 3 h ◆ | Se ofrece y se puede reservar |
| CI-1 No cabe | 3,5 h ◆ | No se ofrece; reservarla directamente se rechaza |

Pruebas: `BloqueTest.indicaSiCabeUnaSesion` (parametrizada), `TrabajoTest.unBloqueDondeNoCabeLaSesionSeRechaza`.

#### 3.8 Fecha de la transferencia de un abono registrado (RF03.2) · Prioridad alta

Regla: la fecha es obligatoria y no puede ser futura. Reloj: lunes 7 de diciembre de 2026.

| ID | Clase | Valor | Resultado esperado | Prueba |
|---|---|---|---|---|
| CP-VL-01 | CV-1 Pasada | 6 dic (ayer) | Abono Validado | `ValoresLimiteTest.FechaTransferencia.ayerEsValida` |
| CP-VL-02 | CV-1 Hoy | 7 dic ◆ | Abono Validado; trabajo Con abono | `hoyEsValida` |
| CP-VL-03 | CI-1 Futura | 8 dic ◆ (mañana) | Rechazo "no puede ser futura"; no se registra nada y el trabajo sigue Aceptado | `mananaSeRechaza` |
| CP-VL-04 | CI-2 Vacía | `null` | Rechazo | `sinFechaSeRechaza` |

#### 3.9 Sesiones estimadas de la cotización (RF02.2) · Prioridad media

Regla: entero de 1 a 20.

| ID | Clase | Valores | Resultado esperado | Prueba |
|---|---|---|---|---|
| CP-VL-05 | CV-1 De 1 a 20 | 1 ◆, 2 ◆, 19 ◆, 20 ◆ | Cotizado con esas sesiones | `ValoresLimiteTest.SesionesEstimadas.dentroDelRango` (parametrizada) |
| CP-VL-06 | CI-1 Menos de 1 / CI-2 Más de 20 | −1, 0 ◆, 21 ◆ | Rechazo "entre 1 y 20"; sigue Solicitado | `fueraDelRango` (parametrizada) |

#### 3.10 Horas por sesión de la cotización (RF02.2) · Prioridad media

Regla: más de 0 y hasta 10 horas (el formulario avanza de media en media hora).

| ID | Clase | Valores | Resultado esperado | Prueba |
|---|---|---|---|---|
| CP-VL-07 | CV-1 De 0,5 a 10 | 0,5 ◆, 1, 9,5 ◆, 10 ◆ | Cotizado | `ValoresLimiteTest.HorasPorSesion.dentroDelRango` (parametrizada) |
| CP-VL-08 | CI-1 0 o menos / CI-2 Más de 10 | −1, 0 ◆, 10,5 ◆ | Rechazo "hasta 10 horas" | `fueraDelRango` (parametrizada) |

## 5. Casos de prueba de sistema

Cada caso levanta la aplicación completa con los datos de demostración, abre uno o varios navegadores (uno por persona) y recorre las pantallas como lo haría el usuario: escribe en los campos, sube archivos reales, toca los botones y lee lo que aparece. Los pasos de cada caso guardan una captura en `docs/LAB6/evidencia/` con el nombre del caso.

Clases: `src/test/java/cl/usach/inkflow/sistema/`.

| ID | Prioridad | Req. | Pasos (roles) | Resultado esperado | Resultado | Evidencia |
|---|---|---|---|---|---|---|
| CP-SIS-01 | Alta (R5) | RF01, RF02, RF15 · CU01 → CU02 → CU15 | 1. Camila pide una cotización a Valentina con una referencia JPG. 2. Valentina abre "Solicitudes" y responde precio cerrado $80.000, 1 sesión de 2 h, abono $20.000. 3. Camila abre su ficha y acepta | 1. "Tu solicitud quedó enviada a Valentina"; ficha en Solicitado. 2. El formulario no tiene campos inválidos; "Cotización enviada". 3. Ficha en Cotizado con $80.000; al aceptar, Aceptado y aparece "Reservar sesión" | Falló en la 1.ª ejecución (DEF-02); pasa después de la corrección | `CP-SIS-01a…c` |
| CP-SIS-02 | Media | RF15.3 · CU15 | Diego abre el lettering (Cotizado), toca "Rechazar" y confirma | "El trabajo quedó cancelado"; estado Cancelado y sin botón para aceptar | Pasa | `CP-SIS-02a…b` |
| CP-SIS-03 | Alta (R2, R5) | RF07, RF03, RN05 · CU07 → CU16 → CU18 → CU03 | 1. Camila elige la primera hora libre del manga, acepta las condiciones y sube un comprobante PNG. 2. Recepción abre "Abonos" y valida el del manga. 3. Camila vuelve a su ficha | 1. "Tu hora quedó prerreservada"; sesión Prerreservada. 2. La tarjeta muestra $40.000; al validar, desaparece de la lista (2 pasos, RNF03). 3. Sesión Confirmada, abono Validado y saldo $560.000 ($120.000 × 5 − $40.000) | Pasa | `CP-SIS-03a…d` |
| CP-SIS-04 | Alta (R4, R7) | CU18 2a, RNF07 | Camila elige una hora del manga y sube como comprobante un archivo `.jpg` que en realidad es texto | Vuelve a la confirmación con el error; el manga sigue sin sesiones | Pasa | `CP-SIS-04` |
| CP-SIS-05 | Alta (R2) | RF03.1, RF07.5 · CU03 3a | 1. Recepción abre "No llegó o no coincide" en el mandala, escribe el motivo y rechaza. 2. Camila abre la ficha del mandala | 1. "La hora prerreservada quedó libre". 2. Abono Rechazado con el motivo visible y "Reservar sesión" disponible de nuevo | Pasa | `CP-SIS-05a…b` |
| CP-SIS-06 | Alta (R1) | RF07.4, RNF02 · CU07 6a | 1. Camila elige una hora y queda en la confirmación. 2. Mientras tanto, Diego reserva esa misma hora para otro trabajo con Juan Pablo. 3. Camila confirma con su comprobante | 2. Diego queda con la hora prerreservada. 3. Camila vuelve a "Reservar sesión" con "Esa hora ya no está disponible: alguien la reservó recién" y la hora ya no aparece | Pasa | `CP-SIS-06` |
| CP-SIS-07 | Alta (R2) | RF08.2, RN06 · CU08 | Diego abre "Cancelar sesión" de la rosa (lunes 10:00; sesión el martes a las 8:00) y confirma | Antes de confirmar: "Faltan 22 horas… pierdes el abono de $30.000". Después: sesión Cancelada, abono Perdido y trabajo de vuelta en Aceptado | Pasa | `CP-SIS-07a…b` |
| CP-SIS-08 | Alta (R2) | RF08.1, RN02 · CU08 → CU07 | 1. Juan Pablo cancela la sesión de la rosa marcando "La cancela el estudio". 2. Diego reserva otra hora | 1. Abono sigue Validado. 2. La confirmación dice "Tu abono está validado", no pide comprobante, y la sesión queda Confirmada al tiro | Pasa | `CP-SIS-08a…b` |
| CP-SIS-09 | Media (R5, R7) | RF06.1, RF06.2, RN04 · CU06 → CU16 | 1. Juan Pablo agrega el martes 8 de 13:00 a 14:00 (ya tiene de 12:00 a 15:00). 2. Agrega el lunes 14 de 10:00 a 13:00. 3. Camila abre la semana del 14 para reservar | 1. "Se superpone con tu hora de 12:00 a 15:00". 2. "Hora agregada". 3. Aparece "lunes 14 de diciembre, 10:00 a 13:00" | Falló en la 1.ª ejecución por un selector de la prueba, no de la aplicación; pasa después de corregir la prueba | `CP-SIS-09a…c` |
| CP-SIS-10 | Alta (R4) | RNF04 | 1. Sin sesión, abrir la ficha de la rosa. 2. Ingresar con la contraseña equivocada | 1. Redirige a `/login`. 2. Queda en `/login?error` con "El correo o la contraseña no son correctos" | Pasa | `CP-SIS-10` |
| CP-SIS-11 | Alta (R3) | RNF01, RF13.5 | Abrir el cuestionario de salud de la rosa como Juan Pablo (tatuador asignado), como recepción y como Valentina (otra tatuadora) | Juan Pablo: 200 y ve "Alergia al látex". Recepción y Valentina: 403 "Sin acceso", sin datos de salud | Pasa | `CP-SIS-11a…b` |
| CP-SIS-12 | Alta (R4) | RNF04, RNF07, CU13 4a | 1. Juan Pablo abre el comprobante de Diego. 2. Camila abre por URL ese comprobante, la ficha de Diego, "Abonos", "Solicitudes" y "Mi horario" | 1. 200 con `Cache-Control: no-store`. 2. 403 en todo; la ficha no muestra datos del trabajo ajeno | Pasa | `CP-SIS-12` |
| CP-SIS-13 | Media (R8) | RNF03 | Abrir las 22 pantallas de los 5 roles (y el inicio de sesión) a 360 × 740 px; medir el desborde horizontal y el alto de cada control que se toca | Ninguna pantalla con desplazamiento horizontal; todos los controles de al menos 44 px de alto | Falló en la 1.ª ejecución (DEF-03): 36 controles bajo 44 px; pasa después de la corrección: 135 de 135 | `rnf03_pantallas.csv` |
| CP-SIS-14 | Baja (R9) | RNF05 | Con 15 trabajos activos por tatuador y la red limitada a 4G (150 ms de latencia, 1,6 Mbps de bajada), cargar 5 veces la ficha (tatuador y cliente), "Mi horario", la lista y la semana para reservar | Cada carga, hasta el evento load, en menos de 3 s | Pasa: máximo 422 ms (sección 7.3) | `rnf05_tiempos.csv` |

**Criterio de 44 px (CP-SIS-13).** El ERS pedía para RNF03 "360 px sin desplazamiento horizontal", y eso se cumplía desde el LAB5. Al medir, se agregó el alto mínimo de 44 px para lo que se toca con el dedo (Apple, Material Design y WCAG 2.5.5), porque un control más chico provoca toques fallidos. Es un refinamiento del criterio de verificación de RNF03, y queda registrado en el documento técnico.

## 6. Otras pruebas

### 6.1 PostgreSQL 16 (RNF06)

La aplicación usa H2 para que el prototipo corra sin instalar nada, pero producción usa PostgreSQL 16. Con `-Dinkflow.pruebas.bd=postgres`, la clase `PostgresParaPruebas` arranca un PostgreSQL 16 embebido antes de la suite y la conexión de Spring apunta a él.

| ID | Prioridad | Req. | Qué se hace | Resultado esperado | Resultado |
|---|---|---|---|---|---|
| CP-BD-01 | Media (R6) | RNF06 | Correr las pruebas de unidad e integración en PostgreSQL | Las mismas pruebas pasan que con H2 | Pasa: 161 de 161 (sección 7.2) |
| CP-BD-02 | Alta (R1) | RNF02, RNF06 | `EsquemaPostgresTest`: versión del motor e índice único `sesion.bloque_vigente`; además, `ConcurrenciaReservaTest` (5 repeticiones con dos hilos) corre en PostgreSQL | PostgreSQL 16; el índice único existe; solo una de dos reservas simultáneas queda vigente | Pasa |

### 6.2 Recorrido manual a 360 px (CP-MAN-01)

Se hizo el 3 de diciembre de 2026 en el navegador con vista de celular. El detalle está en la sección 5 del plan del LAB5. Resultado: pasa. Desde el LAB6 este recorrido está automatizado en CP-SIS-01 a CP-SIS-13, que se repiten en cada ejecución.

### 6.3 Pasos de CU03 (RNF03)

RNF03 pide que registrar un abono tome como máximo tres pasos:

- **Validar un comprobante subido por el cliente:** 2 pasos (abrir "Abonos" y tocar "Validar abono"). Lo comprueba CP-SIS-03.
- **Registrar un abono recibido por otro medio:** 3 pasos (abrir la ficha, tocar "Registrar abono recibido" y completar el formulario). Lo comprobó el recorrido del LAB5.

### 6.4 Celulares reales (CP-MAN-02 y CP-MAN-03)

Los navegadores de prueba imitan un celular, pero no reemplazan el teclado, el selector de archivos y la cámara de un teléfono real. La pauta está en `docs/LAB6/pauta-celulares.md` y se ejecuta en:

- un Android con Chrome (CP-MAN-02);
- un iPhone con Safari (CP-MAN-03).

| ID | Dispositivo | Ejecutado por | Fecha | Resultado | Observaciones |
|---|---|---|---|---|---|
| CP-MAN-02 | Android · Chrome | Pendiente | | | |
| CP-MAN-03 | iPhone · Safari | Pendiente | | | |

## 7. Resultados de la ejecución

### 7.1 Suite completa con H2 (15 de diciembre de 2026)

Comando: `./mvnw test`. Resultado: **175 pruebas, 0 fallas, 0 errores, 2 omitidas**. Las 2 omitidas son las de `EsquemaPostgresTest`, que solo corren con PostgreSQL. Duración: unos 40 s. Detalle: `docs/LAB6/evidencia/ejecucion_h2.txt`.

| Nivel | Clase | Pruebas | Resultado |
|---|---|---|---|
| Unidad | `TrabajoTest` | 28 | Pasa |
| Unidad | `ValoresLimiteTest` | 18 | Pasa |
| Unidad | `BloqueTest` | 15 | Pasa |
| Unidad | `ValidadorArchivosTest` | 8 | Pasa |
| Unidad | `PoliticaEstudioTest` | 6 | Pasa |
| Integración | `ServicioCotizacionTest` | 22 | Pasa |
| Integración | `ServicioReservaTest` | 17 | Pasa |
| Integración | `ServicioTrabajoTest` | 12 | Pasa |
| Integración | `ServicioAbonoTest` | 10 | Pasa |
| Integración | `ServicioDisponibilidadTest` | 10 | Pasa |
| Integración | `PantallasTest` | 7 | Pasa |
| Integración | `ConcurrenciaReservaTest` | 5 | Pasa |
| Integración | `EsquemaPostgresTest` | 2 | Omitida en H2 (pasa en PostgreSQL) |
| Integración | `InkFlowApplicationTests` | 1 | Pasa |
| Sistema | `FlujoReservaSistemaTest` | 4 | Pasa |
| Sistema | `CancelacionYHorarioSistemaTest` | 3 | Pasa |
| Sistema | `SeguridadSistemaTest` | 3 | Pasa |
| Sistema | `FlujoCotizacionSistemaTest` | 2 | Pasa |
| Sistema | `MovilSistemaTest` | 1 | Pasa |
| Sistema | `RendimientoSistemaTest` | 1 | Pasa |
| **Total** | | **175** | **173 pasan, 2 omitidas** |

### 7.2 Unidad e integración con PostgreSQL 16

Comando: `./mvnw test -Dinkflow.pruebas.bd=postgres -DexcludedGroups=sistema`. Resultado: **161 pruebas, 0 fallas, 0 errores**. El total coincide con las 175 de H2 menos las 14 de sistema; acá sí corren las 2 de `EsquemaPostgresTest`. Detalle: `docs/LAB6/evidencia/ejecucion_postgres.txt`.

### 7.3 Tiempos con 4G (RNF05, CP-SIS-14)

Con 15 trabajos activos por tatuador, sin caché. Cada pantalla se cargó 5 veces sin límite de red y 5 veces con 4G. La primera columna se incluye para mostrar que el límite de 4G sí se aplicó.

| Pantalla | Sin límite (máx.) | 4G lento (mediana) | 4G lento (máx.) | Límite |
|---|---|---|---|---|
| Ficha del trabajo (tatuador) | 15 ms | 400 ms | 417 ms | 3.000 ms |
| Mi horario, semana (tatuador) | 14 ms | 413 ms | 422 ms | 3.000 ms |
| Lista de trabajos (tatuador) | 14 ms | 401 ms | 415 ms | 3.000 ms |
| Ficha del trabajo (cliente) | 10 ms | 400 ms | 405 ms | 3.000 ms |
| Elegir hora, semana (cliente) | 19 ms | 403 ms | 415 ms | 3.000 ms |

Los valores son los de la ejecución del 15 de diciembre registrada en `docs/LAB6/evidencia/rnf05_tiempos.csv`. Entre ejecuciones varían en unos 20 ms, siempre muy por debajo del límite.

**Limitaciones.**

- La medición se hizo en un computador. Un celular de gama baja procesa más lento, pero las páginas son HTML dibujado en el servidor, con un solo archivo CSS y casi sin JavaScript, así que el tiempo depende sobre todo de la red.
- La "agenda semanal del estudio" de RF11 no está implementada. Se midieron las vistas semanales que sí existen: "Mi horario" y "Elegir hora".

### 7.4 Uso en celular (RNF03, CP-SIS-13)

Se revisaron 22 pantallas de 6 tipos de usuario: sin sesión, cliente (Camila y Diego), tatuador, recepción y dueño. Se midieron 135 controles:

- **Desborde horizontal:** ninguna pantalla.
- **Alto mínimo:** los 135 controles miden 44 px o más.

Detalle por control: `docs/LAB6/evidencia/rnf03_pantallas.csv`.

## 8. Registro de defectos

Severidad: cuánto daño hace el defecto. Prioridad: qué tan pronto se corrige, según el riesgo de la sección 3. Todos los defectos encontrados están cerrados.

| ID | Encontrado por | Severidad | Prioridad | Estado |
|---|---|---|---|---|
| DEF-01 | Revisión manual de las pantallas (LAB5) | Baja | Baja | Cerrado |
| DEF-02 | CP-SIS-01 (prueba de sistema) | **Alta** | Alta | Cerrado |
| DEF-03 | CP-SIS-13 (prueba de sistema) | Media | Media | Cerrado |

### DEF-01 · "Siguiente paso" aparecía dos veces en la ficha

- **Detectado:** 3 de diciembre de 2026, al revisar las pantallas para el video del LAB5.
- **Síntoma:** en la ficha, el recuadro decía "Siguiente paso" como título y otra vez al comenzar el texto ("Siguiente paso: reserva tu sesión…").
- **Causa:** el título está en la plantilla `trabajos/ficha.html`, y el texto que arma `Guia.siguientePaso()` también empezaba con esas palabras.
- **Corrección:** `Guia.java` devuelve solo la instrucción ("Reserva tu sesión. La hora se confirma cuando el estudio valide tu abono.").
- **Verificación:** se repitieron las capturas y la suite completa (141 pruebas, 0 fallas). Incluido en el commit del LAB5.

### DEF-02 · El tatuador no podía enviar una cotización con un precio en miles

- **Detectado:** 15 de diciembre de 2026, en la primera ejecución de CP-SIS-01.
- **Síntoma:** en "Responder cotización", al tocar "Enviar cotización" no pasaba nada. El navegador marcaba el campo Valor con "Please enter a valid value. The two nearest valid values are 79001 and 80001" ("Ingresa un valor válido. Los dos valores válidos más cercanos son 79001 y 80001").

  Salida de la prueba:

  ```
  FlujoCotizacionSistemaTest.cotizacionDePuntaAPunta:48
  Expecting empty but was: ["valor: Please enter a valid value. The two nearest valid values are 79001 and 80001."]
  ```

- **Causa:** el campo tenía `min="1" step="1000"`. En HTML, el paso se cuenta desde el mínimo, así que solo se aceptaban 1, 1.001, 2.001, etc. Ningún precio redondo era válido. El campo Abono (`min=abono mínimo, step="1000"`) tenía el mismo problema en cuanto el dueño fijara un mínimo que no fuera múltiplo de mil (RF12).
- **Por qué no lo detectaron las pruebas anteriores:** las de servicio y de MockMvc envían la petición directo al servidor, sin pasar por la validación del formulario en el navegador. El servidor siempre aceptó los montos correctos.
- **Impacto:** bloqueaba CU02. Ningún trabajo podía pasar de Solicitado a Cotizado desde la pantalla. Riesgo R5.
- **Corrección:** `step="1"` en Valor y Abono, en `cotizaciones/responder.html`, igual que en `abonos/registrar.html`. Las reglas de monto siguen validándose en el servidor (`Cotizacion.validar`).
- **Reejecución:** CP-SIS-01 y CP-SIS-02 pasan. Después, la suite completa: 175 pruebas, 0 fallas.
- **Prevención:** CP-SIS-01 comprueba, antes de enviar, que el formulario no tenga campos inválidos para el navegador (`PruebaDeSistema.camposInvalidos`).

### DEF-03 · Controles demasiado chicos para tocarlos con el dedo

- **Detectado:** 15 de diciembre de 2026, en la primera ejecución de CP-SIS-13.
- **Síntoma:** 36 controles medían menos de 44 px de alto. Los más chicos:
  - "Leí y acepto las condiciones" al reservar: 26 px.
  - "‹ Volver" en todas las pantallas: 32 px.
  - Los botones chicos (Reagendar, Cancelar sesión, Eliminar, Buscar, Registrar abono, Ver cuestionario): 36 px.
  - "No llegó o no coincide: rechazar": 35 px.

  Ninguna pantalla tenía desplazamiento horizontal.
- **Causa:** el CSS fijaba un alto mínimo de 48 px para los botones normales, pero no para las variantes chicas, el enlace de volver, la casilla de aceptación ni los desplegables.
- **Impacto:** no bloquea ningún flujo, pero provoca toques fallidos en el celular, justo donde se usa la aplicación (RNF03). Riesgo R8.
- **Corrección:** en `inkflow.css`, alto mínimo de 44 px para `.boton.chico`, `.barra .volver`, `.aceptar` y `summary`. También se quitó un estilo escrito directamente en el `summary` de `abonos/pendientes.html`.
- **Reejecución:** 135 de 135 controles cumplen y no hay desborde. Las pruebas de sistema que pasan por esas pantallas (CP-SIS-03, 07 y 08) siguen pasando, y las capturas confirman que el diseño no se desarmó.
- **Ajuste a la propia prueba:** la primera versión medía también los campos de archivo, que se ven de 21 px. Pero lo que el usuario toca es el recuadro que los rodea (`label.subir`), mucho más grande. La prueba se corrigió para medir ese recuadro.

**Problemas de las pruebas, no de la aplicación.** Al escribir las pruebas de sistema hubo dos fallas propias de las pruebas, que no se registran como defectos:

- CP-SIS-09 usaba el selector "text=Agregar", que coincidía con otro elemento de la pantalla.
- CP-SIS-09 buscaba "Lunes 14" con mayúscula, pero la mayúscula la pone el CSS y en el HTML está en minúscula.

## 9. Matriz de trazabilidad: requerimiento → caso de uso → casos de prueba

U = unidad, I = integración, S = sistema, M = manual.

| Requerimiento | Caso de uso | Riesgo | U | I | S | M |
|---|---|---|---|---|---|---|
| RF01 Solicitar cotización | CU01 | R5, R7 | CP-RF01-04, 3.1–3.3 | CP-RF01-01 a 03 | CP-SIS-01 | CP-MAN-01 a 03 |
| RF02 Responder cotización | CU02 | R5, R7 | CP-RF02-03, 04; CP-VL-05 a 08; 3.5 | CP-RF02-01, 02, 05 | CP-SIS-01 | CP-MAN-01 |
| RF15 Aceptar o rechazar cotización | CU15 | R5 | CP-RF15-04 | CP-RF15-01 a 03 | CP-SIS-01, 02 | CP-MAN-01 |
| RF06 Definir disponibilidad | CU06 | R7 | 3.6 | CP-RF06-01 a 06 | CP-SIS-09 | CP-MAN-01 |
| RF07 Reservar sesión | CU07, CU16, CU18 | R1, R2, R5 | CP-RF07-08, 09; 3.2, 3.7 | CP-RF07-01 a 07, 10 | CP-SIS-03, 04, 06, 08 | CP-MAN-01 a 03 |
| RF03 Validar abono | CU03 | R2 | CP-RF03-04; CP-VL-01 a 04 | CP-RF03-01 a 03, 05 a 08 | CP-SIS-03, 05 | CP-MAN-01 |
| RF08 Cancelar o reagendar | CU08 | R2 | 3.4 | CP-RF08-01 a 07 | CP-SIS-07, 08 | CP-MAN-01 |
| RF13 Consultar ficha | CU13 | R3, R4, R10 | — | CP-RF13-01 a 07 | CP-SIS-03, 11, 12 | CP-MAN-01 |
| RNF01 Privacidad de la salud | CU13 | R3 | — | CP-RF13-05, 06 | CP-SIS-11 | — |
| RNF02 Reserva sin choques | CU07 | R1 | — | CP-RF07-07, CP-BD-02 | CP-SIS-06 | — |
| RNF03 Uso en celular | Todos | R8 | — | — | CP-SIS-03 (pasos), CP-SIS-13 | CP-MAN-01 a 03 |
| RNF04 Acceso por rol | Todos | R4 | — | Casos RNF04 de la sección 4.1, `PantallasTest` | CP-SIS-10, 12 | — |
| RNF05 Tiempo de respuesta | CU13, CU16 | R9 | — | — | CP-SIS-14 | — |
| RNF06 Tecnología | — | R6 | — | CP-BD-01, 02 | — | — |
| RNF07 Imágenes del cliente | CU01, CU18, CU13 | R4 | `ValidadorArchivosTest` | CP-RF13-07 | CP-SIS-04, 12 | — |

Los 8 RF del prototipo y los 7 RNF verificables tienen al menos un caso. Los riesgos de prioridad alta (R1 a R5) tienen casos en tres niveles.

## 10. Cómo ejecutar y extender

**Ejecutar.**

- **Todo con H2, incluido el navegador:**

  ```
  ./mvnw test
  ```

  La primera vez, Playwright descarga Chromium.
- **Sin las pruebas de sistema, para una ejecución rápida:**

  ```
  ./mvnw test -DexcludedGroups=sistema
  ```

- **Contra PostgreSQL 16:**

  ```
  ./mvnw test -Dinkflow.pruebas.bd=postgres -DexcludedGroups=sistema
  ```

- **Una sola clase:**

  ```
  ./mvnw test -Dtest=FlujoReservaSistemaTest
  ```

**Dónde quedan los resultados.**

- Las capturas y las tablas de RNF03 y RNF05 quedan en `target/evidencia-sistema/`.
- Los informes de JUnit quedan en `target/surefire-reports/`.

**Agregar los RF que faltan** (RF14, RF09, RF10, RF04 y RF05, RF11, RF12). Para cada uno:

1. Casos CP-RFxx-nn de unidad e integración, con la misma estructura de la sección 4.
2. Si es parte de un flujo entre roles, un caso de sistema que use los métodos de `PruebaDeSistema` (`entrarComo`, `elegirPrimeraHora`, `evidencia`).
3. Su fila en la matriz de la sección 9.
4. Su prioridad según la tabla de riesgos de la sección 3. RF09 (consentimiento) entra en R3, por ser datos sensibles.
