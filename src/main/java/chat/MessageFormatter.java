package chat;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MessageFormatter {
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static String format(String username, String message) {
        String timestamp = LocalDateTime.now().format(formatter);
        return String.format("[%s] %s: %s", timestamp, username, message);
    }

    public static String formatSystem(String text) {
        String timestamp = LocalDateTime.now().format(formatter);
        return String.format("[%s] [СИСТЕМА] %s", timestamp, text);
    }
}