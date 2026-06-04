package reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import base.DriverFactory;
import utilities.ScreenshotUtils;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ExtentReportManager implements ITestListener {
    private static final Logger logger = LoggerFactory.getLogger(ExtentReportManager.class);
    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    public static ExtentReports getExtentInstance() {
        if (extent == null) {
            synchronized (ExtentReportManager.class) {
                if (extent == null) {
                    String finalPath = "reports/ExtentReport.html";
                    
                    File reportDir = new File("reports");
                    if (!reportDir.exists()) {
                        reportDir.mkdirs();
                    }

                    ExtentSparkReporter sparkReporter = new ExtentSparkReporter(finalPath);
                    sparkReporter.config().setTheme(Theme.DARK);
                    sparkReporter.config().setDocumentTitle("Amazon Smart Watch Extraction Report");
                    sparkReporter.config().setReportName("Amazon Search & Extract Execution Results");

                    extent = new ExtentReports();
                    extent.attachReporter(sparkReporter);
                    extent.setSystemInfo("Host Name", "Localhost");
                    extent.setSystemInfo("Environment", "QA Enterprise");
                    extent.setSystemInfo("User Name", System.getProperty("user.name"));
                    extent.setSystemInfo("OS", System.getProperty("os.name"));
                    logger.info("Extent Reports initialized at path: {}", finalPath);
                }
            }
        }
        return extent;
    }

    public static ExtentTest getTest() {
        return test.get();
    }

    public static void setTest(ExtentTest extentTest) {
        test.set(extentTest);
    }
    
    public static void logInfo(String message) {
        if (getTest() != null) {
            getTest().info(message);
        }
    }
    
    public static void logPass(String message) {
        if (getTest() != null) {
            getTest().pass(message);
        }
    }

    @Override
    public void onStart(ITestContext context) {
        getExtentInstance();
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
            logger.info("Extent Reports flushed and generated successfully.");
        }
    }

    @Override
    public void onTestStart(ITestResult result) {
        Object[] params = result.getParameters();
        String keyword = "";
        if (params != null && params.length > 1) {
            keyword = params[1].toString();
        }
        
        String testName = result.getMethod().getMethodName();
        if (!keyword.isEmpty()) {
            testName = testName + " - Keyword: " + keyword;
        }
        
        ExtentTest extentTest = extent.createTest(testName);
        setTest(extentTest);
        logger.info("Started test: {}", testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        getTest().log(Status.PASS, "Test Passed Successfully");
        logger.info("Test passed: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        getTest().log(Status.FAIL, "Test Failed: " + result.getThrowable());
        logger.error("Test failed: {}", result.getMethod().getMethodName(), result.getThrowable());
        
        WebDriver driver = DriverFactory.getDriver();
        if (driver != null) {
            String screenshotPath = ScreenshotUtils.captureScreenshot(driver, result.getMethod().getMethodName() + "_" + System.currentTimeMillis());
            if (!screenshotPath.isEmpty()) {
                getTest().addScreenCaptureFromPath(screenshotPath, "Failure Screenshot");
                logger.info("Screenshot attached to report: {}", screenshotPath);
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        getTest().log(Status.SKIP, "Test Skipped");
        logger.warn("Test skipped: {}", result.getMethod().getMethodName());
    }
}
