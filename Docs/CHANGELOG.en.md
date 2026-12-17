# Changelog

All notable changes to EasyPlaceFix are documented in this file.
This changelog follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and releases are versioned according to Semantic Versioning.

## [Unreleased]

### Changed

- Add the GitHub repository and issue tracker links to the Fabric mod metadata.
- Credit the original project author alongside the current fork maintainer.

## [0.6.2] - 2026-12-17

### Added

- Add an internal client-thread tick scheduler, removing the TickPredictor runtime dependency.
- Add EasyPlaceFix options to Litematica's configuration screens.
- Add a README with features, compatibility, installation, build instructions, and original-project credits.

### Changed

- Target Minecraft 1.21.1, Yarn 1.21.1+build.3, Fabric API 0.116.6+1.21.1, and Java 21.
- Use Litematica 0.19.58 and MaLiLib 0.21.9 as the 1.21.1 development dependencies.
- Update shift input, player rotation, creative inventory selection, packet handling, and crafter slot updates for Minecraft 1.21.1.
- Declare the mod client-only and register its initializer as a client entrypoint.
- Explicitly disable remapping for GUI mixins targeting Litematica classes.
- Apply EasyPlaceFix with Litematica's `AUTO` protocol, including single-player, instead of restricting placement to `SLAB_ONLY`.
- Send directional rotation immediately before delayed placement so intervening movement packets cannot override it.
- Use monotonic time for placement cooldowns, remove expired entries periodically, and cap tracked positions.
- Load loosen-mode configuration once and avoid shared mutable enum state when calculating placement rotations.
- Consolidate scheduled Easy Place work and simplify per-interaction crafter slot inspection.
- Name the remapped JAR with the mod name, Minecraft version, and mod version.
- Rewrite source comments to remove stale or unnecessary explanations and retain only useful technical context.

### Fixed

- Always use `Hand.MAIN_HAND` for Easy Place interactions and swings after selecting the placement stack, preventing Fabric block-use callbacks from receiving a null hand.
- Consume pending piston placement state atomically and clear it after interaction.
- Reset delayed screen and sign-editor suppression counters without allowing them to become negative.
- Keep crafter slot state local to each interaction so previous operations cannot affect later placements.
- Guard Easy Place against missing client, schematic, hit-result, placement-item, and block-specific hit data.
- Check that the schematic world exists before querying observer placement state.
- Handle missing, malformed, invalid, and unknown loosen-mode item configuration data with logged errors or warnings.
- Save loosen-mode configuration as UTF-8 through a temporary file before replacing the destination.
- Match hit-result packet serialization to Minecraft 1.21.1, which does not include the later world-border flag.
- Use valid private shadow declarations for the Minecraft and Litematica methods accessed by mixins.

### Removed

- Remove mixins targeting Creaking Heart and Multiface block classes that are not present in Minecraft 1.21.1.
- Remove hard-coded development account identifiers from the client run configuration.
