import com.microsoft.playwright.*;
import com.microsoft.playwright.options.AriaRole;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import javax.management.relation.Role;

public class Navigation {
    BrowserContext context;
    Browser browser;
    Playwright pw;
    @DataProvider(name = "browsers", parallel = true)
    public Object[][] browsers() {
        return new Object[][]{{"chrome"}};
    }
    @Test(dataProvider = "browsers")
    public void ChildWindowHandle(String browserName)
    {
        pw = Playwright.create();
        browser = pw.chromium().launch(new BrowserType.LaunchOptions().setChannel("chrome").setHeadless(false));
        context = browser.newContext();
        Page page = context.newPage();
        page.navigate("https://rahulshettyacademy.com/loginpagePractise/");
        Locator locator = page.locator(".blinkingText");
        page.onDialog(dialog -> dialog.accept()); // Accpts any JS Alert
        //locator.first().click(); // New tab opened how to handle it?
        Page NewTab = context.waitForPage(()-> locator.first().click());
        String childText = NewTab.locator(".red").textContent();
        String emailID = childText.split("at ")[1].split(" ")[0];
        System.out.println(emailID);
        page.locator("#username").fill(emailID);
        page.getByRole(AriaRole.RADIO,new Page.GetByRoleOptions().setName("User")).click();
        Assert.assertTrue(page.getByRole(AriaRole.RADIO,new Page.GetByRoleOptions().setName("User")).isChecked());
        page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("okay")).click();//handle Alert
        page.getByRole(AriaRole.COMBOBOX).selectOption("Teacher");
        page.getByRole(AriaRole.CHECKBOX,new Page.GetByRoleOptions().setName("I Agree to the terms and conditions")).click();

        page.waitForTimeout(3000);
    }
    @AfterMethod
    public void tearDown(){
        context.close();
        browser.close();
        pw.close();
    }
}
