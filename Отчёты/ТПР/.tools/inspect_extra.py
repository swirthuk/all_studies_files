import sys, io
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
from docx import Document
from docx.oxml.ns import qn

path = sys.argv[1]
doc = Document(path)
body = doc.element.body
idx = 0
for child in body.iterchildren():
    if child.tag == qn('w:p'):
        has_draw = child.findall('.//' + qn('w:drawing'))
        has_pict = child.findall('.//' + qn('w:pict'))
        has_br = child.findall('.//' + qn('w:br'))
        math = child.findall('.//' + qn('m:oMath'))
        if has_draw or has_pict:
            ext = child.findall('.//' + qn('wp:extent'))
            sizes = [(e.get('cx'), e.get('cy')) for e in ext]
            print(f"[{idx}] IMAGE count={len(has_draw)+len(has_pict)} sizes={sizes}")
    elif child.tag == qn('w:tbl'):
        rows = child.findall('.//' + qn('w:tr'))
        print(f"[{idx}] TABLE rows={len(rows)}")
    idx += 1
print("---- headers/footers ----")
for s in doc.sections:
    for part_name, part in (("header", s.header), ("footer", s.footer), ("first_page_footer", s.first_page_footer)):
        try:
            txt = " | ".join(p.text for p in part.paragraphs)
            flds = part.paragraphs
            xml = part._element.xml
            has_page = 'PAGE' in xml
            print(part_name, "linked=", part.is_linked_to_previous, "PAGE_field=", has_page, "text=", repr(txt))
        except Exception as e:
            print(part_name, "ERR", e)
print("---- core styles ----")
for name in ("Normal", "Heading 1", "Heading 2", "Heading 3", "Название таблицы"):
    try:
        st = doc.styles[name]
        f = st.font
        pf = st.paragraph_format
        print(name, "font=", f.name, f.size.pt if f.size else None, "bold=", f.bold, "ls=", pf.line_spacing, "indent=", pf.first_line_indent, "before=", pf.space_before, "after=", pf.space_after, "align=", pf.alignment)
    except KeyError:
        print(name, "MISSING")
