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
import org.testng.annotations.Test;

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
}
