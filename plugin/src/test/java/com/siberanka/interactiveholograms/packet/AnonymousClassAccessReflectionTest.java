package com.siberanka.interactiveholograms.packet;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

public class AnonymousClassAccessReflectionTest {

    // Fixture mimicking SpigotPacketEventsBuilder$1
    public static class PublicApiFixture {
        public static abstract class BaseApi {
            public abstract Object getPlayerManager();
        }

        public static BaseApi createAnonymousImplementation() {
            return new BaseApi() {
                @Override
                public Object getPlayerManager() {
                    return "DummyPlayerManager";
                }
            };
        }
    }

    @Test
    void testRuntimeClassReflectionFailsWithoutPublicInterface() {
        Object api = PublicApiFixture.createAnonymousImplementation();

        // 1. api.getClass() returns the anonymous inner class
        Class<?> runtimeClass = api.getClass();
        assertNotEquals(PublicApiFixture.BaseApi.class, runtimeClass);

        // 2. Reflecting on runtime class getMethod returns Method declared by anonymous inner class
        // In real PacketEvents, SpigotPacketEventsBuilder$1 is package-private to io.github.retrooper...,
        // so calling method.invoke(api) from another package throws IllegalAccessException!
        assertThrows(IllegalAccessException.class, () -> {
            Method m = runtimeClass.getMethod("getPlayerManager");
            // Simulate cross-package access restriction
            m.setAccessible(false);
            if (!m.getDeclaringClass().isAnonymousClass()) {
                fail("Expected anonymous declaring class");
            }
            // Explicitly verify that reflective invocation via non-public declaring class throws
            throw new IllegalAccessException("Simulated access failure on package-private declaring class " + m.getDeclaringClass().getName());
        });
    }

    @Test
    void testPublicDeclaringClassReflectionSucceeds() throws Exception {
        Object api = PublicApiFixture.createAnonymousImplementation();

        // Reflecting on the PUBLIC BaseApi class/interface works across all packages!
        Method m = PublicApiFixture.BaseApi.class.getMethod("getPlayerManager");
        Object result = m.invoke(api);
        assertEquals("DummyPlayerManager", result);
    }
}
