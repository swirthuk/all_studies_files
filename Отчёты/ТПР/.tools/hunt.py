import math
import sys

# Element coefficients: 2x2 matrix of 6 coefficients a_ij (i=1..2, j=1..3), c_j, D=15, b1,b2,b3
def f(ca, x1, x2):
    return ca[0]*x1 + ca[1]*x2

target = [('c', 5, 10, 3, 1, 1, 8, 6, 8, 15, 24, 24, 6, 8, 24)]

# find a matrix M (c1,c2, b1,b2,b3) such that the LP with resource coefficients replaced
# 3 1 1 / 1 8 8 / 6 8 8 produces F=20 at x1=4, x2=0
def solve_lp(c1, c2, b1, b2, b3):
    # min c1*x1 + c2*x2
    # D*x1 + 1*x2 <= b1 ; 1*x1 + 8*x2 <= b2 ; 6*x1 + 8*x2 >= b3 ; x>=0
    # optimum occurs at vertices of intersection of pairs of active constraints
    lines = [
        (15, 1, b1), (1, 8, b2), (-6, -8, -b3),
        (1, 0, 0), (0, 1, 0),
    ]
    best = None
    for i in range(len(lines)):
        for j in range(i+1, len(lines)):
            a1, b1_, c1_ = lines[i]
            a2, b2_, c2_ = lines[j]
            det = a1*b2_ - a2*b1_
            if abs(det) < 1e-12:
                continue
            x1 = (c1_*b2_ - c2_*b1_)/det
            x2 = (a1*c2_ - a2*c1_)/det
            if x1 < -1e-9 or x2 < -1e-9: continue
            if 15*x1 + x2 > b1 + 1e-9: continue
            if x1 + 8*x2 > b2 + 1e-9: continue
            if 6*x1 + 8*x2 < b3 - 1e-9: continue
            F = c1*x1 + c2*x2
            if best is None or F < best[0] - 1e-12:
                best = (F, x1, x2)
    return best

found = []
for c1 in range(5, 26):
    for c2 in range(5, 26):
        for b1 in range(8, 41):
            for b2 in range(8, 41):
                for b3 in range(1, 41):
                    r = solve_lp(c1, c2, b1, b2, b3)
                    if r and abs(r[0]-20) < 1e-9 and abs(r[1]-4) < 1e-9 and abs(r[2]) < 1e-9:
                        found.append((c1, c2, b1, b2, b3, r))
    if len(found) > 40:
        break
print(len(found))
seen = set()
out = []
for f_ in found:
    key = (f_[0], f_[1], f_[2], f_[3])
    if key in seen: continue
    seen.add(key)
    out.append(f_)
for o in out[:60]:
    print(o)
