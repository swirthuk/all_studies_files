import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class ChatServer {

    private int port;
    private ServerSocket serverSocket;
    private ArrayList<ClientHandler> clients;

    public ChatServer() {
        this(8080);
    }

    public ChatServer(int port) {
        setPort(port);
        clients = new ArrayList<>();
    }

    public ChatServer(ChatServer other) {
        this(other.port);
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

    public ServerSocket getServerSocket() {
        return serverSocket;
    }

    public void setServerSocket(ServerSocket serverSocket) {
        this.serverSocket = serverSocket;
    }

    public ArrayList<ClientHandler> getClients() {
        return new ArrayList<>(clients);
    }

    public void setClients(ArrayList<ClientHandler> clients) {
        this.clients = new ArrayList<>(clients);
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(port);

            System.out.println("Сервер запущен. Порт: " + port);
            System.out.println("Ожидание подключений...");

            while (true) {
                Socket socket = serverSocket.accept();

                System.out.println("Новое подключение: " + socket.getInetAddress());

                ClientHandler client = new ClientHandler(socket, this);
                Thread thread = new Thread(client);

                thread.start();
            }

        } catch (IOException e) {
            System.out.println("Ошибка сервера: " + e.getMessage());

        } finally {
            stop();
        }
    }

    public synchronized void addClient(ClientHandler client) {
        clients.add(client);

        broadcast("Пользователь " + client.getUsername() + " вошёл в чат.");

        System.out.println(client.getUsername() + " вошёл в чат.");
    }

    public synchronized void removeClient(ClientHandler client) {
    if (clients.remove(client)) {
        broadcast("Пользователь " + client.getUsername() + " покинул чат.");

        System.out.println(client.getUsername() + " покинул чат.");
    }
}

    public synchronized void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.getWriter().println(message);
        }
    }

    public void stop() {
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
                System.out.println("Сервер остановлен.");
            } catch (IOException e) {
                System.out.println("Ошибка при остановке сервера: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        ChatServer server = new ChatServer();
        server.start();
    }
}
