package com.automation.pages;

import com.automation.base.BasePage;
import com.automation.models.LoginRequest;
import java.net.URI;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Opens the login URL and submits credentials through the browser. */
public final class LoginPage extends BasePage {
    private final By username = By.id("login-username");
    private final By password = By.id("login-password");
    private final By submit = By.id("login-submit");
    private final By error = By.id("login-error");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void open(URI loginUrl) {
        driver.get(loginUrl.toString());
    }

    public void signIn(LoginRequest credentials) {
        enter(username, credentials.username());
        enter(password, credentials.password());
        click(submit);
    }

    public String errorMessage() {
        return visibleText(error);
    }
}
