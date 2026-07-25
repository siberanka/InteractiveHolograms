package com.siberanka.interactiveholograms.packet.spi.command;

public class SetPassengersCommand implements PacketCommand {
    private final int vehicleId;
    private final int[] passengerIds;

    public SetPassengersCommand(int vehicleId, int[] passengerIds) {
        this.vehicleId = vehicleId;
        this.passengerIds = passengerIds != null ? passengerIds.clone() : new int[0];
    }

    public int getVehicleId() { return vehicleId; }
    public int[] getPassengerIds() { return passengerIds.clone(); }

    @Override
    public CommandType getCommandType() {
        return CommandType.SET_PASSENGERS;
    }
}
