package com.automation.utils;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.Locale;
import java.util.Optional;

/** Opens one native Appium session on the configured Android or iOS device. */
public final class DriverFactory {
    private DriverFactory() {}

    public static AppiumDriver create() throws MalformedURLException {
        URL server = URI.create(ConfigReader.get("appium.url", "http://127.0.0.1:4723")).toURL();
        String platform = ConfigReader.required("mobile.platform").toLowerCase(Locale.ROOT);
        String app = ConfigReader.get("mobile.app", null);
        String device = ConfigReader.required("mobile.device");
        Optional<String> udid = Optional.ofNullable(ConfigReader.get("mobile.udid", null));

        return switch (platform) {
            case "android" -> {
                UiAutomator2Options options = new UiAutomator2Options().setDeviceName(device);
                udid.ifPresent(options::setUdid);
                if (app != null) {
                    options.setApp(app);
                } else {
                    options.setAppPackage(ConfigReader.required("android.package"));
                    options.setAppActivity(ConfigReader.required("android.activity"));
                }
                yield new AndroidDriver(server, options);
            }
            case "ios" -> {
                XCUITestOptions options = new XCUITestOptions().setDeviceName(device);
                udid.ifPresent(options::setUdid);
                if (app != null) {
                    options.setApp(app);
                } else {
                    options.setBundleId(ConfigReader.required("ios.bundle.id"));
                }
                yield new IOSDriver(server, options);
            }
            default -> throw new IllegalArgumentException("mobile.platform must be android or ios");
        };
    }
}
