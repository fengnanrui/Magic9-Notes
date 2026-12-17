# HenryRoot-Magic9 · 荣耀 Magic9 项目记录

本仓库收录 **HenryRoot-Magic9** 的版本、设备信息与学习文档，**仅供学习与个人研究交流，非官方项目**。

| 项目 | 记录 |
| --- | --- |
| 应用 | HenryRoot |
| 版本 | 1.41-magic9.13 |
| 版本代码 | 55 |
| 包名 | `com.aap.temproot.magic9` |
| 目标机型 | 荣耀 Magic9（MLY-AN00） |
| 目标系统 | MagicOS 11 / Android 17（含 11.0.0.130 / g890797；内置 HOneClick 125 家族 16 内核，兼容旧 g142，支持外置适配包） |
| 架构 | arm64-v8a |
| 默认管理器 | 原版 KernelSU 官方版 v3.3.2（32767） |
| 源码提交号 | `10fd5b908589818946c187591fd5b1227bfbebd6` |

机型和系统来自项目说明。版本和架构来自 APK 元数据。v1.41-magic9.10 已在升级后的 MagicOS 11.0.0.130 / 内核 `6.12.81-android16-6-g890797cbdad4-abogki586174351-4k` 上通过实机验证；v1.41-magic9.11 在该内核上验证了**外置内核适配包**端到端提权，并内置 HOneClick 2.1-beta2 125 家族 16 个内核适配（其中仅 g890797 / AAP-125 本机实机验证，其余为上游实验状态，不代表所有系统版本均已验证）。v1.41-magic9.12 放开 5 分钟等待与同开机失败重试拦截，改为仅提示、不拦截。v1.41-magic9.13 将 16 个 125/WKL 内置 LKM 升级到 KernelSU 官方 v3.3.2（UAPI 7）并补齐完整 `ko_syms`，修复管理器“需要更新内核”提示；实机验证管理器显示 `版本：32767-7`、无提示，`uid=0`、`Enforcing`、camera devices=23。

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
- [snippets/](snippets/README.md) — 重要问题的源码节选（相机修复、维护流程、卸载/恢复、管理器、AAP-125 适配、多内核注册表与外置适配包、KernelSU v3.3.2 LKM 升级、放开 5 分钟/重试限制）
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
- [HOneClick](https://github.com/superboyyy/HOneClick) — 公开适配资料（v2.1-beta2 的 125 家族 16 个内核适配资产与 117 资产；`AAP-125` 用于 g890797，MIT）
- [woshigenm/CVE-2026-98260](https://github.com/woshigenm/CVE-2026-98260)
- [Aoki-Shinshi/CVE-2026-53361](https://github.com/Aoki-Shinshi/CVE-2026-53361)

## 新版本要点（v1.41-magic9.13）

- **修复 KernelSU“需要更新内核”提示**：根因是 125 家族 16 个内置适配仍使用 HOneClick 的 KernelSU v3.3.1 LKM（32680-5 / UAPI 5），而管理器 v3.3.2（32767-7）判定 `managerUAPIVersion > kernelUAPIVersion`。
- **全面升级**：16 个内置适配（含 WKL-117）的 `ksu-template-125.ko` 换成 KernelSU 官方 v3.3.2 的按 KMI 官方 LKM 并改写 vermagic；`ko_syms-125.txt` 补齐为完整 242/243/246 个符号（旧 225/226/229 符号表缺 19 个新符号，实测新 LKM 无法加载）。
- **符号来源**：AAP 来自实机 kallsyms；BRM / WKL 来自 HOneClick 全量符号文件；其余 13 个从荣耀 OTA 提取 `boot` kernel 并用 `vmlinux-to-elf` 恢复；与 HOneClick 旧表逐项比对 0 差异（PGS 保留 ubsan fallback）。
- **外置包**：`tools/make-125-pack.sh` 对 16 个已知 tag 复用新资产；已有旧外置包需重新生成或删除，否则仍会触发管理器提示。
- **实机验证（2026-12-18，Magic9 / g890797）**：开机 381 秒提权成功，`uid=0(root) context=u:r:ksu:s0`、`Enforcing`、camera devices=23；管理器显示 `LKM / 工作中 [越狱模式] / 版本：32767-7`，管理器 `v3.3.2 (32767-7)`，提示消失。
- 说明见 [snippets/KernelSU332Lkm.md](snippets/KernelSU332Lkm.md)。

## 历史版本要点（v1.41-magic9.12）

- **放开 5 分钟限制**：`run()` 中开机不足 300 秒不再弹出倒计时等待窗，只追加提示日志并立即继续提权；仍保留“5 分钟稳定性窗口”的提示（实测开机约 1 分钟强跑会触发上游链重启）。
- **放开同开机失败/重试限制**：`PARKED` 与 `exp.bootid` 命中时只提示、不再弹“需要重启”对话框；`KernelSU 已加载但 su 不可用` 改为提示；失败弹窗改为可直接再次点击「开始提权」重试（多次失败再建议重启）。
- **同步 PC/备用链**：98260 `run.sh` 同开机 `PARKED` 改为提示并清标记继续；`tools/pc-usb-root` 与 `app/assets/pc-usb-root` 的 `usb_root.sh` / `usb_root.ps1` 同步改为提示不退出；UI 提示文案同步更新。
- **实机验证（2026-12-18，Magic9 / g890797 / 外置适配包）**：开机约 51 秒点击「开始提权」立即进入执行（不等 5 分钟），随后上游链触发重启；新开机 314 秒写入当前 `boot_id` 到 `exp.bootid` 与 `PARKED` 模拟同开机已尝试/失败后，再点「开始提权」未被拦截，380 秒时 `kernelsu ... Live`、`su -c id` 为 `uid=0(root) context=u:r:ksu:s0`（随后 USB 掉线，未及复核相机与历史记录）。
- 源码节选见 [snippets/RelaxedRetry.java](snippets/RelaxedRetry.java)。

## 历史版本要点（v1.41-magic9.11）

- 在 `v1.41-magic9.10` 的 g890797 / AAP-125 与新内核适配基础上，内置 **HOneClick 2.1-beta2 125 家族 16 个内核适配**：AAP-125、MLM-125、AAK-125、BRM-125、BRS-125、BVL-125、CGA-125、CGL-125、DNP-125、ELI-125、FCP-125、PGS-125、ROD2-125、ROL-125、VKJ-125，以及复用 117 资产的 `WKL-125/117`；覆盖 `5.15.194`、`6.1.157`、`6.6.118/6.6.139`、`6.12.81`、`6.18.21` 等内核版本，机型/内核库扩至 50 条映射。
- 新增**外置内核适配包**机制：把 7 个文件放入 `/sdcard/Android/data/com.aap.temproot.magic9/files/kernels/<uname-r>/`，App 启动即识别并优先使用；未来 OTA 内核无需重编 APK。2026-12-18 已在 Magic9 / g890797 上实机验证：日志输出 `检测到外置内核适配包: 外置适配包 / g890797cbdad4`，提权成功（`uid=0 ... u:r:ksu:s0`、`Enforcing`、`ksud 3.3.2`、camera devices=23，`root_history` 完整）。
- **放开按钮门槛**：点击“开始提权”时若所选机型/内核与当前内核不一致，但当前内核有内置适配或外置包，会自动对齐当前内核并继续；仅当前内核无载荷时才阻断。
- 提供 `tools/make-125-pack.sh` 生成外置适配包；符号表仍需使用每个内核独立的 `syms/<TAG>.txt`，不能用通用 `ko_syms-125.txt`。
- 注意：16 个内置内核中仅 g890797 / AAP-125 本机实机验证，其余 15 个为上游适配/实验状态；PGS/PGT/PGT20、ROL、WKL 的上游限制见 `PROVENANCE.md` / `CHANGELOG.md`。

详细许可证与第三方声明见 [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md)。

## 安全提醒

原始交付物包含敏感密钥材料（为公开测试用途）。请勿将签名密钥库用于其他项目；若已信任过相关 ADB 调试密钥，请检查设备上的调试授权。本 Notes 公开仓库不包含 keystore、ADB 私钥、APK 二进制或完整源码；项目仓库 `HenryRoot-Magic9` 中包含公开测试密钥与发布 APK。

## 联系与删除

如有引用错误、版权问题或希望撤下内容，请在 [Issues](https://github.com/fengnanrui/Magic9-Notes/issues) 留言，确认后马上删除或更新。
