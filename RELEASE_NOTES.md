# InteractiveHolograms 3.4.5 Release Notes

This release completes the PacketEvents-only transport migration.

## Packet transport

- PacketEvents is now a hard server dependency; InteractiveHolograms refuses to enable without a compatible initialized installation.
- Updated the compile baseline to PacketEvents 2.13.0 while retaining capability-based acceptance of compatible 2.13.1 development and future 2.x builds.
- Removed the embedded PacketEvents module, relocated fallback, duplicate backend classes and fallback lifecycle.
- Routed every modern wrapper packet and every version-specific native NMS packet through PacketEvents `User.sendPacket`.
- Removed all direct Minecraft player-connection sends.
- Removed the private NMS/Netty inbound channel handlers across all 36 server adapters.
- Unified modern display and legacy hologram click handling under the PacketEvents receive listener.

## Safety and verification

- Startup probes fail closed on missing API singleton, uninitialized managers, wrapper incompatibility or unsupported interaction entities.
- Added jar checks that reject embedded or unrelocated PacketEvents classes.
- Added dispatcher and source-invariant regression tests to prevent direct connection sends or private channel injectors from returning.
- Existing text, item, block, model, multipage, placeholder, import and automatic hitbox behavior remains on the same rendering paths; only packet transport ownership changed.

## Release validation

- Clean Gradle test/check/shadow build: successful.
- Automated tests: 566 passed across 57 suites, with no failures, errors or skipped tests.
- PacketEvents compatibility compile: 2.13.0 stable and 2.13.1-SNAPSHOT development API.
- Final jar verification: all 36 NMS adapters present; no embedded backend, private inbound injector or bundled PacketEvents implementation.
