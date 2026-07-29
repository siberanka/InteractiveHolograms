package com.siberanka.interactiveholograms.packet;

import com.siberanka.interactiveholograms.packet.external.ExternalPacketEventsBackend;
import com.siberanka.interactiveholograms.packet.spi.ExternalPacketEventsProbeResult;
import com.siberanka.interactiveholograms.packet.spi.PacketTransport;
import org.bukkit.plugin.Plugin;

import java.util.function.Supplier;

public class PacketRuntime {

    private final Plugin plugin;
    private final Supplier<ExternalPacketEventsProbeResult> probe;
    private final Supplier<PacketTransport> externalTransportFactory;
    private PacketTransport transport;
    private PacketRuntimeState state = PacketRuntimeState.NEW;
    private ExternalPacketEventsProbeResult lastProbeResult;

    public PacketRuntime(Plugin plugin) {
        this(plugin, ExternalPacketEventsProbe::probe, ExternalPacketEventsBackend::new);
    }

    PacketRuntime(
            Plugin plugin,
            Supplier<ExternalPacketEventsProbeResult> probe,
            Supplier<PacketTransport> externalTransportFactory
    ) {
        this.plugin = plugin;
        this.probe = probe;
        this.externalTransportFactory = externalTransportFactory;
    }

    public synchronized void onLoad() {
        if (state != PacketRuntimeState.NEW) {
            return;
        }

        try {
            ExternalPacketEventsProbeResult probeResult = probe.get();
            this.lastProbeResult = probeResult;

            if (probeResult.isAbsent()) {
                this.state = PacketRuntimeState.FAILED_EXTERNAL_MISSING;
                logSevere("Required PacketEvents plugin is not installed. InteractiveHolograms cannot run without the external PacketEvents plugin.");
            } else if (probeResult.isReady()) {
                this.transport = externalTransportFactory.get();
                transport.onLoad();
                this.state = PacketRuntimeState.RUNNING_EXTERNAL;
                logInfo("Packet backend mode: EXTERNAL (PacketEvents " + probeResult.getPluginVersion() + ")");
            } else if (probeResult.isWaiting()) {
                this.state = PacketRuntimeState.WAITING_FOR_EXTERNAL_ENABLE;
                logInfo("Detected external PacketEvents " + probeResult.getPluginVersion() + ", but API is not ready during onLoad: " + probeResult.getReason() + ". Deferring backend startup.");
            } else {
                handleProbeFailure(probeResult);
            }
        } catch (Throwable t) {
            this.state = PacketRuntimeState.FAILED_EXTERNAL_STARTUP;
            logSevere("Unexpected failure during PacketRuntime onLoad: " + t.getMessage(), t);
        }
    }

    public synchronized void onEnable() {
        if (state == PacketRuntimeState.WAITING_FOR_EXTERNAL_ENABLE || state == PacketRuntimeState.EXTERNAL_DETECTED) {
            ExternalPacketEventsProbeResult probeResult = probe.get();
            this.lastProbeResult = probeResult;

            if (probeResult.isReady()) {
                try {
                    this.transport = externalTransportFactory.get();
                    transport.onLoad();
                    transport.onEnable();
                    this.state = PacketRuntimeState.RUNNING_EXTERNAL;
                    logInfo("Packet backend mode: EXTERNAL (PacketEvents " + probeResult.getPluginVersion() + ")");
                } catch (Throwable t) {
                    this.state = PacketRuntimeState.FAILED_EXTERNAL_STARTUP;
                    logSevere("Failed to start external PacketEvents backend: " + t.getMessage(), t);
                }
            } else if (probeResult.isWaiting()) {
                logInfo("External PacketEvents plugin is still loading/enabling: " + probeResult.getReason() + ". Remaining in WAITING_FOR_EXTERNAL_ENABLE state.");
            } else {
                handleProbeFailure(probeResult);
            }
            return;
        }

        if (state.isFailed() || state == PacketRuntimeState.TERMINATED) {
            logWarning("PacketRuntime is in state " + state + ". Skipping enable.");
            return;
        }

        if (transport != null) {
            try {
                transport.onEnable();
            } catch (Throwable t) {
                this.state = PacketRuntimeState.FAILED_EXTERNAL_STARTUP;
                logSevere("Failed to enable PacketEvents transport: " + t.getMessage(), t);
            }
        }
    }

    public synchronized void onDisable() {
        if (state == PacketRuntimeState.TERMINATED) {
            return;
        }

        try {
            if (transport != null) {
                transport.onDisable();
            }
        } catch (Throwable t) {
            logWarning("Error during PacketEvents transport disable: " + t.getMessage());
        } finally {
            this.state = PacketRuntimeState.TERMINATED;
        }
    }

    private void handleProbeFailure(ExternalPacketEventsProbeResult probe) {
        switch (probe.getStatus()) {
            case DUPLICATE_CLASS_LEAK:
                this.state = PacketRuntimeState.FAILED_EXTERNAL_DUPLICATE_CLASS;
                logSevere("External PacketEvents duplicate class leak detected! " + probe.getReason());
                break;
            case CAPABILITY_MISSING:
                this.state = PacketRuntimeState.FAILED_EXTERNAL_CAPABILITY_MISSING;
                logSevere("External PacketEvents missing required capability: " + probe.getReason());
                break;
            case BINARY_INCOMPATIBLE:
                this.state = PacketRuntimeState.FAILED_EXTERNAL_BINARY_INCOMPATIBLE;
                logSevere("External PacketEvents binary incompatibility: " + probe.getReason());
                break;
            case UNSUPPORTED_SERVER_PROTOCOL:
                this.state = PacketRuntimeState.FAILED_EXTERNAL_UNSUPPORTED_SERVER;
                logSevere("External PacketEvents does not support current server protocol: " + probe.getReason());
                break;
            default:
                this.state = PacketRuntimeState.FAILED_EXTERNAL_STARTUP;
                logSevere("External PacketEvents probe failed: " + probe.getReason());
                break;
        }
        logSevere("Failing closed: InteractiveHolograms requires a compatible, initialized external PacketEvents plugin and has no embedded fallback.");
    }

    public PacketTransport getTransport() {
        return transport;
    }

    public PacketRuntimeState getState() {
        return state;
    }

    public ExternalPacketEventsProbeResult getLastProbeResult() {
        return lastProbeResult;
    }

    public boolean isRunning() {
        return state.isRunning();
    }

    public boolean isWaiting() {
        return state.isWaiting();
    }

    private void logInfo(String msg) {
        if (plugin != null && plugin.getLogger() != null) {
            plugin.getLogger().info(msg);
        }
    }

    private void logWarning(String msg) {
        if (plugin != null && plugin.getLogger() != null) {
            plugin.getLogger().warning(msg);
        }
    }

    private void logSevere(String msg) {
        logSevere(msg, null);
    }

    private void logSevere(String msg, Throwable t) {
        if (plugin != null && plugin.getLogger() != null) {
            if (t != null) {
                plugin.getLogger().severe(msg + " Cause: " + t);
            } else {
                plugin.getLogger().severe(msg);
            }
        }
    }
}
