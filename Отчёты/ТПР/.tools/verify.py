import itertools

# 1. Task about resources: min F = 5x1+10x2
# 3x1+x2<=15, x1+8x2<=24, 6x1+8x2>=24
best = None
for i in range(0, 3001):
    x1 = i / 1000
    if 3 * x1 > 15:
        break
    for j in range(0, int((24 - x1) / 8 * 1000) + 1):
        x2 = j / 1000
        if 6 * x1 + 8 * x2 < 24 - 1e-12:
            continue
        F = 5 * x1 + 10 * x2
        if best is None or F < best[0] - 1e-12:
            best = (F, x1, x2)
print("resources:", best)

# 2. Transportation
sup = [130, 40, 10]
dem = [60, 40, 10, 70]
c = [[8, 1, 1, 8], [2, 6, 5, 1], [3, 10, 4, 9]]
print("supply sum", sum(sup), "demand sum", sum(dem))
x = [[50, 40, 10, 30], [0, 0, 0, 40], [10, 0, 0, 0]]
print("row sums", [sum(r) for r in x], "col sums", [sum(x[i][j] for i in range(3)) for j in range(4)])
print("cost", sum(x[i][j] * c[i][j] for i in range(3) for j in range(4)))

# 3. Assignment
C = [[10, 10, 9, 1, 5], [5, 6, 9, 6, 5], [9, 10, 6, 6, 10], [7, 8, 10, 4, 2], [7, 6, 10, 2, 7]]
best = None
for p in itertools.permutations(range(5)):
    s = sum(C[i][p[i]] for i in range(5))
    if best is None or s < best[0]:
        best = (s, p)
print("assignment best:", best, [(i + 1, p + 1) for i, p in enumerate(best[1])])
costs = sorted({sum(C[i][p[i]] for i in range(5)) for p in itertools.permutations(range(5))})
print("best few assignment costs", costs[:5])

# 4. TSP
D = [[None, 9, 9, 8, 9], [9, None, 5, 2, 8], [7, 10, None, 7, 9], [8, 10, 2, None, 2], [7, 4, 7, 6, None]]
allr = []
for p in itertools.permutations(range(5)):
    if p[0] != 0:
        continue
    s = D[p[0]][p[1]] + D[p[1]][p[2]] + D[p[2]][p[3]] + D[p[3]][p[4]] + D[p[4]][p[0]]
    allr.append((s, p))
allr.sort()
print("tsp best 4:", allr[:4])
print("route 1-5-2-4-3-1 length:", D[0][4] + D[4][1] + D[1][3] + D[3][2] + D[2][0])
