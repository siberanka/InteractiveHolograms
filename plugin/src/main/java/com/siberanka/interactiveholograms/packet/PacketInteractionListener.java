package com.siberanka.interactiveholograms.packet;

import com.siberanka.interactiveholograms.api.actions.ClickType;
import com.siberanka.interactiveholograms.api.holograms.HologramManager;
import com.siberanka.interactiveholograms.display.interaction.DisplayInteractionService;
import com.siberanka.interactiveholograms.packet.spi.interaction.InteractionEvent;
import com.siberanka.interactiveholograms.packet.spi.interaction.InteractionPacketHandler;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class PacketInteractionListener implements InteractionPacketHandler {

    private final Plugin plugin;
    private final DisplayInteractionService interactionService;
    private final HologramManager hologramManager;

    public PacketInteractionListener(Plugin plugin, DisplayInteractionService interactionService, HologramManager hologramManager) {
        this.plugin = plugin;
        this.interactionService = interactionService;
        this.hologramManager = hologramManager;
    }

    @Override
    public boolean onInteraction(InteractionEvent event) {
        if (event.getHand() == InteractionEvent.Hand.OFF_HAND) {
            return false;
        }

        Player player = event.getPlayer();
        if (player == null) return false;

        int entityId = event.getEntityId();
        boolean sneaking = event.isSneaking();
        ClickType clickType = mapClickType(event.getClickType(), sneaking);

        if (clickType == null) return false;

        if (interactionService != null && interactionService.acceptClick(player, entityId, clickType)) {
            return true;
        }

        if (hologramManager != null && hologramManager.hasEntity(player, entityId)) {
            Bukkit.getScheduler().runTask(plugin, () -> hologramManager.onClick(player, entityId, clickType));
            return true;
        }

        return false;
    }

    private ClickType mapClickType(InteractionEvent.ClickType clickType, boolean sneaking) {
        if (clickType == InteractionEvent.ClickType.ATTACK) {
            return sneaking ? ClickType.SHIFT_LEFT : ClickType.LEFT;
        } else if (clickType == InteractionEvent.ClickType.INTERACT || clickType == InteractionEvent.ClickType.INTERACT_AT) {
            return sneaking ? ClickType.SHIFT_RIGHT : ClickType.RIGHT;
        }
        return null;
    }
}
