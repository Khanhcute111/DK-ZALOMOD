package com.duykhanh.zalomod;

import android.app.Application;
import android.content.Context;
import android.content.ContentValues;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import android.view.View;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.List;
import org.luckypray.dexkit.DexKitBridge;
import org.luckypray.dexkit.query.FindMethod;
import org.luckypray.dexkit.query.enums.StringMatchType;
import org.luckypray.dexkit.query.matchers.MethodMatcher;
import org.luckypray.dexkit.result.MethodData;

import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface;

/**
 * DK-ZALOMOD LibXposed API 102 entry.
 *
 * Current adapters: Zinstant ad-card visibility, hide-seen and silent-typing.
 * All features are toggle-controlled; other Zalo builds fail closed.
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
    private final AtomicBoolean privacyHooksInstalled = new AtomicBoolean(false);
    private static DexKitBridge dexKitBridge;
    private static volatile ClassLoader currentZaloClassLoader;
    private static volatile Context targetContext;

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
                setFeatureStatus("privacy.hide_seen", "scanning", "Đang dò hook trong Zalo " + versionName);
                setFeatureStatus("privacy.silent_typing", "scanning", "Đang dò hook trong Zalo " + versionName);
                setFeatureStatus("ads.hide_zinstant", "scanning", "Đang dò hook quảng cáo Zinstant");
                setFeatureStatus("profile.restore_music", "scanning", "Đang dò hook nhạc hồ sơ");
                targetContext = context.getApplicationContext();
                currentZaloClassLoader = context.getClassLoader();
                installZinstantAdHook(context.getClassLoader());
                installPrivacyHooks(context);
            installProfileMusicHook();

            } else {
                log(Log.WARN, TAG, "Unsupported Zalo build " + versionName + " (" + versionCode
                        + "); all feature hooks remain disabled.");
                for (String key : new String[]{"privacy.hide_seen", "privacy.silent_typing",
                        "ads.hide_zinstant", "profile.restore_music"}) {
                    setFeatureStatus(key, "unsupported", "Không hỗ trợ Zalo " + versionName
                            + " (" + versionCode + "); hook không được cài");
                }
            }
        } catch (PackageManager.NameNotFoundException error) {
            log(Log.WARN, TAG, "Zalo package identity unavailable; hooks remain disabled", error);
        }
    }

    /**
     * DexKit-backed adapters for the upstream hide-seen and silent-typing features.
     * Discovery is fail-closed and refuses overly broad matches.
     */
    private void installPrivacyHooks(Context context) {
        if (!privacyHooksInstalled.compareAndSet(false, true)) return;
        try {
            dexKitBridge = DexKitBridge.create(context.getApplicationInfo().sourceDir);
            installPrivacyMethod("dk-zalomod-hide-seen",
                    FindMethod.create().matcher(MethodMatcher.create()
                            .modifiers(Modifier.PUBLIC | Modifier.FINAL)
                            .returnType("void").paramCount(2)
                            .paramTypes("java.util.ArrayList", "boolean")
                            .addUsingString("SendSeenManager", StringMatchType.Equals)
                            .addUsingString("MessageRepository", StringMatchType.Equals)
                            .addUsingString("MsgList:", StringMatchType.Contains)
                            .addUsingNumber(203).addUsingNumber(107)),
                    "privacy.hide_seen");
            installPrivacyMethod("dk-zalomod-silent-typing",
                    FindMethod.create().matcher(MethodMatcher.create()
                            .modifiers(Modifier.PUBLIC | Modifier.FINAL)
                            .returnType("void").paramCount(4)
                            .paramTypes("java.lang.String", "int", "boolean", "boolean")
                            .addUsingString("MessageRepository", StringMatchType.Equals)
                            .addUsingNumber(10000).addUsingNumber(3000).addUsingNumber(3600001)),
                    "privacy.silent_typing");
        } catch (Throwable error) {
            privacyHooksInstalled.set(false);
            log(Log.WARN, TAG, "DexKit privacy preflight failed; hooks skipped", error);
            setFeatureStatus("privacy.hide_seen", "failed", error.getClass().getSimpleName());
            setFeatureStatus("privacy.silent_typing", "failed", error.getClass().getSimpleName());
        }
    }

    private void installPrivacyMethod(String prefix, FindMethod query, String settingKey) {
        try {
            List<MethodData> matches = dexKitBridge.findMethod(query);
            if (matches == null || matches.isEmpty()) {
                log(Log.WARN, TAG, "No DexKit match for " + settingKey + "; skipped");
                setFeatureStatus(settingKey, "not_found", "Không tìm thấy điểm móc trong bản Zalo này");
                return;
            }
            if (matches.size() != 1) {
                log(Log.WARN, TAG, "Expected one exact match for " + settingKey
                        + " but found " + matches.size() + "; refusing ambiguous hook");
                setFeatureStatus(settingKey, "ambiguous", "Tìm thấy " + matches.size()
                        + " kết quả; từ chối cài hook không rõ đích");
                return;
            }
            int installed = 0;
            for (MethodData data : matches) {
                Method target = data.getMethodInstance(currentZaloClassLoader);
                if (target == null || target.getReturnType() != void.class) continue;
                hook(target).setId(prefix + "-" + installed).intercept(chain -> {
                    if (isFeatureEnabled(settingKey)) return null;
                    return chain.proceed();
                });
                installed++;
            }
            log(Log.INFO, TAG, "Installed " + installed + " hook(s) for " + settingKey);
            setFeatureStatus(settingKey, installed > 0 ? "installed" : "rejected",
                    installed > 0 ? "Đã cài " + installed + " hook; cần kiểm tra hành vi thực tế"
                            : "Không cài được hook hợp lệ");
        } catch (Throwable error) {
            log(Log.WARN, TAG, "Feature hook skipped for " + settingKey, error);
        }
    }


    private void setFeatureStatus(String key, String status, String detail) {
        try {
            Context context = targetContext;
            if (context == null) return;
            ContentValues values = new ContentValues();
            values.put("key", key);
            values.put("status", status);
            values.put("detail", detail);
            context.getContentResolver().update(
                    android.net.Uri.parse("content://com.duykhanh.zalomod.features/runtime"),
                    values, null, null);
        } catch (Throwable error) {
            log(Log.WARN, TAG, "Could not publish runtime status for " + key, error);
        }
    }

    private boolean isFeatureEnabled(String key) {
        android.database.Cursor cursor = null;
        try {
            android.net.Uri uri = android.net.Uri.parse(
                    "content://com.duykhanh.zalomod.features/state");
            cursor = targetContext.getContentResolver()
                    .query(uri, new String[]{"key", "enabled"}, null, null, null);
            if (cursor == null) return false;
            while (cursor.moveToNext()) {
                if (key.equals(cursor.getString(0))) return cursor.getInt(1) == 1;
            }
        } catch (Throwable error) {
            log(Log.WARN, TAG, "Feature setting unavailable: " + key, error);
        } finally {
            if (cursor != null) cursor.close();
        }
        return false;
    }


    /**
     * Restores profile music preference gates using the upstream DexKit signature.
     * The adapter is installed only when the target is a unique exact match.
     */
    private void installProfileMusicHook() {
        try {
            List<MethodData> matches = dexKitBridge.findMethod(FindMethod.create()
                    .matcher(MethodMatcher.create()
                            .modifiers(Modifier.PUBLIC | Modifier.STATIC)
                            .returnType("boolean").paramCount(4)
                            .paramTypes("java.lang.String", "boolean", "boolean", "boolean")
                            .addUsingString("get XML preference -> force to db, need clean code: %s",
                                    StringMatchType.Equals)));
            if (matches == null || matches.size() != 1) {
                log(Log.WARN, TAG, "Profile music target not unique; adapter skipped");
                setFeatureStatus("profile.restore_music", "not_found",
                        "Không có đúng một điểm móc nhạc hồ sơ");
                return;
            }
            Method target = matches.get(0).getMethodInstance(currentZaloClassLoader);
            if (target == null || target.getReturnType() != boolean.class
                    || !Modifier.isStatic(target.getModifiers())) {
                log(Log.WARN, TAG, "Profile music target failed signature validation");
                setFeatureStatus("profile.restore_music", "rejected", "Chữ ký phương thức không khớp");
                return;
            }
            hook(target).setId("dk-zalomod-restore-profile-music").intercept(chain -> {
                if (!isFeatureEnabled("profile.restore_music")) return chain.proceed();
                Object arg = chain.getArg(0);
                if (!(arg instanceof String)) return chain.proceed();
                String key = (String) arg;
                if (key.startsWith("ENABLE_PROFILE_MUSIC_")
                        || key.startsWith("ENABLE_PROFILE_RBT_MUSIC_")) return true;
                if (key.startsWith("ENABLE_FORCE_MOVE_MP3_TO_RBT_")) return false;
                return chain.proceed();
            });
            log(Log.INFO, TAG, "Restore profile music adapter installed");
            setFeatureStatus("profile.restore_music", "installed",
                    "Đã cài hook nhạc hồ sơ; cần kiểm tra hành vi thực tế");
        } catch (Throwable error) {
            log(Log.WARN, TAG, "Profile music adapter skipped safely", error);
            setFeatureStatus("profile.restore_music", "failed",
                    error.getClass().getSimpleName() + ": " + String.valueOf(error.getMessage()));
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
                if (target instanceof View && isFeatureEnabled("ads.hide_zinstant")) {
                    ((View) target).setVisibility(View.GONE);
                }
                return result;
            });
            log(Log.INFO, TAG, "Hide Zinstant ad card hook installed: "
                    + targetMethod.toGenericString());
            setFeatureStatus("ads.hide_zinstant", "installed",
                    "Đã cài hook Zinstant; cần kiểm tra quảng cáo thực tế");
        } catch (Throwable error) {
            zinstantHookInstalled.set(false);
            log(Log.WARN, TAG, "Zinstant ad hook skipped safely", error);
            setFeatureStatus("ads.hide_zinstant", "failed", error.getClass().getSimpleName()
                    + ": " + String.valueOf(error.getMessage()));
        }
    }
}
