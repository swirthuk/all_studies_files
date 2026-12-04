import java.util.Scanner;
import java.util.Locale;

public class ScanProbe {
    public static void main(String[] args) {
        String input = "1\n2\n6\n6\n";
        Scanner s = new Scanner(input);
        s.useLocale(Locale.US);
        int a = s.nextInt();
        int b = s.nextInt();
        double c = s.nextDouble();
        System.out.println("a=" + a + " b=" + b + " c=" + c + " hasNextDouble=" + s.hasNextDouble() + " hasNext=" + s.hasNext() + " hasNextLine=" + s.hasNextLine());
        System.out.println("nextDouble -> " + s.nextDouble());
    }
}
