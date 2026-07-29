package com.siberanka.interactiveholograms.api;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExperimentalOptimizationSettingsTest {

    @Test
    void disabledMasterSwitchPreservesProductionDefaults() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("experimental-optimizations.enabled", false);
        config.set("experimental-optimizations.display-scheduler.visibility-update-interval-ticks", 900);
        config.set("experimental-optimizations.temporary-holograms.max-active-lines", 1);

        ExperimentalOptimizationSettings settings = ExperimentalOptimizationSettings.load(config);

        assertFalse(settings.isEnabled());
        assertEquals(20, settings.getVisibilityIntervalTicks());
        assertEquals(Integer.MAX_VALUE, settings.getMaximumTemporaryLines());
        assertEquals(ExperimentalOptimizationSettings.WorkDistribution.SEQUENTIAL,
                settings.getWorkDistribution());
        assertEquals(ExperimentalOptimizationSettings.TemporaryOverflowPolicy.UNLIMITED,
                settings.getTemporaryOverflowPolicy());
    }

    @Test
    void enabledSettingsAreBoundedAndStringOptionsAreCaseInsensitive() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("experimental-optimizations.enabled", true);
        config.set("experimental-optimizations.work-distribution", "round-robin");
        config.set("experimental-optimizations.display-scheduler.logical-update-interval-ticks", 0);
        config.set("experimental-optimizations.display-scheduler.max-logical-displays-per-cycle", 200_000);
        config.set("experimental-optimizations.model-integrations.catalog-cache-duration-ticks", 600);
        config.set("experimental-optimizations.text.formatted-text-cache-size", 8);
        config.set("experimental-optimizations.temporary-holograms.max-active-lines", 64);
        config.set("experimental-optimizations.temporary-holograms.overflow-policy", "drop-newest");

        ExperimentalOptimizationSettings settings = ExperimentalOptimizationSettings.load(config);

        assertTrue(settings.isEnabled());
        assertEquals(ExperimentalOptimizationSettings.WorkDistribution.ROUND_ROBIN,
                settings.getWorkDistribution());
        assertEquals(1, settings.getLogicalIntervalTicks());
        assertEquals(100_000, settings.getLogicalWorkBudget());
        assertEquals(600, settings.getModelCatalogCacheTicks());
        assertEquals(16, settings.getFormattedTextCacheSize());
        assertEquals(64, settings.getMaximumTemporaryLines());
        assertEquals(ExperimentalOptimizationSettings.TemporaryOverflowPolicy.DROP_NEWEST,
                settings.getTemporaryOverflowPolicy());
    }

    @Test
    void malformedStringOptionsFallBackSafely() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("experimental-optimizations.enabled", true);
        config.set("experimental-optimizations.work-distribution", "fastest-possible");
        config.set("experimental-optimizations.temporary-holograms.overflow-policy", "delete-everything");

        ExperimentalOptimizationSettings settings = ExperimentalOptimizationSettings.load(config);

        assertEquals(ExperimentalOptimizationSettings.WorkDistribution.ROUND_ROBIN,
                settings.getWorkDistribution());
        assertEquals(ExperimentalOptimizationSettings.TemporaryOverflowPolicy.DROP_OLDEST,
                settings.getTemporaryOverflowPolicy());
    }
}
