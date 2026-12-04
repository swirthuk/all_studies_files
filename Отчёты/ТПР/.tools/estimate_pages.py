import io, sys

from docx import Document
from docx.oxml.ns import qn
from docx.table import Table
from docx.text.paragraph import Paragraph

path = sys.argv[1]
doc = Document(path)
body = doc.element.body

# Count explicit page breaks to estimate on which page each heading falls.
# Each heading is preceded by a page break, so the page number of heading k
# equals (number of breaks before it) + 1.
page = 1
results = []
for child in body.iterchildren():
    if child.tag == qn('w:p'):
        p = Paragraph(child, doc)
        # explicit page break inside a run?
        brs = child.findall('.//' + qn('w:br'))
        has_break = any(b.get(qn('w:type')) == 'page' for b in brs)
        if has_break:
            page += 1
        if p.style.name.startswith('Heading'):
            results.append((page, p.style.name, p.text))

out = []
for pg, style, text in results:
    out.append('%-10s %3d  %s' % (style, pg, text))
io.open(sys.argv[2], 'w', encoding='utf-8').write('\n'.join(out))
print('headings:', len(results))
