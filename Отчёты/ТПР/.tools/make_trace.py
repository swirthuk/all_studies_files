import io, re, os

work = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'java')
src = io.open(os.path.join(work, 'SimplexMethod.java'), encoding='utf-8-sig').read()

src = src.replace('public class SimplexMethod', 'public class SimplexTrace')
src = src.replace('public SimplexMethod()', 'public SimplexTrace()')

# dump the F row source coefficients during canonicalisation
src = src.replace(
    '        objectiveRow.add(0.0);\n        table.add(objectiveRow);',
    '        objectiveRow.add(0.0);\n        table.add(objectiveRow);\n'
    '        System.err.println("TRACE isMax=" + isMax + " objective=" + objective + " Frow=" + objectiveRow);')

src = src.replace(
    '    private boolean checkFeasibility() {',
    '    private boolean checkFeasibility() { System.err.println("TRACE feasible? rows=" + table.size()); '
    'for (int t = 0; t < table.size(); t++) System.err.println("  row" + t + " " + table.get(t));')

src = src.replace('int row = findFeasibilityRow();',
                  'int row = findFeasibilityRow(); System.err.println("TRACE feas row=" + row + " basis=" + basis);')
src = src.replace('int column = findFeasibilityColumn(row);',
                  'int column = findFeasibilityColumn(row); System.err.println("TRACE feas col=" + column);')
src = src.replace('int row = findOptimalityRow(column);',
                  'int row = findOptimalityRow(column); System.err.println("TRACE opt row=" + row + " col=" + column);')
src = src.replace('int column = findOptimalityColumn();',
                  'int column = findOptimalityColumn(); System.err.println("TRACE opt col=" + column);')

io.open(os.path.join(work, 'SimplexTrace.java'), 'w', encoding='utf-8').write(src)
print('ok')
