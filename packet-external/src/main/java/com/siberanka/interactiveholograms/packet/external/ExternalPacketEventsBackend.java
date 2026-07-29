package com.siberanka.interactiveholograms.packet.external;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataType;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.entity.type.EntityType;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.InteractionHand;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.protocol.world.Location;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientInteractEntity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRotation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityTeleport;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetPassengers;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnEntity;
import com.siberanka.interactiveholograms.packet.spi.LogicalEntityType;
import com.siberanka.interactiveholograms.packet.spi.LogicalMetadataEntry;
import com.siberanka.interactiveholograms.packet.spi.LogicalMetadataType;
import com.siberanka.interactiveholograms.packet.spi.PacketBatch;
import com.siberanka.interactiveholograms.packet.spi.PacketSession;
import com.siberanka.interactiveholograms.packet.spi.PacketTransport;
import com.siberanka.interactiveholograms.packet.spi.command.DestroyFakeEntitiesCommand;
import com.siberanka.interactiveholograms.packet.spi.command.EntityMetadataCommand;
import com.siberanka.interactiveholograms.packet.spi.command.PacketCommand;
import com.siberanka.interactiveholograms.packet.spi.command.RotateFakeEntityCommand;
import com.siberanka.interactiveholograms.packet.spi.command.SetPassengersCommand;
import com.siberanka.interactiveholograms.packet.spi.command.SpawnFakeEntityCommand;
import com.siberanka.interactiveholograms.packet.spi.command.TeleportFakeEntityCommand;
import com.siberanka.interactiveholograms.packet.spi.interaction.InteractionEvent;
import com.siberanka.interactiveholograms.packet.spi.interaction.InteractionPacketHandler;
import com.siberanka.interactiveholograms.nms.api.packet.NmsPacketDispatcher;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

public class ExternalPacketEventsBackend implements PacketTransport {

    private final List<InteractionPacketHandler> handlers = new CopyOnWriteArrayList<>();
    private final NmsPacketDispatcher.Sender nativePacketSender = this::sendNativePacket;
    private PacketListenerAbstract listener;

    public static boolean checkCapabilities() {
        try {
            com.github.retrooper.packetevents.PacketEventsAPI<?> api = PacketEvents.getAPI();
            if (api == null || !api.isLoaded() || !api.isInitialized()) {
                return false;
            }
            return api.getEventManager() != null && api.getPlayerManager() != null;
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public void onLoad() {
        // Owned by external PacketEvents plugin
    }

    @Override
    public void onEnable() {
        if (!checkCapabilities()) {
            throw new IllegalStateException("External PacketEvents API is not loaded, initialized, or missing required managers.");
        }
        NmsPacketDispatcher.install(nativePacketSender);
        try {
            this.listener = new PacketListenerAbstract(PacketListenerPriority.NORMAL) {
                @Override
                public void onPacketReceive(PacketReceiveEvent event) {
                    if (event.getPacketType() == PacketType.Play.Client.INTERACT_ENTITY) {
                        WrapperPlayClientInteractEntity wrapper = new WrapperPlayClientInteractEntity(event);
                        Object eventPlayer = event.getPlayer();
                        if (!(eventPlayer instanceof Player)) return;
                        Player player = (Player) eventPlayer;

                        int entityId = wrapper.getEntityId();
                        WrapperPlayClientInteractEntity.InteractAction interactAction = wrapper.getAction();

                        InteractionEvent.ClickType clickType;
                        InteractionEvent.Hand hand = InteractionEvent.Hand.MAIN_HAND;

                        if (interactAction == WrapperPlayClientInteractEntity.InteractAction.ATTACK) {
                            clickType = InteractionEvent.ClickType.ATTACK;
                        } else if (interactAction == WrapperPlayClientInteractEntity.InteractAction.INTERACT) {
                            clickType = InteractionEvent.ClickType.INTERACT;
                            if (wrapper.getHand() == InteractionHand.OFF_HAND) {
                                hand = InteractionEvent.Hand.OFF_HAND;
                            }
                        } else if (interactAction == WrapperPlayClientInteractEntity.InteractAction.INTERACT_AT) {
                            clickType = InteractionEvent.ClickType.INTERACT_AT;
                            if (wrapper.getHand() == InteractionHand.OFF_HAND) {
                                hand = InteractionEvent.Hand.OFF_HAND;
                            }
                        } else {
                            return;
                        }

                        boolean sneaking = wrapper.isSneaking().orElse(false);

                        InteractionEvent interactionEvent = new InteractionEvent(player, entityId, clickType, hand, sneaking);
                        for (InteractionPacketHandler handler : handlers) {
                            if (handler.onInteraction(interactionEvent)) {
                                event.setCancelled(true);
                                break;
                            }
                        }
                    }
                }
            };
            PacketEvents.getAPI().getEventManager().registerListener(listener);
        } catch (Throwable failure) {
            listener = null;
            NmsPacketDispatcher.uninstall(nativePacketSender);
            if (failure instanceof RuntimeException) {
                throw (RuntimeException) failure;
            }
            if (failure instanceof Error) {
                throw (Error) failure;
            }
            throw new IllegalStateException("Failed to register PacketEvents interaction listener.", failure);
        }
    }

    @Override
    public void onDisable() {
        try {
            if (listener != null && PacketEvents.getAPI() != null && PacketEvents.getAPI().getEventManager() != null) {
                PacketEvents.getAPI().getEventManager().unregisterListener(listener);
                listener = null;
            }
        } finally {
            NmsPacketDispatcher.uninstall(nativePacketSender);
        }
        handlers.clear();
    }

    @Override
    public PacketSession session(Player player) {
        return new ExternalSession(player);
    }

    @Override
    public void registerInteractionHandler(InteractionPacketHandler handler) {
        handlers.add(handler);
    }

    @Override
    public void unregisterInteractionHandler(InteractionPacketHandler handler) {
        handlers.remove(handler);
    }

    @Override
    public boolean isExternal() {
        return true;
    }

    @Override
    public String getVersionString() {
        try {
            return PacketEvents.getAPI().getVersion().toString();
        } catch (Throwable t) {
            return "external-unknown";
        }
    }

    private static class ExternalSession implements PacketSession {
        private final Player player;

        ExternalSession(Player player) {
            this.player = player;
        }

        @Override
        public void send(PacketCommand command) {
            if (player == null || !player.isOnline()) return;
            User user = PacketEvents.getAPI().getPlayerManager().getUser(player);
            if (user == null) return;

            com.github.retrooper.packetevents.wrapper.PacketWrapper<?> wrapper = buildWrapper(command);
            if (wrapper != null) {
                user.sendPacket(wrapper);
            }
        }

        @Override
        public void sendBatch(PacketBatch batch) {
            if (player == null || !player.isOnline() || batch == null) return;
            User user = PacketEvents.getAPI().getPlayerManager().getUser(player);
            if (user == null) return;

            for (PacketCommand cmd : batch.getCommands()) {
                com.github.retrooper.packetevents.wrapper.PacketWrapper<?> wrapper = buildWrapper(cmd);
                if (wrapper != null) {
                    user.sendPacket(wrapper);
                }
            }
        }

        @Override
        public int getClientProtocolVersion() {
            if (player == null) return 0;
            User user = PacketEvents.getAPI().getPlayerManager().getUser(player);
            if (user != null && user.getClientVersion() != null) {
                return user.getClientVersion().getProtocolVersion();
            }
            return 0;
        }

        @SuppressWarnings("unchecked")
        private com.github.retrooper.packetevents.wrapper.PacketWrapper<?> buildWrapper(PacketCommand cmd) {
            switch (cmd.getCommandType()) {
                case SPAWN: {
                    SpawnFakeEntityCommand c = (SpawnFakeEntityCommand) cmd;
                    EntityType type = mapEntityType(c.getEntityType());
                    Location loc = new Location(c.getX(), c.getY(), c.getZ(), c.getYaw(), c.getPitch());
                    return new WrapperPlayServerSpawnEntity(c.getEntityId(), c.getUuid(), type, loc, c.getHeadYaw(), 0, null);
                }
                case METADATA: {
                    EntityMetadataCommand c = (EntityMetadataCommand) cmd;
                    List<EntityData<?>> dataList = new ArrayList<>();
                    for (LogicalMetadataEntry entry : c.getEntries()) {
                        EntityDataType<?> dataType = mapMetadataType(entry.getType(), entry.getValue());
                        Object val = entry.getValue();
                        if (entry.getType() == LogicalMetadataType.COMPONENT && val instanceof Optional) {
                            val = ((Optional<?>) val).orElse(null);
                        }
                        dataList.add(new EntityData(entry.getIndex(), (EntityDataType<Object>) dataType, val));
                    }
                    return new WrapperPlayServerEntityMetadata(c.getEntityId(), dataList);
                }
                case TELEPORT: {
                    TeleportFakeEntityCommand c = (TeleportFakeEntityCommand) cmd;
                    Location loc = new Location(c.getX(), c.getY(), c.getZ(), c.getYaw(), c.getPitch());
                    return new WrapperPlayServerEntityTeleport(c.getEntityId(), loc, c.isOnGround());
                }
                case ROTATE: {
                    RotateFakeEntityCommand c = (RotateFakeEntityCommand) cmd;
                    return new WrapperPlayServerEntityRotation(c.getEntityId(), c.getYaw(), c.getPitch(), false);
                }
                case SET_PASSENGERS: {
                    SetPassengersCommand c = (SetPassengersCommand) cmd;
                    return new WrapperPlayServerSetPassengers(c.getVehicleId(), c.getPassengerIds());
                }
                case DESTROY: {
                    DestroyFakeEntitiesCommand c = (DestroyFakeEntitiesCommand) cmd;
                    return new WrapperPlayServerDestroyEntities(c.getEntityIds());
                }
                default:
                    return null;
            }
        }

        private EntityType mapEntityType(LogicalEntityType type) {
            switch (type) {
                case TEXT_DISPLAY: return EntityTypes.TEXT_DISPLAY;
                case ITEM_DISPLAY: return EntityTypes.ITEM_DISPLAY;
                case BLOCK_DISPLAY: return EntityTypes.BLOCK_DISPLAY;
                case INTERACTION: return EntityTypes.INTERACTION;
                case ARMOR_STAND: return EntityTypes.ARMOR_STAND;
                default: return EntityTypes.ARMOR_STAND;
            }
        }

        private EntityDataType<?> mapMetadataType(LogicalMetadataType type, Object value) {
            switch (type) {
                case BYTE: return EntityDataTypes.BYTE;
                case VAR_INT: return EntityDataTypes.INT;
                case FLOAT: return EntityDataTypes.FLOAT;
                case STRING: return EntityDataTypes.STRING;
                case COMPONENT:
                    return (value instanceof Optional) ? EntityDataTypes.OPTIONAL_ADV_COMPONENT : EntityDataTypes.ADV_COMPONENT;
                case BOOLEAN: return EntityDataTypes.BOOLEAN;
                case ROTATION: return EntityDataTypes.ROTATION;
                case VECTOR3F: return EntityDataTypes.VECTOR3F;
                case QUATERNION: return EntityDataTypes.QUATERNION;
                case ITEM_STACK: return EntityDataTypes.ITEMSTACK;
                case BLOCK_STATE: return EntityDataTypes.BLOCK_STATE;
                case BRIGHTNESS: return EntityDataTypes.INT;
                default: return EntityDataTypes.BYTE;
            }
        }
    }

    private void sendNativePacket(Player player, Object packet) {
        if (player == null || packet == null || !player.isOnline()) {
            return;
        }
        User user = PacketEvents.getAPI().getPlayerManager().getUser(player);
        if (user == null) {
            return;
        }
        user.sendPacket(packet);
    }
}
