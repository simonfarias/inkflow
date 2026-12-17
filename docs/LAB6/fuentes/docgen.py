# Ayudas para armar el documento técnico final con python-docx.
import re
from docx import Document
from docx.enum.section import WD_ORIENT, WD_SECTION
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Pt, Cm, RGBColor, Inches

TINTA = RGBColor(0x17, 0x17, 0x17)
ROJO = RGBColor(0xC6, 0x28, 0x28)
GRIS = RGBColor(0x5F, 0x5F, 0x5F)
F_TIT = "Cambria"
F_TXT = "Calibri"
F_COD = "Consolas"


def _shade(el, color):
    pr = el.get_or_add_tcPr() if hasattr(el, "get_or_add_tcPr") else el.get_or_add_pPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), color)
    pr.append(shd)


def _set_font(style, name, size=None, bold=None, color=None, italic=None):
    style.font.name = name
    rpr = style.element.get_or_add_rPr()
    rf = rpr.find(qn("w:rFonts"))
    if rf is None:
        rf = OxmlElement("w:rFonts")
        rpr.append(rf)
    for a in ("w:ascii", "w:hAnsi", "w:cs", "w:eastAsia"):
        rf.set(qn(a), name)
    if size:
        style.font.size = Pt(size)
    if bold is not None:
        style.font.bold = bold
    if italic is not None:
        style.font.italic = italic
    if color is not None:
        style.font.color.rgb = color


def _campo(run, instr):
    """Inserta un campo de Word (PAGE, NUMPAGES, TOC...) en un run."""
    f1 = OxmlElement("w:fldChar"); f1.set(qn("w:fldCharType"), "begin")
    it = OxmlElement("w:instrText"); it.set(qn("xml:space"), "preserve"); it.text = instr
    f2 = OxmlElement("w:fldChar"); f2.set(qn("w:fldCharType"), "separate")
    t = OxmlElement("w:t"); t.text = "1" if "PAGE" in instr else "Actualiza el índice con F9."
    f3 = OxmlElement("w:fldChar"); f3.set(qn("w:fldCharType"), "end")
    for e in (f1, it, f2, t, f3):
        run._r.append(e)


INLINE = re.compile(r"(\*\*[^*]+\*\*|`[^`]+`|\*[^*]+\*)")


def inline(par, text, size=None, color=None, bold=False):
    """Escribe texto con **negrita**, *cursiva* y `código`."""
    for parte in INLINE.split(text):
        if not parte:
            continue
        if parte.startswith("**"):
            r = par.add_run(parte[2:-2]); r.bold = True
        elif parte.startswith("`"):
            r = par.add_run(parte[1:-1]); r.font.name = F_COD
            r._r.get_or_add_rPr().get_or_add_rFonts().set(qn("w:hAnsi"), F_COD)
            r.font.size = Pt((size or 11) - 1.5)
        elif parte.startswith("*") and len(parte) > 2:
            r = par.add_run(parte[1:-1]); r.italic = True
        else:
            r = par.add_run(parte)
        if size and not parte.startswith("`"):
            r.font.size = Pt(size)
        if color is not None:
            r.font.color.rgb = color
        if bold:
            r.bold = True
    return par


class Doc:
    def __init__(self):
        self.d = Document()
        self.nfig = 0
        self.ntab = 0
        s = self.d.sections[0]
        s.page_width, s.page_height = Cm(21.59), Cm(27.94)  # carta
        for m in ("left_margin", "right_margin"):
            setattr(s, m, Cm(2.4))
        s.top_margin, s.bottom_margin = Cm(2.3), Cm(2.2)
        st = self.d.styles
        _set_font(st["Normal"], F_TXT, 11, color=RGBColor(0x1C, 0x1C, 0x1C))
        pf = st["Normal"].paragraph_format
        pf.space_after = Pt(6); pf.line_spacing = 1.12
        for nivel, (tam, antes, despues, color) in {1: (20, 18, 8, TINTA), 2: (14, 14, 5, TINTA), 3: (12, 10, 3, ROJO)}.items():
            h = st[f"Heading {nivel}"]
            _set_font(h, F_TIT, tam, True, color)
            h.paragraph_format.space_before = Pt(antes)
            h.paragraph_format.space_after = Pt(despues)
            h.paragraph_format.keep_with_next = True
        for n in ("List Bullet", "List Bullet 2"):
            st[n].paragraph_format.space_after = Pt(3)
        _set_font(st["Caption"], F_TXT, 9, False, GRIS, italic=True)

    # ---------- estructura ----------
    def encabezado(self, texto):
        s = self.d.sections[0]
        s.different_first_page_header_footer = True
        hp = s.header.paragraphs[0]
        inline(hp, texto, size=8.5, color=GRIS)
        hp.alignment = WD_ALIGN_PARAGRAPH.RIGHT
        fp = s.footer.paragraphs[0]
        fp.alignment = WD_ALIGN_PARAGRAPH.RIGHT
        r = fp.add_run("Página "); r.font.size = Pt(8.5); r.font.color.rgb = GRIS
        r = fp.add_run(); r.font.size = Pt(8.5); _campo(r, "PAGE")
        r = fp.add_run(" de "); r.font.size = Pt(8.5); r.font.color.rgb = GRIS
        r = fp.add_run(); r.font.size = Pt(8.5); _campo(r, "NUMPAGES")

    def indice(self):
        p = self.d.add_paragraph()
        _campo(p.add_run(), 'TOC \\o "1-2" \\h \\z \\u')

    def salto(self):
        self.d.add_paragraph().add_run().add_break(WD_BREAK.PAGE)

    def seccion(self, horizontal):
        s = self.d.add_section(WD_SECTION.NEW_PAGE)
        w, h = Cm(21.59), Cm(27.94)
        if horizontal:
            s.orientation = WD_ORIENT.LANDSCAPE; s.page_width, s.page_height = h, w
        else:
            s.orientation = WD_ORIENT.PORTRAIT; s.page_width, s.page_height = w, h
        s.different_first_page_header_footer = False
        return s

    def ancho(self):
        s = self.d.sections[-1]
        return (s.page_width - s.left_margin - s.right_margin) / 914400 * 2.54  # cm

    # ---------- texto ----------
    def h1(self, t, nueva_pagina=True):
        if nueva_pagina and len(self.d.paragraphs) > 0:
            p = self.d.add_heading(t, 1); p.paragraph_format.page_break_before = True
        else:
            p = self.d.add_heading(t, 1)
        # filete rojo bajo el título
        pbdr = OxmlElement("w:pBdr"); b = OxmlElement("w:bottom")
        for k, v in (("w:val", "single"), ("w:sz", "12"), ("w:space", "4"), ("w:color", "C62828")):
            b.set(qn(k), v)
        pbdr.append(b); p._p.get_or_add_pPr().append(pbdr)
        return p

    def h2(self, t):
        return self.d.add_heading(t, 2)

    def h3(self, t):
        return self.d.add_heading(t, 3)

    def p(self, t, size=None, color=None, align=None, after=None, italic=False, keep=False):
        par = self.d.add_paragraph()
        inline(par, t, size=size, color=color)
        if italic:
            for r in par.runs:
                r.italic = True
        if align == "c":
            par.alignment = WD_ALIGN_PARAGRAPH.CENTER
        if after is not None:
            par.paragraph_format.space_after = Pt(after)
        if keep:
            par.paragraph_format.keep_with_next = True
        return par

    def bullets(self, items, nivel=1):
        for it in items:
            if isinstance(it, (list, tuple)):
                self.bullets(it, 2)
                continue
            par = self.d.add_paragraph(style="List Bullet" if nivel == 1 else "List Bullet 2")
            inline(par, it)

    def pasos(self, items, sangria=0.6):
        """Lista numerada escrita a mano (los flujos de los casos de uso)."""
        for i, it in enumerate(items, 1):
            if isinstance(it, tuple):
                num, txt = it
            else:
                num, txt = f"{i}.", it
            par = self.d.add_paragraph()
            par.paragraph_format.left_indent = Cm(sangria + 0.6)
            par.paragraph_format.first_line_indent = Cm(-0.6)
            par.paragraph_format.space_after = Pt(2)
            inline(par, f"{num}\t{txt}")
            par.paragraph_format.tab_stops.add_tab_stop(Cm(sangria + 0.6))

    def nota(self, t, titulo=None, fondo="F6EAEA"):
        tb = self.d.add_table(rows=1, cols=1)
        tb.alignment = WD_TABLE_ALIGNMENT.CENTER
        c = tb.cell(0, 0)
        _shade(c._tc, fondo)
        _bordes(tb, "FFFFFF", izq="C62828")
        c.paragraphs[0].paragraph_format.space_after = Pt(2)
        if titulo:
            inline(c.paragraphs[0], titulo, size=10, bold=True, color=ROJO)
            par = c.add_paragraph()
        else:
            par = c.paragraphs[0]
        lineas = t if isinstance(t, list) else [t]
        for i, ln in enumerate(lineas):
            if i:
                par = c.add_paragraph()
            par.paragraph_format.space_after = Pt(2)
            inline(par, ln, size=10)
        self.d.add_paragraph().paragraph_format.space_after = Pt(0)

    def codigo(self, t):
        for ln in t.split("\n"):
            par = self.d.add_paragraph()
            par.paragraph_format.space_after = Pt(0)
            par.paragraph_format.left_indent = Cm(0.5)
            r = par.add_run(ln); r.font.name = F_COD; r.font.size = Pt(9)
            r._r.get_or_add_rPr().get_or_add_rFonts().set(qn("w:hAnsi"), F_COD)
        self.d.add_paragraph().paragraph_format.space_after = Pt(0)

    # ---------- figuras y tablas ----------
    def figura(self, ruta, ancho_cm, leyenda):
        self.nfig += 1
        par = self.d.add_paragraph(); par.alignment = WD_ALIGN_PARAGRAPH.CENTER
        par.paragraph_format.keep_with_next = True
        par.add_run().add_picture(ruta, width=Cm(ancho_cm))
        cap = self.d.add_paragraph(style="Caption"); cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
        inline(cap, f"**Figura {self.nfig}.** {leyenda}", size=9, color=GRIS)
        return self.nfig

    def capturas(self, items, ancho_cm=4.6, leyenda=None):
        """Varias capturas de celular lado a lado, cada una con su pie en la misma celda."""
        tb = self.d.add_table(rows=1, cols=len(items))
        tb.alignment = WD_TABLE_ALIGNMENT.CENTER
        _bordes(tb, "FFFFFF")
        for i, (ruta, pie) in enumerate(items):
            c = tb.cell(0, i); c.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.TOP
            pp = c.paragraphs[0]; pp.alignment = WD_ALIGN_PARAGRAPH.CENTER
            pp.add_run().add_picture(ruta, width=Cm(ancho_cm))
            _borde_imagen(pp)
            c2 = c.add_paragraph(); c2.alignment = WD_ALIGN_PARAGRAPH.CENTER
            c2.paragraph_format.space_before = Pt(3)
            inline(c2, pie, size=8.5, color=GRIS)
        _no_partir(tb)
        if leyenda:
            self.nfig += 1
            cap = self.d.add_paragraph(style="Caption"); cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
            inline(cap, f"**Figura {self.nfig}.** {leyenda}", size=9, color=GRIS)
        else:
            self.d.add_paragraph().paragraph_format.space_after = Pt(4)
        return self.nfig

    def tabla(self, cab, filas, anchos=None, tam=9, titulo=None, primera_negrita=False, centrar=()):
        if titulo:
            self.ntab += 1
            par = self.d.add_paragraph()
            par.paragraph_format.keep_with_next = True
            par.paragraph_format.space_after = Pt(3)
            inline(par, f"**Tabla {self.ntab}.** {titulo}", size=9.5, color=GRIS)
        tb = self.d.add_table(rows=1, cols=len(cab))
        tb.alignment = WD_TABLE_ALIGNMENT.CENTER
        tb.autofit = False
        total = self.ancho()
        if anchos is None:
            anchos = [1] * len(cab)
        k = total / sum(anchos)
        anchos = [a * k for a in anchos]
        for i, t in enumerate(cab):
            c = tb.rows[0].cells[i]
            _shade(c._tc, "171717")
            par = c.paragraphs[0]
            inline(par, t, size=tam, color=RGBColor(0xFF, 0xFF, 0xFF), bold=True)
            par.paragraph_format.keep_with_next = True
        _cabecera_repetida(tb.rows[0])
        for n, fila in enumerate(filas):
            cells = tb.add_row().cells
            for i, t in enumerate(fila):
                par = cells[i].paragraphs[0]
                lineas = t if isinstance(t, list) else [str(t)]
                for j, ln in enumerate(lineas):
                    if j:
                        par = cells[i].add_paragraph()
                    inline(par, ln, size=tam, bold=(primera_negrita and i == 0))
                    par.paragraph_format.space_after = Pt(1)
                    par.paragraph_format.line_spacing = 1.0
                    if i in centrar:
                        par.alignment = WD_ALIGN_PARAGRAPH.CENTER
                if n % 2 == 1:
                    _shade(cells[i]._tc, "F4F4F4")
        for row in tb.rows:
            _no_partir_fila(row)
            for i, c in enumerate(row.cells):
                c.width = Cm(anchos[i])
                _margen_celda(c)
        _bordes(tb, "C8C8C8")
        self.d.add_paragraph().paragraph_format.space_after = Pt(2)
        return tb

    def guardar(self, ruta):
        self.d.save(ruta)


def _bordes(tb, color, izq=None):
    tblPr = tb._tbl.tblPr
    b = OxmlElement("w:tblBorders")
    for lado in ("top", "left", "bottom", "right", "insideH", "insideV"):
        e = OxmlElement(f"w:{lado}")
        col = izq if (lado == "left" and izq) else color
        e.set(qn("w:val"), "single")
        e.set(qn("w:sz"), "24" if (lado == "left" and izq) else "4")
        e.set(qn("w:space"), "0"); e.set(qn("w:color"), col)
        b.append(e)
    tblPr.append(b)


def _margen_celda(c):
    tcPr = c._tc.get_or_add_tcPr()
    m = OxmlElement("w:tcMar")
    for lado, v in (("top", 40), ("bottom", 40), ("left", 80), ("right", 80)):
        e = OxmlElement(f"w:{lado}"); e.set(qn("w:w"), str(v)); e.set(qn("w:type"), "dxa"); m.append(e)
    tcPr.append(m)


def _cabecera_repetida(row):
    trPr = row._tr.get_or_add_trPr()
    e = OxmlElement("w:tblHeader"); e.set(qn("w:val"), "true"); trPr.append(e)


def _no_partir_fila(row):
    trPr = row._tr.get_or_add_trPr()
    e = OxmlElement("w:cantSplit"); e.set(qn("w:val"), "true"); trPr.append(e)


def _no_partir(tb):
    for row in tb.rows:
        _no_partir_fila(row)
        for c in row.cells:
            for p in c.paragraphs:
                p.paragraph_format.keep_with_next = True


def _borde_imagen(par):
    pPr = par._p.get_or_add_pPr()
    pbdr = OxmlElement("w:pBdr")
    for lado in ("top", "left", "bottom", "right"):
        e = OxmlElement(f"w:{lado}")
        e.set(qn("w:val"), "single"); e.set(qn("w:sz"), "4"); e.set(qn("w:space"), "1"); e.set(qn("w:color"), "BDBDBD")
        pbdr.append(e)
    pPr.append(pbdr)


def tablas_md(ruta):
    """Lee las tablas de un .md: devuelve {título de la sección más cercana: [(cabecera, filas)]}."""
    out, titulo, actual = {}, None, None
    for ln in open(ruta, encoding="utf-8").read().splitlines():
        if ln.startswith("#"):
            titulo = ln.lstrip("#").strip(); actual = None
            continue
        if ln.startswith("|"):
            celdas = [c.strip() for c in ln.strip().strip("|").split("|")]
            if set("".join(celdas)) <= set("-: "):
                continue
            if actual is None:
                actual = (celdas, [])
                out.setdefault(titulo, []).append(actual)
            else:
                actual[1].append(celdas)
        else:
            actual = None
    return out
