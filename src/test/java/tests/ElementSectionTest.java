package tests;

import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import listeners.TestListener;
import pages.BaseClass;
import pages.ElementPage;

// The listener adds every test to the HTML report and takes screenshots on failure
@Listeners(TestListener.class)
public class ElementSectionTest extends BaseClass {

    // alwaysRun = true: setup/teardown also run when we only run one group (smoke / regression)
    @BeforeMethod(alwaysRun = true)
    public void runBeforeEachTestMethod() {
        setUp();
        openBaseUrl();   // base.url from config.properties
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser(ITestResult testResult) {
        tearDown(testResult);
    }

    // =====================================================================
    // TEXT BOX: POSITIVE tests (valid data -> the form is accepted)
    // =====================================================================

    /*
     * Each row { ... } is ONE test run.
     * Columns: fullName, email, currentAddress, permanentAddress
     *
     * Name and the two addresses are optional on demoqa,
     * so rows with an empty name or address are still VALID.
     */
    @DataProvider(name = "validTextBoxData")
    public Object[][] validTextBoxData() {
        return new Object[][] {
                { "John Doe",   "johndoe@gmail.com",   "123 Main St", "123 Main St, Colorado" },
                { "Jane Smith", "jane.smith@test.com", "45 Oak Ave",  "45 Oak Ave, Texas" }
//                { "",           "ali.rahman@mail.com", "9 Pine Road", "9 Pine Road, New York" },  // no name
//                { "Ali Rahman", "ali.rahman@mail.com", "",            "9 Pine Road, New York" },  // no current address
//                { "Ali Rahman", "ali.rahman@mail.com", "9 Pine Road", "" }                        // no permanent address
        };
    }

    @Test(dataProvider = "validTextBoxData", groups = {"smoke", "regression"},
          description = "Valid data is accepted and shown in the output box")
    public void validTextBoxTest(String fullName, String email,
                                 String currentAddress, String permanentAddress) {
        log.info("POSITIVE Text Box test for: '" + fullName + "', '" + email + "'");

        ElementPage elementPage = new ElementPage(page);
        elementPage.textBoxFunction(fullName, email, currentAddress, permanentAddress);
        elementPage.verifySubmittedData(fullName, email, currentAddress, permanentAddress);
    }

    // =====================================================================
    // TEXT BOX: NEGATIVE tests (invalid email -> the form is rejected)
    // =====================================================================

    @DataProvider(name = "invalidEmailData")
    public Object[][] invalidEmailData() {
        return new Object[][] {
                { "Ali Rahman", "ali.rahmanmail.com",   "9 Pine Road", "9 Pine Road, New York" },  // no @
                { "Ali Rahman", "ali.rahman@",          "9 Pine Road", "9 Pine Road, New York" },  // nothing after @
                { "Ali Rahman", "ali rahman@mail.com",  "9 Pine Road", "9 Pine Road, New York" }   // space
        };
    }

    @Test(dataProvider = "invalidEmailData", groups = {"regression"},
          description = "An invalid email is rejected and nothing is shown")
    public void invalidEmailTest(String fullName, String email,
                                 String currentAddress, String permanentAddress) {
        log.info("NEGATIVE Text Box test with email: '" + email + "'");

        ElementPage elementPage = new ElementPage(page);
        elementPage.textBoxFunction(fullName, email, currentAddress, permanentAddress);
        elementPage.verifyEmailIsRejected();
    }

    // =====================================================================
    // OTHER ELEMENTS
    // =====================================================================

    @Test(groups = {"regression"}, description = "Check the Home checkbox")
    public void checkBoxTest() {
        ElementPage elementPage = new ElementPage(page);
        elementPage.checkBoxTest();
    }

//    @Test(groups = {"regression"})
    public void radioButtonTest() {
        ElementPage elementPage = new ElementPage(page);
        elementPage.radioButtonTest();
    }

    @Test(groups = {"smoke", "regression"}, description = "Double, right and dynamic click")
    public void buttonsTest() {
        ElementPage elementPage = new ElementPage(page);
        elementPage.buttonsTest();
    }

//    @Test(groups = {"regression"})
//    public void clickOnRadioButtonTest() {
//        ElementPage elementPage = new ElementPage(page);
//        elementPage.clickOnRadioButton();
//    }
//
//    @Test(groups = {"regression"})
//    public void webTableTest() {
//        ElementPage elementPage = new ElementPage(page);
//        elementPage.webTableTest();
//    }
//
//    @Test(groups = {"regression"})
//    public void validateValidAndBrokenLinks() {
//        ElementPage elementPage = new ElementPage(page);
//        elementPage.validateValidAndBrokenLinks();
//    }

}
