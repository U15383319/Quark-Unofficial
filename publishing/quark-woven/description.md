> Unofficial Fabric port of [Quark](https://quarkmod.net), not affiliated with the Quark team. Please report problems [here](https://github.com/U15383319/Quark-Unofficial/issues), not to Quark.

Quark for Fabric (Minecraft **1.21.1** based on Quark 4.1-490, and **1.20.1** based on Quark 4.0-463), with the same content as the NeoForge/Forge version: small additions that stay close to vanilla, almost all of which can be turned off in the config.

- **Building:** vertical slabs, hedges, leaf carpets, new stone types, chest and ladder variants, thatch, paper lanterns and many more blocks.
- **Quality of life:** right-click harvesting, double doors, inventory sorting, quick deposit, chest searching, richer tooltips, emotes.
- **Tools:** pickarang, trowel, seed pouch, ancient tomes, color runes.
- **Creatures:** toretoises, crabs, stonelings, shibas, foxhounds, wraiths, the forgotten.
- **World generation:** glimmering weald, corundum, fallen logs, blossom trees, spiral spires.

The config opens from the **q** button on the title screen and the pause menu. The mod id is still `quark`, so worlds and data packs from the NeoForge/Forge version carry over.

## Requirements

- **Zeta Woven**
- **Fabric API** (0.116.0+ on 1.21.1; 0.92.9+ on 1.20.1)
- **Forge Config API Port**

Optional: **Mod Menu**. (On 1.21.1, **Biolith** is bundled for Glimmering Weald generation.)

## Works with

- **JEI** and **EMI**: information pages, matrix enchanting influences, anvil recipes and more.
- **Jade** (1.21.1): tooltips for Quark chests, crates, potted blocks and more.
- **Flan** (1.21.1): claim protection support for Quark interactions.
- **Optimized Block Entities (OBE)** (1.21.1): compatible with Quark chests.
- **TerraBlender** (1.20.1): the glimmering weald gets a region of its own.
- **Lootr**: the wood variant chests in structures become Lootr chests.
- **Trinkets**: the totem of holding puts trinkets back, Better Elytra Rocket accepts an elytra in a trinket slot.
- **Sodium** and **Iris**, including shader packs.

## Differences from the NeoForge/Forge version

- The Oddities content (backpacks, crates, pipes, magnets, matrix enchanting, totem of holding, tiny potato) is included but off by default: tick the Oddities category on the config screen. On NeoForge/Forge it needs the Quark Oddities add-on.
- Trinkets instead of Curios, which is NeoForge/Forge only. EMI support is new.
- Some upstream bugs are fixed (such as wall hanging signs dropping hanging signs on 1.20.1, shulker boxes placed into bottled clouds keeping contents, and tiny potatoes defaulting to non-waterlogged).

## Credits

[Quark](https://github.com/VazkiiMods/Quark) by Vazkii, WireSegal, MCVinnyq, Sully and contributors. Fabric port by Gvxwsur ([source](https://github.com/U15383319/Quark-Unofficial)). Licensed under [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/), like Quark.
