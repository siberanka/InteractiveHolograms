package com.siberanka.interactiveholograms.packet.spi.interaction;

public interface InteractionPacketHandler {
    boolean onInteraction(InteractionEvent event);
}
