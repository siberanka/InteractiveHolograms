package com.siberanka.interactiveholograms.packet.spi;

public class LogicalMetadataEntry {
    private final int index;
    private final LogicalMetadataType type;
    private final Object value;

    public LogicalMetadataEntry(int index, LogicalMetadataType type, Object value) {
        this.index = index;
        this.type = type;
        this.value = value;
    }

    public int getIndex() {
        return index;
    }

    public LogicalMetadataType getType() {
        return type;
    }

    public Object getValue() {
        return value;
    }
}
