package com.automation.utils;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import org.openqa.selenium.Point;
import org.openqa.selenium.remote.RemoteWebElement;

/** Invokes the installed Appium driver's native gestures using executeScript. */
public final class NativeGestures {
    public enum Direction { UP, DOWN, LEFT, RIGHT }

    private final AppiumDriver driver;
    private final boolean android;

    public NativeGestures(AppiumDriver driver) {
        if (!(driver instanceof AndroidDriver || driver instanceof IOSDriver)) {
            throw new IllegalArgumentException("Use an AndroidDriver or IOSDriver for native gestures");
        }
        this.driver = driver;
        android = driver instanceof AndroidDriver;
    }

    public void tap(Point point) {
        driver.executeScript(android ? "mobile: clickGesture" : "mobile: tap", Map.of("x", point.x, "y", point.y));
    }

    public void doubleTap(Point point) {
        driver.executeScript(android ? "mobile: doubleClickGesture" : "mobile: doubleTap",
                Map.of("x", point.x, "y", point.y));
    }

    /** Accepts millisecond precision and converts the hold to the platform's expected unit. */
    public void longPress(Point point, Duration hold) {
        long millis = hold.toMillis();
        if (millis < 1) {
            throw new IllegalArgumentException("Long press duration must be at least one millisecond");
        }
        if (android) {
            driver.executeScript("mobile: longClickGesture", Map.of("x", point.x, "y", point.y, "duration", millis));
        } else {
            driver.executeScript("mobile: touchAndHold", Map.of("x", point.x, "y", point.y, "duration", millis / 1000.0));
        }
    }

    public void swipe(RemoteWebElement area, Direction direction) {
        String value = direction.name().toLowerCase(Locale.ROOT);
        if (android) {
            driver.executeScript("mobile: swipeGesture", Map.of("elementId", area.getId(), "direction", value, "percent", 0.75));
        } else {
            driver.executeScript("mobile: swipe", Map.of("elementId", area.getId(), "direction", value));
        }
    }

    /** Scrolls the container toward the requested content direction. */
    public void scroll(RemoteWebElement area, Direction direction) {
        String value = direction.name().toLowerCase(Locale.ROOT);
        if (android) {
            driver.executeScript("mobile: scrollGesture", Map.of("elementId", area.getId(), "direction", value, "percent", 0.75));
        } else {
            driver.executeScript("mobile: scroll", Map.of("elementId", area.getId(), "direction", value));
        }
    }

    public void dragAndDrop(Point from, Point to) {
        if (android) {
            driver.executeScript("mobile: dragGesture", Map.of("startX", from.x, "startY", from.y, "endX", to.x, "endY", to.y));
        } else {
            driver.executeScript("mobile: dragFromToForDuration",
                    Map.of("fromX", from.x, "fromY", from.y, "toX", to.x, "toY", to.y, "duration", 0.7));
        }
    }

    public void pinch(RemoteWebElement area) {
        if (android) {
            driver.executeScript("mobile: pinchCloseGesture", Map.of("elementId", area.getId(), "percent", 0.5));
        } else {
            driver.executeScript("mobile: pinch", Map.of("elementId", area.getId(), "scale", 0.5, "velocity", -1.0));
        }
    }

    public void zoom(RemoteWebElement area) {
        if (android) {
            driver.executeScript("mobile: pinchOpenGesture", Map.of("elementId", area.getId(), "percent", 0.5));
        } else {
            driver.executeScript("mobile: pinch", Map.of("elementId", area.getId(), "scale", 2.0, "velocity", 1.0));
        }
    }
}
