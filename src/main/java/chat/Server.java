package chat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {
    private final int port;
    private final MessageLogger serverLogger;
    private final List<ClientHandler> clients = new CopyOnWriteArrayList<>();

    public Server(int port) throws IOException {
        this.port = port;
        this.serverLogger = new MessageLogger("file.log", true); // дополняем лог
    }

    public void start() {
        System.out.println("Сервер запущен на порту " + port);
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, clients, serverLogger);
                clients.add(handler);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
        } finally {
            serverLogger.close();
        }
    }

    public static void main(String[] args) {
        try {
            ConfigReader config = new ConfigReader("settings.txt");
            int port = config.getPort();
            new Server(port).start();
        } catch (IOException e) {
            System.err.println("Не удалось загрузить настройки: " + e.getMessage());
            System.exit(1);
        }
    }
}