package pages;

import com.microsoft.playwright.*;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.ArrayList;
import java.util.List;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class DemoQaHomePage extends BaseClass {
    public DemoQaHomePage(Page page) {
        super(page);
    }

    public void siteLogoVisibilityCheck(){

        Locator toolsQA = page.locator("//img[@src='/assets/Toolsqa-DZdwt2ul.jpg']");

        boolean toolsQaLogoIsThere = toolsQA.isVisible();

        Assert.assertTrue(toolsQaLogoIsThere, "The logo is not there");

        System.out.println("Visibility for ToolsQA is passed");

    }
    public void getAllTheLinks(){

        for (int i=0;i<8;i++) {
            List<String> lists = new ArrayList<>();

            Locator linksOnHomePage = page.locator("//a").nth(i);
            lists.add(linksOnHomePage.getAttribute("href"));
            System.out.println(lists);
//            lists = linksOnHomePage.nth(i).allInnerTexts();
//            System.out.println(lists);
//            linksOnHomePage.click();


        }

}
    public void clickOnBannerLink() throws InterruptedException {
        //working newly opened page with the help of waitForPopup()
        Locator banner = page.locator("//*[@id=\"root\"]/div/div/div[1]/a");
        Page page2 = page.waitForPopup(() ->{
            banner.click();
        });

        page2.waitForLoadState();// it waits for page2 load successfully
        Locator gentleManImage = page2.locator("//img[@src='/static/images/svgs/certified.svg']");
        gentleManImage.isVisible();

        //=======================End of the function =======
        // Print new page information
        System.out.println("New Page URL: " + page2.url());
        System.out.println("New Page Title: " + page2.title());

        Locator textOnThePage = page2.locator("//*[@class='enroll__why--trainer']");
//        assertThat(textOnThePage).hasText("aa");
        Assert.assertTrue(textOnThePage.isVisible(),
                "Trainer element is not visible on the new page");
    }
    public void checkLinks() {
        Locator links = page.getByText("Elements");
        links.click();

        //Capture all the links
        for (int i = 0; i < 8; i++) {
            Locator homePageLinks = page.locator("//a").nth(0);
            homePageLinks.isVisible();
            homePageLinks.isHidden();
            System.out.println(homePageLinks);
        }
    }}

////        @Test
////    public void runner() throws InterruptedException {
//        setUp();
//        openUrl("https://demoqa.com/");
//
//        siteLogoVisibilityCheck();
////        getAllTheLinks();
//        clickOnBannerLink();
//
//        checkLinks();
//
//        }
//}
