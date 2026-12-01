package com.automation.utils;

import java.util.Locale;

/** Reads a JVM property first and then the matching upper-case environment variable. */
public final class ConfigReader {
    private ConfigReader() {}

    public static String get(String key, String fallback) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(key.toUpperCase(Locale.ROOT).replace('.', '_'));
        }
        return value == null || value.isBlank() ? fallback : value;
    }

    public static String required(String key) {
        String value = get(key, null);
        if (value == null) {
            throw new IllegalArgumentException("Missing configuration for " + key);
        }
        return value;
    }
}
