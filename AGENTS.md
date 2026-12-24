# 项目简介

`quark-woven`（本地目录 `Quark-Unofficial`）仓库是 Quark 模组的 Fabric 非官方移植版，发布名为 **Quark Woven**（Zeta 的移植版为 **Zeta Woven**，单独发布）。当前 `main` 分支目标 Minecraft 版本为 `1.21.1`，内容与 1.21.1 NeoForge 版保持一致（原 1.20.1 Fabric 移植版备份在 `1.20.1-fabric` 分支）。只有显示名称、描述和 jar 文件名用 Woven；模组 ID 与包名保持 `quark` / `zeta` / `org.violetmoon.quark` 不变，以保证方块物品 ID、数据包、资源包和存档兼容。

# 移植来源

- Quark：原项目位于 `https://github.com/VazkiiMods/Quark`，使用 `master` 分支（NeoForge 1.21.1，`4.1-490`，提交 `c9f818fc00de9fd077adb008d5fdf3b13736687f`）。
- Zeta：Quark 依赖的模块化框架，原项目位于 `https://github.com/VazkiiMods/Zeta`，使用 `main` 分支（NeoForge 1.21.1，`1.1-41`，提交 `569c38ef788f27b5b26e224eb35f8e59fdc7ee13`，包含对 `#88` `DeferredFeature` 空配置 NPE 的修复）。
- 本机上游克隆的位置、本地提交约定等信息记在 `AGENTS.local.md` 中（已被 `.gitignore` 忽略，不提交）。
- 未修改的 1.21.1 上游源码保存在基线提交 `bbd55d8` 中，可用 `git show bbd55d8:<路径>` 或 `git diff bbd55d8 HEAD -- src/main src/generated zeta/src/main` 对照原始 NeoForge 代码（包括已删除的 `zetaimplforge`）。
- 1.20.1 Fabric 移植的完整实现与参考代码保存在 `1.20.1-fabric` 分支，可用 `git show 1.20.1-fabric:<路径>` 查阅。

# 构建

- Gradle 多项目：根项目为 Quark（`src/main` + `src/generated`），子项目 `:zeta` 为内置的 Zeta（`zeta/`），作为独立模组 Zeta Woven 单独发布（不打包进 Quark）。oddities 类别是 Quark 的一部分，默认关闭（上游需要 Quark Oddities 附加模组才启用，本移植改为配置开关）。Quark Woven 与 Zeta Woven 均采用纯 4 段 SemVer 加 MC 版本构建元数据（`4.1.490.N+1.21.1` / `1.1.41.N+1.21.1`，避免 `-` 触发 Fabric Loader 预发布语义），Quark 依赖的范围由 `zeta_version_range`（如 `>=1.1.41.1 <1.1.42`）填入 `fabric.mod.json`；改动 Zeta 后发布时要递增 N，并按需调整范围。
- Java 21 + Fabric Loom（`net.fabricmc.fabric-loom-remap`），映射为 Mojang 官方映射 + Parchment `2024.11.17`（与上游 NeoForge 构建相同）。
- 配置系统依赖 Forge Config API Port（21.1.x，从 Modrinth Maven 获取），使 Zeta 基于 `ModConfigSpec` 的 TOML 配置与 NeoForge 版完全一致。
- 地下生物群系（微光林地）使用内嵌的 Biolith（`biolith-fabric`，对应上游内嵌的 `biolith-neoforge`，替代 1.20.1 的 TerraBlender 联动）。
- 访问转换器（AT）已转换为访问加宽器（`quark.accesswidener`、`zeta.accesswidener`）。Loom 只在子项目自己的编译中应用其 AW，所以 Zeta 的 AW 条目也复制到了 Quark 的 AW 中。

# Java 源码目录

- `zeta/src/main/java/org/violetmoon/zeta/`：Zeta 平台无关核心（模块系统、事件总线、配置、注册等）。仅做去 NeoForge 化的最小改动，并保留 1.20.1 移植引入的 Fabric Transfer API 物品栏桥接（`zeta/item/handler`）等辅助工具。
- `zeta/src/main/java/org/violetmoon/zetaimplfabric/`：Zeta 的 Fabric 实现（替代原来的 `zetaimplforge`，由 `1.20.1-fabric` 迁入并升级到 1.21.1），包括 `FabricZeta`、事件总线与事件实现、注册、配置、方块/物品扩展钩子以及挂接原版行为的 Mixin。
- `src/main/java/org/violetmoon/quark/`：Quark 本体。
  - `base`：入口、代理、配置、网络、DataComponents、通用处理器。
  - `catnip`：1.21.1 新增的基于原版 `CustomPacketPayload` / `StreamCodec` 的轻量网络封装。
  - `content`：按类别（automation、building、client、management、mobs、tools、tweaks、world、experimental）划分的功能模块。
  - `addons/oddities`：原 Quark Oddities 内容。
  - `mixin`：Quark 自身的 Mixin。
  - `integration`：第三方模组联动（JEI、EMI、Jade、Lootr、OBE、Trinkets 等；核心编译通过后按阶段启用）。
  - `datagen`：上游 NeoForge 数据生成器，不参与 Fabric 编译与打包。

# 移植约定

- NeoForge 给原版类打补丁新增的方法（如 `IBlockExtension`、`IItemExtension` 中的钩子）统一改走 Zeta 的 `IZetaBlockExtensions` / `IZetaItemExtensions`，再由 `zetaimplfabric` 中的 Mixin 在原版调用点调用。
- NeoForge 事件统一由 Zeta 事件接口表示；Fabric 侧由 Fabric API 回调或 Mixin 构造 `zetaimplfabric` 中的事件实现并触发。所有 Zeta 实例共享一条 play 总线，load 总线每个模组一条。
- 上游 1.21.1 的网络层已从 Zeta 移至 Quark 自身的 `catnip/net/base` + `QuarkNetwork`（基于原版 `CustomPacketPayload` + `StreamCodec`），Fabric 侧直接对接 `PayloadTypeRegistry` / `ServerPlayNetworking` / `ClientPlayNetworking`。
- NeoForge 的 `IItemHandler` / `Capabilities.ItemHandler` 改用 `zeta/item/handler`（底层对接 Fabric Transfer API）。
- 数据文件中的 NeoForge 条件（`neoforge:conditions`）需转换为 Fabric 资源条件（`fabric:load_conditions`），自定义配料使用 `fabric:type`；1.21.1 标签已统一为 `c:`，无需大规模标签映射；18 个 `loot_modifiers`（碎玻璃与嗅探兽挖掘）改用 Fabric `LootTableEvents.MODIFY` 注入。
- 移植进度与待办见 `PORTING.md`。
