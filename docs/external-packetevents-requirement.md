# External PacketEvents Requirement

InteractiveHolograms 3.4.5 and newer have one packet runtime: the PacketEvents plugin installed on the server.

## Startup contract

1. Bukkit loads and enables `packetevents` before InteractiveHolograms because it is a hard dependency.
2. InteractiveHolograms verifies the public API singleton, initialized state, event manager, player manager, entity wrappers and interaction entity support.
3. A compatible API starts the external backend and installs the only native-packet dispatcher.
4. Missing or incompatible capabilities disable InteractiveHolograms with a precise error. No embedded library or alternate injector is started.

PacketEvents version parsing is advisory. Stable 2.13.0 is the compile baseline; compatible 2.13.1-SNAPSHOT and future 2.x builds are accepted when the required public capabilities exist.

## Packet flow

- Modern logical commands become PacketEvents wrapper packets.
- Version-specific legacy/display renderers may construct a native Minecraft packet for exact metadata compatibility.
- Both forms are sent with the PacketEvents `User.sendPacket` API.
- Incoming entity interactions are handled by one PacketEvents receive listener.
- No InteractiveHolograms code writes directly to player connections or installs a Netty channel handler.
