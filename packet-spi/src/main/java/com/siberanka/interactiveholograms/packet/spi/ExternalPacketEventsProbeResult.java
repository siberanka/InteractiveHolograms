package com.siberanka.interactiveholograms.packet.spi;

public final class ExternalPacketEventsProbeResult {

    public enum Status {
        ABSENT,
        DETECTED_WAITING_FOR_ENABLE,
        READY,
        DUPLICATE_CLASS_LEAK,
        CAPABILITY_MISSING,
        BINARY_INCOMPATIBLE,
        UNSUPPORTED_SERVER_PROTOCOL,
        PROBE_INTERNAL_FAILURE,
        UNKNOWN_FAILURE
    }

    private final Status status;
    private final String pluginName;
    private final String pluginVersion;
    private final PacketEventsVersion parsedVersion;
    private final ClassOrigin externalClassOrigin;
    private final ClassOrigin ihResolvedOrigin;
    private final String reason;
    private final Throwable cause;

    public ExternalPacketEventsProbeResult(
            Status status,
            String pluginName,
            String pluginVersion,
            PacketEventsVersion parsedVersion,
            ClassOrigin externalClassOrigin,
            ClassOrigin ihResolvedOrigin,
            String reason,
            Throwable cause
    ) {
        this.status = status;
        this.pluginName = pluginName != null ? pluginName : "none";
        this.pluginVersion = pluginVersion != null ? pluginVersion : "none";
        this.parsedVersion = parsedVersion;
        this.externalClassOrigin = externalClassOrigin;
        this.ihResolvedOrigin = ihResolvedOrigin;
        this.reason = reason != null ? reason : "";
        this.cause = cause;
    }

    public static ExternalPacketEventsProbeResult absent() {
        return new ExternalPacketEventsProbeResult(
                Status.ABSENT,
                "none",
                "none",
                PacketEventsVersion.parse("none"),
                null,
                null,
                "No external PacketEvents plugin registered in Bukkit plugin manager.",
                null
        );
    }

    public static ExternalPacketEventsProbeResult waiting(String pluginName, String pluginVersion, String reason) {
        return new ExternalPacketEventsProbeResult(
                Status.DETECTED_WAITING_FOR_ENABLE,
                pluginName,
                pluginVersion,
                PacketEventsVersion.parse(pluginVersion),
                null,
                null,
                reason,
                null
        );
    }

    public static ExternalPacketEventsProbeResult ready(String pluginName, String pluginVersion, ClassOrigin externalOrigin) {
        return new ExternalPacketEventsProbeResult(
                Status.READY,
                pluginName,
                pluginVersion,
                PacketEventsVersion.parse(pluginVersion),
                externalOrigin,
                externalOrigin,
                "PacketEvents API singleton and required capabilities verified successfully.",
                null
        );
    }

    public Status getStatus() {
        return status;
    }

    public boolean isReady() {
        return status == Status.READY;
    }

    public boolean isWaiting() {
        return status == Status.DETECTED_WAITING_FOR_ENABLE;
    }

    public boolean isAbsent() {
        return status == Status.ABSENT;
    }

    public String getPluginName() {
        return pluginName;
    }

    public String getPluginVersion() {
        return pluginVersion;
    }

    public PacketEventsVersion getParsedVersion() {
        return parsedVersion;
    }

    public ClassOrigin getExternalClassOrigin() {
        return externalClassOrigin;
    }

    public ClassOrigin getIhResolvedOrigin() {
        return ihResolvedOrigin;
    }

    public String getReason() {
        return reason;
    }

    public Throwable getCause() {
        return cause;
    }

    @Override
    public String toString() {
        return "ExternalPacketEventsProbeResult{" +
                "status=" + status +
                ", pluginName='" + pluginName + '\'' +
                ", pluginVersion='" + pluginVersion + '\'' +
                ", reason='" + reason + '\'' +
                '}';
    }
}
