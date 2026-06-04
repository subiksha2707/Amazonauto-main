package utilities;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

public class WaitUtils {
    private static final Logger logger = LoggerFactory.getLogger(WaitUtils.class);
    private WebDriver driver;
    private WebDriverWait wait;

    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        int timeoutSeconds = ConfigReader.getTimeout();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }

    public WebElement waitForElementVisible(WebElement element) {
        try {
            return wait.until(ExpectedConditions.visibilityOf(element));
        } catch (Exception e) {
            logger.warn("Element was not visible within timeout: {}", element, e);
            throw e;
        }
    }

    public WebElement waitForElementVisible(By locator) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (Exception e) {
            logger.warn("Element locator was not visible within timeout: {}", locator, e);
            throw e;
        }
    }

    public WebElement waitForElementClickable(WebElement element) {
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(element));
        } catch (Exception e) {
            logger.warn("Element was not clickable within timeout: {}", element, e);
            throw e;
        }
    }

    public WebElement waitForElementClickable(By locator) {
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (Exception e) {
            logger.warn("Element locator was not clickable within timeout: {}", locator, e);
            throw e;
        }
    }

    public WebElement waitForPresenceOfElement(By locator) {
        try {
            return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (Exception e) {
            logger.warn("Element locator presence not found: {}", locator, e);
            throw e;
        }
    }

    public List<WebElement> waitForVisibilityOfAllElements(List<WebElement> elements) {
        try {
            return wait.until(ExpectedConditions.visibilityOfAllElements(elements));
        } catch (Exception e) {
            logger.warn("All elements were not visible within timeout: size={}", elements.size(), e);
            throw e;
        }
    }

    public boolean waitForTitleContains(String titlePart) {
        try {
            return wait.until(ExpectedConditions.titleContains(titlePart));
        } catch (Exception e) {
            logger.warn("Title did not contain '{}' within timeout", titlePart, e);
            return false;
        }
    }

    public static void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            logger.error("Static sleep interrupted: ", e);
            Thread.currentThread().interrupt();
        }
    }
}
