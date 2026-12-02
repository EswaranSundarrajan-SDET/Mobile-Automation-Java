package com.automation.tests.ui;

import com.automation.base.BaseTest;
import com.automation.models.LoginRequest;
import com.automation.pages.LoginPage;
import com.automation.tests.support.CustomerTestSite;
import org.testng.annotations.Test;
import static org.testng.Assert.assertEquals;

/** Checks that the web login form displays an error for rejected credentials. */
public final class LoginTest extends BaseTest {
    @Test(groups = "ui")
    public void rejectedCredentialsDisplayAnError() throws Exception {
        try (var site = new CustomerTestSite()) {
            var login = new LoginPage(driver());
            login.open(site.loginUrl());
            login.signIn(new LoginRequest(CustomerTestSite.USER.username(), "incorrect-fixture-password"));
            assertEquals(login.errorMessage(), "Invalid credentials");
        }
    }
}
