package com.automation.base;

import com.automation.utils.DriverFactory;
import io.appium.java_client.AppiumDriver;
import java.net.MalformedURLException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** Owns the Appium session for each mobile test method. API tests run independently. */
public abstract class BaseTest {
    private final ThreadLocal<AppiumDriver> sessions = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    public void openSession() throws MalformedURLException {
        sessions.set(DriverFactory.create());
    }

    protected AppiumDriver driver() {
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
