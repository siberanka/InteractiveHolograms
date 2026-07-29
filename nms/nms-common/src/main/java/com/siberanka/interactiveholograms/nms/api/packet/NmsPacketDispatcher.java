package com.siberanka.interactiveholograms.nms.api.packet;

import org.bukkit.entity.Player;

import java.util.Objects;

/**
 * Routes version-specific native packets through the active packet transport.
 *
 * <p>NMS adapters may still construct native packet objects for exact
 * cross-version rendering, but they must never write those packets directly to
 * a Minecraft connection or Netty channel. The required external PacketEvents
 * backend owns the only installed sender.</p>
 */
public final class NmsPacketDispatcher {

    private static volatile Sender sender;

    private NmsPacketDispatcher() {
    }

    public static synchronized void install(Sender newSender) {
        Objects.requireNonNull(newSender, "newSender");
        if (sender != null && sender != newSender) {
            throw new IllegalStateException("A native packet sender is already installed.");
        }
        sender = newSender;
    }

    public static synchronized void uninstall(Sender installedSender) {
        if (sender == installedSender) {
            sender = null;
        }
    }

    public static void send(Player player, Object packet) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(packet, "packet");

        Sender current = sender;
        if (current == null) {
            throw new IllegalStateException("PacketEvents native packet sender is not available.");
        }
        current.send(player, packet);
    }

    public static boolean isInstalled() {
        return sender != null;
    }

    @FunctionalInterface
    public interface Sender {
        void send(Player player, Object packet);
    }
}
