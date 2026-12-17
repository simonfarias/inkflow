# Portada, guía de lectura, problema y contexto (L1) y requerimientos (L2).
from docgen import *

def portada(D, R, IMG):
    d = D.d
    for _ in range(5):
        d.add_paragraph()
    D.p("FUNDAMENTOS DE INGENIERÍA DE SOFTWARE · USACH", size=10, color=ROJO)
    p = d.add_paragraph(); r = p.add_run("InkFlow"); r.font.name = F_TIT; r.font.size = Pt(44); r.bold = True; r.font.color.rgb = TINTA
    p.paragraph_format.space_after = Pt(0)
    p = d.add_paragraph(); r = p.add_run("Documento técnico final"); r.font.name = F_TIT; r.font.size = Pt(24); r.font.color.rgb = TINTA
    D.p("Sistema de gestión para un estudio de tatuajes: del problema a las pruebas", size=13, color=GRIS, after=30)
    D.tabla(["Campo", "Detalle"], [
        ["Curso", "Fundamentos de Ingeniería de Software (FISO), código 13156, vespertino, 2.º semestre de 2026"],
        ["Docente", "Joaquín Macías Cáceres"],
        ["Integrantes", "Simón Farías · Franklin Miranda"],
        ["Cliente", "Estudio de tatuajes Alter Ego (Juan Pablo, tatuador)"],
        ["Entrega", "LAB6: plan de pruebas, evidencia de ejecución y documentación técnica final"],
        ["Versión", "L6, 17 de diciembre de 2026. Integra los laboratorios L1 a L6"],
        ["Repositorio", "https://github.com/simonfarias/inkflow"],
    ], anchos=[3, 12], tam=10, primera_negrita=True)


def historial(D):
    D.h1("Historial de versiones", nueva_pagina=True)
    D.p("Este documento creció con cada laboratorio. La versión L6 no adjunta los entregables anteriores: los reescribe en un solo hilo y corrige lo que cambió después de cada entrega, para que se pueda leer de principio a fin.")
    D.tabla(["Versión", "Fecha", "Laboratorio", "Qué agregó"], [
        ["L1", "30-sep-2026", "Definición y planificación", "Problema, contexto, alcance, actores, requerimientos preliminares, viabilidad, tecnología, planificación y entrevista con el estudio (capítulo 2 y anexo A)"],
        ["L2", "15-oct-2026", "Especificación de requerimientos", "ERS según IEEE 830: glosario, 15 RF, 8 RNF, 12 reglas de negocio, 18 casos de uso, validación con el estudio y control de cambios (capítulo 3 y anexos B y C)"],
        ["L3", "17-nov-2026", "Modelado UML", "Modelo de contexto, diagrama de clases, secuencia de CU07 y nota de coherencia con el ERS (capítulo 4)"],
        ["L4", "19-nov-2026", "Arquitectura, diseño e interfaz", "Arquitectura cliente-servidor con capas, diagrama de clases refinado, patrones y wireframes (capítulo 5)"],
        ["L5", "3-dic-2026", "Implementación", "Prototipo funcional de 8 RF, trazabilidad del diseño al código y esbozo del plan de pruebas (capítulo 6)"],
        ["L6", "17-dic-2026", "Pruebas y documentación final", "Plan de pruebas por niveles y por riesgo, pruebas de sistema, ejecución en PostgreSQL, defectos corregidos, matriz de punta a punta e integración de todo el documento (capítulos 1, 7, 8 y 9)"],
    ], anchos=[1.4, 2.4, 3.6, 9], tam=9)
    t = D.p("Índice", size=14, color=TINTA, keep=True)
    t.runs[0].bold = True; t.runs[0].font.name = F_TIT
    t.paragraph_format.space_before = Pt(14)
    D.indice()


def introduccion(D, IMG):
    D.h1("1. Introducción y guía de lectura")
    D.p("InkFlow es un sistema web para que un estudio de tatuajes lleve cada trabajo en un solo lugar, desde que el cliente pide una cotización hasta su última sesión. El proyecto nació de una entrevista con Juan Pablo, tatuador del estudio Alter Ego, y avanzó un laboratorio a la vez: primero se entendió el problema, después se especificó, se modeló, se diseñó, se construyó un prototipo y se probó.")
    D.p("Este documento reúne esas seis etapas. Está escrito para que un lector externo, por ejemplo el docente o un equipo que continúe el desarrollo, pueda tomar cualquier requerimiento y seguirlo hasta la prueba que demuestra que funciona, o hasta la razón por la que todavía no está construido.")
    D.h2("1.1 La cadena de trazabilidad")
    D.p("Cada elemento del documento tiene un identificador y una referencia al elemento del que sale. La cadena completa es:")
    D.tabla(["Problema", "Requerimiento", "Caso de uso", "Modelo y diseño", "Código", "Prueba"], [
        ["Hallazgo de la entrevista (anexo A) o de la validación (anexo C)",
         "RF y RNF del ERS, con sus reglas de negocio RN (capítulo 3)",
         "CU01 a CU18, con sus flujos (sección 3.6)",
         "Clases del L3 y del diseño refinado del L4 (capítulos 4 y 5)",
         "Servicio, controlador y pantalla del prototipo (capítulo 6)",
         "Casos CP-… de unidad, integración, sistema y manuales (capítulo 7)"],
    ], tam=9, centrar=range(6))
    D.p("El capítulo 8 junta toda la cadena en dos matrices, una para los requerimientos funcionales y otra para los no funcionales. Cada capítulo empieza indicando qué recibe del anterior y qué le entrega al siguiente.")
    D.h2("1.2 Mapa del documento")
    D.tabla(["Capítulo", "Contenido", "Laboratorio de origen"], [
        ["2. Problema y contexto", "Proceso actual, objetivos, alcance, actores, viabilidad, tecnología y planificación", "L1"],
        ["3. Requerimientos", "ERS: glosario, RF, reglas de negocio, RNF, casos de uso y validación", "L2"],
        ["4. Modelado UML", "Contexto, clases y secuencia del caso de uso central", "L3"],
        ["5. Arquitectura y diseño", "Estilo arquitectónico, vistas, diseño orientado a objetos refinado, patrones e interfaz", "L4"],
        ["6. Implementación", "Prototipo: alcance, estructura, decisiones al programar y pantallas", "L5"],
        ["7. Pruebas", "Plan por niveles y por riesgo, ejecución, defectos y su corrección", "L6"],
        ["8. Trazabilidad de punta a punta", "Matrices RF y RNF, del origen a la prueba", "L2 a L6"],
        ["9. Estado final y trabajo futuro", "Qué quedó, qué falta y en qué orden seguir", "L6"],
        ["Anexos A a F", "Entrevista, pauta y resultado de la validación, casos de prueba completos, control de cambios y guía de ejecución", "L1 a L6"],
    ], anchos=[4.2, 9, 3], tam=9)
    D.h2("1.3 Convenciones")
    D.bullets([
        "**RF01 a RF15** son los requerimientos del usuario; **RF07.2** es un requerimiento del sistema que detalla a RF07. **RNF01 a RNF08** son los no funcionales y **RN01 a RN12**, las reglas de negocio.",
        "**CU01 a CU15** llevan el número del RF que realizan (CU07 realiza RF07). CU16 a CU18 salen de relaciones «include» y «extend».",
        "Los casos de prueba se llaman **CP-RFxx-nn** (unidad e integración), **CP-VL-nn** (valores límite), **CP-SIS-nn** (sistema), **CP-BD-nn** (base de datos) y **CP-MAN-nn** (manuales). Los defectos se llaman **DEF-nn** y los riesgos de prueba, **R1 a R10**.",
        "Los nombres en `monoespaciado` son clases, métodos o archivos del repositorio. Las rutas de código son relativas a `src/main/java/cl/usach/inkflow/`.",
        "«Prototipo» indica si un requerimiento está construido en la versión actual. Lo que no lo está se marca como trabajo futuro, con su diseño ya hecho.",
    ])


def problema(D, IMG):
    D.h1("2. Problema y contexto")
    D.p("*Origen: L1. Este capítulo explica por qué existe InkFlow. Le entrega al capítulo 3 los actores, el alcance y los hallazgos de la entrevista de los que salen los requerimientos.*", color=GRIS)
    D.h2("2.1 El problema")
    D.p("Los estudios de tatuajes pequeños y medianos coordinan cotizaciones, abonos, diseños y sesiones por mensajería y agendas manuales. Eso provoca pérdida de información, choques de horario y conflictos por abonos, y el estudio no sabe con certeza en qué estado está cada trabajo.")
    D.p("El proceso actual se levantó en una entrevista con Juan Pablo, tatuador del estudio Alter Ego, el 29 de septiembre de 2026 (anexo A), y con la experiencia de uno de los integrantes como cliente de un estudio. Un trabajo puede pasar por varias revisiones de diseño y varias sesiones, y cada paso ocurre hoy en un canal distinto:")
    D.figura(IMG["proceso"], 16, "Proceso actual de un trabajo de tatuaje, antes de InkFlow.")
    D.p("Los problemas que nombró el estudio:", keep=True)
    D.bullets([
        "La información de cada trabajo queda repartida entre Instagram, WhatsApp, el banco y el calendario, sin un registro de su estado.",
        "Cada tatuador maneja su propia agenda; para saber quién está disponible hay que preguntarle a cada uno.",
        "Los comprobantes de abono quedan en el chat y después hay que buscar cuándo se pagó, cuánto y si queda saldo.",
        "Las versiones del diseño se mezclan en las conversaciones y no queda claro cuál es la aprobada.",
        "El consentimiento incluye antecedentes de salud, y el estudio quiere que solo los vea quien atiende al cliente.",
    ])
    D.nota("Lo que el estudio más quisiera eliminar es tener que buscar la información de cada trabajo en cinco lugares distintos (anexo A, hallazgo 14). Esa frase orienta la prioridad de todo el proyecto: la ficha única del trabajo (RF13) y el flujo cotización, abono y reserva son lo primero que se construyó.", titulo="El problema principal")
    D.h2("2.2 Objetivos")
    D.p("**Objetivo general.** Especificar, diseñar y prototipar un sistema web que centralice el ciclo de un trabajo de tatuaje, desde la solicitud de cotización hasta la última sesión, para un estudio con varios tatuadores.")
    D.tabla(["Objetivo específico", "Dónde se cumple", "Estado"], [
        ["1. Levantar y documentar los requerimientos con una entrevista a un tatuador en ejercicio", "Capítulo 3, anexos A a C", "Cumplido: entrevista y validación con el estudio"],
        ["2. Modelar el sistema en UML y definir una arquitectura coherente con los RNF", "Capítulos 4 y 5", "Cumplido"],
        ["3. Construir un prototipo funcional del flujo principal: cotización, abono y reserva", "Capítulo 6", "Cumplido: 8 RF del flujo principal"],
        ["4. Verificar el prototipo con un plan de pruebas trazable a los requerimientos", "Capítulos 7 y 8", "Cumplido: 175 pruebas automatizadas y 3 casos manuales"],
    ], anchos=[8, 4, 4.5], tam=9)
    D.h2("2.3 Alcance")
    D.p("El sistema cubre el ciclo completo de un trabajo, desde la cotización hasta la última sesión, para un estudio con varios tatuadores. Lo que no toca ese ciclo queda fuera de manera explícita.")
    D.p("**Incluye:**", keep=True)
    D.bullets([
        "Solicitud y respuesta de cotizaciones, con precio cerrado o por sesión.",
        "Abonos con comprobante subido por el cliente y validado por la recepción o el tatuador, y saldo pendiente.",
        "Versiones de diseño con historial y aprobación del cliente.",
        "Disponibilidad por tatuador en bloques de duración variable y reserva de sesiones.",
        "Cancelación y reagendamiento según la política de abonos del estudio.",
        "Consentimiento informado y cuestionario de salud en formato digital.",
        "Registro de sesiones con fotos del avance, agrupadas por trabajo.",
        "Agenda consolidada para la recepción y ficha única de cada trabajo.",
    ])
    D.tabla(["Fuera de alcance", "Motivo"], [
        ["Pagos en línea con pasarela de pago", "Integración costosa que no aporta al proceso de ingeniería evaluado; el abono se valida a mano"],
        ["Integración con Instagram o WhatsApp", "Depende de APIs y aprobaciones de terceros"],
        ["Galería o portafolio público", "No resuelve ninguno de los problemas identificados"],
        ["Atención de menores de edad", "Requiere los datos y la firma de un adulto responsable; el sistema solo admite clientes adultos (RN09)"],
        ["Evaluación de retoques", "La decide el tatuador caso a caso; el sistema guarda las fotos de cicatrización y el retoque se agenda como una sesión más (RF10.4, RF13.7)"],
        ["Reportes para el dueño", "No surgió como necesidad en la entrevista"],
        ["Inventario de tintas e insumos", "Es otro subsistema y ampliaría el alcance más allá del semestre"],
        ["Comisiones, boletas o facturas", "Requieren reglas contables e integración con el SII"],
        ["Aplicación móvil nativa", "Se reemplaza por una web adaptable a celulares (RNF03)"],
        ["Notificaciones automáticas por correo o mensajería", "Agregado en el L2: el cliente revisa el estado de su trabajo en su ficha (RF13.3)"],
    ], anchos=[5.5, 11], tam=9)
    D.p("**Supuestos**, validados con el estudio el 15 de octubre (anexo C):", keep=True)
    D.bullets([
        "El estudio tiene al menos dos tatuadores y una persona en la recepción; en estudios pequeños, el dueño puede cumplir ese rol. Alter Ego tiene dueño y recepción.",
        "El abono se paga por transferencia; el cliente sube el comprobante y la recepción o el tatuador lo validan.",
        "Cada trabajo tiene un tatuador asignado desde la cotización.",
    ])
    D.h2("2.4 Actores")
    D.p("El sistema tiene cuatro actores. Una misma persona puede tener más de un rol, por ejemplo un dueño que también tatúa; esa observación pesa en el diseño de clases (sección 4.2).")
    D.tabla(["Actor", "Necesidades principales", "Dispositivo y uso"], [
        ["Cliente", "Pedir una cotización, revisar y aprobar el diseño, reservar sesiones, completar el consentimiento y saber en qué estado está su trabajo", "Celular; pocas veces por trabajo. Llega desde redes sociales"],
        ["Tatuador", "Responder cotizaciones, subir versiones de diseño, definir su disponibilidad, revisar el cuestionario de salud de sus clientes, registrar sesiones y ver la ficha de cada trabajo", "Celular; a diario, entre sesiones. Rechaza los formularios largos"],
        ["Recepción", "Ver la agenda de todos los tatuadores, validar abonos, gestionar cancelaciones y reagendamientos, y registrar clientes que llegan en persona", "Computador o celular; durante la jornada"],
        ["Dueño", "Configurar el personal del estudio y la política de abonos y cancelación, que el cliente acepta al reservar", "Computador; esporádico"],
    ], anchos=[2.4, 9, 5], tam=9, primera_negrita=True)
    D.h2("2.5 Viabilidad y tecnología")
    D.p("El tema cumple los seis criterios de viabilidad del enunciado del proyecto: dominio comprensible sin conocimiento experto (confirmado en la entrevista), cuatro actores con necesidades distintas, 15 requerimientos funcionales, ocho no funcionales (tres de ellos propios del dominio: datos de salud, concurrencia en la agenda y uso desde el celular), un modelo de clases con más de diez clases significativas, y un alcance que se puede implementar en parte.")
    D.tabla(["Componente", "Elección", "Justificación"], [
        ["Lenguaje", "Java 17", "Ambos integrantes lo manejan; el modelo de clases se implementa sin traducciones"],
        ["Framework web", "Spring Boot con Thymeleaf", "Páginas adaptables al celular armadas en el servidor, sin un frontend separado (RNF03, RNF05)"],
        ["Base de datos", "PostgreSQL", "Transacciones y restricciones de unicidad para evitar reservas dobles (RNF02)"],
        ["Control de versiones", "Git y GitHub", "Exigido por el curso; el historial evidencia la participación de ambos"],
    ], anchos=[3, 3.5, 10], tam=9, primera_negrita=True)
    D.p("Se eligió la opción más simple que cumple los requerimientos: el curso evalúa la calidad del proceso de ingeniería, no la sofisticación del prototipo. Esta decisión quedó como RNF06 en el ERS.")
    D.h2("2.6 Planificación y riesgos del proyecto")
    D.p("El liderazgo de cada entrega se alternó entre los dos integrantes, y ambos escribieron, hicieron commits y pueden explicar todo el contenido. Las tareas se registraron en el repositorio y antes de cada entrega cada integrante le explicó al otro las secciones que no escribió.")
    D.tabla(["Laboratorio", "Semanas", "Productos", "Resultado"], [
        ["L1 Definición y planificación", "S5 (30 de septiembre)", "Problema, alcance, actores, requerimientos preliminares, checklist, planificación y repositorio", "Entregado"],
        ["L2 Requerimientos", "S6 y S7", "Requerimientos refinados, casos de uso y especificación", "Entregado; validado con el estudio el 15 de octubre"],
        ["L3 Modelado", "S8 y S9", "Contexto, clases y secuencia", "Entregado"],
        ["L4 Diseño", "S10 a S12", "Arquitectura, diseño OO e interfaz", "Entregado"],
        ["L5 Implementación", "S13 y S14", "Prototipo del flujo principal", "Entregado el 3 de diciembre"],
        ["L6 Pruebas y documentación", "S15 y S16", "Plan de pruebas trazado y documento integrado", "Este documento"],
        ["L7 Presentación final", "S17 (17 de diciembre)", "Presentación y defensa", "Pendiente"],
    ], anchos=[4, 3.2, 6.5, 3.5], tam=9)
    D.tabla(["Riesgo del proyecto", "Prob.", "Impacto", "Mitigación", "Qué pasó"], [
        ["Carga excesiva para un equipo de dos", "Alta", "Alto", "Alcance acotado, requerimientos priorizados y prototipo limitado al flujo principal", "El prototipo cubre los 8 RF previstos; los 7 restantes quedaron diseñados"],
        ["Crecimiento del alcance (pagos en línea, redes sociales)", "Media", "Alto", "Exclusiones explícitas (sección 2.3)", "No se agregó nada fuera del alcance; las notificaciones salieron en el L2"],
        ["L3 coincide con la PEP1", "Alta", "Medio", "Adelantar el modelado", "Controlado"],
        ["Requerimientos basados en una sola entrevista", "Media", "Medio", "Validar con el mismo tatuador", "Validación del 15 de octubre: 4 RF cambiaron (sección 3.7)"],
        ["Curva de aprendizaje del framework", "Media", "Medio", "Prueba mínima antes del L4", "Controlado; el prototipo sigue el patrón controlador, servicio y repositorio de Spring"],
    ], anchos=[3.8, 1.3, 1.5, 4.8, 5], tam=8.5)


def requerimientos(D, IMG):
    D.h1("3. Requerimientos")
    D.p("*Origen: L2, con los refinamientos posteriores marcados. Recibe del capítulo 2 los actores, el alcance y los hallazgos; le entrega al capítulo 4 los casos de uso y las reglas de las que salen las clases.*", color=GRIS)
    D.p("La especificación sigue el estándar IEEE 830, adaptado en dos puntos: la descripción general remite al capítulo 2 para no duplicarlo, y se agregan validación, trazabilidad y control de cambios, porque el documento debe permitir seguir cada requerimiento hasta las pruebas.")
    D.tabla(["Parte del IEEE 830", "Dónde está"], [
        ["1. Introducción: propósito, alcance, definiciones y referencias", "Capítulo 1 y glosario (sección 3.1)"],
        ["2. Descripción general: perspectiva, funciones, usuarios, restricciones y supuestos", "Capítulo 2 (secciones 2.1 a 2.5)"],
        ["3. Requerimientos específicos", "RF (3.2), reglas de negocio (3.4), RNF (3.5) y casos de uso (3.6)"],
        ["Apéndices", "Validación (3.7), trazabilidad (capítulo 8), anexos A, B, C y E"],
    ], anchos=[8, 8.5], tam=9)
    D.p("**Perspectiva del producto.** InkFlow es un sistema nuevo e independiente. Reemplaza la coordinación que hoy se reparte entre Instagram, WhatsApp, el banco y el calendario de cada tatuador, sin integrarse con esos servicios (modelo de contexto, sección 4.1). **Restricciones generales:** web adaptable al celular (RNF03), tecnología definida (RNF06), datos de salud tratados como datos sensibles (RNF01), y un equipo de dos personas con un semestre de plazo.")
    D.h2("3.1 Glosario")
    D.tabla(["Término", "Definición"], [
        ["Trabajo", "Proyecto de tatuaje de un cliente con un tatuador asignado. Agrupa la cotización, las versiones de diseño, los abonos y las sesiones; una manga de cinco sesiones es un solo trabajo"],
        ["Cotización", "Respuesta del tatuador a una solicitud: tipo de precio, valor, sesiones estimadas, duración de cada sesión y monto del abono"],
        ["Precio cerrado / por sesión", "Valor total fijo (tatuajes pequeños) o valor que se cobra por cada sesión (proyectos grandes)"],
        ["Abono", "Pago por transferencia que reserva la hora. Lo fija el tatuador sobre un mínimo del dueño y se descuenta del total: en un trabajo de una sesión, ese día; en uno de varias, en la última"],
        ["Abono vigente", "Abono validado que todavía respalda las reservas del trabajo, porque no se perdió por una cancelación ni se descontó"],
        ["Comprobante", "Imagen o PDF de la transferencia, que sube el cliente o registra la recepción o el tatuador"],
        ["Prerreserva", "Hora que eligió un cliente sin abono vigente; queda apartada hasta que se valide su comprobante"],
        ["Saldo pendiente", "Valor acordado menos la suma de los abonos (RN05)"],
        ["Bloque de disponibilidad (\"hora\")", "Intervalo con fecha, inicio y término en que un tatuador puede atender; su duración es variable. En la interfaz se llama \"hora\" (principio de familiaridad, sección 5.6)"],
        ["Sesión", "Atención de un trabajo en un bloque reservado: prerreservada, confirmada, realizada, cancelada o con inasistencia"],
        ["Versión de diseño / ronda de ajustes", "Cada propuesta que sube el tatuador, numerada y sin borrar. Una ronda de ajustes es un pedido de cambios menores; cada trabajo incluye hasta dos (RN12)"],
        ["Política del estudio", "Condiciones que define el dueño: abono mínimo (hoy $20.000), plazo para reagendar conservando el abono (hoy 48 horas), reagendamientos por abono y texto de las condiciones"],
        ["Consentimiento informado y cuestionario de salud", "Declaración que firma el cliente antes de su primera sesión, y los antecedentes de salud que declara. Estos últimos son datos sensibles (RNF01)"],
        ["Ficha del trabajo", "Vista única con toda la información de un trabajo (RF13)"],
        ["Estado del trabajo", "Solicitado, Cotizado, Aceptado, Con abono, En curso, Terminado o Cancelado (RN11)"],
    ], anchos=[4, 12.5], tam=9, primera_negrita=True)

    D.h2("3.2 Requerimientos funcionales del usuario")
    D.p("El sistema tiene 15 requerimientos funcionales: los 13 del L1, refinados; RF14, que surgió en la revisión de completitud, y RF15, que separa del RF02 original la decisión del cliente para que cada requerimiento tenga un solo actor y un solo objetivo (anexo E).")
    D.p("**Criterio de prioridad.** *Alta*: el requerimiento es parte del flujo sin el cual un trabajo no llega de la cotización a su primera sesión, o responde directo al problema principal (tener la información repartida). *Media*: mejora el proceso, pero el estudio puede seguir sin él, como hoy lo hace con el consentimiento en papel. Ninguno quedó en *baja*, porque lo prescindible se dejó fuera del alcance. El prototipo implementa los de prioridad alta, salvo RF11, que solo aporta cuando hay reservas de varios tatuadores.")
    D.tabla(["ID", "Requerimiento del usuario", "Actor", "Prioridad", "Prototipo"], [
        ["RF01", "El cliente puede pedir una cotización contando su idea, la zona del cuerpo, el tamaño aproximado y sus referencias", "Cliente", "Alta", "Sí"],
        ["RF02", "El tatuador puede responder la cotización con un precio cerrado o por sesión, las sesiones estimadas, su duración y el abono", "Tatuador", "Alta", "Sí"],
        ["RF03", "La recepción o el tatuador pueden validar los comprobantes que suben los clientes, registrar abonos recibidos por otro medio y ver el saldo pendiente", "Recepción, tatuador", "Alta", "Sí"],
        ["RF04", "El tatuador puede subir versiones del diseño sin perder las anteriores", "Tatuador", "Media", "No"],
        ["RF05", "El cliente puede aprobar una versión del diseño o pedir ajustes", "Cliente", "Media", "No"],
        ["RF06", "El tatuador puede publicar sus bloques de disponibilidad, de la duración que necesite", "Tatuador", "Alta", "Sí"],
        ["RF07", "El cliente puede reservar una sesión en un bloque libre de su tatuador donde quepa la sesión; si no tiene abono vigente, sube el comprobante y la hora queda prerreservada hasta que se valide", "Cliente", "Alta", "Sí"],
        ["RF08", "El cliente, la recepción o el tatuador pueden cancelar o reagendar una sesión según la política del estudio", "Cliente, recepción, tatuador", "Alta", "Sí"],
        ["RF09", "El cliente puede completar el consentimiento informado y el cuestionario de salud antes de su primera sesión", "Cliente", "Media", "No"],
        ["RF10", "El tatuador puede registrar cada sesión con lo avanzado y fotos, y cerrar el trabajo tras revisar la foto del tatuaje cicatrizado", "Tatuador", "Media", "No"],
        ["RF11", "La recepción y los tatuadores pueden ver la agenda de todo el estudio sin ver los datos de clientes ajenos", "Recepción, tatuador", "Alta", "No"],
        ["RF12", "El dueño puede configurar la política del estudio (abono mínimo, plazo de cancelación y condiciones) y las cuentas del personal", "Dueño", "Media", "No"],
        ["RF13", "El tatuador, la recepción y el cliente pueden ver en una sola ficha toda la información de un trabajo, cada uno con lo que le corresponde", "Tatuador, recepción, cliente", "Alta", "Sí (parcial)"],
        ["RF14", "El cliente puede crear su cuenta, o la recepción registrarlo si llega en persona", "Cliente, recepción", "Media", "No"],
        ["RF15", "El cliente puede aceptar o rechazar la cotización que recibió", "Cliente", "Alta", "Sí"],
    ], anchos=[1.2, 9.5, 2.6, 1.5, 1.7], tam=8.5, primera_negrita=True)

    D.h2("3.3 Requerimientos del sistema")
    D.p("Cada requerimiento del sistema detalla a uno del usuario y es atómico: describe una sola capacidad, que se puede comprobar con una prueba. La columna **Prueba** adelanta el caso que lo verifica (capítulo 7); un guion indica que el requerimiento no está en el prototipo.")
    filas = [
        ["RF01.1", "La solicitud pide la idea, la zona del cuerpo (lista), el tamaño aproximado en centímetros y el tatuador; las referencias son opcionales, hasta 5, en JPG o PNG de hasta 10 MB cada una", "CP-RF01-01, 04; 3.1 a 3.3"],
        ["RF01.2", "Al enviar, se crea un trabajo en estado Solicitado, asociado al cliente y al tatuador (RN01)", "CP-RF01-01, CP-SIS-01"],
        ["RF01.3", "Si falta un dato obligatorio, el sistema indica cuál y no crea el trabajo", "CP-RF01-02, 03"],
        ["RF02.1", "El tatuador ve la lista de trabajos Solicitados que tiene asignados", "CP-RF02-01"],
        ["RF02.2", "La respuesta indica tipo de precio, valor, sesiones estimadas, duración de cada sesión en horas y abono; se rechaza un abono menor al mínimo de la política", "CP-RF02-02 a 04; CP-VL-05 a 08"],
        ["RF02.3", "Al responder, el trabajo pasa a Cotizado", "CP-RF02-02, CP-SIS-01"],
        ["RF03.1", "La recepción o el tatuador asignado revisan los comprobantes subidos (CU18) y los validan o rechazan; al rechazar, indican el motivo", "CP-RF03-01, 03, 04; CP-SIS-05"],
        ["RF03.2", "La recepción o el tatuador asignado registran un abono recibido por otro medio, con monto, fecha e imagen o PDF del comprobante, en trabajos Aceptados o posteriores", "CP-RF03-05 a 07; CP-VL-01 a 04"],
        ["RF03.3", "Al validar o registrar el primer abono, el trabajo pasa a Con abono y su sesión prerreservada queda confirmada (RN02)", "CP-RF03-02, CP-SIS-03"],
        ["RF03.4", "Un trabajo puede tener varios abonos; cada uno guarda quién lo validó o registró y cuándo", "CP-RF03-02"],
        ["RF03.5", "El sistema calcula y muestra el saldo pendiente (RN05)", "CP-RF03-02, CP-SIS-03"],
        ["RF04.1–4", "Versiones numeradas del diseño con comentario y fecha, sin borrar las anteriores, marcadas como ajuste o cambio de idea, con aviso en la tercera ronda (RN12)", "—"],
        ["RF05.1–2", "El cliente aprueba la última versión o pide ajustes; la aprobada queda como final y es la que muestra la ficha (RN07)", "—"],
        ["RF06.1", "El tatuador crea bloques con fecha, hora de inicio y de término, de duración libre", "CP-RF06-01, 03; CP-SIS-09"],
        ["RF06.2", "Se rechaza un bloque que se superpone con otro del mismo tatuador (RN04)", "CP-RF06-02; 3.6; CP-SIS-09"],
        ["RF06.3", "El tatuador elimina un bloque libre; uno reservado solo se libera cancelando o reagendando", "CP-RF06-04, 05"],
        ["RF07.1", "El cliente ve los bloques libres de su tatuador donde cabe la duración de la sesión", "CP-RF07-01; 3.7"],
        ["RF07.2", "Con abono vigente, la reserva queda confirmada; si no, el cliente sube el comprobante y el bloque queda prerreservado (RN02)", "CP-RF07-02, 03; CP-SIS-03, 08"],
        ["RF07.3", "Antes de confirmar se muestran las condiciones de cancelación y el cliente debe aceptarlas; se guarda la fecha de aceptación", "CP-RF07-02, 05"],
        ["RF07.4", "La reserva ocupa el bloque y crea la sesión; si otro usuario lo tomó antes, se informa y no se reserva (RN03, RNF02)", "CP-RF07-06, 07; CP-SIS-06"],
        ["RF07.5", "Si el comprobante se rechaza, la prerreserva se anula y el bloque queda libre", "CP-RF07-08; CP-SIS-05"],
        ["RF08.1", "El cliente cancela o reagenda sus sesiones; el tatuador, las de sus trabajos, y la recepción, las de cualquiera", "CP-RF08-05, 06; CP-SIS-08"],
        ["RF08.2", "El sistema calcula la anticipación, muestra la consecuencia para el abono antes de confirmar y aplica RN06", "CP-RF08-01 a 03; 3.4; CP-SIS-07"],
        ["RF08.3", "Reagendar libera el bloque anterior y reserva otro del mismo tatuador en una sola operación", "CP-RF08-04"],
        ["RF08.4", "La recepción o el tatuador registran que el cliente no asistió", "CP-RF08-07"],
        ["RF09.1–3", "Datos del cliente, aceptación del consentimiento con fecha y hora, y cuestionario de salud editable por el dueño", "—"],
        ["RF10.1–4", "Sesión realizada con lo trabajado y hasta 5 fotos, solo con consentimiento (RN08); el trabajo pasa a En curso y luego a Terminado o a un retoque", "—"],
        ["RF11.1–2", "Agenda del estudio por día y semana, con filtro por tatuador; el tatuador ve solo el horario ocupado de las sesiones ajenas", "—"],
        ["RF12.1–3", "El dueño define abono mínimo, plazo, reagendamientos por abono y condiciones; los cambios rigen para reservas nuevas; crea y desactiva cuentas del personal", "— (política fija en los datos iniciales)"],
        ["RF13.1", "La ficha muestra cliente, idea y referencias, diseño aprobado, precio y valor, abonos y saldo, estado, próxima sesión e historial", "CP-RF13-03 (sin historial con fotos, que depende de RF10)"],
        ["RF13.2", "El tatuador ve solo las fichas de sus trabajos; la recepción ve todas", "CP-RF13-01, 04"],
        ["RF13.3", "El cliente ve una ficha reducida de sus propios trabajos", "CP-RF13-01, 03"],
        ["RF13.4", "La lista permite buscar por nombre del cliente y filtrar por estado", "CP-RF13-02"],
        ["RF13.5", "El cuestionario de salud solo aparece a quienes autoriza RNF01", "CP-RF13-05, 06; CP-SIS-11"],
        ["RF13.6–7", "Indicaciones de cuidado y fotos de cicatrización que sube el cliente", "—"],
        ["RF14.1–3", "Registro del cliente con correo único, registro en persona por la recepción y rechazo de menores de 18 años (RN09)", "— (RN09 ya está en `Cliente`)"],
        ["RF15.1", "El cliente ve la cotización de su trabajo", "CP-RF15-01, CP-SIS-01"],
        ["RF15.2", "Si acepta, el trabajo pasa a Aceptado y puede reservar", "CP-RF15-01, CP-SIS-01"],
        ["RF15.3", "Si rechaza, el sistema pide confirmación y el trabajo pasa a Cancelado", "CP-RF15-02, CP-SIS-02"],
    ]
    D.tabla(["ID", "Requerimiento del sistema", "Prueba"], filas, anchos=[1.7, 10.8, 4], tam=8.5, primera_negrita=True)

    D.h2("3.4 Reglas de negocio")
    D.tabla(["ID", "Regla", "Origen", "Prototipo"], [
        ["RN01", "Un trabajo tiene un solo cliente y un solo tatuador, asignado desde la solicitud", "Supuesto (sección 2.3)", "Sí"],
        ["RN02", "Una sesión solo queda confirmada si el trabajo tiene un abono vigente; sin él, el bloque queda prerreservado hasta que se valide el comprobante", "Anexo A, hallazgo 3; anexo C", "Sí"],
        ["RN03", "Un bloque reservado o prerreservado no puede asignarse a otra sesión", "Anexo A, hallazgos 4 y 5", "Sí"],
        ["RN04", "Los bloques de un mismo tatuador no se superponen", "Anexo A, hallazgo 4", "Sí"],
        ["RN05", "Saldo pendiente = valor acordado menos la suma de los abonos. En un trabajo de una sesión, el abono se descuenta ese día; en uno de varias, en la última", "Anexo A, hallazgos 2 y 3; anexo C", "Sí"],
        ["RN06", "Con 48 horas o más de anticipación (plazo configurable), el cliente puede reagendar conservando el abono, una vez por abono. Con menos, si no asiste o si cancela, pierde el abono completo", "Anexo A, hallazgo 8; anexo C", "Sí"],
        ["RN07", "Un trabajo tiene a lo más una versión de diseño aprobada; si se aprueba otra, la reemplaza", "Anexo A, hallazgo 7", "No (RF05)"],
        ["RN08", "Una sesión no puede registrarse como realizada sin el consentimiento completo", "Anexo A, hallazgo 9", "No (RF10)"],
        ["RN09", "Solo se atiende a clientes mayores de 18 años", "Alcance; anexo C", "En el dominio (`Cliente.esMayorDeEdad`), sin pantalla"],
        ["RN10", "Solo el tatuador asignado registra sesiones y sube diseños de un trabajo", "Anexo A, hallazgos 4 y 10", "No (RF04, RF10)"],
        ["RN11", "Un trabajo avanza por Solicitado, Cotizado, Aceptado, Con abono, En curso y Terminado; antes de terminar puede pasar a Cancelado", "Proceso actual (figura 1)", "Sí"],
        ["RN12", "Cada trabajo incluye hasta dos rondas de ajustes; un cambio de idea es un diseño nuevo", "Anexo C", "No (RF04)"],
    ], anchos=[1.3, 8.6, 3.6, 3], tam=8.5, primera_negrita=True)

    D.h2("3.5 Requerimientos no funcionales")
    D.p("Se clasifican según su origen, como propone Sommerville (capítulo 6): del producto, organizacionales y externos. Cada uno tiene un criterio de verificación, que el capítulo 7 convierte en casos de prueba.")
    D.tabla(["ID", "Clase y tipo", "Requerimiento", "Cómo se verifica", "Origen"], [
        ["RNF01", "Externo (legislativo): privacidad", "El cuestionario de salud de un cliente solo lo ven el tatuador asignado y el dueño; cada acceso queda registrado con usuario, fecha y hora", "Con recepción y otro tatuador, abrir el cuestionario: se niega. Con el asignado: se muestra y queda el registro", "Anexo A, hallazgo 10; Ley 21.719"],
        ["RNF02", "Del producto (fiabilidad): consistencia", "Si dos usuarios reservan el mismo bloque al mismo tiempo, solo una reserva se confirma y el otro recibe el aviso", "Enviar dos reservas simultáneas: una se confirma y el bloque queda con una sola sesión", "Anexo A, hallazgo 5"],
        ["RNF03", "Del producto (usabilidad): uso desde el celular", "El cliente y el tatuador usan sus funciones principales desde el navegador de un celular, desde 360 px de ancho; registrar un abono o una sesión toma como máximo tres pasos", "Recorrer el prototipo a 360 px sin desplazamiento horizontal y con controles de al menos 44 px de alto¹; contar los pasos de CU03 y CU10", "Anexo A, hallazgo 13"],
        ["RNF04", "Del producto (protección): seguridad", "Cada usuario accede con credenciales propias y solo a las funciones de su rol; las contraseñas se guardan con hash", "Abrir funciones de otro rol: se niega. Revisar que ninguna contraseña esté en texto plano", "Sección 2.4"],
        ["RNF05", "Del producto (rendimiento): tiempo de respuesta", "La ficha del trabajo y la agenda semanal cargan en menos de 3 s en un celular con 4G, con 15 trabajos activos por tatuador", "Medir con la red limitada a 4G y datos de 15 trabajos por tatuador", "\"Diez o quince trabajos distintos\" (anexo A)"],
        ["RNF06", "Organizacional (implementación): tecnología", "Java 17, Spring Boot, Thymeleaf y PostgreSQL; código versionado en el repositorio", "Revisión del repositorio y ejecución de las pruebas en PostgreSQL¹", "Sección 2.5"],
        ["RNF07", "Externo (ético): imágenes del cliente", "Referencias, fotos y comprobantes de un trabajo solo los ven su cliente, su tatuador y la recepción", "Con otro cliente y otro tatuador, abrir un comprobante por su URL: se niega", "Anexo A, hallazgo 10"],
        ["RNF08", "Externo (legislativo): conservación de consentimientos", "Los consentimientos se conservan después de cerrar el trabajo y el dueño puede descargarlos ante una fiscalización", "Cerrar un trabajo y descargar su consentimiento", "Anexo C (Seremi de Salud)"],
    ], anchos=[1.3, 2.6, 4.8, 4.8, 3], tam=8, primera_negrita=True)
    D.p("¹ Refinamientos del L6 (anexo E): el alto mínimo de 44 px para lo que se toca con el dedo se agregó al criterio de RNF03 al medir el prototipo, porque un control más chico provoca toques fallidos aunque la pantalla no se desborde (es el mínimo que recomiendan Apple, Material Design y WCAG 2.5.5). En RNF06 se agregó la ejecución de las pruebas sobre PostgreSQL, porque el prototipo corre sobre H2.", size=9, color=GRIS)

    D.h2("3.6 Casos de uso")
    D.p("El sistema tiene 18 casos de uso. Los 10 marcados en rojo en el diagrama forman el prototipo. Las relaciones entre casos de uso son:")
    D.bullets([
        "**«include»**: CU07 Reservar sesión y CU08 Cancelar o reagendar incluyen CU16 Seleccionar bloque libre. Ambos eligen un bloque de la misma forma, así que ese comportamiento se especifica una sola vez.",
        "**«extend»**: CU18 Subir comprobante extiende CU07 cuando el trabajo no tiene abono vigente. Surgió en la validación con el estudio (anexo C).",
        "**«extend»**: CU17 Cerrar trabajo extiende CU10 Registrar sesión cuando es la última sesión.",
    ])
    D.figura(IMG["cu"], 16.2, "Diagrama de casos de uso de InkFlow. En rojo, los casos de uso del prototipo.")
    D.p("Todos los casos de uso requieren haber iniciado sesión (RNF04), salvo CU14 cuando el cliente crea su cuenta. El inicio de sesión no se modela aparte para mantener el diagrama legible.")
    D.tabla(["CU", "Nombre", "Actores", "Descripción breve", "Req.", "Prototipo"], [
        ["CU01", "Solicitar cotización", "Cliente", "Describe su idea y pide una cotización a un tatuador", "RF01", "Sí"],
        ["CU02", "Responder cotización", "Tatuador", "Cotiza con precio cerrado o por sesión, duración y abono", "RF02", "Sí"],
        ["CU03", "Validar abono", "Recepción, tatuador", "Valida el comprobante subido o registra un abono recibido por otro medio, y actualiza el saldo", "RF03", "Sí"],
        ["CU04", "Gestionar versiones de diseño", "Tatuador", "Sube una nueva versión y consulta las anteriores", "RF04", "No"],
        ["CU05", "Revisar diseño", "Cliente", "Aprueba la última versión o pide ajustes", "RF05", "No"],
        ["CU06", "Definir disponibilidad", "Tatuador", "Crea o elimina bloques libres de su agenda", "RF06", "Sí"],
        ["CU07", "Reservar sesión", "Cliente", "Reserva un bloque donde quepa su sesión; incluye CU16 y lo extiende CU18", "RF07", "Sí"],
        ["CU08", "Cancelar o reagendar sesión", "Cliente, recepción, tatuador", "Cancela o mueve una sesión aplicando la política; incluye CU16", "RF08", "Sí"],
        ["CU09", "Completar consentimiento", "Cliente", "Ingresa sus datos, responde el cuestionario y acepta el consentimiento", "RF09", "No"],
        ["CU10", "Registrar sesión", "Tatuador", "Registra lo avanzado en una sesión, con fotos; lo extiende CU17", "RF10.1–3", "No"],
        ["CU11", "Consultar agenda del estudio", "Recepción, tatuador", "Vista diaria y semanal de todos los tatuadores", "RF11", "No"],
        ["CU12", "Configurar política del estudio", "Dueño", "Abono mínimo, plazo de cancelación y cuentas del personal", "RF12", "No"],
        ["CU13", "Consultar ficha del trabajo", "Tatuador, recepción, cliente", "Cada actor ve la información que le corresponde", "RF13", "Sí"],
        ["CU14", "Registrar cliente", "Cliente, recepción", "Crea su cuenta o la recepción lo registra", "RF14", "No"],
        ["CU15", "Aceptar o rechazar cotización", "Cliente", "Decide sobre la cotización recibida", "RF15", "Sí"],
        ["CU16", "Seleccionar bloque libre", "Los del caso que lo incluye", "Muestra los bloques libres donde cabe la sesión y devuelve el elegido", "RF07.1, RF08.3", "Sí"],
        ["CU17", "Cerrar trabajo", "Tatuador", "Extiende CU10 en la última sesión: el trabajo pasa a Terminado", "RF10.4", "No"],
        ["CU18", "Subir comprobante", "Cliente", "Extiende CU07 sin abono vigente: la hora queda prerreservada", "RF07.2, RF07.5", "Sí"],
    ], anchos=[1.2, 3.4, 2.7, 6, 1.8, 1.5], tam=8, primera_negrita=True)

    D.h3("Descripción de los casos de uso del prototipo")
    D.p("Los flujos alternativos se numeran con el paso del flujo principal en que ocurren (3a ocurre en el paso 3). Estos números son los que citan los casos de prueba: por ejemplo, CP-SIS-06 prueba el flujo 6a de CU07.")
    cus = [
        ("CU01 Solicitar cotización", "Cliente. RF01, RN01. Precondición: cuenta activa. Postcondición: un trabajo Solicitado asignado al tatuador elegido.",
         ["El cliente elige \"Nueva cotización\".", "El sistema muestra el formulario con los tatuadores y las zonas del cuerpo.", "El cliente escribe su idea, elige zona y tatuador, indica el tamaño y adjunta sus referencias.", "El sistema valida los datos, crea el trabajo en estado Solicitado y lo muestra en la lista del cliente."],
         ["**3a.** Una imagen no es JPG ni PNG o supera 10 MB: se rechaza con el motivo y se conservan los demás datos.", "**4a.** Falta un dato obligatorio: el sistema indica cuál y vuelve al paso 3."]),
        ("CU02 Responder cotización", "Tatuador. RF02, RF12.1. Precondición: trabajo Solicitado asignado al tatuador. Postcondición: trabajo Cotizado.",
         ["El tatuador abre sus solicitudes pendientes.", "El sistema muestra los trabajos Solicitados que tiene asignados.", "El tatuador abre una y revisa la idea, la zona, el tamaño y las referencias.", "Elige el tipo de precio, ingresa el valor, las sesiones y su duración, y confirma o cambia el abono, precargado con el mínimo de la política.", "El sistema guarda la cotización y cambia el trabajo a Cotizado."],
         ["**5a.** El valor o el abono no son positivos, el abono es menor al mínimo o supera el valor de un precio cerrado: se indica el error y vuelve al paso 4."]),
        ("CU15 Aceptar o rechazar cotización", "Cliente. RF15. Precondición: trabajo Cotizado. Postcondición: trabajo Aceptado o Cancelado.",
         ["El cliente abre su trabajo cotizado.", "El sistema muestra tipo de precio, valor, sesiones estimadas y abono.", "El cliente acepta.", "El trabajo pasa a Aceptado y la ficha ofrece \"Reservar sesión\"."],
         ["**3a.** El cliente rechaza: el sistema pide confirmación y el trabajo pasa a Cancelado."]),
        ("CU03 Validar abono", "Recepción o tatuador asignado. RF03, RN02, RN05. Precondición: trabajo Aceptado o posterior con un comprobante subido (CU18) o una transferencia por otro medio. Postcondición: abono validado o rechazado y saldo actualizado; si es el primero, el trabajo pasa a Con abono y la sesión prerreservada queda confirmada.",
         ["El actor abre la lista de comprobantes por validar.", "El sistema muestra cada comprobante con el valor acordado, los abonos anteriores y el saldo.", "El actor revisa en el banco que la transferencia llegó y valida el abono.", "El sistema registra quién y cuándo, recalcula el saldo y, si es el primero, cambia el trabajo a Con abono y confirma la sesión."],
         ["**1a.** El cliente pagó por otro medio: el actor busca el trabajo, ingresa monto, fecha y comprobante, y sigue en el paso 4.", "**3a.** La transferencia no llegó o no coincide: el actor rechaza con el motivo; la prerreserva se anula y el bloque queda libre (RF07.5).", "**4a.** El trabajo está Solicitado o Cotizado: no se permite registrar abonos."]),
        ("CU06 Definir disponibilidad", "Tatuador. RF06, RN04. Postcondición: los nuevos bloques aparecen libres.",
         ["El tatuador abre su disponibilidad.", "El sistema muestra su semana con los bloques existentes.", "El tatuador indica fecha, inicio y término de un nuevo bloque.", "El sistema verifica que no se superponga con otro suyo y lo guarda libre."],
         ["**3a.** El término no es posterior al inicio, o la fecha ya pasó: se indica el error.", "**3b.** El tatuador elimina un bloque: se elimina si está libre; si está reservado, no se permite e indica cancelar o reagendar la sesión (CU08).", "**4a.** Se superpone con otro: se rechaza señalando el bloque en conflicto."]),
        ("CU07 Reservar sesión", "Cliente. RF07, RN02, RN03, RNF02. Precondición: trabajo Aceptado o posterior. Postcondición: sesión confirmada (con abono vigente) o prerreservada (con comprobante); el bloque queda ocupado y se registra la aceptación de las condiciones. Punto de extensión \"sin abono vigente\", en el paso 6: CU18.",
         ["El cliente abre su trabajo y elige \"Reservar sesión\".", "Se incluye CU16: el sistema muestra los bloques libres del tatuador donde cabe la sesión.", "El cliente elige un bloque.", "El sistema muestra las condiciones de cancelación vigentes.", "El cliente las acepta y confirma.", "El sistema verifica que el bloque siga libre, lo ocupa, crea la sesión y guarda la fecha de aceptación. Con abono vigente la sesión queda confirmada; si no, se ejecuta CU18 y queda prerreservada."],
         ["**2a.** No hay bloques donde quepa la sesión: se informa.", "**5a.** El cliente no acepta las condiciones: no se reserva.", "**6a.** Otro usuario tomó el bloque entre los pasos 3 y 6: se informa y vuelve al paso 2."]),
        ("CU18 Subir comprobante (extiende CU07)", "Cliente. RF07.2, RF07.5. Condición: el trabajo no tiene abono vigente. Postcondición: comprobante por validar y sesión prerreservada.",
         ["El sistema muestra el monto del abono y los datos para transferir.", "El cliente sube la imagen o el PDF del comprobante.", "El sistema lo guarda como pendiente, prerreserva el bloque y avisa que la hora se confirma al validar el abono (CU03)."],
         ["**2a.** El archivo no es una imagen ni un PDF: se rechaza y se pide de nuevo.", "**3a.** La recepción o el tatuador rechazan el comprobante: la prerreserva se anula y el bloque queda libre."]),
        ("CU16 Seleccionar bloque libre (incluido)", "Actor del caso que lo incluye. RF07.1, RF08.3. Postcondición: el caso que lo incluyó recibe un bloque todavía no reservado.",
         ["El sistema muestra, por semana, los bloques libres del tatuador asignado.", "El actor avanza o retrocede de semana.", "El actor elige un bloque.", "El sistema devuelve el bloque al caso que lo incluyó."],
         ["**1a.** No hay bloques libres: se informa y se devuelve el control sin bloque."]),
        ("CU08 Cancelar o reagendar sesión", "Cliente, recepción o tatuador asignado. RF08, RN06. Precondición: sesión pendiente propia (cliente) o de un trabajo suyo (tatuador). Postcondición: sesión cancelada o movida, y el abono según RN06.",
         ["El actor abre la sesión y elige cancelar o reagendar.", "El sistema calcula la anticipación y muestra qué pasará con el abono según las condiciones que aceptó el cliente.", "Si reagenda, se incluye CU16 para elegir otro bloque del mismo tatuador.", "El actor confirma.", "El sistema libera el bloque anterior, ocupa el nuevo si corresponde y aplica RN06."],
         ["**3a.** No hay bloques libres: el actor cancela o sale sin cambios.", "**5a.** El nuevo bloque fue tomado: se informa y vuelve al paso 3.", "**Inasistencia.** Pasada la hora, la recepción o el tatuador la marcan y se aplica RN06 (RF08.4)."]),
        ("CU13 Consultar ficha del trabajo", "Tatuador, recepción o cliente. RF13, RNF01, RNF07. Sin cambios en el sistema.",
         ["El actor abre la lista de trabajos.", "El sistema muestra los que puede ver (los suyos para tatuador y cliente; todos para la recepción), con búsqueda por cliente y filtro por estado.", "El actor elige un trabajo.", "El sistema muestra la ficha según el rol: completa para el tatuador asignado y la recepción, reducida para el cliente; el cuestionario de salud, solo al tatuador asignado y al dueño."],
         ["**2a.** Ningún trabajo coincide: se informa.", "**4a.** El actor abre un trabajo que no le corresponde, por ejemplo con un enlace: se niega el acceso.", "**4b.** Después de la última sesión, el cliente ve los cuidados y sube fotos de la cicatrización (RF13.6, RF13.7; trabajo futuro)."]),
    ]
    for nombre, cab, flujo, alts in cus:
        D.p(f"**{nombre}**", keep=True, after=2)
        D.p(cab, size=9.5, color=GRIS, after=3, keep=True)
        D.pasos(flujo)
        D.p("Flujos alternativos:", size=10, after=1, keep=True)
        D.bullets(alts)

    D.h2("3.7 Validación de los requerimientos")
    D.p("Los requerimientos se validaron de dos formas, como propone Sommerville (capítulo 7): una revisión del equipo con los cinco criterios de validación y una revisión con el estudio.")
    D.tabla(["Criterio", "Hallazgos y correcciones"], [
        ["Validez", "Cada RF se traza a un hallazgo de la entrevista o a una necesidad de los actores (capítulo 8). No hay requerimientos sin origen"],
        ["Consistencia", "RF12 (el dueño fija el abono) chocaba con RF02 (el tatuador lo fija): se resolvió con un mínimo del dueño que el tatuador puede subir. RF11 (agenda común) chocaba con la privacidad: los tatuadores solo ven el horario ocupado de las sesiones ajenas"],
        ["Completitud", "Faltaban cuatro funciones: la aceptación de la cotización (RF15 y CU15), el registro de clientes (RF14), la consulta del estado por el cliente (RF13.3) y las cuentas del personal (RF12.3)"],
        ["Realismo", "El prototipo se limita al flujo principal. Pagos en línea, redes sociales y notificaciones quedan fuera"],
        ["Verificabilidad", "Todos los RNF tienen criterio de verificación. \"Que sea simple\" se reescribió como tres pasos y 360 px (RNF03), y \"revisar rápido desde el teléfono\" como menos de 3 s con 4G (RNF05)"],
    ], anchos=[3, 13.5], tam=9, primera_negrita=True)
    D.p("**Validación con el estudio.** Se hizo el 15 de octubre de 2026 con Juan Pablo, en una reunión en línea grabada con su autorización, con la pauta del anexo B. Confirmó 11 de los 15 requerimientos del usuario, pidió cambios en 4 y aportó las reglas que faltaban:")
    D.tabla(["Requerimiento", "Cambio pedido por el estudio"], [
        ["RF03", "Que el cliente suba el comprobante y que el tatuador, además de la recepción, pueda validarlo, porque muchos pagos llegan de noche o en fin de semana"],
        ["RF07", "Mostrar solo bloques donde quepa la sesión. Al recorrer CU07 detectó que el cliente quedaba esperando que alguien registrara su abono; ahora sube el comprobante al reservar y la hora queda prerreservada (nuevo CU18)"],
        ["RF08", "El tatuador también debe poder cancelar o reagendar, por ejemplo si se enferma o una sesión se alarga"],
        ["RF10", "El cliente sube la foto de la cicatrización desde su ficha, junto a los cuidados, para que el tatuador decida si cierra el trabajo o agenda un retoque"],
        ["Reglas", "Abono mínimo de $20.000 fijado por el dueño (RF02.2, RF12.1, RN05); plazo de 48 horas y un reagendamiento por abono (RN06); hasta dos rondas de ajustes (RN12); conservación de consentimientos ante la Seremi de Salud (RNF08)"],
    ], anchos=[2.6, 13.9], tam=9, primera_negrita=True)
    D.p("Todos los cambios quedaron incorporados en las secciones anteriores y registrados en el control de cambios (anexo E). El detalle de las respuestas está en el anexo C.")
