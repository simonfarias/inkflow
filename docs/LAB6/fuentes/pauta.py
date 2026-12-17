# Pauta para la presentación presencial del LAB6, a partir de las notas del deck. Uso: python pauta.py <repo>
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from docgen import *
from pptx import Presentation
REPO = sys.argv[1]
P = Presentation(os.path.join(REPO, "docs", "LAB6", "InkFlow_L6_presentacion.pptx"))
D = Doc()
D.encabezado("InkFlow · Pauta de la presentación del LAB6")
D.p("FUNDAMENTOS DE INGENIERÍA DE SOFTWARE · LABORATORIO 6", size=9, color=ROJO, after=2)
p = D.d.add_paragraph(); r = p.add_run("Pauta de la presentación"); r.font.name = F_TIT; r.font.size = Pt(26); r.bold = True
D.p("Presencial, jueves 17 de diciembre de 2026. Simón Farías · Franklin Miranda", size=11, color=GRIS)
D.p("**Duración objetivo: 8 minutos** (máximo 10), para que sobre margen si hay preguntas o algo se demora. Son 13 diapositivas; los mismos puntos están en las notas del PowerPoint (`docs/LAB6/InkFlow_L6_presentacion.pptx`). Son puntos de apoyo: decirlos con palabras propias, no leerlos.", size=10)
D.p("**Si el tiempo se acorta:** saltar la diapositiva 7 (resultados; los números ya se dijeron en la 2) y decir solo el primer punto de la 10. No saltar la 9 ni la 12: muestran el ciclo de corrección y la trazabilidad, que son lo que más pesa en la rúbrica.", size=10)
filas = []
for i, s in enumerate(P.slides, 1):
    cab, *puntos = s.notes_slide.notes_text_frame.text.split("\n")
    titulo = "Portada" if i == 1 else next(sh.text_frame.text.strip() for sh in s.shapes if sh.has_text_frame and sh.text_frame.text.strip() and sh.top < 914400 * 1.1 and sh.width > 914400 * 5)
    filas.append([f"**{i}**", [f"**{titulo}**", cab], [x.lstrip("• ") for x in puntos]])
D.tabla(["N.º", "Diapositiva, quién y cuándo", "Puntos que decir"], filas, anchos=[0.8, 4.6, 11.1], tam=9.5)

D.h2("Antes de entrar")
D.bullets([
    "Llevar el .pptx y el PDF del documento final en un pendrive y en el correo, por si el computador de la sala no abre el archivo.",
    "Abrir la presentación antes y revisar que se vean las capturas y los dos gráficos (diapositivas 5 a 8).",
    "Tener a mano el PDF del documento final abierto en el capítulo 8 (matriz), por si piden ver una fila.",
    "Ensayar una vez con cronómetro: cada uno debería quedar cerca de 4 minutos.",
])

D.h2("Preguntas probables y cómo responderlas")
D.tabla(["Pregunta", "Respuesta corta"], [
    ["¿Por qué Playwright?", "Corre en Java dentro de la misma suite de JUnit, descarga su propio navegador y puede limitar la red a 4G, que necesitábamos para medir el RNF05."],
    ["¿Cómo prueban que no se reserve dos veces la misma hora?", "Dos hilos parten a la vez (CountDownLatch) y piden el mismo bloque; uno debe reservar y el otro recibir el aviso, y en la base queda una sola sesión vigente. Se repite 5 veces y también corre en PostgreSQL. La protección es la transacción con bloqueo más un índice único."],
    ["¿Por qué el prototipo usa H2 si producción es PostgreSQL?", "H2 permite correrlo sin instalar nada. Para no quedarnos con la duda, la suite de unidad e integración corre también contra PostgreSQL 16 embebido: 161 de 161."],
    ["¿Qué cobertura tienen?", "No medimos cobertura de líneas. Medimos cobertura de requerimientos: cada RF implementado y cada RNF tiene al menos un caso, y la matriz del capítulo 8 lo muestra fila por fila."],
    ["¿Cómo priorizaron los riesgos?", "Probabilidad por impacto. Los de impacto alto son los que tocan dinero, datos de salud, privacidad o dejan al cliente sin su hora. Esos se prueban en tres niveles."],
    ["¿Por qué cambiaron el RNF03 si ya se cumplía?", "Se cumplía como estaba escrito (sin desplazamiento horizontal), pero al medir vimos controles de 26 px que provocan toques fallidos. Refinamos el criterio de verificación a 44 px y lo dejamos en el control de cambios, con su motivo."],
    ["¿Por qué RNF08 no está verificado?", "Depende del consentimiento informado (RF09), que no está en el alcance del prototipo. Está especificado y es el segundo de la lista de trabajo futuro."],
    ["¿Y las pruebas en celulares reales?", "Se hicieron con la pauta del anexo B (contar lo que salió). Si alguna quedó pendiente, decirlo tal cual: está marcada así en el plan y en el documento."],
    ["¿Qué es el reloj fijo?", "Las pruebas usan un reloj que siempre marca el lunes 7 de diciembre de 2026 a las 10:00, así la regla de 48 horas da el mismo resultado cualquier día que se corran."],
    ["¿Cómo se corre todo?", "./mvnw test (unos 40 segundos). Los comandos están en el README y en el anexo F."],
], anchos=[4.8, 11.7], tam=9.5)

D.h2("Si piden una demostración")
D.p("En el computador con el repositorio, abrir una terminal en la carpeta `inkflow` y correr una sola clase de pruebas de sistema, que termina en menos de un minuto:", size=10)
D.codigo("./mvnw test -Dtest=FlujoReservaSistemaTest")
D.p("O levantar la aplicación con `./mvnw spring-boot:run`, abrir http://localhost:8080 en modo celular y entrar con una cuenta de demostración del README (contraseña inkflow123). Si no hay computador propio, las capturas de las diapositivas 5 y 6 son de esas mismas pruebas.", size=10)
salida = os.path.join(REPO, "docs", "LAB6", "Pauta_presentacion_LAB6_InkFlow.docx")
D.guardar(salida); print("ok", salida)
