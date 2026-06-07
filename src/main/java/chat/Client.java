package chat;

import java.io.*;
import java.net.Socket;

public class Client {
    private final String host;
    private final int port;
    private MessageLogger clientLogger;

    public Client(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start() throws IOException {
        // Лог клиента – всегда в file.log в рабочей папке
        clientLogger = new MessageLogger("file.log", true);

        try (Socket socket = new Socket(host, port);
             BufferedReader userInput = new BufferedReader(new InputStreamReader(System.in));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            //Выбор имени
            System.out.print("Введите ваше имя: ");
            String username = userInput.readLine();
            if (username == null || username.trim().isEmpty()) {
                System.out.println("Имя не может быть пустым. Выход.");
                return;
            }
            out.println(username); // отправляем имя серверу

            //Поток для чтения сообщений от сервера
            Thread receiver = new Thread(() -> {
                try {
                    String serverMsg;
                    while ((serverMsg = in.readLine()) != null) {
                        System.out.println(serverMsg);
                        clientLogger.log(serverMsg);
                    }
                } catch (IOException e) {
                    if (!socket.isClosed()) {
                        System.err.println("Соединение с сервером потеряно.");
                    }
                }
            });
            receiver.setDaemon(true);
            receiver.start();

            // Основной цикл отправки сообщений
            String userMessage;
            while ((userMessage = userInput.readLine()) != null) {
                if (userMessage.equalsIgnoreCase("/exit")) {
                    out.println("/exit");
                    break;
                }
                out.println(userMessage);
                String formattedSelf = MessageFormatter.format(username, userMessage);
                clientLogger.log(formattedSelf);
            }
        } catch (IOException e) {
            System.err.println("Ошибка клиента: " + e.getMessage());
        } finally {
            if (clientLogger != null) clientLogger.close();
        }
    }

    public static void main(String[] args) {
        try {
            ConfigReader config = new ConfigReader("settings.txt");
            String host = config.getHost();
            int port = config.getPort();
            new Client(host, port).start();
        } catch (IOException e) {
            System.err.println("Не удалось загрузить настройки: " + e.getMessage());
            System.exit(1);
        }
    }
}