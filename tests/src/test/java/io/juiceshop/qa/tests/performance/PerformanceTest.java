package io.juiceshop.qa.tests.performance;

import io.juiceshop.qa.core.browser.ConsoleWatcher;
import io.juiceshop.qa.core.listener.TestCase;
import io.juiceshop.qa.pages.ContactPage;
import io.juiceshop.qa.pages.HomePage;
import io.juiceshop.qa.tests.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.devtools.NetworkInterceptor;
import org.openqa.selenium.remote.http.Contents;
import org.openqa.selenium.remote.http.HttpResponse;
import org.openqa.selenium.remote.http.Route;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Performance")
@Feature("Stability")
public class PerformanceTest extends BaseTest {

    @Test(groups = "performance", description = "Initial load completes within the local environment baseline")
    @Story("Initial load")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-PF-01")
    public void initialLoadCompletesWithinBaseline() {
        long started = System.nanoTime();
        HomePage home = new HomePage(driver()).open();
        long elapsedMillis = (System.nanoTime() - started) / 1_000_000;
        assertThat(home.isLoaded()).isTrue();
        assertThat(elapsedMillis).isLessThan(10_000);
    }

    @Test(groups = "performance", description = "Rapid scrolling and route transitions remain responsive")
    @Story("Smooth interaction")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-PF-02")
    public void scrollingAndTransitionsRemainResponsive() {
        new HomePage(driver()).open();
        ((JavascriptExecutor) driver()).executeScript(
                "window.scrollTo(0, document.body.scrollHeight); window.scrollTo(0, 0);");
        assertThat(new HomePage(driver()).open().isLoaded()).isTrue();
    }

    @Test(groups = "performance", description = "Repeated route transitions do not accumulate uncaught errors")
    @Story("Memory stability")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-PF-03")
    public void repeatedTransitionsDoNotAccumulateErrors() {
        ConsoleWatcher watcher = new ConsoleWatcher(driver());
        for (int i = 0; i < 10; i++) {
            new HomePage(driver()).open();
            new ContactPage(driver()).open();
        }
        assertThat(watcher.getJsErrors()).isEmpty();
    }

    @Test(groups = "performance", description = "Multiple browser tabs remain responsive")
    @Story("Concurrent tabs")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-PF-04")
    public void simultaneousTabsRemainResponsive() {
        String mainWindow = driver().getWindowHandle();
        new HomePage(driver()).open();
        for (int i = 0; i < 4; i++) {
            ((JavascriptExecutor) driver()).executeScript("window.open('about:blank','_blank');");
        }
        for (String handle : driver().getWindowHandles()) {
            if (!handle.equals(mainWindow)) {
                driver().switchTo().window(handle);
                driver().get("http://localhost:3000/#/");
            }
        }
        driver().switchTo().window(mainWindow);
        assertThat(new HomePage(driver()).open().isLoaded()).isTrue();
    }

    @Test(groups = "performance", description = "Large product lists keep the rendered DOM bounded")
    @Story("List virtualization")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-PF-05")
    public void largeProductListKeepsDomBounded() throws Exception {
        List<Map<String, Object>> products = new ArrayList<>();
        for (int id = 1; id <= 1000; id++) {
            Map<String, Object> product = new HashMap<>();
            product.put("id", id);
            product.put("name", "QA Product " + id);
            product.put("description", "Synthetic virtualization fixture");
            product.put("price", 1.0);
            product.put("deluxePrice", 1.0);
            product.put("image", "apple_juice.jpg");
            product.put("alternateImages", List.of());
            products.add(product);
        }
        String responseBody = new ObjectMapper().writeValueAsString(
                Map.of("status", "success", "data", products));
        AtomicInteger intercepted = new AtomicInteger();
        Route route = Route.matching(request -> request.getUri().contains("/api/Products")
                        || request.getUri().contains("/rest/products/search"))
                .to(() -> request -> {
                    intercepted.incrementAndGet();
                    return new HttpResponse()
                            .setStatus(200)
                            .addHeader("Content-Type", "application/json")
                            .setContent(Contents.utf8String(responseBody));
                });

        try (NetworkInterceptor ignored = new NetworkInterceptor(driver(), route)) {
            HomePage home = new HomePage(driver()).open();
            int renderedCount = home.productCount();
            assertThat(intercepted.get()).isPositive();
            assertThat(renderedCount)
                    .as("the UI should not render all 1,000 products at once")
                    .isBetween(1, 999);

            ((JavascriptExecutor) driver()).executeScript(
                    "window.scrollTo(0, document.body.scrollHeight);");
            assertThat(new HomePage(driver()).productCount()).isLessThan(1000);
        }
    }

    @Test(groups = "performance", description = "Unhandled promise rejection is logged without blanking the SPA")
    @Story("Global rejection handling")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-PF-06")
    public void unhandledRejectionDoesNotBlankApplication() {
        HomePage home = new HomePage(driver()).open();
        Object browserTurnCompleted = ((JavascriptExecutor) driver()).executeAsyncScript(
                "const done = arguments[arguments.length - 1];"
                        + "Promise.reject(new Error('synthetic QA rejection'));"
                        + "setTimeout(() => done(true), 100);");
        assertThat(browserTurnCompleted).isEqualTo(true);
        assertThat(home.isLoaded())
                .as("the SPA remains usable after an unhandled rejection")
                .isTrue();
    }
}
