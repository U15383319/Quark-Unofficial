# 发布资料

Modrinth / CurseForge 项目页用的内容，每个模组一个文件夹：

| 文件夹 | 模组 | jar |
|---|---|---|
| `zeta-woven/` | Zeta Woven（`zeta`） | `zeta/build/libs/ZetaWoven-1.20.1-<版本>.jar` |
| `quark-woven/` | Quark Woven（`quark`） | `build/libs/QuarkWoven-1.20.1-<版本>.jar` |
| `quark-woven-oddities/` | Quark Woven Oddities（`quarkoddities`） | `oddities/build/libs/QuarkWovenOddities-1.20.1-<版本>.jar` |

每个文件夹里：`logo.png`（512×512 项目图标）、`summary.txt`（一句话简介，一行，100 字符以内）、`description.md`（项目页正文，Markdown，两个平台通用）。

图标由 `python publishing/icons.py` 生成（在仓库根目录运行），同时生成游戏内的 128×128 图标；改图标请改这个脚本，不要只改图片。

## 发布顺序

先 Zeta Woven，再 Quark Woven，最后 Quark Woven Oddities：后面的要在依赖里选前面的项目。上传前 `./gradlew clean build`，并按 PORTING.md 跑一遍正式环境检查。不要上传 `-sources` 结尾的 jar。

## 项目设置

所有项目：

- 许可证：CC BY-NC-SA 3.0（Modrinth 的 ID 是 `CC-BY-NC-SA-3.0`）
- 源码：<https://github.com/U15383319/Quark-Unofficial>；问题反馈：<https://github.com/U15383319/Quark-Unofficial/issues>（仓库公开后才能访问）
- 环境（Modrinth）：客户端必需、服务端必需
- 收益：CurseForge 不要加入奖励计划（账号级开关，不加入则所有项目都不产生点数）；Modrinth 会自动计算收益，不提现，或写信给 support@modrinth.com 要求关闭。许可证不允许商业使用。

| | Zeta Woven | Quark Woven | Quark Woven Oddities |
|---|---|---|---|
| CurseForge 主分类 | API and Library | Utility & QoL | Storage |
| CurseForge 其他分类 | — | Cosmetic, World Gen, Mobs | Technology |
| Modrinth 分类 | Library | Game Mechanics, Utility, Decoration | Storage, Technology |

## 版本设置

- 游戏版本 1.20.1，加载器 Fabric，发布类型 Release。
- 更新日志：`changelog.txt` 里对应的部分。
- 依赖：

| 项目 | 依赖 | 类型 |
|---|---|---|
| Zeta Woven | Fabric API | 必需 |
| | Forge Config API Port | 必需 |
| Quark Woven | Zeta Woven | 必需 |
| | Fabric API | 必需 |
| | Forge Config API Port | 必需（实际由 Zeta Woven 需要；写上是因为不是所有启动器都会安装依赖的依赖） |
| | Reach Entity Attributes | 内嵌（Modrinth: Embedded；CurseForge: Embedded Library），已打包在 jar 里 |
| | Mod Menu | 可选 |
| | Quark Woven Oddities | 可选（可不写，写上便于玩家发现） |
| Quark Woven Oddities | Quark Woven | 必需 |

不要把 Forge 版的 Quark / Zeta 写成依赖。

## 以后发布新版本

- Quark Woven 的版本是 `4.0-463.woven.N`，Zeta Woven 的是 `<上游版本>.woven.N`（`gradle.properties`），每次发布递增 N；Zeta Woven 有改动时同时改 `zeta_version_range`。
- 页面上写到的版本号（`description.md` 里的 Fabric API / Fabric Loader 最低版本、Zeta 版本）和 `fabric.mod.json` 保持一致。
