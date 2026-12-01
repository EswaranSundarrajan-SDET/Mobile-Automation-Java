package com.automation.api;

import java.io.IOException;
import java.util.List;

/** Lists the order IDs belonging to one customer. */
public final class OrderApi {
    private final ApiClient client;
    private final String token;

    public OrderApi(ApiClient client, String token) {
        this.client = client;
        this.token = token;
    }

    public List<String> listIds(String customerId) throws IOException, InterruptedException {
        String path = "customers/" + ApiClient.segment(customerId) + "/orders";
        return List.of(client.get(path, token, String[].class));
    }
}
