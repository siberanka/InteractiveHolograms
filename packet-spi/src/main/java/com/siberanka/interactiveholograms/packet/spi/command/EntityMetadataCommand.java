package com.siberanka.interactiveholograms.packet.spi.command;

import com.siberanka.interactiveholograms.packet.spi.LogicalMetadataEntry;
import java.util.Collections;
import java.util.List;

public class EntityMetadataCommand implements PacketCommand {
    private final int entityId;
    private final List<LogicalMetadataEntry> entries;

    public EntityMetadataCommand(int entityId, List<LogicalMetadataEntry> entries) {
        this.entityId = entityId;
        this.entries = Collections.unmodifiableList(entries);
    }

    public int getEntityId() { return entityId; }
    public List<LogicalMetadataEntry> getEntries() { return entries; }

    @Override
    public CommandType getCommandType() {
        return CommandType.METADATA;
    }
}
