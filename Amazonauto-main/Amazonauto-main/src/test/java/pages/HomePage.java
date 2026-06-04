package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utilities.WaitUtils;

public class HomePage {
    private static final Logger logger = LoggerFactory.getLogger(HomePage.class);
    private WebDriver driver;
    private WaitUtils waitUtils;

    @FindBy(id = "twotabsearchtextbox")
    private WebElement searchBox;

    @FindBy(id = "nav-search-submit-button")
    private WebElement searchButton;

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        PageFactory.initElements(driver, this);
    }

    /**
     * Checks if the home page is loaded by verifying the visibility of the search box.
     */
    public boolean isLoaded() {
        try {
            waitUtils.waitForElementVisible(searchBox);
            logger.info("Amazon Home Page verified loaded.");
            return true;
        } catch (Exception e) {
            logger.error("Amazon Home Page failed to load. Search input box not visible.");
            return false;
        }
    }

    /**
     * Performs a complete search flow for a keyword.
     */
    public void searchFor(String keyword) {
        waitUtils.waitForElementVisible(searchBox);
        searchBox.clear();
        searchBox.sendKeys(keyword);
        logger.info("Entered keyword: '{}' in search box.", keyword);

        waitUtils.waitForElementClickable(searchButton);
        searchButton.click();
        logger.info("Search button clicked.");
    }
}
