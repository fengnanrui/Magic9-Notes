# 125 家族 LKM 升级到 KernelSU v3.3.2（v1.41-magic9.13）

## 症状

提权成功、`su` 正常，但 KernelSU 管理器首页显示：

- 版本：`32680-5`（kernel UAPI 5）
- 管理器版本：`v3.3.2 (32767-7)`
- 提示：**需要更新内核**

## 根因

KernelSU 管理器用 `managerUAPIVersion > kernelUAPIVersion` 判定是否需要更新内核。
g142 的 LKM 已是官方 v3.3.2（UAPI 7），但 125 家族 16 个内置适配来自 HOneClick 2.1-beta2，其 LKM 仍是 v3.3.1（32680，UAPI 5），因此必然误报。

## 修复

1. 使用 KernelSU 官方 v3.3.2 release 的按 KMI LKM：`android13-5.15`、`android14-6.1`、`android15-6.6`、`android16-6.12`、`android17-6.18`，只改写 `.modinfo` 的 `vermagic` 为目标内核 release。
2. 重新生成完整 `ko_syms-125.txt`：v3.3.2 LKM undefined 符号数变为 5.15=246 / 6.1=243 / 6.6·6.12·6.18=242，比旧表多 19 个（如 `btf_find_by_name_kind`、`audit_log_start`、`init_user_ns` 等）。旧 225 符号表实测 `finit_module` 失败，补齐后 `PATCHED=242 MISSING=0` 加载成功。
3. 符号表来源：AAP 来自实机 `/proc/kallsyms`；BRM 来自 HOneClick `syms-brm125.txt`；WKL 来自 `syms-117.txt`；其余 13 个从荣耀 OTA 的 `boot` 分区提取 kernel 后用 `vmlinux-to-elf` 恢复，并与 HOneClick 旧符号表逐项比对 0 差异（PGS 保留 ubsan fallback）。
4. 外置适配包：`tools/make-125-pack.sh` 对已知 tag 复用新资产；已有旧外置包需重新生成或删除。

## 验证（2026-12-18，Magic9 / g890797）

- 开机 381 秒 Shizuku 提权成功：`kernelsu ... Live`、`su -c id` 为 `uid=0(root) context=u:r:ksu:s0`。
- `getenforce=Enforcing`、`dumpsys media.camera` 为 `Number of camera devices: 23`。
- KernelSU 管理器显示 `LKM / 工作中 [越狱模式] / 版本：32767-7`，管理器 `v3.3.2 (32767-7)`，不再提示“需要更新内核”。
