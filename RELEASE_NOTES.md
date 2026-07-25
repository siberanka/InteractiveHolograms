# InteractiveHolograms 3.4.4 Release Notes (Pre-release)

This major architecture update migrates InteractiveHolograms to a **PacketEvents-Only** packet construction and interaction listening engine, completely eliminating direct NMS outbound packet sending (`connection.send`) and ProtocolLib dependencies for Minecraft 1.21.x – 26.x.

### Highlights & Compatibility Fixes
- **External PacketEvents Compatibility Fix**: Replaced naive boolean compatibility checks with a capability-based probe engine (`ExternalPacketEventsProbe`).
- **Dev & Snapshot Build Support**: Development builds (`2.13.0-SNAPSHOT`, `2.13.0-dev`, `git-abcdef`, timestamped snapshots) and future PacketEvents 2.x builds are accepted automatically as long as required wrapper/event capabilities pass.
- **Lifecycle & Deferred Core Enable**: If an external PacketEvents plugin is installed but still loading/enabling during `onLoad()`, `PacketRuntime` enters `WAITING_FOR_EXTERNAL_ENABLE` mode (suppressing embedded fallback) and listens for `PluginEnableEvent` to enable core hologram rendering as soon as PacketEvents is ready.
- **Unrelocated Class Leak Prevention**: Configured `:packet-embedded` to export `embeddedShadow` variant, preventing unrelocated `com.github.retrooper.packetevents` classes from leaking into the main shaded artifact.
- **Graduated Diagnostics**: Replaced generic `"Incompatible external PacketEvents"` error messages with precise diagnostic logs detailing class origin, classloader identity, and exact missing capabilities.
- **Gradle Verification Suite**: Added `verifyNoUnrelocatedPacketEventsClasses`, `verifyEmbeddedPacketEventsPresent`, and `verifyPacketEventsBackends` static tasks to ensure artifact integrity.

### Artifact Integrity
- **Gradle Build & Verification**: Passed `./gradlew clean test check shadowJar verifyNmsAdaptersInShadowJar verifyPacketEventsBackends verifyNoUnrelocatedPacketEventsClasses --no-build-cache`
- **Artifact**: `InteractiveHolograms-3.4.4.jar` (9,480,211 bytes)
- **SHA-256**: `B4D58EDDF91648AA8B8E23FA70D0A634EA12FAD9DCA2770D89580ECB805F8832`
