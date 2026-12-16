package io.juiceshop.qa.core.listeners;

import io.juiceshop.qa.core.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Re-runs a failing test up to {@code retry.count} times (0 disables retries). */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOG = LogManager.getLogger(RetryAnalyzer.class);
    private static final int MAX_RETRIES = ConfigManager.getInt("retry.count", 0);

    private int attempts;

    @Override
    public boolean retry(ITestResult result) {
        if (attempts >= MAX_RETRIES) {
            return false;
        }
        attempts++;
        LOG.warn("Retrying {}.{} (attempt {}/{})", result.getTestClass().getRealClass().getSimpleName(),
                result.getName(), attempts, MAX_RETRIES);
        return true;
    }
}
