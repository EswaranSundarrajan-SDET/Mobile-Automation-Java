package com.automation.tests.api;

import com.automation.api.ApiClient;
import com.automation.api.AuthApi;
import com.automation.api.CustomerApi;
import com.automation.api.OrderApi;
import com.automation.models.CustomerRequest;
import com.automation.models.CustomerResponse;
import com.automation.tests.support.CustomerTestSite;
import com.automation.utils.TestDataFactory;
import java.io.IOException;
import java.util.List;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

/** Exercises the customer API over HTTP without starting a browser. */
public final class CustomerApiTest {
    @Test(groups = "api")
    public void createsAndReadsCustomerAndOrders() throws Exception {
        try (var site = new CustomerTestSite()) {
            var client = new ApiClient(site.apiUrl());
            String token = new AuthApi(client).login(CustomerTestSite.USER);
            var customers = new CustomerApi(client, token);
            CustomerRequest input = TestDataFactory.newCustomer();
            CustomerResponse created = customers.create(input);
            assertEquals(created, new CustomerResponse(CustomerTestSite.CUSTOMER_ID, input.name(), input.email()));
            assertEquals(customers.get(created.id()), created);
            assertEquals(new OrderApi(client, token).listIds(created.id()), List.of("order-8"));
        }
    }

    @Test(groups = "api")
    public void reportsRejectedBearerToken() throws Exception {
        try (var site = new CustomerTestSite()) {
            var customers = new CustomerApi(new ApiClient(site.apiUrl()), "expired-fixture-token");
            IOException failure = expectThrows(IOException.class, () -> customers.get(CustomerTestSite.CUSTOMER_ID));
            assertTrue(failure.getMessage().contains("HTTP 401"), failure.getMessage());
            assertFalse(failure.getMessage().contains("expired-fixture-token"));
        }
    }
}
