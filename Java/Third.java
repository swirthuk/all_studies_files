
import java.util.*;

public class ThirdSecond extends Stack<Character> {

    private List<String> history;

    public ThirdSecond() {
        super();
        this.history = new ArrayList<>();
    }

    public ThirdSecond(String text) {
        super();
        this.history = new ArrayList<>();
        pushText(text);
    }

    public ThirdSecond(ThirdSecond other) {
        super();
        this.addAll(other);
        this.history = new ArrayList<>(other.history);
    }

    public Stack<Character> getStack() {
        Stack<Character> copy = new Stack<>();
        copy.addAll(this);
        return copy;
    }

    public void setStack(Stack<Character> newStack) {
        this.clear();
        if (newStack != null) {
            this.addAll(newStack);
        }
        history.add("Стек изменён");
    }

    public List<String> getHistory() {
        return new ArrayList<>(history);
    }

    public void setHistory(List<String> history) {
        this.history = history == null
                ? new ArrayList<>()
                : new ArrayList<>(history);
    }

    public int input(String text) {
        return pushText(text);
    }

    public int pushText(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }

        for (char c : text.toCharArray()) {
            super.push(c);
        }

        history.add("Добавлена строка: " + text);
        return text.length();
    }

    public boolean pushChar(Character c) {
        if (c == null) {
            return false;
        }

        super.push(c);
        history.add("Добавлен символ: " + c);
        return true;
    }

    public Character removeTop() {
        if (this.empty()) {
            System.out.println("Стек пуст!");
            return null;
        }

        Character c = super.pop();
        history.add("Извлечён символ: " + c);
        return c;
    }

    public Character getTop() {
        if (this.empty()) {
            System.out.println("Стек пуст!");
            return null;
        }

        return super.peek();
    }

    public int searchChar(char c) {
        return super.search(c);
    }

    public void clearStack() {
        super.clear();
        history.add("Стек очищен");
    }

    public void clearHistory() {
        history.clear();
    }

    public void printStack() {
        if (this.empty()) {
            System.out.println("Стек пуст!");
            return;
        }

        System.out.print("Стек: ");

        for (Character c : this) {
            System.out.print(c + " ");
        }

        System.out.println();
    }

    public void printReversed() {
        if (this.empty()) {
            System.out.println("Стек пуст!");
            return;
        }

        Stack<Character> copy = getStack();

        System.out.print("Стек в обратном порядке: ");

        while (!copy.empty()) {
            System.out.print(copy.pop() + " ");
        }

        System.out.println();
    }

    public void printHistory() {
        if (history.isEmpty()) {
            System.out.println("История пуста!");
            return;
        }

        System.out.println("История операций:");

        for (String operation : history) {
            System.out.println(operation);
        }
    }

    public void printTop() {
        Character c = getTop();

        if (c != null) {
            System.out.println("Верхний элемент: " + c);
        }
    }

    public void menu() {
        Scanner scanner = new Scanner(System.in);
        boolean exit = false;

        while (!exit) {
            System.out.println("\n===== МЕНЮ СТЕКА =====");
            System.out.println("1. Добавить строку");
            System.out.println("2. Добавить символ");
            System.out.println("3. Извлечь верхний элемент");
            System.out.println("4. Посмотреть верхний элемент");
            System.out.println("5. Найти символ");
            System.out.println("6. Вывести стек");
            System.out.println("7. Вывести стек в обратном порядке");
            System.out.println("8. Очистить стек");
            System.out.println("9. Вывести историю");
            System.out.println("10. Очистить историю");
            System.out.println("11. Вывести количество элементов");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.print("Введите строку: ");
                    String text = scanner.nextLine();
                    System.out.println("Добавлено символов: " + input(text));
                    break;

                case "2":
                    System.out.print("Введите символ: ");
                    String symbol = scanner.nextLine();

                    if (symbol.length() == 1) {
                        pushChar(symbol.charAt(0));
                        System.out.println("Символ добавлен!");
                    } else {
                        System.out.println("Необходимо ввести ровно один символ!");
                    }
                    break;

                case "3":
                    removeTop();
                    break;

                case "4":
                    printTop();
                    break;

                case "5":
                    System.out.print("Введите символ для поиска: ");
                    String search = scanner.nextLine();

                    if (search.length() == 1) {
                        int position = searchChar(search.charAt(0));

                        if (position == -1) {
                            System.out.println("Символ не найден!");
                        } else {
                            System.out.println("Расстояние от вершины стека: " + position);
                        }
                    } else {
                        System.out.println("Введите ровно один символ!");
                    }
                    break;

                case "6":
                    printStack();
                    break;

                case "7":
                    printReversed();
                    break;

                case "8":
                    clearStack();
                    System.out.println("Стек очищен!");
                    break;

                case "9":
                    printHistory();
                    break;

                case "10":
                    clearHistory();
                    System.out.println("История очищена!");
                    break;

                case "11":
                    System.out.println("Количество элементов: " + this.size());
                    break;

                case "0":
                    exit = true;
                    System.out.println("Завершение программы.");
                    break;

                default:
                    System.out.println("Некорректный пункт меню!");
            }
        }
    }
}
