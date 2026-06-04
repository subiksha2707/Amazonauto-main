package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utilities.WaitUtils;

import java.util.List;

public class SearchResultsPage {
    private static final Logger logger = LoggerFactory.getLogger(SearchResultsPage.class);
    private WebDriver driver;
    private WaitUtils waitUtils;

    @FindBy(css = "div[data-component-type='s-search-result']")
    private List<WebElement> searchResultCards;

    @FindBy(css = "span.a-color-state")
    private WebElement searchResultsHeaderState;

    public SearchResultsPage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        PageFactory.initElements(driver, this);
    }

    /**
     * Verifies that the search results page is displayed.
     */
    public boolean isResultsDisplayed() {
        try {
            // Wait for at least one search result card to be visible
            waitUtils.waitForPresenceOfElement(By.cssSelector("div[data-component-type='s-search-result']"));
            logger.info("Search results page is verified loaded. Found {} results on the page.", searchResultCards.size());
            return !searchResultCards.isEmpty();
        } catch (Exception e) {
            logger.error("Failed to verify search results page loading: ", e);
            return false;
        }
    }

    /**
     * Finds and clicks the first non-sponsored (organic) product, switching to the newly opened tab.
     */
    public void selectFirstRelevantProduct() {
        logger.info("Filtering sponsored products to select the first organic result...");
        WebElement targetProductLink = null;

        for (WebElement card : searchResultCards) {
            boolean isSponsored = false;
            try {
                // Check for sponsored markers in various labels Amazon uses
                List<WebElement> sponsorLabels = card.findElements(By.xpath(".//span[contains(text(),'Sponsored') or contains(text(),'Ad') or contains(text(),'sponsored')]"));
                if (!sponsorLabels.isEmpty()) {
                    isSponsored = true;
                }
            } catch (Exception e) {
                // If checking throws exception, assume organic
            }

            if (!isSponsored) {
                try {
                    // Find the main title link of the product card
                    targetProductLink = card.findElement(By.cssSelector("h2 a.a-link-normal"));
                    break; // Organic result found!
                } catch (Exception e) {
                    try {
                        // Fallback selector for some layouts
                        targetProductLink = card.findElement(By.cssSelector("a.a-link-normal.s-no-outline"));
                        break;
                    } catch (Exception ex) {
                        // Continue checking other cards
                    }
                }
            }
        }

        // Fallback: If no organic card could be determined, click the first search result card
        if (targetProductLink == null && !searchResultCards.isEmpty()) {
            logger.warn("Could not isolate a non-sponsored card. Falling back to the first available search result card.");
            try {
                targetProductLink = searchResultCards.get(0).findElement(By.cssSelector("h2 a.a-link-normal"));
            } catch (Exception e) {
                targetProductLink = searchResultCards.get(0).findElement(By.tagName("a"));
            }
        }

        if (targetProductLink != null) {
            String productText = targetProductLink.getText();
            logger.info("Clicking on organic product: '{}'", productText);

            // Amazon opens products in a new window/tab (target="_blank")
            String originalWindow = driver.getWindowHandle();
            waitUtils.waitForElementClickable(targetProductLink);
            targetProductLink.click();

            // Wait and switch window handles
            WaitUtils.sleep(2500); // Wait for the new tab to be registered in driver
            boolean switched = false;
            for (String windowHandle : driver.getWindowHandles()) {
                if (!windowHandle.equals(originalWindow)) {
                    driver.switchTo().window(windowHandle);
                    logger.info("Successfully switched to the product detail tab.");
                    switched = true;
                    break;
                }
            }
            if (!switched) {
                logger.info("No new tab was opened; proceeding in the current window.");
            }
        } else {
            logger.error("No clickable product cards found on search results page.");
            throw new RuntimeException("No product items available to select on search results page.");
        }
    }
}
