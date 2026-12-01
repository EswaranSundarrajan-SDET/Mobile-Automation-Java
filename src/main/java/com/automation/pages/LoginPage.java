package com.automation.pages;

import com.automation.base.BasePage;
import com.automation.models.LoginRequest;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;

/** Signs in through the app's native login screen. */
public final class LoginPage extends BasePage {
    private final By username = accessibilityId("login-username");
    private final By password = accessibilityId("login-password");
    private final By submit = accessibilityId("login-submit");

    public LoginPage(AppiumDriver driver) {
        super(driver);
    }

    public void signIn(LoginRequest credentials) {
        enter(username, credentials.username());
        enter(password, credentials.password());
        tap(submit);
    }
}
