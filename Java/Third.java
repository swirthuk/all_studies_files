import java.util.Scanner;
import java.util.Stack;

public class Third {
    private Stack<Character> data;
    private int maxCapacity;

    private static final Scanner input = new Scanner(System.in);

    public Third() {
        this.data = new Stack<>();
        this.maxCapacity = 100;
    }

    public Third(String arrayStart, int capacity) {
        this.data = new Stack<>();
        this.maxCapacity = capacity > 0 ? capacity : 100;
        if (arrayStart != null) {
            pushSequence(arrayStart);
        }
    }

    public Third(Third other) {
        this.data = new Stack<>();
        this.maxCapacity = other != null ? other.maxCapacity : 100;
        if (other != null && other.data != null) {
            this.data.addAll(other.data);
        }
    }

    public Stack<Character> getData() {
        Stack<Character> copy = new Stack<>();
        copy.addAll(this.data);
        return copy;
    }

    public void setData(Stack<Character> data) {
        if (data != null) {
            this.data = new Stack<>();
            for (Character ch : data) {
                if (this.data.size() < this.maxCapacity) {
                    this.data.push(ch);
                }
            }
        }
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        if (maxCapacity > 0) {
            this.maxCapacity = maxCapacity;
            while (this.data.size() > this.maxCapacity) {
                this.data.pop();
            }
        }
    }

    public boolean push(char c) {
        if (data.size() >= maxCapacity) {
            System.out.println("Места больше нет!");
            return false;
        }
        data.push(c);
        return true;
    }

    public void pushSequence(String array) {
        if (array == null) return;
        for (int i = 0; i < array.length(); i++) {
            if (!push(array.charAt(i))) {
                break;
            }
        }
    }

    public Character pop() {
        if (data.empty()) {
            return null;
        }
        return data.pop();
    }

    public Character peek() {
        if (data.empty()) {
            return null;
        }
        return data.peek();
    }

    public boolean isEmpty() {
        return data.empty();
    }

    public int size() {
        return data.size();
    }

    public int search(char c) {
        return data.search(c);
    }

    public void clear() {
        data.clear();
    }

    @Override
    public String toString() {
        if (data.empty()) {
            return "[Стек пуст]";
        }
        return "Вершина стека - " + data.toString();
    }

    public void menu() {
        boolean running = true;

        while (running) {
            System.out.println("\n\tМЕНЮ СТЕКА");
            System.out.println("1. Ввести последовательность и вывести в обратном порядке");
            System.out.println("2. Добавить один символ в стек");
            System.out.println("3. Извлечь символ с вершины");
            System.out.println("4. Посмотреть символ на вершине");
            System.out.println("5. Найти глубину символа в стеке");
            System.out.println("6. Показать состояние стека");
            System.out.println("7. Изменить максимальную вместимость");
            System.out.println("8. Протестировать конструкторы с параметрами и копирования");
            System.out.println("9. Очистить стек");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            String choice = input.nextLine().trim();
            if ("0".equals(choice)) {
                running = false;
                System.out.println("Выход из меню.");
            } else {
                handleMenuAction(choice);
            }
        }
    }

    private void handleMenuAction(String choice) {
        switch (choice) {
            case "1":
                System.out.print("Введите последовательность символов: ");
                String textInput = input.nextLine();
                if (textInput.isEmpty()) {
                    System.out.println("Ошибка: пустая строка.");
                } else {
                    clear();
                    if (textInput.length() > getMaxCapacity()) {
                        setMaxCapacity(textInput.length());
                    }
                    pushSequence(textInput);
                    System.out.print("Обратный порядок: ");
                    while (!isEmpty()) {
                        System.out.print(pop());
                    }
                    System.out.println();
                }
                break;

            case "2":
                System.out.print("Введите символ для добавления: ");
                String chStr = input.nextLine();
                if (!chStr.isEmpty()) {
                    char ch = chStr.charAt(0);
                    if (push(ch)) {
                        System.out.println("Символ '" + ch + "' добавлен.");
                    } else {
                        System.out.println("Стек переполнен (лимит: " + getMaxCapacity() + ").");
                    }
                } else {
                    System.out.println("Символ не введен.");
                }
                break;

            case "3":
                Character popped = pop();
                if (popped == null) {
                    System.out.println("Стек пуст.");
                } else {
                    System.out.println("Извлечен символ: " + popped);
                }
                break;

            case "4":
                Character peeked = peek();
                if (peeked == null) {
                    System.out.println("Стек пуст.");
                } else {
                    System.out.println("На вершине стека: " + peeked);
                }
                break;

            case "5":
                System.out.print("Введите символ для поиска: ");
                String searchStr = input.nextLine();
                if (!searchStr.isEmpty()) {
                    int pos = search(searchStr.charAt(0));
                    if (pos != -1) {
                        System.out.println("Символ найден на расстоянии " + pos + " от вершины.");
                    } else {
                        System.out.println("Символ не найден в стеке.");
                    }
                }
                break;

            case "6":
                System.out.println("Содержимое: " + toString());
                System.out.println("Размер: " + size() + " / " + getMaxCapacity());
                break;

            case "7":
                System.out.print("Введите новый лимит размера (целое число > 0): ");
                String capStr = input.nextLine().trim();
                if (capStr.matches("^[1-9]\\d*$")) {
                    setMaxCapacity(Integer.parseInt(capStr));
                    System.out.println("Новый лимит установлен: " + getMaxCapacity());
                } else {
                    System.out.println("Некорректный ввод.");
                }
                break;

            case "8":
                System.out.print("Введите тестовую строку для нового стека: ");
                String testStr = input.nextLine();
                Third paramStack = new Third(testStr, 50);
                Third copyStack = new Third(paramStack);
                System.out.println("Стек (конструктор с параметрами): " + paramStack);
                System.out.println("Стек (конструктор копирования):   " + copyStack);
                break;

            case "9":
                clear();
                System.out.println("Стек очищен.");
                break;

            default:
                System.out.println("Неверный пункт меню.");
                break;
        }
    }
}
