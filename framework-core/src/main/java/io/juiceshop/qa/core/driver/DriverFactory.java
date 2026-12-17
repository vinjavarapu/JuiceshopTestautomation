package io.juiceshop.qa.core.driver;

import io.juiceshop.qa.core.config.BrowserType;
import io.juiceshop.qa.core.config.ConfigManager;
import io.juiceshop.qa.core.config.Timeouts;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/**
 * Builds {@link WebDriver} instances. Driver binaries are resolved by Selenium Manager
 * (bundled with Selenium 4.11+), so no WebDriverManager dependency is required.
 */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static WebDriver create() {
        BrowserType browser = BrowserType.from(ConfigManager.get("browser", "chrome"));
        boolean headless = ConfigManager.getBoolean("browser.headless", true);
        boolean remote = ConfigManager.getBoolean("grid.enabled", false);
        LOG.info("Creating {} driver (headless={}, remote={})", browser, headless, remote);

        MutableCapabilities options = optionsFor(browser, headless);
        WebDriver driver = remote ? remoteDriver(options) : localDriver(browser, options);

        applyTimeouts(driver);
        applyWindowSize(driver);
        LOG.info("Driver ready: {}", ((RemoteWebDriver) driver).getSessionId());
        return driver;
    }

    private static MutableCapabilities optionsFor(BrowserType browser, boolean headless) {
        return switch (browser) {
            case CHROME -> chromiumLike(new ChromeOptions(), headless);
            case EDGE -> chromiumLike(new EdgeOptions(), headless);
            case FIREFOX -> firefoxOptions(headless);
            case SAFARI -> new SafariOptions();
        };
    }

    private static MutableCapabilities chromiumLike(org.openqa.selenium.chromium.ChromiumOptions<?> options,
                                                    boolean headless) {
        if (headless) {
            options.addArguments("--headless");
        }
        options.addArguments(
                "--window-size=" + windowWidth() + "," + windowHeight(),
                "--disable-gpu",
                "--disable-search-engine-choice-screen",
                "--remote-allow-origins=*",
                "--disable-notifications",
                "--lang=en-US");
        if (ConfigManager.getBoolean("browser.no-sandbox", false)) {
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        }
        ConfigManager.getList("browser.args.extra", "").forEach(options::addArguments);

        String binary = ConfigManager.get("browser.binary", "");
        if (!binary.isBlank()) {
            options.setBinary(binary);
        }

        Map<String, Object> preferences = new HashMap<>();
        preferences.put("credentials_enable_service", false);
        preferences.put("profile.password_manager_enabled", false);
        preferences.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", preferences);
        return (MutableCapabilities) options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        var options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=" + windowWidth(), "--height=" + windowHeight());
        ConfigManager.getList("browser.args.extra", "").forEach(options::addArguments);
        String binary = ConfigManager.get("browser.binary", "");
        if (!binary.isBlank()) {
            options.setBinary(binary);
        }
        return options;
    }

    private static WebDriver localDriver(BrowserType browser, MutableCapabilities options) {
        return switch (browser) {
            case CHROME -> new ChromeDriver((ChromeOptions) options);
            case EDGE -> new EdgeDriver((EdgeOptions) options);
            case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
            case SAFARI -> new SafariDriver((SafariOptions) options);
        };
    }

    private static WebDriver remoteDriver(MutableCapabilities options) {
        String gridUrl = ConfigManager.get("grid.url", "http://localhost:4444");
        try {
            LOG.info("Connecting to Selenium Grid at {}", gridUrl);
            return new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Invalid grid.url: " + gridUrl, e);
        }
    }

    private static void applyTimeouts(WebDriver driver) {
        Timeouts timeouts = Timeouts.fromConfiguration();
        driver.manage().timeouts()
                .pageLoadTimeout(timeouts.pageLoad())
                .scriptTimeout(timeouts.script())
                .implicitlyWait(timeouts.implicit());
    }

    private static void applyWindowSize(WebDriver driver) {
        try {
            driver.manage().window().setSize(new Dimension(windowWidth(), windowHeight()));
        } catch (RuntimeException e) {
            LOG.debug("Unable to resize window: {}", e.getMessage());
        }
    }

    private static int windowWidth() {
        return ConfigManager.getInt("browser.window.width", 1600);
    }

    private static int windowHeight() {
        return ConfigManager.getInt("browser.window.height", 900);
    }
}
