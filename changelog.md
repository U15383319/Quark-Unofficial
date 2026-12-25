# Changelog

## Quark Woven 4.0.463.5+1.20.1 / Zeta Woven 1.0.30.5+1.20.1

### Requirements
- **Quark Woven** now requires **Zeta Woven** `>=1.0.30.5 <1.0.31`.

### Fixes
- **Matrix Enchanting:** fixed a client-side piece list refresh race in `MatrixEnchantingScreen`.
- **Corundum:** made `CorundumStyle.CRYSTAL_DATA` thread-safe for concurrent worldgen workers.

### Changes
- **Config Screen & Metadata:**
  - **Zeta Woven:** added `ZetaConfigHomeScreen#getHeaderName()` for customizable config screen titles and updated mod metadata URLs to `U15383319/quark-woven`.
  - **Quark Woven:** labeled the config home screen as `Quark Woven` with an unofficial Fabric port notice, replaced the official Violet Moon support links with the `U15383319/quark-woven` GitHub link (keeping Quark Website and Vazkii's Patreon), and updated repository/metadata URLs to `U15383319/quark-woven`.

## Quark Woven 4.0.463.4+1.20.1 / Zeta Woven 1.0.30.4+1.20.1

### Requirements
- **Quark Woven** now requires **Zeta Woven** `>=1.0.30.4 <1.0.31`.

### Fixes
- **Feeding Trough:**
  - **Zeta Woven:** fixed `PoiType` registration to use Fabric API's `PointOfInterestHelper` so registered block states are indexed in `PoiTypes.TYPE_BY_STATE` and animals can discover Feeding Troughs via `PoiManager` and walk over to eat from them. *(Note: Feeding Troughs already placed in existing worlds before this update need to be broken and re-placed once so their POI is recorded.)*
  - **Quark Woven:** fixed cached Feeding Trough `FakePlayer` reuse so stale players from closed servers or other dimensions are dropped and matched to the trough's current `ServerLevel`.
- **Shift Lock (Easy Transferring, upstream Quark #5161):** restricted Shift Lock to container screens where container transfer buttons are active, so enabling Shift Lock in a chest no longer keeps Shift stuck in the player's own inventory, crafting tables, or other non-container screens (while still remembering the toggle across chests).
- **Zeta Woven (upstream Zeta `fd9f312`):** backported the `ZetaPistonStructureResolver` fix, preventing a `ConcurrentModificationException` crash when sticky pistons push or pull multiple adjacent slime blocks stuck together.

## Quark Woven 4.0.463.3+1.20.1 / Zeta Woven 1.0.30.3+1.20.1

### Versioning
- Switched mod versions to 4-segment SemVer with Minecraft version build metadata (`4.0.463.3+1.20.1` / `1.0.30.3+1.20.1`) so Fabric Loader treats them as regular releases instead of SemVer prereleases (previously `4.0-463.woven.2` / `1.0-30.woven.2`), and jar filenames now include `+1.20.1` directly (`QuarkWoven-4.0.463.3+1.20.1.jar`). *(Note: when upgrading from `4.0-463.woven.2` / `1.0-30.woven.2`, update both Quark Woven and Zeta Woven together.)*

### Fixes
- Fixed the Tiny Potato block's default state being waterlogged when placed via `/setblock` or structures.
- **Zeta Woven:** fixed death-drop capture (`ZLivingDrops`) compatibility with mods that intercept player/entity drops early (such as PuzzlesLib and SophisticatedCore), ensuring Totem of Holding reliably spawns on death alongside them.
- **Zeta Woven:** fixed long config screen tooltips not wrapping to screen width and getting clipped by the scroll list's top/bottom edges.

## Quark Woven 4.0-463.woven.2 / Zeta Woven 1.0-30.woven.2

### Oddities & Config
- The Oddities content (backpacks, crates, pipes, magnets, matrix enchanting, totem of holding, tiny potato) is now part of Quark Woven, switched off by default: tick the Oddities category on the config screen to turn it on. The separate Quark Woven Oddities add-on is no longer needed and will not be released. *(If you played with `4.0-463.woven.1`, your config already has `oddities = true` under `[categories]` in `config/quark-common.toml`; set it to `false` if you don't want the Oddities content.)*
- **Zeta Woven:** categories can now be off by default in the config. Quark Woven `4.0-463.woven.2` requires this version.

### Mod Integrations
- **JEI** (tested with `15.49` and `15.74`): item information pages, matrix enchanting influences, anvil recipes for ancient tomes and repairs, slab-to-block and elytra duplication crafting, the backpack's crafting grid, and the crate screen.
- **EMI** (new; tested with `1.1.24`): same content as JEI support, with Zeta Woven hiding disabled content from EMI.
- **TerraBlender:** with TerraBlender installed, the Glimmering Weald generates in a Quark region of its own (general config: `terrablenderAddRegion`, `terrablenderRegionWeight`, `terrablenderModifyVanillaAnyway`), also bringing it to worlds made with Terralith.
- **Lootr** (tested with `0.7.35.86`): wood-variant structure chests placed by Quark convert to matching Lootr chests (per-player loot and matching wood textures).
- **Trinkets** (in place of Curios; tested with `3.7.2`): Totem of Holding restores trinkets to their original slots, and Better Elytra Rocket works with an elytra in a trinket slot.

### Fixes
- Information pages of items from other mods (and vanilla) now start with a `[Quark]` line instead of an untranslated key run together with the text (an upstream bug).
- Placing a shulker box (or any block whose item carries block entity data) into a bottled cloud now keeps its contents and name (an upstream bug).

## Quark Woven 4.0-463.woven.1 / Zeta Woven 1.0-30.woven.1 / Quark Woven Oddities 1.0.0

First release: an unofficial Fabric port of Quark 4.0-463 for Minecraft 1.20.1 (upstream commit `c1bb062`), with the same content as the Forge version.

### Overview & Requirements
- Requires **Zeta Woven**, **Fabric API** (`0.92.9+`, Fabric Loader `0.16.10+`), and **Forge Config API Port**. **Quark Woven Oddities** (optional) enables the Oddities content (backpacks, crates, pipes, magnets, matrix enchanting, totem of holding, tiny potato); **Mod Menu** is optional.
- **Zeta Woven** is based on Zeta `1.0-29.135` (the version Quark `4.0-463` is built against) plus the fix from Zeta `1.0-30`: an item from another mod that throws an exception when asked for its crafting remainder no longer breaks Zeta's recipe handling.
- Tested on a dedicated server, over LAN, and with **Sodium** + **Iris** (including shaders).

### Differences from Quark on Forge
- No integrations with other mods yet (JEI, Lootr, TerraBlender, land-claim mods).
- Wall hanging signs made of Quark wood drop hanging signs (they drop regular signs on Forge, an upstream bug).
- Recipe viewers may show stale ingredients for config-dependent recipes until the game restarts.
