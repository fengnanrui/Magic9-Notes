# 源码节选说明

本目录只摘录与重要问题直接相关的少量源码，便于阅读技术细节；均为**节选，不可单独编译**。完整可构建源码与资源保存在私有归档仓库。

- 摘录来源：HenryRoot-Magic9 v1.41-magic9.12（源码提交 `b883019c5a12f142aa0e9fac7c3583458b189eaf`）
- 版权与许可证：参见仓库根目录 [LICENSE](../LICENSE) 与 [THIRD-PARTY-NOTICES.md](../THIRD-PARTY-NOTICES.md)
- 未包含内容：ADB 私钥、APK 签名 keystore、完整 APK/ZIP 与构建环境文件
- [Cve125Pipeline.java](Cve125Pipeline.java)：g890797 / AAP-125 的 99491 适配流程节选（v1.41-magic9.10）
- 新增 [Kernel125Adapters.java](Kernel125Adapters.java)：16 个内置 125 家族内核注册表、外置适配包扫描与“开始提权”自动对齐当前内核节选（v1.41-magic9.11）
- 新增 [RelaxedRetry.java](RelaxedRetry.java)：放开开机 5 分钟等待、同开机 PARKED/exp.bootid 失败重试限制，改为提示不拦截（v1.41-magic9.12）
