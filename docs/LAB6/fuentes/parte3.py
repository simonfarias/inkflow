# Pruebas (L6), trazabilidad de punta a punta, estado final y anexos.
from docgen import *


def pruebas(D, EV, MD, MANUAL):
    D.h1("7. Pruebas")
    D.p("*Origen: L6, a partir del esbozo del L5. Recibe del capítulo 3 los criterios de verificación y los flujos alternativos, y del capítulo 6 el prototipo. Le entrega al capítulo 8 la columna de pruebas de la matriz.*", color=GRIS)
    D.h2("7.1 Alcance y estrategia por niveles")
    D.p("Se prueban los 8 RF del prototipo con sus casos de uso, las reglas de negocio que usan (RN01 a RN06 y RN11) y los RNF verificables con el prototipo, RNF01 a RNF07. Los RF no implementados no se prueban; el anexo F explica cómo agregarlos.")
    D.p("Se siguen los niveles de Sommerville (capítulo 8): pruebas de desarrollo, de sistema y de usuario. Cada nivel encuentra errores que el anterior no ve. En este laboratorio hubo un ejemplo claro: DEF-02 (sección 7.8) pasó por todas las pruebas de servicio, que envían la petición directo al servidor, y solo apareció cuando un navegador real llenó el formulario.")
    D.tabla(["Nivel", "Qué verifica", "Herramienta", "Clases de prueba", "Casos"], [
        ["Unidad", "Reglas del dominio sin base ni Spring: estados (RN11), saldo (RN05), abono vigente (RN02), superposición (RN04), plazo de 48 h (RN06), archivos y valores límite", "JUnit 5 + AssertJ", "`TrabajoTest`, `BloqueTest`, `PoliticaEstudioTest`, `ValoresLimiteTest`, `ValidadorArchivosTest`", "75"],
        ["Integración", "Cada caso de uso a través de los servicios, con Spring, JPA y la base: transacciones, permisos, archivos y concurrencia. Cada pantalla dibujada para su rol (MockMvc)", "`@SpringBootTest` con H2 y con PostgreSQL 16 embebido", "`Servicio*Test`, `ConcurrenciaReservaTest`, `PantallasTest`, `EsquemaPostgresTest`, `InkFlowApplicationTests`", "86"],
        ["Sistema", "La aplicación completa en un puerto real, recorrida por un navegador como la usaría cada rol: flujos entre roles, seguridad, celular (RNF03) y tiempos con 4G (RNF05)", "Playwright para Java + Chromium, pantalla de 360 × 740 px", "Paquete `sistema`: `*SistemaTest`", "14"],
        ["Aceptación (manual)", "Los flujos en celulares reales y el recorrido a 360 px", "Android, iPhone y navegador con vista de celular", "Pauta `docs/LAB6/pauta-celulares.md`", "3"],
    ], anchos=[2.2, 6, 3.2, 4, 1.1], tam=8.5, primera_negrita=True)
    D.p("**Entorno.** Java 17 como objetivo, ejecutado con JDK 25 y el Maven Wrapper en Windows 11. H2 en memoria con el perfil `test`; para PostgreSQL, un PostgreSQL 16.16 embebido que arranca solo, sin instalación (`PostgresParaPruebas`). Todas las pruebas que usan la hora la fijan en el lunes 7 de diciembre de 2026 a las 10:00 (`DatosPrueba.RelojFijo`), para que los plazos de RN06 den siempre lo mismo. Las pruebas de sistema parten de los datos de demostración, en una base nueva para cada prueba.")
    D.p("**Criterio de aprobación de un caso:** el sistema produce el resultado esperado; el trabajo, la sesión, la hora o el abono quedan en el estado que indica el caso, y si una regla rechaza algo, el mensaje explica el motivo y no se cambia nada. **Criterio de término:** todos los casos automatizados pasan con H2 y con PostgreSQL, no quedan defectos de severidad alta o media abiertos y los casos manuales quedan registrados.")

    D.h2("7.2 Riesgos y priorización")
    D.p("No todos los errores cuestan lo mismo. Cada caso se prioriza según el riesgo que cubre, estimado con la probabilidad de que la funcionalidad falle (complejidad, concurrencia, plazos) y el impacto si falla (dinero, datos sensibles, una hora perdida o solo una molestia).")
    riesgos = MD["3. Análisis de riesgo y priorización"][0]
    D.tabla(riesgos[0], riesgos[1], anchos=[0.9, 3.6, 2.1, 2.7, 1.5, 2.4, 3.3], tam=8, primera_negrita=True)
    D.p("La prioridad se usa de tres formas:", keep=True)
    D.bullets([
        "**Profundidad.** Los riesgos de prioridad alta (R1 a R5) tienen pruebas en los tres niveles automatizados: la regla en la unidad, el caso de uso en la integración y el flujo en el navegador. Los de prioridad baja tienen un solo nivel.",
        "**Orden de ejecución.** La suite completa tarda unos 40 segundos y se corre entera antes de cada entrega. Cuando hay que elegir, por ejemplo en la prueba manual, se ejecutan primero los casos de prioridad alta.",
        "**Defectos.** Un defecto hereda la prioridad del riesgo que afecta y se corrige antes que los de menor prioridad.",
    ])

    D.h2("7.3 Casos de unidad e integración")
    D.p("Son 51 casos CP-RFxx-nn, más los de particiones de equivalencia y valores límite. Cada uno indica su nivel, su prioridad, el requerimiento o flujo alternativo que prueba y el método de prueba que lo automatiza. La tabla resume la cobertura; el detalle completo está en el anexo D.")
    D.tabla(["RF", "Casos", "Unidad", "Integración", "Alta", "Media", "Baja", "Flujos alternativos probados"], [
        ["RF01", "4", "1", "3", "—", "4", "—", "CU01 3a, 4a"],
        ["RF02", "5", "2", "3", "1", "4", "—", "CU02 5a"],
        ["RF15", "4", "1", "3", "1", "3", "—", "CU15 3a"],
        ["RF06", "6", "—", "6", "1", "5", "—", "CU06 3a, 3b, 4a"],
        ["RF07", "10", "2", "8", "10", "—", "—", "CU07 5a, 6a; CU18 2a, 3a"],
        ["RF03", "8", "1", "7", "8", "—", "—", "CU03 1a, 3a, 4a"],
        ["RF08", "7", "—", "7", "7", "—", "—", "CU08 inasistencia; RN06 en el límite"],
        ["RF13", "7", "—", "7", "4", "—", "3", "CU13 4a"],
        ["**Total**", "**51**", "**7**", "**44**", "**32**", "**16**", "**3**", ""],
    ], anchos=[1.4, 1.3, 1.4, 1.9, 1.1, 1.2, 1.1, 7.1], tam=8.5, centrar=range(1, 7))
    D.tabla(["Partición", "Entrada", "Valores límite probados", "Prioridad"], [
        ["3.1", "Tamaño del tatuaje (RF01.1), 1 a 100 cm", "0, 1, 2, 99, 100, 101 y vacío", "Media"],
        ["3.2", "Archivo subido: tamaño y formato", "0 bytes, 10 485 760 y 10 485 761 bytes; JPG, PNG, PDF, GIF y un .jpg que no es imagen", "Alta"],
        ["3.3", "Cantidad de referencias, hasta 5", "0, 1, 5 y 6", "Media"],
        ["3.4", "Anticipación al cancelar (RN06), 48 h", "48 h exactas, 47 h 59 min, 30 h y una sesión ya pasada", "Alta"],
        ["3.5", "Abono de la cotización (RF02.2)", "Abono $19.999 con mínimo $20.000; abono igual al mínimo y al valor; abono $1 sobre el valor; valor 0", "Media"],
        ["3.6", "Superposición de horas (RN04)", "Horas que se tocan en el borde, se cruzan, son idénticas o contienen a la otra; otro día y otro tatuador", "Media"],
        ["3.7", "Duración de la sesión frente a la hora libre (RF07.1)", "2,5 h, 3 h y 3,5 h en una hora de 3 h", "Alta"],
        ["3.8 (CP-VL-01 a 04)", "Fecha de la transferencia (RF03.2), no futura", "Ayer, hoy, mañana y vacía", "Alta"],
        ["3.9 (CP-VL-05, 06)", "Sesiones estimadas (RF02.2), 1 a 20", "−1, 0, 1, 2, 19, 20 y 21", "Media"],
        ["3.10 (CP-VL-07, 08)", "Horas por sesión (RF02.2), más de 0 y hasta 10", "−1, 0, 0,5, 1, 9,5, 10 y 10,5", "Media"],
    ], anchos=[2.8, 5, 7, 1.7], tam=8.5, primera_negrita=True)
    D.p("Las particiones 3.8 a 3.10 se agregaron en el L6 para cerrar los valores límite que el esbozo del L5 dejó pendientes (`ValoresLimiteTest`, 18 pruebas).")

    D.h2("7.4 Casos de sistema")
    D.p("Cada caso levanta la aplicación completa con los datos de demostración, abre un navegador por persona y recorre las pantallas como lo haría el usuario: escribe en los campos, sube archivos reales, toca los botones y lee lo que aparece. Cada paso guarda una captura en `docs/LAB6/evidencia/` con el nombre del caso. Las clases están en `src/test/java/cl/usach/inkflow/sistema/`.")
    sis = MD["5. Casos de prueba de sistema"][0]
    filas = [f[:6] for f in sis[1]]
    D.tabla(sis[0][:6], filas, anchos=[1.6, 1.5, 2.4, 4.6, 4.3, 2.1], tam=7.5, primera_negrita=True)
    D.p("Todos los pasos de los casos de sistema se pueden ver en las capturas del anexo F. Tres ejemplos de lo que comprueban:", keep=True)
    D.capturas([
        (EV + "CP-SIS-06_hora_tomada.png", "CP-SIS-06: otro cliente tomó la hora (CU07 6a, RNF02)"),
        (EV + "CP-SIS-11b_cuestionario_recepcion.png", "CP-SIS-11: la recepción no ve el cuestionario de salud (RNF01)"),
        (EV + "CP-SIS-08b_nueva_sesion_confirmada.png", "CP-SIS-08: el estudio canceló y el cliente conserva el abono"),
    ], ancho_cm=4.6, leyenda="Evidencia de tres casos de sistema, capturada por la propia prueba en una pantalla de 360 px.")

    D.h2("7.5 Otras pruebas")
    D.p("**PostgreSQL 16 (RNF06).** El prototipo usa H2 para que corra sin instalar nada, pero producción usa PostgreSQL. Con `-Dinkflow.pruebas.bd=postgres`, la suite de unidad e integración corre contra un PostgreSQL 16 embebido.")
    D.tabla(["ID", "Prioridad", "Qué se hace", "Resultado esperado", "Resultado"], [
        ["CP-BD-01", "Media (R6)", "Correr las pruebas de unidad e integración en PostgreSQL", "Pasan las mismas que con H2", "Pasa: 161 de 161"],
        ["CP-BD-02", "Alta (R1)", "Verificar la versión del motor y el índice único `sesion.bloque_vigente`; correr `ConcurrenciaReservaTest` (dos hilos, 5 repeticiones)", "PostgreSQL 16, índice único presente y una sola de dos reservas simultáneas vigente", "Pasa"],
    ], anchos=[1.8, 1.8, 5.5, 4.4, 3], tam=8.5, primera_negrita=True)
    D.p("**Pasos de CU03 (RNF03).** Validar un comprobante subido por el cliente toma 2 pasos (abrir \"Abonos\" y tocar \"Validar abono\"), comprobado en CP-SIS-03. Registrar un abono recibido por otro medio toma 3 (abrir la ficha, tocar \"Registrar abono recibido\" y completar el formulario). Ambos cumplen el máximo de tres pasos. Los pasos de CU10 no se pueden medir, porque RF10 no está implementado.")
    D.p("**Pruebas manuales.** El recorrido a 360 px (CP-MAN-01) se hizo el 3 de diciembre de 2026 y desde el L6 está automatizado en CP-SIS-01 a 13. Los navegadores de prueba imitan un celular, pero no reemplazan el teclado, el selector de archivos y la cámara de un teléfono real, así que la pauta `docs/LAB6/pauta-celulares.md` se ejecuta en dos dispositivos:")
    filas = []
    for cid, disp in (("CP-MAN-01", "Navegador con vista de celular, 360 px"), ("CP-MAN-02", "Android · Chrome"), ("CP-MAN-03", "iPhone · Safari")):
        r = MANUAL.get(cid)
        if r:
            filas.append([cid, disp, r["por"], r["fecha"], r["resultado"], r["obs"]])
        else:
            filas.append([cid, disp, "Pendiente", "—", "Pendiente", "Se ejecuta con la pauta antes de la presentación final"])
    D.tabla(["ID", "Dispositivo", "Ejecutado por", "Fecha", "Resultado", "Observaciones"], filas, anchos=[1.9, 3.6, 2.6, 2.1, 2, 4.3], tam=8.5, primera_negrita=True)

    D.h2("7.6 Resultados de la ejecución")
    D.p("**Suite completa con H2, 15 de diciembre de 2026.** Comando `./mvnw test`. Resultado: **175 pruebas, 0 fallas, 0 errores, 2 omitidas** (las de `EsquemaPostgresTest`, que solo corren en PostgreSQL), en unos 40 segundos. Registro completo: `docs/LAB6/evidencia/ejecucion_h2.txt`.")
    res = MD["7.1 Suite completa con H2 (15 de diciembre de 2026)"][0]
    D.tabla(res[0], res[1], anchos=[2.5, 6, 2, 6], tam=8.5, centrar=(2,))
    D.p("**Unidad e integración con PostgreSQL 16.** Comando `./mvnw test -Dinkflow.pruebas.bd=postgres -DexcludedGroups=sistema`. Resultado: **161 pruebas, 0 fallas, 0 errores**: las 175 de H2 menos las 14 de sistema, y acá sí corren las 2 de `EsquemaPostgresTest`. Registro: `docs/LAB6/evidencia/ejecucion_postgres.txt`.")
    D.p("**Tiempos con 4G (RNF05, CP-SIS-14).** Con 15 trabajos activos por tatuador, sin caché y la red limitada al perfil \"4G lento\" (150 ms de latencia, 1,6 Mbps de bajada y 750 kbps de subida). Cada pantalla se cargó 5 veces sin límite y 5 con 4G; la primera columna muestra que el límite sí se aplicó.", keep=True)
    t = MD["7.3 Tiempos con 4G (RNF05, CP-SIS-14)"][0]
    D.tabla(t[0], t[1], anchos=[6, 2.6, 2.8, 2.6, 2.5], tam=8.5, centrar=(1, 2, 3, 4))
    D.p("Limitaciones: la medición se hizo en un computador. Un celular de gama baja procesa más lento, pero las páginas son HTML armado en el servidor, con un solo CSS y casi sin JavaScript, así que el tiempo depende sobre todo de la red. La \"agenda semanal del estudio\" de RF11 no existe todavía; se midieron las dos vistas semanales que sí existen.", size=9.5, color=GRIS)
    D.p("**Uso en celular (RNF03, CP-SIS-13).** Se revisaron 22 pantallas de seis tipos de usuario (sin sesión, dos clientes, tatuador, recepción y dueño) y se midieron 135 controles. Ninguna pantalla tiene desplazamiento horizontal y los 135 controles miden 44 px o más. Detalle por control: `docs/LAB6/evidencia/rnf03_pantallas.csv`.")

    D.h2("7.7 Defectos: ciclo de corrección")
    D.p("Cada defecto sigue el mismo ciclo: **(1)** la prueba falla y se registra; **(2)** se reproduce y se busca la causa; **(3)** se corrige en el código, no en la prueba; **(4)** se vuelve a ejecutar el caso que falló; **(5)** se ejecuta la suite completa para descartar efectos en otras partes, y **(6)** se deja una prueba que impide que el defecto vuelva. Severidad es cuánto daño hace; prioridad, qué tan pronto se corrige según el riesgo de la sección 7.2.")
    D.tabla(["ID", "Defecto", "Encontrado por", "Severidad", "Prioridad", "Estado"], [
        ["DEF-01", "\"Siguiente paso\" aparecía dos veces en la ficha", "Revisión manual de las pantallas (L5)", "Baja", "Baja", "Cerrado"],
        ["DEF-02", "El tatuador no podía enviar una cotización con un precio en miles", "CP-SIS-01 (sistema)", "**Alta**", "Alta (R5)", "Cerrado"],
        ["DEF-03", "Controles demasiado chicos para tocarlos con el dedo", "CP-SIS-13 (sistema)", "Media", "Media (R8)", "Cerrado"],
    ], anchos=[1.5, 6, 3.7, 1.7, 1.8, 1.8], tam=8.5, primera_negrita=True)
    D.h3("DEF-02 · La cotización no se podía enviar con un precio redondo")
    D.tabla(["Etapa", "Detalle"], [
        ["1. Detección", "15 de diciembre de 2026, primera ejecución de CP-SIS-01. Al tocar \"Enviar cotización\" no pasaba nada: el navegador marcaba el campo Valor con \"Ingresa un valor válido. Los dos valores válidos más cercanos son 79001 y 80001\". La prueba lo reportó así: `Expecting empty but was: [\"valor: Please enter a valid value...\"]`"],
        ["2. Causa", "El campo tenía `min=\"1\" step=\"1000\"`. En HTML el paso se cuenta desde el mínimo, así que solo eran válidos 1, 1.001, 2.001… y ningún precio redondo. El campo Abono tenía el mismo problema con cualquier mínimo que no fuera múltiplo de mil"],
        ["Por qué no lo vieron las pruebas anteriores", "Las pruebas de servicio y de MockMvc envían la petición directo al servidor, sin pasar por la validación del formulario en el navegador. El servidor siempre aceptó los montos correctos"],
        ["Impacto", "Bloqueaba CU02: ningún trabajo podía pasar de Solicitado a Cotizado desde la pantalla (riesgo R5)"],
        ["3. Corrección", "`step=\"1\"` en Valor y Abono (`cotizaciones/responder.html`). Las reglas de monto se siguen validando en el servidor (`Cotizacion.validar`)"],
        ["4 y 5. Reejecución", "CP-SIS-01 y CP-SIS-02 pasan. Suite completa: 175 pruebas, 0 fallas"],
        ["6. Prevención", "Antes de enviar, CP-SIS-01 comprueba que el formulario no tenga campos inválidos para el navegador (`PruebaDeSistema.camposInvalidos`)"],
    ], anchos=[3.6, 12.9], tam=8.5, primera_negrita=True)
    D.h3("DEF-03 · Controles bajo 44 px")
    D.tabla(["Etapa", "Detalle"], [
        ["1. Detección", "15 de diciembre de 2026, primera ejecución de CP-SIS-13: 36 controles medían menos de 44 px de alto. Los más chicos: la casilla \"Leí y acepto las condiciones\" (26 px), \"‹ Volver\" (32 px), los botones chicos como Reagendar, Cancelar sesión o Buscar (36 px) y \"No llegó o no coincide: rechazar\" (35 px). Ninguna pantalla tenía desplazamiento horizontal"],
        ["2. Causa", "El CSS fijaba 48 px para los botones normales, pero no para las variantes chicas, el enlace de volver, la casilla de aceptación ni los desplegables"],
        ["Impacto", "No bloquea flujos, pero provoca toques fallidos en el celular, donde se usa la aplicación (RNF03, riesgo R8)"],
        ["3. Corrección", "En `inkflow.css`, alto mínimo de 44 px para `.boton.chico`, `.barra .volver`, `.aceptar` y `summary`; se quitó un estilo escrito en línea en `abonos/pendientes.html`"],
        ["4 y 5. Reejecución", "135 de 135 controles cumplen y no hay desborde. CP-SIS-03, 07 y 08, que pasan por esas pantallas, siguen pasando, y las capturas confirman que el diseño no se desarmó"],
        ["6. Prevención", "CP-SIS-13 queda en la suite y mide cada control de las 22 pantallas en cada ejecución"],
    ], anchos=[3.6, 12.9], tam=8.5, primera_negrita=True)
    D.p("**DEF-01** se encontró el 3 de diciembre al revisar las pantallas: el título \"Siguiente paso\" estaba en la plantilla y el texto que arma `Guia.siguientePaso()` también empezaba con esas palabras. Se corrigió en `Guia.java` y se cerró en el commit del L5, con la suite de entonces (141 pruebas) en verde.")
    D.p("**Fallas de las pruebas, no de la aplicación.** Al escribir CP-SIS-09 hubo dos fallas propias de la prueba, que no se registran como defectos: un selector que coincidía con otro elemento y una búsqueda de \"Lunes 14\" con mayúscula, cuando la mayúscula la pone el CSS. Distinguir unas de otras es parte del análisis de causa (etapa 2).")


def matriz(D):
    D.seccion(True)
    D.h1("8. Trazabilidad de punta a punta", nueva_pagina=False)
    D.p("*Integra los capítulos 2 a 7. Cada fila se lee de izquierda a derecha: de dónde salió el requerimiento, qué caso de uso lo realiza, qué reglas lo condicionan, qué clases lo modelan, dónde está en el código, qué pruebas lo verifican y en qué estado quedó.*", color=GRIS)
    D.h2("8.1 Requerimientos funcionales")
    D.p("U = unidad, I = integración, S = sistema, M = manual. Las clases están en `dominio/`; los servicios, en `servicio/`, y las pantallas, en `templates/`.", size=9.5)
    D.tabla(["RF", "Origen", "CU", "Reglas y RNF", "Clases (L3–L4)", "Código (L5)", "Pruebas (L6)", "Estado"], [
        ["RF01 Solicitar cotización", "Anexo A, hallazgos 1 y 2", "CU01", "RN01, RNF03, RNF07", "Trabajo, Cliente, Personal", "`ServicioCotizacion.solicitar`; `ControladorCotizacion`; `cotizaciones/nueva`", ["U: CP-RF01-04; 3.1–3.3", "I: CP-RF01-01 a 03", "S: CP-SIS-01", "M: CP-MAN-01 a 03"], "Implementado y verificado"],
        ["RF02 Responder cotización", "Hallazgo 2; anexo C", "CU02", "RN11, RNF03; RF12.1", "Cotizacion, Trabajo, PoliticaEstudio", "`ServicioCotizacion.responder`; `cotizaciones/solicitudes`, `responder`", ["U: CP-RF02-03, 04; CP-VL-05 a 08; 3.5", "I: CP-RF02-01, 02, 05", "S: CP-SIS-01"], "Verificado; DEF-02 corregido"],
        ["RF15 Aceptar o rechazar", "Hallazgo 2; completitud", "CU15", "RN11", "Trabajo, Cotizacion", "`ServicioCotizacion.aceptar`, `rechazar`; `trabajos/ficha`, `cotizaciones/rechazar`", ["U: CP-RF15-04", "I: CP-RF15-01 a 03", "S: CP-SIS-01, 02"], "Implementado y verificado"],
        ["RF06 Disponibilidad", "Hallazgos 4 y 5", "CU06", "RN04", "Personal, Bloque", "`ServicioDisponibilidad`; `ControladorDisponibilidad`; `disponibilidad/semana`", ["U: 3.6 (`BloqueTest`)", "I: CP-RF06-01 a 06", "S: CP-SIS-09"], "Implementado y verificado"],
        ["RF07 Reservar sesión", "Hallazgos 3, 5 y 8; anexo C", "CU07, CU16, CU18", "RN02, RN03, RNF02, RNF07", "Trabajo, Bloque, Sesion, Abono", "`ServicioReserva.reservar`; `ControladorReserva`; `reservas/elegir`, `confirmar`", ["U: CP-RF07-08, 09; 3.2, 3.7", "I: CP-RF07-01 a 07, 10", "S: CP-SIS-03, 04, 06, 08"], "Implementado y verificado"],
        ["RF03 Validar abono", "Hallazgo 3; anexo C", "CU03, CU18", "RN02, RN05, RNF04, RNF07", "Abono, Trabajo, Personal", "`ServicioAbono`; `ControladorAbono`; `abonos/pendientes`, `registrar`", ["U: CP-RF03-04; CP-VL-01 a 04", "I: CP-RF03-01 a 03, 05 a 08", "S: CP-SIS-03, 05"], "Implementado y verificado"],
        ["RF08 Cancelar o reagendar", "Hallazgo 8; anexo C", "CU08, CU16", "RN06", "Sesion, PoliticaEstudio, Trabajo", "`ServicioReserva.cancelar`, `reagendar`, `marcarInasistencia`; `reservas/cancelar`, `reagendar`", ["U: 3.4 (`PoliticaEstudioTest`)", "I: CP-RF08-01 a 07", "S: CP-SIS-07, 08"], "Implementado y verificado"],
        ["RF13 Ficha del trabajo", "Hallazgos 1, 6 y 14; anexo C", "CU13", "RNF01, RNF05, RNF07", "Trabajo, CuestionarioSalud, RegistroAcceso", "`ServicioTrabajo`, `ServicioAuditoria`; `ControladorTrabajo`; `trabajos/lista`, `ficha`, `cuestionario`", ["I: CP-RF13-01 a 07", "S: CP-SIS-03, 11, 12, 14"], "Parcial: falta el historial con fotos y RF13.6–7"],
        ["RF04 Versiones de diseño", "Hallazgo 7; anexo C", "CU04", "RN07, RN10, RN12", "VersionDiseno, Trabajo.versionAprobada()", "—", "—", "Diseñado, no implementado"],
        ["RF05 Revisar diseño", "Hallazgo 7", "CU05", "RN07, RN12", "VersionDiseno.aprobar()", "—", "—", "Diseñado, no implementado"],
        ["RF09 Consentimiento", "Hallazgos 9 y 10; anexo C", "CU09", "RN08, RN09, RNF01, RNF08", "Consentimiento, CuestionarioSalud", "Clases ya creadas y usadas por RF13.5; sin pantalla", "—", "Diseñado; dominio parcial"],
        ["RF10 Registrar sesión", "Hallazgos 6 y 12; anexo C", "CU10, CU17", "RN08, RN10, RNF07", "Sesion.marcarRealizada(), FotoAvance", "—", "—", "Diseñado, no implementado"],
        ["RF11 Agenda del estudio", "Hallazgos 4 y 10", "CU11", "RNF04, RNF05", "Bloque, Sesion", "—", "—", "Diseñado, no implementado"],
        ["RF12 Política del estudio", "Hallazgo 8; anexo C", "CU12", "RN06, RNF04", "PoliticaEstudio, Estudio", "Política fija en `config/DatosIniciales`", "Política usada en 3.4 y 3.5", "Diseñado; valores fijos"],
        ["RF14 Registrar cliente", "Sección 2.4 (actor recepción)", "CU14", "RN09, RNF04", "Cliente.esMayorDeEdad()", "RN09 en `Cliente`; sin pantalla", "—", "Diseñado; regla implementada"],
    ], anchos=[2.6, 2.6, 1.6, 2.3, 3, 4.8, 4.2, 2.6], tam=7.5, primera_negrita=True)
    D.h2("8.2 Requerimientos no funcionales")
    D.tabla(["RNF", "Origen", "Decisión de arquitectura (L4)", "Cómo quedó en el código (L5)", "Pruebas (L6)", "Resultado"], [
        ["RNF01 Privacidad de la salud", "Hallazgo 10; Ley 21.719", "Reglas de acceso en la capa de servicios", "`CuestionarioSalud.puedeVerlo()`; `ServicioAuditoria` guarda un `RegistroAcceso` por cada acceso", "CP-RF13-05, 06; CP-SIS-11", "Cumple"],
        ["RNF02 Reserva sin choques", "Hallazgo 5", "Transacción en servicios sobre una base única", "Bloqueo pesimista (`buscarPorIdParaActualizar`) e índice único `sesion.bloque_vigente`", "CP-RF07-06, 07; CP-BD-02; CP-SIS-06", "Cumple, en H2 y en PostgreSQL"],
        ["RNF03 Uso en celular", "Hallazgo 13", "Cliente liviano; diseño a 360 px", "CSS *mobile first*, controles de 44 px, menú por rol; CU03 en 2 o 3 pasos", "CP-SIS-03, 13; CP-MAN-01 a 03", "Cumple tras corregir DEF-03; pasos de CU10 pendientes con RF10"],
        ["RNF04 Acceso por rol", "Sección 2.4", "Filtro de seguridad único", "`config/Seguridad.java`, BCrypt y `ReglasDeAcceso` en cada servicio", "Casos RNF04 del anexo D; `PantallasTest`; CP-SIS-10, 12", "Cumple"],
        ["RNF05 Tiempo de respuesta", "Anexo A (\"diez o quince trabajos\")", "HTML armado en el servidor; consultas con índices", "Consultas por tatuador y semana", "CP-SIS-14", "Cumple: máximo 422 ms de 3.000 ms"],
        ["RNF06 Tecnología", "Sección 2.5", "Spring Boot por capas, un solo .jar", "Java 17, Spring Boot, Thymeleaf; perfil `postgres`", "CP-BD-01, 02", "Cumple: 161 de 161 pruebas en PostgreSQL 16"],
        ["RNF07 Imágenes del cliente", "Hallazgo 10", "Archivos fuera de la carpeta pública, servidos por la aplicación", "`AlmacenArchivosLocal`; archivos servidos tras revisar permisos, con `Cache-Control: no-store`", "`ValidadorArchivosTest`; CP-RF13-07; CP-SIS-04, 12", "Cumple"],
        ["RNF08 Consentimientos", "Anexo C (Seremi de Salud)", "Volumen persistente y respaldos", "`Consentimiento.descargarPdf()` no implementado", "—", "Pendiente: depende de RF09"],
    ], anchos=[2.8, 2.6, 3.6, 5.6, 4, 3.2], tam=7.5, primera_negrita=True)
    D.h2("8.3 Cobertura")
    D.bullets([
        "Los 15 RF tienen origen en la entrevista, la validación o la revisión de completitud, y cada uno se realiza en al menos un caso de uso. Cada uno de los 18 casos de uso cubre al menos un RF.",
        "Los 8 RF implementados tienen pruebas en al menos dos niveles automatizados; los que cubren riesgos de prioridad alta (RF03, RF07, RF08 y RF13) las tienen en tres.",
        "7 de los 8 RNF están verificados. RNF08 depende de RF09 y queda para la siguiente etapa.",
        "Los 7 RF no implementados tienen su caso de uso especificado y sus clases en el modelo; tres de ellos (RF09, RF12 y RF14) ya tienen parte del dominio en el código.",
    ])


def cierre(D, MANUAL):
    D.seccion(False)
    D.h1("9. Estado final, conclusiones y trabajo futuro", nueva_pagina=False)
    D.h2("9.1 Estado del proyecto")
    D.tabla(["Elemento", "Especificado", "En el prototipo", "Verificado"], [
        ["Requerimientos funcionales", "15", "8 (RF13 parcial)", "8"],
        ["Requerimientos no funcionales", "8", "7", "7"],
        ["Reglas de negocio", "12", "8", "8"],
        ["Casos de uso", "18", "10", "10"],
        ["Pruebas automatizadas", "—", "175 (75 de unidad, 86 de integración, 14 de sistema)", "175 en H2; 161 en PostgreSQL 16"],
        ["Defectos encontrados", "—", "3", "3 corregidos y reejecutados"],
    ], anchos=[4.5, 2.5, 5.5, 4], tam=9, primera_negrita=True, centrar=(1,))
    D.h2("9.2 Conclusiones")
    D.bullets([
        "**Validar con el cliente fue lo más rentable del proyecto.** Una reunión de 40 minutos el 15 de octubre cambió 4 de los 15 RF y creó CU18. Detectar en papel que el cliente quedaba esperando a que alguien registrara su abono costó una tabla del ERS; detectarlo en el código habría costado rehacer la reserva.",
        "**Los RNF medibles se pudieron probar.** Como el L2 reescribió \"que sea simple\" como 360 px y tres pasos, y \"que sea rápido\" como 3 s con 4G, el L6 pudo convertirlos en pruebas automáticas con un resultado de sí o no. Al medir apareció que el criterio de RNF03 estaba incompleto, y se refinó con el mínimo de 44 px.",
        "**Las decisiones de diseño se notan en las pruebas.** Quitar `Bloque.estado` (L4) dejó una sola fuente de verdad, y la transacción con índice único resistió las reservas simultáneas en H2 y en PostgreSQL. Las reglas en el dominio (Experto en información) permitieron probar RN02, RN05 y RN06 sin base de datos.",
        "**Cada nivel de prueba encuentra algo distinto.** DEF-02 pasó por 161 pruebas de unidad e integración y solo lo encontró un navegador real. El nivel de sistema, agregado en el L6, justificó su costo en su primera ejecución.",
        "**El documento acompaña al proyecto.** Mantener los identificadores desde el L1 permitió armar la matriz de punta a punta sin reconstruir nada: cada RF tiene su hallazgo, su caso de uso, sus clases, su código y su prueba.",
    ])
    D.h2("9.3 Limitaciones")
    D.bullets([
        "Los requerimientos se levantaron y validaron con un solo estudio y un solo tatuador. Otro estudio podría tener otra política de abonos; por eso la política es configurable en el diseño (RF12).",
        "RNF05 se midió en un computador con la red limitada a 4G, no en un celular de gama baja.",
        "Las pruebas en celulares reales (CP-MAN-02 y 03) dependen de los dispositivos del equipo y se registran en la sección 7.5." if not (MANUAL.get("CP-MAN-02") and MANUAL.get("CP-MAN-03")) else "Las pruebas en celulares reales se hicieron con dos dispositivos del equipo; no cubren todas las versiones de Android e iOS.",
        "La política del estudio está fija en los datos iniciales hasta que exista RF12, y el perfil de producción no se ha desplegado en un servidor con HTTPS.",
    ])
    D.h2("9.4 Trabajo futuro")
    D.p("Los RF que faltan se ordenan por dependencia. Cada uno sigue el patrón del prototipo: método en un servicio transaccional que revisa permisos con `ReglasDeAcceso`, regla en la entidad del dominio, controlador que solo traduce, plantilla que comenta su caso de uso y pruebas en los niveles que pida su riesgo (anexo F).")
    D.tabla(["Orden", "Requerimiento", "Qué ya existe", "Riesgo y pruebas que necesita"], [
        ["1", "RF14 Registrar cliente (CU14)", "RN09 en `Cliente.esMayorDeEdad()`", "R4: unidad (RN09) e integración (correo único)"],
        ["2", "RF09 Consentimiento (CU09) y RNF08", "Clases `Consentimiento` y `CuestionarioSalud`; acceso protegido y auditado", "R3 (datos sensibles): tres niveles, incluida la descarga del consentimiento"],
        ["3", "RF10 Registrar sesión y CU17 Cerrar trabajo", "RN08 puede usar `Trabajo.getConsentimiento()`", "R2 y R4: estados En curso y Terminado; fotos (RNF07); pasos de CU10 (RNF03)"],
        ["4", "RF04 y RF05 Versiones del diseño", "Espacio \"Diseño aprobado\" en la ficha", "R7: RN07 y RN12 en la unidad"],
        ["5", "RF11 Agenda del estudio", "Consultas por tatuador y semana", "R3 y R9: privacidad de sesiones ajenas (RF11.2) y RNF05 con la agenda real"],
        ["6", "RF12 Política y cuentas del personal", "`PoliticaEstudio` con valores fijos", "R2: RF12.2, las reservas existentes conservan sus condiciones"],
    ], anchos=[1.3, 4.5, 5.3, 5.4], tam=8.5, centrar=(0,))
    D.p("Antes de usarlo en el estudio también hace falta desplegarlo en un servidor con HTTPS y PostgreSQL, con respaldos diarios de la base y de la carpeta de archivos (sección 5.2).")


def anexos(D, MD, EV):
    D.h1("Anexo A. Entrevista con el estudio")
    D.p("Entrevista realizada por Simón Farías a Juan Pablo, tatuador del estudio Alter Ego, el 29 de septiembre de 2026. La transcripción completa está en `docs/entrevista.md` del repositorio. La tabla resume cada hallazgo y los requerimientos que lo recogen; es la primera columna de la matriz del capítulo 8.")
    D.tabla(["N.º", "Tema", "Hallazgo", "Requerimientos"], [
        ["1", "Llegada de clientes", "La mayoría llega por Instagram; los clientes antiguos escriben por WhatsApp", "RF01, RF13"],
        ["2", "Cotización", "Depende de la idea, las referencias, el tamaño, la zona y el detalle; no hay tabla de precios, y los proyectos grandes se cotizan por sesión o con un estimado", "RF01, RF02"],
        ["3", "Abono", "La hora queda reservada solo con abono; el comprobante queda en el chat y después hay que buscar cuánto se pagó y si queda saldo", "RF03, RF07"],
        ["4", "Agenda", "Cada tatuador maneja su calendario; una agenda general serviría para ver quién está ocupado sin ver el detalle de sus clientes", "RF06, RF11"],
        ["5", "Duración de sesiones", "Muy variable: desde un tatuaje rápido hasta cinco o seis horas, y un trabajo puede demorar más de lo previsto", "RF06, RF07, RNF02"],
        ["6", "Proyectos de varias sesiones", "Una manga es un proyecto con cinco sesiones; serviría ver lo trabajado en cada una, lo que queda y fotos del avance", "RF10, RF13"],
        ["7", "Diseño", "Los ajustes chicos son normales, pero un cambio completo implica rehacer el trabajo; las versiones se mezclan en los chats", "RF04, RF05"],
        ["8", "Cancelaciones", "Dependen de cuándo avise el cliente; si acepta las condiciones al reservar, todo queda más claro", "RF07, RF08, RF12"],
        ["9", "Antes de tatuar", "Datos del cliente, antecedentes relevantes y consentimiento firmado antes de empezar", "RF09"],
        ["10", "Datos de salud", "Solo debe verlos quien los necesita; revisar la agenda no debería dar acceso a los datos del cliente", "RNF01, RNF04, RF11"],
        ["11", "Menores de edad", "Requieren autorización; no funcionan como la reserva de un adulto", "Fuera de alcance (RN09)"],
        ["12", "Cuidados y retoques", "Los retoques se evalúan caso a caso; una foto del tatuaje cicatrizado sirve como registro", "RF10"],
        ["13", "Uso diario", "Tiene que ser simple y usable desde el celular; si exige llenar veinte campos, no lo van a usar", "RNF03"],
        ["14", "Problema principal", "Tener que buscar las cosas en cinco lugares distintos", "RF13"],
    ], anchos=[1, 3, 9.2, 3.3], tam=8.5, centrar=(0,))
    D.p("Las preguntas que quedaron abiertas (monto del abono y plazos, ajuste frente a cambio de diseño, quién cumple el rol de recepción y qué antecedentes de salud se preguntan) se respondieron en la validación del anexo C.")

    D.h1("Anexo B. Pauta de validación con el estudio")
    D.p("Reunión en línea de unos 40 minutos con Juan Pablo, para confirmar o corregir los requerimientos del L2 y responder las preguntas abiertas del anexo A. Las preguntas son abiertas para no sugerir la respuesta, una mejora respecto de la primera entrevista, que tuvo preguntas del tipo \"¿te serviría…?\".")
    D.p("**Parte 1. Preguntas abiertas**", keep=True)
    D.pasos([
        "Cuéntanos qué pasa desde que un cliente acepta tu precio hasta que empieza la sesión. ¿Cómo se decide cuánto es el abono? (RF02.2, RF12.1)",
        "Piensa en las últimas veces que un cliente canceló o pidió cambiar la hora. ¿Qué pasó con el abono y de qué dependió? (RN06)",
        "Cuando un cliente pide cambios en el diseño, ¿cómo decides si es un ajuste o un trabajo nuevo? (RF04.3)",
        "En Alter Ego, ¿quién coordina las horas y los abonos en un día normal, y cómo lo hace? (recepción, RF03, RF11)",
        "¿Qué le preguntas a un cliente antes de tatuarlo? Si se puede, muéstranos el consentimiento que usan. (RF09.1)",
        "¿Cómo sabe hoy un cliente en qué va su trabajo? (RF13.3)",
    ])
    D.p("**Parte 2. Revisión de lo especificado**", keep=True)
    D.pasos([
        "Leer los 15 requerimientos del usuario y preguntar en cada uno: ¿esto ocurre así en el estudio? ¿Qué cambiarías?",
        "Mostrar el diagrama de casos de uso y recorrer CU07 paso a paso: ¿en qué paso te trabarías?",
        "Cierre: ¿hay algo que hagas todas las semanas y que no aparezca aquí?",
    ])

    D.h1("Anexo C. Resultado de la validación")
    D.p("Segunda entrevista con Juan Pablo, realizada por Simón Farías el 15 de octubre de 2026 en una reunión en línea, con la pauta del anexo B. Se grabó con su autorización. Sus resultados y los cambios que produjo están en la sección 3.7 y en el anexo E.")
    D.tabla(["Tema", "Respuesta del estudio", "Cambio en los requerimientos"], [
        ["Monto del abono", "Lo fija cada tatuador según el trabajo, sobre un mínimo del dueño (hoy $20.000 para trabajos pequeños o medianos); en sesiones largas, cerca del 30 % del valor de la sesión. Se descuenta del total, y en proyectos de varias sesiones, en la última", "RF02.2, RF12.1 y RN05"],
        ["Cancelación y reagendamiento", "Plazo de 48 horas. Con más anticipación se reagenda conservando el abono, una vez por abono; con menos, si no llega o cancela, pierde el abono completo", "RN06 deja de ser un supuesto"],
        ["Ajuste o cambio de idea", "Una o dos rondas de ajustes van incluidas; un cambio de concepto es un diseño nuevo", "Nuevos RF04.4 y RN12"],
        ["Quién coordina", "El dueño administra y fija las políticas; una persona en recepción atiende y ayuda con pagos y agenda. Como muchos clientes escriben directo al tatuador, él también revisa transferencias", "Actores confirmados; RF03 incluye al tatuador"],
        ["Consentimiento", "Hoy es en papel y lo archiva la recepción, porque la Seremi de Salud fiscaliza que esté guardado", "RF09.1, nuevos RF09.3 y RNF08"],
        ["Menores de edad", "Requieren los datos y la firma de un adulto responsable", "Se mantienen fuera del alcance (RN09)"],
        ["Seguimiento del cliente", "Hoy el cliente solo sabe escribiendo al tatuador; pregunta por la hora, el diseño y el saldo", "Confirma RF13.3"],
    ], anchos=[3.2, 9, 4.3], tam=8.5, primera_negrita=True)
    D.p("Frases que sostienen las principales decisiones:", keep=True)
    D.bullets([
        "Reserva: \"la hora no se guarda de palabra, sino cuando me manda el comprobante\" (RN02).",
        "Cancelación: \"si avisa con menos de 48 horas de anticipación, pierde el 100% del abono\" (RN06).",
        "Diseño: \"lo normal es hacer una o máximo dos vueltas de ajustes pequeños\" (RN12).",
        "Abonos fuera de horario: \"a veces un cliente me transfiere un domingo o a las diez de la noche cuando recepción no está\" (RF03).",
        "Consentimientos: \"si va la Seremi de Salud a fiscalizar te piden tener todos los consentimientos archivados\" (RNF08).",
    ])

    # Anexo D: casos completos, en horizontal
    D.seccion(True)
    D.h1("Anexo D. Casos de prueba de unidad e integración", nueva_pagina=False)
    D.p("Lista completa de los casos del capítulo 7. Columna **Nivel**: U (unidad) o I (integración). Columna **Prueba automatizada**: clase y método de JUnit que ejecuta el caso. Los valores marcados con ◆ son casos límite. Fuente editable: `docs/LAB6/plan-de-pruebas.md`.", size=9.5)
    for titulo, tablas in MD.items():
        if titulo and titulo.startswith("RF") and " · " in titulo:
            D.h3(titulo)
            cab, filas = tablas[0]
            D.tabla(cab, filas, anchos=[2.1, 1, 1.4, 2.1, 3.3, 4.5, 4.5, 4.9], tam=7.5, primera_negrita=True)
    D.h2("Particiones de equivalencia y valores límite")
    D.p("CV = clase válida, CI = clase inválida.", size=9.5)
    for titulo, tablas in MD.items():
        if titulo and re.match(r"^3\.\d+ ", titulo):
            D.h3(titulo)
            for cab, filas in tablas:
                D.tabla(cab, filas, tam=7.5)

    D.seccion(False)
    D.h1("Anexo E. Control de cambios", nueva_pagina=False)
    D.p("Cambios a la especificación y al diseño desde el L1, con su motivo. Las secciones del documento ya incorporan todos estos cambios.")
    D.tabla(["Versión", "Cambio", "Motivo"], [
        ["L2", "RF02 se divide: RF02 queda con la respuesta del tatuador y el nuevo RF15 con la decisión del cliente (CU15)", "La aceptación faltaba (completitud) y un requerimiento con dos actores no es atómico"],
        ["L2", "RF13 incluye una ficha reducida para el cliente (RF13.3); RF12 agrega las cuentas del personal (RF12.3); nuevo RF14, registro de clientes", "Completitud: la sección 4 del L1 los pedía y ningún requerimiento los cubría"],
        ["L2", "RF11 limita lo que ven los tatuadores de las sesiones ajenas", "Consistencia con la privacidad que pidió el estudio"],
        ["L2", "RNF clasificados en del producto, organizacionales y externos, con criterio de verificación; nuevos RNF05, RNF06 y RNF07", "Verificabilidad; hallazgos 10 y 13; decisión de tecnología"],
        ["L2", "Reglas de negocio RN01 a RN11, criterio de prioridad explícito, glosario y casos de uso CU01 a CU17", "Hacer explícitas reglas implícitas en los RF"],
        ["L2", "Las notificaciones automáticas quedan fuera de alcance", "Realismo; el cliente revisa su ficha"],
        ["L2 (validación)", "RF03 y CU03: el cliente sube el comprobante y lo valida la recepción o el tatuador. RF07: solo bloques donde cabe la sesión y prerreserva sin abono (nuevo CU18). RF08 incluye al tatuador. RF02.2 y RF12.1 con abono mínimo. RN06 definida; nueva RN12. Nuevos RF04.4, RF09.3, RF13.6, RF13.7 y RNF08", "Validación con el estudio (anexo C)"],
        ["L3", "Tatuador, recepción y dueño pasan a ser roles de la clase Personal", "Una persona puede tener más de un rol (sección 2.4)"],
        ["L3", "Nueva operación `Trabajo.duracionSesionHoras()`", "La secuencia de CU07 necesita la duración antes de buscar bloques"],
        ["L4", "ControladorReserva delega en ServicioReserva; Consentimiento se divide; nuevas RegistroAcceso y ServicioAuditoria; Bloque sin atributo estado", "Cohesión y acoplamiento; RNF01 y RNF02 (sección 5.3)"],
        ["L5", "`Trabajo.reservarSesion()` recibe la fecha de aceptación; `bloquesLibres()` pasa a una consulta del servicio; nuevos servicios por caso de uso, `ReglasDeAcceso` y `ValidadorArchivos`", "Experto en información; RNF05; permisos en un solo lugar (sección 6.3)"],
        ["L5", "Reglas de implementación: cancelación por el estudio, plazo exacto, una prerreserva a la vez, límites de la cotización y de los archivos", "Casos que el ERS no cerraba (sección 6.4)"],
        ["L6", "Criterio de verificación de RNF03: además de 360 px sin desborde, controles de al menos 44 px de alto", "Al medir, un control chico provoca toques fallidos aunque la pantalla no se desborde (DEF-03)"],
        ["L6", "Criterio de verificación de RNF06: ejecutar las pruebas sobre PostgreSQL 16", "El prototipo corre sobre H2; hay que comprobar el motor de producción"],
        ["L6", "Correcciones DEF-02 (campos de monto) y DEF-03 (alto de los controles)", "Pruebas de sistema (sección 7.7)"],
    ], anchos=[2.2, 8.8, 5.5], tam=8.5, primera_negrita=True)

    D.h1("Anexo F. Guía de ejecución de las pruebas y evidencia")
    D.p("Desde la carpeta del repositorio, con JDK 17 o superior (en Windows, `mvnw.cmd` en vez de `./mvnw`):")
    D.tabla(["Qué", "Comando"], [
        ["Todo con H2, incluido el navegador", "`./mvnw test`"],
        ["Sin las pruebas de sistema, más rápido", "`./mvnw test -DexcludedGroups=sistema`"],
        ["Unidad e integración contra PostgreSQL 16", "`./mvnw test -Dinkflow.pruebas.bd=postgres -DexcludedGroups=sistema`"],
        ["Una sola clase", "`./mvnw test -Dtest=FlujoReservaSistemaTest`"],
    ], anchos=[6, 10.5], tam=9)
    D.p("La primera vez, Playwright descarga Chromium y zonky descarga el binario de PostgreSQL; no hace falta instalar nada más. Las capturas y las tablas de RNF03 y RNF05 quedan en `target/evidencia-sistema/`, y los informes de JUnit, en `target/surefire-reports/`. Las de la ejecución que respalda este documento están copiadas en `docs/LAB6/evidencia/`.")
    D.p("**Para agregar un RF nuevo a las pruebas:** casos CP-RFxx-nn de unidad e integración con la estructura del anexo D; si el RF es parte de un flujo entre roles, un caso de sistema con los métodos de `PruebaDeSistema` (`entrarComo`, `elegirPrimeraHora`, `evidencia`); su fila en la matriz del capítulo 8, y su prioridad según los riesgos de la sección 7.2.")
    D.h2("Capturas de los casos de sistema")
    import os
    caps = sorted(f for f in os.listdir(EV) if f.startswith("CP-SIS") and f.endswith(".png"))
    pies = {f: f[:-4].replace("_", " ", 1).replace("_", " ") for f in caps}
    for i in range(0, len(caps), 4):
        grupo = caps[i:i + 4]
        D.capturas([(EV + f, pies[f]) for f in grupo], ancho_cm=3.7)
