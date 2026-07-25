package com.siberanka.interactiveholograms.packet.spi.command;

import com.siberanka.interactiveholograms.packet.spi.LogicalEntityType;
import java.util.UUID;

public class SpawnFakeEntityCommand implements PacketCommand {
    private final int entityId;
    private final UUID uuid;
    private final LogicalEntityType entityType;
    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final float pitch;
    private final float headYaw;

    public SpawnFakeEntityCommand(int entityId, UUID uuid, LogicalEntityType entityType,
                                  double x, double y, double z, float yaw, float pitch, float headYaw) {
        this.entityId = entityId;
        this.uuid = uuid;
        this.entityType = entityType;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.headYaw = headYaw;
    }

    public int getEntityId() { return entityId; }
    public UUID getUuid() { return uuid; }
    public LogicalEntityType getEntityType() { return entityType; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public float getYaw() { return yaw; }
    public float getPitch() { return pitch; }
    public float getHeadYaw() { return headYaw; }

    @Override
    public CommandType getCommandType() {
        return CommandType.SPAWN;
    }
}
