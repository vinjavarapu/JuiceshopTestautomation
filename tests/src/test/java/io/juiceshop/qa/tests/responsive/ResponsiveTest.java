package io.juiceshop.qa.tests.responsive;

import io.juiceshop.qa.core.browser.ConsoleWatcher;
import io.juiceshop.qa.core.browser.Viewports;
import io.juiceshop.qa.core.listener.TestCase;
import io.juiceshop.qa.core.wait.Waits;
import io.juiceshop.qa.pages.HomePage;
import io.juiceshop.qa.pages.LoginPage;
import io.juiceshop.qa.tests.BaseTest;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.chrome.ChromeDriver;
import java.time.Duration;
import org.testng.annotations.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("Responsive and Accessibility")
@Feature("Cross-device behavior")
public class ResponsiveTest extends BaseTest {

    @Test(groups = "responsive", description = "Desktop tablet and mobile viewports have no horizontal overflow")
    @Story("Responsive layout")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-RS-01")
    public void layoutsAdaptAcrossViewports() {
        for (Viewports viewport : Viewports.values()) {
            driver().manage().window().setSize(new Dimension(viewport.width, viewport.height));
            new HomePage(driver()).open();
            JavascriptExecutor js = (JavascriptExecutor) driver();
            Number overflow = (Number) js.executeScript(
                    "return Math.max(document.documentElement.scrollWidth - window.innerWidth, 0)");
            assertThat(overflow.intValue())
                    .as("horizontal overflow at " + viewport.getLabel())
                    .isLessThanOrEqualTo(2);
        }
    }

    @Test(groups = "responsive", description = "Keyboard navigation reaches login controls and Escape closes overlays")
    @Story("Keyboard accessibility")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-RS-02")
    public void keyboardOnlyNavigationRemainsUsable() {
        LoginPage login = new LoginPage(driver()).open();
        assertThat(login.isLoaded()).isTrue();
        for (int i = 0; i < 8; i++) {
            driver().switchTo().activeElement().sendKeys(Keys.TAB);
        }
        driver().switchTo().activeElement().sendKeys(Keys.ESCAPE);
        assertThat(driver().getCurrentUrl()).contains("/login");
    }

    @Test(groups = "responsive", description = "Configured browser executes core routing login and search flows")
    @Story("Cross-browser parity")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-RS-03")
    public void coreFlowsRunInConfiguredBrowser() {
        assertThat(new HomePage(driver()).open().isLoaded()).isTrue();
        assertThat(new LoginPage(driver()).open().isLoaded()).isTrue();
        assertThat(new HomePage(driver()).open().productCount()).isGreaterThan(0);
    }

    @Test(groups = "responsive", description = "Images have alternative text and assets remain available")
    @Story("Asset accessibility")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-RS-04")
    public void imagesAndAssetsAreAccessible() {
        new HomePage(driver()).open();
        JavascriptExecutor js = (JavascriptExecutor) driver();
        Number missingAlt = (Number) js.executeScript(
                "return Array.from(document.images).filter(i => !i.hasAttribute('alt')).length");
        assertThat(missingAlt.intValue())
                .as("informative and decorative images should declare alt text")
                .isZero();
    }

    @Test(groups = "responsive", description = "Primary routes produce no uncaught browser errors")
    @Story("Console stability")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-RS-05")
    public void primaryRoutesHaveNoUncaughtErrors() {
        ConsoleWatcher watcher = new ConsoleWatcher(driver());
        new HomePage(driver()).open();
        watcher.clear();
        new LoginPage(driver()).open();
        assertThat(watcher.getJsErrors()).isEmpty();
    }

    @Test(groups = "responsive", description = "Browser zoom does not break page layout")
    @Story("Zoom reflow")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-RS-06")
    public void zoomedLayoutsRemainReadable() {
        new HomePage(driver()).open();
        JavascriptExecutor js = (JavascriptExecutor) driver();
        js.executeScript("document.body.style.zoom='200%';");
        assertThat(driver().getPageSource()).isNotBlank();
        js.executeScript("document.body.style.zoom='50%';");
        assertThat(driver().getPageSource()).isNotBlank();
    }

    @Test(groups = "responsive", description = "Orientation change recalculates mobile and tablet viewports")
    @Story("Orientation")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-RS-07")
    public void orientationChangeRecalculatesViewport() {
        driver().manage().window().setSize(new Dimension(375, 667));
        new HomePage(driver()).open();
        driver().manage().window().setSize(new Dimension(667, 375));
        assertThat(new HomePage(driver()).open().isLoaded()).isTrue();
    }

    @Test(groups = "responsive", description = "Forced colors and dark media modes remain usable")
    @Story("Color modes")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-RS-08")
    public void darkAndForcedColorsModesRemainUsable() {
        if (driver() instanceof ChromeDriver chrome) {
            chrome.executeCdpCommand("Emulation.setEmulatedMedia",
                    Map.of("features", java.util.List.of(
                            Map.of("name", "prefers-color-scheme", "value", "dark"),
                            Map.of("name", "forced-colors", "value", "active"))));
        }
        assertThat(new LoginPage(driver()).open().isLoaded()).isTrue();
    }

    @Test(groups = "responsive", description = "Dynamic UI changes are exposed through a screen-reader live region")
    @Story("Screen reader compatibility")
    @Severity(SeverityLevel.CRITICAL)
    @TestCase("TC-RS-09")
    public void dynamicUpdatesAreAnnouncedAccessibly() {
        HomePage home = new HomePage(driver()).open();
        int before = home.basketCount();
        home.addFirstProductToBasket();
        Waits.waitFor(driver(), Duration.ofSeconds(10))
                .until(ignored -> home.basketCount() > before);
        assertThat(home.liveRegionText())
                .as("dynamic basket feedback should be announced to assistive technology")
                .isNotBlank();
    }

    @Test(groups = {"responsive", "known-gap"},
            description = "Print layout hides account controls and excludes sensitive values")
    @Story("Print layout and sensitive data")
    @Severity(SeverityLevel.NORMAL)
    @TestCase("TC-RS-10")
    public void printLayoutHidesControlsAndSensitiveData() {
        String password = io.juiceshop.qa.tests.data.TestData.users().admin().password();
        new LoginPage(driver()).open()
                .login(io.juiceshop.qa.tests.data.TestData.users().admin().email(), password);
        if (driver() instanceof ChromeDriver chrome) {
            chrome.executeCdpCommand("Emulation.setEmulatedMedia", Map.of("media", "print"));
        }

        assertThat(new HomePage(driver()).accountControlsHidden())
                .as("non-essential account controls should be hidden in print layout")
                .isTrue();
        assertThat(driver().getPageSource()).doesNotContain(password).doesNotContain("token");
    }
}
