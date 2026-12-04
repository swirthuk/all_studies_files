from fractions import Fraction as Fr

# Initial tableau exactly as the program builds it (min F = 15x1+10x2):
# x3:  3x1 + 1x2 + x3            = 15
# x4:  1x1 + 8x2      + x4       = 24
# x5: -6x1 - 8x2           + x5  = -24   (6x1+8x2>=24 multiplied by -1)
# F : -15x1 -10x2                = 0
rows = [
    [Fr(3), Fr(1), Fr(1), Fr(0), Fr(0), Fr(15)],
    [Fr(1), Fr(8), Fr(0), Fr(1), Fr(0), Fr(24)],
    [Fr(-6), Fr(-8), Fr(0), Fr(0), Fr(1), Fr(-24)],
    [Fr(-15), Fr(-10), Fr(0), Fr(0), Fr(0), Fr(0)],
]
VAR = ['x1', 'x2', 'x3', 'x4', 'x5']
basis = ['x3', 'x4', 'x5']
FROW = 3


def pivot(T, basis, r, c):
    p = T[r][c]
    T[r] = [v / p for v in T[r]]
    for i in range(len(T)):
        if i == r:
            continue
        f = T[i][c]
        T[i] = [T[i][j] - f * T[r][j] for j in range(len(T[i]))]
    if r != FROW:
        basis[r] = VAR[c]


def show():
    for i in range(4):
        label = 'F' if i == FROW else basis[i]
        print('  %-3s' % label, [float(v) for v in rows[i]])


print('feasibility phase (code: rows i < constraintCount)')
while True:
    neg = [i for i in range(3) if rows[i][5] < 0]
    if not neg:
        break
    r = min(neg, key=lambda i: rows[i][5])
    cols = [j for j in range(5) if rows[r][j] < 0]
    if not cols:
        print('infeasible')
        break
    c = min(cols, key=lambda j: rows[r][j])
    print(' pivot', basis[r], '->', VAR[c])
    pivot(rows, basis, r, c)
    show()

print('optimality phase (code: row of F is table.get(constraintCount) = row 3)')
step = 0
while step < 10:
    step += 1
    fr = rows[FROW]
    cols = [j for j in range(5) if fr[j] > 0]
    if not cols:
        print(' F row has no positive entries -> stop')
        break
    c = max(cols, key=lambda j: fr[j])
    ratios = [(rows[i][5] / rows[i][c], i) for i in range(3) if rows[i][c] > 0]
    r = min(ratios)[1]
    print(' pivot row', r, '(' + basis[r] + ') col', VAR[c], 'ratio', float(min(ratios)[0]))
    pivot(rows, basis, r, c)
    show()

print()
print('program result F =', float(rows[FROW][5]))
vals = {basis[i]: rows[i][5] for i in range(3)}
x1 = float(vals.get('x1', 0))
x2 = float(vals.get('x2', 0))
print('x1 =', x1, 'x2 =', x2)
print('TRUE objective 15*x1+10*x2 =', 15 * x1 + 10 * x2)
print('check constraints:')
print(' 3x1+x2 <= 15 ->', 3 * x1 + x2)
print(' x1+8x2 <= 24 ->', x1 + 8 * x2)
print(' 6x1+8x2 >= 24 ->', 6 * x1 + 8 * x2)
