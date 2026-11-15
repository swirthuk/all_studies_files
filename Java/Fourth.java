import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.Scanner;
import javax.swing.*;

public class Fourth {
    private double q; // Длина отрезка
    private double w; // Циклическая частота
    private double t; // Текущее время
    private boolean isRunning; // Флаг состояния процесса

    // Компоненты Swing
    private JFrame frame;
    private JPanel renderPanel;
    private JTextField qField;
    private JTextField wField;
    private JButton toggleButton;
    private Timer timer;

    // а. 1. Конструктор по умолчанию
    public Fourth() {
        this.q = 250.0;
        this.w = 2.0;
        this.t = 0.0;
        this.isRunning = false;
    }

    // а. 2. Конструктор с параметрами
    public Fourth(double q, double w) {
        this.q = q > 0 ? q : 250.0;
        this.w = w;
        this.t = 0.0;
        this.isRunning = false;
    }

    // а. 3. Конструктор копирования
    public Fourth(Fourth other) {
        this.q = other.q;
        this.w = other.w;
        this.t = other.t;
        this.isRunning = other.isRunning;
    }

    // б. Геттеры и сеттеры
    public double getQ() {
        return q;
    }

    public void setQ(double q) {
        if (q > 0) {
            this.q = q;
            if (qField != null) {
                qField.setText(String.valueOf(this.q));
            }
        }
    }

    public double getW() {
        return w;
    }

    public void setW(double w) {
        this.w = w;
        if (wField != null) {
            wField.setText(String.valueOf(this.w));
        }
    }

    public double getT() {
        return t;
    }

    public void setT(double t) {
        this.t = t;
    }

    public boolean isRunning() {
        return isRunning;
    }

    public void setRunning(boolean isRunning) {
        this.isRunning = isRunning;
    }

    // г. Методы для решения подзадач

    // 1. Расчет расстояния точки от левого конца отрезка в момент времени t
    public double calculateDistance() {
        return (this.q * (1.0 + Math.cos(this.w * this.t))) / 2.0;
    }

    // 2. Считывание и обновление параметров из текстовых полей окна
    public void applyParametersFromUI() {
        if (qField != null && wField != null) {
            try {
                double parsedQ = Double.parseDouble(qField.getText().trim());
                double parsedW = Double.parseDouble(wField.getText().trim());
                if (parsedQ > 0) {
                    this.q = parsedQ;
                }
                this.w = parsedW;
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "Введите корректные числовые значения для q и w.");
            }
        }
    }

    // 3. Отрисовка одного кадра сцены средствами Graphics2D и java.awt.geom
    public void drawScene() {
        if (renderPanel == null || !renderPanel.isShowing()) {
            return;
        }

        Graphics2D gr = (Graphics2D) renderPanel.getGraphics();
        if (gr == null) {
            return;
        }

        // Очистка области рисования (по примеру из методички)
        renderPanel.update(gr);
        gr.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Вычисляем координаты центра панели для размещения отрезка
        int startX = (int) ((renderPanel.getWidth() - this.q) / 2.0);
        int centerY = renderPanel.getHeight() / 2;

        // Горизонтальный отрезок (используем готовый класс Line2D.Double)
        gr.setColor(Color.BLACK);
        gr.setStroke(new BasicStroke(2.0f));
        Line2D.Double segment = new Line2D.Double(startX, centerY, startX + this.q, centerY);
        gr.draw(segment);

        // Колеблющаяся точка (используем готовый класс Ellipse2D.Double)
        double currentOffset = calculateDistance();
        double radius = 7.0;
        Ellipse2D.Double point = new Ellipse2D.Double(
                startX + currentOffset - radius,
                centerY - radius,
                radius * 2.0,
                radius * 2.0
        );
        gr.setColor(Color.RED);
        gr.fill(point);

        gr.dispose();
    }

    // 4. Переключение состояния процесса (Пуск / Стоп)
    public void toggleSimulation() {
        if (timer == null) {
            return;
        }
        if (this.isRunning) {
            timer.stop();
            this.isRunning = false;
            if (toggleButton != null) {
                toggleButton.setText("Пуск");
            }
        } else {
            applyParametersFromUI();
            timer.start();
            this.isRunning = true;
            if (toggleButton != null) {
                toggleButton.setText("Стоп");
            }
        }
    }

    // 5. Инициализация и запуск графического окна Swing
    public void initGUI() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                frame = new JFrame("Гармонические колебания точки");
                frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                frame.setLayout(new BorderLayout());

                // Верхняя панель с полями ввода и кнопкой
                JPanel controlPanel = new JPanel(new FlowLayout());
                controlPanel.add(new JLabel("Длина (q):"));
                qField = new JTextField(String.valueOf(q), 6);
                controlPanel.add(qField);

                controlPanel.add(new JLabel("Частота (w):"));
                wField = new JTextField(String.valueOf(w), 6);
                controlPanel.add(wField);

                toggleButton = new JButton("Пуск");
                toggleButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        toggleSimulation();
                    }
                });
                controlPanel.add(toggleButton);

                // Основная панель для отрисовки колебаний
                renderPanel = new JPanel();
                renderPanel.setPreferredSize(new Dimension(500, 300));
                renderPanel.setBackground(Color.WHITE);

                frame.add(controlPanel, BorderLayout.NORTH);
                frame.add(renderPanel, BorderLayout.CENTER);
                frame.pack();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);

                // Таймер обновления кадра каждые 40 мс (~25 FPS)
                timer = new Timer(40, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        t += 0.04;
                        drawScene();
                    }
                });
            }
        });
    }

    // 6. Вывод текущих параметров в консоль
    public void printStatus() {
        System.out.printf(
                "Параметры: q = %.2f, w = %.2f, t = %.2f c | X(t) = %.2f | Запущено: %b%n",
                this.q, this.w, this.t, calculateDistance(), this.isRunning
        );
    }

    // д. Меню управления через switch
    public void menu() {
        Scanner scanner = new Scanner(System.in);
        boolean exit = false;

        while (!exit) {
            System.out.println("\n--- МЕНЮ КЛАССА FOURTH ---");
            System.out.println("1. Задать длину отрезка (q) и частоту (w)");
            System.out.println("2. Показать текущие параметры и координату точки");
            System.out.println("3. Открыть графическое окно симуляции");
            System.out.println("4. Запустить / Остановить колебания");
            System.out.println("5. Сбросить время (t = 0)");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Ошибка: введите целое число.");
                scanner.next();
                continue;
            }

            int choice = scanner.nextInt();
            switch (choice) {
                case 1:
                    System.out.print("Введите длину отрезка q (> 0): ");
                    setQ(scanner.nextDouble());
                    System.out.print("Введите частоту w: ");
                    setW(scanner.nextDouble());
                    System.out.println("Параметры обновлены.");
                    break;
                case 2:
                    printStatus();
                    break;
                case 3:
                    initGUI();
                    System.out.println("Окно инициализировано.");
                    break;
                case 4:
                    if (frame == null || !frame.isDisplayable()) {
                        System.out.println("Сначала откройте графическое окно (пункт 3).");
                    } else {
                        toggleSimulation();
                        System.out.println("Состояние процесса изменено.");
                    }
                    break;
                case 5:
                    setT(0.0);
                    drawScene();
                    System.out.println("Время сброшено в 0.");
                    break;
                case 0:
                    if (timer != null) {
                        timer.stop();
                    }
                    if (frame != null) {
                        frame.dispose();
                    }
                    exit = true;
                    System.out.println("Завершение работы.");
                    break;
                default:
                    System.out.println("Неверный пункт меню.");
                    break;
            }
        }
    }
}