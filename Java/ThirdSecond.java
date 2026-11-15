import java.util.Scanner;
import java.util.Stack;

public class ThirdSecond {
    private Stack<Character> stack;
    private final Scanner scanner = new Scanner(System.in);

    public ThirdSecond() {
        this.stack = new Stack<>();
    }

    public ThirdSecond(Stack<Character> stack) {
        this.stack = new Stack<>();
        if (stack != null && !stack.isEmpty()) {
            this.stack.addAll(stack);
        }
    }

    public ThirdSecond(ThirdSecond other) {
        this.stack = new Stack<>();
        if (other != null && other.stack != null) {
            this.stack.addAll(other.stack);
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
    }

    public int input(String text) {
        stack.clear();
        return pushText(text);
    }

    public int pushText(String text) {
        if (text == null) {
            return 0;
        }
        for (int i = 0; i < text.length(); i++) {
            stack.push(text.charAt(i));
        }
        return text.length();
    }

    public void push(char c) {
        stack.push(c);
    }

    public boolean pushChar(Character c) {
        if (c == null) {
            return false;
        }
        stack.push(c);
        return true;
    }

    public Character pop() {
        if (!stack.empty()) {
            return stack.pop();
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
    }

    public String readString(String text) {
        System.out.print(text);
        return scanner.nextLine();
    }

    public Character readChar(String text) {
        String s = readString(text);
        if (s.length() == 1) {
            return s.charAt(0);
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

    public void printReversed() {
        if (stack.empty()) {
            System.out.println("Стек пуст.");
            return;
        }
        Stack<Character> copyStack = new Stack<>();
        copyStack.addAll(this.stack);

        System.out.print("Последовательность в обратном порядке: ");
        while (!copyStack.empty()) {
            System.out.print(copyStack.pop());
        }
        System.out.println();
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