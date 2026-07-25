package com.siberanka.interactiveholograms.packet;

import com.siberanka.interactiveholograms.packet.spi.ClassOrigin;
import com.siberanka.interactiveholograms.packet.spi.ExternalPacketEventsProbeResult;
import com.siberanka.interactiveholograms.packet.spi.PacketEventsVersion;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class ExternalPacketEventsProbe {

    private ExternalPacketEventsProbe() {}

    public static ExternalPacketEventsProbeResult probe() {
        try {
            if (Bukkit.getServer() == null || Bukkit.getPluginManager() == null) {
                return ExternalPacketEventsProbeResult.absent();
            }

            Plugin externalPlugin = Bukkit.getPluginManager().getPlugin("packetevents");
            if (externalPlugin == null) {
                externalPlugin = Bukkit.getPluginManager().getPlugin("PacketEvents");
            }

            if (externalPlugin == null) {
                return ExternalPacketEventsProbeResult.absent();
            }

            String pluginName = externalPlugin.getName();
            String pluginVersion = externalPlugin.getDescription().getVersion();
            PacketEventsVersion parsedVersion = PacketEventsVersion.parse(pluginVersion);

            if (!externalPlugin.isEnabled()) {
                return ExternalPacketEventsProbeResult.waiting(pluginName, pluginVersion, "External PacketEvents plugin is installed but not enabled yet.");
            }

            ClassLoader externalLoader = externalPlugin.getClass().getClassLoader();
            Class<?> peClass;
            try {
                peClass = Class.forName("com.github.retrooper.packetevents.PacketEvents", false, externalLoader);
            } catch (ClassNotFoundException e) {
                return ExternalPacketEventsProbeResult.waiting(pluginName, pluginVersion, "PacketEvents.class not visible via external plugin classloader.");
            }

            ClassOrigin externalOrigin = ClassOrigin.of(peClass);

            // Check duplicate class leak in IH classloader
            ClassOrigin ihOrigin = null;
            try {
                Class<?> ihResolvedClass = Class.forName("com.github.retrooper.packetevents.PacketEvents", false, ExternalPacketEventsProbe.class.getClassLoader());
                ihOrigin = ClassOrigin.of(ihResolvedClass);
                if (ihResolvedClass != peClass && ihResolvedClass.getClassLoader() == ExternalPacketEventsProbe.class.getClassLoader()) {
                    return new ExternalPacketEventsProbeResult(
                            ExternalPacketEventsProbeResult.Status.DUPLICATE_CLASS_LEAK,
                            pluginName,
                            pluginVersion,
                            parsedVersion,
                            externalOrigin,
                            ihOrigin,
                            "InteractiveHolograms resolved an unrelocated PacketEvents class from its own jar (" + ihOrigin.getCodeSourceLocation() + ") instead of the external plugin jar (" + externalOrigin.getCodeSourceLocation() + ").",
                            null
                    );
                }
            } catch (ClassNotFoundException ignored) {
                // Good! Unrelocated PacketEvents class is not in IH's private jar.
            }

            // Obtain API singleton
            Object api;
            try {
                Method getApiMethod = peClass.getMethod("getAPI");
                api = getApiMethod.invoke(null);
            } catch (NoSuchMethodError | NoSuchMethodException e) {
                return new ExternalPacketEventsProbeResult(
                        ExternalPacketEventsProbeResult.Status.BINARY_INCOMPATIBLE,
                        pluginName, pluginVersion, parsedVersion, externalOrigin, ihOrigin,
                        "PacketEvents.getAPI() method is missing.", e
                );
            }

            if (api == null) {
                return ExternalPacketEventsProbeResult.waiting(pluginName, pluginVersion, "PacketEvents.getAPI() returned null (API singleton not initialized yet).");
            }

            // Check Managers
            try {
                Method getEventManager = api.getClass().getMethod("getEventManager");
                Object eventManager = getEventManager.invoke(api);
                if (eventManager == null) {
                    return ExternalPacketEventsProbeResult.waiting(pluginName, pluginVersion, "PacketEvents.getAPI().getEventManager() returned null.");
                }

                Method getPlayerManager = api.getClass().getMethod("getPlayerManager");
                Object playerManager = getPlayerManager.invoke(api);
                if (playerManager == null) {
                    return ExternalPacketEventsProbeResult.waiting(pluginName, pluginVersion, "PacketEvents.getAPI().getPlayerManager() returned null.");
                }
            } catch (Throwable t) {
                return new ExternalPacketEventsProbeResult(
                        ExternalPacketEventsProbeResult.Status.BINARY_INCOMPATIBLE,
                        pluginName, pluginVersion, parsedVersion, externalOrigin, ihOrigin,
                        "Failed to access PacketEvents event or player manager: " + t.getMessage(), t
                );
            }

            // Check required wrapper classes
            String[] requiredWrappers = new String[]{
                    "com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnEntity",
                    "com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata",
                    "com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityTeleport",
                    "com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRotation",
                    "com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetPassengers",
                    "com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities",
                    "com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity"
            };

            for (String wrapperName : requiredWrappers) {
                try {
                    Class.forName(wrapperName, false, externalLoader);
                } catch (ClassNotFoundException e) {
                    return new ExternalPacketEventsProbeResult(
                            ExternalPacketEventsProbeResult.Status.CAPABILITY_MISSING,
                            pluginName, pluginVersion, parsedVersion, externalOrigin, ihOrigin,
                            "Required PacketEvents wrapper class missing: " + wrapperName, e
                    );
                }
            }

            // Check EntityTypes capabilities
            try {
                Class<?> entityTypesClass = Class.forName("com.github.retrooper.packetevents.protocol.entity.type.EntityTypes", false, externalLoader);
                Field textDisplayField = entityTypesClass.getField("TEXT_DISPLAY");
                if (textDisplayField.get(null) == null) {
                    return new ExternalPacketEventsProbeResult(
                            ExternalPacketEventsProbeResult.Status.CAPABILITY_MISSING,
                            pluginName, pluginVersion, parsedVersion, externalOrigin, ihOrigin,
                            "EntityTypes.TEXT_DISPLAY is null.", null
                    );
                }
            } catch (Throwable t) {
                return new ExternalPacketEventsProbeResult(
                        ExternalPacketEventsProbeResult.Status.CAPABILITY_MISSING,
                        pluginName, pluginVersion, parsedVersion, externalOrigin, ihOrigin,
                        "Required entity type capability check failed: " + t.getMessage(), t
                );
            }

            return ExternalPacketEventsProbeResult.ready(pluginName, pluginVersion, externalOrigin);

        } catch (Throwable t) {
            return new ExternalPacketEventsProbeResult(
                    ExternalPacketEventsProbeResult.Status.UNKNOWN_FAILURE,
                    "unknown", "unknown", PacketEventsVersion.parse("unknown"),
                    null, null, "Unexpected error during PacketEvents probe: " + t.getMessage(), t
            );
        }
    }
}
