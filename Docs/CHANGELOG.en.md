# Changelog

## [0.6.1] - 2026-12-16

### Bug Fixes

- Always use `Hand.MAIN_HAND` for Easy Place interactions and swings after selecting the placement stack, preventing Fabric block-use callbacks from receiving a null hand.
- Consume pending piston placement state atomically and clear it after the interaction.
- Reset delayed screen and sign-editor suppression counters without allowing them to become negative.
- Keep crafter slot state local to each interaction so a previous crafter operation cannot affect later placements.
- Guard Easy Place against missing client, schematic, hit-result, placement-item, and block-specific hit data.
- Check that the schematic world exists before querying observer placement state.
- Handle missing, malformed, invalid, and unknown loosen-mode item configuration data with logged errors or warnings.
- Save loosen-mode configuration as UTF-8 through a temporary file before replacing the destination.
- Match hit-result packet serialization to Minecraft 1.21.1, which does not include the later world-border flag.
- Remove mixins targeting Creaking Heart and Multiface block classes that are not present in Minecraft 1.21.1.
- Remove hard-coded development account identifiers from the client run configuration.

### Compatibility

- Target Minecraft 1.21.1, Yarn 1.21.1+build.3, Fabric API 0.116.6+1.21.1, and Java 21.
- Use Litematica 0.19.58 and MaLiLib 0.21.9 as the 1.21.1 development dependencies.
- Replace the unsupported TickPredictor dependency with an internal client-thread tick scheduler.
- Use Minecraft 1.21.1 packet and inventory APIs for shift input, player rotation, creative inventory selection, and crafter slot updates.
- Declare the mod client-only and register its initializer as a client entrypoint.

### Performance Improvements

- Use monotonic time for placement cooldowns, remove expired entries periodically, and cap tracked positions to bound memory use.
- Load loosen-mode configuration once instead of rereading it for every placement lookup.
- Avoid shared mutable enum state when calculating block placement rotations.

### Code Refactoring

- Consolidate scheduled Easy Place work into a prepare-and-interact flow that selects the item before the delayed block interaction.
- Remove obsolete commented-out implementations and stale comments from source and build files.
- Simplify crafter slot inspection by using a per-interaction boolean array.
- Make rotation values immutable and use primitive arguments for the 1.21.1 movement packet.

### Documentation

- Rewrite the README in English with features, compatibility, installation, build instructions, and original-project credits.
- Name the remapped release artifact with the mod name, Minecraft target, and mod version.
