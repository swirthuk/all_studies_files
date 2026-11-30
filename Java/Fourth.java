import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.Scanner;
import javax.swing.*;

public class Fourth {
    private double q;
    private double w;
    private double t;
    private boolean isRunning;

    private JFrame frame;
    private JPanel renderPanel;
    private JTextField qField;
    private JTextField wField;
    private JButton toggleButton;
    private Timer timer;

    public Fourth() {
        this.q = 250.0;
        this.w = 2.0;
        this.t = 0.0;
        this.isRunning = false;
    }

    public Fourth(double q, double w) {
        this.q = q > 0 ? q : 250.0;
        this.w = w;
        this.t = 0.0;
        this.isRunning = false;
    }

    public Fourth(Fourth other) {
        this.q = other.q;
        this.w = other.w;
        this.t = other.t;
        this.isRunning = other.isRunning;
    }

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

    public double calculateDistance() {
        return (q * (1.0 + Math.cos(w * t))) / 2.0;
    }

    public void applyParametersFromUI() {
        if (qField != null && wField != null) {
            String qText = qField.getText().trim();
            String wText = wField.getText().trim();

            if (qText.matches("\\d+(\\.\\d+)?") &&
                    wText.matches("-?\\d+(\\.\\d+)?")) {

                double parsedQ = Double.parseDouble(qText);
                double parsedW = Double.parseDouble(wText);

                if (parsedQ > 0) {
                    this.q = parsedQ;
                    this.w = parsedW;
                } else {
                    JOptionPane.showMessageDialog(frame,
                            "Длина отрезка q должна быть больше 0.");
                }

            } else {
                JOptionPane.showMessageDialog(frame,
                        "Введите корректные числовые значения для q и w.");
            }
        }
    }

    public void drawScene() {
        if (renderPanel == null || !renderPanel.isShowing()) {
            return;
        }

        Graphics2D gr = (Graphics2D) renderPanel.getGraphics();

        if (gr == null) {
            return;
        }

        renderPanel.update(gr);

        gr.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int panelWidth = renderPanel.getWidth();
        int panelHeight = renderPanel.getHeight();

        double segmentWidth = panelWidth * 0.7;
        int startX = (int) ((panelWidth - segmentWidth) / 2);
        int centerY = panelHeight / 2;

        gr.setColor(Color.BLACK);
        gr.setStroke(new BasicStroke(2.0f));

        Line2D.Double segment = new Line2D.Double(
                startX,
                centerY,
                startX + segmentWidth,
                centerY
        );

        gr.draw(segment);

        double currentOffset = calculateDistance();
        double scaledOffset = (currentOffset / q) * segmentWidth;

        double radius = 7.0;

        Ellipse2D.Double point = new Ellipse2D.Double(
                startX + scaledOffset - radius,
                centerY - radius,
                radius * 2.0,
                radius * 2.0
        );

        gr.setColor(Color.RED);
        gr.fill(point);

        gr.dispose();
    }

    public void toggleSimulation() {
        if (timer == null) {
            return;
        }

        if (isRunning) {
            timer.stop();
            isRunning = false;
            toggleButton.setText("Пуск");
        } else {
            applyParametersFromUI();

            timer.start();
            isRunning = true;
            toggleButton.setText("Стоп");
        }
    }

    public void initGUI() {
        if (frame != null && frame.isDisplayable()) {
            frame.setVisible(true);
            frame.toFront();
            return;
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                frame = new JFrame("Гармонические колебания точки");
                frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                frame.setLayout(new BorderLayout());
                frame.setMinimumSize(new Dimension(700, 400));

                JPanel controlPanel = new JPanel(
                        new FlowLayout(FlowLayout.CENTER, 10, 8)
                );

                controlPanel.setPreferredSize(new Dimension(700, 45));
                controlPanel.setMinimumSize(new Dimension(700, 45));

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

                renderPanel = new JPanel();
                renderPanel.setPreferredSize(new Dimension(500, 300));
                renderPanel.setBackground(Color.WHITE);

                frame.add(controlPanel, BorderLayout.NORTH);
                frame.add(renderPanel, BorderLayout.CENTER);

                frame.pack();
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);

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

    public void printStatus() {
        System.out.printf(
                "Параметры: q = %.2f, w = %.2f, t = %.2f c | X(t) = %.2f | Запущено: %b%n",
                q, w, t, calculateDistance(), isRunning
        );
    }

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
                    if (scanner.hasNextDouble()) {
                        setQ(scanner.nextDouble());
                    } else {
                        System.out.println("Некорректное значение q.");
                        scanner.next();
                        break;
                    }

                    System.out.print("Введите частоту w: ");
                    if (scanner.hasNextDouble()) {
                        setW(scanner.nextDouble());
                        System.out.println("Параметры обновлены.");
                    } else {
                        System.out.println("Некорректное значение w.");
                        scanner.next();
                    }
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
