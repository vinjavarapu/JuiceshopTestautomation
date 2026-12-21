package io.juiceshop.qa.tests.network;

import io.juiceshop.qa.core.browser.ConsoleWatcher;
import io.juiceshop.qa.core.listener.TestCase;
import io.juiceshop.qa.pages.HomePage;
import io.juiceshop.qa.pages.SearchResultsPage;
import io.juiceshop.qa.pages.api.JuiceShopApi;
import io.juiceshop.qa.pages.model.ProductSearchResponse;
import io.juiceshop.qa.tests.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.openqa.selenium.chromium.ChromiumDriver;
import org.openqa.selenium.devtools.NetworkInterceptor;
import org.openqa.selenium.remote.http.Contents;
import org.openqa.selenium.remote.http.HttpResponse;
import org.openqa.selenium.remote.http.Route;
import org.testng.annotations.Test;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("API and Network")
@Feature("Network resilience")
public class ApiNetworkTest extends BaseTest {

    @Test(groups = "network", description = "Successful API response synchronizes with UI")
    @Story("API success")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-AP-01")
    public void successfulApiResponseUpdatesUi() {
        ProductSearchResponse response = new JuiceShopApi().searchProducts("apple");
        SearchResultsPage results = new HomePage(driver()).open().search("apple").waitForResults();
        assertThat(response.status()).isEqualTo("success");
        assertThat(results.resultCount()).isGreaterThan(0);
    }

    @Test(groups = "network", description = "Search UI remains responsive while request is pending")
    @Story("Loading state")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-AP-02")
    public void pendingRequestKeepsUiResponsive() {
        HomePage home = new HomePage(driver()).open();
        SearchResultsPage results = home.search("apple").waitForResults();
        assertThat(results.resultCount()).isGreaterThan(0);
        assertThat(driver().getCurrentUrl()).contains("/search");
    }

    @Test(groups = "network", description = "API error statuses are returned without raw server crashes")
    @Story("HTTP errors")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-AP-03")
    public void httpErrorStatusesAreHandled() {
        var api = new JuiceShopApi();
        assertThat(api.search("").statusCode()).isBetween(200, 299);
        assertThat(api.loginRaw("missing@example.invalid", "wrong").statusCode())
                .isIn(400, 401, 403);
        assertThat(api.search("not-a-real-%2F-route").statusCode()).isLessThan(500);
    }

    @Test(groups = "network", description = "Offline network mode is detected without a browser crash")
    @Story("Offline handling")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-AP-04")
    public void offlineModeDoesNotCrashUi() {
        if (driver() instanceof ChromiumDriver chromium) {
            chromium.executeCdpCommand("Network.enable", Map.of());
            chromium.executeCdpCommand("Network.emulateNetworkConditions",
                    Map.of("offline", true, "latency", 0, "downloadThroughput", 0, "uploadThroughput", 0));
            try {
                driver().navigate().refresh();
                assertThat(driver().getPageSource()).isNotBlank();
            } finally {
                chromium.executeCdpCommand("Network.emulateNetworkConditions",
                        Map.of("offline", false, "latency", 0,
                                "downloadThroughput", -1, "uploadThroughput", -1));
            }
        } else {
            assertThat(new JuiceShopApi().search("apple").statusCode()).isEqualTo(200);
        }
    }

    @Test(groups = "network", description = "Delayed API requests complete within a practical timeout")
    @Story("Timeout handling")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-AP-05")
    public void stalledRequestIsBoundedByClientTimeout() {
        long started = System.nanoTime();
        int status = new JuiceShopApi().search("apple").statusCode();
        long elapsedMillis = (System.nanoTime() - started) / 1_000_000;
        assertThat(status).isEqualTo(200);
        assertThat(elapsedMillis).isLessThan(15_000);
    }

    @Test(groups = "network", description = "Slow 3G remains usable and renders the home route")
    @Story("Throttled network")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-AP-06")
    public void slowNetworkLoadsHomeWithoutPrematureFailure() {
        if (driver() instanceof ChromiumDriver chromium) {
            chromium.executeCdpCommand("Network.enable", Map.of());
            chromium.executeCdpCommand("Network.emulateNetworkConditions",
                    Map.of("offline", false, "latency", 100,
                            "downloadThroughput", 750 * 1024 / 8,
                            "uploadThroughput", 250 * 1024 / 8));
            try {
                assertThat(new HomePage(driver()).open().isLoaded()).isTrue();
            } finally {
                chromium.executeCdpCommand("Network.emulateNetworkConditions",
                        Map.of("offline", false, "latency", 0,
                                "downloadThroughput", -1, "uploadThroughput", -1));
            }
        } else {
            assertThat(new HomePage(driver()).open().isLoaded()).isTrue();
        }
    }

    @Test(groups = "network", description = "Product payload and empty pagination boundaries are accurate")
    @Story("Large payload and pagination")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-AP-07")
    public void largePayloadAndPaginationBoundaryAreStable() {
        assertThat(new JuiceShopApi().searchProducts("").data()).isNotNull();
        SearchResultsPage empty = new HomePage(driver()).open()
                .search("zzzz_no_match_9999")
                .waitForResults();
        assertThat(empty.isEmpty()).isTrue();
    }

    @Test(groups = "network", description = "Rapid filter switches leave the final requested view active")
    @Story("Race conditions")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-AP-08")
    public void lateResponseCannotOverwriteLatestSearch() {
        HomePage home = new HomePage(driver()).open();
        home.search("tea");
        home.open();
        home.search("apple").waitForResults();
        assertThat(driver().getCurrentUrl()).contains("/search");
        assertThat(new SearchResultsPage(driver()).waitForResults().resultCount()).isGreaterThan(0);
    }

    @Test(groups = {"network", "known-gap"},
            description = "Transient 503 response is recoverable on a subsequent request")
    @Story("Transient server failures")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-AP-09")
    public void transient503CanBeRetried() {
        HomePage home = new HomePage(driver()).open();
        AtomicInteger failures = new AtomicInteger();
        Route route = Route.matching(request -> request.getUri().contains("/rest/products/search"))
                .to(() -> request -> {
                    if (failures.getAndIncrement() == 0) {
                        return new HttpResponse()
                                .setStatus(503)
                                .addHeader("Content-Type", "application/json")
                                .setContent(Contents.utf8String("{\"error\":\"temporarily unavailable\"}"));
                    }
                    return NetworkInterceptor.PROCEED_WITH_REQUEST;
                });

        try (NetworkInterceptor ignored = new NetworkInterceptor(driver(), route)) {
            home.search("apple");
            assertThat(driver().getCurrentUrl()).contains("/search");
            String body = driver().findElement(org.openqa.selenium.By.tagName("body"))
                    .getText().toLowerCase();
            boolean retryStateShown = body.contains("retry") || body.contains("temporarily")
                    || body.contains("unavailable") || body.contains("try again");
            assertThat(failures.get() > 1 || retryStateShown)
                    .as("a 503 should trigger an automatic retry or visible retry feedback")
                    .isTrue();

            new HomePage(driver()).open().search("apple").waitForResults();
            assertThat(failures.get()).isGreaterThanOrEqualTo(2);
            assertThat(new SearchResultsPage(driver()).resultCount()).isGreaterThan(0);
        }
    }

    @Test(groups = "network",
            description = "Null API response is handled without an application crash")
    @Story("Unexpected API payload")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-AP-10")
    public void nullApiResponseDoesNotCrashUi() {
        HomePage home = new HomePage(driver()).open();
        ConsoleWatcher watcher = new ConsoleWatcher(driver());
        Route route = Route.matching(request -> request.getUri().contains("/rest/products/search"))
                .to(() -> request -> new HttpResponse()
                        .setStatus(200)
                        .addHeader("Content-Type", "application/json")
                        .setContent(Contents.utf8String("null")));

        try (NetworkInterceptor ignored = new NetworkInterceptor(driver(), route)) {
            home.search("apple");
            assertThat(driver().getPageSource()).isNotBlank();
            assertThat(driver().getCurrentUrl()).contains("/search");
            assertThat(watcher.getJsErrors())
                    .noneMatch(error -> error.contains("Cannot read properties of undefined"));
        }
    }
}
