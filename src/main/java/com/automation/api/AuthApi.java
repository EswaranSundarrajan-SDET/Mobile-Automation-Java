package com.automation.api;

import com.automation.models.LoginRequest;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;

/** Exchanges login credentials for a bearer token used by customer and order requests. */
public final class AuthApi {
    private final ApiClient client;

    public AuthApi(ApiClient client) {
        this.client = client;
    }

    public String login(LoginRequest credentials) throws IOException, InterruptedException {
        JsonNode body = client.post("auth/login", credentials, null, 200, JsonNode.class);
        JsonNode token = body.path("token");
        if (!token.isTextual() || token.textValue().isBlank()) {
            throw new IOException("Login response must contain a non-empty token");
        }
        return token.textValue();
    }
}
