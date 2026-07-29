package com.siberanka.interactiveholograms.packet;

import com.siberanka.interactiveholograms.packet.spi.ExternalPacketEventsProbeResult;
import com.siberanka.interactiveholograms.packet.spi.PacketTransport;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PacketRuntimeTest {

    @Test
    void failsClosedWhenExternalPacketEventsIsMissing() {
        Plugin plugin = plugin();
        PacketRuntime runtime = new PacketRuntime(
                plugin,
                ExternalPacketEventsProbeResult::absent,
                () -> {
                    throw new AssertionError("Transport must not be created without PacketEvents.");
                });

        runtime.onLoad();
        runtime.onEnable();

        assertEquals(PacketRuntimeState.FAILED_EXTERNAL_MISSING, runtime.getState());
        assertFalse(runtime.isRunning());
        assertNull(runtime.getTransport());
    }

    @Test
    void startsOnlyTheExternalTransportWhenCapabilitiesAreReady() {
        Plugin plugin = plugin();
        PacketTransport transport = mock(PacketTransport.class);
        PacketRuntime runtime = new PacketRuntime(
                plugin,
                () -> ExternalPacketEventsProbeResult.ready("packetevents", "2.13.1-SNAPSHOT", null),
                () -> transport);

        runtime.onLoad();
        runtime.onEnable();

        assertEquals(PacketRuntimeState.RUNNING_EXTERNAL, runtime.getState());
        assertTrue(runtime.isRunning());
        assertSame(transport, runtime.getTransport());
        verify(transport).onLoad();
        verify(transport).onEnable();

        runtime.onDisable();
        verify(transport).onDisable();
        assertEquals(PacketRuntimeState.TERMINATED, runtime.getState());
    }

    private Plugin plugin() {
        Plugin plugin = mock(Plugin.class);
        when(plugin.getLogger()).thenReturn(java.util.logging.Logger.getGlobal());
        return plugin;
    }
}
