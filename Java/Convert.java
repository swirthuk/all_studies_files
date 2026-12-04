import java.util.Scanner;

public class Convert {
    private String binary;

    public Convert() {
        this.binary = "0";
    }

    public Convert(String binary) {
        this.binary = binary;
    }

    public Convert(Convert other) {
        this.binary = other.binary;
    }

    public String getBinary() {
        return binary;
    }

    public void setBinary(String binary) {
        this.binary = binary;
    }

    public boolean checkValid() {
        if (binary == null || binary.isEmpty()) {
            return false;
        }
        for (int i = 0; i < binary.length(); i++) {
            char c = binary.charAt(i);
            if (c != '0' && c != '1') {
                return false;
            }
        }
        return true;
    }

    public long to10() {
        long result = 0;
        long power = 1;

        for (int i = binary.length() - 1; i >= 0; i--) {
            char digit = binary.charAt(i);

            if (digit == '1') {
                result = result + power;
            }
            power = power * 2;
        }

        return result;
    }

    public void menu() {
        Scanner scanner = new Scanner(System.in);
        int choice = -1;

        while (choice != 0) {
            System.out.println("\n\tМЕНЮ");
            System.out.println("1. Перевести двоичное число в десятичное");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");
            
            choice = scanner.nextInt();
            scanner.nextLine();

            if (choice == 1) {
                System.out.print("Беззнаковое двоичное число: ");
                String input = scanner.nextLine();
                
                setBinary(input);

                if (checkValid()) {
                    long decimal = to10();
                    System.out.println("Десятичный эквивалент: " + decimal);
                } else {
                    System.out.println("Ошибка! Число должно содержать только 0 и 1.");
                }
            } else if (choice == 0) {
                System.out.println("Программа завершена.");
            } else {
                System.out.println("Неверный пункт меню, попробуйте еще раз.");
            }
        }
        
        scanner.close();
    }
}
