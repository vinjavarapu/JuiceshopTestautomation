package io.juiceshop.qa.core.browser;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Monitors browser console for JS errors, warnings, and failed resource loads. */
public class ConsoleWatcher {

    private final WebDriver driver;

    public ConsoleWatcher(WebDriver driver) {
        this.driver = driver;
        installTracking();
    }

    private void installTracking() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript(
                "window.__failedAssets = [];" +
                        "window.__uncaughtErrors = [];" +
                        "window.addEventListener('error', (e) => window.__uncaughtErrors.push(e.message));" +
                        "window.addEventListener('unhandledrejection', (e) => window.__uncaughtErrors.push('Unhandled: ' + e.reason));"
        );
        js.executeScript(
                "new MutationObserver((mutations) => {" +
                        "  mutations.forEach((m) => {" +
                        "    m.addedNodes.forEach((node) => {" +
                        "      if (node.tagName === 'IMG' || node.tagName === 'SCRIPT' || node.tagName === 'LINK') {" +
                        "        if (node.onerror) return;" +
                        "        node.addEventListener('error', () => {" +
                        "          window.__failedAssets.push(node.src || node.href);" +
                        "        });" +
                        "      }" +
                        "    });" +
                        "  });" +
                        "}).observe(document, { subtree: true, childList: true });"
        );
    }

    public List<String> getJsErrors() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        @SuppressWarnings("unchecked")
        List<Object> errors = (List<Object>) js.executeScript("return window.__uncaughtErrors || [];");
        return errors.stream().map(Object::toString).collect(Collectors.toList());
    }

    public List<String> getFailedAssets() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        @SuppressWarnings("unchecked")
        List<Object> failed = (List<Object>) js.executeScript("return window.__failedAssets || [];");
        return failed.stream().map(Object::toString).collect(Collectors.toList());
    }

    public List<String> getBrowserLogs() {
        try {
            List<LogEntry> logs = driver.manage().logs().get(LogType.BROWSER).getAll();
            return logs.stream()
                    .filter(log -> log.getLevel().toString().contains("SEVERE") || log.getLevel().toString().contains("WARNING"))
                    .map(LogEntry::getMessage)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public List<String> getAllErrors() {
        List<String> all = new ArrayList<>(getJsErrors());
        all.addAll(getBrowserLogs());
        all.addAll(getFailedAssets().stream()
                .map(a -> "Failed asset: " + a)
                .collect(Collectors.toList()));
        return all;
    }

    public void clear() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.__uncaughtErrors = []; window.__failedAssets = [];");
    }
}
