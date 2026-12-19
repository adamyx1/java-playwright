package listeners;

import com.microsoft.playwright.Page;
import org.testng.ITestContext;
import org.testng.ITestResult;
import pages.BaseClass;

public class TestListener {

    package listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.microsoft.playwright.Page;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import pages.BaseClass;
import utils.ExtentManager;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Base64;

    /*
     * A TestNG LISTENER "listens" to every test and reacts automatically:
     *
     * onTestStart -> add the test to the HTML report
     * onTestSuccess -> mark it PASSED
     * onTestFailure -> mark it FAILED + take a screenshot
     * onTestSkipped -> mark it SKIPPED
     * onFinish -> write the HTML report to disk
     *
     * The test classes don't need any reporting code. They only add
     * @Listeners(TestListener.class)
     * above the class.
     */

    public class TestListener implements ITestListener {

        private static final Logger log = LogManager.getLogger(TestListener.class);
        private static final ExtentReports extent = ExtentManager.getReport();

        // The report entry of the test that is running right now
// (our tests run one after another, so one variable is enough)
        private static ExtentTest currentTest;
        private static ITestResult currentResult;

        @Override
        public void onTestStart(ITestResult result) {
            String name = result.getMethod().getMethodName();

// For data provider tests, add the data to the name, e.g. validTextBoxTest [John Doe, ...]
            if (result.getParameters().length > 0) {
                name = name + " " + Arrays.toString(result.getParameters());
            }

            currentTest = extent.createTest(name, result.getMethod().getDescription());
            currentTest.assignCategory(result.getMethod().getGroups()); // smoke / regression
            currentResult = result;
        }
        //5
        @Override
        public void onTestSkipped(ITestResult result) {
// A test can be skipped before it even started (e.g. setup failed),
// so create its report entry here if onTestStart did not
            if (currentResult != result) {
                currentTest = extent.createTest(result.getMethod().getMethodName());
                currentResult = result;
            }
            if (result.getThrowable() != null) {
                currentTest.skip(result.getThrowable());
            } else {
                currentTest.skip("Test skipped");
            }
        }

        @Override
        public void onFinish(ITestContext context) {
            extent.flush(); // writes reports/ExtentReport.html
            log.info("HTML report written to reports/ExtentReport.html");
        }

        //6
// Gets the Playwright page from the test class (only UI tests extend BaseClass)
        private Page getPage(ITestResult result) {
            Object testClass = result.getInstance();
            if (testClass instanceof BaseClass) {
                return ((BaseClass) testClass).getPage();
            }
            return null;
        }
    }


}
