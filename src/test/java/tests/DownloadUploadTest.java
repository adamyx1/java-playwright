package tests;

import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import listeners.TestListener;
import pages.BaseClass;
import pages.DownloadUploadPage;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

// The listener adds every test to the HTML report and takes screenshots on failure
@Listeners(TestListener.class)
public class DownloadUploadTest extends BaseClass {

    // A small file that lives in the project, used for the upload test
    private static final Path UPLOAD_FILE = Paths.get("src", "test", "resources", "testdata", "sample-upload.txt");

    // alwaysRun = true: setup/teardown also run when we only run one group (smoke / regression)
    @BeforeMethod(alwaysRun = true)
    public void runBeforeEachTestMethod() {
        setUp();
        openBaseUrl();
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser(ITestResult testResult) {
        tearDown(testResult);
    }

    @Test(groups = {"smoke", "regression"}, description = "Download the sample file and check it was saved")
    public void downloadFileTest() throws Exception {
        DownloadUploadPage uploadPage = new DownloadUploadPage(page);
        uploadPage.openUploadAndDownloadPage();

        Path downloadedFile = uploadPage.downloadFile();

        // The file must exist on disk and must not be empty
        Assert.assertTrue(Files.exists(downloadedFile), "Downloaded file was not saved");
        Assert.assertTrue(Files.size(downloadedFile) > 0, "Downloaded file is empty");
        Assert.assertEquals(downloadedFile.getFileName().toString(), "sampleFile.jpeg");
    }

    @Test(groups = {"regression"}, description = "Upload a file and check the page shows its name")
    public void uploadFileTest() {
        Assert.assertTrue(Files.exists(UPLOAD_FILE), "Test file is missing: " + UPLOAD_FILE);

        DownloadUploadPage uploadPage = new DownloadUploadPage(page);
        uploadPage.openUploadAndDownloadPage();

        uploadPage.uploadFile(UPLOAD_FILE);
        uploadPage.verifyUploadedFileName(UPLOAD_FILE.getFileName().toString());
    }
}
