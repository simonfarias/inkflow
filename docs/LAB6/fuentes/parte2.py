# Modelado UML (L3), arquitectura y diseño (L4) e implementación (L5).
from docgen import *


def modelado(D, IMG):
    D.h1("4. Modelado UML")
    D.p("*Origen: L3. Recibe del capítulo 3 los casos de uso (de sus sustantivos salen las clases y de sus verbos, las operaciones) y las reglas de negocio (de ellas salen multiplicidades y restricciones). Le entrega al capítulo 5 el modelo que se reparte en capas.*", color=GRIS)
    D.p("El modelo tiene tres vistas: primero el límite del sistema, después su estructura y al final cómo colaboran los objetos en el caso de uso central. Los diagramas están hechos en PlantUML y sus fuentes están en `docs/LAB3/fuentes/` del repositorio.")
    D.tabla(["Vista", "Diagrama", "Pregunta que responde"], [
        ["Externa", "Modelo de contexto (4.1)", "¿Qué construimos y con qué sistemas de afuera se relaciona InkFlow?"],
        ["Estructural", "Diagrama de clases (4.2)", "¿Qué objetos existen, qué datos guardan y cómo se relacionan?"],
        ["De interacción", "Secuencia de CU07 (4.3)", "¿En qué orden y quién llama a quién para reservar una sesión?"],
    ], anchos=[2.6, 4.5, 9.4], tam=9)
    D.h2("4.1 Modelo de contexto")
    D.figura(IMG["contexto"], 15, "Modelo de contexto. En línea punteada, los sistemas que InkFlow decide no integrar.")
    D.bullets([
        "**Banco del estudio.** El cliente paga por transferencia y sube el comprobante. La recepción o el tatuador revisan en el banco que el dinero llegó y validan el abono (CU03). No hay integración automática: el banco es la fuente del dato, pero la verificación la hace una persona.",
        "**Instagram y WhatsApp.** Son los canales por donde hoy llegan los clientes. InkFlow no se conecta con ellos: el cliente llega por ahí y pide su cotización dentro del sistema (CU01).",
        "**Seremi de Salud.** No es un sistema, sino la autoridad que fiscaliza que el estudio tenga archivados los consentimientos. Condiciona una funcionalidad (RNF08).",
        "**Fuera de alcance:** pasarela de pagos, correo o mensajería y SII. Mostrarlos deja explícito el límite del sistema (sección 2.3).",
    ])
    D.seccion(True)
    D.h2("4.2 Diagrama de clases")
    D.figura(IMG["clases"], 20.5, "Diagrama de clases del L3: 14 clases y 6 enumeraciones. Atributos privados (-) y operaciones públicas (+).")
    D.seccion(False)
    D.p("Las decisiones principales:", keep=True)
    D.bullets([
        "**Trabajo es el centro, y sus partes van por composición.** El glosario define el trabajo como el proyecto que agrupa cotización, versiones de diseño, abonos y sesiones. Ninguna de esas partes tiene sentido sin su trabajo. Lo mismo pasa entre Sesion y FotoAvance, con un máximo de 5 fotos (RF10.1).",
        "**Herencia Usuario → Cliente y Personal, y roles en vez de subclases.** Tatuador, recepción y dueño son valores de `roles : Set<Rol>`, porque una misma persona puede tener más de un rol (sección 2.4). Con herencia simple, un objeto no podría ser a la vez dueño y tatuador.",
        "**Agregación Estudio → Personal.** Las personas existen por sí mismas y una cuenta desactivada no se borra (RF12.3). PoliticaEstudio, en cambio, va por composición: solo existe como parte del estudio.",
        "**Enumeraciones para los estados.** Los estados del trabajo, la sesión, el abono y el bloque son listas cerradas por las reglas de negocio (por ejemplo, los siete estados de RN11).",
    ])
    D.tabla(["Multiplicidad", "Por qué"], [
        ["Cliente 1 — 0..* Trabajo; Personal 1 — 0..* Trabajo", "Un trabajo tiene un solo cliente y un solo tatuador (RN01)"],
        ["Trabajo 1 — 0..1 Cotizacion", "Un trabajo recién solicitado todavía no tiene cotización (RN11)"],
        ["Sesion 0..* — 1 Bloque", "Las sesiones canceladas siguen en el historial; RN03 (a lo más una vigente por bloque) va como restricción, no como multiplicidad"],
        ["Abono 0..* — 0..1 Personal", "Un abono pendiente todavía no lo valida nadie; validado, guarda quién lo hizo (RF03.4)"],
        ["Personal 1 — 0..* Bloque", "Cada tatuador publica sus bloques (RF06); RN04 se controla en `agregarBloque()`"],
    ], anchos=[6, 10.5], tam=9)
    D.h2("4.3 Diagrama de secuencia de CU07 Reservar sesión")
    D.p("Se eligió CU07 porque es el caso de uso central del prototipo: ataca dos problemas de la entrevista (choques de horario y abonos perdidos en el chat) y reúne en un solo flujo la relación «include» con CU16 y la «extend» con CU18.")
    D.figura(IMG["secuencia"], 14.5, "Secuencia de CU07, con el fragmento «include» de CU16, el alt del flujo 6a y el opt «extend» de CU18.")
    D.bullets([
        "**Mensajes 1 a 6 («include» CU16).** El controlador le pregunta al trabajo cuánto dura la sesión y le pide al tatuador sus bloques libres donde quepa (RF07.1). El cliente ve los bloques y las condiciones (RF07.3).",
        "**Mensajes 7 a 10 (alt).** El cliente elige y acepta. El controlador verifica que el bloque siga libre; si otro usuario lo tomó, avisa y vuelve a CU16 (flujo 6a).",
        "**Mensajes 11 a 17 (opt, «extend» CU18).** Solo sin abono vigente: el cliente sube el comprobante y el trabajo crea un Abono pendiente.",
        "**Mensajes 18 a 22.** El trabajo crea la Sesion, confirmada o prerreservada según RN02, y ocupa el bloque. Como Trabajo se compone de sus sesiones y abonos, es él quien los crea.",
    ])
    D.nota("La nota sobre Bloque deja dicho cómo se cumple RNF02: verificar que el bloque está libre y ocuparlo ocurren en una sola transacción. El capítulo 5 convierte esa nota en un servicio transaccional con bloqueo y un índice único, y la prueba CP-RF07-07 lo comprueba con dos hilos que reservan a la vez (capítulo 7).", titulo="De la nota del diagrama a la prueba")
    D.h2("4.4 Coherencia con los requerimientos")
    D.tabla(["Elemento del modelo", "Viene de", "Cómo se refleja"], [
        ["`Trabajo.estado : EstadoTrabajo`", "RN11", "Los siete estados del ciclo de un trabajo"],
        ["`Trabajo.tieneAbonoVigente()`", "RN02, RF07.2, CU07 paso 6", "Decide si la sesión queda confirmada o prerreservada (fragmento opt)"],
        ["`Trabajo.saldoPendiente()`", "RN05, RF03.5", "Valor acordado menos la suma de los abonos"],
        ["`Trabajo.versionAprobada()`, `VersionDiseno.esAjuste`", "RN07, RN12, RF04, RF05", "Historial con a lo más una versión aprobada; conteo de rondas de ajuste"],
        ["`Bloque.estaLibre()`, `ocupar()`", "RN03, RF07.4, RNF02", "Mensajes 8 y 20 de la secuencia, en una sola transacción"],
        ["`Personal.bloquesLibres(horas)`", "CU16, RF07.1", "Fragmento «include» (mensajes 4 y 5)"],
        ["`Personal.agregarBloque()`", "CU06, RF06, RN04", "Rechaza un bloque superpuesto"],
        ["`Abono.validar()`, `rechazar()`", "CU03, RF03.1, RF03.4", "La asociación «validado por» guarda quién validó"],
        ["`Trabajo.registrarAbonoPendiente()`", "CU18, RF07.2", "Fragmento opt (mensajes 13 a 17)"],
        ["`Sesion.marcarRealizada()`", "CU10, RN08, RF10.2", "No se permite sin consentimiento"],
        ["`Sesion.fechaAceptacionCondiciones`", "RF07.3, RF12.2", "Cuándo aceptó el cliente las condiciones"],
        ["`PoliticaEstudio`", "RF12.1, RN06", "Abono mínimo, 48 horas y un reagendamiento por abono"],
        ["`Consentimiento.descargarPdf()`", "RF09, RNF08", "Descarga ante una fiscalización"],
        ["`Cliente.esMayorDeEdad()`", "RN09, RF14.3", "Rechaza a menores de 18 años"],
    ], anchos=[5.6, 3.8, 7.1], tam=8.5)
    D.p("**Refinamientos respecto del ERS.** Los actores Tatuador, Recepción y Dueño pasan a ser roles de la clase Personal, por la razón de la sección 4.2; los casos de uso no cambian. Al modelar la secuencia apareció que la sesión necesita conocer su duración antes de buscar bloques, y por eso `Trabajo.duracionSesionHoras()` toma ese dato de la cotización (RF02.2).")


def arquitectura(D, IMG):
    D.h1("5. Arquitectura y diseño")
    D.p("*Origen: L4. Recibe del capítulo 3 los RNF, que son los que deciden la arquitectura, y del capítulo 4 el modelo de clases. Le entrega al capítulo 6 un diseño que se puede programar tal cual. Las fuentes de los diagramas están en `LAB4/fuentes/` del repositorio.*", color=GRIS)
    D.h2("5.1 Estilo: cliente-servidor con capas en el servidor")
    D.p("Hacia afuera, InkFlow es cliente-servidor: los celulares y el computador de la recepción son clientes livianos (un navegador) que piden páginas a un solo servidor. Dentro del servidor, el código se organiza en cuatro capas, presentación, servicios, dominio y persistencia, y cada capa solo llama a la de abajo. Los datos quedan en una base PostgreSQL única que solo toca la capa de persistencia.")
    D.p("La elección sale de los requerimientos no funcionales:", keep=True)
    D.bullets([
        "**RNF03 (celular) → cliente liviano.** Basta un navegador; no hay que mantener una app para Android y otra para iOS.",
        "**RNF01, RNF04 y RNF07 (privacidad y seguridad) → capas.** Todas las solicitudes pasan por un único filtro de seguridad, y las reglas de quién ve qué viven en la capa de servicios. No hay otra puerta de entrada a los datos.",
        "**RNF02 (sin reservas dobles) → transacciones sobre un repositorio central.** Como todos escriben en la misma base, una transacción y un índice único bastan para que un bloque tenga una sola sesión vigente.",
        "**RNF06 (tecnología) → capas.** Spring Boot está pensado para separar controlador, servicio y repositorio.",
        "**RNF05 (3 s con 4G) → páginas armadas en el servidor.** El celular recibe HTML listo, sin descargar una aplicación pesada.",
    ])
    D.tabla(["Criterio", "Cliente-servidor con capas (elegido)", "Solo repositorio", "App nativa + API REST", "Microservicios"], [
        ["RNF03: celular sin instalar nada", "Sí, navegador", "Sí", "No: hay que instalar la app", "Sí"],
        ["RNF01, RNF04, RNF07: control de acceso en un solo lugar", "Sí: filtro y servicios", "No: cada subsistema accede directo a los datos", "Sí, pero en la API y en la app", "Repetido en cada servicio"],
        ["RNF02: consistencia de reservas", "Transacción local", "Transacción local", "Transacción en la API", "Transacciones distribuidas"],
        ["RNF06: Spring Boot y Thymeleaf", "Encaja directo", "Posible, sin estructura", "Thymeleaf no sirve en el móvil", "Varias aplicaciones"],
        ["Esfuerzo para dos personas", "Bajo", "Bajo", "Alto: dos aplicaciones", "Muy alto"],
    ], anchos=[4, 3.4, 3, 3.1, 3], tam=8.5, primera_negrita=True)
    D.p("El costo que se acepta: el servidor único es un punto de falla. Para un estudio pequeño es aceptable, y se mitiga con respaldos diarios de la base y de la carpeta de archivos.")
    D.h2("5.2 Vista lógica y vista de despliegue")
    D.figura(IMG["logica"], 15.5, "Vista lógica: componentes de cada capa y sus conectores.")
    D.tabla(["Conector", "Entre", "Qué viaja"], [
        ["HTTPS", "Navegador → presentación", "Formularios y archivos; páginas HTML de vuelta. Cifrado (RNF04, RNF07)"],
        ["Llamada a método", "Controladores → servicios", "Datos validados y el usuario autenticado. El controlador no conoce la base"],
        ["Uso de objetos", "Servicios → dominio", "Las reglas de negocio viven en las clases del dominio, por ejemplo `Trabajo.saldoPendiente()` (RN05)"],
        ["Interfaz de repositorio", "Servicios → persistencia", "Guardar y buscar objetos sin escribir SQL en los servicios"],
        ["JDBC y archivos", "Persistencia → datos", "Consultas a PostgreSQL; lectura y escritura de imágenes y PDF"],
    ], anchos=[3.2, 4.3, 9], tam=9)
    D.figura(IMG["despliegue"], 15.5, "Vista de despliegue del prototipo.")
    D.p("Las dos vistas son coherentes: las páginas HTML de la vista lógica corren en el navegador de los dispositivos, y las cuatro capas viajan juntas en `inkflow.jar`, en la JVM del servidor de aplicaciones. La base está en otro nodo, conectada por JDBC, y se respalda por separado. Los archivos están en un volumen persistente, para que comprobantes y consentimientos sobrevivan a una nueva versión (RNF08).")
    D.seccion(True)
    D.h2("5.3 Diseño orientado a objetos refinado")
    D.p("El diagrama del L3 se revisó con dos preguntas: ¿cada clase tiene una sola responsabilidad clara (alta cohesión)? ¿Depende de pocas clases, y de interfaces antes que de implementaciones (bajo acoplamiento)? De esa revisión salieron cuatro cambios, en rojo en el diagrama.")
    D.figura(IMG["clases_ref"], 22, "Diagrama de clases refinado, repartido en las cuatro capas. En rojo, lo que cambió respecto del L3.")
    D.seccion(False)
    D.tabla(["Cambio", "Antes (L3) → después (L4)", "Justificación"], [
        ["1. ControladorReserva y ServicioReserva", "El controlador coordinaba Trabajo, Bloque y la reserva → solo recibe la solicitud y delega en `ServicioReserva`", "Acoplamiento: pasa de tres clases del dominio a un servicio. La transacción de RNF02 queda en un solo método, `reservar()`"],
        ["2. Consentimiento dividido", "Una clase con la aceptación y las respuestas → `Consentimiento` (aceptación, PDF) y `CuestionarioSalud` (respuestas)", "Cohesión: dos datos con reglas de acceso distintas. El PDF lo descarga el dueño (RNF08); el cuestionario solo lo ven el tatuador asignado y el dueño (RNF01)"],
        ["3. RegistroAcceso y ServicioAuditoria", "No existían → `ServicioTrabajo.cuestionarioPara()` registra cada acceso", "RNF01 exige registrar usuario, fecha y hora; en un servicio aparte, ninguna otra clase necesita saber cómo se audita"],
        ["4. Bloque sin atributo estado", "`Bloque.estado` se guardaba además de las sesiones → `estaLibre()` se calcula", "El mismo dato en dos lugares podía contradecirse. Ahora hay una sola fuente de verdad, reforzada con un índice único sobre las sesiones vigentes (RN03, RNF02)"],
    ], anchos=[3.7, 6.3, 6.5], tam=8.5, primera_negrita=True)
    D.h2("5.4 Patrones de diseño")
    D.tabla(["Patrón", "Dónde", "Por qué"], [
        ["Modelo-Vista-Controlador", "Controladores y vistas Thymeleaf", "Se puede cambiar una pantalla sin tocar las reglas (RNF03)"],
        ["Capa de servicios (fachada)", "`ServicioReserva`, `ServicioTrabajo`…", "Cada caso de uso tiene un punto de entrada que define la transacción y revisa permisos (RNF02, RNF04)"],
        ["Repositorio", "Interfaces de persistencia", "Los servicios piden objetos, no escriben SQL; en las pruebas se usa otra base sin cambiar el código"],
        ["Experto en información (GRASP)", "`Trabajo.saldoPendiente()`, `tieneAbonoVigente()`", "La clase que tiene los abonos calcula el saldo (RN05) y si hay abono vigente (RN02)"],
        ["Creador (GRASP)", "`Trabajo.reservarSesion()`, `registrarAbonoPendiente()`", "Trabajo se compone de sesiones y abonos, así que es quien los crea"],
    ], anchos=[4, 5.5, 7], tam=9, primera_negrita=True)
    D.p("**La reserva con este diseño.** `ControladorReserva` recibe el formulario y llama a `ServicioReserva.reservar()`. Dentro de una transacción, el servicio obtiene el bloque con `BloqueRepositorio.buscarPorIdParaActualizar()`, que lo bloquea en la base mientras dura la operación; verifica que esté libre, guarda el comprobante si hace falta (CU18) y le pide a `Trabajo` que cree la sesión. Si otro cliente intentó lo mismo, su transacción espera y encuentra el bloque ocupado (flujo 6a).")
    D.h2("5.5 Diseño de la interfaz")
    D.figura(IMG["wireframes"], 16.5, "Wireframes de media fidelidad del flujo de reserva, a 360 px de ancho, con los principios de diseño marcados.")
    D.p("Los wireframes muestran el flujo más importante para el cliente: ver su trabajo, reservar, subir el comprobante y, si hace falta, cancelar. Están dibujados a 360 px, el mínimo de RNF03. La reserva toma tres pantallas: elegir la hora, aceptar las condiciones y subir el comprobante.")
    D.tabla(["Principio", "Cómo se aplica", "Por qué en InkFlow"], [
        ["Familiaridad", "Las palabras del estudio: \"hora\", \"abono\", \"reagendar\", \"sesión\" y el nombre del tatuador. \"Bloque\" queda solo en el diseño", "El estudio y sus clientes coordinan hoy por WhatsApp e Instagram; la interfaz habla como ellos"],
        ["Guía al usuario", "La ficha muestra la línea de estados (RN11) y un aviso con el siguiente paso; los formularios avisan formatos y límites antes de enviar", "El problema principal era no saber en qué estado iba cada trabajo"],
        ["Recuperabilidad", "\"Continuar\" se activa solo al aceptar las condiciones; cada pantalla tiene \"Volver\"; al cancelar se muestran las horas que faltan y si se pierde el abono, con \"Mantener mi sesión\" destacado", "Perder un abono es la consecuencia más costosa del sistema (RN06): el usuario debe saberlo antes de confirmar"],
    ], anchos=[3, 7.5, 6], tam=9, primera_negrita=True)
    D.h2("5.6 Cada RNF en la arquitectura, el diseño y la interfaz")
    D.tabla(["RNF", "Arquitectura", "Diseño OO", "Interfaz"], [
        ["RNF01", "Reglas de acceso en la capa de servicios", "`CuestionarioSalud.puedeVerlo()`, `ServicioAuditoria`, `RegistroAcceso`", "El cliente ve una ficha reducida, sin datos de salud"],
        ["RNF02", "Transacción en servicios y base única", "`ServicioReserva.reservar()` transaccional, bloqueo del bloque e índice único", "Aviso \"elige otra hora\" si la hora se tomó"],
        ["RNF03", "Cliente liviano en el navegador", "MVC: las pantallas cambian sin tocar las reglas", "Diseño a 360 px; reserva en tres pantallas"],
        ["RNF04", "Filtro de seguridad único y HTTPS", "`Personal.tieneRol()`; contraseñas con hash", "Cada rol ve solo sus opciones de menú"],
        ["RNF05", "HTML armado en el servidor; base con índices", "Consultas por tatuador y semana", "Pantallas livianas"],
        ["RNF06", "Spring Boot por capas, un solo .jar", "Controladores, servicios y repositorios de Spring", "Vistas Thymeleaf"],
        ["RNF07", "Archivos fuera de la carpeta pública, servidos solo por la aplicación", "`AlmacenArchivos` detrás de servicios que revisan permisos", "Las imágenes solo aparecen dentro de la ficha"],
        ["RNF08", "Volumen persistente y respaldos", "`Consentimiento.descargarPdf()`", "Descarga en la ficha del dueño"],
    ], anchos=[1.4, 4.8, 5.5, 4.8], tam=8.5, primera_negrita=True)


def implementacion(D, IMG, EV):
    D.h1("6. Implementación")
    D.p("*Origen: L5, con las correcciones del L6. Recibe del capítulo 5 el diseño refinado y lo programa. Le entrega al capítulo 7 un prototipo que se puede probar en sus tres niveles.*", color=GRIS)
    D.h2("6.1 Alcance del prototipo")
    D.p("El prototipo implementa los 8 requerimientos funcionales del flujo principal, que es el que ataca el problema central del estudio: un trabajo puede ir de la solicitud de cotización a una sesión confirmada con su abono validado, y cada actor puede ver su ficha.")
    D.tabla(["RF", "Req. del sistema", "CU", "Pantallas (`templates/`)", "Servicio"], [
        ["RF01 Solicitar cotización", "RF01.1 a RF01.3", "CU01", "`cotizaciones/nueva`", "`ServicioCotizacion.solicitar`"],
        ["RF02 Responder cotización", "RF02.1 a RF02.3", "CU02", "`cotizaciones/solicitudes`, `responder`", "`ServicioCotizacion.responder`"],
        ["RF15 Aceptar o rechazar", "RF15.1 a RF15.3", "CU15", "`trabajos/ficha`, `cotizaciones/rechazar`", "`ServicioCotizacion.aceptar`, `rechazar`"],
        ["RF06 Disponibilidad", "RF06.1 a RF06.3", "CU06", "`disponibilidad/semana`", "`ServicioDisponibilidad`"],
        ["RF07 Reservar sesión", "RF07.1 a RF07.5", "CU07, CU16, CU18", "`reservas/elegir`, `confirmar`", "`ServicioReserva.reservar`"],
        ["RF03 Validar abono", "RF03.1 a RF03.5", "CU03", "`abonos/pendientes`, `registrar`", "`ServicioAbono`"],
        ["RF08 Cancelar o reagendar", "RF08.1 a RF08.4", "CU08, CU16", "`reservas/cancelar`, `reagendar`", "`ServicioReserva.cancelar`, `reagendar`, `marcarInasistencia`"],
        ["RF13 Ficha del trabajo", "RF13.1 a RF13.5 (parcial)", "CU13", "`trabajos/lista`, `ficha`, `cuestionario`", "`ServicioTrabajo`"],
    ], anchos=[3.6, 2.8, 2.1, 4.2, 4.3], tam=8.5, primera_negrita=True)
    D.p("Reglas de negocio implementadas: RN01 a RN06, RN11 y RN09 (en el dominio, lista para RF14). RNF cubiertos: RNF01 a RNF07. De RF13 falta el historial de sesiones con fotos, que depende de RF10, y RF13.6 y RF13.7. Los otros 7 RF quedan diseñados para una siguiente etapa (capítulo 9).")
    D.h2("6.2 Tecnología y estructura del código")
    D.tabla(["Elemento", "Versión o detalle"], [
        ["Lenguaje y plataforma", "Java 17 (objetivo de compilación), Spring Boot 4.2, Maven Wrapper"],
        ["Presentación", "Spring MVC con plantillas Thymeleaf, un solo archivo CSS (`static/css/inkflow.css`), diseño *mobile first* desde 360 px"],
        ["Seguridad", "Spring Security con formulario de ingreso, contraseñas con BCrypt y rutas filtradas por rol (`config/Seguridad.java`)"],
        ["Persistencia", "Spring Data JPA. H2 en memoria para correr sin instalar nada; perfil `postgres` para PostgreSQL 16 (RNF06)"],
        ["Archivos", "Carpeta fuera de la parte pública, con nombres aleatorios, servidos solo por la aplicación (RNF07)"],
        ["Pruebas", "JUnit 5, AssertJ, Spring Boot Test, Playwright para Java (navegador Chromium) y PostgreSQL 16 embebido (capítulo 7)"],
    ], anchos=[4, 12.5], tam=9, primera_negrita=True)
    D.tabla(["Capa (paquete)", "Clases", "Responsabilidad"], [
        ["`presentacion`", "`ControladorCotizacion`, `ControladorReserva`, `ControladorAbono`, `ControladorDisponibilidad`, `ControladorTrabajo`, `ControladorInicio`, `Guia`, `Formato`, `ModeloComun`, `UsuarioActual`, `Archivos`", "Traducir la solicitud web y dibujar la página. No usan repositorios ni deciden reglas"],
        ["`servicio`", "`ServicioCotizacion`, `ServicioReserva`, `ServicioAbono`, `ServicioDisponibilidad`, `ServicioTrabajo`, `ServicioEstudio`, `ServicioAuditoria`, `ReglasDeAcceso`, `ValidadorArchivos`", "Un servicio por caso de uso: transacción, permisos (RNF04) y coordinación del dominio"],
        ["`dominio`", "`Trabajo`, `Cotizacion`, `Abono`, `Sesion`, `Bloque`, `Usuario`, `Cliente`, `Personal`, `Estudio`, `PoliticaEstudio`, `Consentimiento`, `CuestionarioSalud`, `RegistroAcceso` y las enumeraciones de estado", "Las reglas de negocio (RN01 a RN06, RN09, RN11) y las transiciones de estado"],
        ["`persistencia`", "`TrabajoRepositorio`, `BloqueRepositorio`, `SesionRepositorio`, `AbonoRepositorio`, `UsuarioRepositorio`, `EstudioRepositorio`, `RegistroAccesoRepositorio`, `AlmacenArchivos`", "Guardar y buscar objetos y archivos"],
        ["`config`", "`Seguridad`, `Configuracion`, `DatosIniciales`", "Filtro de seguridad, reloj del sistema y datos de demostración"],
    ], anchos=[2.6, 8.4, 5.5], tam=8.5)
    D.h2("6.3 Del diseño al código")
    D.p("Cada clase del diagrama refinado tiene su archivo, y los cuatro cambios del L4 quedaron así:")
    D.tabla(["Diseño (L4)", "Archivo", "Cómo quedó"], [
        ["Cambio 1: ControladorReserva y ServicioReserva", "`presentacion/ControladorReserva.java`, `servicio/ServicioReserva.java`", "El controlador solo traduce. `reservar()` es `@Transactional` y obtiene el bloque con `buscarPorIdParaActualizar()` (bloqueo pesimista)"],
        ["Cambio 2: Consentimiento y CuestionarioSalud", "`dominio/Consentimiento.java`, `CuestionarioSalud.java`", "Composición; `CuestionarioSalud.puedeVerlo()` decide el acceso (RNF01)"],
        ["Cambio 3: RegistroAcceso y ServicioAuditoria", "`dominio/RegistroAcceso.java`, `servicio/ServicioAuditoria.java`", "`ServicioTrabajo.cuestionarioPara()` registra usuario, recurso, fecha y hora de cada acceso"],
        ["Cambio 4: Bloque sin estado", "`dominio/Bloque.java`, `Sesion.java`", "`estaLibre()` se calcula desde las sesiones vigentes; columna única `sesion.bloque_vigente` (RN03, RNF02)"],
        ["Usuario, Cliente, Personal", "`dominio/Usuario.java` y subclases", "Herencia en una sola tabla; `Personal.tieneRol()`; contraseña en `hashClave` con BCrypt"],
        ["Trabajo (Experto y Creador)", "`dominio/Trabajo.java`", "`saldoPendiente()`, `tieneAbonoVigente()`, `reservarSesion()`, `registrarAbonoPendiente()`"],
        ["PoliticaEstudio", "`dominio/PoliticaEstudio.java`", "`conservaAbono()` y `permiteReagendar()` implementan RN06"],
        ["Repositorios y AlmacenArchivos", "`persistencia/`", "Interfaces de Spring Data; `AlmacenArchivosLocal` guarda fuera de la carpeta pública"],
    ], anchos=[4.2, 5.3, 7], tam=8.5)
    D.p("El método central de CU07 muestra cómo el código sigue la secuencia del capítulo 4 y los flujos del ERS, citados en los comentarios:", keep=True)
    D.codigo("""@Transactional
public Sesion reservar(Usuario u, Long idTrabajo, Long idBloque,
                       boolean aceptaCondiciones, Archivo comprobante) {
    Cliente cliente = comoCliente(u);
    Trabajo t = trabajos.buscarPorId(idTrabajo);
    exigir(esElCliente(cliente, t));                                   // RNF04
    if (!aceptaCondiciones) {
        throw new ReglaNegocioException("Para reservar debes aceptar...");  // CU07 5a
    }
    ...
    if (subeComprobante) ValidadorArchivos.validar(comprobante, Uso.COMPROBANTE); // CU18 2a
    Bloque bloque = bloques.buscarPorIdParaActualizar(idBloque);      // bloqueo (RNF02)
    Sesion sesion = t.reservarSesion(bloque, ahora);                  // RN02
    if (subeComprobante) {                                            // «extend» CU18
        t.registrarAbonoPendiente(t.getCotizacion().getMontoAbono(),
                                  almacen.guardar(comprobante), ahora);
    }
    guardarDetectandoChoque(t);                    // índice único → CU07 6a
    return sesion;
}""")
    D.p("**Diferencias con el diseño, decididas al programar.**", keep=True)
    D.bullets([
        "`Trabajo.reservarSesion(b, aceptacion)` recibe la fecha de aceptación en vez del estado de la sesión. Así el propio trabajo decide si queda confirmada o prerreservada según tenga abono vigente (RN02), y el servicio no puede equivocarse de estado (Experto en información).",
        "`Personal.bloquesLibres()` pasó a `ServicioReserva.bloquesDisponibles()`, con una consulta por tatuador y semana. Recorrer todos los bloques en memoria no escala, y el L4 ya pedía consultas por semana para RNF05.",
        "Clases de apoyo nuevas: un servicio por caso de uso (`ServicioCotizacion`, `ServicioAbono`, `ServicioDisponibilidad`, `ServicioEstudio`), `ReglasDeAcceso` (permisos en un solo lugar, RNF04), `ValidadorArchivos` (formato y tamaño, reconocidos por el contenido y no por la extensión) y `Guia` (el \"siguiente paso\" de cada ficha).",
        "`Consentimiento.descargarPdf()` no se implementó, porque RF09 y RNF08 quedan para la siguiente etapa. El prototipo sí guarda consentimiento y cuestionario en los datos de demostración, para probar RF13.5.",
    ])
    D.h2("6.4 Decisiones de reglas tomadas al implementar")
    D.p("Estas decisiones no estaban cerradas en el ERS. Se tomaron con el criterio más favorable para el cliente cuando la falla es del estudio, y están cubiertas por pruebas.")
    D.tabla(["Tema", "Decisión", "Dónde"], [
        ["Cancelación por el estudio", "Si cancela o reagenda el estudio (opción visible solo para el personal), el cliente conserva el abono y no gasta su reagendamiento", "`ServicioReserva.cancelar/reagendar(…, porElEstudio)`"],
        ["Plazo exacto", "48 horas justas conservan el abono; 47 h 59 min no", "`PoliticaEstudio`, `PoliticaEstudioTest`"],
        ["Reagendar con menos de 48 h", "No se permite: la pantalla ofrece mantener o cancelar", "`reservas/reagendar.html`"],
        ["Reagendar una prerreserva", "Libre, porque todavía no hay abono en juego", "`ServicioReserva.reagendar`"],
        ["Una prerreserva a la vez", "Mientras un trabajo tiene una hora prerreservada, no puede apartar otra", "`Trabajo.reservarSesion`"],
        ["Una sesión por bloque", "Una sesión ocupa el bloque entero aunque dure menos", "`Bloque.estaLibre`"],
        ["Límites de la cotización", "Tamaño de 1 a 100 cm; de 1 a 20 sesiones; más de 0 y hasta 10 h por sesión; en precio cerrado, abono ≤ valor", "`Trabajo`, `Cotizacion`"],
        ["Archivos", "Referencias JPG o PNG; comprobantes JPG, PNG o PDF; hasta 10 MB", "`ValidadorArchivos`"],
        ["Fecha del abono registrado", "Obligatoria y no futura", "`ServicioAbono.registrar`"],
        ["Inasistencia", "Solo después de la hora de inicio; el abono se pierde", "`ServicioReserva.marcarInasistencia`"],
        ["Política del estudio", "Abono mínimo $20.000, 48 h y 1 reagendamiento por abono, fijos hasta que exista RF12", "`config/DatosIniciales.java`"],
    ], anchos=[3.6, 8, 4.9], tam=8.5, primera_negrita=True)
    D.h2("6.5 Las pantallas")
    D.p("Las pantallas siguen los wireframes del L4 y aplican los tres principios en todas las vistas, no solo en las de la reserva. Cada plantilla indica en un comentario qué caso de uso y qué principio implementa. Cada rol tiene un menú inferior con sus opciones: el cliente ve Mis trabajos y Cotizar; el tatuador, Trabajos, Solicitudes, Mi horario y Abonos; la recepción, Trabajos y Abonos.")
    D.capturas([
        (EV + "CP-SIS-03b_prerreservada.png", "A. Ficha del trabajo: línea de estados, siguiente paso y saldo"),
        (EV + "CP-SIS-03a_subir_comprobante.png", "C. Subir comprobante: monto, datos y formatos"),
        (EV + "CP-SIS-07a_aviso_antes_de_cancelar.png", "D. Cancelar: horas que faltan y qué pasa con el abono"),
    ], ancho_cm=4.7, leyenda="Pantallas del prototipo a 360 px, que corresponden a los wireframes A, C y D de la figura 9. Capturas tomadas por las pruebas de sistema del capítulo 7.")
    D.tabla(["Wireframe", "Plantilla", "Coincidencias y diferencias"], [
        ["A. Mi trabajo", "`trabajos/ficha.html`", "Línea de estados (RN11), \"Siguiente paso\", cotización, abono y saldo, y \"Reservar sesión\". Agrega la lista de sesiones con \"Reagendar\" y \"Cancelar sesión\"; el personal ve además el contacto del cliente y las acciones de su rol"],
        ["B. Elegir hora", "`reservas/elegir.html`", "Horas por día con su duración y avance por semana (CU16). \"Continuar\" se activa solo al aceptar las condiciones"],
        ["C. Subir comprobante", "`reservas/confirmar.html`", "Hora, monto, datos para transferir con \"Copiar datos\", formatos permitidos y aviso de prerreserva. Con abono vigente no se pide comprobante (RF07.2)"],
        ["D. Cancelar sesión", "`reservas/cancelar.html`", "Horas que faltan y qué pasa con el abono en los tres casos (se pierde, se conserva o es una prerreserva), con \"Mantener mi sesión\" destacado"],
    ], anchos=[2.8, 3.7, 10], tam=8.5, primera_negrita=True)
    D.p("Los errores 403 y 404 muestran una página propia con salidas. Las etiquetas están asociadas a sus campos, las alertas usan `role=\"alert\"`, el contraste es alto (tinta #1c1c1c sobre blanco, acento #c62828) y, desde la corrección de DEF-03 en el L6, todo lo que se toca mide al menos 44 px de alto.")
    D.h2("6.6 Cómo se ejecuta")
    D.p("Con Java 17 o superior, desde la carpeta del repositorio:", keep=True)
    D.codigo("./mvnw spring-boot:run")
    D.p("La aplicación queda en `http://localhost:8080` con datos de demostración: dos clientes (Camila y Diego), dos tatuadores (Juan Pablo y Valentina), recepción y dueño, y cinco trabajos en distintos estados. Las cuentas y la contraseña de demostración están en el `README.md` del repositorio. El anexo F explica cómo ejecutar las pruebas.")
