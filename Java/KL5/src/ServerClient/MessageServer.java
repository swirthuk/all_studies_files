package ServerClient;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class MessageServer {
    private static final int DEFAULT_PORT = 8030;

    private final int port;
    private final ScheduledMessage scheduledMessage;
    private final ConcurrentMap<String, BufferedWriter> connectedClients;

    public MessageServer(int port, ScheduledMessage scheduledMessage) {
        this.port = port;
        this.scheduledMessage = scheduledMessage;
        this.connectedClients = new ConcurrentHashMap<>();
    }

    public MessageServer(ScheduledMessage scheduledMessage) {
        this(DEFAULT_PORT, scheduledMessage);
    }

    public void run() {
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            Duration delay = scheduledMessage.delayFrom(Instant.now());
            scheduler.schedule(
                    this::sendScheduledMessage,
                    delay.toNanos(),
                    TimeUnit.NANOSECONDS
            );

            System.out.println("Сервер слушает порт " + port);
            System.out.println("Получатели рассылки: " + scheduledMessage.getRecipients());
            acceptClients(serverSocket);
        } catch (IOException e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        } finally {
            scheduler.shutdownNow();
        }
    }

    private void acceptClients(ServerSocket serverSocket) throws IOException {
        while (true) {
            Socket client = serverSocket.accept();
            Thread worker = new Thread(() -> serveClient(client));
            worker.start();
        }
    }

    private void serveClient(Socket client) {
        try (Socket connection = client) {
            handleClient(connection);
        } catch (IOException e) {
            System.err.println("Ошибка при обслуживании клиента: " + e.getMessage());
        }
    }

    private void handleClient(Socket client) throws IOException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8)
        );

        String receivedName = reader.readLine();
        if (receivedName == null || receivedName.trim().isEmpty()) {
            return;
        }

        String clientName = receivedName.trim();
        BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8)
        );

        try {
            synchronized (writer) {
                if (connectedClients.putIfAbsent(clientName, writer) != null) {
                    sendLine(writer, "Имя уже используется: " + clientName);
                    return;
                }

                sendLine(writer, "Привет, " + clientName + "!");
            }

            System.out.println("Клиент подключился: " + clientName);

            while (reader.readLine() != null) {
                // После регистрации ждём закрытия входного потока.
            }
        } finally {
            if (connectedClients.remove(clientName, writer)) {
                System.out.println("Клиент отключился: " + clientName);
            }
        }
    }

    private void sendScheduledMessage() {
        for (String recipient : scheduledMessage.getRecipients()) {
            sendToClient(recipient);
        }
    }

    private void sendToClient(String recipient) {
        BufferedWriter writer = connectedClients.get(recipient);

        if (writer == null) {
            System.out.println("Получатель не подключён: " + recipient);
            return;
        }

        try {
            sendLine(writer, scheduledMessage.getText());
            System.out.println("Сообщение записано в сокет клиента: " + recipient);
        } catch (IOException e) {
            System.err.println("Ошибка отправки клиенту " + recipient + ": " + e.getMessage());
        }
    }

    private void sendLine(BufferedWriter writer, String text) throws IOException {
        synchronized (writer) {
            writer.write(text);
            writer.newLine();
            writer.flush();
        }
    }

    public static void main(String[] args) {
        launch();
    }

    private static void launch() {
        try {
            new MessageServer(ScheduledMessage.fromSystemProperties()).run();
        } catch (IllegalArgumentException | ArithmeticException e) {
            System.err.println("Ошибка настроек сервера: " + e.getMessage());
        }
    }
}