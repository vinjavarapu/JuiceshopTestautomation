package io.juiceshop.qa.core.report;

import io.juiceshop.qa.core.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Publishes the effective configuration to the Allure environment panel. */
public final class EnvironmentReporter {

    private static final Logger LOG = LogManager.getLogger(EnvironmentReporter.class);

    private EnvironmentReporter() {
    }

    public static void write() {
        Path resultsDirectory = Path.of(ConfigManager.get("allure.results.dir",
                System.getProperty("allure.results.directory", "target/allure-results")));
        List<String> lines = new ArrayList<>();
        lines.add("Base.URL=" + ConfigManager.get("base.url"));
        lines.add("API.Base.URL=" + ConfigManager.apiBaseUri());
        lines.add("Browser=" + ConfigManager.get("browser", "chrome"));
        lines.add("Headless=" + ConfigManager.get("browser.headless", "true"));
        lines.add("Grid.Enabled=" + ConfigManager.get("grid.enabled", "false"));
        lines.add("Java.Version=" + System.getProperty("java.version"));
        lines.add("Java.Vendor=" + System.getProperty("java.vendor"));
        lines.add("OS=" + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        lines.add("Build=" + ConfigManager.get("build.version", "local"));
        try {
            Files.createDirectories(resultsDirectory);
            Files.write(resultsDirectory.resolve("environment.properties"), lines);
        } catch (IOException e) {
            LOG.warn("Unable to write Allure environment properties: {}", e.getMessage());
        }
    }
}
