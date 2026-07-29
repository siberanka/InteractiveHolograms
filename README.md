# InteractiveHolograms

[![CI](https://github.com/siberanka/InteractiveHolograms/actions/workflows/ci.yml/badge.svg)](https://github.com/siberanka/InteractiveHolograms/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/siberanka/InteractiveHolograms)](https://github.com/siberanka/InteractiveHolograms/releases/latest)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue.svg)](LICENSE)

InteractiveHolograms is a packet-only hologram engine for Bukkit-compatible Minecraft servers. Text, item, block, model and interaction data are sent directly to clients; holograms and their automatic click hitboxes are not added to the server world as persistent entities.

## Highlights

- Packet-only rendering and PacketEvents-driven interaction hitboxes covering clickable holograms
- External PacketEvents-only transport for every outgoing packet and every interaction packet
- Viewer-specific multi-page text holograms with per-line spacing and per-page actions
- Text, item and block display controls: billboard, rotation, scale, translation, light, shadow, background, opacity and alignment
- Per-hologram visibility, permission, distance, persistence and update settings
- LEFT, RIGHT, SHIFT_LEFT and SHIFT_RIGHT actions with server-side distance, sneak and cooldown validation
- Atomic YAML persistence and command parity: yaw/pitch, background, and attribute mutations persist reliably
- One `/ih import` workflow for DecentHolograms, FancyHolograms, HolographicDisplays, CMI, FutureHolograms, GHolo and Holograms; Decent multi-page files remain one multi-page IH file
- Bounded, asynchronous import with path confinement, atomic writes and collision-safe overwrite backups
- Mixed MiniMessage, legacy `&`/`§`, RGB/hex, gradient, rainbow and 16/256/true-color ANSI codes
- PlaceholderAPI standard, bracket, relational and bounded nested expansion support
- CraftEngine custom-item IDs plus entity-free BetterModel and ModelEngine models
- Dynamic command completion for installed BetterModel models, MythicMobs mob types, ModelEngine models and their discoverable animations
- Context-aware editing completion that offers the selected line or setting's current value first
- Opt-in, bounded experimental scheduler/cache/hitbox/model/temporary-line tuning with safe defaults
- Full in-game editing through `/ih holograms ...`
- GitHub Releases update checks with an in-game clickable download link

## Documentation

The complete installation guide, YAML reference, commands, actions, migration procedure and integration examples are in the **[InteractiveHolograms Wiki](WIKI.md)**.

The generated `hologram-example.yml`, `config.yml` and `attribute-defaults.yml` files also document every available value inline.

## Quick start

1. Download the latest jar from [GitHub Releases](https://github.com/siberanka/InteractiveHolograms/releases/latest).
2. Install [PacketEvents](https://github.com/retrooper/packetevents/releases/latest) 2.13.0 or a compatible newer/dev 2.x build.
3. Put both jars in the server's `plugins` directory and restart the server. InteractiveHolograms deliberately refuses to enable if PacketEvents is absent or incompatible.
4. Create a hologram: `/ih holograms create TEXT welcome Welcome to the server!`
5. Add an interaction: `/ih holograms action welcome add RIGHT MESSAGE:<green>Hello!`
6. Edit display properties: `/ih holograms attribute welcome billboard FIXED`
7. Select an installed custom model: `/ih holograms model welcome BETTERMODEL <tab>`

Import an existing installation with `/ih import <source> [relative-path] [--overwrite]`. Source names and their default paths are available through tab completion.

Holograms are stored as individual files in `plugins/InteractiveHolograms/holograms/`.

## Building

JDK 21 is required to build the complete multi-version NMS matrix.

```bash
./gradlew clean test shadowJar
```

The release artifact is written to `plugin/build/libs/InteractiveHolograms-<version>.jar`.

## API

The Java package is `com.siberanka.interactiveholograms`. JitPack coordinates:

```groovy
repositories {
    maven { url = 'https://jitpack.io' }
}

dependencies {
    compileOnly 'com.github.siberanka:InteractiveHolograms:VERSION'
}
```

Replace `VERSION` with a published tag such as `v3.4.6`.

## Contributing and security

Issues and pull requests are welcome. For security-sensitive reports, avoid publishing exploit details until a maintainer has acknowledged the report. Changes should preserve the packet-only invariant, validate packet-originated input on the main server thread, and include tests where practical.

InteractiveHolograms is licensed under [GPL-3.0](LICENSE). Authors: d0by and siberanka.
