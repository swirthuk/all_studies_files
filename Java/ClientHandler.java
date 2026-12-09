import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {

    private Socket socket;
    private ChatServer server;
    private String username;
    private PrintWriter writer;

    public ClientHandler() {
        this(null, null);
    }

    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
        username = "";
    }

    public ClientHandler(ClientHandler other) {
        this(null, other.server);
        username = other.username;
    }

    public Socket getSocket() {
        return socket;
    }

    public void setSocket(Socket socket) {
        this.socket = socket;
    }

    public ChatServer getServer() {
        return server;
    }

    public void setServer(ChatServer server) {
        this.server = server;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public PrintWriter getWriter() {
        return writer;
    }

    public void setWriter(PrintWriter writer) {
        this.writer = writer;
    }

    @Override
    public void run() {
        if (socket == null || server == null) {
            return;
        }

        boolean connected = false;

        try (
            Socket clientSocket = socket;
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                    clientSocket.getInputStream(),
                    StandardCharsets.UTF_8
                )
            );
            PrintWriter output = new PrintWriter(
                clientSocket.getOutputStream(),
                true,
                StandardCharsets.UTF_8
            )
        ) {
            writer = output;

            username = reader.readLine();

            if (username == null || username.isBlank()) {
                return;
            }

            username = username.trim();

            server.addClient(this);
            connected = true;

            String message;

            while ((message = reader.readLine()) != null) {
                if (message.equalsIgnoreCase("/exit")) {
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println("Соединение с клиентом потеряно.");

        } finally {
            if (connected) {
                server.removeClient(this);
            }
        }
    }
}
