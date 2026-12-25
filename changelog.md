# Changelog

## Quark Woven 4.1.490.3+1.21.1 / Zeta Woven 1.1.41.3+1.21.1

### Requirements
- **Quark Woven** now requires **Zeta Woven** `>=1.1.41.3 <1.1.42`.

### Fixes
- **Matrix Enchanting:**
  - **Zeta Woven:** implemented `getEnchantmentValueZeta` in `FabricItemExtensions` (and defaulted `IZetaItemExtensions#getEnchantmentValueZeta` to `Item#getEnchantmentValue`) so enchantable items no longer report enchantability `0` and get permanently blocked from generating enchantment pieces.
  - **Zeta Woven:** updated `IZetaBlockExtensions#getEnchantPowerBonusZeta` to check `#minecraft:enchantment_power_provider` instead of only `minecraft:bookshelf`.
  - **Quark Woven:** reset `enchantability` and `zeroEnchantabilityButInTag` in `MatrixEnchantingTableBlockEntity#updateEnchantPower` whenever the target item changes or is removed; switched enchantment eligibility in `EnchantmentMatrix` to Fabric's `canBeEnchantedWith(..., EnchantingContext.PRIMARY)` to match upstream `supportsEnchantment`; fixed a client-side piece list refresh race in `MatrixEnchantingScreen`.
  - **Jade integration:** added a Matrix Enchanting power provider so Jade displays the Matrix Enchanter's actual bookshelf power (including short-block/water gaps and candle influencers) instead of vanilla enchanting table rules.
- **Forgotten:**
  - **Zeta Woven:** fixed `CheckSpawn#getResult()` in `FabricZEntityEvents` so uncancelled spawns return `true` (matching NeoForge `FinalizeSpawnEvent`), restoring natural Skeleton-to-Forgotten replacement below Y=0.
- **Corundum:** made `CorundumStyle.CRYSTAL_DATA` thread-safe for concurrent worldgen workers.
- **Config Screen & Metadata:** labeled the config home screen as `Quark Woven` with an unofficial Fabric port notice, pointed the GitHub button and mod metadata to `U15383319/quark-woven` (removing official Violet Moon support links), and completed missing `zh_cn` Zeta config UI translations.
- **Zeta Woven:** deduplicated unchanged config reload callbacks in `ConfigEventDispatcher` so saving in-game config no longer triggers a second reload message when the file watcher picks up the same write.

## Quark Woven 4.1.490.2+1.21.1 / Zeta Woven 1.1.41.2+1.21.1

### Requirements
- **Quark Woven** now requires **Zeta Woven** `>=1.1.41.2 <1.1.42`.

### Fixes
- **Feeding Trough:**
  - **Zeta Woven:** fixed `PoiType` registration to use Fabric API's `PointOfInterestHelper` so registered block states are indexed in `PoiTypes.TYPE_BY_STATE` and animals can discover Feeding Troughs via `PoiManager` and walk over to eat from them. *(Note: Feeding Troughs already placed in existing worlds before this update need to be broken and re-placed once so their POI is recorded.)*
  - **Quark Woven:** fixed cached Feeding Trough `FakePlayer` reuse so stale players from closed servers or other dimensions are dropped and matched to the trough's current `ServerLevel`.
- **Shift Lock (Easy Transferring, upstream Quark #5161):** restricted Shift Lock to container screens where container transfer buttons are active, so enabling Shift Lock in a chest no longer keeps Shift stuck in the player's own inventory, crafting tables, or other non-container screens (while still remembering the toggle across chests).

## Quark Woven 4.1.490.1+1.21.1 / Zeta Woven 1.1.41.1+1.21.1

First Minecraft 1.21.1 release: an unofficial Fabric port of Quark 4.1-490 (upstream commit `c9f818fc`) and Zeta 1.1-41 (upstream commit `569c38ef`), matching the content of the 1.21.1 NeoForge version.

### Overview & Requirements
- Versioning follows 4-segment SemVer with Minecraft version build metadata (`4.1.490.1+1.21.1` / `1.1.41.1+1.21.1`) so Fabric Loader treats releases as standard versions rather than SemVer prereleases.
- Requires **Zeta Woven** (`>=1.1.41.1 <1.1.42`), **Fabric API** `0.116.0+` (Fabric Loader `0.16.10+`, Java `21+`), and **Forge Config API Port** `21.1.0+`. **Biolith** (`3.0.14`) is bundled inside Quark Woven for Glimmering Weald underground biome placement.
- Oddities content (backpacks, crates, pipes, magnets, matrix enchanting, totem of holding, tiny potato) is built into Quark Woven and disabled by default; enable the Oddities category in the `q` config menu to turn it on.

### Mod Integrations
- **JEI** and native **EMI**: item info pages, matrix enchanting influences, ancient tome & repair anvil recipes, backpack crafting grid, crate screen, and config-disabled item hiding.
- **Jade**: tooltips for Quark chests, crates, potted blocks, and more.
- **Flan**: claim protection for Quark interactions.
- **Lootr**: wood-variant structure chests convert to matching Lootr chests.
- **Optimized Block Entities (OBE)**: compatible with Quark chests.
- **Trinkets** (in place of Curios): Totem of Holding restores trinkets to their slots; Better Elytra Rocket works with elytras in trinket slots.
- **Mod Menu**: opens the Quark config screen in addition to the `q` button.
- Tested on singleplayer, dedicated server, and with **Sodium** + **Iris** (including shaders).

### Fixes & Refinements
- Fixed double-door packet ordering so both doors and upper/lower halves stay synchronized on click.
- Fixed chat emote buttons and player emote render tick updates.
- Fixed Ancient Tomes registry lookup in creative tabs, JEI/EMI, and dungeon/stronghold loot.
- Fixed underground mob spawn cost scoping and Toretoise back-ore mining loot context (`BLOCK`).
- Fixed 1.21.1 ARGB alpha for backpacks (with leather-brown default), glass item frames, and tropical fish buckets; fixed Feeding Trough and Backpack screen handler opening; added `minecraft:lapis_lazuli` to `c:enchanting_fuels` for Matrix Enchanting; fixed Color Runes template rainbow glint and item glint render target.
- **Zeta Woven:** fixed death-drop capture (`ZLivingDrops`) compatibility with mods that intercept player/entity drops early (such as PuzzlesLib and SophisticatedCore), ensuring Totem of Holding reliably spawns on death alongside them.
- **Zeta Woven:** fixed long config screen tooltips not wrapping to screen width and getting clipped by the scroll list's top/bottom edges.
