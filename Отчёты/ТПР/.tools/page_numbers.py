import io, os, sys

pdf_path = sys.argv[1]
out = sys.argv[2]

try:
    from pypdf import PdfReader
except ImportError:
    from PyPDF2 import PdfReader

reader = PdfReader(pdf_path)
print('pages', len(reader.pages))

targets = [
    'Оглавление', 'Введение', '1 АЛГОРИТМ', '1.1 Постановка', '1.2 Шаги',
    '1.3 Симплекс', '2 ПРОГРАММНАЯ', '2.1 Общая', '2.2 Реализация симплекс',
    '2.3 Реализация метода', '2.4 Реализация венгерского', '2.5 Реализация метода ветвей',
    '3 РЕШЕНИЕ', '3.1 Задача о ресурсах', '3.2 Транспортная', '3.3 Задача о назначениях',
    '3.4 Задача коммивояжёра', '3.5 Сопоставление', 'Заключение',
    'Список использованных', 'Приложение А', 'Приложение Б',
]

found = {}
for i, page in enumerate(reader.pages, start=1):
    text = page.extract_text() or ''
    flat = ' '.join(text.split())
    for t in targets:
        if t in found:
            continue
        if t in flat:
            found[t] = i

lines = []
for t in targets:
    lines.append('%-32s -> %s' % (t, found.get(t)))
io.open(out, 'w', encoding='utf-8').write('\n'.join(lines))
