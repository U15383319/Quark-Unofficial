# 发布资料

Modrinth / CurseForge 项目页用的内容，每个模组一个文件夹：

| 文件夹 | 模组 | jar |
|---|---|---|
| `zeta-woven/` | Zeta Woven（`zeta`） | `zeta/build/libs/ZetaWoven-<版本>.jar`（如 `ZetaWoven-1.1.41.1+1.21.1.jar`） |
| `quark-woven/` | Quark Woven（`quark`） | `build/libs/QuarkWoven-<版本>.jar`（如 `QuarkWoven-4.1.490.1+1.21.1.jar`） |

每个文件夹里：`logo.png`（512×512 项目图标）、`summary.txt`（一句话简介，一行，100 字符以内）、`description.md`（项目页正文，Markdown，两个平台通用；保持简短，依赖用名字写，不放其他平台的链接）。`quark-woven/gallery/` 存放模组展示截图（1280×720，单张均小于 1 MB）。

图标由 `python publishing/icons.py` 生成（在仓库根目录运行），同时生成游戏内的 128×128 图标；改图标请改这个脚本，不要只改图片。

## 发布顺序

先 Zeta Woven，再 Quark Woven：Quark Woven 要在依赖里选 Zeta Woven。上传前 `./gradlew clean :zeta:build :build`，并按 PORTING.md 跑一遍正式环境检查。不要上传 `-sources` 结尾的 jar。

## 项目设置

所有项目：

- 许可证：CC BY-NC-SA 3.0（Modrinth 的 ID 是 `CC-BY-NC-SA-3.0`）
- 源码：<https://github.com/U15383319/Quark-Unofficial>；问题反馈：<https://github.com/U15383319/Quark-Unofficial/issues>
- 环境（Modrinth）：客户端必需、服务端必需
- 收益：CurseForge 不要加入奖励计划（账号级开关，不加入则所有项目都不产生点数）；Modrinth 会自动计算收益，不提现，或写信给 support@modrinth.com 要求关闭。许可证不允许商业使用。

| | Zeta Woven | Quark Woven |
|---|---|---|
| CurseForge 主分类 | API and Library | Utility & QoL |
| CurseForge 其他分类 | — | Cosmetic, World Gen, Mobs, Storage |
| Modrinth 分类 | Library | Game Mechanics, Utility, Decoration |

## 版本设置（1.21.1）

- 游戏版本 1.21.1，加载器 Fabric，发布类型 Release。
- 依赖：

| 项目 | 依赖 | 类型 |
|---|---|---|
| Zeta Woven | Fabric API | 必需 |
| | Forge Config API Port | 必需 |
| Quark Woven | Zeta Woven | 必需 |
| | Fabric API | 必需 |
| | Forge Config API Port | 必需（实际由 Zeta Woven 需要；写上是因为不是所有启动器都会安装依赖的依赖） |
| | Biolith | 内嵌（Modrinth: Embedded；CurseForge: Embedded Library），已打包在 jar 里 |
| | JEI / EMI / Jade / Flan / Lootr / OBE / Trinkets / Mod Menu | 可选 |

> 1.20.1 版本的发布说明与依赖清单维护在 `1.20.1-fabric` 分支。

## 以后发布新版本

- 版本号统一采用 4 段纯 SemVer + MC 版本构建元数据（避免 `-` 触发 Fabric Loader 预发布语义）：
  - 1.21.1：Quark Woven 为 `4.1.490.N+1.21.1`，Zeta Woven 为 `1.1.41.N+1.21.1`，`zeta_version_range` 为 `>=1.1.41.N <1.1.42`。
  - 1.20.1（`1.20.1-fabric` 分支）：Quark Woven 为 `4.0.463.N+1.20.1`，Zeta Woven 为 `1.0.30.N+1.20.1`，`zeta_version_range` 为 `>=1.0.30.N <1.0.31`。
- 每次发布递增第 4 段 N；Zeta Woven 有改动时同步递增并按需调整 `zeta_version_range`。
- 页面上写到的版本号（`description.md` 里的 Quark/Zeta 上游版本、Fabric API 最低版本）和 `fabric.mod.json` 保持一致。
