# PacketEvents-Only Packet Architecture

InteractiveHolograms uses PacketEvents exclusively for generating, batching, sending, and receiving display entity packets on Minecraft 1.21.x – 26.x.

## Subproject Structure

- `:packet-spi`: Neutral interfaces (`PacketTransport`, `PacketSession`, `PacketBatch`, `PacketCommand`, `InteractionPacketHandler`). Contains no PacketEvents or NMS dependencies.
- `:packet-external`: Typed backend using unrelocated PacketEvents 2.x API (`com.github.retrooper.packetevents`). Used when PacketEvents is installed as a server plugin.
- `:packet-embedded`: Typed backend using relocated PacketEvents 2.x API (`com.siberanka.interactiveholograms.embedded.packetevents`). Used as a fallback when PacketEvents is absent from the server.
- `:plugin`: Handles runtime transport selection, renderer delegation, and interaction routing.

## Features & Transport Safety

- **No Outbound NMS Packet Sending**: Direct NMS packet creation and `ServerCommonPacketListenerImpl.send` / `Connection.send` calls are completely eliminated on supported versions.
- **Classloader Boundary**: No PacketEvents wrapper or event object ever crosses the SPI boundary between `:plugin` and `:packet-external` / `:packet-embedded`.
