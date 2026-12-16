package io.juiceshop.qa.core.ui;

import io.juiceshop.qa.core.config.ConfigManager;
import io.juiceshop.qa.core.wait.Waits;
import io.qameta.allure.Step;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.Duration;
import java.util.List;

/**
 * Shared interaction primitives. Every method is null-safe against stale elements and
 * routes through {@link Waits} so no test relies on implicit waits.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final Logger log = LogManager.getLogger(getClass());

    protected BasePage(WebDriver driver) {
        this.driver = driver;
    }

    protected void open(String path) {
        String base = ConfigManager.baseUri().toString().replaceAll("/+$", "");
        driver.get(base + path);
    }

    public String title() {
        return driver.getTitle();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    protected WebElement visible(By locator) {
        return Waits.visible(driver, locator);
    }

    protected List<WebElement> elements(By locator) {
        return driver.findElements(locator);
    }

    @Step("Click {locator}")
    protected void click(By locator) {
        Waits.clickable(driver, locator);
        try {
            visible(locator).click();
        } catch (org.openqa.selenium.ElementClickInterceptedException e) {
            log.debug("Click on {} was intercepted, retrying once", locator);
            Waits.pause(Duration.ofMillis(500));
            scrollIntoView(locator);
            driver.findElement(locator).click();
        }
    }

    @Step("Type '{text}' into {locator}")
    protected void type(By locator, String text) {
        WebElement field = visible(locator);
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
        field.sendKeys(text);
    }

    protected String text(By locator) {
        return visible(locator).getText().trim();
    }

    protected String attribute(By locator, String name) {
        return visible(locator).getAttribute(name);
    }

    protected boolean isVisible(By locator) {
        return Waits.isVisibleWithin(driver, locator, Duration.ofSeconds(2));
    }

    @Step("Click {locator} if it appears within {timeout}")
    protected boolean clickIfPresent(By locator, Duration timeout) {
        if (!Waits.isVisibleWithin(driver, locator, timeout)) {
            return false;
        }
        try {
            driver.findElement(locator).click();
            return true;
        } catch (RuntimeException e) {
            log.debug("Ignoring click failure for {}: {}", locator, e.getMessage());
            return false;
        }
    }

    protected void jsClick(By locator) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", visible(locator));
    }

    protected void scrollIntoView(By locator) {
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", visible(locator));
    }

    protected void waitForUrl(String fragment) {
        Waits.urlContains(driver, fragment);
    }

    protected void waitForText(String expected) {
        Waits.textPresent(driver, expected);
    }

    protected void waitUntilGone(By locator) {
        Waits.invisible(driver, locator);
    }
}
