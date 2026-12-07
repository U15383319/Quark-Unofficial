# Quark Woven (Fabric 1.21.1)

An **unofficial** Fabric port of [Quark](https://quarkmod.net) for Minecraft 1.21.1 (the 1.20.1 port is maintained on the [`1.20.1-fabric`](https://github.com/U15383319/Quark-Unofficial/tree/1.20.1-fabric) branch). The content matches Quark 1.21.1 on NeoForge.

The mod ids are still `quark` and `zeta`, so worlds, data packs and resource packs made for the NeoForge/Forge version work with it.

> This project is not affiliated with, endorsed by or supported by the Quark team or Violet Moon. Please report problems with this port here, not to Quark.

## Installation

Like Quark on NeoForge, Quark Woven needs the Zeta library. Put these in your `mods` folder:

- **Quark Woven** (`QuarkWoven-4.1.490.N+1.21.1.jar`)
- **Zeta Woven** (`ZetaWoven-1.1.41.N+1.21.1.jar`): the Fabric port of Zeta. Versions follow 4-segment SemVer `<upstream>.<portRev>+<mc>`; each Quark Woven release accepts a matching range of Zeta Woven versions.
- [Fabric API](https://modrinth.com/mod/fabric-api) 0.116.0 or newer, which needs Fabric Loader 0.16.10 or newer (Java 21+)
- [Forge Config API Port](https://modrinth.com/mod/forge-config-api-port) 21.1.0 or newer, which keeps the config files in the same format as on NeoForge

Biolith is bundled inside Quark Woven for Glimmering Weald underground biome placement (no separate install needed).

Optional:

- [JEI](https://modrinth.com/mod/jei): Quark's JEI support is included (item information pages, matrix enchanting influences, anvil recipes for ancient tomes and repairs, the backpack's crafting grid and more), as on NeoForge.
- [EMI](https://modrinth.com/mod/emi): the same, natively (upstream Quark has no EMI support); disabled content is hidden from EMI too.
- [Jade](https://modrinth.com/mod/jade): tooltips for Quark chests, crates, potted blocks and more.
- [Flan](https://modrinth.com/mod/flan): claim protection support for Quark interactions.
- [Lootr](https://modrinth.com/mod/lootr): Quark's wood variant chests in structures become Lootr chests.
- [Optimized Block Entities (OBE)](https://modrinth.com/mod/obe): keeps Quark chests compatible with OBE's block entity rendering optimizations.
- [Trinkets](https://modrinth.com/mod/trinkets): replaces Curios (the totem of holding puts trinkets back in their slots, and Better Elytra Rocket works with an elytra in a trinket slot).
- [Mod Menu](https://modrinth.com/mod/modmenu): adds a mod list from which Quark's config can also be opened. Without it, the config is opened with the "q" button on the title screen and the pause menu, as on NeoForge.

## Differences from Quark on NeoForge

- Quark's support for Curios, which doesn't exist on Fabric, is replaced by Trinkets support. Upstream's JEI, Jade, Flan, Lootr and OBE integrations are ported, and EMI support is added.
- The Oddities content (backpacks, crates, pipes, magnets, matrix enchanting, the totem of holding and the tiny potato) is part of Quark Woven but switched off by default: tick the Oddities category on the config screen to turn it on. On NeoForge it needs the separate Quark Oddities add-on.
- Config screen tooltips wrap to screen width and render above the scroll list so long descriptions are never clipped.
- Death-drop capture in Zeta Woven is compatible with mods that intercept player/entity drops early (such as PuzzlesLib and SophisticatedCore), keeping the totem of holding working alongside them.
- Tested with Sodium and Iris (including shader packs).
- After a config reload, recipe viewers may keep showing the old ingredients for config-dependent recipes; the recipes themselves follow the new config.
- At startup the log says "No data fixer registered for ..." for each Quark entity. Vanilla prints this for every modded entity and it is harmless.

## Credits

- **Quark** by Vazkii, WireSegal, MCVinnyq, Sully and other contributors. Website <https://quarkmod.net>, source <https://github.com/VazkiiMods/Quark>. This port is based on its `master` branch (NeoForge 1.21.1, `4.1-490`, commit `c9f818fc`).
- **Zeta** by Vazkii, quat, IThundxr, siuol, wiresegal, MehVahdJukaar and other contributors. Source <https://github.com/VazkiiMods/Zeta>. This repository contains the source of its `main` branch (NeoForge 1.21.1, `1.1-41`, commit `569c38ef`), ported and released as Zeta Woven.
- **Java Universal Tween Engine** by Aurelien Ribon. Source <https://github.com/AurelienRibon/universal-tween-engine>, Apache License 2.0; included with Quark in `src/main/java/aurelienribon`.

## Changes

This project is an adaptation of the works above. The main changes:

- Zeta's NeoForge implementation is replaced by a Fabric one (`org.violetmoon.zetaimplfabric`), and the code in Quark and Zeta that used NeoForge APIs is adapted.
- NeoForge data pack conditions and loot modifiers are converted to their Fabric equivalents (`fabric:load_conditions`, `fabric:type`, and `LootTableEvents.MODIFY`).
- Biolith for Fabric (`biolith-fabric`) is bundled in place of `biolith-neoforge`.
- Integrations with JEI, Jade, Flan, Lootr, OBE and Trinkets (in place of Curios) are ported, and EMI support is added.

The unmodified 1.21.1 upstream source is saved in commit `bbd55d8`; diff against it with git to see every change. Release notes are in [changelog.md](changelog.md), and notes on the port (in Chinese) are in [PORTING.md](PORTING.md).

## Building

```
./gradlew :zeta:build :build
```

Gradle and Minecraft 1.21.1 both require Java 21. Quark Woven is built to `build/libs` and Zeta Woven to `zeta/build/libs`. `./gradlew runGametest` runs the game tests; [PORTING.md](PORTING.md) lists the other tasks, including the production checks against the released jars.

## License

Quark and Zeta are released under [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/) (Attribution-NonCommercial-ShareAlike 3.0). As an adaptation, this port is released under the same license; the full text is in [LICENSE.md](LICENSE.md) (for Zeta, [zeta/LICENSE.md](zeta/LICENSE.md)):

- no commercial use;
- if you redistribute or adapt this project, keep the credits and license notice above, say what you changed, and release it under the same license.

The Java Universal Tween Engine is under the [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0); its license and notice are in [src/main/java/aurelienribon/LICENSE](src/main/java/aurelienribon/LICENSE) and [NOTICE](src/main/java/aurelienribon/NOTICE), and are also included in the jar.

The icons of Quark Woven and Zeta Woven were made for this port and are not Quark's logo.
