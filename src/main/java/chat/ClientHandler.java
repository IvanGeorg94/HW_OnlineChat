package chat;

import java.io.*;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final List<ClientHandler> clients;
    private final MessageLogger serverLogger;
    private PrintWriter out;
    private BufferedReader in;
    private String username;

    public ClientHandler(Socket socket, List<ClientHandler> clients, MessageLogger serverLogger) {
        this.socket = socket;
        this.clients = clients;
        this.serverLogger = serverLogger;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // 1. Получаем имя пользователя
            username = in.readLine();
            if (username == null || username.trim().isEmpty() || username.equals("/exit")) {
                close();
                return;
            }
            sendMessage(MessageFormatter.formatSystem("Добро пожаловать, " + username + "!"));
            broadcast(MessageFormatter.formatSystem(username + " присоединился к чату."));
            serverLogger.log(MessageFormatter.formatSystem(username + " подключился."));

            // 2. Читаем сообщения
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                if (inputLine.equalsIgnoreCase("/exit")) {
                    break;
                }
                String formatted = MessageFormatter.format(username, inputLine);
                broadcast(formatted);
                serverLogger.log(formatted);
            }

        } catch (IOException e) {
            System.err.println("Ошибка с клиентом " + username + ": " + e.getMessage());
        } finally {
            close();
            broadcast(MessageFormatter.formatSystem(username + " покинул чат."));
            serverLogger.log(MessageFormatter.formatSystem(username + " отключился."));
            clients.remove(this);
        }
    }

    private void broadcast(String message) {
        for (ClientHandler client : clients) {
            if (client != this) {
                client.sendMessage(message);
            }
        }
    }

    private void sendMessage(String message) {
        out.println(message);
    }

    private void close() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}