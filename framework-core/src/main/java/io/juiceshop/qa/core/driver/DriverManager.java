package io.juiceshop.qa.core.driver;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

/**
 * Binds one {@link WebDriver} per thread so TestNG can run suites in parallel.
 * Always pair {@link #start()} with {@link #quit()} in a finally block.
 */
public final class DriverManager {

    private static final Logger LOG = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void start() {
        if (DRIVER.get() != null) {
            quit();
        }
        DRIVER.set(DriverFactory.create());
    }

    public static WebDriver get() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "No WebDriver bound to thread '" + Thread.currentThread().getName() + "'. Call DriverManager.start() first.");
        }
        return driver;
    }

    public static boolean isActive() {
        return DRIVER.get() != null;
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
        } catch (RuntimeException e) {
            LOG.warn("Error while quitting driver: {}", e.getMessage());
        } finally {
            DRIVER.remove();
        }
    }
}
