import sys, io
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
from docx import Document
from docx.oxml.ns import qn

doc = Document(sys.argv[1])
t = doc.tables[0]
print("TABLE style:", t.style.name if t.style else None)
print("tblBorders:", t._tbl.tblPr.xml[:1500])
print()
for r, row in enumerate(t.rows):
    cells = []
    for c in row.cells:
        cells.append(c.text)
    print(r, cells)
print()
print("row0 xml:", t.rows[0]._tr.xml[:2000])
