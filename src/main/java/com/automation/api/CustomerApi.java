package com.automation.api;

import com.automation.models.CustomerRequest;
import com.automation.models.CustomerResponse;
import java.io.IOException;

/** Creates a customer and reads the customer back by ID. */
public final class CustomerApi {
    private final ApiClient client;
    private final String token;

    public CustomerApi(ApiClient client, String token) {
        this.client = client;
        this.token = token;
    }

    public CustomerResponse create(CustomerRequest customer) throws IOException, InterruptedException {
        return client.post("customers", customer, token, 201, CustomerResponse.class);
    }

    public CustomerResponse get(String customerId) throws IOException, InterruptedException {
        return client.get("customers/" + ApiClient.segment(customerId), token, CustomerResponse.class);
    }
}
