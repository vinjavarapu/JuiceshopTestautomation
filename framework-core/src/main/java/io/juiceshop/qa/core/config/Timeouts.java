package io.juiceshop.qa.core.config;

import java.time.Duration;

public record Timeouts(Duration explicit, Duration pageLoad, Duration script, Duration implicit) {

    public static Timeouts fromConfiguration() {
        return new Timeouts(
                Duration.ofSeconds(ConfigManager.getLong("timeouts.explicit", 15)),
                Duration.ofSeconds(ConfigManager.getLong("timeouts.page-load", 45)),
                Duration.ofSeconds(ConfigManager.getLong("timeouts.script", 30)),
                Duration.ofSeconds(ConfigManager.getLong("timeouts.implicit", 0)));
    }

    public static Timeouts shortProbe() {
        return new Timeouts(Duration.ofSeconds(2), Duration.ofSeconds(2), Duration.ofSeconds(2), Duration.ZERO);
    }
}
