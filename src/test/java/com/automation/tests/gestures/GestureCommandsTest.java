package com.automation.tests.gestures;

import com.automation.tests.support.LocalJsonServer;
import com.automation.utils.NativeGestures;
import com.automation.utils.TouchGestures;
import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import java.io.IOException;
import java.net.URL;
import java.time.Duration;
import java.util.Collections;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.openqa.selenium.Point;
import org.openqa.selenium.remote.RemoteWebElement;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import static com.automation.tests.support.LocalJsonServer.read;
import static com.automation.tests.support.LocalJsonServer.reply;
import static org.testng.Assert.*;

/** Inspects the JSON the real Java drivers send to a recording WebDriver endpoint. */
public final class GestureCommandsTest {
    @DataProvider
    public Object[][] platforms() {
        return new Object[][] {{"Android"}, {"iOS"}};
    }

    @Test(groups = "contract", dataProvider = "platforms")
    public void sendsPlatformCommandsAndTouchActions(String platform) throws Exception {
        Queue<JsonNode> scripts = new ConcurrentLinkedQueue<>();
        Queue<JsonNode> actions = new ConcurrentLinkedQueue<>();
        try (var server = new LocalJsonServer(exchange -> record(exchange, platform, scripts, actions))) {
            URL url = server.url().toURL();
            boolean android = platform.equals("Android");
            AppiumDriver driver = android ? new AndroidDriver(url, new UiAutomator2Options())
                    : new IOSDriver(url, new XCUITestOptions());
            try {
                Point start = new Point(50, 120);
                Point end = new Point(50, 40);
                var nativeGestures = new NativeGestures(driver);
                var area = new RemoteWebElement();
                area.setId("panel");
                nativeGestures.tap(start);
                assertEquals(command(scripts, android ? "clickGesture" : "tap").get("y").intValue(), 120);
                nativeGestures.doubleTap(start);
                assertEquals(command(scripts, android ? "doubleClickGesture" : "doubleTap").get("x").intValue(), 50);
                nativeGestures.longPress(start, Duration.ofMillis(1500));
                JsonNode hold = command(scripts, android ? "longClickGesture" : "touchAndHold");
                assertEquals(hold.get("duration").doubleValue(), android ? 1500.0 : 1.5);
                nativeGestures.swipe(area, NativeGestures.Direction.UP);
                JsonNode swipe = command(scripts, android ? "swipeGesture" : "swipe");
                assertEquals(swipe.get("direction").textValue(), "up");
                assertEquals(swipe.get("elementId").textValue(), "panel");
                assertEquals(swipe.has("percent"), android);
                nativeGestures.scroll(area, NativeGestures.Direction.DOWN);
                assertEquals(command(scripts, android ? "scrollGesture" : "scroll").get("direction").textValue(), "down");
                nativeGestures.dragAndDrop(start, end);
                JsonNode drag = command(scripts, android ? "dragGesture" : "dragFromToForDuration");
                assertEquals(drag.get(android ? "endY" : "toY").intValue(), 40);
                nativeGestures.pinch(area);
                assertEquals(command(scripts, android ? "pinchCloseGesture" : "pinch").get("elementId").textValue(), "panel");
                nativeGestures.zoom(area);
                assertEquals(command(scripts, android ? "pinchOpenGesture" : "pinch").get("elementId").textValue(), "panel");

                var touch = new TouchGestures(driver);
                touch.tap(start);
                assertEquals(actions.remove().at("/actions/0/actions/2/type").textValue(), "pointerUp");
                touch.doubleTap(start);
                assertEquals(actions.remove().at("/actions/0/actions/5/type").textValue(), "pointerUp");
                touch.longPress(start, Duration.ofSeconds(1));
                assertEquals(actions.remove().at("/actions/0/actions/2/duration").intValue(), 1000);
                touch.swipe(start, end);
                JsonNode finger = actions.remove().at("/actions/0");
                assertEquals(finger.at("/parameters/pointerType").textValue(), "touch");
                assertEquals(finger.at("/actions/2/y").intValue(), 40);
                touch.dragAndDrop(start, end);
                assertEquals(actions.remove().at("/actions/0/actions/2/type").textValue(), "pause");
                touch.pinchOrZoom(start, end, new Point(50, 140), new Point(50, 220));
                JsonNode fingers = actions.remove().get("actions");
                assertEquals(fingers.size(), 2);
                assertEquals(fingers.get(0).get("actions").size(), fingers.get(1).get("actions").size());
            } finally {
                driver.quit();
            }
        }
    }

    private static JsonNode command(Queue<JsonNode> scripts, String expected) {
        JsonNode body = scripts.remove();
        assertEquals(body.get("script").textValue(), "mobile: " + expected);
        return body.at("/args/0");
    }

    private static void record(HttpExchange exchange, String platform, Queue<JsonNode> scripts, Queue<JsonNode> actions)
            throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/session") && exchange.getRequestMethod().equals("POST")) {
            reply(exchange, 200, Map.of("value", Map.of("sessionId", "test",
                    "capabilities", Map.of("platformName", platform))));
            return;
        }
        if (path.equals("/session/test/execute/sync")) {
            scripts.add(read(exchange));
        } else if (path.equals("/session/test/actions")) {
            actions.add(read(exchange));
        } else if (!(path.equals("/session/test") && exchange.getRequestMethod().equals("DELETE"))) {
            reply(exchange, 404, Map.of("value", Map.of("error", "unknown command", "message", path, "stacktrace", "")));
            return;
        }
        reply(exchange, 200, Collections.singletonMap("value", null));
    }
}
