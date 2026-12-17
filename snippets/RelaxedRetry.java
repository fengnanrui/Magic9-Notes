// 节选自 HenryRoot-Magic9 v1.41-magic9.12 MainActivity.java
// 目的：5 分钟开机等待、同开机 PARKED / exp.bootid 标记只提示、不拦截。

// 1) 同开机标记改为提示日志，不再弹“需要重启”对话框
String boot = firstLine(Shell.exec("cat /proc/sys/kernel/random/boot_id 2>/dev/null"));
String parked = firstLine(Shell.exec("cat " + WORK + "/PARKED 2>/dev/null"));
if (!boot.isEmpty() && boot.equals(parked)) {
    append("[!] 当前开机周期存在 PARKED 标记（上次可能失败）；仅提示，继续尝试\n");
}
String ran = firstLine(Shell.exec("cat " + WORK + "/exp.bootid 2>/dev/null"));
if (!boot.isEmpty() && boot.equals(ran)) {
    append("[!] 本次开机已经运行过一次提权（仅提示，继续尝试；多次失败建议重启后再试）\n");
}

// 2) 开机不足 5 分钟不再调用 waitForUptime()，只写提示并立即继续
String upStr = firstLine(Shell.exec("cut -d. -f1 /proc/uptime 2>/dev/null"));
long up = -1;
try { up = Long.parseLong(upStr); } catch (Throwable ignored) {}
if (up >= 0 && up < MIN_UPTIME_SEC) {
    append("[!] 开机时间不足 5 分钟（仅提示，不等待、不拦截，直接继续；"
            + "如失败可稍后重试或重启后再试）\n");
    setStatus("状态：已开机 " + formatDuration(up) + "（不足 5 分钟，直接开始提权）…",
            "#D8B36C");
}

// 3) 失败弹窗改为可直接再次点击“开始提权”重试
private void showFailureDialog() {
    showDialog("提权失败",
            "本次提权没有成功，常见原因：\n\n"
                    + "1. 当前开机已经执行过一次（仅提示，不再拦截）\n"
                    + "2. 当前开机留下过 PARKED 标记（仅提示，不再拦截）\n"
                    + "3. 开机时间太短或内存喷溅未命中\n\n"
                    + "现在可以直接再次点击「开始提权」重试，不需要重启；"
                    + "但同一开机周期连续重试的成功率可能下降，若多次失败建议重启后再试"
                    + "（重启后也不强制等待 5 分钟）。请确保先启动 Shizuku。");
}
