import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Stack;

public class ThirdSecond {
    private Stack<Character> stack;
    private final List<String> history = new ArrayList<>();
    private final Scanner scanner = new Scanner(System.in);

    public ThirdSecond() {
        this.stack = new Stack<>();
        history.add("Создан пустой стек.");
    }

    public ThirdSecond(Stack<Character> stack) {
        this.stack = new Stack<>();
        if (stack != null && !stack.isEmpty()) {
            this.stack.addAll(stack);
            history.add("Создан стек из коллекции: " + this.stack);
        } else {
            history.add("Создан пустой стек.");
        }
    }

    public ThirdSecond(ThirdSecond other) {
        this.stack = new Stack<>();
        if (other != null && other.stack != null) {
            this.stack.addAll(other.stack);
            history.add("Создана копия стека: " + this.stack);
        } else {
            history.add("Создан пустой стек.");
        }
    }

    public Stack<Character> getStack() {
        return stack;
    }

    public void setStack(Stack<Character> stack) {
        this.stack = new Stack<>();
        if (stack != null) {
            this.stack.addAll(stack);
        }
        history.add("Установлен новый стек: " + this.stack);
    }

    public List<String> getHistory() {
        return new ArrayList<>(history);
    }

    public int input(String text) {
        stack.clear();
        history.add("Стек очищен перед вводом новой строки.");
        return pushText(text);
    }

    public int pushText(String text) {
        if (text == null) {
            return 0;
        }
        for (int i = 0; i < text.length(); i++) {
            stack.push(text.charAt(i));
        }
        history.add("Добавлена строка \"" + text + "\". Текущий стек: " + stack);
        return text.length();
    }

    public void push(char c) {
        stack.push(c);
        history.add("Добавлен символ '" + c + "'. Текущий стек: " + stack);
    }

    public boolean pushChar(Character c) {
        if (c == null) {
            return false;
        }
        stack.push(c);
        history.add("Добавлен символ '" + c + "'. Текущий стек: " + stack);
        return true;
    }

    public Character pop() {
        if (!stack.empty()) {
            Character temp = stack.pop();
            history.add("Извлечен верхний символ '" + temp + "'. Текущий стек: " + stack);
            return temp;
        }
        return null;
    }

    public Character peek() {
        if (!stack.empty()) {
            return stack.peek();
        }
        return null;
    }

    public boolean isStackEmpty() {
        return stack.empty();
    }

    public int search(char c) {
        return stack.search(c);
    }

    public int searchChar(Character c) {
        if (c == null) {
            return -1;
        }
        return stack.search(c);
    }

    public void clearStack() {
        stack.clear();
        history.add("Стек полностью очищен.");
    }

    public void clearHistory() {
        history.clear();
        history.add("История операций очищена.");
    }

    public String readString(String text) {
        System.out.print(text);
        return scanner.nextLine();
    }

    public Character readChar(String text) {
        String str = readString(text);
        if (str.length() == 1) {
            return str.charAt(0);
        }
        System.out.println("Нужно ввести ровно один символ.");
        return null;
    }

    public int readChoice() {
        System.out.print("Ваш выбор: ");
        if (scanner.hasNextInt()) {
            int choice = scanner.nextInt();
            scanner.nextLine();
            return choice;
        }
        scanner.nextLine();
        return -1;
    }

    public void printStack() {
        if (stack.empty()) {
            System.out.println("Стек пуст.");
        } else {
            System.out.println("Содержимое стека: " + stack);
        }
    }

    public String getReversedSequence() {
        Stack<Character> copyStack = new Stack<>();
        copyStack.addAll(this.stack);

        StringBuilder result = new StringBuilder();

        int step = 1;

        while (!copyStack.empty()) {
            char poppedChar = copyStack.pop();
            result.append(poppedChar);

            history.add(String.format(
                    "Шаг %d: извлечен '%c' | результат: \"%s\" | остаток: %s",
                    step++, poppedChar, result, copyStack));
        }

        String reversed = result.toString();

        history.add("Завершено. Обратная последовательность: \"" + reversed + "\"");

        return reversed;
    }

    public void printReversed() {
        if (stack.empty()) {
            System.out.println("Стек пуст.");
            history.add("Попытка обратного вывода: стек пуст.");
            return;
        }

        System.out.println(
                "Последовательность в обратном порядке: " + getReversedSequence());
    }

    public void printHistory() {
        if (history.isEmpty()) {
            System.out.println("История пуста.");
            return;
        }
        System.out.println("\n\tИстория");
        for (int i = 0; i < history.size(); i++) {
            System.out.println((i + 1) + ". " + history.get(i));
        }
    }

    public void printTop(Character top) {
        if (top == null) {
            System.out.println("Стек пуст.");
        } else {
            System.out.println("Верхний элемент: " + top);
        }
    }

    public void printAdded(int count) {
        if (count > 0) {
            System.out.println("Добавлено символов: " + count + ".");
        } else {
            System.out.println("Ничего не добавлено.");
        }
    }

    public void printPushResult(boolean added) {
        if (added) {
            System.out.println("Символ добавлен.");
        } else {
            System.out.println("Символ не добавлен.");
        }
    }

    public void printSearchResult(int position) {
        if (position != -1) {
            System.out.println("Глубина символа от вершины: " + position);
        } else {
            System.out.println("Символ не найден (результат -1).");
        }
    }

    public void printCleared() {
        System.out.println("Стек очищен.");
    }

    public void menu() {
        boolean running = true;

        while (running) {
            System.out.println("\n\tМЕНЮ");
            System.out.println("1. Ввести последовательность символов");
            System.out.println("2. Добавить один символ в стек");
            System.out.println("3. Показать текущий стек");
            System.out.println("4. Вывести последовательность в обратном порядке");
            System.out.println("5. Посмотреть верхний элемент");
            System.out.println("6. Найти глубину символа");
            System.out.println("7. Очистить стек");
            System.out.println("8. Показать историю изменений");
            System.out.println("9. Очистить историю");
            System.out.println("0. Выход");

            int choice = readChoice();

            switch (choice) {
                case 1:
                    printAdded(input(readString("Введите строку: ")));
                    break;
                case 2:
                    printPushResult(pushChar(readChar("Введите один символ: ")));
                    break;
                case 3:
                    printStack();
                    break;
                case 4:
                    printReversed();
                    break;
                case 5:
                    printTop(peek());
                    break;
                case 6:
                    printSearchResult(searchChar(readChar("Введите символ для поиска: ")));
                    break;
                case 7:
                    clearStack();
                    printCleared();
                    break;
                case 8:
                    printHistory();
                    break;
                case 9:
                    clearHistory();
                    System.out.println("История очищена.");
                    break;
                case 0:
                    running = false;
                    System.out.println("Выход из программы.");
                    break;
                default:
                    System.out.println("Неверный пункт меню.");
            }
        }
    }
}
