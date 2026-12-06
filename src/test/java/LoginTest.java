import com.microsoft.playwright.*;
import com.microsoft.playwright.assertions.PageAssertions;
import com.microsoft.playwright.options.AriaRole;
import org.testng.annotations.*;

import java.nio.file.Paths;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LoginTest {
    private static final String LOGIN_URL =
            "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";
    private static final String DASHBOARD_URL =
            "https://opensource-demo.orangehrmlive.com/web/index.php/dashboard/index";

    @DataProvider(name = "browsers", parallel = true)
    public Object[][] browsers() {
        return new Object[][]{{"chrome"}, {"firefox"}};
    }

    @Test(dataProvider = "browsers")
    public void testLogin(String browserName) {
        System.out.println("Running " + browserName + " on " + Thread.currentThread().getName());

        Playwright pw = Playwright.create();
        Browser browser = switch (browserName) {
            case "chrome" -> pw.chromium().launch(
                    new BrowserType.LaunchOptions().setChannel("chrome").setHeadless(false));
            case "firefox" -> pw.firefox().launch(
                    new BrowserType.LaunchOptions().setHeadless(false));
            default -> throw new IllegalArgumentException("Unknown browser: " + browserName);
        };

        BrowserContext context = browser.newContext();

        // Start tracing for this context
        context.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true)
                .setSnapshots(true)
                .setSources(true));

        Page page = context.newPage();

        try {
            page.navigate(LOGIN_URL);
            assertThat(page).hasTitle("OrangeHRM");

            page.getByPlaceholder("Username").fill("Admin");
            page.getByPlaceholder("Password").fill("admin123");
            page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Login")).click();

            assertThat(page).hasURL(
                    DASHBOARD_URL,
                    new PageAssertions.HasURLOptions().setTimeout(10000));
        } finally {
            // Stop tracing and save the zip (one file per browser)
            context.tracing().stop(new Tracing.StopOptions()
                    .setPath(Paths.get("traces/trace-" + browserName + ".zip")));
            context.close();
            browser.close();
            pw.close();
        }
    }
}