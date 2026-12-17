package io.juiceshop.qa.tests;

import io.juiceshop.qa.core.driver.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Owns the browser lifecycle for every UI test.
 * <p>
 * TestNG runs {@code parallel="methods"} methods on a single test-class instance, so the
 * driver must never be cached in an instance field: it is read from {@link DriverManager}'s
 * thread-local for the calling thread.
 */
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        DriverManager.start();
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser() {
        DriverManager.quit();
    }

    /** The driver bound to the current thread. */
    protected WebDriver driver() {
        return DriverManager.get();
    }
}
