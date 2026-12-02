# Web UI and API Automation Framework for Java

Selenium WebDriver exercises the web UI in Chrome. The Java HTTP client sends JSON API requests. A TestNG integration test creates a customer through the API, signs in through the browser, searches for the returned ID, and checks the displayed email against the submitted email.

## Run the tests

Use JDK 17 or newer and Maven. Browser tests also need Chrome and a matching ChromeDriver on the system path or available to Selenium Manager.

| Command | Tests |
| --- | --- |
| `mvn verify` | All default API and web UI tests |
| `mvn "-Dtest.groups=api" verify` | Login, customer creation and retrieval, order lookup, and bearer token rejection through HTTP |
| `mvn "-Dtest.groups=ui" verify` | Rejected login in Chrome and lookup of an API-created customer in the browser |
| `mvn "-Dweb.headless=false" "-Dtest.groups=ui" verify` | The same browser tests in a visible Chrome window |
| `mvn -Plive verify` | Customer creation and browser lookup against a configured website and API |

Each default test uses an isolated loopback HTTP fixture. UI tests open a fresh Chrome session per test and close it afterward. API-only tests run without a browser. GitHub Actions runs the API and UI groups in separate jobs. Results are written to `target/surefire-reports/`.

## Framework structure

| Package under `com.automation` | Responsibility |
| --- | --- |
| `api` | `ApiClient` handles HTTP, JSON, and expected status codes. `AuthApi`, `CustomerApi`, and `OrderApi` define endpoint calls. |
| `models` | `LoginRequest`, `CustomerRequest`, and `CustomerResponse` define the request and response fields. |
| `base` | `BasePage` shares explicit waits and browser actions. In test sources, `BaseTest` manages each browser session. |
| `pages` | `LoginPage` opens the login URL and submits credentials. `CustomerPage` searches by customer ID and reads the result. |
| `utils` | `DriverFactory` starts Chrome. `ConfigReader` reads JVM properties and environment variables. `TestDataFactory` generates unique customer data. |
| `tests.api`, `tests.ui`, `tests.integration` | API tests, browser tests, and the combined customer scenario. |
| `tests.support` | Serves the test customer API and the HTML fixture in `src/test/resources/customer.html`. |

## Run against your test environment

The live profile creates one customer in the configured environment. The website and API must use the same customer data. Export the settings below and run `mvn -Plive verify`. Each setting also accepts a lower-case, dot-separated JVM property, such as `-Dweb.login.url`.

| Setting | Purpose |
| --- | --- |
| `WEB_LOGIN_URL` | Full URL of the website login page |
| `API_BASE_URL` | API base URL, including any path prefix |
| `TEST_USERNAME`, `TEST_PASSWORD` | Test account accepted by the website and API |
| `WEB_HEADLESS` | Optional. Chrome runs headless by default. Set to `false` to see the browser. |
| `WAIT_SECONDS` | Optional explicit wait timeout. Default is 15 seconds. |

### Sample application contract

| Endpoint relative to the API base URL | Expected behavior |
| --- | --- |
| `POST auth/login` | Accepts `username` and `password`. Returns HTTP 200 and a JSON `token`. |
| `POST customers` | Accepts `name` and `email` with a bearer token. Returns HTTP 201 with `id`, `name`, and `email`. |
| `GET customers/{id}` | Returns HTTP 200 and the customer details for an authenticated request. |
| `GET customers/{id}/orders` | Returns HTTP 200 and a JSON array of order IDs. |

The login page uses the HTML IDs `login-username`, `login-password`, and `login-submit`. The customer page uses `customer-search`, `customer-search-submit`, and `customer-email`. The rejected-login example reads `login-error`. Update these selectors in the page objects and the routes in the API clients to match your application.
