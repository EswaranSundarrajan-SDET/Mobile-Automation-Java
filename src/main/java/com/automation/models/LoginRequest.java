package com.automation.models;

/** Credentials sent to the sample authentication endpoint. */
public record LoginRequest(String username, String password) {
    @Override
    public String toString() {
        return "LoginRequest[credentials redacted]";
    }
}
