package com.siberanka.interactiveholograms.packet.spi;

import com.siberanka.interactiveholograms.packet.spi.interaction.InteractionPacketHandler;
import org.bukkit.entity.Player;

public interface PacketTransport {
    void onLoad();
    void onEnable();
    void onDisable();
    PacketSession session(Player player);
    void registerInteractionHandler(InteractionPacketHandler handler);
    void unregisterInteractionHandler(InteractionPacketHandler handler);
    boolean isExternal();
    String getVersionString();
}
