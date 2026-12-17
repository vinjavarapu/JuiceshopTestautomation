package io.juiceshop.qa.core.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.TreeMap;

/**
 * Layered configuration. Resolution order for every key:
 * <ol>
 *   <li>JVM system property ({@code -Dbase.url=...})</li>
 *   <li>Environment variable in upper-snake form ({@code BASE_URL})</li>
 *   <li>{@code config.properties} on the classpath</li>
 * </ol>
 */
public final class ConfigManager {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties FILE_PROPERTIES = load();

    private ConfigManager() {
    }

    private static Properties load() {
        var properties = new Properties();
        try (InputStream in = ConfigManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read " + CONFIG_FILE, e);
        }
        return properties;
    }

    public static String get(String key) {
        String value = get(key, null);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required configuration key: " + key);
        }
        return value;
    }

    public static String get(String key, String fallback) {
        String fromSystemProperty = System.getProperty(key);
        if (isSet(fromSystemProperty)) {
            return fromSystemProperty.trim();
        }
        String fromEnvironment = System.getenv(toEnvironmentKey(key));
        if (isSet(fromEnvironment)) {
            return fromEnvironment.trim();
        }
        String fromFile = FILE_PROPERTIES.getProperty(key);
        return isSet(fromFile) ? fromFile.trim() : fallback;
    }

    public static int getInt(String key, int fallback) {
        return Integer.parseInt(get(key, String.valueOf(fallback)));
    }

    public static long getLong(String key, long fallback) {
        return Long.parseLong(get(key, String.valueOf(fallback)));
    }

    public static boolean getBoolean(String key, boolean fallback) {
        return Boolean.parseBoolean(get(key, String.valueOf(fallback)));
    }

    public static List<String> getList(String key, String fallback) {
        String raw = get(key, fallback);
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    public static URI baseUri() {
        return URI.create(get("base.url"));
    }

    public static URI apiBaseUri() {
        return URI.create(get("api.base.url", get("base.url")));
    }

    /** Effective configuration, useful for the Allure environment panel. */
    public static TreeMap<String, String> snapshot() {
        var snapshot = new TreeMap<String, String>();
        for (String key : FILE_PROPERTIES.stringPropertyNames()) {
            snapshot.put(key, get(key, ""));
        }
        for (String key : List.of("base.url", "browser", "browser.headless", "grid.enabled", "retry.count")) {
            snapshot.put(key, get(key, ""));
        }
        return snapshot;
    }

    private static boolean isSet(String value) {
        return value != null && !value.isBlank();
    }

    private static String toEnvironmentKey(String key) {
        return key.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
    }
}
