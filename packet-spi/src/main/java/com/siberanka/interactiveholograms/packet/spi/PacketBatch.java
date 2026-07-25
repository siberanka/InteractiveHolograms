package com.siberanka.interactiveholograms.packet.spi;

import com.siberanka.interactiveholograms.packet.spi.command.PacketCommand;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PacketBatch {
    private final List<PacketCommand> commands;

    public PacketBatch(List<PacketCommand> commands) {
        this.commands = Collections.unmodifiableList(new ArrayList<>(commands));
    }

    public List<PacketCommand> getCommands() {
        return commands;
    }
}
