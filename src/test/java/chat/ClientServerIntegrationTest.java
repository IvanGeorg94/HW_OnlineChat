package chat;

import org.junit.jupiter.api.*;
import java.io.*;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ClientServerIntegrationTest {
    private Server server;
    private Thread serverThread;
    private final int TEST_PORT = 12346;

    @BeforeAll
    void startServer() throws IOException {
        server = new Server(TEST_PORT);
        serverThread = new Thread(() -> server.start());
        serverThread.setDaemon(true);
        serverThread.start();
        //время на запуск сервера
        try { Thread.sleep(500); } catch (InterruptedException e) {}
    }

    @AfterAll
    void stopServer() {
        serverThread.interrupt();
    }

    @Test
    void testTwoClientsExchangeMessages() throws Exception {
        try (Socket clientA = new Socket("localhost", TEST_PORT);
             Socket clientB = new Socket("localhost", TEST_PORT);
             PrintWriter outA = new PrintWriter(clientA.getOutputStream(), true);
             PrintWriter outB = new PrintWriter(clientB.getOutputStream(), true);
             BufferedReader inA = new BufferedReader(new InputStreamReader(clientA.getInputStream()));
             BufferedReader inB = new BufferedReader(new InputStreamReader(clientB.getInputStream()))) {

            // Отправляем имена
            outA.println("Alice");
            outB.println("Bob");

            // Небольшая пауза, чтобы сервер успел разослать приветствия
            Thread.sleep(200);
            // Очищаем буферы от системных сообщений
            while (inA.ready()) inA.readLine();
            while (inB.ready()) inB.readLine();

            // Alice отправляет сообщение
            outA.println("Hello Bob!");

            // Ждём появления сообщения у Bob
            String received = null;
            long start = System.currentTimeMillis();
            while (System.currentTimeMillis() - start < 2000) {
                if (inB.ready()) {
                    received = inB.readLine();
                    if (received != null && received.contains("Alice: Hello Bob!")) {
                        break;
                    }
                }
                Thread.sleep(50);
            }

            assertNotNull(received, "Bob не получил сообщение в течение 2 секунд");
            assertTrue(received.contains("Alice: Hello Bob!"), "Получено: " + received);

            // Выход из чата
            outA.println("/exit");
            outB.println("/exit");
        }
    }
}