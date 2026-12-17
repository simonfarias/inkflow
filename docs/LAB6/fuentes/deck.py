# Presentación del video del LAB6 (python-pptx). Uso: python deck.py <repo>
import sys, os
from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE, MSO_CONNECTOR
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.chart.data import CategoryChartData
from pptx.enum.chart import XL_CHART_TYPE, XL_LABEL_POSITION
from PIL import Image

REPO = sys.argv[1]
EV = os.path.join(REPO, "docs", "LAB6", "evidencia")
TINTA = RGBColor(0x17, 0x17, 0x17); ROJO = RGBColor(0xC6, 0x28, 0x28); GRIS = RGBColor(0x6B, 0x6B, 0x6B)
CLARO = RGBColor(0xF2, 0xF2, 0xF2); ROSA = RGBColor(0xFB, 0xE9, 0xE9); BLANCO = RGBColor(0xFF, 0xFF, 0xFF)
TIT, TXT = "Cambria", "Calibri"
PIE = "InkFlow · Laboratorio 6: pruebas y documentación final"

P = Presentation(); P.slide_width, P.slide_height = Inches(13.333), Inches(7.5)
VACIA = P.slide_layouts[6]
n_slide = [0]


def caja(s, x, y, w, h, fill=None, line=None, forma=MSO_SHAPE.RECTANGLE):
    sh = s.shapes.add_shape(forma, Inches(x), Inches(y), Inches(w), Inches(h))
    if fill is None:
        sh.fill.background()
    else:
        sh.fill.solid(); sh.fill.fore_color.rgb = fill
    if line is None:
        sh.line.fill.background()
    else:
        sh.line.color.rgb = line; sh.line.width = Pt(1)
    sh.shadow.inherit = False
    return sh


def texto(s, x, y, w, h, partes, tam=14, color=TINTA, font=TXT, bold=False, align=PP_ALIGN.LEFT, anchor=MSO_ANCHOR.TOP, italic=False, esp=0):
    """partes: str o lista de párrafos; cada párrafo str o lista de (texto, dict)."""
    tb = s.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = tb.text_frame; tf.word_wrap = True
    tf.margin_left = tf.margin_right = Inches(0.02); tf.margin_top = tf.margin_bottom = Inches(0.02)
    tf.vertical_anchor = anchor
    if isinstance(partes, str):
        partes = [partes]
    for i, par in enumerate(partes):
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.alignment = align
        if esp:
            p.space_after = Pt(esp)
        runs = par if isinstance(par, list) else [(par, {})]
        for t, st in runs:
            r = p.add_run(); r.text = t
            f = r.font; f.name = st.get("font", font); f.size = Pt(st.get("tam", tam))
            f.bold = st.get("bold", bold); f.italic = st.get("italic", italic)
            f.color.rgb = st.get("color", color)
    return tb


def nueva(titulo=None, oscura=False):
    s = P.slides.add_slide(VACIA)
    n_slide[0] += 1
    if oscura:
        caja(s, 0, 0, 13.333, 7.5, fill=TINTA)
    else:
        texto(s, 0.45, 7.05, 8, 0.3, PIE, tam=8, color=GRIS)
        texto(s, 12.3, 7.05, 0.6, 0.3, str(n_slide[0]), tam=8, color=GRIS, align=PP_ALIGN.RIGHT)
    if titulo:
        texto(s, 0.45, 0.32, 12.4, 0.7, titulo, tam=26, font=TIT, bold=True, color=BLANCO if oscura else TINTA)
    return s


def notas(s, quien, t):
    s.notes_slide.notes_text_frame.text = quien + "\n" + t


def circulo(s, x, y, d, num, fill=ROJO, tam=14):
    c = caja(s, x, y, d, d, fill=fill, forma=MSO_SHAPE.OVAL)
    tf = c.text_frame; tf.margin_left = tf.margin_right = 0
    p = tf.paragraphs[0]; p.alignment = PP_ALIGN.CENTER
    r = p.add_run(); r.text = str(num); r.font.size = Pt(tam); r.font.bold = True; r.font.color.rgb = BLANCO; r.font.name = TXT
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    return c


def flecha(s, x1, y1, x2, y2, color=GRIS):
    l = s.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, Inches(x1), Inches(y1), Inches(x2), Inches(y2))
    l.line.color.rgb = color; l.line.width = Pt(1.25)
    ln = l.line._get_or_add_ln()
    from pptx.oxml.ns import qn
    from lxml import etree
    te = etree.SubElement(ln, qn("a:tailEnd")); te.set("type", "triangle")
    return l


def captura(s, nombre, x, y, h_max, ancho=None, recorte=740):
    """Captura de celular recortada a la primera pantalla (360 × recorte px)."""
    ruta = os.path.join(EV, nombre)
    im = Image.open(ruta)
    if im.height > recorte:
        import tempfile; tmp = os.path.join(tempfile.gettempdir(), "inkflow_" + nombre)
        im.crop((0, 0, im.width, recorte)).save(tmp); ruta = tmp; im = Image.open(ruta)
    h = h_max; w = h * im.width / im.height
    pic = s.shapes.add_picture(ruta, Inches(x), Inches(y), Inches(w), Inches(h))
    pic.line.color.rgb = RGBColor(0xBD, 0xBD, 0xBD); pic.line.width = Pt(0.75)
    return w


def tabla(s, x, y, w, cab, filas, anchos, tam=11, alto=0.38):
    t = s.shapes.add_table(len(filas) + 1, len(cab), Inches(x), Inches(y), Inches(w), Inches(alto * (len(filas) + 1))).table
    tot = sum(anchos)
    for i, a in enumerate(anchos):
        t.columns[i].width = Inches(w * a / tot)
    for r in range(len(filas) + 1):
        for c in range(len(cab)):
            cel = t.cell(r, c)
            val = cab[c] if r == 0 else filas[r - 1][c]
            cel.fill.solid(); cel.fill.fore_color.rgb = TINTA if r == 0 else (CLARO if r % 2 == 0 else BLANCO)
            tf = cel.text_frame; tf.word_wrap = True
            cel.margin_left = cel.margin_right = Inches(0.08); cel.margin_top = cel.margin_bottom = Inches(0.04)
            p = tf.paragraphs[0]; p.text = ""
            rojo = isinstance(val, tuple)
            if rojo:
                val = val[0]
            run = p.add_run(); run.text = val
            run.font.size = Pt(tam); run.font.name = TXT
            run.font.bold = (r == 0) or rojo or (c == 0)
            run.font.color.rgb = BLANCO if r == 0 else (ROJO if rojo else TINTA)
    return t


# ---------------------------------------------------------------- 1 portada
s = nueva(oscura=True)
texto(s, 0.6, 0.75, 10, 0.3, "F U N D A M E N T O S   D E   I N G E N I E R Í A   D E   S O F T W A R E   ·   L A B O R A T O R I O   6", tam=9, color=ROJO)
texto(s, 0.6, 2.0, 9, 1.1, "InkFlow", tam=54, font=TIT, bold=True, color=BLANCO)
texto(s, 0.6, 3.2, 9, 0.5, "Pruebas, evidencia de ejecución y documentación técnica final", tam=20, color=BLANCO)
texto(s, 0.6, 3.8, 9, 0.4, "Del problema del estudio a la prueba que demuestra que está resuelto", tam=13, color=ROJO, italic=True)
c = circulo(s, 10.1, 2.05, 1.9, "L6", tam=30)
texto(s, 0.6, 6.15, 9, 0.6, ["Simón Farías · Franklin Miranda", "USACH · Vespertino · Segundo semestre 2026 · Prof. Joaquín Macías"], tam=10, color=RGBColor(0xDD, 0xDD, 0xDD))
notas(s, "Simón (0:00 – 0:25)", "Hola, somos Simón Farías y Franklin Miranda, y este es el laboratorio 6 de InkFlow, el sistema de gestión para el estudio de tatuajes Alter Ego. En este laboratorio completamos el plan de pruebas, lo ejecutamos, corregimos los defectos que encontró y juntamos los seis laboratorios en un solo documento técnico.")

# ---------------------------------------------------------------- 2 qué entregamos
s = nueva("Qué entregamos en el LAB6")
bloques = [
    ("1", "Plan de pruebas completo", ["Cuatro niveles: unidad, integración, sistema y manual", "Casos priorizados por riesgo", "Cada caso trazado a su RF, RNF o flujo alternativo"], "docs/LAB6/plan-de-pruebas.md"),
    ("2", "Evidencia de ejecución", ["175 pruebas automáticas, 0 fallas", "También en PostgreSQL 16: 161 de 161", "3 defectos encontrados, corregidos y reejecutados"], "docs/LAB6/evidencia/"),
    ("3", "Documento técnico final", ["L1 a L6 reescritos en un solo hilo", "Matriz de punta a punta: hallazgo → RF → CU → clase → código → prueba", "72 páginas, en Word y PDF"], "docs/LAB6/InkFlow_Documento_Tecnico_Final"),
]
for i, (n, t, items, ruta) in enumerate(bloques):
    x = 0.5 + i * 4.15
    caja(s, x, 1.45, 3.9, 4.6, fill=CLARO)
    circulo(s, x + 0.3, 1.75, 0.55, n)
    texto(s, x + 0.3, 2.5, 3.4, 0.5, t, tam=18, bold=True)
    texto(s, x + 0.3, 3.15, 3.35, 2.2, ["•  " + it for it in items], tam=13, esp=8)
    texto(s, x + 0.3, 5.5, 3.4, 0.4, ruta, tam=9, color=GRIS, font="Consolas")
texto(s, 0.5, 6.35, 12, 0.4, "El repositorio es el entregable: el código, las pruebas, la evidencia y el documento están en github.com/simonfarias/inkflow", tam=12, color=ROJO, italic=True)
notas(s, "Simón (0:25 – 1:15)", "El laboratorio tiene tres entregables. Primero, el plan de pruebas completo: parte del esbozo del LAB5 y ahora tiene cuatro niveles, unidad, integración, sistema y pruebas manuales, con cada caso priorizado según el riesgo que cubre y trazado al requerimiento que prueba. Segundo, la evidencia: ciento setenta y cinco pruebas automáticas que pasan, las mismas pruebas corriendo también sobre PostgreSQL, y tres defectos que encontramos, corregimos y volvimos a probar. Y tercero, el documento técnico final, que no adjunta los laboratorios anteriores, sino que los reescribe como un solo documento, con una matriz que sigue cada requerimiento desde la entrevista hasta su prueba.")

# ---------------------------------------------------------------- 3 niveles
s = nueva("Cuatro niveles: cada uno encuentra lo que el anterior no ve")
niveles = [
    ("Unidad", "75", "Reglas del dominio sin base de datos: estados, saldo, plazo de 48 h, superposición, archivos y valores límite", "JUnit 5 + AssertJ", 5.2),
    ("Integración", "86", "Cada caso de uso por sus servicios, con Spring, la base de datos y la concurrencia; cada pantalla para su rol", "Spring Boot Test · H2 y PostgreSQL 16", 6.4),
    ("Sistema", "14", "La aplicación completa en un navegador real a 360 px: flujos entre roles, seguridad, celular y 4G", "Playwright + Chromium", 7.6),
    ("Manual", "3", "Recorrido a 360 px y celulares reales, Android e iPhone", "Pauta para celulares", 8.8),
]
for i, (n, cant, que, herr, ancho) in enumerate(niveles):
    y = 1.4 + i * 1.3
    x = (13.333 - ancho) / 2 - 1.2
    caja(s, x, y, ancho, 1.1, fill=TINTA if i == 2 else CLARO)
    col = BLANCO if i == 2 else TINTA
    texto(s, x + 0.2, y + 0.1, 1.9, 0.9, [[(n, {"bold": True, "tam": 16, "color": col})], [(cant + " casos" if i == 3 else cant + " pruebas", {"tam": 12, "color": ROJO if i != 2 else RGBColor(0xFF, 0x8A, 0x80), "bold": True})]], tam=14)
    texto(s, x + 2.1, y + 0.12, ancho - 2.3, 0.9, [[(que, {"tam": 11.5, "color": col})], [(herr, {"tam": 9.5, "color": GRIS if i != 2 else RGBColor(0xBB, 0xBB, 0xBB), "italic": True})]])
caja(s, 10.55, 1.4, 2.35, 5.0, fill=ROSA)
texto(s, 10.7, 1.55, 2.1, 4.8, [[("Ejemplo real", {"bold": True, "color": ROJO, "tam": 13})], [("DEF-02 pasó por 161 pruebas de unidad e integración.", {"tam": 12})], [("Solo lo encontró el navegador, porque es el único nivel que llena el formulario como una persona.", {"tam": 12})]], esp=10)
notas(s, "Franklin (1:15 – 2:10)", "Seguimos los niveles de Sommerville. Las pruebas de unidad revisan las reglas del dominio sin base de datos: el saldo, los estados del trabajo, el plazo de cuarenta y ocho horas. Las de integración prueban cada caso de uso a través de los servicios, con Spring y la base de datos real, incluida la concurrencia. Lo nuevo de este laboratorio son las pruebas de sistema: un navegador Chromium real, con pantalla de celular, abre la aplicación y la recorre como lo haría cada persona del estudio. Y arriba, las pruebas manuales en celulares reales. Cada nivel encuentra cosas distintas, y lo comprobamos: un defecto pasó por ciento sesenta y una pruebas de unidad e integración, y solo lo detectó el navegador.")

# ---------------------------------------------------------------- 4 riesgo
s = nueva("Priorizamos por riesgo: lo que más cuesta, más se prueba")
tabla(s, 0.5, 1.35, 8.3, ["Riesgo", "Impacto si falla", "Prioridad", "Niveles"], [
    ["R1 · Dos clientes con la misma hora", "Un cliente llega y no hay sesión", ("Alta",), "U · I · S · PostgreSQL"],
    ["R2 · Abono o saldo mal calculados", "Dinero y confianza del cliente", ("Alta",), "U · I · S"],
    ["R3 · Alguien ve el cuestionario de salud", "Datos sensibles (Ley 21.719)", ("Alta",), "I · S"],
    ["R4 · Un usuario ve trabajos ajenos", "Privacidad y abonos", ("Alta",), "I · S"],
    ["R5 · Un flujo principal se corta", "El estudio vuelve a WhatsApp", ("Alta",), "I · S"],
    ["R6 a R8 · Base, datos de entrada, celular", "Medio", "Media", "U · I · S"],
    ["R9, R10 · Tiempos, búsqueda", "Bajo", "Baja", "S o I"],
], [3.4, 2.7, 1.1, 1.8], tam=11, alto=0.5)
caja(s, 9.2, 1.35, 3.65, 4.95, fill=CLARO)
texto(s, 9.4, 1.5, 3.3, 4.7, [[("Cómo se usa la prioridad", {"bold": True, "tam": 15})],
    [("1. Profundidad: ", {"bold": True, "color": ROJO}), ("los riesgos altos se prueban en tres niveles; los bajos, en uno.", {})],
    [("2. Orden: ", {"bold": True, "color": ROJO}), ("si hay que elegir, se corren primero los casos de prioridad alta.", {})],
    [("3. Defectos: ", {"bold": True, "color": ROJO}), ("heredan la prioridad del riesgo y se corrigen en ese orden.", {})]], tam=12.5, esp=12)
texto(s, 0.5, 6.45, 12, 0.4, "Probabilidad × impacto. 51 casos de unidad e integración: 32 de prioridad alta, 16 media y 3 baja", tam=12, color=ROJO, italic=True)
notas(s, "Franklin (2:10 – 3:00)", "No todos los errores cuestan lo mismo, así que priorizamos los casos según el riesgo, combinando la probabilidad de que algo falle con el impacto si falla. Los cinco riesgos de prioridad alta tocan lo que más le importa al estudio: que dos clientes queden con la misma hora, que un abono se pierda o se conserve cuando no corresponde, que alguien vea datos de salud o trabajos que no son suyos, y que un flujo principal se corte. Esos riesgos tienen pruebas en los tres niveles automáticos, y el de la hora doble además corre en PostgreSQL. Los de prioridad baja, como los tiempos de carga, tienen un solo nivel.")

# ---------------------------------------------------------------- 5 sistema: flujo
s = nueva("Prueba de sistema: tres personas, un navegador cada una")
pasos = [("CP-SIS-03a_subir_comprobante.png", "1. Camila elige hora y sube el comprobante"),
         ("CP-SIS-03b_prerreservada.png", "2. La hora queda prerreservada"),
         ("CP-SIS-03c_comprobantes_por_validar.png", "3. Recepción valida el abono"),
         ("CP-SIS-03d_sesion_confirmada.png", "4. Sesión confirmada; saldo $560.000")]
for i, (img, pie) in enumerate(pasos):
    x = 0.65 + i * 3.15
    captura(s, img, x, 1.3, 4.6)
    texto(s, x - 0.2, 6.0, 2.6, 0.6, pie, tam=11, align=PP_ALIGN.CENTER, bold=(i == 3))
    if i < 3:
        flecha(s, x + 2.3, 3.6, x + 2.95, 3.6, color=ROJO)
texto(s, 0.5, 6.6, 12.3, 0.35, "CP-SIS-03 · RF07, RF03, RN05 · CU07 → CU16 → CU18 → CU03 · cada captura la toma la propia prueba", tam=11, color=ROJO, italic=True)
notas(s, "Simón (3:00 – 3:50)", "Así se ve una prueba de sistema. Esta es la CP-SIS-03, que recorre la reserva completa. La prueba entra como Camila, elige la primera hora libre de su manga, acepta las condiciones y sube un comprobante real. Comprueba que la hora quedó prerreservada. Después abre otro navegador como recepción, valida el abono y comprueba que la validación tomó dos pasos, como pide el RNF03. Y vuelve como Camila para verificar que la sesión quedó confirmada y que el saldo es quinientos sesenta mil pesos: cinco sesiones de ciento veinte mil, menos el abono de cuarenta mil. En total son catorce pruebas de sistema, y cada paso guarda una captura como evidencia.")

# ---------------------------------------------------------------- 6 sistema: seguridad y concurrencia
s = nueva("Lo que más riesgo tiene, probado de punta a punta")
casos = [("CP-SIS-06_hora_tomada.png", "R1 · RNF02", "Otro cliente tomó la hora mientras Camila confirmaba: el sistema avisa y la quita de la lista"),
         ("CP-SIS-07a_aviso_antes_de_cancelar.png", "R2 · RN06", "Antes de cancelar con 22 horas: \"pierdes el abono de $30.000\""),
         ("CP-SIS-11b_cuestionario_recepcion.png", "R3 · RNF01", "La recepción no puede abrir el cuestionario de salud: 403"),
         ("CP-SIS-12_trabajo_ajeno.png", "R4 · RNF04, RNF07", "Camila abre por URL el comprobante y la ficha de Diego: 403")]
for i, (img, tag, pie) in enumerate(casos):
    x = 0.65 + i * 3.15
    captura(s, img, x, 1.3, 4.3)
    texto(s, x - 0.2, 5.7, 2.65, 0.3, tag, tam=11, bold=True, color=ROJO, align=PP_ALIGN.CENTER)
    texto(s, x - 0.2, 6.0, 2.65, 0.9, pie, tam=10.5, align=PP_ALIGN.CENTER)
notas(s, "Simón (3:50 – 4:40)", "Los riesgos de prioridad alta también tienen su prueba de sistema. En la primera, dos clientes intentan la misma hora: Camila la elige, Diego la reserva antes, y cuando Camila confirma, el sistema le avisa que alguien la tomó y la saca de la lista. En la segunda, Diego cancela con veintidós horas de anticipación y el sistema le avisa, antes de confirmar, que pierde el abono. En la tercera, la recepción intenta abrir el cuestionario de salud y recibe acceso denegado, porque solo lo ven el tatuador asignado y el dueño. Y en la cuarta, Camila intenta abrir por URL el comprobante y la ficha de Diego, y también se le niega.")

# ---------------------------------------------------------------- 7 resultados
s = nueva("Resultados: todo pasa, en H2 y en PostgreSQL")
for i, (num, txt) in enumerate([("175", "pruebas automáticas con H2, incluidas las de sistema: 0 fallas, 0 errores"), ("161", "pruebas de unidad e integración contra PostgreSQL 16: 0 fallas"), ("40 s", "dura la suite completa, así que se corre entera antes de cada entrega")]):
    y = 1.5 + i * 1.55
    texto(s, 0.5, y, 2.4, 1.0, num, tam=48, font=TIT, bold=True, color=ROJO)
    texto(s, 2.9, y + 0.2, 3.3, 1.0, txt, tam=13)
cd = CategoryChartData()
cd.categories = ["Unidad", "Integración", "Sistema"]
cd.add_series("Pruebas", (75, 86, 14))
gf = s.shapes.add_chart(XL_CHART_TYPE.COLUMN_CLUSTERED, Inches(6.7), Inches(1.4), Inches(6.1), Inches(4.6), cd)
ch = gf.chart; ch.has_legend = False
ch.has_title = True; ch.chart_title.text_frame.text = "Pruebas automáticas por nivel"
ch.chart_title.text_frame.paragraphs[0].runs[0].font.size = Pt(13); ch.chart_title.text_frame.paragraphs[0].runs[0].font.name = TIT
pl = ch.plots[0]; pl.gap_width = 70
pl.series[0].format.fill.solid(); pl.series[0].format.fill.fore_color.rgb = ROJO
pl.has_data_labels = True; pl.data_labels.font.size = Pt(14); pl.data_labels.font.bold = True; pl.data_labels.position = XL_LABEL_POSITION.OUTSIDE_END
ch.value_axis.visible = False; ch.value_axis.has_major_gridlines = False
ch.category_axis.tick_labels.font.size = Pt(12)
texto(s, 0.5, 6.35, 12.3, 0.45, "Reloj fijo (lunes 7 de diciembre, 10:00) y una base nueva por prueba: el resultado no depende del día ni del orden", tam=12, color=ROJO, italic=True)
notas(s, "Franklin (4:40 – 5:20)", "Los resultados: con la base H2, las ciento setenta y cinco pruebas pasan, sin fallas ni errores. Y como el prototipo corre sobre H2 pero producción usa PostgreSQL, levantamos un PostgreSQL dieciséis embebido y corrimos ahí las ciento sesenta y una pruebas de unidad e integración: también pasan todas, incluida la de concurrencia. La suite completa dura unos cuarenta segundos. Todas usan un reloj fijo, así que los plazos de cuarenta y ocho horas dan lo mismo cualquier día que se corran.")

# ---------------------------------------------------------------- 8 RNF medidos
s = nueva("Los requerimientos no funcionales, medidos")
cd = CategoryChartData()
cd.categories = ["Ficha (tatuador)", "Mi horario", "Lista", "Ficha (cliente)", "Elegir hora"]
cd.add_series("Máximo con 4G (ms)", (417, 422, 415, 405, 415))
gf = s.shapes.add_chart(XL_CHART_TYPE.BAR_CLUSTERED, Inches(0.5), Inches(1.75), Inches(6.6), Inches(4.0), cd)
ch = gf.chart; ch.has_legend = False; ch.has_title = False
pl = ch.plots[0]; pl.gap_width = 60
pl.series[0].format.fill.solid(); pl.series[0].format.fill.fore_color.rgb = ROJO
pl.has_data_labels = True; pl.data_labels.font.size = Pt(12); pl.data_labels.number_format = '0" ms"'; pl.data_labels.number_format_is_linked = False
va = ch.value_axis; va.maximum_scale = 3000; va.minimum_scale = 0; va.has_major_gridlines = True
va.major_gridlines.format.line.color.rgb = RGBColor(0xDD, 0xDD, 0xDD); va.tick_labels.font.size = Pt(10)
ch.category_axis.tick_labels.font.size = Pt(11); ch.category_axis.reverse_order = True
texto(s, 0.5, 1.2, 6.6, 0.5, [[("RNF05 · ", {"bold": True, "color": ROJO}), ("Carga con 4G y 15 trabajos por tatuador. Límite: 3.000 ms", {"bold": True})]], tam=14)
texto(s, 0.5, 5.8, 6.6, 0.8, "Red limitada al perfil \"4G lento\" (150 ms, 1,6 Mbps), sin caché, 5 cargas por pantalla. Sin límite, la misma carga toma 10 a 19 ms: el límite sí se aplicó.", tam=10.5, color=GRIS)
caja(s, 7.6, 1.2, 5.25, 5.4, fill=CLARO)
texto(s, 7.85, 1.35, 4.9, 0.5, [[("RNF03 · ", {"bold": True, "color": ROJO}), ("Uso en el celular, a 360 px", {"bold": True})]], tam=14)
for i, (num, txt) in enumerate([("22", "pantallas de 5 roles revisadas"), ("0", "con desplazamiento horizontal"), ("135", "controles de 135 miden 44 px o más"), ("2", "pasos para validar un abono; 3 para registrarlo")]):
    y = 2.0 + i * 1.12
    texto(s, 7.85, y, 1.5, 0.9, num, tam=36, font=TIT, bold=True, color=ROJO if i != 2 else TINTA)
    texto(s, 9.45, y + 0.2, 3.2, 0.8, txt, tam=13)
notas(s, "Franklin (5:20 – 6:10)", "Los requerimientos no funcionales los convertimos en pruebas con un resultado de sí o no. Para el RNF05, cargamos quince trabajos activos por tatuador, limitamos la red a 4G lento y medimos cinco veces cada pantalla. El peor caso fue cuatrocientos veintidós milisegundos, muy por debajo de los tres segundos. Para comprobar que el límite de red sí se aplicó, medimos también sin límite, y ahí la carga toma menos de veinte milisegundos. Para el RNF03, la prueba abre las veintidós pantallas de los cinco roles a trescientos sesenta píxeles, revisa que ninguna se desborde y mide cada botón, enlace y casilla: los ciento treinta y cinco miden al menos cuarenta y cuatro píxeles de alto. Pero eso fue después de corregir un defecto.")

# ---------------------------------------------------------------- 9 DEF-02
s = nueva("DEF-02: el ciclo de corrección completo")
etapas = [("Detecta", "CP-SIS-01 falla: \"Enviar cotización\" no hace nada"), ("Analiza", "step=\"1000\" cuenta desde min=\"1\": solo vale 1, 1.001, 2.001…"), ("Corrige", "step=\"1\" en Valor y Abono; el servidor sigue validando"), ("Reejecuta", "CP-SIS-01 y 02 pasan"), ("Regresión", "Suite completa: 175 de 175"), ("Previene", "La prueba revisa que el formulario no tenga campos inválidos")]
for i, (t, d) in enumerate(etapas):
    x = 0.45 + i * 2.1
    circulo(s, x + 0.7, 1.4, 0.6, i + 1)
    if i < 5:
        flecha(s, x + 1.4, 1.7, x + 2.7, 1.7)
    texto(s, x, 2.15, 2.0, 0.4, t, tam=14, bold=True, align=PP_ALIGN.CENTER)
    texto(s, x, 2.55, 2.0, 1.2, d, tam=10.5, align=PP_ALIGN.CENTER, color=GRIS)
caja(s, 0.5, 4.05, 7.6, 2.55, fill=TINTA)
texto(s, 0.75, 4.2, 7.2, 2.3, [[("Salida de la prueba", {"bold": True, "color": RGBColor(0xFF, 0x8A, 0x80), "tam": 12})],
    [("FlujoCotizacionSistemaTest.cotizacionDePuntaAPunta:48", {"font": "Consolas", "tam": 11, "color": BLANCO})],
    [("Expecting empty but was:", {"font": "Consolas", "tam": 11, "color": BLANCO})],
    [("[\"valor: Please enter a valid value. The two nearest", {"font": "Consolas", "tam": 11, "color": RGBColor(0xFF, 0x8A, 0x80)})],
    [("  valid values are 79001 and 80001.\"]", {"font": "Consolas", "tam": 11, "color": RGBColor(0xFF, 0x8A, 0x80)})]], esp=4)
caja(s, 8.4, 4.05, 4.45, 2.55, fill=ROSA)
texto(s, 8.6, 4.2, 4.1, 2.3, [[("Severidad alta", {"bold": True, "color": ROJO, "tam": 14})], [("Bloqueaba CU02: ningún trabajo podía pasar de Solicitado a Cotizado desde la pantalla.", {"tam": 12})], [("Las pruebas de servicio no lo veían porque envían la petición sin pasar por el formulario.", {"tam": 12})]], esp=8)
notas(s, "Simón (6:10 – 7:05)", "Este es el defecto más grave que encontramos, y muestra el ciclo completo de corrección. La primera vez que corrió la prueba CP-SIS-01, el tatuador escribía ochenta mil pesos, tocaba Enviar cotización y no pasaba nada. La prueba lo reportó así: el navegador decía que el valor no era válido, y que los más cercanos eran setenta y nueve mil uno y ochenta mil uno. La causa: el campo tenía paso de mil contado desde el mínimo uno, así que ningún precio redondo era válido. Lo corregimos en el formulario, volvimos a correr la prueba que falló, después la suite completa, y dejamos una verificación que revisa que el formulario no tenga campos inválidos antes de enviarlo. Era severidad alta, porque bloqueaba responder cotizaciones, y las pruebas de servicio no lo podían ver.")

# ---------------------------------------------------------------- 10 DEF-03 y registro
s = nueva("Registro de defectos: los tres cerrados")
tabla(s, 0.5, 1.35, 12.35, ["ID", "Defecto", "Encontrado por", "Severidad", "Corrección y reejecución"], [
    ["DEF-01", "\"Siguiente paso\" aparecía dos veces en la ficha", "Revisión manual (L5)", "Baja", "Guia.java devuelve solo la instrucción · 141 pruebas en verde"],
    ["DEF-02", "La cotización no se podía enviar con un precio redondo", "CP-SIS-01", ("Alta",), "step=\"1\" en Valor y Abono · 175 de 175"],
    ["DEF-03", "36 controles bajo 44 px: casilla de 26 px, \"Volver\" de 32 px", "CP-SIS-13", "Media", "Alto mínimo de 44 px en el CSS · 135 de 135 controles"],
], [0.9, 4.1, 1.9, 1.2, 4.3], tam=12, alto=0.62)
caja(s, 0.5, 4.2, 12.35, 2.35, fill=CLARO)
texto(s, 0.75, 4.35, 11.9, 2.1, [[("Lo que aprendimos de DEF-03", {"bold": True, "tam": 15})],
    [("El ERS pedía para RNF03 \"360 px sin desplazamiento horizontal\", y eso se cumplía desde el LAB5. Al medir, vimos que no bastaba: un control de 26 px provoca toques fallidos aunque la pantalla no se desborde.", {})],
    [("Refinamos el criterio de verificación con el mínimo de 44 px (Apple, Material Design, WCAG 2.5.5) y lo dejamos registrado en el control de cambios del documento.", {"color": ROJO})]], tam=13, esp=8)
notas(s, "Simón (7:05 – 7:45)", "En total registramos tres defectos y los tres están cerrados. El tercero lo encontró la prueba de celular: treinta y seis controles medían menos de cuarenta y cuatro píxeles, como la casilla para aceptar las condiciones, que medía veintiséis. Lo interesante es que el requerimiento se cumplía tal como estaba escrito, porque ninguna pantalla se desbordaba. Al medir nos dimos cuenta de que el criterio estaba incompleto, así que lo refinamos con el mínimo de cuarenta y cuatro píxeles y lo registramos en el control de cambios.")

# ---------------------------------------------------------------- 11 documento
s = nueva("El documento final: seis laboratorios, un solo hilo")
cadena = [("Problema", "Hallazgo de la entrevista", "L1"), ("Requerimiento", "RF, RNF y reglas", "L2"), ("Caso de uso", "CU01 a CU18", "L2"), ("Modelo y diseño", "Clases del L3 y del L4", "L3 · L4"), ("Código", "Servicio y pantalla", "L5"), ("Prueba", "CP de cada nivel", "L6")]
for i, (t, d, lab) in enumerate(cadena):
    x = 0.45 + i * 2.12
    caja(s, x, 1.4, 1.85, 1.45, fill=TINTA if i == 5 else CLARO)
    col = BLANCO if i == 5 else TINTA
    texto(s, x + 0.1, 1.5, 1.65, 1.3, [[(t, {"bold": True, "tam": 13, "color": col})], [(d, {"tam": 10.5, "color": col})], [(lab, {"tam": 10, "bold": True, "color": ROJO if i != 5 else RGBColor(0xFF, 0x8A, 0x80)})]], align=PP_ALIGN.CENTER, esp=3)
    if i < 5:
        flecha(s, x + 1.86, 2.12, x + 2.1, 2.12, color=ROJO)
tabla(s, 0.5, 3.3, 7.4, ["Capítulo", "Contenido"], [
    ["2 · 3", "Problema, contexto y ERS completo"], ["4 · 5", "Modelo UML, arquitectura, diseño e interfaz"], ["6", "Implementación del prototipo"],
    ["7", "Pruebas: niveles, riesgo, resultados y defectos"], ["8", "Trazabilidad de punta a punta"], ["9", "Estado final y trabajo futuro"]], [1.2, 6.2], tam=11.5, alto=0.42)
caja(s, 8.25, 3.3, 4.6, 2.95, fill=ROSA)
texto(s, 8.45, 3.45, 4.25, 2.7, [[("No es un anexo de anexos", {"bold": True, "tam": 14, "color": ROJO})],
    [("Cada capítulo dice qué recibe del anterior y qué le entrega al siguiente.", {})],
    [("Lo que cambió después de cada entrega ya está corregido, y el control de cambios dice por qué.", {})]], tam=12.5, esp=8)
texto(s, 0.5, 6.45, 12.3, 0.4, "72 páginas en Word y PDF · docs/LAB6/InkFlow_Documento_Tecnico_Final", tam=12, color=ROJO, italic=True)
notas(s, "Franklin (7:45 – 8:30)", "El tercer entregable es el documento técnico final. En vez de juntar los PDF de cada laboratorio, lo reescribimos como un solo documento que sigue una cadena: el problema que levantamos en la entrevista, los requerimientos que salieron de él, los casos de uso, las clases del modelo y del diseño, el código que las implementa y la prueba que lo verifica. Cada capítulo empieza diciendo qué recibe del anterior y qué le entrega al siguiente, y lo que cambió después de cada entrega ya está corregido, con su motivo en el control de cambios.")

# ---------------------------------------------------------------- 12 un ejemplo
s = nueva("Un requerimiento de punta a punta: RF07 Reservar sesión")
fila = [("Origen", "\"La hora queda reservada solo con abono\" y sesiones de duración variable", "Anexo A, hallazgos 3, 5 y 8; validación"),
        ("Requerimiento", "RF07.2: sin abono vigente, la hora queda prerreservada · RNF02: una reserva por hora", "Capítulo 3"),
        ("Caso de uso", "CU07, que incluye CU16 y extiende CU18 · flujo 6a: otro usuario tomó la hora", "Sección 3.6"),
        ("Modelo y diseño", "Trabajo.reservarSesion() decide confirmada o prerreservada · transacción con bloqueo e índice único", "Capítulos 4 y 5"),
        ("Código", "ServicioReserva.reservar() · columna única sesion.bloque_vigente", "Capítulo 6"),
        ("Prueba", "CP-RF07-07: dos hilos reservan a la vez · CP-BD-02 en PostgreSQL · CP-SIS-06 en el navegador", "Capítulo 7 · Pasa")]
for i, (k, v, d) in enumerate(fila):
    y = 1.3 + i * 0.88
    caja(s, 0.5, y, 2.4, 0.75, fill=TINTA if i in (0, 5) else ROJO if False else TINTA)
    texto(s, 0.6, y, 2.2, 0.75, k, tam=13, bold=True, color=BLANCO, anchor=MSO_ANCHOR.MIDDLE)
    caja(s, 2.9, y, 9.95, 0.75, fill=CLARO if i != 5 else ROSA)
    texto(s, 3.1, y + 0.04, 7.3, 0.7, v, tam=12, anchor=MSO_ANCHOR.MIDDLE)
    texto(s, 10.5, y + 0.04, 2.25, 0.7, d, tam=10, color=ROJO, bold=True, anchor=MSO_ANCHOR.MIDDLE, align=PP_ALIGN.RIGHT)
notas(s, "Franklin (8:30 – 9:10)", "Este es un ejemplo de cómo se lee la matriz. El RF07, reservar sesión, sale de la entrevista: Juan Pablo nos dijo que la hora solo queda reservada con abono y que las sesiones duran muy distinto. En el ERS se convirtió en la prerreserva y en el RNF02, una sola reserva por hora. El caso de uso CU07 tiene el flujo alternativo seis a, cuando otro usuario toma la hora. En el diseño, eso es una transacción con bloqueo y un índice único. En el código, el método reservar del servicio. Y en las pruebas, dos hilos que reservan a la vez, la misma prueba en PostgreSQL y el navegador. Los quince requerimientos funcionales y los ocho no funcionales tienen su fila en la matriz.")

# ---------------------------------------------------------------- 13 cierre
s = nueva("Estado final y lo que sigue", oscura=True)
for i, (num, txt) in enumerate([("8 de 15", "RF implementados: el flujo de la cotización a la sesión pagada"), ("7 de 8", "RNF verificados; RNF08 depende del consentimiento (RF09)"), ("3 de 3", "defectos corregidos y reejecutados")]):
    y = 1.45 + i * 1.15
    texto(s, 0.6, y, 2.6, 0.9, num, tam=32, font=TIT, bold=True, color=RGBColor(0xFF, 0x8A, 0x80))
    texto(s, 3.2, y + 0.18, 4.6, 0.9, txt, tam=13, color=BLANCO)
texto(s, 8.3, 1.45, 4.5, 0.4, "Siguientes requerimientos, por dependencia", tam=13, bold=True, color=BLANCO)
for i, t in enumerate(["RF14 Registro de clientes", "RF09 Consentimiento y RNF08", "RF10 Registrar sesión y cierre", "RF04 y RF05 Versiones del diseño", "RF11 Agenda · RF12 Política"]):
    circulo(s, 8.3, 2.0 + i * 0.62, 0.42, i + 1, tam=11)
    texto(s, 8.9, 2.03 + i * 0.62, 4, 0.4, t, tam=12, color=BLANCO)
texto(s, 0.6, 5.3, 7, 0.4, "Repositorio", tam=10, color=ROJO)
texto(s, 0.6, 5.6, 7, 0.4, "github.com/simonfarias/inkflow", tam=14, bold=True, color=BLANCO)
texto(s, 9.3, 5.9, 3.5, 0.8, "Gracias", tam=36, font=TIT, bold=True, color=RGBColor(0xFF, 0x8A, 0x80), align=PP_ALIGN.RIGHT)
notas(s, "Simón y Franklin (9:10 – 9:45)", "Simón: Para cerrar, el prototipo implementa ocho de los quince requerimientos funcionales, justo el flujo que resuelve el problema principal del estudio, y verificamos siete de los ocho no funcionales. Franklin: Los que faltan ya están especificados y modelados, y el documento los deja ordenados por dependencia: primero el registro de clientes, después el consentimiento y el registro de sesiones. Simón: Todo, el código, las pruebas, la evidencia y el documento, está en el repositorio. Gracias.")

# ---------------------------------------------------------------- notas para exponer en vivo (unos 8 minutos)
# Puntos de apoyo, no un texto para leer. Reemplazan el guion largo de cada diapositiva.
VIVO = [
    ("Simón", "0:00 – 0:15", ["Somos Simón y Franklin; InkFlow, sistema de gestión para el estudio de tatuajes Alter Ego", "En el LAB6 probamos el sistema, corregimos lo que falló y juntamos L1 a L6 en un documento"]),
    ("Simón", "0:15 – 0:50", ["Tres entregables: plan de pruebas, evidencia, documento final", "Plan: 4 niveles, priorizado por riesgo, cada caso con su requerimiento", "Evidencia: 175 pruebas en verde, también en PostgreSQL; 3 defectos cerrados", "Todo está en el repositorio"]),
    ("Franklin", "0:50 – 1:30", ["Niveles de Sommerville: unidad (reglas), integración (servicios + base + concurrencia), sistema, manual", "Lo nuevo: Playwright abre la aplicación en un Chromium real a 360 px, como cada rol", "Dato clave: DEF-02 pasó 161 pruebas y solo lo vio el navegador"]),
    ("Franklin", "1:30 – 2:10", ["Riesgo = probabilidad × impacto", "Altos: hora doble, abono mal calculado, salud expuesta, trabajos ajenos, flujo cortado", "Altos se prueban en 3 niveles; bajos en 1", "Los defectos heredan la prioridad del riesgo"]),
    ("Simón", "2:10 – 2:55", ["CP-SIS-03: la reserva completa entre tres roles", "Camila reserva y sube comprobante → prerreservada", "Recepción valida en 2 pasos (RNF03)", "Vuelve Camila: confirmada, saldo $560.000 = 5 × 120.000 − 40.000", "Cada captura la toma la propia prueba"]),
    ("Simón", "2:55 – 3:35", ["R1: dos clientes, misma hora → el segundo recibe aviso", "R2: cancela con 22 h → avisa que pierde el abono antes de confirmar", "R3: recepción abre el cuestionario de salud → 403", "R4: Camila abre por URL la ficha y el comprobante de Diego → 403"]),
    ("Franklin", "3:35 – 4:05", ["175 de 175 en H2, 161 de 161 en PostgreSQL 16 embebido", "40 segundos la suite completa", "Reloj fijo: los plazos de 48 h no dependen del día"]),
    ("Franklin", "4:05 – 4:45", ["RNF05: 4G lento, 15 trabajos por tatuador, 5 cargas por pantalla", "Peor caso 422 ms, límite 3.000 ms; sin límite de red, menos de 20 ms", "RNF03: 22 pantallas, 0 desbordes, 135 controles de 44 px o más… después de corregir DEF-03"]),
    ("Simón", "4:45 – 5:35", ["El ciclo completo con el defecto más grave", "Síntoma: \"Enviar cotización\" no hacía nada con $80.000", "Causa: step=1000 contado desde min=1 → solo valían 1, 1.001, 2.001…", "Corregido → reejecutada la prueba → suite completa → verificación preventiva", "Severidad alta: bloqueaba CU02"]),
    ("Simón", "5:35 – 6:05", ["Tres defectos, tres cerrados", "DEF-03: el RNF03 se cumplía como estaba escrito, pero 26 px provoca toques fallidos", "Refinamos el criterio a 44 px y quedó en el control de cambios"]),
    ("Franklin", "6:05 – 6:40", ["No juntamos PDF: reescribimos L1 a L6 en un solo hilo", "Problema → requerimiento → caso de uso → diseño → código → prueba", "Cada capítulo dice qué recibe y qué entrega; los cambios están corregidos y justificados"]),
    ("Franklin", "6:40 – 7:25", ["Así se lee la matriz, con RF07", "Entrevista: la hora solo se reserva con abono", "ERS: prerreserva y RNF02 · CU07 flujo 6a · diseño: transacción + índice único", "Código: ServicioReserva.reservar() · Pruebas: dos hilos, PostgreSQL y navegador", "Los 15 RF y 8 RNF tienen su fila (capítulo 8)"]),
    ("Simón y Franklin", "7:25 – 7:50", ["Simón: 8 de 15 RF, el flujo principal; 7 de 8 RNF; 3 de 3 defectos", "Franklin: lo que falta está especificado y ordenado por dependencia", "Ambos: todo en el repositorio. Gracias, ¿preguntas?"]),
]
assert len(VIVO) == len(P.slides)
for sl, (quien, tiempo, puntos) in zip(P.slides, VIVO):
    sl.notes_slide.notes_text_frame.text = f"{quien} ({tiempo})\n" + "\n".join("• " + x for x in puntos)

salida = os.path.join(REPO, "docs", "LAB6", "InkFlow_L6_presentacion.pptx")
P.save(salida)
print("ok", salida, "diapositivas:", len(P.slides))
