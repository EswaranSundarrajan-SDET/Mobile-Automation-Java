package com.automation.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/** Starts a fresh Chrome session for a web UI test. */
public final class DriverFactory {
    private DriverFactory() {}

    public static WebDriver create() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000");
        if (Boolean.parseBoolean(ConfigReader.get("web.headless", "true"))) {
            options.addArguments("--headless=new");
        }
        return new ChromeDriver(options);
    }
}
