# -*- coding: utf-8 -*-
"""Сборка документа отчёта по ОС ТУСУР 01-2021."""

import os
import sys

from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.shared import Cm, Pt

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import build_report as B
import report_content as C
import report_tail as T


def add_text_helper(paragraph, text, bold=False, italic=False, size=None):
    return B.add_fixed_text(paragraph, text, bold=bold, italic=italic, size=size)


def build():
    doc = B.setup_document()
    helpers = {
        'h1': B.h1,
        'h2': B.h2,
        'h3': B.h3,
        'p_body': B.p_body,
        'p_center': B.p_center,
        'p_empty': B.p_empty,
        'list_item': B.list_item,
        'formula': B.formula,
        'figure': B.figure,
        'table': B.table,
        'add_text': add_text_helper,
    }

    # ---------- Титульный лист (форма Б, п. 4.2.1, приложение Б) ----------
    B.p_center(doc, 'Министерство науки и высшего образования Российской Федерации')
    B.p_center(doc, 'Федеральное государственное бюджетное образовательное учреждение')
    B.p_center(doc, 'высшего образования')
    B.p_center(doc, 'ТОМСКИЙ ГОСУДАРСТВЕННЫЙ УНИВЕРСИТЕТ СИСТЕМ')
    B.p_center(doc, 'УПРАВЛЕНИЯ И РАДИОЭЛЕКТРОНИКИ (ТУСУР)')
    B.p_center(doc, 'Кафедра экономической математики, информатики и статистики (ЭМИС)')
    for _ in range(4):
        B.p_empty(doc)
    B.p_center(doc, 'ЛИНЕЙНОЕ ПРОГРАММИРОВАНИЕ (СИМПЛЕКС-МЕТОД)', bold=True)
    B.p_empty(doc)
    B.p_center(doc, 'Отчет по индивидуальному заданию')
    B.p_center(doc, 'по дисциплине «Теория принятия решений»')
    for _ in range(2):
        B.p_empty(doc)

    # Блок подписей: студент, руководитель, оценка, дата.
    # Левая граница блока — середина строки, подписи выровнены по центру блока.
    from docx.enum.text import WD_ALIGN_PARAGRAPH as AL

    def sign(text):
        p = doc.add_paragraph()
        p.alignment = AL.CENTER
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.left_indent = Cm(7.5)
        p.paragraph_format.right_indent = Cm(0.5)
        p.paragraph_format.line_spacing = 1.0
        B.add_fixed_text(p, text)
        return p

    sign('Студент гр. 594-2')
    sign('______________ А. А. Танцерев')
    sign('«___» __________ 2026 г.')
    B.p_empty(doc)
    sign('Руководитель')
    sign('доцент каф. ЭМИС, к.т.н.')
    sign('______________ Ю. В. Шабля')
    sign('«___» __________ 2026 г.')
    B.p_empty(doc)
    sign('Оценка __________________')
    for _ in range(4):
        B.p_empty(doc)
    B.p_center(doc, 'Томск 2026')

    # ---------- Оглавление (п. 4.6) ----------
    B.h1(doc, 'Оглавление', page_break=True)
    B.p_empty(doc)
    toc_entries = [
        ('Введение', '3'),
        ('1 АЛГОРИТМ СИМПЛЕКС-МЕТОДА', '5'),
        ('1.1 Постановка задачи линейного программирования', '5'),
        ('1.2 Шаги алгоритма симплекс-метода', '5'),
        ('1.3 Симплекс-таблица и порядок её заполнения', '9'),
        ('2 ПРОГРАММНАЯ РЕАЛИЗАЦИЯ АЛГОРИТМОВ', '10'),
        ('2.1 Общая структура программы', '10'),
        ('2.2 Реализация симплекс-метода', '11'),
        ('2.3 Реализация метода потенциалов', '12'),
        ('2.4 Реализация венгерского алгоритма', '13'),
        ('2.5 Реализация метода ветвей и границ', '13'),
        ('3 РЕШЕНИЕ ЗАДАЧ', '15'),
        ('3.1 Задача о ресурсах', '15'),
        ('3.2 Транспортная задача', '19'),
        ('3.3 Задача о назначениях', '22'),
        ('3.4 Задача коммивояжёра', '25'),
        ('3.5 Сопоставление результатов', '28'),
        ('Заключение', '30'),
        ('Список использованных источников', '31'),
        ('Приложение А (обязательное) Листинг программы SimplexMethod.java', '32'),
        ('Приложение Б (справочное) Анализ ограничений реализации симплекс-метода', '42'),
    ]
    from docx.enum.text import WD_TAB_ALIGNMENT, WD_TAB_LEADER
    for title, page in toc_entries:
        p = doc.add_paragraph()
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.line_spacing = 1.5
        p.paragraph_format.tab_stops.add_tab_stop(
            Cm(15.5), WD_TAB_ALIGNMENT.RIGHT, WD_TAB_LEADER.DOTS)
        B.add_fixed_text(p, title, size=Pt(13))
        r2 = p.add_run()
        r2.add_tab()
        B.add_fixed_text(p, page, size=Pt(13))

    # ---------- Содержание ----------
    C.build_intro(doc, helpers)
    C.build_algorithm(doc, helpers)
    C.build_implementation(doc, helpers)
    C.build_solutions(doc, helpers)
    T.build_conclusion(doc, helpers)
    T.build_sources(doc, helpers)
    T.build_appendix_a(doc, helpers)
    T.build_appendix_b(doc, helpers)

    doc.save(B.OUT)
    print('saved', B.OUT)


if __name__ == '__main__':
    build()
