# InteractiveHolograms 3.4.3 Release Notes

This patch release fixes a production error chain on **Leaf 1.21.11** involving missing NMS adapter artifacts, partial startup NPEs, and PacketEvents Netty handler classloader leaks.

### Fixed Issues
- **Leaf 1.21.11 NMS Adapter Packaging**: Replaced string-based file dependencies in `nms/build.gradle` with Gradle reobfJar task dependencies, ensuring `paper_v1_21_R7/NmsAdapterImpl.class` and all 36 declared NMS adapter classes are packaged into the final shaded jar.
- **ShadowJar Verification Task**: Added `verifyNmsAdaptersInShadowJar` Gradle task that inspects the final shadowJar and fails the build if any declared NMS adapter class is missing.
- **NMS Factory Diagnostic Error Messages**: Updated `NmsAdapterFactory` to distinguish between missing adapter classes (`ClassNotFoundException`) and server linkage failures (`LinkageError`).
- **Transactional Plugin Enable Lifecycle**: `initializeNmsAdapter()` throws an exception on failure instead of calling `disablePlugin()` directly. `InteractiveHologramsAPI` marks `enabled = true` ONLY after full successful initialization.
- **Null-Safe Partial Initialization Teardown**: `InteractiveHolograms.disable()` checks for null references and handles individual subsystem teardowns safely without NPEs when initialization fails halfway.
- **PacketEvents Netty Handler Leak Prevention**: Updated `InteractiveHologramsPlugin.onDisable()` with a `finally` block to ALWAYS execute `packetRuntime.onDisable()`, guaranteeing embedded PacketEvents Netty channel handlers are uninstalled so no `zip file closed` errors occur on player joins.

### Verification & Artifact Integrity
- **Gradle Build & Tests**: Passed `./gradlew clean test check shadowJar verifyNmsAdaptersInShadowJar --no-build-cache`
- **Artifact**: `InteractiveHolograms-3.4.3.jar` (9,448,595 bytes)
- **SHA-256**: `63F59BDF4D1091B625065A02AB61F6DFB0D17042A7FC2C8BF829D53E2B331274`
