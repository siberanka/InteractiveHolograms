package com.siberanka.interactiveholograms.api;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExperimentalOptimizationConfigResourceTest {

    @Test
    void bundledConfigContainsEveryDocumentedOptimizationDefault() throws Exception {
        InputStream input = getClass().getClassLoader().getResourceAsStream("config.yml");
        assertNotNull(input);
        YamlConfiguration config;
        try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            config = YamlConfiguration.loadConfiguration(reader);
        }

        ExperimentalOptimizationSettings settings = ExperimentalOptimizationSettings.load(config);
        assertFalse(settings.isEnabled());
        assertTrue(config.contains("experimental-optimizations.work-distribution"));
        assertTrue(config.contains("experimental-optimizations.display-scheduler.max-logical-displays-per-cycle"));
        assertTrue(config.contains("experimental-optimizations.display-scheduler.max-visibility-displays-per-cycle"));
        assertTrue(config.contains("experimental-optimizations.display-scheduler.max-post-processing-displays-per-cycle"));
        assertTrue(config.contains("experimental-optimizations.legacy.visibility-update-interval-ticks"));
        assertTrue(config.contains("experimental-optimizations.packet-hitboxes.synchronization-interval-ticks"));
        assertTrue(config.contains("experimental-optimizations.packet-hitboxes.max-displays-per-cycle"));
        assertTrue(config.contains("experimental-optimizations.model-integrations.synchronization-interval-ticks"));
        assertTrue(config.contains("experimental-optimizations.model-integrations.max-displays-per-cycle"));
        assertTrue(config.contains("experimental-optimizations.model-integrations.catalog-cache-duration-ticks"));
        assertTrue(config.contains("experimental-optimizations.text.formatted-text-cache-size"));
        assertTrue(config.contains("experimental-optimizations.temporary-holograms.max-active-lines"));
        assertEquals("DROP_OLDEST",
                config.getString("experimental-optimizations.temporary-holograms.overflow-policy"));
    }
}
