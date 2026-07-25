package com.siberanka.interactiveholograms.packet;

import com.siberanka.interactiveholograms.packet.spi.PacketEventsVersion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PacketEventsVersionTest {

    @Test
    void testStandardVersionParsing() {
        PacketEventsVersion v = PacketEventsVersion.parse("2.12.1");
        assertEquals(2, v.getMajor());
        assertEquals(12, v.getMinor());
        assertEquals(1, v.getPatch());
        assertFalse(v.isDev());
        assertFalse(v.isUnknown());
        assertTrue(v.isAtLeast(2, 12, 0));
        assertTrue(v.isAtLeast(2, 12, 1));
        assertFalse(v.isAtLeast(2, 13, 0));
    }

    @Test
    void testPrefixedVersion() {
        PacketEventsVersion v = PacketEventsVersion.parse("v2.13.0");
        assertEquals(2, v.getMajor());
        assertEquals(13, v.getMinor());
        assertEquals(0, v.getPatch());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "2.13.0-SNAPSHOT",
            "2.13.0-dev",
            "2.13.0+build.123",
            "2.13.0-SNAPSHOT+gitabcdef",
            "2.13.0-20260725.012345-5"
    })
    void testDevBuildVersionStrings(String raw) {
        PacketEventsVersion v = PacketEventsVersion.parse(raw);
        assertEquals(2, v.getMajor());
        assertEquals(13, v.getMinor());
        assertTrue(v.isDev());
        assertFalse(v.isUnknown());
    }

    @ParameterizedTest
    @ValueSource(strings = {"git-abcdef", "unknown", "", "   "})
    void testUnknownOrNonSemverStrings(String raw) {
        PacketEventsVersion v = PacketEventsVersion.parse(raw);
        assertNotNull(v.getRawVersion());
        // Must never throw exception
    }
}
