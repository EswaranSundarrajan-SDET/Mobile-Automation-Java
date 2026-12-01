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
import com.automation.utils.ConfigReader;
import com.automation.utils.TestDataFactory;
import java.net.URI;
import org.testng.annotations.Test;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

/** Proves that the native app can retrieve the same customer that the API created. */
public final class CustomerUiApiTest extends BaseTest {
    @Test(groups = "mobile")
    public void apiCreatedCustomerAppearsInTheApp() throws Exception {
        var credentials = new LoginRequest(ConfigReader.required("test.username"), ConfigReader.required("test.password"));
        var api = new ApiClient(URI.create(ConfigReader.required("api.base.url")));
        String token = new AuthApi(api).login(credentials);
        CustomerRequest input = TestDataFactory.newCustomer();
        CustomerResponse customer = new CustomerApi(api, token).create(input);
        assertFalse(customer.id() == null || customer.id().isBlank(), "The API must return a customer ID");
        assertEquals(customer.email(), input.email());

        new LoginPage(driver()).signIn(credentials);
        CustomerPage page = new CustomerPage(driver());
        page.searchById(customer.id());
        assertEquals(page.awaitEmail(input.email()), input.email());
    }
}
