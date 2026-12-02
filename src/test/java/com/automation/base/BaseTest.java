package com.automation.base;

import com.automation.utils.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** Opens and closes a browser for each web UI test. API-only tests run independently. */
public abstract class BaseTest {
    private final ThreadLocal<WebDriver> sessions = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    public void openSession() {
        sessions.set(DriverFactory.create());
    }

    protected WebDriver driver() {
        return sessions.get();
    }

    @AfterMethod(alwaysRun = true)
    public void closeSession() {
        try {
            if (driver() != null) {
                driver().quit();
            }
        } finally {
            sessions.remove();
        }
    }
}
