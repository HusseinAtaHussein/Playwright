import com.jayway.jsonpath.JsonPath;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.HashMap;

public class API {
    String token;
    String EventID;
    @Test
    public void login(){
        HashMap<Object,Object> LoginPayload = new HashMap<>();
        LoginPayload.put("email","student@example.com");
        LoginPayload.put("password","secret123");
        Playwright pw = Playwright.create();
        APIRequestContext apiRequestContext = pw.request().newContext();
        APIResponse apiResponse =  apiRequestContext.post("https://api.eventhub.rahulshettyacademy.com/api/auth/login",
                RequestOptions.create().setData(LoginPayload));
        Assert.assertTrue(apiResponse.ok());
        token = JsonPath.read(apiResponse.text(),"token");
        System.out.println(token);
    }
    @Test (dependsOnMethods = "login")
    public void CreateEvent(){
        HashMap<Object,Object> EventPayload = new HashMap<>();
        EventPayload.put("title","Env2");
        EventPayload.put("description","");
        EventPayload.put("category","Concert");
        EventPayload.put("venue","We");
        EventPayload.put("city","Cairo");
        EventPayload.put("eventDate","2026-12-07T10:29:00.000Z");
        EventPayload.put("price","1500");
        EventPayload.put("totalSeats","500");
        Playwright pw = Playwright.create();
        APIRequestContext apiRequestContext = pw.request().newContext();
        APIResponse apiResponse =  apiRequestContext.post("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create().setHeader("Authorization","Bearer " + token).setData(EventPayload)
        );
        Assert.assertTrue(apiResponse.status() == 201);
        //System.out.println(apiResponse.text());
        EventID = JsonPath.read(apiResponse.text(),"$.data.id").toString();
    }
    @Test (dependsOnMethods = "CreateEvent")
    public void DeleteEvent(){
        Playwright pw = Playwright.create();
        APIRequestContext apiRequestContext = pw.request().newContext();
        APIResponse apiResponse =  apiRequestContext.delete("https://api.eventhub.rahulshettyacademy.com/api/events/" + EventID,
                RequestOptions.create().setHeader("Authorization","Bearer " + token)
        );
        Assert.assertTrue(apiResponse.ok());
    }
    @Test (dependsOnMethods = "login")
    public void GetEvents(){
        Playwright pw = Playwright.create();
        APIRequestContext apiRequestContext = pw.request().newContext();
        APIResponse apiResponse =  apiRequestContext.get("https://api.eventhub.rahulshettyacademy.com/api/events",
                RequestOptions.create().setHeader("Authorization","Bearer " + token)
                        .setQueryParam("page", "1").setQueryParam("limit","10")
        );
        Assert.assertTrue(apiResponse.ok());
    }
}
