/*
 * HenryRoot-Magic9 — 模块卸载/恢复命令节选（不可单独编译）
 * 仅卸载当前用户的更新，保留数据；恢复用 install-existing。
 */
private String uninstallPackage(String pkg) {
    return Shell.exec("su -c 'pm uninstall -k --user 0 " + pkg + "' 2>&1");
}

// 恢复示例（实际代码中批量执行）：
// su -c 'cmd package install-existing --user 0 com.hihonor.hiview'
// su -c 'cmd package install-existing --user 0 com.hihonor.behaviorauth'
// su -c 'cmd package install-existing --user 0 com.hihonor.securitypluginbase'
