# 技术细节与重要问题说明

> 本文仅作学习交流与技术记录，非官方文档；部分结论来自公开资料、逆向核对与指定设备实机测试，不代表所有机型/系统版本均适用。

## 1. 临时 Root 基本约束

- 目标设备：荣耀 Magic9（MLY-AN00）、MagicOS 11 / Android 17、arm64-v8a。
- 主链：**CVE-2026-99491**（g142 与 g890797 / Magic9 AAP-125 均已实机验证；v1.41-magic9.11 内置 HOneClick 125 家族 16 个内核适配并支持外置适配包）；备用实验链：CVE-2026-98260、CVE-2026-53361。
- 目标系统更新：MagicOS `11.0.0.130(C00E126R101P2)`（Android 17，安全补丁 `2026-12-01`，内核 `6.12.81-android16-6-g890797cbdad4-abogki586174351-4k`）以及旧 `g142` 内核。
- Root 仅本次开机有效；不刷写 boot/init_boot 等分区、不清用户数据。
- 需要开机满 5 分钟后再执行提权，避免同一开机周期重复执行造成状态冲突。
- 管理器默认使用 **原版 KernelSU 官方版 v3.3.2（32767）**，内置官方 `ksud` 与 `android16-6.12` LKM；可选 KernelSU Next。
- 应用包名固定为 `com.aap.temproot.magic9`，与上游 `com.aap.temproot` 共存。

## 2. 相机异常：根因与修复

### 现象

Root 后启动相机异常或闪退，`dumpsys media.camera` 可能显示 `Number of camera devices: 0`。

### 根因

Root 后 SELinux 策略缺少 `hal_camera_default` 对自身 `socket` 的权限，导致相机 HAL 的 QMI 控制 socket 创建失败、sensor 探测异常：

```text
avc: denied { create } ... scontext=u:r:hal_camera_default:s0
    tcontext=u:r:hal_camera_default:s0 tclass=socket permissive=0
```

### 为什么默认勾选修复

使用**原版 KernelSU 官方 v3.3.2** 实机对照：不提权修复时 devices 从 23 变为 0，相机 App 启动即销毁；执行修复后恢复 devices=23、相机 UI 正常。说明该问题不是旧管理器独有，原版 KernelSU 同样需要补齐策略。

### 修复方式

通过 `ksud sepolicy patch` 只补两条最小规则：

```text
allow hal_camera_default hal_camera_default socket { create getattr read write ioctl bind connect }
allow hal_camera_default hal_camera_default unix_stream_socket create
```

随后停止相机 App、重启相机 provider 与 `cameraserver`，轮询 `dumpsys media.camera` 等待设备数大于 0；全程保持 SELinux `Enforcing`，不清相机数据、不删模块、不刷分区。

源码节选见 [snippets/FixCameraAfterRoot.java](../snippets/FixCameraAfterRoot.java)。

### g890797 适配后的相机复测（v1.41-magic9.10）

升级到 MagicOS 11.0.0.130 / 内核 g890797 后，默认勾选“相机 / 相册修复”，提权成功后自动执行；实测 `dumpsys media.camera` 为 `Number of camera devices: 23`、SELinux=`Enforcing`，记录页写入“相机已修复”。本次未重复关闭勾选做 0 设备对照。

## 3. 越狱后处理：组件与取舍

默认勾选处理：

| 类别 | 组件 | 说明 |
| --- | --- | --- |
| 荣耀遥测 | `com.hihonor.hiview`、`com.hihonor.hiviewpush`、`com.hihonor.hiviewtunnel`、`com.hihonor.android.chr` | HiView 三件 + CHR，日志/诊断/体验计划采集 |
| 运营商信息收集 | `com.hihonor.regservice`、`com.hihonor.android.UEInfoCheck`、`com.hihonor.android.AutoRegSms` | 运营商相关注册/信息检查组件 |
| 行为认证 / 反作弊 | `com.hihonor.behaviorauth` | 本地 libsvm 触屏/滑动 Bot 检测；无 INTERNET 权限；仅应用市场持有 `BEHAVIOR_AUTH_INTERNAL`；不参与系统人脸/指纹/统一认证/支付认证，因此默认勾选保留 |

可选、默认关闭：

- 杀毒插件 `com.hihonor.securitypluginbase`（仅病毒查杀插件；可卸载与恢复）。
- 开发者模式、USB 调试、无线调试、安全弹窗检测开关、软重启。

保留启用、不提供卸载：

- `com.hihonor.securityserver`：`android.uid.system`、`persistent=true` 的多 split 认证包，承担人脸、统一认证、跨设备认证、防窥、设备组、信任环、UniKeystore、防盗与 `SafetyCtrlService` 等核心职责；禁用/卸载影响过大，保持启用。

卸载采用 `pm uninstall -k --user 0 <包名>` 保留数据；恢复采用 `cmd package install-existing --user 0 <包名>`。源码节选见 [snippets/PostRootMaintenance.java](../snippets/PostRootMaintenance.java) 与 [snippets/UninstallPackage.java](../snippets/UninstallPackage.java)。

## 4. g890797 / AAP-125 适配要点（v1.41-magic9.10）

系统 OTA 到 MagicOS 11.0.0.130 后，内核从 `6.12.58...g142...` 变为 `6.12.81-android16-6-g890797cbdad4-abogki586174351-4k`；旧 g142 载荷不匹配。v1.41-magic9.10 接入 [HOneClick](https://github.com/superboyyy/HOneClick) v2.1-beta2 的公开 `AAP-125` 99491 适配资产，并修复 OTA 后仍自动选中旧 g142 的问题。

- **载荷组成**：`exp125`（`assets/exp/AAP-125`）、`ko_patch`、`ko_syms-125.txt`（必须是 `src/kernelsu/assets/syms/AAP-125.txt`，7824 字节，SHA-256 `5d60e3d8…`；不要用通用 `assets/ko_syms-125.txt`）、`ksu-template-125.ko`（`lkm/AAP-125.ko`，405309 字节，`vermagic=...g890797...`，声明 GPL）、`ksu_grant`、`ksu_grant.sh`、`root_stage.sh`；运行时使用 App 内置原版 KernelSU v3.3.2 官方 `ksud`（`08f891d2…`）。
- **约束**：g890797 当前仅支持原版 KernelSU 官方管理器（g142 才支持 KernelSU Next）；使用 App 内 Shizuku / 无线调试通道；PC USB 脚本仍只内置 g142 载荷。
- **执行流程**（见 [snippets/Cve125Pipeline.java](../snippets/Cve125Pipeline.java)）：解出 `bin125` → 写入 `WORK` 与 `/data/local/tmp` 固定文件名 → 记录 `exp.bootid` → `cd $WORK && HONOR_WORK=$WORK ./exp125 --stage pwn --no-avc --spray 512` → 检测 `LOADKSU DONE module_live=1` → `./ksu_grant` → `su -c id`。
- **踩坑记录**：首次误用通用 `assets/ko_syms-125.txt` 时 `exp125` 输出 `PATCHED=215 MISSING=10`，`finit_module ... errno=8 Exec format error`，`module_live=0`；重启后改用 `syms/AAP-125.txt`，输出 `PATCHED=225 MISSING=0`、`module_live=1 enforce=1`。同一开机周期失败后需完整重启再试。
- **实机验证**：干净重启后用 Shizuku-NEXT（server uid 2000）在 App 内提权成功，`/proc/modules` 出现 `kernelsu`，`su -c id` 为 `uid=0 ... context=u:r:ksu:s0`，`ksud 3.3.2 (uapi: 7)`，`getenforce=Enforcing`，`dumpsys media.camera` 为 `Number of camera devices: 23`，`root_history` 记录提权成功与全部越狱后处理完成。

## 4.1 多内核扩展与外置适配包（v1.41-magic9.11）

为尽量覆盖 MagicOS 11 / 11.0.0.125+ 及未来 OTA 内核，v1.41-magic9.11 把 99491 125 家族做成可内置、可外置扩展的注册表结构（见 [snippets/Kernel125Adapters.java](../snippets/Kernel125Adapters.java)）：

- **16 个内置适配**：15 个 HOneClick 2.1-beta2 独立 125 资产（AAP、MLM、AAK、BRM、BRS、BVL、CGA、CGL、DNP、ELI、FCP、PGS、ROD2、ROL、VKJ）+ `WKL-125/117`（复用 HOneClick 117 的 `exp117` / `ko_syms-117.txt` / `ksu-template-117.ko`）。覆盖 `5.15.194`、`6.1.157`、`6.6.118/6.6.139`、`6.12.81`、`6.18.21`，`Assets.EMBEDDED_125` 按 `uname -r` 选择对应目录；`KERNELS` 扩至 26 个内核、`MODEL_VERSIONS` 扩至 50 条机型/内核映射。
- **外置适配包**：目录 `/sdcard/Android/data/com.aap.temproot.magic9/files/kernels/<uname-r>/`，需 7 个非空文件（`exp125`、`ko_patch`、`ko_syms-125.txt`、`ksu-template-125.ko`、`ksu_grant`、`ksu_grant.sh`、`root_stage.sh`，可选 `ksud`）。App 启动时扫描；`Assets.extract125()` 按“外置包 > 内置注册表 > AAP-125 回退”的优先级解出；外置目录名拒绝 `/` 与 `..`。可用 `tools/make-125-pack.sh` 从 HOneClick 仓库按 tag 生成。
- **符号表要点**：每个内核必须使用独立的 `src/kernelsu/assets/syms/<TAG>.txt`（WKL 用 `ko_syms-117.txt`），不能用 HOneClick 通用 `assets/ko_syms-125.txt`，否则可能 `MISSING>0` 与 `finit_module ... Exec format error`。
- **放开按钮门槛**：`run()` 开始时若所选目标与当前内核不一致，只要 `preferredChainForKernel(currentKernel())` 非空，就自动把目标对齐当前内核并继续提权；仅当前内核没有内置/外置载荷时才阻断。日志会写“已自动对齐当前内核”。
- **验证状态**：2026-12-18 在 Magic9 / g890797 上验证外置适配包路径成功（日志 `检测到外置内核适配包: 外置适配包 / g890797cbdad4`，`su -c id` 为 `uid=0 ... u:r:ksu:s0`、`Enforcing`、`ksud 3.3.2`、camera devices=23、`root_history` 完整）；16 个内置中仅 AAP-125 本机实机验证，其余 15 个为上游适配/实验状态。上游注意：PGS/PGT/PGT20 cred trace 可能不可用，ROL 为实验 cred_link，WKL 复用 117。

## 4.2 放开 5 分钟与同开机重试限制（v1.41-magic9.12）

TimerRoot 风格的易用性要求：限制可以提示，但不要拦着用户。v1.41-magic9.12 将原先会阻断流程的门槛全部改为日志提示：

- **5 分钟等待**：`MainActivity.run()` 中 `up < MIN_UPTIME_SEC (300)` 时不再调用 `waitForUptime()` 弹倒计时对话框，只写 `[!] 开机时间不足 5 分钟（仅提示，不等待、不拦截，直接继续…）` 并继续执行。
- **同开机失败/已尝试**：读到 `WORK/PARKED` 或 `WORK/exp.bootid` 等于当前 `boot_id` 时，只写 `[!] ... 仅提示，继续尝试`，不再弹「需要重启」并 `return`；`KernelSU 已加载但 su 不可用` 也从阻断改为提示。
- **失败弹窗可重试**：`showFailureDialog()` 明确提示可直接再次点击「开始提权」，多次失败再建议重启（重启后也不强制等 5 分钟）。
- **备用链与 PC 脚本同步**：`assets/cve98260/run.sh` 同开机 `PARKED` 不再 `FAIL=parked_zombie` 退出，而是提示并移除标记后继续；`tools/pc-usb-root/usb_root.sh` / `usb_root.ps1` 及 `app/assets/pc-usb-root/` 副本的 5 分钟等待、PARKED、exp.bootid 与 su 不可用检查均改为提示不退出。
- **验证（2026-12-18，Magic9 / g890797 / 外置适配包）**：开机约 51 秒点击「开始提权」立即进入执行（未弹倒计时），随后上游链触发重启（新 `boot_id`、uptime 36 秒）；新开机 314 秒把当前 `boot_id` 写入 `exp.bootid` 与 `PARKED` 模拟同开机已尝试/失败后，再点「开始提权」未被拦截，380 秒时 `kernelsu ... Live`、`su -c id` 为 `uid=0(root) context=u:r:ksu:s0`（随后 USB ADB 掉线，未及复核相机与历史记录）。
- 源码节选见 [snippets/RelaxedRetry.java](../snippets/RelaxedRetry.java)。

## 4.3 修复 KernelSU 管理器“需要更新内核”提示（v1.41-magic9.13）

提权后 `su` 正常，但 KernelSU 管理器首页提示“需要更新内核”：内核模块显示 `版本：32680-5`（KernelSU v3.3.1 / UAPI 5），管理器为 `v3.3.2 (32767-7)`（UAPI 7）。KernelSU v3.3.2 管理器以 `managerUAPIVersion > kernelUAPIVersion` 判断需要新内核；g142 的 LKM 已是 v3.3.2，而 125 家族 16 个内置适配仍沿用 HOneClick 2.1-beta2 的 v3.3.1 LKM，于是必然误报。

- **升级方式**：使用 KernelSU 官方 v3.3.2 release 的按 KMI LKM（`android13-5.15` / `android14-6.1` / `android15-6.6` / `android16-6.12` / `android17-6.18`），只改写 `.modinfo` 的 vermagic 为目标内核 release。
- **符号表补全**：v3.3.2 LKM 的 undefined 符号数从 225/226/229 变为 246/243/242（多 19 个，如 `btf_find_by_name_kind`、`bpf_get_btf_vmlinux`、`audit_log_start`、`init_user_ns`、`shmem_file_setup` 等）。实测只换 LKM 而沿用旧 225 符号表会 `finit_module` 失败；补齐后 `PATCHED=242 MISSING=0` 加载成功。
- **符号来源**：AAP-125 来自实机 `/proc/kallsyms` 还原 link 地址；BRM-125 来自 HOneClick `assets/syms-brm125.txt`；WKL 来自 `assets/syms-117.txt`；其余 13 个从荣耀 OTA 全量包远程提取 `boot` 分区 → `boot.img` kernel → `vmlinux-to-elf` 恢复 kallsyms；与原 HOneClick 符号表逐项对照 0 差异（PGS 保留 `__ubsan_handle_cfi_check_fail_abort -> __ubsan_handle_cfi_check_fail` fallback）。
- **外置包**：`tools/make-125-pack.sh` 已知 tag 复用新资产；未知 tag 支持 `KSU332_LKM` / `KSU332_SYMS`；旧外置包需重新生成或删除，否则管理器仍会提示。
- **验证（2026-12-18，Magic9 / g890797）**：开机 381 秒 Shizuku 提权成功，`kernelsu` Live、`su -c id` 为 `uid=0(root) context=u:r:ksu:s0`、`Enforcing`、camera devices=23；管理器显示 `LKM / 工作中 [越狱模式] / 版本：32767-7`，管理器 `v3.3.2 (32767-7)`，提示消失。
- 备注见 [snippets/KernelSU332Lkm.md](../snippets/KernelSU332Lkm.md)。

## 5. Root 管理器选择

仅保留两款管理器候选，默认优先原版 KernelSU 官方版，选择结果写入 `temp_root` SharedPreferences：

```text
KernelSU      me.weishu.kernelsu
KernelSU Next com.rifsxd.ksunext
```

源码节选见 [snippets/ManagerCandidates.java](../snippets/ManagerCandidates.java)。

## 6. 界面与记录

- 四标签：主页 / 记录 / 终端 / 关于。
- 长说明自动收起为 2 行，可手动展开/收起；漏洞链、运行通道、Root 管理器、更多选项默认收起显示摘要。
- 已删除“修复相机 / 相册”“打开相机”“打开相册”按钮，保留“相机 / 相册修复（推荐）”默认勾选项与恢复按钮。
- 记录页保存 Root、软重启、相机修复、模块卸载/恢复记录；终端支持 ADB shell 与 `su`。

## 7. 验证摘要

- 原版 KernelSU v3.3.2 实机提权（g142 与升级后的 g890797）：`ksud 3.3.2 (uapi: 7)`、`su` 为 `uid=0 context=u:r:ksu:s0`、`SELinux=Enforcing`。
- g890797 / AAP-125：`PATCHED=225 MISSING=0`、`finit_module rc=0`、`module_live=1`；`dumpsys media.camera` 为 23。
- v1.41-magic9.11 外置适配包（g890797 外置目录）：识别成功并完成 99491 提权，`uid=0`、`Enforcing`、`ksud 3.3.2`、camera devices=23。
- v1.41-magic9.12 放开 5 分钟与同开机标记：开机 51 秒直接尝试（随后重启）；同开机 `exp.bootid` + `PARKED` 标记下重试成功（`uid=0`，kernelsu Live），证明只提示不拦截。
- v1.41-magic9.13 125 家族 LKM 升级到官方 KernelSU v3.3.2（UAPI 7）+ 完整符号表：管理器显示 `版本：32767-7`、提示消失；`uid=0`、`Enforcing`、camera devices=23。
- 相机未修复：`hal_camera_default` socket SELinux denial、devices 23→0；修复后 devices=23，相机界面正常。
- 默认 8 个遥测/运营商/行为认证组件卸载与恢复成功；杀毒插件仅卸载 `com.hihonor.securitypluginbase`，`com.hihonor.securityserver` 保持运行。
- 详细记录见 [PROVENANCE.md](PROVENANCE.md)、[CAMERA-NOTE.md](CAMERA-NOTE.md)、[CHANGELOG.md](CHANGELOG.md)。
