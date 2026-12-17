# HenryRoot-Magic9 · 荣耀 Magic9 项目记录

本仓库收录 **HenryRoot-Magic9** 的版本、设备信息与学习文档，**仅供学习与个人研究交流，非官方项目**。

| 项目 | 记录 |
| --- | --- |
| 应用 | HenryRoot |
| 版本 | 1.41-magic9.10 |
| 版本代码 | 52 |
| 包名 | `com.aap.temproot.magic9` |
| 目标机型 | 荣耀 Magic9（MLY-AN00） |
| 目标系统 | MagicOS 11 / Android 17（含 11.0.0.130 / 内核 g890797；兼容旧 g142） |
| 架构 | arm64-v8a |
| 默认管理器 | 原版 KernelSU 官方版 v3.3.2（32767） |
| 源码提交号 | `ef995b456d067c2f7e432971fbaa60beee7969ef` |

机型和系统来自项目说明。版本和架构来自 APK 元数据。v1.41-magic9.10 已在升级后的 MagicOS 11.0.0.130 / 内核 `6.12.81-android16-6-g890797cbdad4-abogki586174351-4k` 上通过实机验证；不代表所有系统版本均已验证。

## 学习交流声明

- 本项目**仅供学习、研究与个人设备测试使用**，请勿用于未经授权的设备或任何违法用途。
- 本项目是基于公开项目与公开资料整理的非官方修改版，**与荣耀、高通、KernelSU、HonorTempRoot、TimerRoot 等原厂或原作者无隶属关系**。
- 文中的漏洞链、脚本、名称、商标与衍生素材版权归各自原作者或权利人所有；本项目仅作学习交流与引用说明。
- **如有侵权或引用不当，请通过本仓库 Issues 联系，确认后立即删除或修正。**
- 使用临时 Root 可能触发设备重启、内核异常或数据风险，请自行评估并备份；作者不承担由此产生的直接或间接损失。
- 原始交付物包含 ADB 私钥与公开测试用 APK 签名密钥材料；本仓库仅保存文档、截图与源码节选，完整交付物与校验记录保存在私有归档仓库，完整可构建源码与发布 APK 见项目仓库 `fengnanrui/HenryRoot-Magic9`（该仓库含公开测试密钥，请勿视为高安全性发布身份）。

## 不提供 APK 声明

本公开仓库**仅提供文档、技术说明、截图与部分源码节选**，不提供 APK、ZIP 安装包或任何二进制下载。完整可构建源码与发布 APK 见 [fengnanrui/HenryRoot-Magic9](https://github.com/fengnanrui/HenryRoot-Magic9)；完整交付归档、ZIP、KernelSU 管理器与签名密钥材料保存在私有归档仓库 `fengnanrui/Magic9-Archive`；下文校验值仅作版本记录，不代表 APK 托管在本仓库。

## 文档

- [CHANGELOG.md](CHANGELOG.md) — 版本更新、功能变更与验证记录
- [CAMERA-NOTE.md](CAMERA-NOTE.md) — Root 后相机异常的根因、修复与原版 KernelSU 对照实验
- [PROVENANCE.md](PROVENANCE.md) — 构建元数据、校验值与实机验证摘要
- [docs/TECH-NOTES.md](docs/TECH-NOTES.md) — 技术细节：Root 约束、相机问题、组件取舍、管理器选择与 g890797 新内核适配
- [snippets/](snippets/README.md) — 重要问题的源码节选（相机修复、维护流程、卸载/恢复、管理器、AAP-125 适配）
- [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) — 第三方项目、引用与许可证说明
- [LICENSE](LICENSE) — MIT License

## 界面预览

| 主页 | 越狱后处理 | 记录 | 关于 |
| --- | --- | --- | --- |
| ![主页](docs/screenshots/home.png) | ![越狱后处理](docs/screenshots/post-root.png) | ![记录](docs/screenshots/records.png) | ![关于](docs/screenshots/about.png) |

## 引用来源

- [HonorTempRoot](https://github.com/LJ6776/HonorTempRoot) — 临时 Root 漏洞链与基础项目（v1.41 修改来源）
- [TimerRoot](https://github.com/kpgc10kai/TimerRoot) — 界面风格参考（MIT）
- [KernelSU](https://github.com/tiann/KernelSU) — 默认 Root 管理器官方版 v3.3.2
- [KernelSU Next](https://github.com/KernelSU-Next/KernelSU-Next) — 可选管理器
- [Shizuku](https://github.com/RikkaApps/Shizuku) — 运行通道
- [HOneClick](https://github.com/superboyyy/HOneClick) — 公开适配资料（v2.1-beta2 `AAP-125` 资产用于 g890797，MIT）
- [woshigenm/CVE-2026-98260](https://github.com/woshigenm/CVE-2026-98260)
- [Aoki-Shinshi/CVE-2026-53361](https://github.com/Aoki-Shinshi/CVE-2026-53361)

## 新版本要点（v1.41-magic9.10）

- 适配升级后的 MagicOS `11.0.0.130(C00E126R101P2)` / Android 17 / 内核 `6.12.81-android16-6-g890797cbdad4-abogki586174351-4k`。
- 接入 HOneClick v2.1-beta2 `AAP-125` 的 99491 适配载荷（`exp125`、`ko_patch`、`syms/AAP-125.txt`、LKM 模板、`ksu_grant`、`root_stage.sh`），配合原版 KernelSU v3.3.2 `ksud`。
- 自动按当前内核选择目标与 99491 主链；g890797 当前仅支持原版 KernelSU 官方管理器，g142 流程不变。
- 实机验证：Shizuku 通道提权成功，`su -c id` 为 `uid=0 ... context=u:r:ksu:s0`，`ksud 3.3.2 (uapi: 7)`，SELinux `Enforcing`，`dumpsys media.camera` 为 `Number of camera devices: 23`。
- 注意：符号表必须使用 AAP-125 专用版本；使用通用 `ko_syms-125.txt` 会导致 `Exec format error`。PC USB 脚本目前仍仅内置 g142 载荷。

详细许可证与第三方声明见 [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md)。

## 安全提醒

原始交付物包含敏感密钥材料（为公开测试用途）。请勿将签名密钥库用于其他项目；若已信任过相关 ADB 调试密钥，请检查设备上的调试授权。本 Notes 公开仓库不包含 keystore、ADB 私钥、APK 二进制或完整源码；项目仓库 `HenryRoot-Magic9` 中包含公开测试密钥与发布 APK。

## 联系与删除

如有引用错误、版权问题或希望撤下内容，请在 [Issues](https://github.com/fengnanrui/Magic9-Notes/issues) 留言，确认后马上删除或更新。
