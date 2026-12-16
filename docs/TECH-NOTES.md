# 技术细节与重要问题说明

> 本文仅作学习交流与技术记录，非官方文档；部分结论来自公开资料、逆向核对与指定设备实机测试，不代表所有机型/系统版本均适用。

## 1. 临时 Root 基本约束

- 目标设备：荣耀 Magic9（MLY-AN00）、MagicOS 11 / Android 17、arm64-v8a。
- 主链：**CVE-2026-99491**（g142 内核已验证）；备用实验链：CVE-2026-98260、CVE-2026-53361。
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

## 4. Root 管理器选择

仅保留两款管理器候选，默认优先原版 KernelSU 官方版，选择结果写入 `temp_root` SharedPreferences：

```text
KernelSU      me.weishu.kernelsu
KernelSU Next com.rifsxd.ksunext
```

源码节选见 [snippets/ManagerCandidates.java](../snippets/ManagerCandidates.java)。

## 5. 界面与记录

- 四标签：主页 / 记录 / 终端 / 关于。
- 长说明自动收起为 2 行，可手动展开/收起；漏洞链、运行通道、Root 管理器、更多选项默认收起显示摘要。
- 已删除“修复相机 / 相册”“打开相机”“打开相册”按钮，保留“相机 / 相册修复（推荐）”默认勾选项与恢复按钮。
- 记录页保存 Root、软重启、相机修复、模块卸载/恢复记录；终端支持 ADB shell 与 `su`。

## 6. 验证摘要

- 原版 KernelSU v3.3.2 实机提权：`ksud 3.3.2 (uapi: 7)`、`su` 为 `uid=0`、`SELinux=Enforcing`。
- 相机未修复：`hal_camera_default` socket SELinux denial、devices 23→0；修复后 devices=23，相机界面正常。
- 默认 8 个遥测/运营商/行为认证组件卸载与恢复成功；杀毒插件仅卸载 `com.hihonor.securitypluginbase`，`com.hihonor.securityserver` 保持运行。
- 详细记录见 [PROVENANCE.md](PROVENANCE.md)、[CAMERA-NOTE.md](CAMERA-NOTE.md)、[CHANGELOG.md](CHANGELOG.md)。
