package com.automation.tests.integration;

import com.automation.api.ApiClient;
import com.automation.api.AuthApi;
import com.automation.api.CustomerApi;
import com.automation.base.BaseTest;
import com.automation.models.CustomerRequest;
import com.automation.models.CustomerResponse;
import com.automation.models.LoginRequest;
import com.automation.pages.CustomerPage;
import com.automation.pages.LoginPage;
import com.automation.tests.support.CustomerTestSite;
import com.automation.utils.ConfigReader;
import com.automation.utils.TestDataFactory;
import java.net.URI;
import org.testng.annotations.Test;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

/** Verifies that a customer created through the API is visible in the web application. */
public final class CustomerUiApiTest extends BaseTest {
    @Test(groups = "ui")
    public void apiCreatedCustomerAppearsInBrowser() throws Exception {
        try (var site = new CustomerTestSite()) {
            verifyCustomer(site.loginUrl(), site.apiUrl(), CustomerTestSite.USER);
        }
    }

    @Test(groups = "live")
    public void apiCreatedCustomerAppearsInConfiguredWebsite() throws Exception {
        verifyCustomer(URI.create(ConfigReader.required("web.login.url")), URI.create(ConfigReader.required("api.base.url")),
                new LoginRequest(ConfigReader.required("test.username"), ConfigReader.required("test.password")));
    }

    private void verifyCustomer(URI loginUrl, URI apiUrl, LoginRequest credentials) throws Exception {
        var api = new ApiClient(apiUrl);
        String token = new AuthApi(api).login(credentials);
        CustomerRequest input = TestDataFactory.newCustomer();
        CustomerResponse customer = new CustomerApi(api, token).create(input);
        assertFalse(customer.id() == null || customer.id().isBlank(), "The API must return a customer ID");
        assertEquals(customer.email(), input.email());

        var login = new LoginPage(driver());
        login.open(loginUrl);
        login.signIn(credentials);
        var page = new CustomerPage(driver());
        page.searchById(customer.id());
        assertEquals(page.resultEmail(), input.email());
    }
}
