package io.juiceshop.qa.core.report;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtils {

    private static final Logger LOG = LogManager.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private ScreenshotUtils() {
    }

    public static byte[] capturePng(WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    public static Path saveToTarget(WebDriver driver, String label) {
        Path directory = Path.of("target", "screenshots");
        try {
            Files.createDirectories(directory);
            Path file = directory.resolve(STAMP.format(LocalDateTime.now()) + "-" + sanitize(label) + ".png");
            Files.write(file, capturePng(driver));
            return file;
        } catch (IOException | RuntimeException e) {
            LOG.warn("Unable to save screenshot for '{}': {}", label, e.getMessage());
            return null;
        }
    }

    private static String sanitize(String label) {
        String cleaned = label.replaceAll("[^A-Za-z0-9._-]", "_");
        return cleaned.length() > 80 ? cleaned.substring(0, 80) : cleaned;
    }
}
