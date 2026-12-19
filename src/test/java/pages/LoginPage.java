package pages;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.Test;


public class LoginPage extends BaseClass {

    public LoginPage(Page page) {
        super(page);
    }

    public void createAnAcc(){
        openUrl("https://www.bestbuy.com/");

        Locator signIn_button = page.locator("//span[@class='v-p-right-xxs line-clamp font-500 text-3 leading-3 text-brand-tech-white']");
        signIn_button.click();

        Locator createAcc_button = page.getByText("Create Account").nth(0);
        createAcc_button.click();

        String titleFor_createAccPage = page.title();
        System.out.println("Title of the page: " + titleFor_createAccPage);
        Assert.assertEquals(titleFor_createAccPage, "Best Buy: Create an Account");

        fillTheForm();

        //Clicking on the Create an acc button so that it submits the form
        //Xpath: //TagName[@element='value']
       page.locator("//button[@data-track='Create Account']").click();

    }

    public void helperFunction_sendData(String locatorValue, String fieldData){
        page.locator(locatorValue).fill(fieldData);
    }

    public void fillTheForm(){

//Optimized code
        helperFunction_sendData("#firstName","John");
        helperFunction_sendData("#lastName","Doe");
        helperFunction_sendData("#email","abc@example.com");

//Redundant code
        Locator passwordField= page.locator("//input[@id='fld-p1']");
        passwordField.fill("Abc123");

        Locator passwordConfirm = page.locator("//input[@id='reenterPassword']");
        passwordConfirm.fill("Abc123");

        Locator mobileNum = page.locator("//input[@id='phone']");
        mobileNum.fill("2126012122");

        boolean bol = page.getByText("Sorry, something went wrong. Please try again.").isVisible();
        Assert.assertTrue(bol);

        //
        page.getByRole(AriaRole.BUTTON).click();

    Assert.assertFalse(page.locator("//input[@type='checkbox']").isChecked());

    Assert.assertTrue(page.locator("#cia-remember-me").isChecked());



    }

    public void dropDowns(){
//        xpath axes
        Locator shopDropDown = page.locator("//div[@data-testid='menu-container']/child::div/child::button").nth(0);
        Locator dealsDropDown = page.locator("//div[@data-testid='menu-container']/child::div/child::button").nth(1);
        Locator supportAndServiceDropDown = page.locator("//div[@data-testid='menu-container']/child::div/child::button").nth(2);
        Locator discoverDropDown = page.locator("//div[@data-testid='menu-container']/child::div/child::button").nth(3);
        page.waitForLoadState();
        shopDropDown.click();
//        dealsDropDown.click();
//
//       String text1 =  page.locator("abbb").textContent();
//        System.out.println(text1);

//        /html/body/div[8]/div/div[2]/div[2]/header/div[3]/div/div[4]/div/div/div/button/div/span[2]  --absolute xpath

        for (int i=1; i<=18; i++) {
            String text = page.locator(
                    "(//div[@class='menu-button-content w-full flex justify-between align-items-center'])[" + i + "]/child::span").textContent();

            System.out.println(i + " String is : " + text);
        }

        //------
        for (int i = 1; i <= 18; i++) {
            String text = page.locator(
                    "(//div[@class='menu-button-content w-full flex justify-between align-items-center'])[" +
                            i + "]/child::span").textContent();

            System.out.println(i + " String: " + text);

            //Any questions on string Manipulation?
        }




    }
    //Explain later
//    null is the state doesn't exist
    // null != Exist
    //browser != null : the browser state exist
    //browser == null : the browser state deesn't exist


    public void tearDown() {
        if (page != null) page.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @Test
    public void executeYourCode() throws InterruptedException {
        setUp();
        openUrl("https://www.bestbuy.com/");
        dropDowns();
        tearDown();
//        createAnAcc();
    }
}
