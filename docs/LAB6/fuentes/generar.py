# Genera docs/LAB6/InkFlow_Documento_Tecnico_Final.docx
# Uso: python generar.py <ruta del repositorio>
import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from docgen import Doc, tablas_md
import parte1, parte2, parte3

REPO = os.path.abspath(sys.argv[1])
AQUI = os.path.dirname(os.path.abspath(__file__))
IMG = {
    "proceso": os.path.join(AQUI, "img", "l12_p2_0.png"),
    "cu": os.path.join(AQUI, "img", "l12_p30_0.png"),
    "contexto": os.path.join(REPO, "docs", "LAB3", "fuentes", "contexto.png"),
    "clases": os.path.join(REPO, "docs", "LAB3", "fuentes", "clases.png"),
    "secuencia": os.path.join(REPO, "docs", "LAB3", "fuentes", "secuencia.png"),
    "logica": os.path.join(REPO, "LAB4", "fuentes", "logica.png"),
    "despliegue": os.path.join(REPO, "LAB4", "fuentes", "despliegue.png"),
    "clases_ref": os.path.join(REPO, "LAB4", "fuentes", "clases_ref.png"),
    "wireframes": os.path.join(REPO, "LAB4", "fuentes", "wireframes.png"),
}
EV = os.path.join(REPO, "docs", "LAB6", "evidencia") + os.sep
MD = tablas_md(os.path.join(REPO, "docs", "LAB6", "plan-de-pruebas.md"))

# Resultados de las pruebas en celulares reales (pauta docs/LAB6/pauta-celulares.md).
# Cuando se ejecuten, completar así:
# "CP-MAN-02": {"por": "Franklin Miranda", "fecha": "16-dic-2026", "resultado": "Pasa", "obs": "..."},
MANUAL = {
    "CP-MAN-01": {"por": "Simón Farías", "fecha": "3-dic-2026", "resultado": "Pasa", "obs": "Automatizado desde el L6 en CP-SIS-01 a 13"},
}

D = Doc()
D.encabezado("InkFlow · Documento técnico final · FISO 2-2026")
parte1.portada(D, REPO, IMG)
parte1.historial(D)
parte1.introduccion(D, IMG)
parte1.problema(D, IMG)
parte1.requerimientos(D, IMG)
parte2.modelado(D, IMG)
parte2.arquitectura(D, IMG)
parte2.implementacion(D, IMG, EV)
parte3.pruebas(D, EV, MD, MANUAL)
parte3.matriz(D)
parte3.cierre(D, MANUAL)
parte3.anexos(D, MD, EV)

salida = os.path.join(REPO, "docs", "LAB6", "InkFlow_Documento_Tecnico_Final.docx")
D.guardar(salida)
print("ok", salida, "figuras:", D.nfig)
