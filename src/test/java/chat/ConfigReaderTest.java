package chat;

import org.junit.jupiter.api.Test;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

class ConfigReaderTest {
    @Test
    void testReadConfig() throws IOException {
        ConfigReader config = new ConfigReader("settings.txt");
        assertEquals("localhost", config.getHost());
        assertEquals(12345, config.getPort());
    }
}