# 1.21.1 Fabric 移植进度

> 1.20.1 Fabric 移植版已完整备份至 `1.20.1-fabric` 分支。本分支（`main`）以 1.21.1 NeoForge 上游纯净基线 `bbd55d8`（Quark `4.1-490` `c9f818fc` + Zeta `1.1-41` `569c38ef`）为起点，并从 `1.20.1-fabric` 迁入了 `zetaimplfabric`、`zeta/item/handler`、EMI/Trinkets 联动和 `src/gametest` 资产进行升级适配。

## 阶段

1. [x] 备份 `1.20.1-fabric` 分支，在 `main` 导入纯净 1.21.1 上游源码（`bbd55d8`），搭建 1.21.1 Fabric Loom 多项目构建（Java 21、Parchment `2024.11.17`、Biolith、FCAP 21.1）并迁入 1.20.1 可复用资产
2. [x] Zeta 1.1 核心（`org.violetmoon.zeta`）去 NeoForge 化，清理 1.20.1 已废弃接口（`network`/`capability`/`BrewingRegistry`/`CraftingExtensionsRegistry`）并补齐 `ZetaCategory.enabledByDefault` 等小改动
3. [x] 升级 `zetaimplfabric` 至 MC 1.21.1 + Zeta 1.1（删除旧 `network`/`capability` 实现，对齐 DataComponents、`Holder<Enchantment>`、新增事件与原版 Mixin 目标，`:zeta:build` 与双项目 AW 校验通过）
4. [x] Quark 4.1 本体去 NeoForge 化：`catnip/net/base` + `PacketDistributor` 切 Fabric Networking，`Tags`/`Dist`/`VanillaGuiLayers`/`ItemAbilities`/`Capabilities`/`FakePlayer`/`IMenuTypeExtension`/`EventHooks`/Mixin 目标替换，JEI/EMI 编译适配，`:zeta:build`、`:build` 与 `:validateAccessWidener` 0 错误 0 Mixin 告警通过
5. [x] 资源与数据转换：`src/main/resources/data` 与 `src/generated/resources/data` 共 2,494 个 JSON 的 `neoforge:conditions` → `fabric:load_conditions`（`zeta:flag` / `fabric:and` / `fabric:or` / `fabric:not` / `fabric:all_mods_loaded`，校验 3,676 个 JSON 零残余）；移除废弃 `loot_modifiers`，在 `GlassShardModule` 用 `LootTableEvents.MODIFY` + `NestedLootTable` 接管 17 种碎玻璃战利品表注入（嗅探兽挖掘已由 `AncientWoodModule.onLootTableLoad` 处理）
6. [x] Mixin 审计与测试验证：修复 11 处 1.21.1 Mixin/运行时问题（`zeta.mixins.json` refmap、`MinecraftMixin`、`ItemStackMixin`、`ContainerScreenMixin`、`AbstractContainerScreenMixin`、`ClientLevelMixin`、`BlockItemMixin`、`ModelManagerMixin`、`NaturalSpawnerMixin`、`AxeItemMixin`、`ThrownEnderpearlMixin`、`GameRendererMixin`、`EnchantmentHelperHookMixin`、`PlaceRecipeHookMixin`、`StructureTemplateMixin`、`ReloadableServerResourcesMixin`、`LevelRendererMixin`、`EnchantmentHelperMixin`、`ProjectileUtilMixin`，移除 `ElytraItemMixin` 改用 `EntityElytraEvents.ALLOW`，新增 `SimpleCookingSerializerMixin`、修复 `QuarkRemapHandler` / `CloudBlock` / `IZetaItemExtensions`）；升级 `src/gametest` 至 1.21.1 并通过 `runProductionMixinAudit`、`runProductionGametest`（37/37）、`runProductionWorldgen`（定位 `quark:glimmering_weald`）与 `runProductionSmoke`（5/5）
7. [x] 第三方联动与兼容性验证：启用并适配 JEI `19.25.0.324`（补充 EMI 共存去重保护）、EMI `1.1.22+1.21.1`、Jade `15.10.6+fabric`（注册 `fabric.mod.json` `jade` 入口）、Flan `1.21.1-1.12.9-fabric`、Lootr `1.21.1-1.11.38.127`（替换 NeoForge `serializeAttachments` / 移除 `getRenderBoundingBox`、接通客户端 BEWLR 物品渲染与 `ServiceLoader` 替换提供器）、OBE `1.2.16`（编译期使用 Loom 1.16 兼容的 `1.1.35` API、运行时实测 `1.2.16`）、Trinkets `3.10.0`（`BetterElytraRocket` 鞘翅烟花起飞与 `TotemOfHolding` 死亡保存/重装备）；全部通过 `runProductionCompatAudit -PauditIntegrations`（含 Sodium `0.8.13` + Iris `1.8.14` 共 75 模组 0 Mixin 冲突）、JEI（4/4）与 EMI+JEI（6/6）冒烟测试、全联动+Sodium/Iris 实机冒烟（7/7）、Lootr 服务端世界生成与无可选模组 37/37 GameTest 回归测试

## 1.21.1 相比 1.20.1 的关键变化备忘

- **无需 `reach-entity-attributes`**：MC 1.21 原版已内置 `block_interaction_range` / `entity_interaction_range`。
- **生物群系改用 Biolith**：上游已移除 TerraBlender 联动，改用内嵌 `biolith-neoforge`，本移植对应内嵌 `biolith-fabric`（`3.0.14`）。
- **公共标签已统一为 `c:`**：上游 1.21.1 数据已全面使用 `c:` 标签，不再需要 1.20.1 的大规模 `forge:` → `c:` 映射。
- **网络移至 Quark `catnip`**：Zeta 1.1 已移除整套 `zeta/network`，Quark 1.21.1 改为原版 `CustomPacketPayload` + `StreamCodec`（集中在 `org.violetmoon.quark.catnip.net.base` 和 `QuarkNetwork`）。
- **新增战利品修改器**：1.21.1 新增 18 个 `data/quark/loot_modifiers`（`neoforge:add_table`），需在 Fabric 侧用 `LootTableEvents.MODIFY` 实现。
- **移除的模块**：`CrafterModule`（原版已实装）、`EnchantmentPredicatesModule`、`EnchantmentsBegoneModule`。
- **新增的模块**：`CherryGroveWaterPetalsModule`、`VanillaStoneClustersModule`。
