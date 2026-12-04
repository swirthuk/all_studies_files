import itertools
from fractions import Fraction as Fr

# Task: min F = 5x1 + 10x2
# 3x1 + x2 <= 15
#  x1 + 8x2 <= 24
# 6x1 + 8x2 >= 24
# x1, x2 >= 0
#
# Find all vertices and the true optimum, exactly.

cons = [
    (Fr(3), Fr(1), Fr(15), '<='),   # 3x1 + x2 <= 15
    (Fr(1), Fr(8), Fr(24), '<='),   # x1 + 8x2 <= 24
    (Fr(-6), Fr(-8), Fr(-24), '<='),  # -6x1 - 8x2 <= -24
    (Fr(-1), Fr(0), Fr(0), '<='),   # -x1 <= 0
    (Fr(0), Fr(-1), Fr(0), '<='),   # -x2 <= 0
]


def feasible(x1, x2):
    return all(a * x1 + b * x2 <= c for a, b, c, _ in cons)


pts = set()
n = len(cons)
for i, j in itertools.combinations(range(n), 2):
    a1, b1, c1, _ = cons[i]
    a2, b2, c2, _ = cons[j]
    det = a1 * b2 - a2 * b1
    if det == 0:
        continue
    x1 = (c1 * b2 - c2 * b1) / det
    x2 = (a1 * c2 - a2 * c1) / det
    if feasible(x1, x2):
        pts.add((x1, x2))

print('vertices and objective values:')
best = None
for p in sorted(pts, key=lambda t: (float(t[0]), float(t[1]))):
    F = 5 * p[0] + 10 * p[1]
    print('  x1=%s x2=%s  F=%s' % (p[0], p[1], F))
    if best is None or F < best[0]:
        best = (F, p)
print('TRUE optimum:', best)

# Now: the program's answer x1=4.174, x2=2.478
x1 = Fr(96, 23)
x2 = Fr(57, 23)
print()
print('program answer x1=96/23 x2=57/23 ->', float(x1), float(x2))
print('feasible?', feasible(x1, x2))
print('F =', 5 * x1 + 10 * x2, float(5 * x1 + 10 * x2))
print('3x1+x2 =', float(3 * x1 + x2), '(<=15, slack to 15: %s)' % float(15 - (3 * x1 + x2)))
print('x1+8x2 =', float(x1 + 8 * x2), '(<=24)')
print('6x1+8x2 =', float(6 * x1 + 8 * x2), '(>=24)')
