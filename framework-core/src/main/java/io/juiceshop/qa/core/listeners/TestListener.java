package io.juiceshop.qa.core.listeners;

import io.juiceshop.qa.core.driver.DriverManager;
import io.juiceshop.qa.core.report.AllureAttachments;
import io.juiceshop.qa.core.report.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogType;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.stream.Collectors;

/** Structured console logging plus failure diagnostics (screenshot, DOM, console) in Allure. */
public class TestListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        LOG.info("Suite '{}' started", context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("START  {}", describe(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("PASS   {} ({} ms)", describe(result), elapsed(result));
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("SKIP   {}", describe(result));
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        LOG.warn("FLAKY  {}", describe(result));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("FAIL   {} ({} ms)", describe(result), elapsed(result));
        Throwable cause = result.getThrowable();
        if (cause != null) {
            LOG.error("       {}", cause.toString());
        }
        captureDiagnostics(result);
    }

    @Override
    public void onFinish(ITestContext context) {
        LOG.info("Suite '{}' finished: passed={} failed={} skipped={}", context.getName(),
                context.getPassedTests().size(), context.getFailedTests().size(),
                context.getSkippedTests().size());
    }

    private void captureDiagnostics(ITestResult result) {
        if (!DriverManager.isActive()) {
            LOG.warn("No active driver on this thread; skipping diagnostics for {}", describe(result));
            return;
        }
        WebDriver driver = DriverManager.get();
        String label = result.getTestClass().getRealClass().getSimpleName() + "-" + result.getName();
        try {
            byte[] screenshot = ScreenshotUtils.capturePng(driver);
            AllureAttachments.screenshot("Failure screenshot", screenshot);
            ScreenshotUtils.saveToTarget(driver, label);
        } catch (RuntimeException e) {
            LOG.warn("Screenshot capture failed: {}", e.getMessage());
        }
        try {
            AllureAttachments.text("Current URL", driver.getCurrentUrl());
        } catch (RuntimeException ignored) {
            // driver already gone
        }
        try {
            AllureAttachments.text("Browser console", browserConsole(driver));
        } catch (RuntimeException e) {
            LOG.debug("Console log unavailable: {}", e.getMessage());
        }
        try {
            AllureAttachments.html("Page source", driver.getPageSource());
        } catch (RuntimeException ignored) {
            // driver already gone
        }
    }

    private String browserConsole(WebDriver driver) {
        try {
            return driver.manage().logs().get(LogType.BROWSER).getAll().stream()
                    .map(entry -> entry.getLevel() + " | " + entry.getMessage())
                    .collect(Collectors.joining(System.lineSeparator()));
        } catch (RuntimeException e) {
            return "Browser console not available: " + e.getClass().getSimpleName();
        }
    }

    private String describe(ITestResult result) {
        return result.getTestClass().getRealClass().getSimpleName() + "#" + result.getMethod().getMethodName();
    }

    private long elapsed(ITestResult result) {
        return result.getEndMillis() - result.getStartMillis();
    }
}
