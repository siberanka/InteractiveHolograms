package com.siberanka.interactiveholograms.packet;

public enum PacketRuntimeState {
    NEW,
    EXTERNAL_SELECTED,
    EMBEDDED_LOADED,
    RUNNING,
    FAILED,
    FAILED_INCOMPATIBLE_EXTERNAL,
    TERMINATED
}
