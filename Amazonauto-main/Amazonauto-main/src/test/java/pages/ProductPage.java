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

public class ProductPage {
    private static final Logger logger = LoggerFactory.getLogger(ProductPage.class);
    private WebDriver driver;
    private WaitUtils waitUtils;

    @FindBy(id = "productTitle")
    private WebElement productTitle;

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        PageFactory.initElements(driver, this);
    }

    /**
     * Checks if the product page is loaded by verifying product title visibility.
     */
    public boolean isLoaded() {
        try {
            waitUtils.waitForElementVisible(productTitle);
            logger.info("Product Detail Page verified loaded.");
            return true;
        } catch (Exception e) {
            logger.error("Product Detail Page failed to load. Product title element not visible.");
            return false;
        }
    }

    /**
     * Gets product name/title.
     */
    public String getProductTitle() {
        try {
            waitUtils.waitForElementVisible(productTitle);
            return productTitle.getText().trim();
        } catch (Exception e) {
            logger.error("Error extracting product title: ", e);
            return "N/A";
        }
    }

    /**
     * Extracts product price using cascading selectors.
     */
    public String getProductPrice() {
        String price = "N/A";
        By[] priceSelectors = {
            By.cssSelector("span.a-price span.a-offscreen"), // Standard price tag
            By.cssSelector("#corePriceDisplay_desktop_feature_div span.a-price-whole"),
            By.cssSelector("span.a-price.apexPriceToPay span.a-offscreen"),
            By.cssSelector("span#priceblock_ourprice"),
            By.cssSelector("span#priceblock_dealprice"),
            By.cssSelector("div#apex_desktop span.a-price-whole")
        };

        for (By selector : priceSelectors) {
            try {
                List<WebElement> elements = driver.findElements(selector);
                if (!elements.isEmpty()) {
                    WebElement el = elements.get(0);
                    // Use textContent since standard price spans often have display:none children or are screen-reader only
                    String text = el.getAttribute("textContent");
                    if (text == null || text.trim().isEmpty()) {
                        text = el.getText();
                    }
                    if (text != null && !text.trim().isEmpty()) {
                        price = text.trim();
                        break;
                    }
                }
            } catch (Exception e) {
                // Continue scanning fallback selectors
            }
        }
        logger.info("Extracted Product Price: {}", price);
        return price;
    }

    /**
     * Extracts product rating star count.
     */
    public String getProductRating() {
        String rating = "N/A";
        By[] ratingSelectors = {
            By.cssSelector("span[data-hook='rating-out-of-text']"),
            By.cssSelector("div#averageCustomerReviews span.a-icon-alt"),
            By.cssSelector("span.a-icon-alt"),
            By.xpath("//div[@id='averageCustomerReviews']//i[contains(@class,'a-icon-star')]/span")
        };

        for (By selector : ratingSelectors) {
            try {
                List<WebElement> elements = driver.findElements(selector);
                if (!elements.isEmpty()) {
                    WebElement el = elements.get(0);
                    String text = el.getAttribute("textContent");
                    if (text == null || text.trim().isEmpty()) {
                        text = el.getText();
                    }
                    if (text != null && !text.trim().isEmpty()) {
                        rating = text.trim();
                        break;
                    }
                }
            } catch (Exception e) {
                // Continue scanning
            }
        }
        logger.info("Extracted Product Rating: {}", rating);
        return rating;
    }

    /**
     * Extracts product reviews/ratings count.
     */
    public String getProductReviewsCount() {
        String reviews = "0";
        By[] reviewSelectors = {
            By.id("acrCustomerReviewText"),
            By.cssSelector("span#acrCustomerReviewText"),
            By.cssSelector("a#acrCustomerReviewLink span")
        };

        for (By selector : reviewSelectors) {
            try {
                List<WebElement> elements = driver.findElements(selector);
                if (!elements.isEmpty()) {
                    WebElement el = elements.get(0);
                    String text = el.getText().trim();
                    if (!text.isEmpty()) {
                        reviews = text;
                        break;
                    }
                }
            } catch (Exception e) {
                // Continue scanning
            }
        }
        logger.info("Extracted Product Reviews Count: {}", reviews);
        return reviews;
    }

    /**
     * Extracts product stock / availability status.
     */
    public String getProductAvailability() {
        String availability = "In Stock"; // Default fallback
        By availabilitySelector = By.cssSelector("div#availability span");

        try {
            List<WebElement> elements = driver.findElements(availabilitySelector);
            if (!elements.isEmpty()) {
                String text = elements.get(0).getText().trim();
                if (!text.isEmpty()) {
                    availability = text;
                }
            } else {
                List<WebElement> outOfStockEl = driver.findElements(By.id("outOfStock"));
                if (!outOfStockEl.isEmpty() && outOfStockEl.get(0).isDisplayed()) {
                    availability = "Currently unavailable / Out of Stock";
                }
            }
        } catch (Exception e) {
            logger.warn("Error checking product availability, defaulting to In Stock: ", e);
        }
        logger.info("Extracted Product Availability: {}", availability);
        return availability;
    }

    /**
     * Retrieves the current product page URL.
     */
    public String getProductUrl() {
        String url = driver.getCurrentUrl();
        logger.info("Extracted Product URL: {}", url);
        return url;
    }
}
