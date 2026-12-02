package com.automation.tests.support;

import com.automation.models.CustomerResponse;
import com.automation.models.LoginRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import static com.automation.tests.support.LocalJsonServer.read;
import static com.automation.tests.support.LocalJsonServer.reply;

/** Serves the test login page and its customer API on a private loopback port for one test. */
public final class CustomerTestSite implements AutoCloseable {
    public static final LoginRequest USER = new LoginRequest("fixture-user", "fixture-password");
    public static final String CUSTOMER_ID = "customer 17";
    private static final String TOKEN = "local-fixture-token";
    private final LocalJsonServer server;
    private CustomerResponse saved;

    public CustomerTestSite() throws IOException {
        server = new LocalJsonServer(this::handle);
    }

    public URI loginUrl() {
        return server.url();
    }

    public URI apiUrl() {
        return server.url().resolve("api");
    }

    private void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getRawPath();
        String method = exchange.getRequestMethod();
        if (method.equals("GET") && path.equals("/")) {
            try (var page = Objects.requireNonNull(getClass().getResourceAsStream("/customer.html"))) {
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
                exchange.sendResponseHeaders(200, 0);
                page.transferTo(exchange.getResponseBody());
            }
        } else if (method.equals("POST") && path.equals("/api/auth/login")) {
            JsonNode login = read(exchange);
            if (USER.username().equals(login.path("username").asText())
                    && USER.password().equals(login.path("password").asText())) {
                reply(exchange, 200, Map.of("token", TOKEN));
            } else {
                reply(exchange, 401, Map.of());
            }
        } else if (!("Bearer " + TOKEN).equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
            reply(exchange, 401, Map.of());
        } else if (method.equals("POST") && path.equals("/api/customers")) {
            JsonNode customer = read(exchange);
            saved = new CustomerResponse(CUSTOMER_ID, customer.path("name").asText(), customer.path("email").asText());
            reply(exchange, 201, saved);
        } else if (method.equals("GET") && path.equals("/api/customers/customer%2017") && saved != null) {
            reply(exchange, 200, saved);
        } else if (method.equals("GET") && path.equals("/api/customers/customer%2017/orders")) {
            reply(exchange, 200, List.of("order-8"));
        } else {
            reply(exchange, 404, Map.of());
        }
    }

    @Override
    public void close() {
        server.close();
    }
}
