package utilities;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ScreenshotUtils {
    private static final Logger logger = LoggerFactory.getLogger(ScreenshotUtils.class);
    private static final String SCREENSHOTS_DIR = "reports/screenshots";

    public static String captureScreenshot(WebDriver driver, String testName) {
        if (driver == null) {
            logger.warn("Driver is null. Cannot capture screenshot.");
            return "";
        }

        try {
            // Create screenshots directory if it doesn't exist
            Path path = Paths.get(SCREENSHOTS_DIR);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                logger.info("Created screenshots directory at: {}", path.toAbsolutePath());
            }

            // Capture screenshot
            TakesScreenshot ts = (TakesScreenshot) driver;
            File source = ts.getScreenshotAs(OutputType.FILE);

            // Generate unique filename
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmssSSS").format(new Date());
            String fileName = testName.replaceAll("[^a-zA-Z0-9-_]", "_") + "_" + timestamp + ".png";
            Path destination = Paths.get(SCREENSHOTS_DIR, fileName);

            // Copy file to target path
            Files.copy(source.toPath(), destination);
            logger.info("Screenshot saved successfully to: {}", destination.toAbsolutePath());

            // Return relative path from report location (which is in 'reports/' folder)
            // If report is reports/ExtentReport.html, and screenshot is reports/screenshots/xxx.png,
            // relative path is: screenshots/xxx.png
            return "screenshots/" + fileName;

        } catch (IOException e) {
            logger.error("Failed to capture screenshot for test: {}", testName, e);
            return "";
        }
    }
}
