package chat;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private final Properties props = new Properties();

    public ConfigReader(String resourcePath) throws IOException {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IOException("Файл настроек не найден: " + resourcePath);
            }
            props.load(input);
        }
    }

    public String getHost() {
        return props.getProperty("server.host", "localhost");
    }

    public int getPort() {
        return Integer.parseInt(props.getProperty("server.port", "12345"));
    }
}