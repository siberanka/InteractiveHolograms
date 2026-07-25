package com.siberanka.interactiveholograms.packet.spi.interaction;

import org.bukkit.entity.Player;

public class InteractionEvent {
    private final Player player;
    private final int entityId;
    private final ClickType clickType;
    private final Hand hand;
    private final boolean sneaking;

    public enum ClickType {
        ATTACK,
        INTERACT,
        INTERACT_AT
    }

    public enum Hand {
        MAIN_HAND,
        OFF_HAND
    }

    public InteractionEvent(Player player, int entityId, ClickType clickType, Hand hand, boolean sneaking) {
        this.player = player;
        this.entityId = entityId;
        this.clickType = clickType;
        this.hand = hand;
        this.sneaking = sneaking;
    }

    public Player getPlayer() { return player; }
    public int getEntityId() { return entityId; }
    public ClickType getClickType() { return clickType; }
    public Hand getHand() { return hand; }
    public boolean isSneaking() { return sneaking; }
}
