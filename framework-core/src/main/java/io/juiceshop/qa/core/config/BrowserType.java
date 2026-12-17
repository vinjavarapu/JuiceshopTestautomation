package io.juiceshop.qa.core.config;

import java.util.Locale;

public enum BrowserType {
    CHROME,
    FIREFOX,
    EDGE,
    SAFARI;

    public static BrowserType from(String raw) {
        String normalized = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "", "chrome", "chromium", "google-chrome" -> CHROME;
            case "firefox", "ff" -> FIREFOX;
            case "edge", "msedge", "microsoft-edge" -> EDGE;
            case "safari" -> SAFARI;
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '" + raw + "'. Supported: chrome, firefox, edge, safari");
        };
    }
}
