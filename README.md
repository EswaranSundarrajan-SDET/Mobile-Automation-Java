# Mobile-Automation-Java

A Java 17, Maven and TestNG framework for native Android and iOS apps. It combines Appium page objects, W3C touch actions, driver-specific gesture commands, and JSON API clients.

## Run the device-free tests

Install JDK 17 or newer and Maven 3.8.6 or newer, then run this command from the repository root.

```sh
mvn verify
```

The default suite starts temporary HTTP servers on the local machine. It checks login, customer creation and retrieval, order lookup, and a rejected bearer token. It also starts an AndroidDriver and IOSDriver against a recording WebDriver endpoint and checks the gesture requests each sends. Physical gesture effects require a device. TestNG results are in `target/surefire-reports`.

## Project layout

| Package under `com.automation` | Responsibility |
| --- | --- |
| `api` | `ApiClient` handles HTTP and JSON. `AuthApi`, `CustomerApi`, and `OrderApi` define endpoint contracts. |
| `base` | `BasePage` shares explicit waits and UI actions. `BaseTest`, in test sources, opens and closes one Appium session per mobile test. |
| `pages` | `LoginPage` and `CustomerPage` own app-specific accessibility IDs and screen interactions. |
| `models` | `LoginRequest`, `CustomerRequest`, and `CustomerResponse` define JSON fields. |
| `utils` | `DriverFactory` creates platform sessions. `ConfigReader` reads settings. `TestDataFactory` creates unique customers. `TouchGestures` and `NativeGestures` implement gestures. |
| `tests.api`, `tests.gestures` | Exercise the HTTP clients and inspect Appium commands using local fixtures. |
| `tests.integration` | `CustomerUiApiTest` creates a customer through the API, signs in on the device, and checks the email displayed by the app. |

## Perform gestures

`TouchGestures` uses W3C pointer actions with viewport coordinates. `NativeGestures` uses `executeScript` and selects the native command for the current driver. Use a native app context for both. Choose coordinates inside the visible control or viewport.

```java
var touch = new TouchGestures(driver);
touch.swipe(new Point(200, 600), new Point(200, 200));
touch.longPress(new Point(160, 250), Duration.ofMillis(900));
touch.dragAndDrop(new Point(90, 170), new Point(290, 400));

var nativeGestures = new NativeGestures(driver);
var list = (RemoteWebElement) driver.findElement(AppiumBy.accessibilityId("customer-list"));
nativeGestures.swipe(list, NativeGestures.Direction.UP);
nativeGestures.scroll(list, NativeGestures.Direction.DOWN);
```

| Gesture | W3C `TouchGestures` | Android `mobile:` command | iOS `mobile:` command |
| --- | --- | --- | --- |
| Tap / double-tap | `tap` / `doubleTap` | `clickGesture` / `doubleClickGesture` | `tap` / `doubleTap` |
| Long press | `longPress` | `longClickGesture` | `touchAndHold` |
| Swipe | `swipe` | `swipeGesture` | `swipe` |
| Scroll a container | Swipe between two points inside the container | `scrollGesture` | `scroll` |
| Drag and drop | `dragAndDrop` | `dragGesture` | `dragFromToForDuration` |
| Pinch / zoom | `pinchOrZoom` with two pairs of points | `pinchCloseGesture` / `pinchOpenGesture` | `pinch` with scale below / above 1 |

## Run the customer test on a device

The mobile profile needs a test app and backend that share the same customer data. The sample assumes the following contract. Adapt `pages`, `models`, and `api` to match your application.

| Sample endpoint (relative to `API_BASE_URL`) | Request | Expected result |
| --- | --- | --- |
| `POST auth/login` | `{ "username": ".", "password": "." }` | `200` with `{ "token": "." }` |
| `POST customers` | Bearer token and `{ "name": ".", "email": "." }` | `201` with `{ "id": ".", "name": ".", "email": "." }` |
| `GET customers/{id}` | Bearer token | `200` with the same customer fields |
| `GET customers/{id}/orders` | Bearer token | `200` with a JSON array of order IDs |

The example starts on a signed-out login screen with accessibility IDs `login-username`, `login-password`, and `login-submit`. After login it expects `customer-search`, `customer-search-submit`, and a `customer-email` element whose visible text is the selected customer's email. Each run creates a uniquely named customer in your test backend.

Start Appium on a host that can access the device and the app binary. Use the UiAutomator2 driver for Android or XCUITest on a macOS host with Xcode for iOS. Configure the following settings through environment variables or equivalent lower-case, dot-separated JVM properties. For example, `APPIUM_URL` corresponds to `-Dappium.url=.`.

| Setting | Value |
| --- | --- |
| `MOBILE_PLATFORM`, `MOBILE_DEVICE` | `android` or `ios`, and the device or simulator name |
| `MOBILE_UDID` | Device identifier, particularly when multiple devices are connected |
| `MOBILE_APP` | Appium-host path or URL for an APK, simulator `.app`, or device `.ipa` |
| `ANDROID_PACKAGE`, `ANDROID_ACTIVITY` | Installed Android app launch details when omitting `MOBILE_APP` |
| `IOS_BUNDLE_ID` | Installed iOS app identifier when omitting `MOBILE_APP` |
| `APPIUM_URL` | Appium server URL, default `http://127.0.0.1:4723` |
| `API_BASE_URL` | Customer backend URL, including any path prefix |
| `TEST_USERNAME`, `TEST_PASSWORD` | Test account used by the API and the mobile app |
| `WAIT_SECONDS` | Explicit wait timeout, default `15` |

With the settings exported in your shell, run `mvn -Pmobile verify`. This profile runs the live customer UI/API test. The default `mvn verify` command runs the device-free suite used by GitHub Actions.
