package com.duykhanh.zalomod;

import android.app.Application;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicBoolean;

import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface;
import io.github.libxposed.api.XposedInterface;

/**
 * DK-ZALOMOD LibXposed API 102 entry.
 *
 * This stage installs only a fail-closed version identity probe. It deliberately
 * does not enable feature hooks until their own symbol preflight is integrated.
 */
public final class DKZaloModule extends XposedModule {
    private static final String TAG = "DK-ZALOMOD";
    private static final String ZALO_PACKAGE = "com.zing.zalo";
    private static final long SUPPORTED_ZALO_VERSION_CODE = 260801903L;
    private final AtomicBoolean contextProbeInstalled = new AtomicBoolean(false);
    private final AtomicBoolean versionReported = new AtomicBoolean(false);

    @Override
    public void onModuleLoaded(XposedModuleInterface.ModuleLoadedParam param) {
        String processName = param.getProcessName();
        if (processName == null || !processName.startsWith(ZALO_PACKAGE)) {
            return;
        }
        log(Log.INFO, TAG, "LibXposed API 102 loaded in " + processName);
    }

    @Override
    public void onPackageReady(XposedModuleInterface.PackageReadyParam param) {
        if (!ZALO_PACKAGE.equals(param.getPackageName())) {
            return;
        }
        if (!contextProbeInstalled.compareAndSet(false, true)) {
            return;
        }
        try {
            Method attach = Application.class.getDeclaredMethod("attach", Context.class);
            hook(attach).setId("dk-zalomod-zalo-version-probe").intercept(chain -> {
                Object result = chain.proceed();
                try {
                    Object[] args = chain.getArgs().toArray();
                    if (args.length > 0 && args[0] instanceof Context) {
                        inspectInstalledZalo((Context) args[0]);
                    }
                } catch (Throwable error) {
                    log(Log.WARN, TAG, "Version preflight failed safely", error);
                }
                return result;
            });
            log(Log.INFO, TAG, "Installed fail-closed Zalo version probe");
        } catch (Throwable error) {
            contextProbeInstalled.set(false);
            log(Log.ERROR, TAG, "Could not install Zalo version probe", error);
        }
    }

    private void inspectInstalledZalo(Context context) {
        if (!ZALO_PACKAGE.equals(context.getPackageName()) || !versionReported.compareAndSet(false, true)) {
            return;
        }
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(ZALO_PACKAGE, 0);
            long versionCode = Build.VERSION.SDK_INT >= 28
                    ? info.getLongVersionCode() : info.versionCode;
            String versionName = info.versionName == null ? "unknown" : info.versionName;
            if (versionCode == SUPPORTED_ZALO_VERSION_CODE) {
                log(Log.INFO, TAG, "Exact Zalo profile match: " + versionName
                        + " (" + versionCode + "). Feature hooks remain disabled pending per-feature preflight.");
            } else {
                log(Log.WARN, TAG, "Unsupported Zalo build " + versionName + " (" + versionCode
                        + "); all feature hooks remain disabled.");
            }
        } catch (PackageManager.NameNotFoundException error) {
            log(Log.WARN, TAG, "Zalo package identity unavailable; hooks remain disabled", error);
        }
    }
}
