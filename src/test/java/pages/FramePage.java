package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.testng.annotations.Test;

public class FramePage extends BaseClass {

    public FramePage(Page page) {
        super(page);
    }

    public void frameValidation(){
        page.getByText("Alerts, Frame & Windows", new Page.GetByTextOptions().setExact(true)).click();
        page.getByText("Frames", new Page.GetByTextOptions().setExact(true)).click();

        Locator frame1 = page.locator("//iframe[@id='frame1']");
        frame1.isVisible();

    }

    @Test
    public void runner() throws InterruptedException {
        setUp();
        openUrl("https://demoqa.com/");
        frameValidation();
    }
}
