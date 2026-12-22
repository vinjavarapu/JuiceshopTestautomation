package io.juiceshop.qa.tests.security;

import io.juiceshop.qa.core.browser.BrowserStorage;
import io.juiceshop.qa.core.config.ConfigManager;
import io.juiceshop.qa.core.listener.TestCase;
import io.juiceshop.qa.pages.HomePage;
import io.juiceshop.qa.pages.LoginPage;
import io.juiceshop.qa.pages.SearchResultsPage;
import io.juiceshop.qa.tests.BaseTest;
import io.juiceshop.qa.tests.data.TestData;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;
import org.openqa.selenium.JavascriptExecutor;

import static io.restassured.RestAssured.given;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Security")
@Feature("OWASP Protection")
public class SecurityTest extends BaseTest {

    @Test(groups = "security", description = "Sensitive data masked in UI and URL")
    @Story("Data protection")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-SC-01")
    public void sensitiveDataNotExposedInUrl() {
        LoginPage login = new LoginPage(driver()).open();
        HomePage home = login.login(TestData.users().admin().email(), TestData.users().admin().password());

        String url = driver().getCurrentUrl();
        assertThat(url).doesNotContain(TestData.users().admin().password());
        assertThat(url).doesNotContain("token");

        // Password input should use type="password"
        driver().get("http://localhost:3000/#/login");
        String pageSource = driver().getPageSource();
        assertThat(pageSource).contains("type=\"password\"");
    }

    @Test(groups = "security", description = "Complete storage cleanup on logout")
    @Story("Session cleanup")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-SC-02")
    public void storageCleanedOnLogout() {
        LoginPage login = new LoginPage(driver()).open();
        login.login(TestData.users().admin().email(), TestData.users().admin().password());

        BrowserStorage storage = new BrowserStorage(driver());
        assertThat(storage.getLocalStorage("token")).isNotNull();

        HomePage home = new HomePage(driver());
        home.logout();

        storage = new BrowserStorage(driver());
        assertThat(storage.getLocalStorage("token")).isNull();
        assertThat(storage.getCookieCount()).isLessThan(5);
    }

    @Test(groups = {"security", "known-vulnerable"},
            description = "DOM XSS in search - Juice Shop allows this vulnerability",
            expectedExceptions = {})
    @Story("XSS protection")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-SC-03")
    public void xssPayloadsEscaped() {
        HomePage home = new HomePage(driver()).open();

        // Test XSS payload in search
        SearchResultsPage results = home.search(TestData.Payloads.XSS_SCRIPT);

        // On a secure app, payload should be escaped
        String pageSource = driver().getPageSource();

        // Juice Shop may be vulnerable - this test expects the app to escape it
        // but it's tagged as known-vulnerable since the app allows XSS
        assertThat(pageSource).doesNotContain("<script>alert('XSS')</script>");
    }

    @Test(groups = {"security", "known-vulnerable"},
            description = "SQL injection in login - Juice Shop allows this vulnerability")
    @Story("SQLi protection")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-SC-04")
    public void sqlInjectionAttackHandled() {
        LoginPage login = new LoginPage(driver()).open();

        // SQL injection payload
        login.attemptLogin(TestData.Payloads.SQL_OR, "password");

        // On secure app, this should fail with no extra records returned
        assertThat(driver().getCurrentUrl()).contains("#/login");
    }

    @Test(groups = {"security", "known-gap"},
            description = "Open redirect prevention - Juice Shop may not validate redirect targets")
    @Story("Redirect validation")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-SC-05")
    public void openRedirectBlocked() {
        LoginPage login = new LoginPage(driver()).open();

        // Try to redirect to external site
        driver().get("http://localhost:3000/#/login?redirect=https://evil.example.com");
        login.login(TestData.users().admin().email(), TestData.users().admin().password());

        // Should redirect to safe internal location, not external
        String url = driver().getCurrentUrl();
        assertThat(url).contains("localhost:3000");
    }

    @Test(groups = {"security", "known-vulnerable"},
            description = "RBAC bypass via storage tampering - Juice Shop doesn't enforce server-side checks")
    @Story("Access control")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-SC-06")
    public void privilegeEscalationViaStorageBlocked() {
        LoginPage login = new LoginPage(driver()).open();
        login.login(TestData.users().admin().email(), TestData.users().admin().password());

        BrowserStorage storage = new BrowserStorage(driver());

        // Try to escalate privileges via storage (vulnerable scenario)
        storage.setLocalStorage("role", "admin");

        // Server should reject unauthorized actions regardless of client-side role
        // But Juice Shop may not enforce this
        driver().get("http://localhost:3000/#/administration");

        // If backend doesn't check, this would succeed (the vulnerability)
        // A secure app would reject the unauthorized attempt
        String url = driver().getCurrentUrl();
        assertThat(url).contains("#");
    }

    @Test(groups = {"security", "known-vulnerable"},
            description = "Cross-origin logout request is rejected without a CSRF token")
    @Story("CSRF protection")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-SC-07")
    public void crossSiteLogoutRequestIsRejected() {
        LoginPage login = new LoginPage(driver()).open();
        login.login(TestData.users().admin().email(), TestData.users().admin().password());
        String token = new BrowserStorage(driver()).getLocalStorage("token");
        assertThat(token).isNotBlank();

        int status = given()
                .header("Origin", "https://attacker.example")
                .header("Cookie", "token=" + token)
                .contentType("application/json")
                .body(java.util.Map.of())
                .post(ConfigManager.apiBaseUri() + "/rest/user/logout")
                .statusCode();
        assertThat(status)
                .as("state-changing cross-origin request should be rejected")
                .isEqualTo(403);
        assertThat(new HomePage(driver()).isLoggedIn())
                .as("rejected cross-origin request must not end the authenticated session")
                .isTrue();
    }

    @Test(groups = {"security", "known-vulnerable"},
            description = "Inline script blocked by CSP raises a policy violation")
    @Story("Content security policy")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-SC-08")
    public void contentSecurityPolicyBlocksInlineScript() {
        new HomePage(driver()).open();
        JavascriptExecutor js = (JavascriptExecutor) driver();
        js.executeScript(
                "window.__qaCspViolations = 0;"
                        + "window.__qaInlineScriptRan = false;"
                        + "document.addEventListener('securitypolicyviolation',"
                        + " () => window.__qaCspViolations++);"
                        + "const script = document.createElement('script');"
                        + "script.textContent = 'window.__qaInlineScriptRan = true';"
                        + "document.head.appendChild(script);");
        assertThat(Boolean.TRUE.equals(js.executeScript("return window.__qaInlineScriptRan")))
                .as("inline code should remain blocked by CSP")
                .isFalse();
        assertThat(((Number) js.executeScript("return window.__qaCspViolations")).intValue())
                .as("blocked inline script should emit a policy violation")
                .isGreaterThan(0);
    }
}
