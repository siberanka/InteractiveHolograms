# External vs. Embedded PacketEvents

InteractiveHolograms features an **external-first, capability-probed, embedded-fallback** PacketEvents architecture.

## Selection Logic

1. **External Mode**: If an external PacketEvents plugin (`packetevents` / `PacketEvents`) is loaded on the server, `ExternalPacketEventsProbe` performs capability verification (verifying API singleton, event manager, player manager, and required entity wrappers). If ready, `ExternalPacketEventsBackend` is selected.
2. **Dev & Snapshot Build Support**: Version parsing is used for advisory diagnostics. Pre-release builds (`2.13.0-SNAPSHOT`, `git-abcdef`, timestamped snapshots) and future 2.x releases are supported seamlessly if required capabilities pass.
3. **Deferred Core Enable**: If an external PacketEvents plugin is detected but its API is not initialized during `onLoad()`, InteractiveHolograms enters `WAITING_FOR_EXTERNAL_ENABLE` state, suppressing embedded fallback. It listens for `PluginEnableEvent` to start external mode as soon as PacketEvents enables.
4. **Embedded Mode**: If no external PacketEvents plugin is present on the server, `EmbeddedPacketEventsBackend` is selected. InteractiveHolograms owns the `load`, `init`, and `terminate` lifecycle of its relocated embedded PacketEvents library (`com.siberanka.interactiveholograms.embedded.packetevents`).
5. **Fail-Closed Strategy**: If an external PacketEvents plugin exists but suffers from duplicate class leaks, missing capabilities, or binary incompatibility, InteractiveHolograms fails closed safely with precise diagnostic logs, refusing to launch a second embedded injector alongside the active external plugin.
