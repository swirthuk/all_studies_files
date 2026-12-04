def pivot(T, basis, r, c, VAR, FROW=3, constraintCount=3):
    p = T[r][c]
    T[r] = [v / p for v in T[r]]
    for i in range(len(T)):
        if i == r:
            continue
        f = T[i][c]
        T[i] = [T[i][j] - f * T[r][j] for j in range(len(T[i]))]
    if r != FROW:
        basis[r] = VAR[c]


def show(T, basis, FROW=3):
    for i in range(4):
        label = 'F' if i == FROW else basis[i]
        print('   %-3s' % label, ['%.3f' % v for v in T[i]])


def run(sequence, label):
    T = [
        [3.0, 1.0, 1.0, 0.0, 0.0, 15.0],
        [1.0, 8.0, 0.0, 1.0, 0.0, 24.0],
        [-6.0, -8.0, 0.0, 0.0, 1.0, -24.0],
        [-15.0, -10.0, 0.0, 0.0, 0.0, 0.0],
    ]
    basis = ['x3', 'x4', 'x5']
    VAR = ['x1', 'x2', 'x3', 'x4', 'x5']
    for r, c in sequence:
        pivot(T, basis, r, c, VAR)
    print(label)
    show(T, basis)
    print('   F printed =', T[3][5])
    return T, basis


# Program's observed sequence: (row2,col1) then (row2,col0) then (row0,col4) then (row1,col1)
run([(2, 1), (2, 0), (0, 4), (1, 1)], "program sequence:")
print()
# Decrementing x1: make row1 coefficient of x1 non-positive
run([(2, 1), (0, 4), (1, 1)], "with x1-decrementing option:")
