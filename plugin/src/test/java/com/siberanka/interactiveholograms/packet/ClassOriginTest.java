package com.siberanka.interactiveholograms.packet;

import com.siberanka.interactiveholograms.packet.spi.ClassOrigin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClassOriginTest {

    @Test
    void testClassOriginOfSystemClass() {
        ClassOrigin origin = ClassOrigin.of(String.class);
        assertNotNull(origin);
        assertEquals("java.lang.String", origin.getClassName());
        assertNotNull(origin.getClassLoaderName());
        assertNotNull(origin.toString());
    }

    @Test
    void testClassOriginOfNull() {
        ClassOrigin origin = ClassOrigin.of(null);
        assertNotNull(origin);
        assertEquals("null", origin.getClassName());
    }

    @Test
    void testClassOriginOfCustomClass() {
        ClassOrigin origin = ClassOrigin.of(PacketRuntime.class);
        assertNotNull(origin);
        assertEquals("com.siberanka.interactiveholograms.packet.PacketRuntime", origin.getClassName());
        assertNotNull(origin.getCodeSourceLocation());
    }
}
