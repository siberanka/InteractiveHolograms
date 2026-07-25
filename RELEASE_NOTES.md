# InteractiveHolograms 3.4.4 Release Notes (Pre-release)

This major architecture update migrates InteractiveHolograms to a **PacketEvents-Only** packet construction and interaction listening engine, completely eliminating direct NMS outbound packet sending (`connection.send`) and ProtocolLib dependencies for Minecraft 1.21.x – 26.x.

### Highlights
- **100% PacketEvents Outbound Rendering**: TextDisplay, ItemDisplay, BlockDisplay, and Interaction entities are now constructed and sent exclusively via PacketEvents API wrappers (external or embedded relocated fallback).
- **Modular SPI & Classloader Isolation**: Created `:packet-spi` for neutral entity commands, `:packet-external` for unrelocated external PacketEvents API calls, and `:packet-embedded` for isolated pre-shaded embedded PacketEvents (`com.siberanka.interactiveholograms.embedded.packetevents`).
- **Zero ProtocolLib Dependency**: Completely removed ProtocolLib imports, API calls, hooks, and listeners from InteractiveHolograms source and descriptor files. Note that if ProtocolLib is installed on the server, its global Netty pipeline injector may still intercept outbound channel traffic from any plugin.
- **Single Inbound PacketEvents Interaction Listener**: Removed legacy per-player NMS channel injectors for supported versions. Inbound clicks (LEFT, RIGHT, SHIFT_LEFT, SHIFT_RIGHT, ATTACK, INTERACT, INTERACT_AT) are handled by a single PacketEvents listener reading sneaking state directly from packet payloads.
- **Fail-Closed Strategy**: If an incompatible/outdated external PacketEvents plugin is detected, InteractiveHolograms fails closed safely rather than initializing a duplicate embedded injector alongside the active external plugin.
- **Silent Synthetic Packet Policy**: Outbound display entity packets use `sendPacketSilently` to minimize event loop listener overhead.

### Artifact Integrity
- **Gradle Build & Verification**: Passed `./gradlew clean test shadowJar verifyNmsAdaptersInShadowJar verifyPacketEventsBackends --no-build-cache`
- **Artifact**: `InteractiveHolograms-3.4.4.jar` (9,381,101 bytes)
- **SHA-256**: `40D5CDE05D868FF2020A196C791F48ABCC85FB7DB55E0F86DE5C25F3A7051291`
