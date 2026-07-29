package com.siberanka.interactiveholograms.api;

import org.bukkit.configuration.ConfigurationSection;

import java.util.Locale;

/**
 * Validated global performance controls which preserve legacy behavior while
 * the experimental master switch is disabled.
 */
public final class ExperimentalOptimizationSettings {

    static final int LEGACY_LOGICAL_INTERVAL_TICKS = 1;
    static final int LEGACY_VISIBILITY_INTERVAL_TICKS = 20;
    static final int LEGACY_POST_PROCESSING_INTERVAL_TICKS = 1;
    static final int LEGACY_WORK_BUDGET = 5_000;
    static final int LEGACY_HITBOX_INTERVAL_TICKS = 10;
    static final int LEGACY_MODEL_INTERVAL_TICKS = 10;
    static final int LEGACY_MODEL_CATALOG_CACHE_TICKS = 100;
    static final int LEGACY_TEXT_CACHE_SIZE = 2_000;

    private final boolean enabled;
    private final WorkDistribution workDistribution;
    private final int logicalIntervalTicks;
    private final int visibilityIntervalTicks;
    private final int postProcessingIntervalTicks;
    private final int logicalWorkBudget;
    private final int visibilityWorkBudget;
    private final int postProcessingWorkBudget;
    private final int legacyVisibilityIntervalTicks;
    private final int hitboxSynchronizationIntervalTicks;
    private final int hitboxWorkBudget;
    private final int modelSynchronizationIntervalTicks;
    private final int modelWorkBudget;
    private final int modelCatalogCacheTicks;
    private final int formattedTextCacheSize;
    private final int maximumTemporaryLines;
    private final TemporaryOverflowPolicy temporaryOverflowPolicy;

    private ExperimentalOptimizationSettings(ConfigurationSection config) {
        this.enabled = config != null && config.getBoolean("enabled", false);
        this.workDistribution = parseEnum(
                config, "work-distribution", WorkDistribution.ROUND_ROBIN, WorkDistribution.class);
        this.logicalIntervalTicks = bounded(config, "display-scheduler.logical-update-interval-ticks", 1, 1, 200);
        this.visibilityIntervalTicks = bounded(config, "display-scheduler.visibility-update-interval-ticks", 20, 1, 1_200);
        this.postProcessingIntervalTicks = bounded(config, "display-scheduler.post-processing-interval-ticks", 1, 1, 200);
        this.logicalWorkBudget = bounded(config, "display-scheduler.max-logical-displays-per-cycle", 5_000, 1, 100_000);
        this.visibilityWorkBudget = bounded(config, "display-scheduler.max-visibility-displays-per-cycle", 5_000, 1, 100_000);
        this.postProcessingWorkBudget = bounded(config, "display-scheduler.max-post-processing-displays-per-cycle", 5_000, 1, 100_000);
        this.legacyVisibilityIntervalTicks = bounded(config, "legacy.visibility-update-interval-ticks", 20, 1, 1_200);
        this.hitboxSynchronizationIntervalTicks = bounded(config, "packet-hitboxes.synchronization-interval-ticks", 10, 1, 1_200);
        this.hitboxWorkBudget = bounded(config, "packet-hitboxes.max-displays-per-cycle", 5_000, 1, 100_000);
        this.modelSynchronizationIntervalTicks = bounded(config, "model-integrations.synchronization-interval-ticks", 10, 1, 1_200);
        this.modelWorkBudget = bounded(config, "model-integrations.max-displays-per-cycle", 5_000, 1, 100_000);
        this.modelCatalogCacheTicks = bounded(config, "model-integrations.catalog-cache-duration-ticks", 100, 1, 72_000);
        this.formattedTextCacheSize = bounded(config, "text.formatted-text-cache-size", 2_000, 16, 100_000);
        this.maximumTemporaryLines = bounded(config, "temporary-holograms.max-active-lines", 512, 1, 100_000);
        this.temporaryOverflowPolicy = parseEnum(
                config, "temporary-holograms.overflow-policy",
                TemporaryOverflowPolicy.DROP_OLDEST, TemporaryOverflowPolicy.class);
    }

    public static ExperimentalOptimizationSettings load(ConfigurationSection root) {
        return new ExperimentalOptimizationSettings(
                root == null ? null : root.getConfigurationSection("experimental-optimizations"));
    }

    public boolean isEnabled() {
        return enabled;
    }

    public WorkDistribution getWorkDistribution() {
        return enabled ? workDistribution : WorkDistribution.SEQUENTIAL;
    }

    public int getLogicalIntervalTicks() {
        return enabled ? logicalIntervalTicks : LEGACY_LOGICAL_INTERVAL_TICKS;
    }

    public int getVisibilityIntervalTicks() {
        return enabled ? visibilityIntervalTicks : LEGACY_VISIBILITY_INTERVAL_TICKS;
    }

    public int getPostProcessingIntervalTicks() {
        return enabled ? postProcessingIntervalTicks : LEGACY_POST_PROCESSING_INTERVAL_TICKS;
    }

    public int getLogicalWorkBudget() {
        return enabled ? logicalWorkBudget : LEGACY_WORK_BUDGET;
    }

    public int getVisibilityWorkBudget() {
        return enabled ? visibilityWorkBudget : LEGACY_WORK_BUDGET;
    }

    public int getPostProcessingWorkBudget() {
        return enabled ? postProcessingWorkBudget : LEGACY_WORK_BUDGET;
    }

    public int getLegacyVisibilityIntervalTicks() {
        return enabled ? legacyVisibilityIntervalTicks : LEGACY_VISIBILITY_INTERVAL_TICKS;
    }

    public int getHitboxSynchronizationIntervalTicks() {
        return enabled ? hitboxSynchronizationIntervalTicks : LEGACY_HITBOX_INTERVAL_TICKS;
    }

    public int getHitboxWorkBudget() {
        return enabled ? hitboxWorkBudget : Integer.MAX_VALUE;
    }

    public int getModelSynchronizationIntervalTicks() {
        return enabled ? modelSynchronizationIntervalTicks : LEGACY_MODEL_INTERVAL_TICKS;
    }

    public int getModelWorkBudget() {
        return enabled ? modelWorkBudget : Integer.MAX_VALUE;
    }

    public int getModelCatalogCacheTicks() {
        return enabled ? modelCatalogCacheTicks : LEGACY_MODEL_CATALOG_CACHE_TICKS;
    }

    public int getFormattedTextCacheSize() {
        return enabled ? formattedTextCacheSize : LEGACY_TEXT_CACHE_SIZE;
    }

    public int getMaximumTemporaryLines() {
        return enabled ? maximumTemporaryLines : Integer.MAX_VALUE;
    }

    public TemporaryOverflowPolicy getTemporaryOverflowPolicy() {
        return enabled ? temporaryOverflowPolicy : TemporaryOverflowPolicy.UNLIMITED;
    }

    private static int bounded(ConfigurationSection config, String path, int fallback, int minimum, int maximum) {
        int value = config == null ? fallback : config.getInt(path, fallback);
        return Math.max(minimum, Math.min(maximum, value));
    }

    private static <E extends Enum<E>> E parseEnum(
            ConfigurationSection config, String path, E fallback, Class<E> type) {
        String raw = config == null ? null : config.getString(path);
        if (raw == null) {
            return fallback;
        }
        try {
            return Enum.valueOf(type, raw.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }

    public enum WorkDistribution {
        ROUND_ROBIN,
        SEQUENTIAL
    }

    public enum TemporaryOverflowPolicy {
        UNLIMITED,
        DROP_OLDEST,
        DROP_NEWEST
    }
}
