package com.automation.pages;

import com.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Searches for a customer by ID and reads the email shown in the result. */
public final class CustomerPage extends BasePage {
    private final By search = By.id("customer-search");
    private final By submit = By.id("customer-search-submit");
    private final By email = By.id("customer-email");

    public CustomerPage(WebDriver driver) {
        super(driver);
    }

    public void searchById(String id) {
        enter(search, id);
        click(submit);
    }

    public String resultEmail() {
        return visibleText(email);
    }
}
