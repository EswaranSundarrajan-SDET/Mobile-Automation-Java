package com.automation.base;

import com.automation.utils.ConfigReader;
import com.automation.utils.NativeGestures;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Shares explicit waits, text input, and native taps across mobile pages. */
public abstract class BasePage {
    protected final WebDriverWait wait;
    private final NativeGestures gestures;

    protected BasePage(AppiumDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(Long.parseLong(ConfigReader.get("wait.seconds", "15"))));
        gestures = new NativeGestures(driver);
    }

    protected static By accessibilityId(String id) {
        return AppiumBy.accessibilityId(id);
    }

    protected void enter(By locator, String value) {
        WebElement field = wait.until(ExpectedConditions.elementToBeClickable(locator));
        field.clear();
        field.sendKeys(value);
    }

    protected void tap(By locator) {
        Rectangle bounds = wait.until(ExpectedConditions.elementToBeClickable(locator)).getRect();
        gestures.tap(new Point(bounds.x + bounds.width / 2, bounds.y + bounds.height / 2));
    }
}
