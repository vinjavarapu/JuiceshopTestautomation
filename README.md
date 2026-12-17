# OWASP Juice Shop — Enterprise Test Automation Framework

A production-shaped UI/API automation framework for [OWASP Juice Shop](https://owasp-juiceshop.com),
built on **Java 25**, **Selenium 4.55**, **TestNG 7.12** and **Allure 3.2**.

Verified end to end: **10/10 tests passing** across smoke, regression, API and hybrid suites,
running in parallel against a live Juice Shop instance.

New to the framework? Work through **[docs/LEARNING-PATH.md](docs/LEARNING-PATH.md)** — a phased 24-month plan that uses this repository as the practice ground ([PDF](docs/LEARNING-PATH.pdf)).

---

## Contents

1. [What is inside](#1-what-is-inside)
2. [Tech stack](#2-tech-stack)
3. [Architecture](#3-architecture)
4. [Prerequisites](#4-prerequisites)
5. [Step 1 — Start Juice Shop](#5-step-1--start-juice-shop)
6. [Step 2 — Put the project on disk](#6-step-2--put-the-project-on-disk)
7. [Step 3 — Verify the toolchain](#7-step-3--verify-the-toolchain)
8. [Step 4 — First run (smoke)](#8-step-4--first-run-smoke)
9. [Step 5 — Run the other suites](#9-step-5--run-the-other-suites)
10. [Step 6 — Read the Allure report](#10-step-6--read-the-allure-report)
11. [Step 7 — Scale out with Selenium Grid](#11-step-7--scale-out-with-selenium-grid)
12. [Step 8 — Continuous integration](#12-step-8--continuous-integration)
13. [Configuration reference](#13-configuration-reference)
14. [Adding a test](#14-adding-a-test)
15. [Troubleshooting](#15-troubleshooting)
16. [Design notes](#16-design-notes)
17. [Security](#17-security)

---

## 1. What is inside

| Layer | Responsibility |
|---|---|
| `framework-core` | Config resolution, browser lifecycle, waits, page base class, listeners, retry, screenshots, Allure wiring, REST client, JSON test data |
| `app-pages` | Juice Shop page objects, UI components, API client, response models |
| `tests` | Test classes grouped as `smoke`, `regression`, `api`, `hybrid` |

The three modules are deliberate: the framework never imports page objects, page objects never
import tests, and the test module is the only place that knows both.

**Suites shipped**

| Suite | Group | Covers |
|---|---|---|
| Smoke | `smoke` | Catalogue renders, valid/invalid login, search hit + miss, add to basket |
| Regression | `regression` | New-customer registration followed by login |
| API | `api` | Product search contract, JWT issuance |
| Hybrid | `hybrid` | UI search results must equal the REST payload |

---

## 2. Tech stack

Every version below was resolved from Maven Central and exercised on JDK 25.

| Component | Version | Note |
|---|---|---|
| Java | 25 (LTS) | `maven.compiler.release=25` |
| Maven | 3.9.16 | 4.x is still RC |
| Selenium | 4.55.0 | Selenium Manager resolves drivers — no WebDriverManager needed |
| TestNG | 7.12.0 | `parallel=methods`, `ThreadLocal` drivers |
| Allure | 3.2.0 | `allure-testng` + `allure-maven`, AspectJ weaving for `@Step` |
| RestAssured | 7.0.0 | needs `json-path-gpath` (split out of core in 7.x) |
| Jackson | 2.23.1 | JSON test data + API models |
| AssertJ | 3.27.7 | Fluent assertions |
| Log4j2 | 2.26.1 | Console + rolling file |
| AspectJ weaver | 1.9.27 | `-javaagent` for Allure `@Step` |
| Surefire | 3.5.6 | see [design notes](#16-design-notes) for why not 3.7.x |

---

## 3. Architecture

```
tests  ──────────►  app-pages  ──────────►  framework-core
(TestNG)            (page objects)          (browser, config, reporting)
```

Request path for one test:

```
LoginTest
  └─ new LoginPage(driver()).open().login(email, password)
        ├─ BaseShopPage.dismissStartupOverlays()   ← closes first-run dialogs
        ├─ BasePage.type(...)                      ← explicit waits, Allure @Step
        ├─ Waits.until(token cookie present)       ← no sleep(), no implicit wait
        └─ returns HomePage
  └─ assertThat(home.loggedInUser()).contains(email)
        └─ on failure: TestListener attaches screenshot + DOM + console to Allure
```

```
framework-core
├── config/   ConfigManager · BrowserType · Timeouts
├── driver/   DriverFactory · DriverManager (ThreadLocal)
├── ui/       BasePage
├── wait/     Waits
├── listeners/ TestListener · SuiteListener · RetryAnalyzer · RetryTransformer
├── report/   ScreenshotUtils · AllureAttachments · EnvironmentReporter
├── api/      ApiClient
└── data/     JsonDataLoader
```

---

## 4. Prerequisites

| Tool | Check | Notes |
|---|---|---|
| JDK 25 | `java -version` | Temurin recommended |
| Maven 3.9.x | `mvn -v` | Must report Java 25 |
| Docker Desktop | `docker version` | Runs Juice Shop (and optionally Grid) |
| Chrome or Firefox | — | Selenium Manager downloads the matching driver |

> First run needs internet access so Selenium Manager can fetch the driver binary.

---

## 5. Step 1 — Start Juice Shop

Docker Desktop must be running.

```powershell
docker run -d --name juice-shop -p 3000:3000 bkimminich/juice-shop:latest
```

Confirm it answers before running tests:

```powershell
curl http://localhost:3000
```

You should get HTML back. If you already have the container from an earlier session:

```powershell
docker start juice-shop
```

---

## 6. Step 2 — Put the project on disk

```powershell
git clone https://github.com/vinjavarapu/JuiceshopTestautomation.git C:\JuiceshopTestautomation
cd C:\JuiceshopTestautomation
```

---

## 7. Step 3 — Verify the toolchain

```powershell
java -version     # openjdk 25.x
mvn -v            # Java version: 25.x
```

If `JAVA_HOME` is not set:

```powershell
setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.1-hotspot"
```

Open a **new** terminal afterwards so the variable takes effect.

---

## 8. Step 4 — First run (smoke)

```powershell
mvn clean test -P smoke
```

Expected tail:

```
Suite 'Juice Shop - Smoke' complete -> passed=6 failed=0 skipped=0
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

What happened: two browsers were launched in parallel, the first-run Juice Shop dialogs were
dismissed, each test asserted user-visible behaviour, and screenshots/DOM were captured only on failure.

---

## 9. Step 5 — Run the other suites

| Command | Runs |
|---|---|
| `mvn clean test -P smoke` | Storefront smoke (default) |
| `mvn clean test -P regression` | Registration flow |
| `mvn clean test -P api` | REST contract only, no browser |
| `mvn clean test -P full` | Everything (10 tests) |

Switch browser, run headless or headed, or point at a different host — all without editing files:

```powershell
mvn clean test -P full -Dbrowser=firefox
mvn clean test -P full -Dbrowser.headless=false
mvn clean test -P full -Dbase.url=http://localhost:3001
mvn clean test -P smoke -Dretry.count=2
```

Always use `clean` when you care about the report: stale Allure results would otherwise mix
into the new run.

---

## 10. Step 6 — Read the Allure report

```powershell
mvn -pl tests allure:report
mvn -pl tests allure:serve
```

`allure:serve` builds the report and opens it in your browser.

The report gives you, per test: epic/feature/story/severity, every page-object `@Step`, timings,
and on failure a screenshot plus page source and browser console. The **Environment** panel shows
the target URL, browser, headless flag, Java version and OS for that run.

Artifacts on disk:

| Path | Contents |
|---|---|
| `tests/target/allure-results` | Raw results (upload these in CI) |
| `tests/target/site/allure-maven-plugin` | Generated HTML report |
| `tests/target/screenshots` | PNGs from failed tests |
| `tests/target/logs/automation.log` | Rolling execution log |

---

## 11. Step 7 — Scale out with Selenium Grid

`docker-compose.yml` starts Juice Shop plus a Grid hub with Chrome and Firefox nodes.

```powershell
docker compose up -d
docker compose ps
```

Run the suite against the Grid:

```powershell
mvn clean test -P full `
  -Dgrid.enabled=true `
  -Dgrid.url=http://localhost:4444 `
  -Dbase.url=http://juice-shop:3000 `
  -Dapi.base.url=http://localhost:3000
```

> **Why two URLs?** The browser runs *inside* a Grid container, so `localhost:3000` there means the
> container itself. It must use the compose service name `juice-shop:3000`. The test JVM runs on your
> machine, so its API calls keep using `localhost:3000`.
> If Juice Shop is running as a standalone container outside compose, use
> `-Dbase.url=http://host.docker.internal:3000` instead.

Tear down with `docker compose down`.

---

## 12. Step 8 — Continuous integration

`.github/workflows/ci.yml` runs on every push and pull request:

1. JDK 25 (Temurin) with Maven cache
2. Starts Juice Shop and waits for it to answer
3. Runs the suite across a Chrome/Firefox matrix
4. Generates the Allure report and uploads results, report and screenshots

Manual run: **Actions → UI Automation → Run workflow**, choose `suite` and `browser`.
Inside CI `-Dbrowser.no-sandbox=true` is set, which is required when the browser runs as root in a container.

---

## 13. Configuration reference

Resolution order for every key:

**system property (`-Dkey=value`) → environment variable (`KEY_NAME`) → `config.properties`**

| Key | Env variable | Default | Meaning |
|---|---|---|---|
| `base.url` | `BASE_URL` | `http://localhost:3000` | Application under test |
| `api.base.url` | `API_BASE_URL` | falls back to `base.url` | REST base for API tests |
| `browser` | `BROWSER` | `chrome` | `chrome`, `firefox`, `edge`, `safari` |
| `browser.headless` | `BROWSER_HEADLESS` | `true` | Headless mode |
| `browser.binary` | `BROWSER_BINARY` | empty | Explicit browser binary path |
| `browser.no-sandbox` | `BROWSER_NO_SANDBOX` | `false` | Set `true` in containers/CI |
| `browser.window.width` | `BROWSER_WINDOW_WIDTH` | `1600` | Window width |
| `browser.window.height` | `BROWSER_WINDOW_HEIGHT` | `900` | Window height |
| `browser.args.extra` | `BROWSER_ARGS_EXTRA` | empty | Comma-separated extra flags |
| `grid.enabled` | `GRID_ENABLED` | `false` | Use RemoteWebDriver |
| `grid.url` | `GRID_URL` | `http://localhost:4444` | Grid hub URL |
| `timeouts.explicit` | `TIMEOUTS_EXPLICIT` | `15` | Seconds for explicit waits |
| `timeouts.page-load` | `TIMEOUTS_PAGE_LOAD` | `45` | Page load timeout |
| `retry.count` | `RETRY_COUNT` | `1` | Retries per failing test (0 disables) |

Defaults live in `framework-core/src/main/resources/config.properties`.

---

## 14. Adding a test

Four steps, no framework edits required.

**1. Add locators and behaviour to a page object** (`app-pages`)

```java
@Step("Open the order history")
public OrderHistoryPage openHistory() {
    click(ACCOUNT_MENU_BUTTON);
    click(By.cssSelector("button[aria-label='Go to order history']"));
    return new OrderHistoryPage(driver);
}
```

**2. Add a page class** if the screen is new — extend `BaseShopPage`, keep locators `private static final By`,
return the next page from actions, and annotate user-visible actions with `@Step`.

**3. Add the test** (`tests`), extending `BaseTest` and reading the driver through `driver()`:

```java
@Epic("Commerce")
@Feature("Order history")
public class OrderHistoryTest extends BaseTest {

    @Test(groups = "regression", description = "A signed-in customer sees their order history")
    @Story("Order history is reachable")
    @Severity(SeverityLevel.NORMAL)
    public void customerCanOpenOrderHistory() {
        var admin = TestData.users().admin();

        var history = new LoginPage(driver()).open()
                .login(admin.email(), admin.password())
                .openAccountMenu()
                .openHistory();

        assertThat(history.isLoaded()).isTrue();
    }
}
```

**4. Run it** with the matching profile, e.g. `mvn clean test -P regression`.

Rules that keep the suite healthy:

- Never cache the driver in a field — use `driver()`, because TestNG shares one test-class instance across parallel methods.
- Never call `Thread.sleep` — use `Waits`, and wait on a condition that only becomes true when the app is ready.
- Assert user-visible outcomes (text, navigation, cookies), not implementation details.
- Add `groups` so the test joins a suite; otherwise no profile picks it up.

---

## 15. Troubleshooting

| Symptom | Cause and fix |
|---|---|
| `DevToolsActivePort file doesn't exist` / Chrome exits immediately | Running as root in a container. Add `-Dbrowser.no-sandbox=true`. |
| `SessionNotCreatedException: ... only supports Chrome version N` | Selenium Manager could not fetch a matching driver (offline, or custom `browser.binary`). Ensure internet on first run, or point `browser.binary` at the browser that matches the installed driver. |
| `ElementClickInterceptedException` on Juice Shop | A first-run dialog backdrop is still up. `dismissStartupOverlays()` handles it; if you add a new entry point, call it after navigation. |
| Tests pass but the Allure report is empty | Stale or missing results. Run `mvn clean test ...`, then `mvn -pl tests allure:report`. |
| Login test fails only when running in parallel | Something is caching the driver in a field. Use `driver()`. |
| Grid run hangs or times out | Browser container cannot reach `localhost:3000`. Use `-Dbase.url=http://juice-shop:3000` (compose) or `host.docker.internal`. |
| Port 3000 already in use | `docker run -p 3001:3000 ...` then `-Dbase.url=http://localhost:3001`. |
| `Could not resolve dependencies` on first build | Maven needs internet to download the dependency tree once. |

---

## 16. Design notes

Decisions worth knowing before you extend the framework.

- **Driver per thread, never per field.** TestNG's `parallel="methods"` runs methods of one class on one
  shared instance, so a `WebDriver` field races between threads. `DriverManager` keeps a `ThreadLocal`
  and tests read `driver()`. This was a real defect caught by running the suite in parallel — the login
  test was asserting on another thread's browser.
- **Explicit waits only.** `timeouts.implicit=0`. Implicit waits silently combine with explicit ones and
  make failures hard to reason about. `Waits` polls with a short interval and ignores stale elements.
- **Surefire 3.5.6, not 3.7.x.** From 3.6.0 Surefire moves TestNG onto the JUnit Platform. That path
  registered the Allure listener three times per test (10 tests produced 30 results) and dropped
  `suiteXmlFiles`. 3.5.x keeps the native TestNG provider: one result per test, correct parallel execution.
  Upgrade once upstream fixes the double registration.
- **Suite selection via Maven profiles**, not `testng.xml`, so the same selection works with either provider.
- **Selenium Manager, not WebDriverManager.** Driver resolution ships with Selenium 4.11+; one less
  dependency to keep current.
- **AspectJ weaver is required** for `@Step` on page objects. It is declared as a dependency *and*
  referenced in `argLine` — referencing the path without declaring the artifact fails with
  `agent library failed Agent_OnLoad`.
- **RestAssured 7 needs an explicit JSON path engine.** `json-path-gpath` is declared in `framework-core`;
  without it every `path(...)`/`jsonPath()` call throws at runtime.
- **Page objects own locators.** Tests never contain selectors. Locators were taken from the rendered
  DOM of Juice Shop 19, not guessed — e.g. `#searchQuery` is the search *component*, while the input is
  `app-mat-search-bar input`, and the basket counter is `.warn-notification`, not a Material badge.
- **Failure diagnostics are automatic.** `TestListener` attaches screenshot, page source and browser
  console to Allure, and writes a PNG under `target/screenshots`.

---

## 17. Security

OWASP Juice Shop is **intentionally vulnerable**. Run it on `localhost` only, never expose port 3000 to
a public network, and treat any credentials in `testdata/users.json` (Juice Shop's documented demo admin)
as disposable. This repository contains no production secrets.

---

## Licence

Test code is provided as-is for demonstration and training purposes. OWASP Juice Shop is
licensed separately by the OWASP Foundation.
