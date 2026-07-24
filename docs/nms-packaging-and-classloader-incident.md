# Leaf 1.21.11 NMS Packaging & Classloader Incident Report

## 1. Executive Summary

During startup on Leaf 1.21.11 (`leaf-1.21.11-173-418f4f9`), `InteractiveHolograms 3.4.2` failed with a chain of three consecutive production errors:
1. `Unsupported server version: paper_v1_21_R7` (despite adapter source existing in `nms/nms-paper_v1_21_R7`).
2. `NullPointerException` during `disable()` in `NmsPacketListenerService.shutdown()`.
3. `java.lang.IllegalStateException: zip file closed` on subsequent incoming player Netty connections.

---

## 2. Root Cause Analysis

### Root Cause 1: Missing NMS Adapter Artifact in Shaded Jar
In `nms/build.gradle`:
```groovy
dependencies {
    childProjects.values().collect { child ->
        implementation files("$rootDir/nms/${child.project.name}/build/libs/${child.project.name}.jar")
    }
}
```
`nms/build.gradle` relied on hardcoded string file paths to child jar files. Paperweight Userdev subproject `nms-paper_v1_21_R7` produces reobf/Mojang production artifacts whose filenames did not match `$rootDir/nms/nms-paper_v1_21_R7/build/libs/nms-paper_v1_21_R7.jar`. As a result, `com/siberanka/interactiveholograms/nms/paper_v1_21_R7/NmsAdapterImpl.class` was omitted from the final shaded jar distribution.

### Root Cause 2: Lower-Level Disable Call & Partial Initialization NPE
`initializeNmsAdapter()` caught the `ClassNotFoundException` and called `Bukkit.getPluginManager().disablePlugin(plugin)`. However, `initializeNmsAdapter()` was a `void` method and did not interrupt caller execution in `InteractiveHolograms.enable()`. Execution continued, hit subsequent uninitialized subsystems, and Bukkit triggered `onDisable()`. `InteractiveHolograms.disable()` attempted to call `nmsPacketListenerService.shutdown()`, but `nmsPacketListenerService` was `null`, throwing `NullPointerException`.

### Root Cause 3: PacketEvents Netty Channel Handler Classloader Leak
In `InteractiveHologramsPlugin.onDisable()`:
```java
InteractiveHologramsAPI.onDisable();
if (packetRuntime != null) {
    packetRuntime.onDisable();
}
```
Because `InteractiveHologramsAPI.onDisable()` threw a `NullPointerException` (Root Cause 2), execution NEVER reached `packetRuntime.onDisable()`! The embedded PacketEvents `ServerChannelHandler` remained registered in Netty's server pipeline. When new players connected, Netty called `ServerChannelHandler.channelRead`, which tried to load classes from the disabled plugin's closed jar, throwing `java.lang.IllegalStateException: zip file closed` and breaking all incoming server connections.

---

## 3. Architecture Resolution

1. **Gradle Project Dependencies**: Replaced fragile `implementation files(...)` in `nms/build.gradle` with explicit project dependencies (`implementation project(child.path)`), ensuring all child NMS modules and Paperweight reobf artifacts are included in ShadowJar.
2. **Build Verification Task**: Added `verifyNmsAdaptersInShadowJar` task to inspect shadowJar contents and fail the build if any declared NMS adapter class is missing.
3. **Transactional Lifecycle**: `initializeNmsAdapter()` throws `InteractiveHologramsNmsException` on failure instead of calling `disablePlugin()` directly. `InteractiveHologramsAPI` marks `enabled = true` ONLY after successful enable.
4. **Null-Safe Partial Cleanup**: `InteractiveHolograms.disable()` checks for nulls and catches subsystem exceptions individually.
5. **Guaranteed PacketRuntime Teardown**: `InteractiveHologramsPlugin.onDisable()` wraps `packetRuntime.onDisable()` in a `finally` block, ensuring Netty channel handlers are always uninstalled.
