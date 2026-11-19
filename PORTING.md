# 移植进度

## 阶段

1. [x] 导入上游源码、搭建 Fabric Loom 多项目构建、AT → AW
2. [x] Zeta 核心去 Forge 化
3. [x] `zetaimplfabric`：FabricZeta、事件总线、事件实现与触发点、注册、网络、配置、能力、方块/物品扩展钩子
4. [x] Quark 本体中直接使用 Forge API 的代码（编译通过）
5. [x] 资源/数据转换：`forge:conditions` → `fabric:load_conditions`，`forge` 标签 → `c` 标签（Quark 的数据里没有 Forge 生物群系修改器/战利品修改器文件）
6. [ ] 开发环境实际运行，逐模块对照 Forge 版验证（进行中：客户端能进入标题界面，数据加载与部分钩子已有自动测试）
7. [x] 第三方联动：JEI、TerraBlender、EMI（新增，上游没有）、Lootr、Trinkets（代替 Curios）已完成；上游的 Flan 联动没有被任何代码调用，不移植

## 开发命令

- `./gradlew build`：构建（含 AW 校验），Quark Woven 的产物在 `build/libs`，Zeta Woven 的在 `zeta/build/libs`，两者分开发布。
- `./gradlew runClient`：开发客户端。只有根项目有运行配置，`:zeta` 的运行任务已禁用。
- `./gradlew runMixinAudit`：启动客户端，在客户端初始化时应用全部 Mixin（`MixinEnvironment.audit()`）后退出。想一次看到所有失败的 Mixin 时，先把各 `*.mixins.json` 的 `required` 临时改为 `false`。
- `./gradlew runProductionClient` / `./gradlew runProductionMixinAudit`：用打包好的 Quark Woven 和 Zeta Woven 的 jar，加上从 Maven 下载的 Fabric API 和 Forge Config API Port，在与玩家相同的中间名（intermediary）环境中启动客户端；后者应用全部 Mixin 后退出。**发布前必须跑一遍**：开发环境用的是 Mojang 名，Mixin 目标写错时可能仍按方法名匹配成功，只有这里能发现。Mixin 的名字靠注解处理器生成的 refmap（`quark.refmap.json`、`zeta.refmap.json`）映射；`@At` 的 `args` 里的类名（如 `classValue=`）不会被映射，不要用。
- `./gradlew runProductionGametest`：在生产服务端上用发布的 jar（加上改写成中间名的测试 jar 和 Fabric API 的 gametest 模块）运行同一套 GameTest，结果在 `build/production-junit.xml`。所有测试运行任务（`runGametest`、`runProductionGametest`、冒烟和联机）都会在配置里打开默认关闭的 oddities 类别（`build.gradle` 的 `enableOddities`），让它的内容也被测试。测试代码里不要按名字反射访问原版成员，正式环境里名字不同。加 `-PprodLoader=<版本>` 换用其他 Fabric Loader，用来验证 `fabric.mod.json` 声明的最低版本（目前 0.16.10，即 Fabric API 0.92.9 的要求；0.15.0 时 Fabric API 拒绝加载）。
- `./gradlew runProductionCompatAudit`：同 `runProductionMixinAudit`，但另外加载 Sodium 和 Iris，用来发现与它们的 Mixin 冲突。
- `./gradlew runProductionSmoke -PsmokeCommands="..."`：客户端冒烟（`src/gametest` 里的 `QuarkClientSmoke`，不进发布的 jar）：进入复制来的正式环境 GameTest 世界（先跑一次 `runProductionGametest`），依次执行用 `|` 分隔的步骤：命令、`wait N` 等待 N tick、`shot` 截图、`sort`/`emote 名字`（发送 Quark 的整理背包/表情网络包）、`use X Y Z`（像玩家一样右键方块），以及检查客户端看到的结果的 `expect-inv`、`expect-block`、`expect-entity`、`expect-emote`（结果打印为 `QUARK_SMOKE PASS/FAIL`，完整说明见类注释），截图在 `build/production-compat/screenshots`，然后退出。默认带 Sodium 和 Iris，加 `-PsmokeVanilla` 不带，用于对照截图。Loom 在 Java 21 上用 LWJGL 3.3.2 运行游戏，Sodium 会拒绝启动，所以这两个任务带了 `-Dsodium.checks.issue2561=false`（玩家的启动器用原版的 3.3.1，不受影响）。
- EMI 联动（`integration/emi`、Zeta 的 `ZetaEmiPlugin`）：上游没有，按 JEI 插件的内容新写：信息页（与 JEI 共用 `AbstractGatherHints`）、矩阵附魔影响、远古之书/回旋镐/钻石修复的铁砧配方、半砖合成整块和鞘翅复制、变种熔炉工作站、背包合成格填充、板条箱界面排除区。EMI 会列出注册表里的所有物品（JEI 只列创造模式物品栏里的），所以 `ZetaEmiPlugin` 另外隐藏被禁用的物品。同时装了 JEI 时 EMI 也会运行 JEI 插件（JEMI），内容会重复一遍（每个信息页两份等），所以 `QuarkJeiPlugin`、`ZetaJeiPlugin` 在装了 EMI 时什么都不注册（用 `expect-emi-info-count`、`expect-emi-category-count` 检查）。检查：`runProductionSmoke -PsmokeEmi`，冒烟步骤 `emi-search`、`emi-uses`、`emi-recipes`、`emi-category` 和 `expect-emi-category`、`expect-emi-info`、`expect-emi-visible`、`expect-emi-hidden`、`expect-emi-recipe`、`expect-emi-workstation`（`QuarkEmiSmoke`）；`-PsmokeOddities=false` 关掉 oddities 类别，看被禁用的内容是否隐藏（EMI 和 JEI 都已验证）。
- JEI 联动的检查：`./gradlew runProductionSmoke -PsmokeVanilla -PsmokeJei -PsmokeCommands="..."` 加载 JEI（默认 `jei_version`），冒烟步骤 `jei-search`、`jei-uses`、`jei-recipes`、`jei-category`、`close` 和 `expect-jei-category`、`expect-jei-info`、`expect-jei-visible`、`expect-jei-hidden`、`expect-jei-recipes` 查看 Quark/Zeta 的 JEI 插件注册了什么（`QuarkJeiSmoke`）。测最新的 JEI 要加 `-PprodJei=<版本> -PprodFabricApi=<版本>`：JEI 15.49.0.198 起要求 Fabric Loader 0.19.4+、Fabric API 0.92.11+（已用 15.74.0.234 + Fabric API 0.92.12 测过）。
- `./gradlew runProductionWorldgen -PserverCommands="locate biome quark:glimmering_weald|..."`：用发布的 jar 起一个普通世界（固定种子 20261116，目录 `build/production-worldgen`，每次重建世界）的专用服务器，启动后执行这些命令（结果在日志里）然后停止。`-PworldgenMods=terrablender|biomesoplenty|terralith|terralith-terrablender` 加上其他世界生成模组。2026-11-16 的结果（最近的微光林地距离）：仅 Quark 226 格；加 TerraBlender 2492 格、再加 Biomes O' Plenty 1635 格（与上游一致：有 TerraBlender 时微光林地只在 Quark 自己的区域里，权重 1）；只加 Terralith 找不到（Terralith 用数据包替换主世界生物群系，上游同样如此），Terralith 加 TerraBlender 时 2628 格。
- Trinkets 联动（代替 Curios，`content/tweaks/compat/*TrinketsCompat`；上游的 `*CuriosCompat` 仍不编译）：Trinkets 在死亡时逐个清空饰品栏并通过 `spawnAtLocation` 掉落，物品已经进了不死图腾；`TrinketDropCallback` 在第一个饰品掉落时（栏位还没清空）记下所有饰品栏，收回图腾时按这个顺序放回原栏位，与上游用 Curios 的“上一个物品”相同。Better Elytra Rocket 用 Quark 自己的 `canElytraFlyZeta` 判断饰品栏里的鞘翅。Trinkets 本身不给玩家分配栏位（由其他模组的数据分配），测试模组的数据包给玩家加了接受鞘翅的 `chest/cape` 栏。检查：`runProductionSmoke -PsmokeVanilla -PsmokeTrinkets`，步骤 `trinket-equip`、`expect-trinket`、`use-item`、`respawn`、`attack-entity`、`expect-count`。编译需要 Cardinal Components（Trinkets 的 API 继承它的接口，运行时由 Trinkets 内嵌）。
- Lootr 联动：Fabric 版 Lootr 是另一套代码（包名 `net.zestyblaze.lootr`，Forge 版是 `noobanidus.mods.lootr`），结构相同但 API 有差异：配置通过 `ConfigManager.get().breaking.*` 读取、没有 `Getter`、没有配置定义的替换（上游 mixin 的 `addSafeReplacement` 钩子不需要）。Forge 专有的 `getRenderBoundingBox` 已去掉。`quark_integrations.mixins.json` 由 `QuarkIntegrationMixinPlugin` 控制，只在对应模组（mixin 包名的第一段）安装时应用。检查：`runProductionWorldgen -PworldgenMods=lootr -PserverCommands="forceload add -112 -112 112 112|place structure minecraft:village_taiga 0 80 0|wait 200|quarksmoke chests 0 0 100"`（服务器命令支持 `wait N`；`quarksmoke chests X Z 半径` 统计箱子方块）：没有 Lootr 时 6 个 `quark:spruce_chest`，有 Lootr 时变成 6 个 `quark:lootr_spruce_chest`。客户端渲染和打开用 `runProductionSmoke -PsmokeLootr`。
- TerraBlender 联动：Fabric 版 TerraBlender 在自己的初始化里调用 `terrablender` 入口点，之前注册区域会因其配置未加载而崩溃；Fabric 又不保证模组初始化顺序，所以 Quark 的区域在 TerraBlender 就绪（入口点 `TerrablenderUndergroundBiomeHandler$Entrypoint`）和 Quark 的通用设置都完成后才注册，谁后到由谁注册。Modrinth maven 上这些项目各加载器共用一个版本号，依赖要写版本 ID（如 TerraBlender 3.0.1.11 Fabric 版是 `kmob8AJ4`），否则会拿到 Forge 版的 jar。
- `./gradlew runProductionServer`，然后（日志出现 “Done” 后）另开一个 `./gradlew runProductionMultiplayer -PsmokeCommands="..."`：联机测试。前者用发布的 jar 启动正式环境的专用服务器（离线模式，端口 25570，超平坦，目录 `build/production-server`，EULA 由项目所有者为测试运行同意，写在任务里），后者启动客户端直接连进去执行同样的冒烟步骤（命令以玩家身份发送；`QuarkServerSmoke` 把加入的玩家设为 OP，玩家退出或 5 分钟后服务器自动停止）。截图在 `build/production-multiplayer/screenshots`。在 Git Bash 里运行时，以 `/` 开头的参数会被改写成 Windows 路径，要先 `export MSYS_NO_PATHCONV=1`。
- `./gradlew runGametest`：无头游戏测试服务端（不需要 EULA），运行 `src/gametest` 中的测试后退出，每个测试的结果写在 `build/junit.xml`。目前 37 个测试，覆盖：
  - 数据：配方/条件/标签/战利品表加载，熔炼配方的 Forge 式物品堆结果，碎玻璃掉落，两个半砖合成整块。
  - 自动化：漏斗向溜槽、板条箱、管道送物品（Fabric Transfer API），活塞推动装有物品的箱子，铁杆破坏方块，发射器放置方块，磁铁推动铁块。
  - 钩子：书架附魔加成、树苗种在树篱上、绳子可攀爬、刚玉染色信标光柱、纸墙可燃、磁石旁的混凝土粉末不凝固、简易收获（右键事件）。
  - 物品：瓶中云放置潜影盒保留内容和名字、背包掉在地上撒出物品、背包不能在附魔台附魔、铁砧不给背包上附魔书、泥刀耐久跟随配置。
  - 专用服务器：Quark 和 Zeta 的所有非客户端类都能在服务器上加载（只在 `runProductionGametest` 中有意义，见下文“专用服务器”）。
  - 冒烟：所有 Quark 方块都有战利品表，各种告示牌掉落正确的物品；所有带方块实体的方块能放置并保存/读取；所有 Quark 实体能生成、tick 并保存/读取。

## 数据转换

- 配方与进度的 `conditions` 改为 `fabric:load_conditions`：`forge:and/or/not` → `fabric:and/or/not`，`forge:mod_loaded` → `fabric:all_mods_loaded`，Quark 自己的条件（`quark:flag` 等）字段不变，只把 `type` 换成 `condition`。
- `forge:` 标签改为 `c:` 标签，命名规则：`ingots/iron` → `iron_ingots`、`storage_blocks/apple` → `apple_blocks`、`gems/diamond` → `diamonds`、`tools/bows` → `bows`、`glass` → `glass_blocks`、生物群系 `is_x` → `x`（`is_overworld` → `in_overworld`）。每个被引用的标签都按 Forge 1.20.1 自带的内容（加上 Quark 原有的追加）完整提供，因此配方匹配的物品与 Forge 版一致。`ZetaTags` 中使用的名字与此一致。
- 熔炼类配方的结果允许写成 `{"item": ..., "count": ...}`（Forge 扩展，`SimpleCookingSerializerExtMixin`）。
- `attribute_tooltips.json` 为 Reach Entity Attributes 的 `reach` / `attack_range` 增加了与 Forge `block_reach` / `entity_reach` 相同的条目。

## 原版调用点挂接的 Forge 钩子

`zetaimplfabric/mixin/hook`（客户端为 `mixin/client/hook`）让原版在 Forge 调用 IForgeBlock/IForgeItem 的位置调用 Zeta 扩展。只有方块/物品类覆写了对应钩子时才生效（`ZetaHooks`），其余保持原版行为——Zeta 的部分默认实现（如 `canEquipZeta` 返回 false）与原版不同。

- 已挂接：可燃性/火焰蔓延/能否着火、梯子、植物支撑（`BushBlock`）、信标颜色、附魔加成、碰撞高度（`Entity#getOnPos`）、流体覆盖贴图（Fabric `FluidRenderHandlerRegistry#setBlockTransparency`）、工具修改方块状态（斧/锹）、推拉反应、物品实体更新、潜行绕过、盔甲槽可装备、附魔书可附魔（铁砧）、最大耐久/可损耗/耐久损耗/耐久条、附魔值、默认隐藏提示、重新装备动画、鞘翅飞行（Fabric `EntityElytraEvents.ALLOW`）、方块属性 `lootFrom`（延迟读取另一方块的战利品表；原版 `dropsLike` 在方块注册前调用会读到并缓存 `blocks/air`）、附魔等级/全部附魔（`ForgeItemEnchantmentsMixin`）、含水方块的桶装取音效（`BucketItem`）、配方书按 `IZetaShapedRecipe` 的宽高放置（`PlaceRecipe`）。
- 生物群系修改（Forge 的 `zeta:biome_modifier`，`FabricZetaBiomeModifier`）：用 Fabric `BiomeModifications` 给所有生物群系加上 Zeta 的 11 个延迟世界生成特征（Quark 的全部世界生成都挂在上面；对应的 configured/placed feature 文件在 Zeta 的 `data/zeta/worldgen`），以及各 Zeta 模组登记的生物生成和生成成本。
- 自定义氧化铜（Forge 的 `WeatheringCopperMixin`，`WeatheringCopperExtMixin`）：原版 `WeatheringCopper#getPrevious/getFirst` 对 Quark 的铜竖半砖也返回正确结果（斧头刮锈；闪电除锈由 Quark 自己的 `LightningBoltMixin` 处理）。
- 金工具附魔（`IZetaItemExtensionsMixin`）：上游用 Zeta 的 `@DelegateInterfaceMixin`，它按描述符字符串匹配目标，正式环境里不会被映射而静默失效，已改为普通接口 Mixin。
- 生物破坏（mobGriefing）事件：所有对该游戏规则的读取都会触发，归属于正在 tick 的实体；投射物/火球归属于发射者、凋灵玫瑰归属于凶手，与 Forge 一致。
- 未挂接（Quark 中没有覆写或只在暂不启用的联动中使用）：位置相关光照、开启活板门可攀爬、潮涌核心框架、脚手架、`onItemUseFirst`（仅 Lootr 箱子）、`isRepairable`（仅回旋镐，且总返回 true，与原版对可损耗物品的判断一致）、熔岩点燃（`LavaFluid`）、锄头耕地（`hoe_till`，没有 Quark 方块覆写）。

## 专用服务器

- `@Environment(EnvType.CLIENT)` 方法在服务器上会被 Fabric 删掉，但其中的 lambda 不会（Forge 的 `@OnlyIn` 会一起删）。lambda 里用到客户端类（例如把 `ClientLevel` 当 `Level` 用）时，整个类在服务器上无法通过字节码校验、根本加载不了。`DoEmoteMessage`、`UpdateTridentMessage` 因此在服务器上永远发不出去（表情在联机时不显示），已把客户端代码移到嵌套的 `Client` 类。`QuarkServerSideTests` 在正式环境服务器上加载并校验所有非客户端类，防止再出现；按名字识别客户端代码（`.client.` 包、`$Client` 嵌套类、`*ClientDefinition`、测试里的 `CLIENT_ONLY` 列表）。
- 实体额外生成数据（Forge `IEntityAdditionalSpawnData`）：原版在玩家开始追踪实体时把生成包装进一个 bundle，bundle 不能嵌套，所以不能像 Forge 那样返回自己的 bundle（玩家会被踢出：“Can't serialize unregistered packet”）。`ServerEntityMixin` 把 `zeta:spawn_data` 包放在原版生成包后面的同一个 bundle 里，客户端在实体创建后读取。
- 联机测试（2026-11-11，`runProductionMultiplayer`）：右键收获、整理背包、表情、实体同步（矿石龟、螃蟹、石头人、柴犬、图腾）通过。

## 与上游 Forge 实现的对照审计（2026-11-11）

逐项核对了上游 `zetaimplforge` 的全部类、移植中删除的文件、Forge 专用数据文件：

- 事件：Quark 和 Zeta 监听的 114 种 Zeta 事件都有触发点（`ZGatherHints` 只在 JEI 联动中触发）。
- 入口类（`ZetaModCommonProxy`/`ClientProxy`/`ForgeZeta`/`ForgeZetaClient`）注册的处理器、配置事件、首次客户端 tick、颜色查询、盆栽注册：都有对应实现。
- 漏掉并已补上：生物群系修改器（生物生成 + 全部世界生成）、`WeatheringCopperMixin`。
- 原版方块/物品的默认扩展行为与 Forge 的 `IForgeBlock`/`IForgeItem` 默认值逐个对比：附魔加成改为按 `enchantment_power_provider` 标签判断，其余一致。
- 模块：正式环境加载 164 个模块，与源码声明一致（排除暂不启用的联动）。

## 待办

- 在开发客户端中进入世界，逐模块对照 Forge 版验证（世界生成、GUI、网络、配置界面等）。
- 其余第三方联动（见上面第 7 项）。

## 已知差异

- oddities 类别（背包、板条箱、管道、磁铁、矩阵附魔、不死图腾、小土豆）：上游只有安装了 Quark Oddities 附加模组（模组 ID `quarkoddities`，本身没有内容）才启用。本移植不发布对应的附加模组，而是把它作为 Quark 的一部分、默认关闭，在配置首页勾选 Oddities 类别即可启用。为此 Zeta 的 `ZetaCategory` 增加了 `enabledByDefault`（配置中类别开关的默认值）；上游的 `Quark.ODDITIES_ID` 已删除。
- 有意修正的上游 bug：Forge 版的墙上悬挂告示牌掉落的是普通告示牌；本移植版改为掉落悬挂告示牌（`WoodSetHandler`，与原版的写法一致）。JEI/EMI 信息页里其他模组（含原版）物品的开头，上游代码用的翻译键是 `.jei.hint.preamble`，语言文件里是 `.jei.hint_preamble`，于是显示成未翻译的键并和正文连在一起；改为语言文件里的键（`AbstractGatherHints`），显示为单独一行的“[Quark]”。瓶中云（`CloudBlock`）变成方块时，上游只设置方块状态，物品上的方块实体数据和放置逻辑都丢了（潜影盒里的物品和名字会消失）；补上了原版 `BlockItem` 放置时的 `updateCustomBlockEntityTag` 和 `setPlacedBy`。
- `FlagIngredient` 改为 Fabric `CustomIngredient`，`getItems()` 结果由 Fabric 缓存，配置热重载后 JEI 显示可能不刷新（匹配逻辑本身是实时的）。
- 可燃性钩子拿不到 Forge 传入的朝向（原版不记录），传 null；Quark 的实现都不使用它。
- 生物破坏事件在实体 tick 之外（如玩家操作）读取规则时，事件中的实体为 null。
- 原版没有为模组实体注册数据修复器，启动时会打印 “No data fixer registered for …”（不影响功能）。
- 上游 `QuarkRemapHandler`（Forge 的缺失映射事件）把 1.19 时代 Quark 的方块 ID（竹子系列、合成器、磨制凝灰岩等，后被原版收录）映射到原版 ID；Fabric 1.20.1 没有对应接口，未移植。只影响从 1.19 Forge 版升级来的存档。
