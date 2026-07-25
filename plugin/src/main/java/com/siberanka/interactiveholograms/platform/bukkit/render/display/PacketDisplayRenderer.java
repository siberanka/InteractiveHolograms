package com.siberanka.interactiveholograms.platform.bukkit.render.display;

import com.siberanka.interactiveholograms.display.render.state.MetadataProfile;
import com.siberanka.interactiveholograms.packet.PacketRuntime;
import com.siberanka.interactiveholograms.packet.spi.LogicalEntityType;
import com.siberanka.interactiveholograms.packet.spi.LogicalMetadataEntry;
import com.siberanka.interactiveholograms.packet.spi.PacketBatch;
import com.siberanka.interactiveholograms.packet.spi.PacketSession;

import com.siberanka.interactiveholograms.packet.spi.command.DestroyFakeEntitiesCommand;
import com.siberanka.interactiveholograms.packet.spi.command.EntityMetadataCommand;
import com.siberanka.interactiveholograms.packet.spi.command.PacketCommand;
import com.siberanka.interactiveholograms.packet.spi.command.SpawnFakeEntityCommand;

import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PacketDisplayRenderer {

    private final PacketRuntime packetRuntime;

    public PacketDisplayRenderer(PacketRuntime packetRuntime) {
        this.packetRuntime = packetRuntime;
    }

    public void spawnTextDisplay(Player player, int entityId, double x, double y, double z,
                                 float yaw, float pitch, Object textComponent,
                                 int lineWidth, int backgroundColor, byte opacity, byte flags) {
        if (!packetRuntime.isRunning() || player == null || !player.isOnline()) return;

        PacketSession session = packetRuntime.getTransport().session(player);
        List<PacketCommand> commands = new ArrayList<>();

        commands.add(new SpawnFakeEntityCommand(
                entityId, UUID.randomUUID(), LogicalEntityType.TEXT_DISPLAY,
                x, y, z, yaw, pitch, yaw
        ));

        List<LogicalMetadataEntry> metadata = MetadataProfile.buildTextDisplayMetadata(
                textComponent, lineWidth, backgroundColor, opacity, flags, null, null, (byte) 0
        );

        commands.add(new EntityMetadataCommand(entityId, metadata));

        session.sendBatch(new PacketBatch(commands));
    }

    public void updateTextDisplay(Player player, int entityId, Object textComponent,
                                  int lineWidth, int backgroundColor, byte opacity, byte flags) {
        if (!packetRuntime.isRunning() || player == null || !player.isOnline()) return;

        PacketSession session = packetRuntime.getTransport().session(player);
        List<LogicalMetadataEntry> metadata = MetadataProfile.buildTextDisplayMetadata(
                textComponent, lineWidth, backgroundColor, opacity, flags, null, null, (byte) 0
        );

        session.send(new EntityMetadataCommand(entityId, metadata));
    }

    public void despawn(Player player, int... entityIds) {
        if (!packetRuntime.isRunning() || player == null || !player.isOnline()) return;
        PacketSession session = packetRuntime.getTransport().session(player);
        session.send(new DestroyFakeEntitiesCommand(entityIds));
    }
}
