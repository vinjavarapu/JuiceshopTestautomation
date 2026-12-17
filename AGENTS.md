# AGENTS.md

Repository memory for AI agents working in this repo. Read this before changing code.

## What this is

Enterprise UI/API test automation for OWASP Juice Shop. Java 25, Selenium 4.55, TestNG 7.12,
Allure 3.2, RestAssured 7.0. Three Maven modules with a strict dependency direction:
`tests -> app-pages -> framework-core`.

## Commands

```bash
# prerequisites: Juice Shop on :3000
docker run -d --name juice-shop -p 3000:3000 bkimminich/juice-shop:latest

mvn clean test -P smoke        # default suite (6 tests)
mvn clean test -P regression   # registration (1 test)
mvn clean test -P api          # REST only, no browser (2 tests)
mvn clean test -P full         # all 10 tests
mvn -pl tests allure:report    # HTML report -> tests/target/site/allure-maven-plugin
```

Useful overrides: `-Dbrowser=firefox`, `-Dbrowser.headless=false`, `-Dbase.url=...`,
`-Dgrid.enabled=true`, `-Dretry.count=N`, `-Dbrowser.no-sandbox=true` (required in containers/CI).

In a root/container environment also pass `-Dbrowser.binary=/usr/bin/chromium` if Chrome is not
on the default path.

## Conventions

- Tests extend `BaseTest` and read the driver via `driver()`. Never store a `WebDriver` in a field:
  TestNG runs `parallel="methods"` on one shared test-class instance, so fields race across threads.
- Page objects own every locator (`private static final By`). Tests must not contain selectors.
- Actions return the next page object; assertions live in tests.
- Annotate user-visible page actions with `@Step` (Allure weaves them via AspectJ).
- Explicit waits only (`timeouts.implicit=0`). Never `Thread.sleep`; add a condition to `Waits`.
- Every test needs `groups` (`smoke`/`regression`/`api`/`hybrid`) or no profile will select it.

## Constraints that will bite you

- **Surefire is pinned to 3.5.6.** 3.6.0+ moves TestNG onto the JUnit Platform, which registers the
  Allure listener three times per test (10 tests -> 30 results) and drops `suiteXmlFiles`.
- **AspectJ weaver** must stay declared as a dependency in `tests/pom.xml`; the `argLine` references
  its path. A missing artifact fails with `agent library failed Agent_OnLoad`.
- **RestAssured 7** needs `io.rest-assured:json-path-gpath` on the classpath, otherwise every
  `path(...)`/`jsonPath()` call throws.
- **Juice Shop selectors that are easy to get wrong:**
  - `#searchQuery` is the search *component*; the input is `app-mat-search-bar input`, and it must be
    expanded first via `button[aria-label='Open search']`.
  - The basket counter is `button[aria-label='Show the shopping cart'] .warn-notification` (exists at 0).
  - The first-run dialog backdrop (`.cdk-overlay-backdrop-showing`) intercepts clicks until dismissed.
  - Basket product names live in `mat-cell.cdk-column-product`, not the first cell (that is the image).
- **Grid runs need two URLs:** the browser container reaches Juice Shop at `juice-shop:3000`
  (or `host.docker.internal:3000`), while the test JVM uses `localhost:3000` for API calls.

## Verifying a change

Run `mvn clean test -P full` and confirm `Tests run: 10, Failures: 0, Errors: 0` plus
`ls tests/target/allure-results/*-result.json | wc -l` returning 10. A count of 30 means the
duplicate-listener regression is back.
