import java.io.*;
import java.util.*;

public class SimplexDebug {
    public static void main(String[] args) throws Exception {
        // Replicate inputData + createCanonicalForm for: min 15x1+10x2,
        // 3x1+x2<=15 ; x1+8x2<=24 ; 6x1+8x2>=24
        int variableCount = 2, constraintCount = 3;
        double[][] cons = {{3, 1}, {1, 8}, {6, 8}};
        String[] signs = {"<=", "<=", ">="};
        double[] free = {15, 24, 24};
        double[] objective = {15, 10};
        ArrayList<ArrayList<Double>> constraints = new ArrayList<>();
        for (double[] c : cons) { ArrayList<Double> r = new ArrayList<>(); for (double d : c) r.add(d); constraints.add(r); }
        ArrayList<Double> freeMembers = new ArrayList<>();
        for (double d : free) freeMembers.add(d);
        ArrayList<String> signList = new ArrayList<>(Arrays.asList(signs));

        int totalVariables = variableCount + constraintCount;
        ArrayList<String> variables = new ArrayList<>();
        ArrayList<String> basis = new ArrayList<>();
        ArrayList<ArrayList<Double>> table = new ArrayList<>();
        for (int i = 0; i < variableCount; i++) variables.add("x" + (i + 1));
        for (int i = 0; i < constraintCount; i++) variables.add("x" + (variableCount + i + 1));

        for (int i = 0; i < constraintCount; i++) {
            ArrayList<Double> row = new ArrayList<>(Collections.nCopies(totalVariables, 0.0));
            ArrayList<Double> coefficients = constraints.get(i);
            String sign = signList.get(i);
            double b = freeMembers.get(i);
            if (b < -1e-9) {
                for (int j = 0; j < variableCount; j++) coefficients.set(j, -coefficients.get(j));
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
        }
        ArrayList<Double> objectiveRow = new ArrayList<>(Collections.nCopies(totalVariables, 0.0));
        for (int i = 0; i < variableCount; i++) objectiveRow.set(i, -objective[i]);
        objectiveRow.add(0.0);
        table.add(objectiveRow);

        System.out.println("CONST RAM rows:");
        for (ArrayList<Double> r : constraints) System.out.println(r);
        System.out.println("TABLEAU:");
        for (ArrayList<Double> r : table) System.out.println(r);
        System.out.println("variables = " + variables + " size=" + variables.size());
        System.out.println("basis = " + basis);
    }
}
