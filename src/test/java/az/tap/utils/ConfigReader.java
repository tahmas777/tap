package az.tap.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {

    private static final Properties props = new Properties();

    static {
        try (InputStream in = ConfigReader.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (in != null) props.load(in);
        } catch (IOException e) {
            throw new RuntimeException("config.properties could not be loaded", e);
        }
    }

    public static String get(String key)                       { return props.getProperty(key); }
    public static String get(String key, String defaultValue)  { return props.getProperty(key, defaultValue); }
}
