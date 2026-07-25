package com.siberanka.interactiveholograms.packet.spi;

import com.siberanka.interactiveholograms.packet.spi.command.PacketCommand;

public interface PacketSession {
    void send(PacketCommand command);
    void sendBatch(PacketBatch batch);
    int getClientProtocolVersion();
}
