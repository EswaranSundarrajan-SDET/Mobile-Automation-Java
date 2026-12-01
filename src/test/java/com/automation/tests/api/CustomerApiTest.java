package com.automation.tests.api;

import com.automation.api.ApiClient;
import com.automation.api.AuthApi;
import com.automation.api.CustomerApi;
import com.automation.api.OrderApi;
import com.automation.models.CustomerRequest;
import com.automation.models.CustomerResponse;
import com.automation.models.LoginRequest;
import com.automation.tests.support.LocalJsonServer;
import com.automation.utils.TestDataFactory;
import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.testng.annotations.Test;
import static com.automation.tests.support.LocalJsonServer.read;
import static com.automation.tests.support.LocalJsonServer.reply;
import static org.testng.Assert.*;

/** Exercises real HTTP requests against the sample customer contract on localhost. */
public final class CustomerApiTest {
    private static final String ID = "customer 17";
    private static final String TOKEN = "local-fixture-token";
    private final AtomicReference<CustomerResponse> saved = new AtomicReference<>();

    @Test(groups = "contract")
    public void createsAndReadsCustomerAndOrders() throws Exception {
        try (var server = new LocalJsonServer(this::handle)) {
            var client = new ApiClient(server.url().resolve("api"));
            String token = new AuthApi(client).login(new LoginRequest("fixture-user", "fixture-password"));
            var customers = new CustomerApi(client, token);
            CustomerRequest input = TestDataFactory.newCustomer();
            CustomerResponse created = customers.create(input);
            assertEquals(created, new CustomerResponse(ID, input.name(), input.email()));
            assertEquals(customers.get(created.id()), created);
            assertEquals(new OrderApi(client, token).listIds(created.id()), List.of("order-8"));
        }
    }

    @Test(groups = "contract")
    public void reportsRejectedBearerToken() throws Exception {
        try (var server = new LocalJsonServer(this::handle)) {
            var customers = new CustomerApi(new ApiClient(server.url().resolve("api")), "expired-fixture-token");
            IOException failure = expectThrows(IOException.class, () -> customers.get(ID));
            assertTrue(failure.getMessage().contains("HTTP 401"), failure.getMessage());
            assertFalse(failure.getMessage().contains("expired-fixture-token"));
        }
    }

    private void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getRawPath();
        String method = exchange.getRequestMethod();
        if (method.equals("POST") && path.equals("/api/auth/login")) {
            JsonNode login = read(exchange);
            if ("fixture-user".equals(login.path("username").asText())
                    && "fixture-password".equals(login.path("password").asText())) {
                reply(exchange, 200, Map.of("token", TOKEN));
            } else {
                reply(exchange, 401, Map.of());
            }
        } else if (!("Bearer " + TOKEN).equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
            reply(exchange, 401, Map.of());
        } else if (method.equals("POST") && path.equals("/api/customers")) {
            JsonNode customer = read(exchange);
            saved.set(new CustomerResponse(ID, customer.path("name").asText(), customer.path("email").asText()));
            reply(exchange, 201, saved.get());
        } else if (method.equals("GET") && path.equals("/api/customers/customer%2017") && saved.get() != null) {
            reply(exchange, 200, saved.get());
        } else if (method.equals("GET") && path.equals("/api/customers/customer%2017/orders")) {
            reply(exchange, 200, List.of("order-8"));
        } else {
            reply(exchange, 404, Map.of());
        }
    }
}
