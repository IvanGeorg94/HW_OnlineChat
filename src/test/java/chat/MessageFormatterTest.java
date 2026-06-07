package chat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MessageFormatterTest {
    @Test
    void testFormat() {
        String result = MessageFormatter.format("Alice", "Hello");
        assertTrue(result.matches("\\[\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\] Alice: Hello"));
    }

    @Test
    void testFormatSystem() {
        String result = MessageFormatter.formatSystem("Server started");
        assertTrue(result.matches("\\[\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\] \\[СИСТЕМА\\] Server started"));
    }
}