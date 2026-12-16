/*
 * HenryRoot-Magic9 — Root 后维护节选（不可单独编译）
 * 展示默认勾选与相机修复优先、组件卸载顺序；完整方法位于 MainActivity.java。
 */
private void applyPostRootMaintenance() {
    final android.content.SharedPreferences prefs =
            getSharedPreferences("temp_root", Context.MODE_PRIVATE);
    final boolean cameraFix = prefs.getBoolean("auto_fix_camera", true);
    final boolean telemetry = prefs.getBoolean("auto_uninstall_telemetry", true);
    final boolean carrierTelemetry = prefs.getBoolean("auto_uninstall_carrier_telemetry", true);
    final boolean antiCheat = prefs.getBoolean("auto_uninstall_anti_cheat", true);
    final boolean guard = prefs.getBoolean("auto_uninstall_security_guard", false);

    // 顺序：相机修复 → 遥测 → 运营商信息收集 → 行为认证 → 可选杀毒插件
    if (cameraFix) {
        String cameraResult = fixCameraAfterRoot();
        // 记录 CAMERA_READY / CAMERA_FAILED 与 SELinux 状态
    }
    if (telemetry) {
        uninstallPackage("com.hihonor.hiview");
        uninstallPackage("com.hihonor.hiviewpush");
        uninstallPackage("com.hihonor.hiviewtunnel");
        uninstallPackage("com.hihonor.android.chr");
    }
    if (carrierTelemetry) {
        uninstallPackage("com.hihonor.regservice");
        uninstallPackage("com.hihonor.android.UEInfoCheck");
        uninstallPackage("com.hihonor.android.AutoRegSms");
    }
    if (antiCheat) {
        uninstallPackage("com.hihonor.behaviorauth");
    }
    if (guard) {
        uninstallPackage("com.hihonor.securitypluginbase");
        // 保留 com.hihonor.securityserver
    }
}
