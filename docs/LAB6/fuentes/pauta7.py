# Pauta de la presentación final (LAB7), a partir de las notas del deck. Uso: python pauta7.py <repo>
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from docgen import *
from pptx import Presentation
REPO = sys.argv[1]
P = Presentation(os.path.join(REPO, "docs", "LAB7", "InkFlow_L7_presentacion_final.pptx"))
D = Doc()
D.encabezado("InkFlow · Pauta de la presentación final (LAB7)")
D.p("FUNDAMENTOS DE INGENIERÍA DE SOFTWARE · PRESENTACIÓN FINAL", size=9, color=ROJO, after=2)
p = D.d.add_paragraph(); r = p.add_run("Pauta de la presentación final"); r.font.name = F_TIT; r.font.size = Pt(26); r.bold = True
D.p("Presencial, jueves 17 de diciembre de 2026. Simón Farías · Franklin Miranda", size=11, color=GRIS)
D.p("**Lo que pide el enunciado del LAB7:** exposición de 12 a 15 minutos con el ciclo completo (problema, requerimientos, diseño, implementación y pruebas), justificación de 2 o 3 decisiones clave con sus alternativas descartadas, participación equilibrada y una ronda de preguntas de 5 a 8 minutos, en la que cualquiera de los dos puede tener que responder sobre cualquier parte.", size=10)
D.p("**Duración objetivo: 13 min 30 s.** 17 diapositivas, unos 6 min 45 s para cada uno. Los puntos de cada diapositiva están también en las notas del PowerPoint (`docs/LAB7/InkFlow_L7_presentacion_final.pptx`). Son puntos de apoyo: decirlos con palabras propias, no leerlos.", size=10)
D.p("**Si el tiempo se acorta:** saltar la 13 (prueba de sistema) y decir solo el primer punto de la 7 y de la 8. No saltar las decisiones (6, 10 y 11), la 15 (defecto) ni la 16 (trazabilidad).", size=10)
filas = []
for i, s in enumerate(P.slides, 1):
    cab, *puntos = s.notes_slide.notes_text_frame.text.split("\n")
    titulo = "Portada" if i == 1 else next(sh.text_frame.text.strip() for sh in s.shapes if sh.has_text_frame and sh.text_frame.text.strip() and sh.top < 914400 * 1.1 and sh.width > 914400 * 5)
    filas.append([f"**{i}**", [f"**{titulo}**", cab], [x.lstrip("• ") for x in puntos]])
D.tabla(["N.º", "Diapositiva, quién y cuándo", "Puntos que decir"], filas, anchos=[0.8, 4.6, 11.1], tam=9.5)

D.h2("Antes de entrar")
D.bullets([
    "Llevar el .pptx y el PDF del documento final en un pendrive y en el correo, por si el computador de la sala no abre el archivo.",
    "Abrir la presentación antes y revisar que se vean los diagramas y las capturas.",
    "Ensayar una vez con cronómetro. Si pasa de 15 minutos, recortar según lo indicado arriba.",
    "Cada uno debe repasar las diapositivas que presenta el otro: el enunciado pide comprensión individual de todo el ciclo.",
])

D.h2("Preguntas probables y cómo responderlas")
D.tabla(["Pregunta", "Respuesta corta"], [
    ["¿Cómo levantaron los requerimientos?", "Entrevista semiestructurada a Juan Pablo, tatuador de Alter Ego, el 29 de septiembre (14 hallazgos), más la experiencia de uno de nosotros como cliente. Después validamos el ERS con él el 15 de octubre: confirmó 11 RF, cambió 4 y aportó reglas."],
    ["¿Diferencia entre requerimiento funcional, no funcional y regla de negocio?", "RF: lo que el sistema hace (reservar una sesión). RNF: cómo debe hacerlo, con un criterio medible (cargar en menos de 3 s con 4G). Regla de negocio: una política del estudio que el sistema respeta (se pierde el abono si se cancela con menos de 48 h)."],
    ["¿Qué modelo de proceso siguieron?", "Respondan lo que efectivamente hicieron. Por ejemplo: un proceso incremental guiado por los laboratorios, donde cada entrega dejó un producto revisable que se corrigió en la siguiente (el control de cambios L1→L6 lo muestra), con el liderazgo alternado entre los dos."],
    ["¿Por qué capas y no microservicios?", "Para dos personas y un estudio pequeño, los microservicios repiten la seguridad en cada servicio y obligan a usar transacciones distribuidas para la reserva. Con capas, un solo filtro de seguridad y una transacción local bastan."],
    ["¿Cómo evitan la reserva doble?", "El servicio bloquea la fila del bloque dentro de una transacción, y además hay un índice único sobre la sesión vigente de cada bloque. Lo probamos con dos hilos que reservan a la vez (5 repeticiones), en PostgreSQL y en el navegador."],
    ["¿Qué es cohesión y acoplamiento? ¿Dónde lo aplicaron?", "Cohesión: que cada clase tenga una sola responsabilidad. Acoplamiento: cuántas clases conoce cada una. Ejemplos: dividimos Consentimiento y CuestionarioSalud (cohesión) y el controlador de reservas pasó a depender solo de un servicio (acoplamiento)."],
    ["¿Qué patrones usaron?", "MVC (controladores y vistas), capa de servicios como fachada por caso de uso, repositorio para la persistencia, y GRASP experto (Trabajo calcula el saldo) y creador (Trabajo crea sus sesiones y abonos)."],
    ["¿Por qué H2 en el prototipo si producción es PostgreSQL?", "H2 permite correrlo sin instalar nada. Para no quedarnos con la duda, la suite de unidad e integración corre también contra PostgreSQL 16 embebido: 161 de 161."],
    ["¿Qué cobertura tienen?", "No medimos cobertura de líneas. Medimos cobertura de requerimientos: cada RF implementado y cada RNF tiene al menos un caso, y la matriz del capítulo 8 del documento lo muestra fila por fila."],
    ["¿Diferencia entre verificación y validación?", "Verificación: ¿lo construimos bien?, contra la especificación (las 175 pruebas). Validación: ¿construimos lo correcto?, con el cliente (la validación del ERS con Juan Pablo y el recorrido en celulares)."],
    ["¿Por qué cambiaron el RNF03 si ya se cumplía?", "Se cumplía como estaba escrito (sin desplazamiento horizontal), pero al medir vimos controles de 26 px que provocan toques fallidos. Refinamos el criterio a 44 px y lo dejamos en el control de cambios, con su motivo."],
    ["¿Por qué solo 8 de 15 RF?", "El enunciado del LAB5 pedía una porción representativa. Elegimos el flujo que resolvía el problema principal de la entrevista. Los otros 7 están especificados y modelados, y ordenados por dependencia."],
    ["¿Qué harían distinto?", "Medir antes los RNF de usabilidad (el defecto de 44 px habría salido en el diseño) y escribir las pruebas de sistema junto con cada pantalla, no al final."],
], anchos=[4.8, 11.7], tam=9.5)

D.h2("Si piden una demostración")
D.p("En el computador con el repositorio, abrir una terminal en la carpeta `inkflow` y levantar la aplicación con `./mvnw spring-boot:run`. Abrir http://localhost:8080 en modo celular y entrar con una cuenta de demostración del README (contraseña inkflow123). Otra opción, que termina en unos 20 segundos, es correr una clase de pruebas de sistema:", size=10)
D.codigo("./mvnw test -Dtest=FlujoReservaSistemaTest")
salida = os.path.join(REPO, "docs", "LAB7", "Pauta_presentacion_final_LAB7_InkFlow.docx")
D.guardar(salida); print("ok", salida)
