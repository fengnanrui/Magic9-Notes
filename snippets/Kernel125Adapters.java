// 节选自 HenryRoot-Magic9 v1.41-magic9.11 (53)
// 源码提交：38b45233853f076ee256b24430efad5411a05f27
// 说明：以下为与多内核扩展/外置适配包直接相关的核心代码节选，省略 UI 与异常处理，不可单独编译。

// ---- Assets.java：16 个内置 125 家族内核注册表（列：release、资产目录、HOneClick tag）----
public static final String[][] EMBEDDED_125 = {
    {REL_125_AAP, "cve125/", "AAP-125"},
    {REL_125_MLM, "cve125-mlm/", "MLM-125"},
    {"6.6.139-android15-8-g160d27909d27-abogki586174352-4k", "cve125-aak/", "AAK-125"},
    {"6.18.21-android17-5-gd8d5fa48deb7-abogki586114169-4k", "cve125-brm/", "BRM-125"},
    {"6.6.139-android15-8-g51a21ba1eeac-abogki583315530-4k", "cve125-brs/", "BRS-125"},
    {"6.1.157-android14-11-geea2a15bc40e", "cve125-bvl/", "BVL-125"},
    {"6.1.157-android14-11-g2089e0a5e930", "cve125-cga/", "CGA-125"},
    {"6.1.157-android14-11-g17aaa32c57d4", "cve125-cgl/", "CGL-125"},
    {"6.1.157-android14-11-ge27fb19dd3b8", "cve125-dnp/", "DNP-125"},
    {"5.15.194-android13-8-00038-g853eb7b6b965-ab15936612", "cve125-eli/", "ELI-125"},
    {"6.1.157-android14-11-g0587e0ec075e", "cve125-fcp/", "FCP-125"},
    {"5.15.194-android13-8-gd1cdcc28f0f7", "cve125-pgs/", "PGS-125"},
    {"6.1.157-android14-11-gce4c681b9fb2", "cve125-rod2/", "ROD2-125"},
    {"6.1.157-android14-11-gff6ee03ef986", "cve125-rol/", "ROL-125"},
    {"6.6.118-android15-8-gc901ea41aa32-ab15981388-4k", "cve125-vkj/", "VKJ-125"},
    // WKL-125 复用 HOneClick 117 的 exp/syms/lkm，但放入统一文件名 cve117-wkl/
    {"6.18.21-android17-5-gfee2325de189-abogki572422516-4k", "cve117-wkl/", "WKL-125/117"}
};

// 解出当前内核对应的 125 资产：外置包优先，其次内置适配，最后回退 AAP-125
public static String extract125(Context ctx, String release) throws IOException {
    File d = binDir(ctx, "bin125");
    File pack = externalPackDir(ctx, release);
    boolean external = has125Pack(pack);
    String prefix = embedded125Prefix(release);
    if (prefix == null) prefix = "cve125/";
    for (String n : FILES_125) {
        File dst = new File(d, n);
        if (external) copyFile(new File(pack, n), dst);
        else copy(ctx, prefix + n, dst);
    }
    File packKsud = new File(pack, "ksud");
    if (external && packKsud.isFile() && packKsud.length() > 0) {
        copyFile(packKsud, new File(d, "ksud"));
    } else {
        copy(ctx, "ksud", new File(d, "ksud"));
    }
    return d.getAbsolutePath();
}

// ---- MainActivity.java：扫描外置包 ----
private void scanExternalKernelPacks() {
    EXTERNAL_125_PACKS.clear();
    File base = getExternalFilesDir(null);
    if (base == null) return;
    File root = new File(base, "kernels");
    File[] dirs = root.listFiles();
    if (dirs == null) return;
    for (File d : dirs) {
        if (d.isDirectory() && Assets.has125Pack(d)) {
            EXTERNAL_125_PACKS.add(d.getName());
        }
    }
}

private static boolean is125Kernel(String release) {
    return Assets.isEmbedded125(release) || EXTERNAL_125_PACKS.contains(release);
}

// ---- MainActivity.java：放开按钮门槛，开始提权时自动对齐当前内核 ----
private void run() {
    String actualRelease = currentKernel();
    if (!actualRelease.equals(targetKernelRelease)
            && preferredChainForKernel(actualRelease) != null) {
        append("[*] 已自动对齐当前内核: " + kernelAdapterLabel(actualRelease) + "\n");
        targetKernelRelease = actualRelease;
        targetKernelShort = kernelShortOf(actualRelease);
        saveTargetSelection();
        updateQuickModel();
    }
    String preferred = preferredChainForKernel(targetKernelRelease);
    if (preferred == null) {
        setStatus("状态：所选内核未内置载荷", "#D88F8F");
        return;
    }
    // ... 后续仍按 99491 125 分支使用 Assets.extract125() 解出的载荷执行
}
