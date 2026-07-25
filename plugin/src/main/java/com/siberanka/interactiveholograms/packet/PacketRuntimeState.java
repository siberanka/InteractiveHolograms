package com.siberanka.interactiveholograms.packet;

public enum PacketRuntimeState {

    NEW,

    EXTERNAL_DETECTED,

    WAITING_FOR_EXTERNAL_ENABLE,

    RUNNING_EXTERNAL,

    RUNNING_EMBEDDED,

    FAILED_EXTERNAL_DUPLICATE_CLASS,

    FAILED_EXTERNAL_CAPABILITY_MISSING,

    FAILED_EXTERNAL_BINARY_INCOMPATIBLE,

    FAILED_EXTERNAL_UNSUPPORTED_SERVER,

    FAILED_EXTERNAL_STARTUP,

    FAILED_EXTERNAL_TIMEOUT,

    FAILED_INCOMPATIBLE_EXTERNAL,

    FAILED_EMBEDDED,

    TERMINATED;

    public boolean isRunning() {
        return this == RUNNING_EXTERNAL || this == RUNNING_EMBEDDED;
    }

    public boolean isWaiting() {
        return this == WAITING_FOR_EXTERNAL_ENABLE || this == EXTERNAL_DETECTED;
    }

    public boolean isFailed() {
        return name().startsWith("FAILED_");
    }
}
