package com.siberanka.interactiveholograms.packet.spi.command;

public class DestroyFakeEntitiesCommand implements PacketCommand {
    private final int[] entityIds;

    public DestroyFakeEntitiesCommand(int... entityIds) {
        this.entityIds = entityIds != null ? entityIds.clone() : new int[0];
    }

    public int[] getEntityIds() { return entityIds.clone(); }

    @Override
    public CommandType getCommandType() {
        return CommandType.DESTROY;
    }
}
