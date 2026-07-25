package com.siberanka.interactiveholograms.plugin;

import com.siberanka.interactiveholograms.api.InteractiveHolograms;
import com.siberanka.interactiveholograms.api.InteractiveHologramsAPI;
import com.siberanka.interactiveholograms.api.commands.CommandManager;
import com.siberanka.interactiveholograms.api.commands.DecentCommand;
import com.siberanka.interactiveholograms.api.utils.reflect.Version;
import com.siberanka.interactiveholograms.display.DisplayModule;
import com.siberanka.interactiveholograms.hook.NbtApiHook;
import com.siberanka.interactiveholograms.packet.PacketRuntime;
import com.siberanka.interactiveholograms.plugin.commands.HologramsCommand;
import com.siberanka.interactiveholograms.plugin.features.DamageDisplayFeature;
import com.siberanka.interactiveholograms.plugin.features.HealingDisplayFeature;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class InteractiveHologramsPlugin extends JavaPlugin implements Listener {

    private PacketRuntime packetRuntime;
    private boolean unsupportedServerVersion = false;
    private boolean coreEnabled = false;

    @Override
    public void onLoad() {
        if (Version.CURRENT == null) {
            unsupportedServerVersion = true;
            return;
        }

        packetRuntime = new PacketRuntime(this);
        packetRuntime.onLoad();
        InteractiveHologramsAPI.onLoad(this);
    }

    @Override
    public void onEnable() {
        if (unsupportedServerVersion) {
            getLogger().severe("Unsupported server version detected: " + Bukkit.getServer().getVersion());
            getLogger().severe("Plugin will now be disabled.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        if (packetRuntime != null) {
            packetRuntime.onEnable();
        }

        if (packetRuntime != null && packetRuntime.isRunning()) {
            completeCoreEnable();
        } else if (packetRuntime != null && packetRuntime.isWaiting()) {
            getLogger().info("External PacketEvents plugin is not fully enabled yet. Registering PluginEnableEvent listener to defer core enable.");
            getServer().getPluginManager().registerEvents(this, this);
        } else {
            getLogger().severe("PacketRuntime failed to initialize or start. Plugin will be disabled.");
            Bukkit.getPluginManager().disablePlugin(this);
        }
    }

    @EventHandler
    public void onPluginEnable(PluginEnableEvent event) {
        if (coreEnabled) {
            return;
        }
        if (packetRuntime != null && packetRuntime.tryEnableExternalFromPluginEnableEvent(event.getPlugin().getName())) {
            getLogger().info("External PacketEvents plugin (" + event.getPlugin().getName() + ") enabled. Completing InteractiveHolograms core startup.");
            completeCoreEnable();
        }
    }

    private synchronized void completeCoreEnable() {
        if (coreEnabled) {
            return;
        }
        try {
            InteractiveHologramsAPI.onEnable();

            InteractiveHolograms interactiveHolograms = InteractiveHologramsAPI.get();
            interactiveHolograms.getFeatureManager().registerFeature(new DamageDisplayFeature());
            interactiveHolograms.getFeatureManager().registerFeature(new HealingDisplayFeature());

            CommandManager commandManager = interactiveHolograms.getCommandManager();
            DisplayModule displayModule = interactiveHolograms.getDisplayModule();
            DecentCommand mainCommand = new HologramsCommand(
                    displayModule == null ? null : displayModule.getDisplaysCommand(),
                    displayModule == null ? null : displayModule.getHologramImportService());
            commandManager.setMainCommand(mainCommand);
            commandManager.registerCommand(mainCommand);

            // Enable NBT API to avoid lag spikes when parsing NBT for the first time.
            NbtApiHook.initialize();

            coreEnabled = true;
        } catch (Throwable t) {
            getLogger().severe("Failed to enable InteractiveHolograms: " + t.getMessage());
            getLogger().severe("The plugin will now be disabled.");
            Bukkit.getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        if (unsupportedServerVersion) {
            return;
        }

        try {
            if (coreEnabled) {
                InteractiveHologramsAPI.onDisable();
            }
        } catch (Throwable t) {
            getLogger().warning("Error during API disable: " + t.getMessage());
        } finally {
            coreEnabled = false;
            if (packetRuntime != null) {
                try {
                    packetRuntime.onDisable();
                } catch (Throwable t) {
                    getLogger().warning("Error during PacketRuntime disable: " + t.getMessage());
                }
            }
        }
    }

    public PacketRuntime getPacketRuntime() {
        return packetRuntime;
    }

    public boolean isCoreEnabled() {
        return coreEnabled;
    }
}
