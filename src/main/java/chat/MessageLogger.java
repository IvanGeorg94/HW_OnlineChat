package chat;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MessageLogger {
    private final PrintWriter writer;

    public MessageLogger(String filePath, boolean append) throws IOException {
        this.writer = new PrintWriter(new FileWriter(filePath, append), true);
    }

    public synchronized void log(String message) {
        writer.println(message);
    }

    public void close() {
        writer.close();
    }
}