package com.duykhanh.zalomod;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.Binder;

public final class DKFeatureProvider extends ContentProvider {
    public static final String AUTHORITY = "com.duykhanh.zalomod.features";
    private static final String PREFS = "dk_zalo";

    @Override public boolean onCreate() { return true; }

    @Override public Cursor query(Uri uri, String[] projection, String selection,
            String[] selectionArgs, String sortOrder) {
        Context context = getContext();
        if (context == null || !"/state".equals(uri.getPath())) return null;
        MatrixCursor cursor = new MatrixCursor(new String[]{"key", "enabled", "status", "detail"});
        var prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        cursor.addRow(new Object[]{"privacy.hide_seen", prefs.getBoolean("privacy.hide_seen", false) ? 1 : 0, prefs.getString("runtime.privacy.hide_seen.status", "unknown"), prefs.getString("runtime.privacy.hide_seen.detail", "Chưa có dữ liệu runtime")});
        cursor.addRow(new Object[]{"privacy.silent_typing", prefs.getBoolean("privacy.silent_typing", false) ? 1 : 0, prefs.getString("runtime.privacy.silent_typing.status", "unknown"), prefs.getString("runtime.privacy.silent_typing.detail", "Chưa có dữ liệu runtime")});
        cursor.addRow(new Object[]{"ads.hide_zinstant", prefs.getBoolean("ads.hide_zinstant", false) ? 1 : 0, prefs.getString("runtime.ads.hide_zinstant.status", "unknown"), prefs.getString("runtime.ads.hide_zinstant.detail", "Chưa có dữ liệu runtime")});
        cursor.addRow(new Object[]{"profile.restore_music", prefs.getBoolean("profile.restore_music", false) ? 1 : 0, prefs.getString("runtime.profile.restore_music.status", "unknown"), prefs.getString("runtime.profile.restore_music.detail", "Chưa có dữ liệu runtime")});
        return cursor;
    }

    @Override public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        Context context = getContext();
        if (context == null || !"/runtime".equals(uri.getPath()) || values == null) return 0;
        String[] callerPackages = context.getPackageManager()
                .getPackagesForUid(Binder.getCallingUid());
        boolean fromZalo = false;
        if (callerPackages != null) {
            for (String callerPackage : callerPackages) {
                if ("com.zing.zalo".equals(callerPackage)) {
                    fromZalo = true;
                    break;
                }
            }
        }
        if (!fromZalo) return 0;
        String key = values.getAsString("key");
        String status = values.getAsString("status");
        String detail = values.getAsString("detail");
        if (key == null || status == null) return 0;
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString("runtime." + key + ".status", status)
                .putString("runtime." + key + ".detail", detail == null ? "" : detail)
                .apply();
        return 1;
    }
    @Override public String getType(Uri uri) { return "vnd.android.cursor.dir/vnd.dk.feature"; }
    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String selection, String[] selectionArgs) { throw new UnsupportedOperationException(); }
}
