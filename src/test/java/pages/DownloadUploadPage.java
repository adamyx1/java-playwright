package pages;

import com.microsoft.playwright.Download;
import com.microsoft.playwright.Page;

import java.nio.file.Path;
import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/*
 * DownloadUploadPage: the "Upload and Download" page of demoqa.com
 *
 * Encapsulation: the locators are private, tests only call the public methods.
 *
 * New Playwright ideas on this page:
 *   - page.waitForDownload(...)  -> catch a file that the browser downloads
 *   - setInputFiles(...)         -> choose a file in an <input type="file">
 */
public class DownloadUploadPage extends BaseClass {

    // =====================================================================
    // LOCATORS (private: only this class can see them)
    // =====================================================================
    private static final String ELEMENTS_TEXT = "Elements";
    private static final String UPLOAD_DOWNLOAD_MENU = "Upload and Download";
    private static final String DOWNLOAD_BUTTON = "#downloadButton";
    private static final String UPLOAD_INPUT = "#uploadFile";
    private static final String UPLOADED_FILE_PATH = "#uploadedFilePath";

    // Downloaded files are saved in this folder (inside the project)
    private static final String DOWNLOAD_FOLDER = "downloads";

    public DownloadUploadPage(Page page) {
        super(page);
    }

    // =====================================================================
    // PUBLIC page actions
    // =====================================================================

    public void openUploadAndDownloadPage() {
        log.info("Opening Elements > Upload and Download");
        page.getByText(ELEMENTS_TEXT).click();
        page.getByText(UPLOAD_DOWNLOAD_MENU, new Page.GetByTextOptions().setExact(true)).click();

        // Make sure we are on the right page before we continue
        assertThat(page.locator(DOWNLOAD_BUTTON)).isVisible();
    }

    /*
     * Clicks "Download" and saves the file in the downloads folder.
     * Returns the path of the saved file, so the test can check it.
     */
    public Path downloadFile() {
        // waitForDownload: start waiting, THEN click, then give us the download
        Download download = page.waitForDownload(() -> {
            page.locator(DOWNLOAD_BUTTON).click();
        });

        String fileName = download.suggestedFilename();
        Path savedFile = Paths.get(DOWNLOAD_FOLDER, fileName);
        download.saveAs(savedFile);

        log.info("Downloaded file saved to: " + savedFile);
        return savedFile;
    }

    // Chooses a file from the computer in the "Choose File" input
    public void uploadFile(Path file) {
        log.info("Uploading file: " + file);
        page.locator(UPLOAD_INPUT).setInputFiles(file);
    }

    // After uploading, the page shows the file name, e.g. C:\fakepath\sample-upload.txt
    public void verifyUploadedFileName(String fileName) {
        assertThat(page.locator(UPLOADED_FILE_PATH)).containsText(fileName);
        log.info("Page shows uploaded file: " + fileName);
    }
}
