# InteractiveHolograms 3.4.4 Release Notes (Pre-release)

This update resolves the `IllegalAccessException` probe error on servers running external development builds of PacketEvents 2.x (e.g. `2.12.3+7c4dd0b03-SNAPSHOT`).

### Key Fixes & Enhancements

1. **Public Interface Probe Reflection**:
   - Resolved probe failure where `ExternalPacketEventsProbe` attempted reflection against `api.getClass()` (`SpigotPacketEventsBuilder$1`, a package-private anonymous implementation class), triggering `IllegalAccessException`.
   - Method lookup is now performed against the public interface `com.github.retrooper.packetevents.PacketEventsAPI.class`, ensuring seamless cross-package reflective invocation across all classloaders without using `setAccessible(true)` hacks.
2. **Direct Typed Probe**:
   - Exposed `ExternalPacketEventsBackend.checkCapabilities()` in `:packet-external` for direct typed checking of API loaded, initialized, and manager states without reflection.
3. **Probe Access Error Classification**:
   - Differentiated reflection probe access errors (`PROBE_INTERNAL_FAILURE`) from real binary incompatibilities (`BINARY_INCOMPATIBLE`).
   - Unwrapped `InvocationTargetException` to inspect `getCause()` for `LinkageError` vs. transient startup state.
4. **Interaction Listener Thread Safety & Parity**:
   - Switched interaction listener handler list to `CopyOnWriteArrayList`, eliminating handler locks during event dispatch callbacks.
   - Enhanced metadata component type mapping (`ADV_COMPONENT` vs. `OPTIONAL_ADV_COMPONENT`) for TextDisplay components.

### Artifact Verification
- **Gradle Verification Suite**: Passed `./gradlew clean test check shadowJar verifyNmsAdaptersInShadowJar verifyPacketEventsBackends verifyNoUnrelocatedPacketEventsClasses --no-build-cache`
- **Unit Tests**: Passed **580 unit tests** (including new `AnonymousClassAccessReflectionTest`).
- **Artifact**: `InteractiveHolograms-3.4.4.jar` (9,481,233 bytes)
- **SHA-256**: `B15EA028D72C206B2B12C4AD46D5831BF48B0692B906282AF826F40636E0B3FE`
