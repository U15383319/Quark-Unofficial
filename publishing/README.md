# 发布资料

Modrinth / CurseForge 项目页资料按模组分目录存放：

| 目录 | 模组 | 构建产物 |
|---|---|---|
| `zeta-woven/` | Zeta Woven (`zeta`) | `zeta/build/libs/ZetaWoven-<版本>.jar` |
| `quark-woven/` | Quark Woven (`quark`) | `build/libs/QuarkWoven-<版本>.jar` |

- 目录内包含 `logo.png`（512×512）、`summary.txt`（单行，≤100 字符）、`description.md`（双平台通用，不放跨平台链接）；`quark-woven/gallery/` 放 1280×720（<1 MB）截图。
- 图标统一由根目录运行 `python publishing/icons.py` 生成（含游戏内 128×128 图标），请直接修改脚本。

## 发布流程

1. 运行 `./gradlew clean :zeta:build :build`，并按 `PORTING.md` 完成正式环境检查。
2. 先发 **Zeta Woven**，再发 **Quark Woven**（不要上传 `-sources.jar`）。
3. 更新日志取自根目录 `changelog.md` 对应版本。

## 项目与分类

- **许可证**：`CC-BY-NC-SA-3.0`（非商业用途：CurseForge 不加入奖励计划，Modrinth 不提现或联系官方关闭收益）
- **仓库**：<https://github.com/U15383319/Quark-Unofficial>（Issues 同仓库）
- **环境（Modrinth）**：Client & Server Required

| 平台 | Zeta Woven | Quark Woven |
|---|---|---|
| CurseForge | API and Library | Utility & QoL（附加：Cosmetic, World Gen, Mobs, Storage） |
| Modrinth | Library | Game Mechanics, Utility, Decoration |

## 版本与依赖（1.21.1 / Fabric / Release）

| 模组 | 依赖 | 类型 |
|---|---|---|
| Zeta Woven | Fabric API、Forge Config API Port | 必需 |
| Quark Woven | Zeta Woven、Fabric API、Forge Config API Port | 必需 |
| Quark Woven | Biolith | 内嵌（Embedded） |
| Quark Woven | JEI、EMI、Jade、Flan、Lootr、OBE、Trinkets、Mod Menu | 可选 |

- **版本号**：4 段 SemVer + MC 元数据，递增第 4 段 `N`：
  - Quark Woven：`4.1.490.N+1.21.1`；Zeta Woven：`1.1.41.N+1.21.1`（`zeta_version_range` 为 `>=1.1.41.N <1.1.42`）。
- 同步更新 `description.md` 中的版本号，使其与 `fabric.mod.json` 一致。
- 1.20.1 资料维护在 `1.20.1-fabric` 分支。
