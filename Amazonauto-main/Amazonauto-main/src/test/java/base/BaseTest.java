package base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utilities.ConfigReader;
import utilities.ExcelReader;
import utilities.ExcelWriter;

public class BaseTest {
    protected static final Logger logger = LoggerFactory.getLogger(BaseTest.class);

    @BeforeSuite
    public void setupSuite() {
        logger.info("====== Starting Automation Suite Setup ======");
        String inputPath = ConfigReader.getInputExcelPath();
        String outputPath = ConfigReader.getOutputExcelPath();
        
        // Ensure Input.xlsx exists and Output.xlsx is initialized fresh
        ExcelReader.createSampleInputIfNeeded(inputPath);
        ExcelWriter.initializeOutputFile(outputPath);
        logger.info("====== Suite Setup Completed ======");
    }

    @BeforeMethod
    public void setUp() {
        logger.info("------ Starting Test Setup: Initializing Browser ------");
        WebDriver driver = DriverFactory.initDriver();
        String targetUrl = ConfigReader.getUrl();
        driver.get(targetUrl);
        logger.info("Navigated to URL: {}", targetUrl);
        logger.info("------ Browser Setup Completed ------");
    }

    @AfterMethod
    public void tearDown() {
        logger.info("------ Starting Test Teardown: Quitting Browser ------");
        DriverFactory.quitDriver();
        logger.info("------ Browser Teardown Completed ------");
    }

    /**
     * Helper to get driver instance in child classes easily.
     */
    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }
}
