"""Минимальный генератор формул OMML (Office Math) для python-docx.

Поддерживает то, что нужно отчёту: суммы, дроби, индексы, надчёркивания и
свободный текст с символами. Формулы вставляются как нативный объект Word,
поэтому в документе они выглядят и редактируются как обычные формулы.
"""
from docx.oxml import parse_xml
from docx.oxml.ns import nsmap

M_NS = 'http://schemas.openxmlformats.org/officeDocument/2006/math'
W_NS = 'http://schemas.openxmlformats.org/wordprocessingml/2006/main'

NSDECL = 'xmlns:m="%s" xmlns:w="%s"' % (M_NS, W_NS)


def _esc(text):
    return (text.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')
                .replace('"', '&quot;'))


def run(text, italic=True):
    """Математический прогон (символ)."""
    props = '' if italic else '<m:rPr><m:sty m:val="p"/></m:rPr>'
    return '<m:r>%s<m:t xml:space="preserve">%s</m:t></m:r>' % (props, _esc(text))


def plain(text):
    """Прямой (не курсивный) текст: цифры, знаки, слова."""
    return run(text, italic=False)


def sub(base, subscript):
    return '<m:sSub><m:e>%s</m:e><m:sub>%s</m:sub></m:sSub>' % (base, subscript)


def sup(base, superscript):
    return '<m:sSup><m:e>%s</m:e><m:sup>%s</m:sup></m:sSup>' % (base, superscript)


def frac(num, den):
    return '<m:f><m:num>%s</m:num><m:den>%s</m:den></m:f>' % (num, den)


def nary_sum(subscript, body):
    """Сумма с нижним пределом: знак суммы, под ним нижний индекс."""
    return ('<m:nary><m:naryPr><m:chr m:val="\u2211"/><m:limLoc m:val="undOvr"/>'
            '<m:supHide m:val="1"/></m:naryPr>'
            '<m:sub>%s</m:sub><m:sup/><m:e>%s</m:e></m:nary>') % (subscript, body)


def bar(body):
    return '<m:bar><m:barPr><m:pos m:val="top"/></m:barPr><m:e>%s</m:e></m:bar>' % body


def omath_xml(parts):
    """Собирает <m:oMath> из списка частей."""
    return '<m:oMath %s>%s</m:oMath>' % (NSDECL, ''.join(parts))


def add_math(paragraph, parts):
    """Добавляет формулу в конец абзаца."""
    element = parse_xml(omath_xml(parts))
    paragraph._p.append(element)
    return element


def add_reference(paragraph, number):
    """Номер формулы (Р.Н) справа: табуляция+номер в отдельном прогоне."""
    from docx.shared import Pt, Cm
    from docx.enum.text import WD_TAB_ALIGNMENT
    pf = paragraph.paragraph_format
    pf.tab_stops.add_tab_stop(Cm(15.5), WD_TAB_ALIGNMENT.RIGHT)
    r = paragraph.add_run()
    r.add_tab()
    r2 = paragraph.add_run('(%s)' % number)
    r2.font.name = 'Times New Roman'
    r2.font.size = Pt(14)
    return r2
