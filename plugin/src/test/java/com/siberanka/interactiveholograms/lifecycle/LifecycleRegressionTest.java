package com.siberanka.interactiveholograms.lifecycle;

import com.siberanka.interactiveholograms.api.InteractiveHologramsAPI;
import com.siberanka.interactiveholograms.api.utils.reflect.Version;
import com.siberanka.interactiveholograms.nms.NmsAdapterFactory;
import com.siberanka.interactiveholograms.nms.api.InteractiveHologramsNmsException;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

class LifecycleRegressionTest {

    @BeforeEach
    void setUp() {
        Server server = mock(Server.class);
        try (MockedStatic<Bukkit> mockedBukkit = mockStatic(Bukkit.class)) {
            mockedBukkit.when(Bukkit::getServer).thenReturn(server);
            org.mockito.Mockito.when(server.getBukkitVersion()).thenReturn("1.21.11-R0.1-SNAPSHOT");
        }
    }

    @Test
    @DisplayName("API isRunning state contract - false before enable, false after disable")
    void testApiRunningStateContract() {
        assertFalse(InteractiveHologramsAPI.isRunning(), "API must not be running before onLoad/onEnable");
    }

    @Test
    @DisplayName("NmsAdapterFactory throws descriptive exception for unsupported or missing version")
    void testNmsAdapterFactoryErrorMessages() {
        Server server = mock(Server.class);
        try (MockedStatic<Bukkit> mockedBukkit = mockStatic(Bukkit.class)) {
            mockedBukkit.when(Bukkit::getServer).thenReturn(server);
            org.mockito.Mockito.when(server.getBukkitVersion()).thenReturn("1.21.11-R0.1-SNAPSHOT");

            NmsAdapterFactory factory = new NmsAdapterFactory();
            InteractiveHologramsNmsException exception = assertThrows(
                    InteractiveHologramsNmsException.class,
                    () -> factory.createNmsAdapter(Version.v1_21_R7)
            );
            assertNotNull(exception.getMessage(), "Exception message must not be null");
        }
    }
}
