package pages;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.MouseButton;
import org.testng.Assert;

import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/*
 * ElementPage: encapsulation with private String locators
 *
 * private      -> only THIS class can see the locator. Tests cannot use or change it.
 * static final -> it is a constant. Its value can never change.
 *
 * Checks use Playwright's assertThat(...).
 * assertThat WAITS and retries until the condition is true (up to the timeout in config.properties).
 * So we never need Thread.sleep(), and tests don't fail just because the page was a bit slow.
 */
public class ElementPage extends BaseClass {

    // =====================================================================
    // 1. LOCATORS (private: hidden from every other class)
    // =====================================================================

    // Elements card + left menu
    private static final String ELEMENTS_TEXT = "Elements";
    private static final String MENU_ITEMS = "//ul[@class='menu-list']/li";

    // Position of each item in the left menu (0 = first item)
    private static final int TEXT_BOX_MENU = 0;
    private static final int CHECK_BOX_MENU = 1;
    private static final int RADIO_BUTTON_MENU = 2;
    private static final int WEB_TABLES_MENU = 3;
    private static final int BUTTONS_MENU = 4;
    private static final int BROKEN_LINKS_MENU = 6;

    // Text Box page
    private static final String FULL_NAME_PLACEHOLDER = "Full Name";
    private static final String EMAIL_PLACEHOLDER = "name@example.com";
    private static final String CURRENT_ADDRESS_PLACEHOLDER = "Current Address";
    private static final String EMAIL_INPUT = "#userEmail";
    private static final String PERMANENT_ADDRESS = "#permanentAddress";
    private static final String SUBMIT_BUTTON = "#submit";
    private static final String OUTPUT_BOX = "#output";          // box that shows what we submitted
    private static final String OUTPUT_NAME = "#output #name";   // "Name:..." line inside that box
    private static final String EMAIL_ERROR_CLASS = "field-error";

    // Check Box page
    private static final String CHECKBOX = "[role=checkbox]";
    private static final String SELECTED_TEXT = "You have selected :";
    private static final String HOME_TEXT = "home";
    private static final String DESKTOP_TEXT = "desktop";

    // Radio Button page
    private static final String YES_RADIO = "#yesRadio";
    private static final String IMPRESSIVE_RADIO = "#impressiveRadio";
    private static final String YES_LABEL = "Yes";
    private static final String IMPRESSIVE_LABEL = "Impressive";
    private static final String RADIO_RESULT = "//span[@class='text-success']";

    // Buttons page
    private static final String PRIMARY_BUTTONS = "//button[@class='btn btn-primary']";
    private static final String DOUBLE_CLICK_MESSAGE = "You have done a double click";
    private static final String RIGHT_CLICK_MESSAGE = "You have done a right click";
    private static final String DYNAMIC_CLICK_MESSAGE = "You have done a dynamic click";

    // Web Tables page
    private static final String[] TABLE_HEADERS = {
            "First Name", "Last Name", "Age", "Email", "Salary", "Department", "Action"
    };
    private static final String ADD_RECORD_BUTTON = "#addNewRecordButton";
    private static final String FIRST_NAME_INPUT = "#firstName";

    // Links pages
    private static final String HOME_LINK = "#simpleLink";
    private static final String VALID_LINK_TEXT = "Click Here for Valid Link";
    private static final String BROKEN_LINK_TEXT = "Click Here for Broken Link";

    public ElementPage(Page page) {
        super(page);
    }

    // =====================================================================
    // 2. PRIVATE helper methods (only used inside this class)
    // =====================================================================

    private void openElementsSection() {
        log.info("Opening the Elements section");
        page.getByText(ELEMENTS_TEXT).click();
    }

    private void openMenu(int position) {
        log.info("Opening menu item number {}", position);
        page.locator(MENU_ITEMS).nth(position).click();
    }

    private void fillByPlaceholder(String placeholder, String value) {
        log.info("Typing '" + value + "' into " + placeholder);
        page.getByPlaceholder(placeholder).fill(value);
    }

    // A table cell with the given text, e.g. //td[text()='John']
    private Locator tableCell(String text) {
        return page.locator("//td[text()='" + text + "']");
    }

    // =====================================================================
    // 3. PUBLIC page actions (the tests call these)
    // =====================================================================

    /*
     * Fills and submits the Text Box form.
     * The 4 values come from the TEST (from a TestNG DataProvider),
     * so the same method can be used with many different inputs.
     */
    public void textBoxFunction(String fullName, String email,
                                String currentAddress, String permanentAddress) {
        openElementsSection();

        // Check that we are on the right page (waits until the title matches)
        assertThat(page).hasTitle("demosite");

        // Fill the text box form with the data we received
        openMenu(TEXT_BOX_MENU);
        fillByPlaceholder(FULL_NAME_PLACEHOLDER, fullName);
        fillByPlaceholder(EMAIL_PLACEHOLDER, email);
        fillByPlaceholder(CURRENT_ADDRESS_PLACEHOLDER, currentAddress);
        page.locator(PERMANENT_ADDRESS).fill(permanentAddress);

        Locator submitButton = page.locator(SUBMIT_BUTTON);
        assertThat(submitButton).isVisible();
        submitButton.click();
    }

    /*
     * POSITIVE check: after a valid submit, the output box shows what we typed.
     * Empty fields are not shown by demoqa, so we only check the fields we filled.
     */
    public void verifySubmittedData(String fullName, String email,
                                    String currentAddress, String permanentAddress) {
        Locator output = page.locator(OUTPUT_BOX);

        String[] values = {fullName, email, currentAddress, permanentAddress};
        for (String value : values) {
            if (!value.isEmpty()) {
                assertThat(output).containsText(value);
            }
        }
        log.info("Output box shows the submitted data");
    }

    /*
     * NEGATIVE check: with an invalid email, demoqa marks the email field red
     * (CSS class "field-error") and does NOT show the output box.
     */
    public void verifyEmailIsRejected() {
        assertThat(page.locator(EMAIL_INPUT)).hasClass(Pattern.compile(EMAIL_ERROR_CLASS));
        assertThat(page.locator(OUTPUT_NAME)).isHidden();
        log.info("Invalid email was rejected");
    }

    public void checkBoxTest() {
        openElementsSection();
        openMenu(CHECK_BOX_MENU);

        Locator checkBox = page.locator(CHECKBOX);

        // The checkbox is not checked at first
        assertThat(checkBox).not().isChecked();

        // The checkbox is checked after clicking
        log.info("Clicking the Home checkbox");
        checkBox.click();
        assertThat(checkBox).isChecked();

        // The result text is shown
        assertThat(page.getByText(SELECTED_TEXT)).isVisible();
        assertThat(page.getByText(HOME_TEXT, new Page.GetByTextOptions().setExact(true))).isVisible();
        assertThat(page.getByText(DESKTOP_TEXT, new Page.GetByTextOptions().setExact(true))).isVisible();
    }

    public void radioButtonTest() {
        openElementsSection();
        openMenu(RADIO_BUTTON_MENU);

        Locator yesRadio = page.locator(YES_RADIO);
        Locator impressiveRadio = page.locator(IMPRESSIVE_RADIO);

        assertThat(yesRadio).not().isChecked();
        yesRadio.click();
        assertThat(yesRadio).isChecked();

        assertThat(impressiveRadio).not().isChecked();
        impressiveRadio.click();
        assertThat(impressiveRadio).isChecked();
    }

    public void buttonsTest() {
        openElementsSection();
        openMenu(BUTTONS_MENU);

        Locator buttons = page.locator(PRIMARY_BUTTONS);

        // 1st button: double click
        buttons.nth(0).dblclick();
        assertThat(page.getByText(DOUBLE_CLICK_MESSAGE)).isVisible();

        // 2nd button: right click
        buttons.nth(1).click(new Locator.ClickOptions().setButton(MouseButton.RIGHT));
        assertThat(page.getByText(RIGHT_CLICK_MESSAGE)).isVisible();

        // 3rd button: normal click
        buttons.nth(2).click();
        assertThat(page.getByText(DYNAMIC_CLICK_MESSAGE)).isVisible();
    }

    public void clickOnRadioButton() {
        openElementsSection();
        openMenu(RADIO_BUTTON_MENU);

        Locator yesButton = page.getByLabel(YES_LABEL);
        yesButton.click();
        assertThat(yesButton).isChecked();
        assertThat(page.locator(RADIO_RESULT)).hasText(YES_LABEL);

        Locator impressiveButton = page.getByLabel(IMPRESSIVE_LABEL);
        impressiveButton.click();
        assertThat(impressiveButton).isChecked();
        assertThat(page.locator(RADIO_RESULT)).hasText(IMPRESSIVE_LABEL);
    }

    public void webTableTest() {
        openElementsSection();
        openMenu(WEB_TABLES_MENU);

        // Check every column header with one loop
        for (String header : TABLE_HEADERS) {
            log.info("Checking column: " + header);
            Locator columnHeader = page.getByRole(AriaRole.COLUMNHEADER,
                    new Page.GetByRoleOptions().setName(header).setExact(true));
            assertThat(columnHeader).isVisible();
        }
    }

    public void addARecord() {
        page.locator(ADD_RECORD_BUTTON).click();
        page.locator(FIRST_NAME_INPUT).fill("John");
        // Student will complete that
    }

    // The record is added to the table
    public void validateNewRecord() {
        assertThat(tableCell("John")).isVisible();
        assertThat(tableCell("Dow")).isVisible();
    }

    public void validateLinks() {
        Locator homeLink = page.locator(HOME_LINK);
        log.info("The way link text looks: " + homeLink.textContent());

        Page page2 = page.waitForPopup(() -> {
            homeLink.click();
        });

        // The new tab must open the demoqa home page
        assertThat(page2).hasURL(Pattern.compile("demoqa\\.com"));
    }

    /*
     * A link is "broken" when its address answers with an error code (4xx or 5xx).
     * Instead of clicking, we send a request to the link's address and check the status code.
     * (Clicking would not work here anyway: BaseClass.blockAds() blocks every site except demoqa.)
     */
    public void validateValidAndBrokenLinks() {
        openElementsSection();
        openMenu(BROKEN_LINKS_MENU);

        // Valid link -> should answer 200 OK
        String validUrl = page.getByText(VALID_LINK_TEXT).getAttribute("href");
        APIResponse validResponse = page.request().get(validUrl);
        log.info("Valid link " + validUrl + " -> status " + validResponse.status());
        Assert.assertEquals(validResponse.status(), 200, "Valid link should answer 200");

        // Broken link -> should answer with an error status (here: 500)
        String brokenUrl = page.getByText(BROKEN_LINK_TEXT).getAttribute("href");
        APIResponse brokenResponse = page.request().get(brokenUrl);
        log.info("Broken link " + brokenUrl + " -> status " + brokenResponse.status());
        Assert.assertTrue(brokenResponse.status() >= 400, "Broken link should answer with an error status");
    }
}
