# Presentación final del proyecto, LAB7 (python-pptx). Uso: python deck7.py <repo>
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
PIE = "InkFlow · Presentación final del proyecto (LAB7)"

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
        runs = par if isinstance(par, list) else [par] if isinstance(par, tuple) else [(par, {})]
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



def imagen(s, ruta, x, y, w_max, h_max, borde=True):
    im = Image.open(ruta); r = im.width / im.height
    w, h = (w_max, w_max / r) if w_max / r <= h_max else (h_max * r, h_max)
    pic = s.shapes.add_picture(ruta, Inches(x + (w_max - w) / 2), Inches(y), Inches(w), Inches(h))
    if borde:
        pic.line.color.rgb = RGBColor(0xDD, 0xDD, 0xDD); pic.line.width = Pt(0.75)
    return w, h


def ruta(*p):
    return os.path.join(REPO, *p)


GUION = []


def guion(s, quien, tiempo, puntos):
    GUION.append((quien, tiempo, puntos))
    s.notes_slide.notes_text_frame.text = f"{quien} ({tiempo})\n" + "\n".join("• " + x for x in puntos)


ROSA_OSC = RGBColor(0xFF, 0x8A, 0x80)

# ================================================================ 1 portada
s = nueva(oscura=True)
texto(s, 0.6, 0.75, 11, 0.3, "F U N D A M E N T O S   D E   I N G E N I E R Í A   D E   S O F T W A R E   ·   P R E S E N T A C I Ó N   F I N A L", tam=9, color=ROJO)
texto(s, 0.6, 2.0, 9, 1.1, "InkFlow", tam=54, font=TIT, bold=True, color=BLANCO)
texto(s, 0.6, 3.2, 9, 0.5, "Sistema de gestión para un estudio de tatuajes", tam=20, color=BLANCO)
texto(s, 0.6, 3.8, 9, 0.4, "Del problema del estudio Alter Ego a un prototipo probado", tam=13, color=ROJO, italic=True)
circulo(s, 10.1, 2.05, 1.9, "L7", tam=30)
etapas = ["Problema", "Requerimientos", "Diseño", "Implementación", "Pruebas"]
for i, e in enumerate(etapas):
    texto(s, 0.6 + i * 1.85, 4.75, 1.6, 0.4, e, tam=11, color=RGBColor(0xDD, 0xDD, 0xDD))
    if i < 4:
        texto(s, 0.6 + i * 1.85 + 1.55, 4.75, 0.3, 0.4, "→", tam=11, color=ROJO)
texto(s, 0.6, 6.15, 9, 0.6, ["Simón Farías · Franklin Miranda", "USACH · Vespertino · Segundo semestre 2026 · Prof. Joaquín Macías"], tam=10, color=RGBColor(0xDD, 0xDD, 0xDD))
guion(s, "Simón", "0:00 – 0:30", ["Somos Simón y Franklin; InkFlow, sistema de gestión para un estudio de tatuajes", "Recorremos el ciclo completo: problema, requerimientos, diseño, implementación y pruebas", "Y justificamos tres decisiones clave, con las alternativas que descartamos"])

# ================================================================ 2 problema
s = nueva("El problema: cada trabajo vive en cinco lugares distintos")
imagen(s, ruta("docs", "LAB6", "fuentes", "img", "l12_p2_0.png"), 0.5, 1.3, 7.6, 2.9)
texto(s, 0.5, 4.3, 7.6, 0.4, "Proceso actual de un trabajo, levantado en la entrevista con Juan Pablo (Alter Ego, 29 de septiembre)", tam=10, color=GRIS, italic=True)
texto(s, 8.5, 1.3, 4.4, 3.6, [[("Lo que nos contó el estudio", {"bold": True, "tam": 15})],
    "•  Cotización por Instagram, abono en el banco, horas por WhatsApp y en la agenda de cada tatuador",
    "•  Los comprobantes quedan perdidos en el chat",
    "•  Para saber quién tiene hora libre hay que preguntarle a cada tatuador",
    "•  El cuestionario de salud debería verlo solo quien atiende al cliente"], tam=12.5, esp=8)
caja(s, 0.5, 5.1, 12.35, 1.4, fill=TINTA)
texto(s, 0.8, 5.2, 11.8, 1.2, [[("Lo que el estudio más quería eliminar: ", {"color": ROSA_OSC, "bold": True}), ("buscar la información de cada trabajo en cinco lugares distintos.", {"color": BLANCO})],
    [("Esa frase ordenó las prioridades del proyecto: una ficha única por trabajo y el flujo cotización → abono → reserva primero.", {"color": RGBColor(0xDD, 0xDD, 0xDD), "tam": 13})]], tam=16, esp=6, anchor=MSO_ANCHOR.MIDDLE)
guion(s, "Simón", "0:30 – 1:30", ["Los estudios chicos coordinan todo por mensajería y agendas a mano", "Entrevistamos a Juan Pablo, tatuador de Alter Ego; este es su proceso actual", "Problemas: información repartida, abonos perdidos en el chat, choques de horario, datos de salud sin protección", "Lo que más quería eliminar: buscar cada trabajo en cinco lugares → por eso la ficha única y el flujo principal van primero"])

# ================================================================ 3 actores y alcance
s = nueva("Cuatro actores y un alcance acotado")
actores = [("Cliente", "Pide cotización, reserva y paga el abono, ve el estado de su trabajo", "Celular, pocas veces"),
           ("Tatuador", "Cotiza, publica sus horas, ve la ficha y el cuestionario de salud", "Celular, a diario entre sesiones"),
           ("Recepción", "Valida abonos, gestiona cancelaciones, ve la agenda", "Computador o celular"),
           ("Dueño", "Configura la política de abonos y al personal", "Computador, esporádico")]
for i, (a, q, d) in enumerate(actores):
    y = 1.35 + i * 1.22
    caja(s, 0.5, y, 6.6, 1.05, fill=CLARO)
    texto(s, 0.7, y + 0.1, 1.6, 0.85, a, tam=15, bold=True, anchor=MSO_ANCHOR.MIDDLE)
    texto(s, 2.3, y + 0.1, 4.7, 0.85, [[(q, {"tam": 12})], [(d, {"tam": 10, "color": ROJO, "italic": True})]], anchor=MSO_ANCHOR.MIDDLE)
caja(s, 7.5, 1.35, 2.6, 4.71, fill=TINTA)
texto(s, 7.7, 1.5, 2.3, 4.5, [[("Incluye", {"bold": True, "tam": 14, "color": ROSA_OSC})], "Cotizaciones", "Abonos con comprobante", "Disponibilidad y reservas", "Cancelar y reagendar (48 h)", "Versiones de diseño", "Consentimiento y salud", "Ficha única del trabajo"], tam=11.5, color=BLANCO, esp=5)
caja(s, 10.3, 1.35, 2.55, 4.71, fill=ROSA)
texto(s, 10.5, 1.5, 2.25, 4.5, [[("Fuera de alcance", {"bold": True, "tam": 14, "color": ROJO})], "Pagos en línea", "Integración con Instagram o WhatsApp", "App nativa", "Notificaciones automáticas", "Boletas, comisiones e inventario"], tam=11.5, esp=5)
texto(s, 0.5, 6.35, 12.3, 0.4, "Objetivo: centralizar el ciclo de un trabajo de tatuaje, desde la cotización hasta la última sesión, para un estudio con varios tatuadores", tam=12, color=ROJO, italic=True)
guion(s, "Simón", "1:30 – 2:20", ["Objetivo: centralizar el ciclo de un trabajo, de la cotización a la última sesión", "Cuatro actores con necesidades distintas; cliente y tatuador usan el celular", "Lo que no resuelve el problema queda fuera de manera explícita: pagos en línea, integraciones, app nativa (vuelvo a esto en la decisión 3)"])

# ================================================================ 4 requerimientos
s = nueva("Requerimientos: un ERS validado con el estudio")
imagen(s, ruta("docs", "LAB6", "fuentes", "img", "l12_p30_0.png"), 0.5, 1.3, 7.0, 4.6)
for i, (n, t) in enumerate([("15", "requerimientos funcionales (9 de prioridad alta)"), ("8", "no funcionales; 3 propios del dominio: salud, concurrencia y celular"), ("12", "reglas de negocio del estudio (abono, 48 h, rondas de ajuste…)"), ("18", "casos de uso con flujos alternativos numerados")]):
    y = 1.3 + i * 1.02
    texto(s, 7.9, y, 1.3, 0.85, n, tam=34, font=TIT, bold=True, color=ROJO)
    texto(s, 9.2, y + 0.12, 3.7, 0.85, t, tam=12.5)
caja(s, 7.9, 5.45, 4.95, 0.85, fill=ROSA)
texto(s, 8.05, 5.5, 4.7, 0.75, [[("Validación, 15 de octubre: ", {"bold": True, "color": ROJO}), ("Juan Pablo confirmó 11 de 15 RF, pidió cambios en 4 y aportó las reglas que faltaban", {})]], tam=11.5, anchor=MSO_ANCHOR.MIDDLE)
texto(s, 0.5, 6.45, 12.3, 0.4, "IEEE 830 · RNF clasificados según Sommerville, cada uno con un criterio de verificación medible", tam=12, color=ROJO, italic=True)
guion(s, "Franklin", "2:20 – 3:20", ["De la entrevista salieron 14 hallazgos; de ahí el ERS según IEEE 830", "15 RF, 8 RNF, 12 reglas de negocio, 18 casos de uso", "Cada RNF con un criterio medible desde el principio (3 s con 4G, 360 px de ancho) → después se convirtieron en pruebas", "Lo validamos con Juan Pablo: confirmó 11, cambió 4 y aportó las reglas que faltaban"])

# ================================================================ 5 UML
s = nueva("Modelado UML: clases del dominio y la reserva paso a paso")
imagen(s, ruta("docs", "LAB3", "fuentes", "clases.png"), 0.5, 1.3, 6.9, 4.65)
imagen(s, ruta("docs", "LAB3", "fuentes", "secuencia.png"), 7.7, 1.3, 5.1, 4.65)
texto(s, 0.5, 6.0, 6.9, 0.4, "Diagrama de clases (L3): Trabajo concentra cotización, abonos, sesiones y diseño", tam=10.5, color=GRIS, align=PP_ALIGN.CENTER)
texto(s, 7.7, 6.0, 5.1, 0.4, "Secuencia de CU07 Reservar sesión", tam=10.5, color=GRIS, align=PP_ALIGN.CENTER)
texto(s, 0.5, 6.5, 12.3, 0.4, "Trabajo es el centro del modelo porque el problema era justamente no tener un registro único por trabajo", tam=12, color=ROJO, italic=True)
guion(s, "Franklin", "3:20 – 4:10", ["Modelo de contexto, clases y secuencia (L3)", "Clase central: Trabajo, que agrupa cotización, abonos, sesiones y versiones de diseño → la ficha única", "Secuencia de CU07: elegimos el caso de uso central porque ataca dos problemas a la vez, choques de horario y abonos", "En esta secuencia apareció la pregunta de qué pasa si dos clientes reservan a la vez → decisión 2"])

# ================================================================ 6 decisión 1
s = nueva("Decisión 1: arquitectura cliente-servidor en capas")
tabla(s, 0.5, 1.3, 12.35, ["Criterio", "Capas (elegida)", "App nativa + API", "Microservicios", "Solo repositorio"], [
    ["RNF03: celular sin instalar nada", ("Sí, navegador",), "No: hay que instalar la app", "Sí", "Sí"],
    ["RNF01, 04, 07: control de acceso en un lugar", ("Filtro y servicios",), "En la API y en la app", "Repetido en cada servicio", "No: acceso directo a datos"],
    ["RNF02: una reserva por hora", ("Transacción local",), "Transacción en la API", "Transacciones distribuidas", "Transacción local"],
    ["Esfuerzo para dos personas", ("Bajo",), "Alto: dos aplicaciones", "Muy alto", "Bajo, pero sin estructura"],
], [3.6, 2.2, 2.3, 2.3, 2.3], tam=11.5, alto=0.6)
caja(s, 0.5, 4.6, 6.0, 1.75, fill=CLARO)
texto(s, 0.7, 4.7, 5.6, 1.6, [[("Por qué", {"bold": True, "tam": 14})], ("Cada RNF empuja hacia lo mismo: un navegador basta, todas las solicitudes pasan por un único filtro de seguridad, y como todos escriben en la misma base, una transacción evita la reserva doble.", {})], tam=12, esp=6)
caja(s, 6.85, 4.6, 6.0, 1.75, fill=ROSA)
texto(s, 7.05, 4.7, 5.6, 1.6, [[("El costo que aceptamos", {"bold": True, "tam": 14, "color": ROJO})], ("El servidor único es un punto de falla. Para un estudio pequeño es aceptable, y se mitiga con respaldos diarios de la base y de los archivos.", {})], tam=12, esp=6)
texto(s, 0.5, 6.5, 12.3, 0.4, "Presentación → servicios → dominio → persistencia: cada capa es un paquete del código", tam=12, color=ROJO, italic=True)
guion(s, "Simón", "4:10 – 5:10", ["Primera decisión: el estilo arquitectónico", "Comparamos cuatro opciones contra los RNF", "App nativa: descartada, obliga a instalar y a mantener dos aplicaciones", "Microservicios: descartada, la seguridad se repite y las transacciones se vuelven distribuidas; demasiado para dos personas", "Capas: un navegador basta, un único filtro de seguridad y una transacción local para la reserva", "Costo aceptado: servidor único, mitigado con respaldos"])

# ================================================================ 7 diseño OO
s = nueva("Diseño orientado a objetos: cuatro cambios al modelo")
imagen(s, ruta("LAB4", "fuentes", "clases_ref.png"), 0.5, 1.3, 6.9, 4.9)
cambios = [("Controlador que solo delega", "ServicioReserva hace la reserva en una transacción"), ("Consentimiento dividido", "El cuestionario de salud tiene sus propias reglas de acceso"), ("Auditoría aparte", "Cada acceso a datos de salud queda registrado (RNF01)"), ("Sin dato duplicado", "Bloque ya no guarda su estado: se calcula desde las sesiones")]
for i, (t, d) in enumerate(cambios):
    y = 1.3 + i * 1.12
    caja(s, 7.75, y, 5.1, 0.98, fill=CLARO)
    circulo(s, 7.9, y + 0.24, 0.5, i + 1, tam=12)
    texto(s, 8.55, y + 0.08, 4.2, 0.85, [[(t, {"bold": True, "tam": 13})], [(d, {"tam": 11})]], anchor=MSO_ANCHOR.MIDDLE)
texto(s, 0.5, 6.45, 12.3, 0.4, "Criterios: alta cohesión y bajo acoplamiento · Patrones: MVC, capa de servicios, repositorio, experto y creador (GRASP)", tam=12, color=ROJO, italic=True)
guion(s, "Franklin", "5:10 – 5:50", ["Revisamos el modelo del L3 con dos preguntas: ¿una sola responsabilidad? ¿pocas dependencias?", "Salieron cuatro cambios, en rojo en el diagrama", "El más importante: Bloque ya no guarda su estado, se calcula → una sola fuente de verdad", "Patrones: MVC, capa de servicios, repositorio y GRASP experto y creador (Trabajo calcula el saldo y crea las sesiones)"])

# ================================================================ 8 interfaz
s = nueva("Interfaz: del wireframe a la pantalla real, a 360 px")
imagen(s, ruta("LAB4", "fuentes", "wireframes.png"), 0.5, 1.3, 7.2, 4.4)
captura(s, "CP-SIS-03a_subir_comprobante.png", 8.05, 1.3, 4.4)
captura(s, "CP-SIS-07a_aviso_antes_de_cancelar.png", 10.55, 1.3, 4.4)
texto(s, 0.5, 5.75, 7.2, 0.4, "Wireframes del flujo de reserva (L4)", tam=10.5, color=GRIS, align=PP_ALIGN.CENTER)
texto(s, 7.9, 5.75, 4.95, 0.4, "Prototipo: subir comprobante y aviso antes de cancelar", tam=10.5, color=ROJO, bold=True, align=PP_ALIGN.CENTER)
texto(s, 0.5, 6.3, 12.3, 0.6, [[("Familiaridad: ", {"bold": True, "color": ROJO}), ("las palabras del estudio · ", {}), ("Guía: ", {"bold": True, "color": ROJO}), ("cada ficha dice el siguiente paso · ", {}), ("Recuperabilidad: ", {"bold": True, "color": ROJO}), ("antes de perder un abono, el sistema avisa", {})]], tam=12)
guion(s, "Franklin", "5:50 – 6:30", ["Wireframes a 360 px, el mínimo del RNF03", "Tres principios: familiaridad (hora, abono, reagendar; \"bloque\" nunca aparece), guía (cada ficha dice el siguiente paso), recuperabilidad", "Ejemplo: antes de cancelar con menos de 48 h, el sistema avisa cuánto abono se pierde y destaca \"Mantener mi sesión\""])

# ================================================================ 9 implementación
s = nueva("Implementación: el flujo principal, de punta a punta")
pasos = [("Cotizar", "RF01", "Cliente"), ("Responder", "RF02", "Tatuador"), ("Aceptar", "RF15", "Cliente"), ("Publicar horas", "RF06", "Tatuador"), ("Reservar y pagar", "RF07", "Cliente"), ("Validar abono", "RF03", "Recepción")]
for i, (t, rf, quien) in enumerate(pasos):
    x = 0.75 + i * 2.05
    circulo(s, x + 0.45, 1.4, 0.7, i + 1, tam=16)
    if i < 5:
        flecha(s, x + 1.2, 1.75, x + 2.45, 1.75)
    texto(s, x - 0.15, 2.25, 1.9, 0.9, [[(t, {"bold": True, "tam": 13})], [(rf, {"color": ROJO, "tam": 10.5})], [(quien, {"color": GRIS, "tam": 10})]], align=PP_ALIGN.CENTER)
caja(s, 0.5, 3.45, 4.0, 1.25, fill=CLARO)
texto(s, 0.7, 3.55, 3.6, 1.1, [[("RF08 · Cancelar o reagendar", {"bold": True})], [("Con la regla de 48 horas y aviso antes de confirmar", {"tam": 11, "color": GRIS})]], tam=13)
caja(s, 4.68, 3.45, 4.0, 1.25, fill=CLARO)
texto(s, 4.88, 3.55, 3.6, 1.1, [[("RF13 · Ficha del trabajo", {"bold": True})], [("Cada rol ve lo que le corresponde; salud protegida", {"tam": 11, "color": GRIS})]], tam=13)
caja(s, 8.86, 3.45, 4.0, 1.25, fill=TINTA)
texto(s, 9.06, 3.55, 3.6, 1.1, [[("8 de 15 RF", {"bold": True, "color": BLANCO})], [("El flujo que resuelve el problema principal", {"tam": 11, "color": RGBColor(0xDD, 0xDD, 0xDD)})]], tam=13)
tabla(s, 0.5, 4.95, 12.35, ["Capa", "Paquete", "Qué hace"], [
    ["Presentación", "cl.usach.inkflow.presentacion", "Controladores y vistas Thymeleaf; solo traducen la solicitud"],
    ["Servicios", "…servicio", "Un servicio por caso de uso: transacción y permisos"],
    ["Dominio · Persistencia", "…dominio · …persistencia", "Reglas del negocio · repositorios Spring Data"],
], [2.3, 3.6, 6.4], tam=10.5, alto=0.36)
guion(s, "Simón", "6:30 – 7:20", ["Java 17, Spring Boot y Thymeleaf; H2 para el prototipo y un perfil para PostgreSQL", "Implementamos 8 de 15 RF: el flujo de la cotización a la sesión pagada, más cancelar y la ficha", "Cada capa del L4 es un paquete; ningún controlador toca un repositorio", "Cuatro roles, cada uno con su menú"])

# ================================================================ 10 decisión 2
s = nueva("Decisión 2: una hora no se puede reservar dos veces")
opciones = [("Revisar en la aplicación antes de guardar", "Descartada", "Dos solicitudes simultáneas pasan las dos la revisión y ambas guardan"),
            ("Guardar el estado en el Bloque", "Descartada", "El mismo dato en dos lugares puede contradecirse (cambio 4 del diseño)"),
            ("Transacción con bloqueo + índice único", "Elegida", "El servicio bloquea la fila del bloque; la base rechaza una segunda sesión vigente aunque falle todo lo demás")]
for i, (t, est, d) in enumerate(opciones):
    y = 1.35 + i * 1.2
    el = est == "Elegida"
    caja(s, 0.5, y, 8.3, 1.05, fill=TINTA if el else CLARO)
    texto(s, 0.7, y + 0.08, 5.9, 0.9, [[(t, {"bold": True, "tam": 14, "color": BLANCO if el else TINTA})], [(d, {"tam": 11, "color": RGBColor(0xDD, 0xDD, 0xDD) if el else GRIS})]], anchor=MSO_ANCHOR.MIDDLE)
    texto(s, 6.7, y + 0.08, 1.95, 0.9, est, tam=13, bold=True, color=ROSA_OSC if el else GRIS, align=PP_ALIGN.RIGHT, anchor=MSO_ANCHOR.MIDDLE)
caja(s, 9.1, 1.35, 3.75, 3.45, fill=ROSA)
texto(s, 9.3, 1.5, 3.4, 3.2, [[("Cómo lo comprobamos", {"bold": True, "color": ROJO, "tam": 14})], "Dos hilos reservan la misma hora a la vez, 5 repeticiones: siempre una reserva y un aviso", "La misma prueba en PostgreSQL 16", "En el navegador: el segundo cliente ve \"elige otra hora\""], tam=12, esp=8)
texto(s, 0.5, 5.15, 12.3, 1.2, [[("Por qué importa: ", {"bold": True, "color": ROJO}), ("los choques de horario eran uno de los problemas de la entrevista, y un cliente que llega sin sesión es lo más caro que le puede pasar al estudio. Es el RNF02 y el riesgo R1, el primero del plan de pruebas.", {})]], tam=13)
guion(s, "Franklin", "7:20 – 8:10", ["Segunda decisión: cómo evitar la reserva doble (RNF02)", "Revisar en la aplicación no basta: dos solicitudes al mismo tiempo pasan las dos", "Guardar el estado en Bloque lo descartamos en el diseño: dato duplicado", "Elegimos: transacción que bloquea el bloque + índice único en la base, que es la última defensa", "Lo probamos con dos hilos simultáneos, en PostgreSQL y en el navegador"])

# ================================================================ 11 decisión 3
s = nueva("Decisión 3: recortar el alcance a lo que resuelve el problema")
cartas = [("Abono por transferencia, validado a mano", "Descartamos: pasarela de pago", "Integración costosa que no resuelve el problema: el estudio ya cobra por transferencia; le faltaba registrar y validar"),
          ("Web adaptable al celular", "Descartamos: app nativa", "Dos aplicaciones (Android e iOS) para dos personas; un navegador cumple el RNF03"),
          ("Ficha única en vez de notificaciones", "Descartamos: correo o WhatsApp automáticos", "Depende de servicios de terceros; el cliente revisa el estado en su ficha (RF13)")]
for i, (t, desc, por) in enumerate(cartas):
    x = 0.5 + i * 4.15
    caja(s, x, 1.35, 3.9, 4.2, fill=CLARO)
    circulo(s, x + 0.3, 1.6, 0.55, i + 1)
    texto(s, x + 0.3, 2.35, 3.35, 0.9, t, tam=16, bold=True)
    texto(s, x + 0.3, 3.3, 3.35, 0.5, desc, tam=11.5, bold=True, color=ROJO)
    texto(s, x + 0.3, 3.85, 3.35, 1.6, por, tam=12)
texto(s, 0.5, 5.85, 12.3, 0.8, [[("Y en el prototipo, el mismo criterio: ", {"bold": True}), ("primero el flujo cotización → abono → reserva, porque era el que más dolía. Versiones de diseño, consentimiento y registro de sesiones quedaron especificados y modelados, pero no implementados.", {})]], tam=13)
guion(s, "Simón", "8:10 – 8:55", ["Tercera decisión: qué dejar fuera", "Pasarela de pago: el estudio ya cobra por transferencia; lo que le faltaba era registrar y validar el abono", "App nativa: dos apps para dos personas; la web a 360 px cumple", "Notificaciones: dependen de terceros; el cliente mira su ficha", "En el prototipo, el mismo criterio: primero lo que más dolía"])

# ================================================================ 12 pruebas
s = nueva("Pruebas: cuatro niveles, priorizados por riesgo")
niveles = [("Unidad", "75", "Reglas del dominio sin base de datos"), ("Integración", "86", "Servicios con Spring, base y concurrencia; pantallas por rol"), ("Sistema", "14", "Navegador real a 360 px: flujos entre roles, seguridad, 4G"), ("Manual", "3", "Recorrido y celulares reales")]
for i, (n, c, q) in enumerate(niveles):
    y = 1.35 + i * 1.18
    caja(s, 0.5, y, 6.3, 1.02, fill=TINTA if i == 2 else CLARO)
    col = BLANCO if i == 2 else TINTA
    texto(s, 0.7, y + 0.06, 1.7, 0.9, [[(n, {"bold": True, "tam": 14, "color": col})], [(c + (" casos" if i == 3 else " pruebas"), {"tam": 11, "bold": True, "color": ROSA_OSC if i == 2 else ROJO})]], anchor=MSO_ANCHOR.MIDDLE)
    texto(s, 2.45, y + 0.06, 4.2, 0.9, q, tam=11.5, color=col, anchor=MSO_ANCHOR.MIDDLE)
tabla(s, 7.15, 1.35, 5.7, ["Riesgo de prioridad alta", "Niveles"], [
    ["R1 · Dos clientes con la misma hora", "U · I · S · PG"], ["R2 · Abono o saldo mal calculados", "U · I · S"],
    ["R3 · Alguien ve datos de salud", "I · S"], ["R4 · Un usuario ve trabajos ajenos", "I · S"], ["R5 · Un flujo principal se corta", "I · S"]], [3.9, 1.8], tam=11, alto=0.5)
texto(s, 7.15, 4.55, 5.7, 1.0, "Riesgo = probabilidad × impacto. Los altos se prueban en tres niveles; los bajos, en uno.", tam=12, color=GRIS)
texto(s, 0.5, 6.35, 12.3, 0.4, "Cada caso apunta a su RF, RNF o flujo alternativo: así el plan de pruebas cierra la trazabilidad", tam=12, color=ROJO, italic=True)
guion(s, "Franklin", "8:55 – 9:45", ["Niveles de Sommerville: unidad, integración, sistema y manual", "Lo distinto: pruebas de sistema con Playwright, un Chromium real con pantalla de celular", "Priorizamos por riesgo: los cinco altos tocan dinero, salud, privacidad o dejar al cliente sin hora", "Los altos se prueban en tres niveles; los bajos, en uno"])

# ================================================================ 13 prueba de sistema
s = nueva("Prueba de sistema: la reserva completa, entre tres roles")
pasos = [("CP-SIS-03a_subir_comprobante.png", "1. Camila elige hora y sube el comprobante"), ("CP-SIS-03b_prerreservada.png", "2. La hora queda prerreservada"),
         ("CP-SIS-03c_comprobantes_por_validar.png", "3. Recepción valida el abono"), ("CP-SIS-03d_sesion_confirmada.png", "4. Confirmada; saldo $560.000")]
for i, (img, pie) in enumerate(pasos):
    x = 0.65 + i * 3.15
    captura(s, img, x, 1.3, 4.6)
    texto(s, x - 0.2, 6.0, 2.6, 0.6, pie, tam=11, align=PP_ALIGN.CENTER, bold=(i == 3))
    if i < 3:
        flecha(s, x + 2.3, 3.6, x + 2.95, 3.6, color=ROJO)
texto(s, 0.5, 6.6, 12.3, 0.35, "CP-SIS-03 · RF07 y RF03 · cada captura la toma la propia prueba automática", tam=11, color=ROJO, italic=True)
guion(s, "Simón", "9:45 – 10:25", ["Así se ve una prueba de sistema: la reserva completa", "Entra Camila, reserva y sube el comprobante → prerreservada", "Otro navegador como recepción: valida en 2 pasos", "Vuelve Camila: confirmada, saldo $560.000 = 5 sesiones × 120.000 − 40.000 de abono"])

# ================================================================ 14 resultados
s = nueva("Resultados: todo pasa, y los RNF se midieron")
datos = [("175", "pruebas automáticas, 0 fallas", "H2, incluidas las de sistema"), ("161", "también en PostgreSQL 16", "unidad e integración"), ("422 ms", "peor carga con 4G lento", "el RNF05 pide menos de 3 s"), ("135/135", "controles de 44 px o más", "22 pantallas a 360 px, 0 desbordes (RNF03)")]
for i, (n, t, d) in enumerate(datos):
    x = 0.5 + (i % 2) * 6.25; y = 1.4 + (i // 2) * 2.3
    caja(s, x, y, 6.05, 2.05, fill=CLARO)
    texto(s, x + 0.3, y + 0.2, 5.5, 0.9, n, tam=40, font=TIT, bold=True, color=ROJO)
    texto(s, x + 0.3, y + 1.15, 5.5, 0.8, [[(t, {"bold": True, "tam": 14})], [(d, {"tam": 11.5, "color": GRIS})]])
texto(s, 0.5, 6.25, 12.3, 0.6, "7 de 8 RNF verificados · el RNF08 depende del consentimiento (RF09), que no está implementado · la suite completa dura unos 40 s", tam=12, color=ROJO, italic=True)
guion(s, "Franklin", "10:25 – 11:05", ["175 de 175 pruebas pasan; 161 de 161 también contra PostgreSQL 16", "RNF05: con red 4G limitada y 15 trabajos por tatuador, el peor caso fue 422 ms de 3.000", "RNF03: 22 pantallas a 360 px, ninguna se desborda y todos los controles miden 44 px o más", "El RNF08 queda pendiente porque depende del consentimiento"])

# ================================================================ 15 DEF-02
s = nueva("Un defecto real y su ciclo de corrección: DEF-02")
etapas = [("Detecta", "CP-SIS-01: \"Enviar cotización\" no hace nada"), ("Analiza", "step=\"1000\" desde min=\"1\": solo vale 1, 1.001, 2.001…"), ("Corrige", "step=\"1\"; el servidor sigue validando"), ("Reejecuta", "CP-SIS-01 y 02 pasan"), ("Regresión", "Suite completa: 175 de 175"), ("Previene", "La prueba revisa que no haya campos inválidos")]
for i, (t, d) in enumerate(etapas):
    x = 0.45 + i * 2.1
    circulo(s, x + 0.7, 1.4, 0.6, i + 1)
    if i < 5:
        flecha(s, x + 1.4, 1.7, x + 2.7, 1.7)
    texto(s, x, 2.15, 2.0, 0.4, t, tam=14, bold=True, align=PP_ALIGN.CENTER)
    texto(s, x, 2.55, 2.0, 1.2, d, tam=10.5, align=PP_ALIGN.CENTER, color=GRIS)
caja(s, 0.5, 4.05, 7.6, 2.4, fill=TINTA)
texto(s, 0.75, 4.2, 7.2, 2.2, [[("Salida de la prueba", {"bold": True, "color": ROSA_OSC, "tam": 12})],
    [("Expecting empty but was:", {"font": "Consolas", "tam": 11.5, "color": BLANCO})],
    [("[\"valor: Please enter a valid value. The two nearest", {"font": "Consolas", "tam": 11.5, "color": ROSA_OSC})],
    [("  valid values are 79001 and 80001.\"]", {"font": "Consolas", "tam": 11.5, "color": ROSA_OSC})]], esp=4)
caja(s, 8.4, 4.05, 4.45, 2.4, fill=ROSA)
texto(s, 8.6, 4.2, 4.1, 2.2, [[("Severidad alta", {"bold": True, "color": ROJO, "tam": 14})], [("Ningún tatuador podía responder una cotización desde la pantalla.", {"tam": 12})], [("161 pruebas de unidad e integración no lo vieron: solo el navegador llena el formulario como una persona.", {"tam": 12})]], esp=8)
guion(s, "Simón", "11:05 – 11:50", ["Encontramos 3 defectos y los 3 están cerrados; este es el más grave", "El tatuador escribía $80.000 y el botón no hacía nada: el navegador solo aceptaba 79.001 u 80.001", "Causa: el campo contaba de a mil desde 1", "Corregimos, reejecutamos la prueba, después la suite completa, y dejamos una verificación preventiva", "Lección: sin pruebas de sistema no lo habríamos visto"])

# ================================================================ 16 trazabilidad
s = nueva("Trazabilidad de punta a punta: RF07 Reservar sesión")
fila = [("Problema", "\"La hora queda reservada solo con abono\" · choques de horario", "Entrevista, L1"),
        ("Requerimiento", "RF07.2: sin abono vigente la hora queda prerreservada · RNF02: una reserva por hora", "ERS, L2"),
        ("Caso de uso", "CU07, incluye CU16 y extiende CU18 · flujo 6a: otro usuario tomó la hora", "L2"),
        ("Modelo y diseño", "Trabajo.reservarSesion() · transacción con bloqueo e índice único", "L3 · L4"),
        ("Código", "ServicioReserva.reservar() · columna única sesion.bloque_vigente", "L5"),
        ("Prueba", "CP-RF07-07: dos hilos a la vez · CP-BD-02 en PostgreSQL · CP-SIS-06 en el navegador", "L6 · Pasa")]
for i, (k, v, d) in enumerate(fila):
    y = 1.3 + i * 0.86
    caja(s, 0.5, y, 2.4, 0.74, fill=TINTA)
    texto(s, 0.6, y, 2.2, 0.74, k, tam=13, bold=True, color=BLANCO, anchor=MSO_ANCHOR.MIDDLE)
    caja(s, 2.9, y, 9.95, 0.74, fill=ROSA if i == 5 else CLARO)
    texto(s, 3.1, y + 0.02, 7.6, 0.7, v, tam=12, anchor=MSO_ANCHOR.MIDDLE)
    texto(s, 10.7, y + 0.02, 2.05, 0.7, d, tam=10.5, color=ROJO, bold=True, anchor=MSO_ANCHOR.MIDDLE, align=PP_ALIGN.RIGHT)
texto(s, 0.5, 6.55, 12.3, 0.4, "Los 15 RF y los 8 RNF tienen su fila en la matriz del documento técnico final (capítulo 8)", tam=12, color=ROJO, italic=True)
guion(s, "Franklin", "11:50 – 12:35", ["Todo el semestre en una fila: RF07", "Sale de la entrevista; en el ERS es la prerreserva y el RNF02", "CU07 con su flujo 6a; en el diseño, transacción e índice único", "En el código, ServicioReserva.reservar(); en las pruebas, dos hilos, PostgreSQL y navegador", "Los 15 RF y 8 RNF tienen su fila en el documento final"])

# ================================================================ 17 cierre
s = nueva("Estado final y lo que aprendimos", oscura=True)
for i, (num, txt) in enumerate([("8 de 15", "RF implementados: el flujo principal"), ("7 de 8", "RNF verificados con pruebas"), ("3 de 3", "defectos corregidos y reejecutados")]):
    y = 1.4 + i * 1.0
    texto(s, 0.6, y, 2.6, 0.8, num, tam=30, font=TIT, bold=True, color=ROSA_OSC)
    texto(s, 3.2, y + 0.18, 4.0, 0.8, txt, tam=13, color=BLANCO)
texto(s, 7.6, 1.4, 5.2, 0.4, "Lo que aprendimos", tam=14, bold=True, color=BLANCO)
for i, t in enumerate(["Una entrevista bien hecha ordena todo el proyecto", "Un RNF con criterio medible se convierte en una prueba", "Cada nivel de prueba encuentra defectos distintos"]):
    circulo(s, 7.6, 1.95 + i * 0.68, 0.45, i + 1, tam=11)
    texto(s, 8.2, 1.98 + i * 0.68, 4.6, 0.6, t, tam=12, color=BLANCO)
texto(s, 0.6, 4.6, 12, 0.4, "Trabajo futuro, por dependencia", tam=12, bold=True, color=BLANCO)
texto(s, 0.6, 5.0, 12, 0.4, "RF14 registro de clientes → RF09 consentimiento y RNF08 → RF10 registro de sesiones → RF04 y RF05 diseño → RF11 agenda · RF12 política", tam=11, color=RGBColor(0xDD, 0xDD, 0xDD))
texto(s, 0.6, 5.85, 7, 0.4, "github.com/simonfarias/inkflow", tam=14, bold=True, color=BLANCO)
texto(s, 8.3, 5.75, 4.5, 0.8, "¿Preguntas?", tam=36, font=TIT, bold=True, color=ROSA_OSC, align=PP_ALIGN.RIGHT)
guion(s, "Simón y Franklin", "12:35 – 13:30", ["Simón: 8 de 15 RF, 7 de 8 RNF, 3 de 3 defectos", "Franklin: lo que falta está especificado y ordenado por dependencia", "Simón: aprendimos que la entrevista ordena todo y que un RNF medible se vuelve prueba", "Franklin: y que cada nivel de prueba encuentra cosas distintas. ¿Preguntas?"])

salida = os.path.join(REPO, "docs", "LAB7", "InkFlow_L7_presentacion_final.pptx")
os.makedirs(os.path.dirname(salida), exist_ok=True)
P.core_properties.author = "Simón Farías, Franklin Miranda"; P.core_properties.last_modified_by = "Simón Farías"
P.save(salida)
print("ok", salida, len(P.slides))
