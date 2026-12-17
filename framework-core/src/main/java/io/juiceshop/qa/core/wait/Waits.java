package io.juiceshop.qa.core.wait;

import io.juiceshop.qa.core.config.Timeouts;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public final class Waits {

    private Waits() {
    }

    public static WebDriverWait standard(WebDriver driver) {
        return waitFor(driver, Timeouts.fromConfiguration().explicit());
    }

    public static WebDriverWait waitFor(WebDriver driver, Duration timeout) {
        WebDriverWait wait = new WebDriverWait(driver, timeout);
        wait.pollingEvery(Duration.ofMillis(150));
        wait.ignoring(org.openqa.selenium.StaleElementReferenceException.class);
        return wait;
    }

    public static WebElement visible(WebDriver driver, By locator) {
        return standard(driver).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement present(WebDriver driver, By locator) {
        return standard(driver).until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public static List<WebElement> allVisible(WebDriver driver, By locator) {
        return standard(driver).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public static void invisible(WebDriver driver, By locator) {
        standard(driver).until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static void clickable(WebDriver driver, By locator) {
        standard(driver).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static void urlContains(WebDriver driver, String fragment) {
        standard(driver).until(ExpectedConditions.urlContains(fragment));
    }

    public static void textPresent(WebDriver driver, String text) {
        standard(driver).until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//*[contains(normalize-space(.), " + xpathLiteral(text) + ")]")));
    }

    public static void attributeContains(WebDriver driver, By locator, String attribute, String value) {
        standard(driver).until(ExpectedConditions.attributeContains(locator, attribute, value));
    }

    public static boolean isPresentNow(WebDriver driver, By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    public static boolean isVisibleWithin(WebDriver driver, By locator, Duration timeout) {
        try {
            waitFor(driver, timeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public static void pause(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        return "\"" + value + "\"";
    }
}
