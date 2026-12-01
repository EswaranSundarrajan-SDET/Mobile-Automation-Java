package com.automation.utils;

import com.automation.models.CustomerRequest;
import java.util.UUID;

/** Supplies a distinct customer for each test run. */
public final class TestDataFactory {
    private TestDataFactory() {}

    public static CustomerRequest newCustomer() {
        String suffix = UUID.randomUUID().toString();
        return new CustomerRequest("Mobile QA " + suffix, "qa+" + suffix + "@example.test");
    }
}
