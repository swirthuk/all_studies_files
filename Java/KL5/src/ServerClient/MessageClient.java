package ServerClient;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class MessageClient {
    private static final String DEFAULT_HOST = "127.0.0.1";
    private static final int DEFAULT_PORT = 8030;
    private static final String DEFAULT_CLIENT_NAME = "client-1";

    private final String host;
    private final int port;
    private final String clientName;

    public MessageClient(String host, int port, String clientName) {
        if (clientName == null || clientName.trim().isEmpty()
                || clientName.contains("\n") || clientName.contains("\r")) {
            throw new IllegalArgumentException("Имя клиента должно занимать одну непустую строку.");
        }

        this.host = host;
        this.port = port;
        this.clientName = clientName.trim();
    }

    public MessageClient(String clientName) {
        this(DEFAULT_HOST, DEFAULT_PORT, clientName);
    }

    public MessageClient() {
        this(DEFAULT_CLIENT_NAME);
    }

    public void run() {
        try (Socket socket = new Socket(host, port)) {
            System.out.println("Подключились к серверу " + host + ":" + port);
            sendName(socket);
            receiveMessages(socket);
        } catch (IOException e) {
            System.err.println("Ошибка клиента: " + e.getMessage());
        }
    }

    private void sendName(Socket socket) throws IOException {
        BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8)
        );

        writer.write(clientName);
        writer.newLine();
        writer.flush();
    }

    private void receiveMessages(Socket socket) throws IOException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
        );

        String message;
        while ((message = reader.readLine()) != null) {
            System.out.println("Получено от сервера: " + message);
        }
    }

    public static void main(String[] args) {
        launch();
    }

    private static void launch() {
        try {
            String name = System.getProperty("client.name", DEFAULT_CLIENT_NAME);
            new MessageClient(name).run();
        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка настроек клиента: " + e.getMessage());
        }
    }
}