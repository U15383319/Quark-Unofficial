> **Unofficial port.** Quark Woven is a Fabric port of [Quark](https://quarkmod.net) made by a fan. It is not affiliated with, endorsed by or supported by the Quark team or Violet Moon. Please report problems with it [here](https://github.com/U15383319/Quark-Unofficial/issues), not to Quark.

Quark Woven brings Quark 4.0-463 for Minecraft 1.20.1 to Fabric, with the same content as the Forge version. The mod id is still `quark`, so worlds, data packs and resource packs made for Quark on Forge work with it.

## What's in it

Quark is a collection of small additions that stay close to vanilla, and almost every one of them can be turned off in its config. A few examples:

- **Building:** vertical slabs, hedges, leaf carpets, new stone types, wood variants of chests and ladders, thatch, paper lanterns and many more blocks.
- **Quality of life:** right-click harvesting, double doors that open together, inventory sorting, quick deposit into chests, chest searching, richer item tooltips, emotes and more.
- **Tools:** the pickarang, the trowel, the seed pouch, ancient tomes, color runes for enchantment glints.
- **Creatures:** toretoises, crabs, stonelings, shibas, foxhounds, wraiths and the forgotten.
- **World generation:** the glimmering weald cave biome, corundum crystals, fallen logs, blossom trees, spiral spires in the End and more.

The config screen opens from the **q** button on the title screen and the pause menu, as on Forge.

## Requirements

- **Zeta Woven**, the Fabric port of the Zeta library that Quark is built on (the Forge version of Zeta does not work on Fabric)
- **Fabric API** 0.92.9 or newer, which needs Fabric Loader 0.16.10 or newer
- **Forge Config API Port**, which keeps the config files in the same format as on Forge

Optional:

- **Quark Woven Oddities** turns on the Oddities content: backpacks, crates, pipes, magnets, matrix enchanting, the totem of holding and the tiny potato. It works like Quark Oddities on Forge.
- **Mod Menu** lists Quark Woven in its mod list, from which the config can also be opened.

Install it on both the client and the server.

## Differences from Quark on Forge

- No integrations with other mods yet: Quark's JEI, Lootr, TerraBlender and land-claim support are not ported.
- Wall hanging signs made from Quark wood drop hanging signs. On Forge they drop regular signs, which is a bug in Quark.
- After a config reload, recipe viewers may keep showing the old ingredients of config-dependent recipes until the game is restarted. The recipes themselves follow the new config.

It has been tested on dedicated servers and over LAN, and with Sodium and Iris, including shader packs.

## Credits

- **Quark** by Vazkii, WireSegal, MCVinnyq, Sully and other contributors: [website](https://quarkmod.net), [source](https://github.com/VazkiiMods/Quark).
- **Zeta** by Vazkii, quat, IThundxr, siuol, wiresegal, MehVahdJukaar and other contributors: [source](https://github.com/VazkiiMods/Zeta).
- **Java Universal Tween Engine** by Aurelien Ribon, under the Apache License 2.0.
- Fabric port by Gvxwsur. [Source code](https://github.com/U15383319/Quark-Unofficial)

## License

Quark is released under [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/), and so is this port, as an adaptation of it. You may share and adapt it for non-commercial purposes, as long as you credit the authors above, say what you changed and release your work under the same license.
