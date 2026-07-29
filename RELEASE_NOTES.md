# InteractiveHolograms 3.4.6 Release Notes

This release adds an opt-in, bounded performance-tuning layer while preserving the PacketEvents-only architecture and all default 3.4.5 behavior.

## Experimental optimization controls

- Added `experimental-optimizations.enabled`, disabled by default. Every nested setting is ignored until the master switch is enabled.
- Added independently bounded modern logical, visibility and post-processing intervals and per-cycle display budgets.
- Added `ROUND_ROBIN` work distribution to prevent low budgets from starving later holograms; `SEQUENTIAL` remains available.
- Added configurable legacy visibility, packet-hitbox and packet-model synchronization intervals.
- Added separate hitbox and model per-cycle work budgets.
- Added configurable BetterModel, MythicMobs and ModelEngine catalog cache lifetime.
- Added a reloadable bounded MiniMessage/legacy/ANSI formatted-text LRU size.
- Added a global active temporary packet-line limit covering damage, healing and public temporary holograms, with `DROP_OLDEST` and `DROP_NEWEST` policies.

## Configuration safety

- Every numeric value is clamped to a documented safe range.
- Invalid string choices fall back to safe defaults.
- Existing `config.yml` files receive the complete commented section automatically through an atomic update.
- A timestamped config backup is created before the new section is appended.
- `/ih reload` applies scheduler periods, work budgets, cache sizes and limits without a server restart.

## Compatibility

- PacketEvents remains a hard dependency and the only packet transport.
- No Bukkit world entities, direct connection sends, embedded packet backend or private inbound channel injector were introduced.
- Text, item, block, model, multipage, import, PlaceholderAPI, damage/healing and click-hitbox behavior remains available.
