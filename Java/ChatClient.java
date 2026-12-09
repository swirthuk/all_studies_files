import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ChatClient {

    private String host;
    private int port;
    private Socket socket;
    private BufferedReader serverReader;
    private PrintWriter serverWriter;
    private BufferedReader consoleReader;

    public ChatClient() {
        this("localhost", 8080);
    }

    public ChatClient(String host, int port) {
        setHost(host);
        setPort(port);
    }

    public ChatClient(ChatClient other) {
        this(other.host, other.port);
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Адрес сервера не может быть пустым.");
        }

        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Некорректный номер порта.");
        }

        this.port = port;
    }

    public Socket getSocket() {
        return socket;
    }

    public void setSocket(Socket socket) {
        this.socket = socket;
    }

    public BufferedReader getServerReader() {
        return serverReader;
    }

    public void setServerReader(BufferedReader serverReader) {
        this.serverReader = serverReader;
    }

    public PrintWriter getServerWriter() {
        return serverWriter;
    }

    public void setServerWriter(PrintWriter serverWriter) {
        this.serverWriter = serverWriter;
    }

    public BufferedReader getConsoleReader() {
        return consoleReader;
    }

    public void setConsoleReader(BufferedReader consoleReader) {
        this.consoleReader = consoleReader;
    }

    public void connect() {
        try (Socket connection = new Socket(host, port)) {
            socket = connection;

            serverReader = new BufferedReader(
                new InputStreamReader(
                    socket.getInputStream(),
                    StandardCharsets.UTF_8
                )
            );

            serverWriter = new PrintWriter(
                socket.getOutputStream(),
                true,
                StandardCharsets.UTF_8
            );

            consoleReader = new BufferedReader(
                new InputStreamReader(
                    System.in,
                    StandardCharsets.UTF_8
                )
            );

            System.out.print("Введите имя: ");

            String username = consoleReader.readLine();

            if (username == null || username.isBlank()) {
                System.out.println("Имя не может быть пустым.");
                return;
            }

            serverWriter.println(username);

            Thread receiver = new Thread(() -> {
                try {
                    String message;

                    while ((message = serverReader.readLine()) != null) {
                        System.out.println(message);
                    }

                } catch (IOException e) {
                    System.out.println("Соединение с сервером потеряно.");
                }
            });

            receiver.start();

            String command;

            while ((command = consoleReader.readLine()) != null) {
                if (command.equalsIgnoreCase("/exit")) {
                    serverWriter.println("/exit");
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println("Не удалось подключиться к серверу: " + e.getMessage());

        } finally {
            System.out.println("Вы отключились от чата.");
        }
    }

    public static void main(String[] args) {
        ChatClient client = new ChatClient();
        client.connect();
    }
}
