package com.siberanka.interactiveholograms.packet;

import com.siberanka.interactiveholograms.packet.embedded.EmbeddedPacketEventsBackend;
import com.siberanka.interactiveholograms.packet.external.ExternalPacketEventsBackend;
import com.siberanka.interactiveholograms.packet.spi.PacketTransport;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public class PacketRuntime {

    private final Plugin plugin;
    private PacketTransport transport;
    private PacketRuntimeState state = PacketRuntimeState.NEW;

    public PacketRuntime(Plugin plugin) {
        this.plugin = plugin;
    }

    public void onLoad() {
        if (state != PacketRuntimeState.NEW) {
            return;
        }

        try {
            if (isExternalPacketEventsPresent()) {
                if (isExternalCompatible()) {
                    this.transport = new ExternalPacketEventsBackend();
                    transport.onLoad();
                    this.state = PacketRuntimeState.EXTERNAL_SELECTED;
                    if (plugin != null && plugin.getLogger() != null) {
                        plugin.getLogger().info("Packet backend mode: EXTERNAL (PacketEvents " + transport.getVersionString() + ")");
                    }
                } else {
                    this.state = PacketRuntimeState.FAILED_INCOMPATIBLE_EXTERNAL;
                    if (plugin != null && plugin.getLogger() != null) {
                        plugin.getLogger().severe("Incompatible external PacketEvents plugin detected! Failing closed to avoid dual-injector conflicts.");
                    }
                    return;
                }
            } else {
                this.transport = new EmbeddedPacketEventsBackend(plugin);
                transport.onLoad();
                this.state = PacketRuntimeState.EMBEDDED_LOADED;
                if (plugin != null && plugin.getLogger() != null) {
                    plugin.getLogger().info("Packet backend mode: EMBEDDED (PacketEvents " + transport.getVersionString() + ")");
                }
            }
        } catch (Throwable t) {
            this.state = PacketRuntimeState.FAILED;
            if (plugin != null && plugin.getLogger() != null) {
                plugin.getLogger().severe("Failed to load PacketEvents backend: " + t.getMessage());
            }
        }
    }

    public void onEnable() {
        if (state == PacketRuntimeState.FAILED || state == PacketRuntimeState.FAILED_INCOMPATIBLE_EXTERNAL || state == PacketRuntimeState.TERMINATED) {
            if (plugin != null && plugin.getLogger() != null) {
                plugin.getLogger().warning("PacketRuntime is in state " + state + ". Skipping enable.");
            }
            return;
        }

        if (state == PacketRuntimeState.RUNNING) {
            return;
        }

        try {
            if (transport != null) {
                transport.onEnable();
                this.state = PacketRuntimeState.RUNNING;
            } else {
                this.state = PacketRuntimeState.FAILED;
            }
        } catch (Throwable t) {
            this.state = PacketRuntimeState.FAILED;
            if (plugin != null && plugin.getLogger() != null) {
                plugin.getLogger().severe("Failed to enable PacketEvents backend: " + t.getMessage());
            }
        }
    }

    public void onDisable() {
        if (state == PacketRuntimeState.TERMINATED) {
            return;
        }

        try {
            if (transport != null) {
                transport.onDisable();
            }
        } catch (Throwable t) {
            if (plugin != null && plugin.getLogger() != null) {
                plugin.getLogger().warning("Error during PacketEvents backend disable: " + t.getMessage());
            }
        } finally {
            this.state = PacketRuntimeState.TERMINATED;
        }
    }

    public PacketTransport getTransport() {
        return transport;
    }

    public PacketRuntimeState getState() {
        return state;
    }

    public boolean isRunning() {
        return state == PacketRuntimeState.RUNNING;
    }

    public boolean isExternalPacketEventsPresent() {
        try {
            if (Bukkit.getServer() == null || Bukkit.getPluginManager() == null) {
                return false;
            }
            Plugin externalPlugin = Bukkit.getPluginManager().getPlugin("packetevents");
            if (externalPlugin == null) {
                externalPlugin = Bukkit.getPluginManager().getPlugin("PacketEvents");
            }
            return externalPlugin != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public boolean isExternalCompatible() {
        try {
            Class<?> peClass = Class.forName("com.github.retrooper.packetevents.PacketEvents");
            Object api = peClass.getMethod("getAPI").invoke(null);
            return api != null;
        } catch (Throwable t) {
            return false;
        }
    }
}
