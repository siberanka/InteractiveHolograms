# PacketEvents-Only Packet Architecture

InteractiveHolograms uses the external PacketEvents plugin exclusively for sending and receiving hologram packets across the complete supported Minecraft version matrix.

## Subproject structure

- `:packet-spi`: Neutral transport commands, batches, sessions and interaction contracts.
- `:packet-external`: Typed backend using the unrelocated PacketEvents 2.x public API.
- `:nms:nms-common`: Fail-closed native-packet dispatcher shared by all version adapters.
- `:plugin`: Startup capability enforcement, renderer delegation and interaction routing.

## Transport guarantees

- **No direct connection writes:** Minecraft player-connection sends and direct Netty writes are absent. Native packet objects and PacketEvents wrappers both use `User.sendPacket`, so PacketEvents owns and can observe transmission.
- **No secondary injector:** The former per-player NMS channel listener and all embedded PacketEvents code were removed.
- **Hard dependency:** `plugin.yml` declares `depend: [packetevents]`. Runtime checks fail closed if the API singleton, event manager, player manager or required wrappers are unavailable.
- **Cross-version rendering:** Version adapters may still construct native packet objects to preserve exact metadata and legacy protocol behavior, but only the PacketEvents backend can dispatch them.
- **Development-build compatibility:** Stable PacketEvents 2.13.0 is the compile baseline. Version strings are diagnostic; compatible newer/dev 2.x builds are accepted by public capability checks.
