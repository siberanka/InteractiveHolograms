package com.siberanka.interactiveholograms.packet.spi.command;

public interface PacketCommand {
    CommandType getCommandType();

    enum CommandType {
        SPAWN,
        METADATA,
        TELEPORT,
        ROTATE,
        SET_PASSENGERS,
        DESTROY
    }
}
