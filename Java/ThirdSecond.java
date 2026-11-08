import java.util.Scanner;
import java.util.Vector;

/**
 * Класс Third: стек символов (LIFO) на основе Vector
 * и решение задачи "ввести последовательность символов
 * и вывести ее в обратном порядке".
 * Vector лежит внутри класса как закрытое поле (композиция),
 * поэтому снаружи доступны только методы стека, а не все методы Vector.
 */
public class Third {
    // Один Scanner на все объекты класса, чтобы не было проблем с буфером ввода
    private static final Scanner scanner = new Scanner(System.in);

    private Vector<Character> data;   // элементы стека, вершина - в конце вектора

    // ---------- Конструкторы ----------

    // 1. По умолчанию
    public Third() {
        this.data = new Vector<Character>();
    }

    // 2. С параметром (начальная вместимость)
    public Third(int capacity) {
        if (capacity <= 0) {
            this.data = new Vector<Character>();
        } else {
            this.data = new Vector<Character>(capacity);
        }
    }

    // 3. Копирования (создается новый вектор, общих данных у объектов нет)
    public Third(Third other) {
        this.data = new Vector<Character>(other.data);
    }

    // ---------- Геттеры ----------

    public int getSize() {
        return data.size();
    }

    public int getCapacity() {
        return data.capacity();
    }

    // Возвращаем копию, чтобы снаружи нельзя было испортить стек
    public Vector<Character> getData() {
        return new Vector<Character>(data);
    }

    // ---------- Сеттеры ----------

    // Меняет вместимость. Нельзя сделать меньше, чем элементов в стеке.
    public boolean setCapacity(int newCapacity) {
        if (newCapacity < data.size() || newCapacity <= 0) {
            return false;
        }
        Vector<Character> newData = new Vector<Character>(newCapacity);
        newData.addAll(data);
        data = newData;
        return true;
    }

    // Заменяет содержимое стека переданным вектором (первый элемент - дно стека)
    public void setData(Vector<Character> newData) {
        if (newData == null) {
            clear();
            return;
        }
        data = new Vector<Character>(newData);
    }

    // ---------- Операции стека ----------

    public void push(char item) {
        data.addElement(item);
    }

    public char pop() {
        checkNotEmpty();
        char top = data.lastElement();
        data.removeElementAt(data.size() - 1);
        return top;
    }

    public char peek() {
        checkNotEmpty();
        return data.lastElement();
    }

    public boolean isEmpty() {
        return data.isEmpty();
    }

    public void clear() {
        data.clear();
    }

    private void checkNotEmpty() {
        if (isEmpty()) {
            throw new IllegalStateException("Стек пуст");
        }
    }

    @Override
    public String toString() {
        return data.toString();
    }

    // ---------- Меню ----------

    public void menu() {
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readChoice();
            switch (choice) {
                case 1:
                    inputSequence();
                    break;
                case 2:
                    showOriginal();
                    break;
                case 3:
                    showReversed();
                    break;
                case 4:
                    pushSymbol();
                    break;
                case 5:
                    popSymbol();
                    break;
                case 6:
                    showTop();
                    break;
                case 7:
                    showCopyDemo();
                    break;
                case 8:
                    showInfo();
                    break;
                case 9:
                    clearStack();
                    break;
                case 0:
                    running = false;
                    System.out.println("Выход из программы.");
                    break;
                default:
                    System.out.println("Нет такого пункта, попробуйте еще раз.");
            }
        }
    }

    private void showMenu() {
        System.out.println();
        System.out.println("===== Стек: обратный порядок символов =====");
        System.out.println("1 - Ввести последовательность символов");
        System.out.println("2 - Показать исходную последовательность");
        System.out.println("3 - Вывести в обратном порядке");
        System.out.println("4 - Добавить символ в стек (push)");
        System.out.println("5 - Удалить верхний символ (pop)");
        System.out.println("6 - Показать верхний символ (peek)");
        System.out.println("7 - Создать копию стека (конструктор копирования)");
        System.out.println("8 - Информация о стеке (размер, вместимость)");
        System.out.println("9 - Очистить стек");
        System.out.println("0 - Выход");
        System.out.print("Ваш выбор: ");
    }

    private int readChoice() {
        String line = scanner.nextLine().trim();
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // ---------- Шаги решения задачи ----------

    // Шаг 1: ввод строки пользователем
    private void inputSequence() {
        System.out.print("Введите последовательность символов: ");
        String text = scanner.nextLine();
        clear();
        fillStack(text);
        System.out.println("Записано символов: " + getSize());
    }

    // Шаг 2: запись символов в стек
    private void fillStack(String text) {
        for (int i = 0; i < text.length(); i++) {
            push(text.charAt(i));
        }
    }

    // Шаг 3: сборка строки в обратном порядке.
    // Работаем с копией, чтобы исходный стек не пострадал.
    private String buildReversed() {
        Third copy = new Third(this);
        StringBuilder sb = new StringBuilder();
        while (!copy.isEmpty()) {
            sb.append(copy.pop());
        }
        return sb.toString();
    }

    // Строка в исходном порядке (от дна стека к вершине)
    private String buildOriginal() {
        StringBuilder sb = new StringBuilder();
        for (char c : data) {
            sb.append(c);
        }
        return sb.toString();
    }

    // Шаг 4: вывод результата
    private void showReversed() {
        if (isStackEmpty()) {
            return;
        }
        System.out.println("Исходная:  " + buildOriginal());
        System.out.println("Обратная:  " + buildReversed());
    }

    private void showOriginal() {
        if (isStackEmpty()) {
            return;
        }
        System.out.println("Исходная последовательность: " + buildOriginal());
    }

    // ---------- Дополнительные действия меню ----------

    private void pushSymbol() {
        System.out.print("Введите символ: ");
        String line = scanner.nextLine();
        if (line.isEmpty()) {
            System.out.println("Ничего не введено.");
            return;
        }
        push(line.charAt(0));
        System.out.println("Добавлен символ '" + line.charAt(0) + "'");
    }

    private void popSymbol() {
        if (isStackEmpty()) {
            return;
        }
        System.out.println("Удален символ '" + pop() + "'");
    }

    private void showTop() {
        if (isStackEmpty()) {
            return;
        }
        System.out.println("Верхний символ: '" + peek() + "'");
    }

    private void showCopyDemo() {
        Third copy = new Third(this);
        System.out.println("Оригинал: " + this);
        System.out.println("Копия:    " + copy);
        copy.clear();
        System.out.println("Копию очистили. Оригинал остался: " + this);
    }

    private void showInfo() {
        System.out.println("Размер: " + getSize());
        System.out.println("Вместимость: " + getCapacity());
        System.out.println("Содержимое: " + this);
    }

    private void clearStack() {
        clear();
        System.out.println("Стек очищен.");
    }

    // Проверка на пустоту с сообщением пользователю
    private boolean isStackEmpty() {
        if (isEmpty()) {
            System.out.println("Стек пуст. Сначала введите последовательность (пункт 1).");
            return true;
        }
        return false;
    }
}