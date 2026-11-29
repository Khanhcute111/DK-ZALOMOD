package com.duykhanh.zalomod;

import android.util.Log;

import io.github.libxposed.api.XposedModule;

/**
 * DK-ZALOMOD LibXposed entry point.
 *
 * This bootstrap intentionally installs no Zalo hooks yet. Feature adapters are
 * added only after their target-version compatibility checks are in place.
 */
public final class DKZaloModule extends XposedModule {
    private static final String TAG = "DK-ZALOMOD";
    private static final String ZALO_PACKAGE = "com.zing.zalo";

    @Override
    public void onModuleLoaded(ModuleLoadedParam param) {
        String processName = param.getProcessName();
        if (processName == null || !processName.startsWith(ZALO_PACKAGE)) {
            return;
        }
        log(Log.INFO, TAG, "LibXposed API 102 entry loaded for " + processName);
    }

    @Override
    public void onPackageReady(PackageReadyParam param) {
        if (!ZALO_PACKAGE.equals(param.getPackageName())) {
            return;
        }
        log(Log.INFO, TAG,
                "Zalo package is ready. Compatibility preflight is required before hooks are enabled.");
    }
}
