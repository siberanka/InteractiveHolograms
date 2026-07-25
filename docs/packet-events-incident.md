# Incident Report: InteractiveHolograms 3.4.4 External PacketEvents Probe Failure

## Summary

In version 3.4.4 pre-releases, servers running development builds of PacketEvents 2.x (e.g. `2.12.3+7c4dd0b03-SNAPSHOT`) encountered a startup error:

```text
[InteractiveHolograms] External PacketEvents binary incompatibility:
Failed to access PacketEvents event or player manager:
class com.siberanka.interactiveholograms.packet.ExternalPacketEventsProbe
cannot access a member of class
io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder$1
with modifiers "public"
```

InteractiveHolograms misclassified this as a `BINARY_INCOMPATIBLE` error and failed closed.

## Root Cause Analysis

1. **Package-Private Anonymous Runtime Implementation**: PacketEvents constructs its runtime `PacketEventsAPI` singleton instance via `SpigotPacketEventsBuilder`, returning an anonymous inner class instance (`SpigotPacketEventsBuilder$1`). While `SpigotPacketEventsBuilder$1` implements public methods like `getPlayerManager()`, the class `SpigotPacketEventsBuilder$1` itself is **package-private** to package `io.github.retrooper.packetevents.factory.spigot`.
2. **Reflection Access Control Bug**: `ExternalPacketEventsProbe` previously called `api.getClass().getMethod("getPlayerManager")`. `api.getClass()` returned the package-private class `SpigotPacketEventsBuilder$1`. Reflectively calling `.invoke(api)` on a `Method` whose declaring class is package-private from another package (`com.siberanka.interactiveholograms.packet`) violates Java access control rules, throwing an `IllegalAccessException`.
3. **Misclassified Probe Error**: `ExternalPacketEventsProbe` caught `Throwable` and reported `IllegalAccessException` as `Status.BINARY_INCOMPATIBLE`. The external PacketEvents plugin was completely healthy and compatible; the bug lay in InteractiveHolograms' reflection probe.

## Architectural Resolution

1. **Public Interface Reflection**: `ExternalPacketEventsProbe` now retrieves methods from the public interface `com.github.retrooper.packetevents.PacketEventsAPI.class` rather than `api.getClass()`. Method handles and reflective calls resolved from `PacketEventsAPI.class` are fully accessible across all classloader boundaries.
2. **No `setAccessible(true)` Hack**: Rejected quick hacks like `setAccessible(true)`. Reflecting against public API contracts respects JVM modularity and access control.
3. **Typed Direct Probe**: `:packet-external` exposes `ExternalPacketEventsBackend.checkCapabilities()`, calling public API methods directly without reflection.
4. **Exception Classification**: `IllegalAccessException` or probe reflection bugs are classified as `PROBE_INTERNAL_FAILURE` rather than blaming external PacketEvents. `InvocationTargetException` causes are unwrapped to inspect true `LinkageError` vs runtime initialization state.
