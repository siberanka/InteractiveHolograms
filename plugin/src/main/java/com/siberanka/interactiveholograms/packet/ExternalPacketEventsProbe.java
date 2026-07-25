package com.siberanka.interactiveholograms.packet;

import com.siberanka.interactiveholograms.packet.spi.ClassOrigin;
import com.siberanka.interactiveholograms.packet.spi.ExternalPacketEventsProbeResult;
import com.siberanka.interactiveholograms.packet.spi.PacketEventsVersion;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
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

            // Resolve the PUBLIC base interface PacketEventsAPI to avoid IllegalAccessException
            // when invoking methods on package-private anonymous implementation classes like SpigotPacketEventsBuilder$1
            Class<?> peApiInterfaceClass;
            try {
                peApiInterfaceClass = Class.forName("com.github.retrooper.packetevents.PacketEventsAPI", false, externalLoader);
            } catch (ClassNotFoundException e) {
                peApiInterfaceClass = api.getClass();
            }

            // Check API loaded/initialized state if methods are present
            try {
                Method isLoadedMethod = peApiInterfaceClass.getMethod("isLoaded");
                Boolean loaded = (Boolean) isLoadedMethod.invoke(api);
                if (loaded != null && !loaded) {
                    return ExternalPacketEventsProbeResult.waiting(pluginName, pluginVersion, "PacketEvents API is not loaded yet (isLoaded() == false).");
                }
            } catch (NoSuchMethodException ignored) {
            }

            try {
                Method isInitializedMethod = peApiInterfaceClass.getMethod("isInitialized");
                Boolean initialized = (Boolean) isInitializedMethod.invoke(api);
                if (initialized != null && !initialized) {
                    return ExternalPacketEventsProbeResult.waiting(pluginName, pluginVersion, "PacketEvents API is not initialized yet (isInitialized() == false).");
                }
            } catch (NoSuchMethodException ignored) {
            }

            // Check Managers via PUBLIC PacketEventsAPI interface
            try {
                Method getEventManager = peApiInterfaceClass.getMethod("getEventManager");
                Object eventManager = getEventManager.invoke(api);
                if (eventManager == null) {
                    return ExternalPacketEventsProbeResult.waiting(pluginName, pluginVersion, "PacketEvents.getAPI().getEventManager() returned null.");
                }

                Method getPlayerManager = peApiInterfaceClass.getMethod("getPlayerManager");
                Object playerManager = getPlayerManager.invoke(api);
                if (playerManager == null) {
                    return ExternalPacketEventsProbeResult.waiting(pluginName, pluginVersion, "PacketEvents.getAPI().getPlayerManager() returned null.");
                }
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() != null ? e.getCause() : e;
                if (cause instanceof LinkageError || cause instanceof NoSuchMethodError || cause instanceof NoClassDefFoundError) {
                    return new ExternalPacketEventsProbeResult(
                            ExternalPacketEventsProbeResult.Status.BINARY_INCOMPATIBLE,
                            pluginName, pluginVersion, parsedVersion, externalOrigin, ihOrigin,
                            "Binary linkage error accessing PacketEvents managers: " + cause.getMessage(), cause
                    );
                }
                return ExternalPacketEventsProbeResult.waiting(pluginName, pluginVersion, "PacketEvents API manager access runtime exception: " + cause.getMessage());
            } catch (IllegalAccessException e) {
                return new ExternalPacketEventsProbeResult(
                        ExternalPacketEventsProbeResult.Status.PROBE_INTERNAL_FAILURE,
                        pluginName, pluginVersion, parsedVersion, externalOrigin, ihOrigin,
                        "InteractiveHolograms probe internal access failure: " + e.getMessage(), e
                );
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
