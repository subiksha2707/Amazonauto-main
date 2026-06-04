package utilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
    private static final Logger logger = LoggerFactory.getLogger(ConfigReader.class);
    private static Properties properties;

    static {
        properties = new Properties();
        try (InputStream input = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input == null) {
                logger.error("Unable to find config.properties in resources directory");
                throw new RuntimeException("config.properties not found in resources!");
            }
            properties.load(input);
            logger.info("Loaded config.properties successfully");
        } catch (Exception e) {
            logger.error("Exception occurred while loading config.properties: ", e);
            throw new RuntimeException(e);
        }
    }

    public static String getProperty(String key) {
        return properties.getProperty(key);
    }

    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public static String getBrowser() {
        return getProperty("browser", "chrome");
    }

    public static String getUrl() {
        return getProperty("url", "https://www.amazon.in");
    }

    public static int getTimeout() {
        return Integer.parseInt(getProperty("timeout", "10"));
    }

    public static boolean getHeadless() {
        return Boolean.parseBoolean(getProperty("headless", "false"));
    }

    public static String getInputExcelPath() {
        return getProperty("inputExcelPath", "Input.xlsx");
    }

    public static String getOutputExcelPath() {
        return getProperty("outputExcelPath", "Output.xlsx");
    }

    public static boolean getScreenshotOnFailure() {
        return Boolean.parseBoolean(getProperty("screenshotOnFailure", "true"));
    }
}
