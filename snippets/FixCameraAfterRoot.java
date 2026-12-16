/*
 * HenryRoot-Magic9 — 相机 HAL SELinux socket 权限修复节选（不可单独编译）
 * 完整方法位于 MainActivity.java；来源版本 v1.41-magic9.9 (51)。
 * 仅供学习交流，版权与许可见项目 LICENSE。
 */
private synchronized String fixCameraAfterRoot() {
    StringBuilder sb = new StringBuilder();
    String id = firstLine(Shell.exec("su -c id 2>&1"));
    if (!id.contains("uid=0")) {
        sb.append("[相机保护] 未检测到可用 Root: ").append(id).append("\nCAMERA_FAILED\n");
        return sb.toString();
    }
    sb.append("[相机保护] 补齐 hal_camera_default SELinux socket 权限\n");
    String[] patches = {
            "allow hal_camera_default hal_camera_default socket { create getattr read write ioctl bind connect }",
            "allow hal_camera_default hal_camera_default unix_stream_socket create"
    };
    for (String stmt : patches) {
        String out = Shell.exec("su -c '/data/adb/ksud sepolicy patch \"" + stmt + "\"' 2>&1");
        if (out.contains("__ERR__")) sb.append(out);
    }
    Shell.exec("am force-stop com.hihonor.camera 2>&1");
    Shell.exec("su -c \"kill -9 $(pidof vendor.qti.camera.provider-service_64) $(pidof cameraserver) 2>/dev/null\" 2>&1");
    int devices = 0;
    for (int i = 0; i < 40; i++) {
        try { Thread.sleep(1500L); } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            break;
        }
        String count = firstLine(Shell.exec("dumpsys media.camera | sed -n 's/^Number of camera devices: //p' | head -1 2>/dev/null"));
        try { devices = Integer.parseInt(count.trim()); } catch (Throwable ignored) { devices = 0; }
        if (devices > 0) break;
    }
    String se = firstLine(Shell.exec("su -c getenforce 2>&1"));
    if (devices > 0) {
        sb.append("[相机保护] CAMERA_READY devices=").append(devices)
                .append(" SELinux=").append(se).append("\n");
    } else {
        sb.append("[相机保护] CAMERA_FAILED devices=0 SELinux=").append(se).append("\n");
    }
    return sb.toString();
}
