package api;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Playwright;
import org.testng.annotations.BeforeClass;

import java.util.HashMap;

public class ApiBaseTest {

    protected Playwright playwright;
    protected APIRequestContext request;

    @BeforeClass
    public void setUpApi(){
        playwright = Playwright.create();

        HashMap<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("Accept", "application/json");

        APIRequest.NewContextOptions options = new APIRequest.NewContextOptions();
        options.setBaseURL("https://api.restful-api.dev");
        options.setExtraHTTPHeaders(headers);

        request = playwright.request().newContext(options);
    }

    @AfterClass
    public void tearDownApi() {
// Close everything when all tests in the class are finished
        if (request != null) {
            request.dispose();
        }
        if (playwright != null) {
            playwright.close();
        }
    }



}
