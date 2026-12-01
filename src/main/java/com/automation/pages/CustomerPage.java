package com.automation.pages;

import com.automation.base.BasePage;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Finds a customer by ID and waits for the result associated with that search. */
public final class CustomerPage extends BasePage {
    private final By search = accessibilityId("customer-search");
    private final By submit = accessibilityId("customer-search-submit");
    private final By email = accessibilityId("customer-email");

    public CustomerPage(AppiumDriver driver) {
        super(driver);
    }

    public void searchById(String id) {
        enter(search, id);
        tap(submit);
    }

    public String awaitEmail(String expected) {
        return wait.until(driver -> {
            var field = ExpectedConditions.visibilityOfElementLocated(email).apply(driver);
            if (field == null) {
                return null;
            }
            String actual = field.getText();
            return expected.equals(actual) ? actual : null;
        });
    }
}
