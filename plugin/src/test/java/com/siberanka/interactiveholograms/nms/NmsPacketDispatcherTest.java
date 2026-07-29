package com.siberanka.interactiveholograms.nms;

import com.siberanka.interactiveholograms.nms.api.packet.NmsPacketDispatcher;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class NmsPacketDispatcherTest {

    private NmsPacketDispatcher.Sender installedSender;

    @AfterEach
    void tearDown() {
        if (installedSender != null) {
            NmsPacketDispatcher.uninstall(installedSender);
        }
    }

    @Test
    void failsClosedWithoutPacketEventsSender() {
        assertFalse(NmsPacketDispatcher.isInstalled());
        assertThrows(IllegalStateException.class,
                () -> NmsPacketDispatcher.send(mock(Player.class), new Object()));
    }

    @Test
    void delegatesNativePacketsOnlyToInstalledSender() {
        Player player = mock(Player.class);
        Object packet = new Object();
        AtomicReference<Player> receivedPlayer = new AtomicReference<>();
        AtomicReference<Object> receivedPacket = new AtomicReference<>();
        installedSender = (sentPlayer, sentPacket) -> {
            receivedPlayer.set(sentPlayer);
            receivedPacket.set(sentPacket);
        };

        NmsPacketDispatcher.install(installedSender);
        assertTrue(NmsPacketDispatcher.isInstalled());
        NmsPacketDispatcher.send(player, packet);

        assertSame(player, receivedPlayer.get());
        assertSame(packet, receivedPacket.get());
    }
}
