package com.automation.utils;

import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import java.util.List;
import org.openqa.selenium.Point;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

/** Builds W3C touch sequences. All points use the native viewport coordinate system. */
public final class TouchGestures {
    private static final Duration MOVE_TIME = Duration.ofMillis(400);
    private static final int CONTACT = PointerInput.MouseButton.LEFT.asArg();
    private final AppiumDriver driver;

    public TouchGestures(AppiumDriver driver) {
        this.driver = driver;
    }

    public void tap(Point point) {
        driver.perform(List.of(stroke("finger", point, point, Duration.ZERO)));
    }

    public void doubleTap(Point point) {
        PointerInput finger = finger("finger");
        Sequence actions = new Sequence(finger, 0);
        actions.addAction(move(finger, point, Duration.ZERO));
        actions.addAction(finger.createPointerDown(CONTACT));
        actions.addAction(finger.createPointerUp(CONTACT));
        actions.addAction(new Pause(finger, Duration.ofMillis(80)));
        actions.addAction(finger.createPointerDown(CONTACT));
        actions.addAction(finger.createPointerUp(CONTACT));
        driver.perform(List.of(actions));
    }

    public void longPress(Point point, Duration hold) {
        if (hold.isZero() || hold.isNegative()) {
            throw new IllegalArgumentException("Long press duration must be positive");
        }
        driver.perform(List.of(stroke("finger", point, point, hold)));
    }

    public void swipe(Point from, Point to) {
        driver.perform(List.of(stroke("finger", from, to, Duration.ZERO)));
    }

    /** Holds the item before moving to the drop point. */
    public void dragAndDrop(Point from, Point to) {
        driver.perform(List.of(stroke("finger", from, to, Duration.ofMillis(700))));
    }

    /** Moves two fingers simultaneously. Use closer end points to pinch or wider ones to zoom. */
    public void pinchOrZoom(Point firstStart, Point firstEnd, Point secondStart, Point secondEnd) {
        driver.perform(List.of(stroke("first", firstStart, firstEnd, Duration.ZERO),
                stroke("second", secondStart, secondEnd, Duration.ZERO)));
    }

    private static Sequence stroke(String name, Point from, Point to, Duration hold) {
        PointerInput finger = finger(name);
        Sequence actions = new Sequence(finger, 0);
        actions.addAction(move(finger, from, Duration.ZERO));
        actions.addAction(finger.createPointerDown(CONTACT));
        if (!hold.isZero()) {
            actions.addAction(new Pause(finger, hold));
        }
        if (!from.equals(to)) {
            actions.addAction(move(finger, to, MOVE_TIME));
        }
        actions.addAction(finger.createPointerUp(CONTACT));
        return actions;
    }

    private static PointerInput finger(String name) {
        return new PointerInput(PointerInput.Kind.TOUCH, name);
    }

    private static org.openqa.selenium.interactions.Interaction move(PointerInput finger, Point point, Duration time) {
        return finger.createPointerMove(time, PointerInput.Origin.viewport(), point.x, point.y);
    }
}
