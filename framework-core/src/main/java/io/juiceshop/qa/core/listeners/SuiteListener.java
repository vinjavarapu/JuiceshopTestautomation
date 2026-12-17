package io.juiceshop.qa.core.listeners;

import io.juiceshop.qa.core.config.ConfigManager;
import io.juiceshop.qa.core.report.EnvironmentReporter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ISuiteResult;

public class SuiteListener implements ISuiteListener {

    private static final Logger LOG = LogManager.getLogger(SuiteListener.class);

    @Override
    public void onStart(ISuite suite) {
        EnvironmentReporter.write();
        LOG.info("=".repeat(78));
        LOG.info("Suite     : {}", suite.getName());
        LOG.info("Target    : {}", ConfigManager.get("base.url"));
        LOG.info("Browser   : {} (headless={})", ConfigManager.get("browser", "chrome"),
                ConfigManager.get("browser.headless", "true"));
        LOG.info("Grid      : {}", ConfigManager.get("grid.enabled", "false"));
        LOG.info("Java      : {}", System.getProperty("java.version"));
        LOG.info("=".repeat(78));
    }

    @Override
    public void onFinish(ISuite suite) {
        int passed = 0;
        int failed = 0;
        int skipped = 0;
        for (ISuiteResult result : suite.getResults().values()) {
            var context = result.getTestContext();
            passed += context.getPassedTests().size();
            failed += context.getFailedTests().size();
            skipped += context.getSkippedTests().size();
        }
        LOG.info("=".repeat(78));
        LOG.info("Suite '{}' complete -> passed={} failed={} skipped={}", suite.getName(), passed, failed, skipped);
        LOG.info("=".repeat(78));
    }
}
