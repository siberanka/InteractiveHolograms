# External vs. Embedded PacketEvents

InteractiveHolograms features an **external-first, embedded-fallback** PacketEvents architecture.

## Selection Logic

1. **External Mode**: If an external PacketEvents plugin (`packetevents` / `PacketEvents`) is loaded on the server and is compatible, InteractiveHolograms selects `ExternalPacketEventsBackend`. The lifecycle of PacketEvents is managed by the external plugin.
2. **Embedded Mode**: If no external PacketEvents plugin is present, InteractiveHolograms selects `EmbeddedPacketEventsBackend`. InteractiveHolograms owns the `load`, `init`, and `terminate` lifecycle of its relocated embedded PacketEvents library.
3. **Incompatible External Mode**: If an external PacketEvents plugin is detected but is incompatible, InteractiveHolograms logs a severe error and fails closed, refusing to launch a second embedded injector to prevent Netty channel pipeline conflicts.
