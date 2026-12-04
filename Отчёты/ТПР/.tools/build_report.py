# -*- coding: utf-8 -*-
"""Генератор отчёта по ОС ТУСУР 01-2021 (СТО 02069326.1.01-2021).

Отчёт по индивидуальному заданию «Линейное программирование (симплекс-метод)»
по дисциплине «Теория принятия решений».
"""
import io
import os
import sys

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING, WD_BREAK
from docx.enum.text import WD_TAB_ALIGNMENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import omml  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
MEDIA = os.path.join(HERE, 'media')
OUT = os.path.join(os.path.dirname(HERE), 'ТПР_ОС_ТУСУР.docx')

FONT = 'Times New Roman'
SIZE = Pt(14)
INDENT = Cm(1.25)

# Иллюстрации, переномятся из исходного отчёта (файлы изображений не меняются)
FIG = {
    'condition_resources': 'image1.png',
    'input_resources': 'image2.png',
    'output_resources': 'image3.png',
    'condition_transport': 'image4.png',
    'input_transport': 'image5.png',
    'output_transport': 'image6.png',
    'condition_assignment': 'image7.png',
    'input_assignment': 'image8.png',
    'output_assignment': 'image9.png',
    'condition_tsp': 'image10.png',
    'output_tsp_1': 'image11.png',
    'output_tsp_2': 'image12.png',
}

# Ширины иллюстраций (см), подобранные по исходным пропорциям
FIG_WIDTH = {
    'condition_resources': 15.0,
    'input_resources': 10.0,
    'output_resources': 14.0,
    'condition_transport': 15.0,
    'input_transport': 14.5,
    'output_transport': 13.0,
    'condition_assignment': 15.0,
    'input_assignment': 10.0,
    'output_assignment': 12.5,
    'condition_tsp': 15.0,
    'output_tsp_1': 14.0,
    'output_tsp_2': 9.5,
}


# --------------------------------------------------------------------------
# стили и общие помощники
# --------------------------------------------------------------------------
def setup_document():
    doc = Document()

    # Поля по п. 5.1.3: левое 30, правое 15, верхнее и нижнее 20 мм. А4.
    sec = doc.sections[0]
    sec.page_width = Cm(21.0)
    sec.page_height = Cm(29.7)
    sec.left_margin = Cm(3.0)
    sec.right_margin = Cm(1.5)
    sec.top_margin = Cm(2.0)
    sec.bottom_margin = Cm(2.0)
    sec.header_distance = Cm(1.0)
    sec.footer_distance = Cm(1.0)

    # Основной стиль: TNR 14, 1.5 интервал, по ширине, отступ 1,25 см (п. 5.1.3, 5.1.4)
    normal = doc.styles['Normal']
    normal.font.name = FONT
    normal.font.size = SIZE
    normal.font.color.rgb = RGBColor(0, 0, 0)
    normal.element.rPr.rFonts.set(qn('w:eastAsia'), FONT)
    normal.element.rPr.rFonts.set(qn('w:cs'), FONT)
    pf = normal.paragraph_format
    pf.line_spacing = 1.5
    pf.space_before = Pt(0)
    pf.space_after = Pt(0)
    pf.first_line_indent = INDENT
    pf.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY

    # Заголовки: полужирные, по центру, без отступа (п. 5.4.2)
    for name, size, before in (('Heading 1', 14, 0), ('Heading 2', 14, 0), ('Heading 3', 14, 0)):
        st = doc.styles[name]
        st.font.name = FONT
        st.font.size = Pt(size)
        st.font.bold = True
        st.font.italic = False
        st.font.color.rgb = RGBColor(0, 0, 0)
        st.element.rPr.rFonts.set(qn('w:eastAsia'), FONT)
        st.element.rPr.rFonts.set(qn('w:cs'), FONT)
        p = st.paragraph_format
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.first_line_indent = Cm(0)
        p.left_indent = Cm(0)
        p.line_spacing = 1.5
        p.space_before = Pt(before)
        p.space_after = Pt(0)
        p.keep_with_next = True
        # запрет переноса слов в заголовках (п. 5.4.2)
        p.element.get_or_add_pPr()

    # Нумерация страниц: колонтитул с полем PAGE, по центру, без точки (п. 5.11.2)
    footer = sec.footer
    footer.is_linked_to_previous = False
    fp = footer.paragraphs[0]
    fp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    fp.paragraph_format.first_line_indent = Cm(0)
    fp.paragraph_format.line_spacing = 1.0
    add_field(fp, 'PAGE')

    # На титульном листе номер не печатается (п. 5.11.1)
    sec.different_first_page_header_footer = True
    first_footer = sec.first_page_footer
    first_footer.is_linked_to_previous = False
    ffp = first_footer.paragraphs[0]
    ffp.paragraph_format.first_line_indent = Cm(0)
    return doc


def add_field(paragraph, instr):
    r1 = paragraph.add_run()
    fc = OxmlElement('w:fldChar')
    fc.set(qn('w:fldCharType'), 'begin')
    r1._r.append(fc)

    r2 = paragraph.add_run()
    it = OxmlElement('w:instrText')
    it.set(qn('xml:space'), 'preserve')
    it.text = ' %s ' % instr
    r2._r.append(it)

    r3 = paragraph.add_run()
    fc2 = OxmlElement('w:fldChar')
    fc2.set(qn('w:fldCharType'), 'separate')
    r3._r.append(fc2)

    r4 = paragraph.add_run('1')
    r4.font.name = FONT
    r4.font.size = SIZE

    r5 = paragraph.add_run()
    fc3 = OxmlElement('w:fldChar')
    fc3.set(qn('w:fldCharType'), 'end')
    r5._r.append(fc3)


def add_fixed_text(paragraph, text, bold=False, italic=False, size=None):
    r = paragraph.add_run(text)
    r.font.name = FONT
    r.font.size = size or SIZE
    r.font.bold = bold
    r.font.italic = italic
    r.font.color.rgb = RGBColor(0, 0, 0)
    r._element.rPr.rFonts.set(qn('w:eastAsia'), FONT)
    return r


def rich(paragraph, parts, size=None):
    """parts: список (текст, признак-полужирности)."""
    for text, bold in parts:
        add_fixed_text(paragraph, text, bold=bold, size=size)
    return paragraph


def p_body(doc, text='', bold_prefix=None, align=None, indent=True):
    p = doc.add_paragraph()
    p.paragraph_format.first_line_indent = INDENT if indent else Cm(0)
    if align is not None:
        p.alignment = align
    if bold_prefix and text.startswith(bold_prefix):
        add_fixed_text(p, bold_prefix, bold=True)
        add_fixed_text(p, text[len(bold_prefix):])
    else:
        add_fixed_text(p, text)
    return p


def p_center(doc, text='', bold=False, size=None, keep=False, indent=Cm(0)):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = indent
    if keep:
        p.paragraph_format.keep_with_next = True
    add_fixed_text(p, text, bold=bold, size=size)
    return p


def p_empty(doc):
    p = doc.add_paragraph()
    p.paragraph_format.first_line_indent = Cm(0)
    return p


def h1(doc, text, page_break=True):
    if page_break:
        doc.add_page_break()
    p = doc.add_paragraph(style='Heading 1')
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = Cm(0)
    p.paragraph_format.left_indent = Cm(0)
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(0)
    add_fixed_text(p, text, bold=True)
    return p


def h2(doc, text):
    p = doc.add_paragraph(style='Heading 2')
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = Cm(0)
    p.paragraph_format.left_indent = Cm(0)
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(0)
    add_fixed_text(p, text, bold=True)
    return p


def h3(doc, text):
    p = doc.add_paragraph(style='Heading 3')
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = Cm(0)
    p.paragraph_format.left_indent = Cm(0)
    p.paragraph_format.space_before = Pt(0)
    p.paragraph_format.space_after = Pt(0)
    add_fixed_text(p, text, bold=True)
    return p


def list_item(doc, text, marker='\u2013', indent_level=1):
    """Перечисление с абзацного отступа (п. 5.3.4, 5.3.5)."""
    p = doc.add_paragraph()
    p.paragraph_format.first_line_indent = INDENT
    p.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    add_fixed_text(p, '%s\u00a0%s' % (marker, text))
    return p


def formula(doc, parts, number=None, centered=True):
    """Формула отдельной строкой, номер справа (п. 5.7.1, 5.7.4)."""
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    p.paragraph_format.first_line_indent = Cm(0)
    p.paragraph_format.line_spacing = 1.5
    # рамка: формула по центру, номер у правого края
    pf = p.paragraph_format
    pf.tab_stops.add_tab_stop(Cm(7.75), WD_TAB_ALIGNMENT.CENTER)
    if number:
        pf.tab_stops.add_tab_stop(Cm(15.5), WD_TAB_ALIGNMENT.RIGHT)
    p.paragraph_format.first_line_indent = Cm(0)
    r = p.add_run()
    r.add_tab()
    omml.add_math(p, parts)
    if number:
        r2 = p.add_run()
        r2.add_tab()
        add_fixed_text(p, '(%s)' % number)
    return p


def figure(doc, key, caption):
    """Рисунок по центру и подпись «Рисунок Р.Н – Название» (п. 5.6.4)."""
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.first_line_indent = Cm(0)
    p.paragraph_format.line_spacing = 1.0
    p.paragraph_format.keep_with_next = True
    p.add_run().add_picture(os.path.join(MEDIA, FIG[key]), width=Cm(FIG_WIDTH[key]))
    c = doc.add_paragraph()
    c.alignment = WD_ALIGN_PARAGRAPH.CENTER
    c.paragraph_format.first_line_indent = Cm(0)
    c.paragraph_format.line_spacing = 1.0
    c.paragraph_format.space_after = Pt(6)
    add_fixed_text(c, caption, size=Pt(12))
    return c


def set_cell_borders(cell, top=None, bottom=None, left=None, right=None):
    tcPr = cell._tc.get_or_add_tcPr()
    borders = tcPr.find(qn('w:tcBorders'))
    if borders is None:
        borders = OxmlElement('w:tcBorders')
        tcPr.append(borders)
    for edge, val in (('top', top), ('bottom', bottom), ('left', left), ('right', right)):
        if val is None:
            continue
        el = borders.find(qn('w:%s' % edge))
        if el is None:
            el = OxmlElement('w:%s' % edge)
            borders.append(el)
        el.set(qn('w:val'), val)


def table(doc, caption, header, rows, widths=None, size=Pt(12), align_center_cols=None):
    """Таблица с названием над ней «Таблица Р.Н – Название» (п. 5.5.4)."""
    cap = doc.add_paragraph()
    cap.paragraph_format.first_line_indent = Cm(0)
    cap.alignment = WD_ALIGN_PARAGRAPH.LEFT
    cap.paragraph_format.space_before = Pt(6)
    cap.paragraph_format.keep_with_next = True
    add_fixed_text(cap, caption, size=size)

    ncols = len(header) if header else len(rows[0])
    t = doc.add_table(rows=0, cols=ncols)
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    t.autofit = False
    tbl = t._tbl
    tblPr = tbl.tblPr
    # обычные линии: слева, справа, снизу (п. 5.5.2)
    borders = OxmlElement('w:tblBorders')
    for edge in ('top', 'left', 'bottom', 'right', 'insideH', 'insideV'):
        el = OxmlElement('w:%s' % edge)
        el.set(qn('w:val'), 'single')
        el.set(qn('w:sz'), '4')
        el.set(qn('w:space'), '0')
        el.set(qn('w:color'), '000000')
        borders.append(el)
    tblPr.append(borders)

    align_center_cols = align_center_cols or set()

    def fill_row(values, bold=False, is_header=False):
        row = t.add_row()
        for idx, val in enumerate(values):
            cell = row.cells[idx]
            cell.text = ''
            para = cell.paragraphs[0]
            para.paragraph_format.first_line_indent = Cm(0)
            para.paragraph_format.line_spacing = 1.0
            para.paragraph_format.space_before = Pt(0)
            para.paragraph_format.space_after = Pt(0)
            if is_header or idx in align_center_cols:
                para.alignment = WD_ALIGN_PARAGRAPH.CENTER
            else:
                para.alignment = WD_ALIGN_PARAGRAPH.CENTER if idx else WD_ALIGN_PARAGRAPH.LEFT
            add_fixed_text(para, str(val), bold=bold, size=size)
            if is_header:
                set_cell_borders(cell, bottom='single')
        return row

    if header:
        fill_row(header, bold=False, is_header=True)
    for row in rows:
        fill_row(row, bold=False)

    if widths:
        for row in t.rows:
            for idx, w in enumerate(widths):
                row.cells[idx].width = Cm(w)
        # повторяем ширину и в сетке таблицы
        for idx, w in enumerate(widths):
            grid = tbl.tblGrid.findall(qn('w:gridCol'))
            if idx < len(grid):
                grid[idx].w = Cm(w)
    return t


def need_no_break(paragraph):
    paragraph.paragraph_format.keep_with_next = True
