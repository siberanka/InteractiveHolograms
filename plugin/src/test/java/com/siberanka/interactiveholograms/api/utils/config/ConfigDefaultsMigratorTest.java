package com.siberanka.interactiveholograms.api.utils.config;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigDefaultsMigratorTest {

    @Test
    void extractsOnlyTheCommentedExperimentalSection() throws IOException {
        String defaults = "before\n"
                + "# Advanced global performance controls.\n"
                + "experimental-optimizations:\n"
                + "  enabled: false\n"
                + "  work-distribution: ROUND_ROBIN\n\n"
                + "# Temporary packet damage numbers.\n"
                + "damage-display:\n";

        String section = ConfigDefaultsMigrator.extractExperimentalSection(defaults);

        assertTrue(section.startsWith("# Advanced global performance controls."));
        assertTrue(section.contains("experimental-optimizations:"));
        assertTrue(section.contains("work-distribution: ROUND_ROBIN"));
        assertFalse(section.contains("damage-display:"));
    }

    @Test
    void rejectsBundledDefaultsWithoutStableMarkers() {
        assertThrows(IOException.class,
                () -> ConfigDefaultsMigrator.extractExperimentalSection("experimental-optimizations: {}"));
    }
}
