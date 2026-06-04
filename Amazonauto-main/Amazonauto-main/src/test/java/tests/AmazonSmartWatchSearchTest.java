package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.SearchResultsPage;
import pages.ProductPage;
import reports.ExtentReportManager;
import utilities.ConfigReader;
import utilities.ExcelReader;
import utilities.ExcelWriter;

public class AmazonSmartWatchSearchTest extends BaseTest {

    @DataProvider(name = "searchKeywordsProvider")
    public Object[][] getSearchKeywords() {
        String inputPath = ConfigReader.getInputExcelPath();
        logger.info("Loading test keywords from input file: {}", inputPath);
        // Reading sheet named "Keywords" or the first sheet
        return ExcelReader.getTestData(inputPath, "Keywords");
    }

    @Test(dataProvider = "searchKeywordsProvider", description = "Search smart watch keyword, verify search results, open first product, extract info and save to Excel")
    public void testExtractProductDetails(String testId, String searchKeyword) {
        logger.info("Executing Test Case ID: {} for Keyword: '{}'", testId, searchKeyword);
        ExtentReportManager.logInfo("Running extraction flow for Search Keyword: " + searchKeyword);

        // 1. Initialize Page Objects
        HomePage homePage = new HomePage(getDriver());
        SearchResultsPage searchResultsPage = new SearchResultsPage(getDriver());
        ProductPage productPage = new ProductPage(getDriver());

        // 2. Verify Amazon homepage loaded
        Assert.assertTrue(homePage.isLoaded(), "Assertion Failed: Amazon Home Page could not be loaded!");
        ExtentReportManager.logPass("Amazon Homepage loaded successfully.");

        // 3. Search keyword from Excel
        homePage.searchFor(searchKeyword);
        ExtentReportManager.logInfo("Searched for keyword: " + searchKeyword);

        // 4. Verify search results are displayed
        Assert.assertTrue(searchResultsPage.isResultsDisplayed(), "Assertion Failed: Search results are not displayed!");
        ExtentReportManager.logPass("Search results displayed successfully.");

        // 5. Open the first organic product and switch to detail tab
        searchResultsPage.selectFirstRelevantProduct();
        ExtentReportManager.logInfo("Selected first organic product search result card.");

        // 6. Verify product page opened
        Assert.assertTrue(productPage.isLoaded(), "Assertion Failed: Product detail page could not be loaded!");
        ExtentReportManager.logPass("Product Detail page opened successfully.");

        // 7. Capture Details
        String productName = productPage.getProductTitle();
        String price = productPage.getProductPrice();
        String rating = productPage.getProductRating();
        String reviews = productPage.getProductReviewsCount();
        String availability = productPage.getProductAvailability();
        String productUrl = productPage.getProductUrl();

        // 8. Assertions
        Assert.assertNotNull(productName, "Assertion Failed: Product Name is null!");
        Assert.assertFalse(productName.trim().isEmpty(), "Assertion Failed: Product Name is empty!");
        ExtentReportManager.logPass("Verified Product Name is not empty: " + productName);

        // Dynamic price assertion: fail only if product is listed as in-stock but price is not visible
        boolean isUnavailable = availability.toLowerCase().contains("unavailable") 
                || availability.toLowerCase().contains("out of stock");
        
        if (isUnavailable) {
            logger.warn("Product is currently unavailable or out of stock. Skipping price validation assertion.");
            ExtentReportManager.logInfo("Product is out of stock. Price is unavailable.");
        } else {
            Assert.assertNotEquals(price, "N/A", "Assertion Failed: Product Price is not displayed for In-Stock item!");
            ExtentReportManager.logPass("Verified Product Price is displayed: " + price);
        }

        // Log extracted details to Extent Report
        String htmlLog = "<strong>Extracted Product Information:</strong><br/>"
                + "• <strong>Title:</strong> " + productName + "<br/>"
                + "• <strong>Price:</strong> " + price + "<br/>"
                + "• <strong>Rating:</strong> " + rating + "<br/>"
                + "• <strong>Reviews:</strong> " + reviews + "<br/>"
                + "• <strong>Availability:</strong> " + availability + "<br/>"
                + "• <strong>URL:</strong> <a href='" + productUrl + "' target='_blank'>" + productUrl + "</a>";
        ExtentReportManager.logInfo(htmlLog);

        // 9. Save extracted details to Output.xlsx
        String outputPath = ConfigReader.getOutputExcelPath();
        ExcelWriter.writeRow(outputPath, searchKeyword, productName, price, rating, reviews, availability, productUrl);
        logger.info("Saved extracted details for keyword '{}' to: {}", searchKeyword, outputPath);
        ExtentReportManager.logPass("Data written successfully to Output.xlsx");
    }
}
