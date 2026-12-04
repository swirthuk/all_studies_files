import sys
import io
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
from docx import Document
from docx.shared import Pt
from docx.table import Table
from docx.text.paragraph import Paragraph
from docx.oxml.ns import qn

path = sys.argv[1]
doc = Document(path)

print("=== SECTION ===")
for s in doc.sections:
    print("page", s.page_width, s.page_height, "margins", s.left_margin, s.right_margin, s.top_margin, s.bottom_margin)

print("=== BODY ===")


def iter_block_items(parent):
    body = parent.element.body
    for child in body.iterchildren():
        if child.tag == qn('w:p'):
            yield Paragraph(child, parent)
        elif child.tag == qn('w:tbl'):
            yield Table(child, parent)


idx = 0
for block in iter_block_items(doc):
    if isinstance(block, Paragraph):
        style = block.style.name if block.style is not None else None
        pf = block.paragraph_format
        align = block.alignment
        runs = []
        for r in block.runs:
            f = r.font
            runs.append((r.text, f.name, f.size.pt if f.size else None, f.bold, f.italic))
        print(f"[{idx}] P style={style!r} align={align} indent={pf.first_line_indent} ls={pf.line_spacing} before={pf.space_before} after={pf.space_after} text={block.text!r}")
        print(f"      runs={runs[:4]}")
    else:
        print(f"[{idx}] TABLE rows={len(block.rows)} cols={len(block.columns)} style={block.style.name if block.style else None}")
        for row in block.rows[:3]:
            print("      ", [c.text for c in row.cells])
    idx += 1
