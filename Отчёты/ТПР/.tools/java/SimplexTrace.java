import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;

public class SimplexTrace {
    private static final double EPS = 1e-9;
    private static final double INF = 1e100;
    private static final int MAX_ITERATIONS = 10000;
    private final Scanner scanner = new Scanner(System.in);

    // Данные симплекс-метода
    private int variableCount;
    private int constraintCount;
    private boolean isMax;
    private ArrayList<ArrayList<Double>> constraints;
    private ArrayList<String> signs;
    private ArrayList<Double> freeMembers;
    private ArrayList<Double> objective;
    private ArrayList<ArrayList<Double>> table;
    private ArrayList<String> basis;
    private ArrayList<String> variables;

    public SimplexTrace() {
        scanner.useLocale(Locale.US);
    }

    public static void main(String[] args) {
        new SimplexMethod().showMenu();
    }

    public void showMenu() {
        while (true) {
            System.out.println("\n========================================");
            System.out.println("       СИСТЕМА РЕШЕНИЯ ЗАДАЧ ОПТИМИЗАЦИИ");
            System.out.println("========================================");
            System.out.println("1. Симплекс-метод");
            System.out.println("2. Транспортная задача");
            System.out.println("3. Задача о назначениях");
            System.out.println("4. Задача коммивояжёра");
            System.out.println("0. Выход");
            System.out.print("Выберите тип задачи: ");
            int choice = readInt();
            try {
                switch (choice) {
                    case 1 -> solve();
                    case 2 -> solveTransportation();
                    case 3 -> solveAssignment();
                    case 4 -> solveTravelingSalesman();
                    case 0 -> {
                        System.out.println("Завершение программы.");
                        return;
                    }
                    default -> System.out.println("Такого пункта меню нет.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private int readInt() {
        while (!scanner.hasNextInt()) {
            System.out.print("Введите целое число: ");
            scanner.next();
        }
        int value = scanner.nextInt();
        skipRestOfLine();
        return value;
    }

    private double readDouble() {
        while (!scanner.hasNextDouble()) {
            System.out.print("Введите число (десятичная часть через точку): ");
            scanner.next();
        }
        double value = scanner.nextDouble();
        skipRestOfLine();
        return value;
    }

    private String readSign() {
        while (true) {
            String sign = scanner.next();
            if (sign.equals("<=") || sign.equals(">=")) {
                skipRestOfLine();
                return sign;
            }
            System.out.print("Допустимы только <= и >=. Повторите ввод: ");
        }
    }

    // Дочитывает строку до перевода строки. Без этого при вводе каждого значения
    // с новой строки перевод строки остаётся в буфере, и следующий вызов readSign()
    // возвращает не знак неравенства, а этот перевод.
    private void skipRestOfLine() {
        if (!scanner.hasNextLine()) return;
        String rest = scanner.nextLine().trim();
        if (!rest.isEmpty()) {
            throw new IllegalStateException("Лишний ввод после значения: " + rest);
        }
    }

    private String fmt(double value) {
        if (Math.abs(value) < EPS) value = 0;
        return String.format(Locale.US, "%.3f", value);
    }

    private ArrayList<Double> newDoubleRow(int size, double value) {
        ArrayList<Double> row = new ArrayList<>();
        for (int i = 0; i < size; i++) row.add(value);
        return row;
    }

    // ============================================================
    // 1. СИМПЛЕКС-МЕТОД
    // ============================================================

    private void inputData() {
        System.out.println("\nСИМПЛЕКС-МЕТОД");
        System.out.println("1. Максимизация\n2. Минимизация");
        System.out.print("Выберите тип задачи: ");
        int choice = readInt();
        if (choice != 1 && choice != 2) throw new IllegalArgumentException("Неверный тип задачи.");
        isMax = choice == 1;

        System.out.print("Количество переменных: ");
        variableCount = readInt();
        System.out.print("Количество ограничений: ");
        constraintCount = readInt();
        if (variableCount < 1 || constraintCount < 1) throw new IllegalArgumentException("Количество переменных и ограничений должно быть положительным.");

        objective = new ArrayList<>();
        constraints = new ArrayList<>();
        signs = new ArrayList<>();
        freeMembers = new ArrayList<>();

        System.out.println("Введите коэффициенты целевой функции:");
        for (int i = 0; i < variableCount; i++) {
            System.out.print("x" + (i + 1) + ": ");
            objective.add(readDouble());
        }

        System.out.println("Введите ограничения:");
        for (int i = 0; i < constraintCount; i++) {
            ArrayList<Double> row = new ArrayList<>();
            System.out.println("Ограничение " + (i + 1) + ":");
            for (int j = 0; j < variableCount; j++) {
                System.out.print("Коэффициент x" + (j + 1) + ": ");
                row.add(readDouble());
            }
            System.out.print("Знак (<= или >=): ");
            String sign = readSign();
            System.out.print("Свободный член: ");
            double b = readDouble();
            constraints.add(row);
            signs.add(sign);
            freeMembers.add(b);
        }
    }

    private void createCanonicalForm() {
        int totalVariables = variableCount + constraintCount;
        variables = new ArrayList<>();
        basis = new ArrayList<>();
        table = new ArrayList<>();
        for (int i = 0; i < variableCount; i++) variables.add("x" + (i + 1));
        for (int i = 0; i < constraintCount; i++) variables.add("x" + (variableCount + i + 1));

        for (int i = 0; i < constraintCount; i++) {
            ArrayList<Double> row = newDoubleRow(totalVariables, 0.0);
            ArrayList<Double> coefficients = constraints.get(i);
            String sign = signs.get(i);
            double b = freeMembers.get(i);

            if (b < -EPS) {
                ArrayList<Double> flipped = new ArrayList<>();
                for (int j = 0; j < variableCount; j++) flipped.add(-coefficients.get(j));
                constraints.set(i, flipped);
                coefficients = flipped;
                b = -b;
                sign = sign.equals("<=") ? ">=" : "<=";
            }
            if (sign.equals(">=")) {
                for (int j = 0; j < variableCount; j++) row.set(j, -coefficients.get(j));
                b = -b;
            } else {
                for (int j = 0; j < variableCount; j++) row.set(j, coefficients.get(j));
            }
            row.set(variableCount + i, 1.0);
            row.add(b);
            table.add(row);
            basis.add(variables.get(variableCount + i));
            freeMembers.set(i, b);
        }
        ArrayList<Double> objectiveRow = newDoubleRow(totalVariables, 0.0);
        for (int i = 0; i < variableCount; i++) objectiveRow.set(i, -objective.get(i));
        objectiveRow.add(0.0);
        table.add(objectiveRow);
        System.err.println("TRACE isMax=" + isMax + " objective=" + objective + " Frow=" + objectiveRow);
    }

    private void printSimplexTable() {
        System.out.println();
        System.out.printf("%-8s", "Базис");
        for (String variable : variables) System.out.printf("%10s", variable);
        System.out.printf("%10s%n", "b");
        for (int i = 0; i <= constraintCount; i++) {
            System.out.printf("%-8s", i == constraintCount ? "F" : basis.get(i));
            for (double value : table.get(i)) System.out.printf("%10s", fmt(value));
            System.out.println();
        }
    }

    private boolean checkFeasibility() { System.err.println("TRACE feasible? rows=" + table.size()); for (int t = 0; t < table.size(); t++) System.err.println("  row" + t + " " + table.get(t));
        for (int i = 0; i < constraintCount; i++) if (table.get(i).get(variables.size()) < -EPS) return false;
        return true;
    }

    private int findFeasibilityRow() {
        int result = -1;
        double min = -EPS;
        for (int i = 0; i < constraintCount; i++) {
            double value = table.get(i).get(variables.size());
            if (value < min) { min = value; result = i; }
        }
        return result;
    }

    private int findFeasibilityColumn(int row) {
        int result = -1;
        double min = -EPS;
        for (int j = 0; j < variables.size(); j++) {
            double value = table.get(row).get(j);
            if (value < min) { min = value; result = j; }
        }
        return result;
    }

    private boolean checkOptimality() {
        ArrayList<Double> row = table.get(constraintCount);
        for (int j = 0; j < variables.size(); j++) {
            double value = row.get(j);
            if (isMax && value < -EPS) return false;
            if (!isMax && value > EPS) return false;
        }
        return true;
    }

    private int findOptimalityColumn() {
        int result = -1;
        double best = 0;
        ArrayList<Double> row = table.get(constraintCount);
        for (int j = 0; j < variables.size(); j++) {
            double value = row.get(j);
            if (isMax && value < best - EPS) { best = value; result = j; }
            if (!isMax && value > best + EPS) { best = value; result = j; }
        }
        return result;
    }

    private int findOptimalityRow(int column) {
        int result = -1;
        double min = Double.POSITIVE_INFINITY;
        for (int i = 0; i < constraintCount; i++) {
            double coefficient = table.get(i).get(column);
            if (coefficient > EPS) {
                double ratio = table.get(i).get(variables.size()) / coefficient;
                if (ratio < min - EPS) { min = ratio; result = i; }
            }
        }
        return result;
    }

    private void changeBasis(int row, int column) {
        double pivot = table.get(row).get(column);
        if (Math.abs(pivot) < EPS) throw new IllegalStateException("Нулевой разрешающий элемент.");
        System.out.println("Разрешающий элемент: " + fmt(pivot));
        System.out.println("Вводим в базис: " + variables.get(column));
        System.out.println("Выводим из базиса: " + basis.get(row));
        ArrayList<Double> pivotRow = new ArrayList<>(table.get(row));
        System.out.println("R" + (row + 1) + " = R" + (row + 1) + " / " + fmt(pivot));
        for (int j = 0; j < pivotRow.size(); j++) pivotRow.set(j, pivotRow.get(j) / pivot);
        table.set(row, pivotRow);
        for (int i = 0; i <= constraintCount; i++) {
            if (i == row) continue;
            double factor = table.get(i).get(column);
            if (Math.abs(factor) > EPS) System.out.println("R" + (i + 1) + " = R" + (i + 1) + " - (" + fmt(factor) + ") * R" + (row + 1));
            for (int j = 0; j < table.get(i).size(); j++) table.get(i).set(j, table.get(i).get(j) - factor * pivotRow.get(j));
        }
        basis.set(row, variables.get(column));
        System.out.println("Новый базис: " + basis);
    }

    public void solve() {
        inputData();
        createCanonicalForm();
        System.out.println("\nНАЧАЛЬНАЯ СИМПЛЕКС-ТАБЛИЦА");
        printSimplexTable();
        int iteration = 1;
        System.out.println("\nПРОВЕРКА ДОПУСТИМОСТИ");
        while (!checkFeasibility()) {
            if (iteration++ > MAX_ITERATIONS) { System.out.println("Превышено количество итераций."); return; }
            int row = findFeasibilityRow(); System.err.println("TRACE feas row=" + row + " basis=" + basis);
            int column = findFeasibilityColumn(row); System.err.println("TRACE feas col=" + column);
            System.out.println("Отрицательный свободный член в строке " + basis.get(row));
            if (column == -1) { System.out.println("Не удалось получить допустимое решение."); return; }
            changeBasis(row, column);
            printSimplexTable();
        }
        System.out.println("Допустимое решение найдено.");
        System.out.println("\nПРОВЕРКА ОПТИМАЛЬНОСТИ");
        iteration = 1;
        while (!checkOptimality()) {
            if (iteration++ > MAX_ITERATIONS) { System.out.println("Превышено количество итераций."); return; }
            int column = findOptimalityColumn(); System.err.println("TRACE opt col=" + column);
            if (column < 0) break;
            System.out.println("Вводимая переменная: " + variables.get(column));
            int row = findOptimalityRow(column); System.err.println("TRACE opt row=" + row + " col=" + column);
            if (row == -1) { System.out.println("Целевая функция не ограничена."); return; }
            System.out.println("Оценки b/a для положительных элементов разрешающего столбца:");
            for (int i = 0; i < constraintCount; i++) {
                double a = table.get(i).get(column);
                if (a > EPS) System.out.println(basis.get(i) + ": " + fmt(table.get(i).get(variables.size())) + " / " + fmt(a) + " = " + fmt(table.get(i).get(variables.size()) / a));
            }
            changeBasis(row, column);
            printSimplexTable();
        }
        printSimplexSolution();
    }

    private void printSimplexSolution() {
        System.out.println("\nОПТИМАЛЬНОЕ РЕШЕНИЕ");
        double[] solution = new double[variableCount];
        for (int i = 0; i < constraintCount; i++) {
            int index = variables.indexOf(basis.get(i));
            if (index >= 0 && index < variableCount) solution[index] = table.get(i).get(variables.size());
        }
        for (int i = 0; i < variableCount; i++) System.out.println("x" + (i + 1) + " = " + fmt(solution[i]));
        System.out.println("F = " + fmt(table.get(constraintCount).get(variables.size())));
    }

    // ============================================================
    // 2. ТРАНСПОРТНАЯ ЗАДАЧА: СЕВЕРО-ЗАПАДНЫЙ УГОЛ + МЕТОД ПОТЕНЦИАЛОВ
    // ============================================================

    private void solveTransportation() {
        System.out.println("\nТРАНСПОРТНАЯ ЗАДАЧА. МЕТОД ПОТЕНЦИАЛОВ");
        System.out.print("Количество поставщиков: ");
        int m = readInt();
        System.out.print("Количество потребителей: ");
        int n = readInt();
        if (m < 1 || n < 1) throw new IllegalArgumentException("Размеры матрицы должны быть положительными.");

        double[] supply = new double[m];
        double[] demand = new double[n];
        double[][] cost = new double[m][n];
        System.out.println("Введите запасы поставщиков:");
        for (int i = 0; i < m; i++) { System.out.print("Поставщик " + (i + 1) + ": "); supply[i] = readDouble(); if (supply[i] < 0) throw new IllegalArgumentException("Запасы не могут быть отрицательными."); }
        System.out.println("Введите потребности потребителей:");
        for (int j = 0; j < n; j++) { System.out.print("Потребитель " + (j + 1) + ": "); demand[j] = readDouble(); if (demand[j] < 0) throw new IllegalArgumentException("Потребности не могут быть отрицательными."); }
        System.out.println("Введите матрицу тарифов:");
        for (int i = 0; i < m; i++) for (int j = 0; j < n; j++) { System.out.print("c[" + (i + 1) + "][" + (j + 1) + "] = "); cost[i][j] = readDouble(); }

        double totalSupply = sum(supply);
        double totalDemand = sum(demand);
        if (Math.abs(totalSupply - totalDemand) > EPS) {
            System.out.println("Задача открытая: добавляем фиктивного участника с нулевыми тарифами.");
            if (totalSupply > totalDemand) {
                demand = Arrays.copyOf(demand, n + 1);
                demand[n] = totalSupply - totalDemand;
                cost = addColumn(cost, 0.0);
                n++;
            } else {
                supply = Arrays.copyOf(supply, m + 1);
                supply[m] = totalDemand - totalSupply;
                cost = addRow(cost, n, 0.0);
                m++;
            }
        } else System.out.println("Задача закрытая: суммарные запасы равны суммарным потребностям.");

        double[][] x = new double[m][n];
        boolean[][] basic = new boolean[m][n];
        double[] s = supply.clone();
        double[] d = demand.clone();
        int i = 0, j = 0;
        System.out.println("\nПОСТРОЕНИЕ НАЧАЛЬНОГО ПЛАНА МЕТОДОМ СЕВЕРО-ЗАПАДНОГО УГЛА");
        while (i < m && j < n) {
            double amount = Math.min(s[i], d[j]);
            x[i][j] = amount;
            basic[i][j] = true;
            s[i] -= amount;
            d[j] -= amount;
            System.out.println("x" + (i + 1) + (j + 1) + " = min(" + fmt(s[i] + amount) + ", " + fmt(d[j] + amount) + ") = " + fmt(amount));
            boolean rowDone = Math.abs(s[i]) < EPS;
            boolean colDone = Math.abs(d[j]) < EPS;
            if (rowDone) i++;
            if (colDone) j++;
        }
        completeTransportationBasis(basic, m, n);
        printTransportPlan(x, basic);

        int iteration = 1;
        while (iteration <= MAX_ITERATIONS) {
            double[] u = new double[m];
            double[] v = new double[n];
            boolean[] knownU = new boolean[m];
            boolean[] knownV = new boolean[n];
            knownU[0] = true;
            boolean changed = true;
            while (changed) {
                changed = false;
                for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) if (basic[r][c]) {
                    if (knownU[r] && !knownV[c]) { v[c] = cost[r][c] - u[r]; knownV[c] = true; changed = true; }
                    else if (!knownU[r] && knownV[c]) { u[r] = cost[r][c] - v[c]; knownU[r] = true; changed = true; }
                }
            }
            System.out.println("\nИТЕРАЦИЯ " + iteration + ". ПОТЕНЦИАЛЫ");
            for (int r = 0; r < m; r++) System.out.println("u" + (r + 1) + " = " + fmt(u[r]));
            for (int c = 0; c < n; c++) System.out.println("v" + (c + 1) + " = " + fmt(v[c]));

            int enterI = -1, enterJ = -1;
            double mostNegative = -EPS;
            System.out.println("Оценки свободных клеток Δij = cij - ui - vj:");
            for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) if (!basic[r][c]) {
                double delta = cost[r][c] - u[r] - v[c];
                System.out.println("Δ" + (r + 1) + (c + 1) + " = " + fmt(cost[r][c]) + " - " + fmt(u[r]) + " - " + fmt(v[c]) + " = " + fmt(delta));
                if (delta < mostNegative) { mostNegative = delta; enterI = r; enterJ = c; }
            }
            if (enterI == -1) {
                System.out.println("Все оценки неотрицательны. План оптимален.");
                System.out.println("Минимальные транспортные затраты F = " + fmt(transportCost(x, cost)));
                printTransportPlan(x, basic);
                return;
            }
            System.out.println("Вводим в базис клетку x" + (enterI + 1) + (enterJ + 1) + " с оценкой " + fmt(mostNegative));
            ListCell[] cycle = findTransportCycle(basic, enterI, enterJ);
            if (cycle == null) throw new IllegalStateException("Не удалось построить цикл перераспределения.");
            System.out.println("Цикл перераспределения (начиная с +):");
            double theta = Double.POSITIVE_INFINITY;
            int minusIndex = -1;
            for (int k = 0; k < cycle.length; k++) {
                ListCell cell = cycle[k];
                String sign = k % 2 == 0 ? "+" : "-";
                System.out.println(sign + " x" + (cell.r + 1) + (cell.c + 1) + " = " + fmt(x[cell.r][cell.c]));
                if (k % 2 == 1 && x[cell.r][cell.c] < theta - EPS) { theta = x[cell.r][cell.c]; minusIndex = k; }
            }
            System.out.println("θ = " + fmt(theta));
            for (int k = 0; k < cycle.length; k++) {
                ListCell cell = cycle[k];
                x[cell.r][cell.c] += (k % 2 == 0 ? theta : -theta);
                if (Math.abs(x[cell.r][cell.c]) < EPS) x[cell.r][cell.c] = 0;
            }
            basic[enterI][enterJ] = true;
            ListCell leaving = cycle[minusIndex];
            basic[leaving.r][leaving.c] = false;
            System.out.println("Из базиса выводится x" + (leaving.r + 1) + (leaving.c + 1));
            printTransportPlan(x, basic);
            iteration++;
        }
        System.out.println("Достигнуто ограничение по количеству итераций.");
    }

    private static class ListCell { int r, c; ListCell(int r, int c) { this.r = r; this.c = c; } }

    private void completeTransportationBasis(boolean[][] basic, int m, int n) {
        int count = countBasic(basic);
        for (int r = 0; r < m && count < m + n - 1; r++) for (int c = 0; c < n && count < m + n - 1; c++) {
            if (!basic[r][c] && !transportPathExists(basic, r, m + c, m, n)) { basic[r][c] = true; count++; }
        }
        if (count != m + n - 1) throw new IllegalStateException("Не удалось сформировать невырожденный базис транспортной таблицы.");
    }

    private int countBasic(boolean[][] basic) { int count = 0; for (boolean[] row : basic) for (boolean value : row) if (value) count++; return count; }

    private boolean transportPathExists(boolean[][] basic, int start, int target, int m, int n) {
        boolean[] visited = new boolean[m + n];
        int[] queue = new int[m + n]; int head = 0, tail = 0;
        queue[tail++] = start; visited[start] = true;
        while (head < tail) {
            int node = queue[head++]; if (node == target) return true;
            if (node < m) {
                for (int c = 0; c < n; c++) if (basic[node][c] && !visited[m + c]) { visited[m + c] = true; queue[tail++] = m + c; }
            } else {
                int c = node - m;
                for (int r = 0; r < m; r++) if (basic[r][c] && !visited[r]) { visited[r] = true; queue[tail++] = r; }
            }
        }
        return false;
    }

    private ListCell[] findTransportCycle(boolean[][] basic, int enterI, int enterJ) {
        int m = basic.length, n = basic[0].length;
        int start = enterI, target = m + enterJ;
        int[] parent = new int[m + n]; Arrays.fill(parent, -1);
        int[] parentR = new int[m + n], parentC = new int[m + n];
        int[] queue = new int[m + n]; int head = 0, tail = 0;
        queue[tail++] = start; parent[start] = start;
        while (head < tail && parent[target] == -1) {
            int node = queue[head++];
            if (node < m) {
                int r = node;
                for (int c = 0; c < n; c++) if (basic[r][c] && parent[m + c] == -1) { parent[m + c] = node; parentR[m + c] = r; parentC[m + c] = c; queue[tail++] = m + c; }
            } else {
                int c = node - m;
                for (int r = 0; r < m; r++) if (basic[r][c] && parent[r] == -1) { parent[r] = node; parentR[r] = r; parentC[r] = c; queue[tail++] = r; }
            }
        }
        if (parent[target] == -1) return null;
        ArrayList<ListCell> path = new ArrayList<>();
        int node = target;
        while (node != start) {
            path.add(new ListCell(parentR[node], parentC[node]));
            node = parent[node];
        }
        java.util.Collections.reverse(path);
        ListCell[] cycle = new ListCell[path.size() + 1];
        cycle[0] = new ListCell(enterI, enterJ);
        for (int k = 0; k < path.size(); k++) cycle[k + 1] = path.get(k);
        return cycle;
    }

    private void printTransportPlan(double[][] x, boolean[][] basic) {
        System.out.println("План перевозок (базисные клетки отмечены *):");
        System.out.printf("%10s", " ");
        for (int j = 0; j < x[0].length; j++) System.out.printf("%10s", "B" + (j + 1));
        System.out.println();
        for (int i = 0; i < x.length; i++) {
            System.out.printf("%10s", "A" + (i + 1));
            for (int j = 0; j < x[i].length; j++) System.out.printf("%9s%s", fmt(x[i][j]), basic[i][j] ? "*" : " ");
            System.out.println();
        }
    }

    private double transportCost(double[][] x, double[][] cost) {
        double result = 0;
        for (int i = 0; i < x.length; i++) for (int j = 0; j < x[i].length; j++) result += x[i][j] * cost[i][j];
        return result;
    }

    private double sum(double[] values) { double result = 0; for (double value : values) result += value; return result; }
    private double[][] addColumn(double[][] source, double value) { double[][] result = new double[source.length][source[0].length + 1]; for (int i = 0; i < source.length; i++) { System.arraycopy(source[i], 0, result[i], 0, source[i].length); result[i][source[i].length] = value; } return result; }
    private double[][] addRow(double[][] source, int columns, double value) { double[][] result = Arrays.copyOf(source, source.length + 1); result[source.length] = new double[columns]; Arrays.fill(result[source.length], value); return result; }

    // ============================================================
    // 3. ЗАДАЧА О НАЗНАЧЕНИЯХ: ВЕНГЕРСКИЙ АЛГОРИТМ
    // ============================================================

    private void solveAssignment() {
        System.out.println("\nЗАДАЧА О НАЗНАЧЕНИЯХ. ВЕНГЕРСКИЙ АЛГОРИТМ");
        System.out.print("Количество работников: ");
        int workers = readInt();
        System.out.print("Количество задач: ");
        int jobs = readInt();
        if (workers < 1 || jobs < 1) throw new IllegalArgumentException("Размеры матрицы должны быть положительными.");
        int n = Math.max(workers, jobs);
        double[][] original = new double[n][n];
        System.out.println("Введите матрицу стоимостей:");
        for (int i = 0; i < workers; i++) for (int j = 0; j < jobs; j++) { System.out.print("c[" + (i + 1) + "][" + (j + 1) + "] = "); original[i][j] = readDouble(); }
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (i >= workers || j >= jobs) original[i][j] = 0;
        double[][] a = copyMatrix(original);
        System.out.println("\nИСХОДНАЯ МАТРИЦА:"); printMatrix(a);

        System.out.println("\nРедукция по строкам:");
        for (int i = 0; i < n; i++) {
            double min = Double.POSITIVE_INFINITY;
            for (int j = 0; j < n; j++) min = Math.min(min, a[i][j]);
            for (int j = 0; j < n; j++) a[i][j] -= min;
            System.out.println("Из строки " + (i + 1) + " вычитаем " + fmt(min));
        }
        printMatrix(a);
        System.out.println("Редукция по столбцам:");
        for (int j = 0; j < n; j++) {
            double min = Double.POSITIVE_INFINITY;
            for (int i = 0; i < n; i++) min = Math.min(min, a[i][j]);
            for (int i = 0; i < n; i++) a[i][j] -= min;
            System.out.println("Из столбца " + (j + 1) + " вычитаем " + fmt(min));
        }
        printMatrix(a);

        int[] assignment = hungarian(a);
        System.out.println("\nНАЙДЕННОЕ НАЗНАЧЕНИЕ:");
        double total = 0;
        for (int i = 0; i < workers; i++) {
            if (assignment[i] >= 0 && assignment[i] < jobs) {
                System.out.println("Работник " + (i + 1) + " -> задача " + (assignment[i] + 1) + ", стоимость = " + fmt(original[i][assignment[i]]));
                total += original[i][assignment[i]];
            }
        }
        System.out.println("Минимальная суммарная стоимость F = " + fmt(total));
    }

    private int[] hungarian(double[][] cost) {
        int n = cost.length;
        double[] u = new double[n + 1], v = new double[n + 1];
        int[] p = new int[n + 1], way = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            p[0] = i;
            double[] minv = new double[n + 1]; Arrays.fill(minv, Double.POSITIVE_INFINITY);
            boolean[] used = new boolean[n + 1];
            int j0 = 0;
            do {
                used[j0] = true;
                int i0 = p[j0], j1 = 0;
                double delta = Double.POSITIVE_INFINITY;
                for (int j = 1; j <= n; j++) if (!used[j]) {
                    double cur = cost[i0 - 1][j - 1] - u[i0] - v[j];
                    if (cur < minv[j]) { minv[j] = cur; way[j] = j0; }
                    if (minv[j] < delta) { delta = minv[j]; j1 = j; }
                }
                System.out.println("Шаг венгерского алгоритма: выбранная поправка Δ = " + fmt(delta));
                for (int j = 0; j <= n; j++) {
                    if (used[j]) { u[p[j]] += delta; v[j] -= delta; }
                    else minv[j] -= delta;
                }
                j0 = j1;
            } while (p[j0] != 0);
            do {
                int j1 = way[j0];
                p[j0] = p[j1];
                j0 = j1;
            } while (j0 != 0);
        }
        int[] result = new int[n]; Arrays.fill(result, -1);
        for (int j = 1; j <= n; j++) if (p[j] != 0) result[p[j] - 1] = j - 1;
        return result;
    }

    // ============================================================
    // 4. ЗАДАЧА КОММИВОЯЖЁРА: МЕТОД ВЕТВЕЙ И ГРАНИЦ (ЛИТТЛА)
    // ============================================================

    private double bestTspCost = Double.POSITIVE_INFINITY;
    private int[] bestTspRoute;
    private int tspN;
    private double[][] tspOriginalCosts;
    private int tspIterations;
    private boolean tspLimitReached;

    private void solveTravelingSalesman() {
        System.out.println("\nЗАДАЧА КОММИВОЯЖЁРА. МЕТОД ВЕТВЕЙ И ГРАНИЦ");
        System.out.print("Количество пунктов: ");
        tspN = readInt();
        if (tspN < 2) throw new IllegalArgumentException("Количество пунктов должно быть не меньше двух.");
        tspOriginalCosts = new double[tspN][tspN];
        System.out.println("Введите матрицу расстояний. Диагональные элементы автоматически считаются бесконечными.");
        for (int i = 0; i < tspN; i++) {
            for (int j = 0; j < tspN; j++) {
                if (i == j) tspOriginalCosts[i][j] = INF;
                else {
                    System.out.print("c[" + (i + 1) + "][" + (j + 1) + "] = ");
                    tspOriginalCosts[i][j] = readDouble();
                    if (tspOriginalCosts[i][j] < 0) throw new IllegalArgumentException("Расстояния не могут быть отрицательными.");
                }
            }
        }
        System.out.println("\nИсходная матрица расстояний:");
        printTspMatrix(tspOriginalCosts);
        bestTspCost = Double.POSITIVE_INFINITY;
        bestTspRoute = null;
        tspIterations = 0;
        tspLimitReached = false;
        boolean[] visited = new boolean[tspN];
        int[] route = new int[tspN];
        visited[0] = true;
        route[0] = 0;
        System.out.println("\nНачинаем поиск маршрута. В качестве нижней оценки используется сумма минимально возможных исходящих переходов для текущего и ещё не посещённых пунктов.");
        searchTsp(0, 1, visited, route, 0.0);
        if (bestTspRoute == null) {
            System.out.println(tspLimitReached ? "Достигнут лимит узлов, решение не подтверждено." : "Допустимый маршрут не найден.");
            return;
        }
        System.out.println(tspLimitReached ? "\nНАЙДЕН ЛУЧШИЙ МАРШРУТ, НО ОПТИМАЛЬНОСТЬ НЕ ПОДТВЕРЖДЕНА:" : "\nОПТИМАЛЬНЫЙ МАРШРУТ:");
        for (int i = 0; i < bestTspRoute.length; i++) System.out.print((bestTspRoute[i] + 1) + " -> ");
        System.out.println(bestTspRoute[0] + 1);
        System.out.println("Минимальная длина маршрута F = " + fmt(bestTspCost));
        System.out.println("Количество рассмотренных узлов: " + tspIterations);
    }

    private void searchTsp(int current, int depth, boolean[] visited, int[] route, double currentCost) {
        if (++tspIterations > MAX_ITERATIONS) { tspLimitReached = true; return; }
        if (depth == tspN) {
            double total = currentCost + tspOriginalCosts[current][route[0]];
            System.out.println("Полный маршрут найден, длина = " + fmt(total));
            if (total < bestTspCost - EPS) {
                bestTspCost = total;
                bestTspRoute = route.clone();
                System.out.println("Получено новое лучшее решение.");
            }
            return;
        }

        double lowerBound = currentCost + minimumOutgoing(current, visited);
        for (int city = 0; city < tspN; city++) {
            if (!visited[city]) lowerBound += minimumOutgoing(city, visited);
        }
        System.out.println("Узел " + tspIterations + ": текущая длина = " + fmt(currentCost)
                + ", нижняя оценка = " + fmt(lowerBound));
        if (lowerBound >= bestTspCost - EPS) {
            System.out.println("Ветвь отсекается: нижняя оценка не лучше текущего решения.");
            return;
        }

        Integer[] candidates = new Integer[tspN];
        int count = 0;
        for (int city = 0; city < tspN; city++) if (!visited[city] && tspOriginalCosts[current][city] < INF / 2) candidates[count++] = city;
        Arrays.sort(candidates, 0, count, (a, b) -> Double.compare(tspOriginalCosts[current][a], tspOriginalCosts[current][b]));
        for (int k = 0; k < count; k++) {
            int next = candidates[k];
            double nextCost = currentCost + tspOriginalCosts[current][next];
            if (nextCost >= bestTspCost - EPS) continue;
            System.out.println("Переходим " + (current + 1) + " -> " + (next + 1)
                    + ", стоимость перехода = " + fmt(tspOriginalCosts[current][next]));
            visited[next] = true;
            route[depth] = next;
            searchTsp(next, depth + 1, visited, route, nextCost);
            visited[next] = false;
        }
    }

    private double minimumOutgoing(int city, boolean[] visited) {
        double min = tspOriginalCosts[city][0];
        for (int j = 0; j < tspN; j++) if (j != city) min = Math.min(min, tspOriginalCosts[city][j]);
        return min >= INF / 2 ? 0 : min;
    }

    private void printTspMatrix(double[][] matrix) {
        for (double[] row : matrix) {
            for (double value : row) System.out.printf("%10s", value >= INF / 2 ? "∞" : fmt(value));
            System.out.println();
        }
    }

    private double[][] copyMatrix(double[][] source) {
        double[][] result = new double[source.length][];
        for (int i = 0; i < source.length; i++) result[i] = source[i].clone();
        return result;
    }

    private void printMatrix(double[][] matrix) {
        for (double[] row : matrix) {
            for (double value : row) System.out.printf("%10s", fmt(value));
            System.out.println();
        }
    }
}
