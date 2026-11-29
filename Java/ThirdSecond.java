import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Stack;

public class ThirdSecond extends Stack<Character> {

    private static final Scanner scanner = new Scanner(System.in);
    private List<String> history;

    public ThirdSecond() {
        super();
        history = new ArrayList<>();
    }

    public ThirdSecond(String text) {
        super();
        history = new ArrayList<>();

        for (char c : text.toCharArray()) {
            super.push(c);
        }
    }

    public ThirdSecond(ThirdSecond other) {
        super();
        addAll(other);
        history = new ArrayList<>(other.history);
    }

    public List<String> getHistory() {
        return new ArrayList<>(history);
    }

    public void setHistory(List<String> history) {
        this.history = new ArrayList<>(history);
    }

    public void pushText(String text) {
        for (char c : text.toCharArray()) {
            super.push(c);
        }

        history.add("Добавлена строка: " + text);
    }

public Stack<Character> reverseStack(Stack<Character> stack) {
    Stack<Character> reversed = new Stack<>();

    for (Character c : stack) {
        reversed.push(c);
    }

    return reversed;
}

public void printReversed() {
    Stack<Character> reversed = reverseStack(this);

    System.out.print("Обратная последовательность: ");

    while (!reversed.empty()) {
        System.out.print(reversed.pop() + " ");
    }

    System.out.println();
}

    public void printHistory() {
        for (String operation : history) {
            System.out.println(operation);
        }
    }

    public void menu() {
        boolean exit = false;

        while (!exit) {
            System.out.println("\n1. Добавить строку");
            System.out.println("2. Извлечь элемент");
            System.out.println("3. Посмотреть верхний элемент");
            System.out.println("4. Вывести стек");
            System.out.println("5. Вывести в обратном порядке");
            System.out.println("6. История операций");
            System.out.println("7. Очистить стек");
            System.out.println("0. Выход");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Введите строку: ");
                    pushText(scanner.nextLine());
                    break;

                case 2:
                    if (!empty()) {
                        System.out.println("Извлечённый элемент: " + pop());
                    } else {
                        System.out.println("Стек пуст!");
                    }
                    break;

                case 3:
                    if (!empty()) {
                        System.out.println("Верхний элемент: " + peek());
                    } else {
                        System.out.println("Стек пуст!");
                    }
                    break;

                case 4:
                    System.out.println(this);
                    break;

                case 5:
                    printReversed();
                    break;

                case 6:
                    printHistory();
                    break;

                case 7:
                    clear();
                    history.add("Стек очищен");
                    break;

                case 0:
                    exit = true;
                    break;

                default:
                    System.out.println("Некорректный пункт меню!");
            }
        }
    }
}
