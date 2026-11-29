package com.duykhanh.zalomod;

import android.app.Application;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import android.view.View;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.atomic.AtomicBoolean;

import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface;

/**
 * DK-ZALOMOD LibXposed API 102 entry.
 *
 * The only enabled feature in this checkpoint is the exact-profile Zinstant
 * ad-card visibility hook for Zalo 26.08.01. Other Zalo builds fail closed.
 */
public final class DKZaloModule extends XposedModule {
    private static final String TAG = "DK-ZALOMOD";
    private static final String ZALO_PACKAGE = "com.zing.zalo";
    private static final long SUPPORTED_ZALO_VERSION_CODE = 260801903L;
    private static final String ZINSTANT_AD_VIEW =
            "com.zing.zalo.ui.widget.ZinstantAdItemView";
    private static final String ZINSTANT_BIND_METHOD = "c";

    private final AtomicBoolean contextProbeInstalled = new AtomicBoolean(false);
    private final AtomicBoolean versionReported = new AtomicBoolean(false);
    private final AtomicBoolean zinstantHookInstalled = new AtomicBoolean(false);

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
        if (!ZALO_PACKAGE.equals(context.getPackageName())
                || !versionReported.compareAndSet(false, true)) {
            return;
        }
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(ZALO_PACKAGE, 0);
            long versionCode = Build.VERSION.SDK_INT >= 28
                    ? info.getLongVersionCode() : info.versionCode;
            String versionName = info.versionName == null ? "unknown" : info.versionName;
            if (versionCode == SUPPORTED_ZALO_VERSION_CODE) {
                log(Log.INFO, TAG, "Exact Zalo profile match: " + versionName
                        + " (" + versionCode + "); starting feature preflight.");
                installZinstantAdHook(context.getClassLoader());
            } else {
                log(Log.WARN, TAG, "Unsupported Zalo build " + versionName + " (" + versionCode
                        + "); all feature hooks remain disabled.");
            }
        } catch (PackageManager.NameNotFoundException error) {
            log(Log.WARN, TAG, "Zalo package identity unavailable; hooks remain disabled", error);
        }
    }

    /**
     * Hides the native Zinstant ad card after its own bind method completes.
     * This is deliberately limited to the exact class/method pair in the
     * statically verified 26.08.01 symbol profile. It does not block requests,
     * modify account state, or touch non-ad message content.
     */
    private void installZinstantAdHook(ClassLoader classLoader) {
        if (classLoader == null || !zinstantHookInstalled.compareAndSet(false, true)) {
            return;
        }
        try {
            Class<?> adViewClass = Class.forName(ZINSTANT_AD_VIEW, false, classLoader);
            if (!View.class.isAssignableFrom(adViewClass)) {
                throw new IllegalStateException("Zinstant ad target is not an Android View");
            }

            Method targetMethod = null;
            for (Method method : adViewClass.getDeclaredMethods()) {
                if (!ZINSTANT_BIND_METHOD.equals(method.getName())
                        || Modifier.isStatic(method.getModifiers())
                        || method.getReturnType() != void.class) {
                    continue;
                }
                if (targetMethod != null) {
                    throw new IllegalStateException(
                            "Ambiguous Zinstant bind anchor; refusing broad hook");
                }
                targetMethod = method;
            }

            if (targetMethod == null) {
                throw new NoSuchMethodException(
                        ZINSTANT_AD_VIEW + "#" + ZINSTANT_BIND_METHOD + "():void");
            }

            String hookId = "dk-zalomod-hide-zinstant-" + targetMethod.toGenericString();
            hook(targetMethod).setId(hookId).intercept(chain -> {
                Object result = chain.proceed();
                Object target = chain.getThisObject();
                if (target instanceof View) {
                    ((View) target).setVisibility(View.GONE);
                }
                return result;
            });
            log(Log.INFO, TAG, "Hide Zinstant ad card hook installed: "
                    + targetMethod.toGenericString());
        } catch (Throwable error) {
            zinstantHookInstalled.set(false);
            log(Log.WARN, TAG, "Zinstant ad hook skipped safely", error);
        }
    }
}
