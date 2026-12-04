import java.util.ArrayList;
import java.util.Arrays;

public class SimplexProbe {
    public static void main(String[] args) {
        // min -15x1 -10x2, canonical: 3x1+x2<=15, x1+8x2<=24, -6x1-8x2<=-24
        // tableau rows (short form): coefficients for x1,x2 plus b
        double[][] A = {
            {3, 1, 15},
            {1, 8, 24},
            {-6, -8, -24},
        };
        double[] c = {15, 10}; // as printed: F row = -c
        // ---- Path A: objective computed by substitution F(x) = c1*x1 + c2*x2 ----
        // Phase 1 on feasibility using tableau
        ArrayList<double[]> rows = new ArrayList<>();
        for (double[] r : A) rows.add(Arrays.copyOf(r, 3));
        String[] basis = {"x3", "x4", "x5"};
        int guard = 0;
        while (true) {
            if (++guard > 100) { System.out.println("loop"); return; }
            int neg = -1;
            for (int i = 0; i < rows.size(); i++) if (rows.get(i)[2] < -1e-9) { neg = i; break; }
            if (neg < 0) break;
            double[] r = rows.get(neg);
            int col = -1; double min = -1e-9;
            for (int j = 0; j < 2; j++) if (r[j] < min) { min = r[j]; col = j; }
            if (col < 0) { System.out.println("infeasible"); return; }
            double pivot = rows.get(neg)[col];
            double[] pr = rows.get(neg);
            for (int j = 0; j <= 2; j++) pr[j] /= pivot;
            for (int i = 0; i < rows.size(); i++) {
                if (i == neg) continue;
                double f = rows.get(i)[col];
                for (int j = 0; j <= 2; j++) rows.get(i)[j] -= f * pr[j];
            }
            basis[neg] = "x" + (col + 1);
            System.out.println("feas pivot " + basis[neg] + " value=" + rows.get(neg)[2]);
        }
        // Phase 2: minimize F = 15x1+10x2 -> simplex criterion on F row = -(c) updated
        // compute F row by substituting basis into F
        double[] frow = {-c[0], -c[1], 0}; // written as F - ... = 0 style: -15, -10, 0
        // Express F through nonbasic variables: start from identity basis variables x_b = rows
        // Easier: build full 5-col tableau like the program.
        int m = 3, n = 5;
        ArrayList<double[]> T = new ArrayList<>();
        for (int i = 0; i < m; i++) {
            double[] row = new double[n + 1];
            for (int j = 0; j < 2; j++) row[j] = A[i][j];
            row[2 + i] = 1;
            row[n] = A[i][2];
            T.add(row);
        }
        String[] bas = {"x3", "x4", "x5"};
        double[] obj = new double[n + 1];
        for (int j = 0; j < 2; j++) obj[j] = -c[j];
        T.add(obj);
        // phase 1
        guard = 0;
        while (true) {
            if (++guard > 100) { System.out.println("loop1"); return; }
            int neg = -1;
            for (int i = 0; i < m; i++) if (T.get(i)[n] < -1e-9) { neg = i; break; }
            if (neg < 0) break;
            double[] r = T.get(neg);
            int col = -1; double min = -1e-9;
            for (int j = 0; j < n; j++) if (r[j] < min) { min = r[j]; col = j; }
            if (col < 0) { System.out.println("infeasible"); return; }
            pivot(T, bas, m, n, neg, col);
        }
        System.out.println("After phase1: " + Arrays.toString(bas));
        for (double[] r : T) System.out.println(Arrays.toString(r));
        // phase 2
        guard = 0;
        while (true) {
            if (++guard > 100) { System.out.println("loop2"); return; }
            double[] fr = T.get(m);
            int col = -1; double best = 1e-9;
            for (int j = 0; j < n; j++) if (fr[j] > best) { best = fr[j]; col = j; } // min: positive entering
            if (col < 0) break;
            int row = -1; double minr = Double.POSITIVE_INFINITY;
            for (int i = 0; i < m; i++) {
                double a = T.get(i)[col];
                if (a > 1e-9) {
                    double ratio = T.get(i)[n] / a;
                    if (ratio < minr) { minr = ratio; row = i; }
                }
            }
            if (row < 0) { System.out.println("unbounded"); return; }
            System.out.println("opt pivot col=" + (col + 1) + " row=" + bas[row] + " ratio=" + minr);
            pivot(T, bas, m, n, row, col);
            for (double[] r : T) System.out.println(Arrays.toString(r));
        }
        System.out.println("F(row) = " + T.get(m)[n]);
        // recompute F from basis values
        double F = 0;
        for (int i = 0; i < m; i++) {
            String b = bas[i];
            if (b.equals("x1")) F += c[0] * T.get(i)[n];
            if (b.equals("x2")) F += c[1] * T.get(i)[n];
            System.out.println(b + " = " + T.get(i)[n]);
        }
        System.out.println("F recomputed = " + F);
    }

    static void pivot(ArrayList<double[]> T, String[] bas, int m, int n, int row, int col) {
        double pivot = T.get(row)[col];
        double[] pr = T.get(row);
        for (int j = 0; j <= n; j++) pr[j] /= pivot;
        for (int i = 0; i <= m; i++) {
            if (i == row) continue;
            double f = T.get(i)[col];
            for (int j = 0; j <= n; j++) T.get(i)[j] -= f * pr[j];
        }
        bas[row] = "x" + (col + 1);
    }
}
