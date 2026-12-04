import sys, io
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='replace')
from docx import Document
from docx.oxml.ns import qn

doc = Document(sys.argv[1])
body = doc.element.body
idx = 0
for child in body.iterchildren():
    if child.tag == qn('w:p'):
        blips = child.findall('.//' + qn('a:blip'))
        if blips:
            ids = [b.get(qn('r:embed')) for b in blips]
            names = [doc.part.related_parts[i].partname for i in ids if i]
            print(idx, names)
    idx += 1
