package com.siberanka.interactiveholograms.packet.spi.command;

public class RotateFakeEntityCommand implements PacketCommand {
    private final int entityId;
    private final float yaw;
    private final float pitch;

    public RotateFakeEntityCommand(int entityId, float yaw, float pitch) {
        this.entityId = entityId;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public int getEntityId() { return entityId; }
    public float getYaw() { return yaw; }
    public float getPitch() { return pitch; }

    @Override
    public CommandType getCommandType() {
        return CommandType.ROTATE;
    }
}
