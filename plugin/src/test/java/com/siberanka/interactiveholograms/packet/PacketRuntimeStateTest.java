package com.siberanka.interactiveholograms.packet;

import com.siberanka.interactiveholograms.packet.external.ExternalPacketEventsBackend;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PacketRuntimeStateTest {

    @Test
    void testStateTransitionsForEmbeddedMode() {
        Plugin plugin = mock(Plugin.class);
        when(plugin.getLogger()).thenReturn(java.util.logging.Logger.getGlobal());

        PacketRuntime runtime = new PacketRuntime(plugin);
        assertEquals(PacketRuntimeState.NEW, runtime.getState());

        runtime.onLoad();
        assertNotNull(runtime.getTransport());

        runtime.onEnable();
        assertFalse(runtime.getState() == PacketRuntimeState.NEW);

        runtime.onDisable();
        assertEquals(PacketRuntimeState.TERMINATED, runtime.getState());
    }

    @Test
    void testExternalBackendBridge() {
        ExternalPacketEventsBackend backend = new ExternalPacketEventsBackend();
        assertNotNull(backend.getVersionString());
    }
}
