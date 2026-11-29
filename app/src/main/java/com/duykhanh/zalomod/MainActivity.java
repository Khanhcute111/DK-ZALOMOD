package com.duykhanh.zalomod;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.content.Context;
import android.database.Cursor;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Switch;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int OVERLAY_REQ = 701;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("dk_zalo", MODE_PRIVATE);
        getWindow().setStatusBarColor(Color.rgb(8, 12, 22));
        getWindow().setNavigationBarColor(Color.rgb(8, 12, 22));
        render();
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setAllCaps(false);
        return b;
    }

    private void render() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(22));
        root.setBackgroundColor(Color.rgb(8, 12, 22));
        setContentView(root);

        TextView brand = text("DK-ZALOMOD", 13, Color.rgb(64, 205, 255));
        root.addView(brand);
        TextView title = text("Duy Khánh Mod", 30, Color.WHITE);
        title.setPadding(0, dp(8), 0, dp(4));
        root.addView(title);
        TextView subtitle = text("Xposed module • Tùy chỉnh tính năng Zalo", 13, 0xff9ba9bd);
        root.addView(subtitle);

        TextView featureTitle = text("TÍNH NĂNG MODULE", 13, 0xff9ba9bd);
        featureTitle.setPadding(0, dp(20), 0, dp(8));
        root.addView(featureTitle);
        addFeatureSwitch(root, "Ẩn trạng thái đã xem", "privacy.hide_seen",
                "Chặn lời gọi gửi trạng thái đã xem từ Zalo.");
        addFeatureSwitch(root, "Ẩn trạng thái đang nhập", "privacy.silent_typing",
                "Chặn tín hiệu đang nhập khi bạn soạn tin.");
        addFeatureSwitch(root, "Ẩn quảng cáo Zinstant", "ads.hide_zinstant",
                "Ẩn thẻ quảng cáo Zinstant trong giao diện Zalo.");
        addFeatureSwitch(root, "Khôi phục nhạc hồ sơ", "profile.restore_music",
                "Mở lại các cờ tùy chọn nhạc hồ sơ theo adapter upstream.");
        addRuntimeDiagnostics(root);
        TextView restartNote = text("Thay đổi tính năng cần khởi động lại Zalo. Chỉ hỗ trợ Zalo 26.08.01 ở bản thử nghiệm này.", 12, 0xffffc56b);
        restartNote.setPadding(0, dp(6), 0, dp(8));
        root.addView(restartNote);

        TextView status = text(Settings.canDrawOverlays(this)
                ? "● Quyền hiển thị trên ứng dụng: ĐÃ CẤP"
                : "○ Cần cấp quyền hiển thị trên ứng dụng", 14,
                Settings.canDrawOverlays(this) ? 0xff5ee6a8 : 0xffffc56b);
        status.setPadding(0, dp(22), 0, dp(12));
        root.addView(status);

        Button permission = button("1. CẤP QUYỀN MENU NỔI");
        root.addView(permission);
        permission.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivityForResult(i, OVERLAY_REQ);
            } else Toast.makeText(this, "Đã có quyền menu nổi", Toast.LENGTH_SHORT).show();
        });

        Button start = button("2. BẬT MENU NỔI DK");
        root.addView(start);
        start.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Hãy cấp quyền menu nổi trước", Toast.LENGTH_LONG).show();
                return;
            }
            Intent i = new Intent(this, FloatingMenuService.class).setAction(FloatingMenuService.ACTION_SHOW);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
            Toast.makeText(this, "Menu DK đang chạy", Toast.LENGTH_SHORT).show();
        });

        Button stop = button("TẮT MENU NỔI");
        root.addView(stop);
        stop.setOnClickListener(v -> stopService(new Intent(this, FloatingMenuService.class)));

        TextView noteLabel = text("TIN NHẮN / GHI CHÚ NHANH", 13, 0xff9ba9bd);
        noteLabel.setPadding(0, dp(24), 0, dp(8));
        root.addView(noteLabel);
        EditText snippet = new EditText(this);
        snippet.setTextColor(Color.WHITE);
        snippet.setHintTextColor(0xff718096);
        snippet.setHint("Nhập câu trả lời nhanh để sao chép từ menu nổi");
        snippet.setMinLines(2);
        snippet.setText(prefs.getString("snippet", "Mình sẽ phản hồi bạn sau nhé!"));
        root.addView(snippet, new LinearLayout.LayoutParams(-1, dp(104)));
        Button save = button("LƯU CÂU TRẢ LỜI NHANH");
        root.addView(save);
        save.setOnClickListener(v -> {
            prefs.edit().putString("snippet", snippet.getText().toString()).apply();
            Toast.makeText(this, "Đã lưu trên thiết bị", Toast.LENGTH_SHORT).show();
        });

        TextView foot = text("DK-ZALOMOD • Lê Văn Duy Khánh 207\nMenu nổi chỉ tạo lối tắt do bạn chủ động bấm; không đọc trộm tin nhắn hay tự gửi nội dung.", 12, 0xff7e8da3);
        foot.setPadding(0, dp(22), 0, 0);
        root.addView(foot);
    }



    private void addRuntimeDiagnostics(LinearLayout root) {
        TextView heading = text("TRẠNG THÁI HOOK TRONG ZALO", 13, 0xff9ba9bd);
        heading.setPadding(0, dp(18), 0, dp(8));
        root.addView(heading);
        TextView output = text("Chưa có dữ liệu. Mở Zalo để module kiểm tra hook.", 12, 0xffc6d2e2);
        output.setGravity(Gravity.TOP);
        output.setPadding(dp(12), dp(12), dp(12), dp(12));
        output.setBackgroundColor(Color.rgb(18, 26, 40));
        root.addView(output, new LinearLayout.LayoutParams(-1, -2));
        Button refresh = button("LÀM MỚI CHẨN ĐOÁN");
        root.addView(refresh);
        Runnable load = () -> {
            StringBuilder report = new StringBuilder();
            String[] labels = {"privacy.hide_seen", "privacy.silent_typing",
                    "ads.hide_zinstant", "profile.restore_music"};
            String[] names = {"Ẩn đã xem", "Ẩn đang nhập", "Ẩn Zinstant", "Nhạc hồ sơ"};
            Cursor cursor = null;
            try {
                cursor = getContentResolver().query(
                        Uri.parse("content://com.duykhanh.zalomod.features/state"),
                        new String[]{"key", "enabled", "status", "detail"}, null, null, null);
                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        String key = cursor.getString(0);
                        for (int i = 0; i < labels.length; i++) {
                            if (!labels[i].equals(key)) continue;
                            String status = cursor.getString(2);
                            String detail = cursor.getString(3);
                            report.append(names[i]).append(" · ")
                                    .append(statusLabel(status)).append("\\n")
                                    .append(detail).append("\\n\\n");
                        }
                    }
                }
            } catch (Throwable error) {
                report.append("Không đọc được trạng thái: ")
                        .append(error.getClass().getSimpleName());
            } finally {
                if (cursor != null) cursor.close();
            }
            if (report.length() == 0) report.append("Chưa có dữ liệu runtime. Hãy mở Zalo sau khi bật module.");
            output.setText(report.toString().trim());
        };
        refresh.setOnClickListener(v -> load.run());
        load.run();
    }

    private String statusLabel(String status) {
        if ("installed".equals(status)) return "ĐÃ CÀI HOOK";
        if ("scanning".equals(status)) return "ĐANG KIỂM TRA";
        if ("not_found".equals(status)) return "KHÔNG TÌM THẤY";
        if ("ambiguous".equals(status)) return "KẾT QUẢ MƠ HỒ";
        if ("unsupported".equals(status)) return "KHÔNG HỖ TRỢ";
        if ("failed".equals(status)) return "CÀI ĐẶT THẤT BẠI";
        if ("rejected".equals(status)) return "BỊ TỪ CHỐI";
        return "CHƯA CÓ DỮ LIỆU";
    }

    private void addFeatureSwitch(LinearLayout root, String label, String key, String description) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(12), dp(8), dp(12), dp(8));
        row.setBackgroundColor(Color.rgb(18, 26, 40));
        Switch toggle = new Switch(this);
        toggle.setText(label);
        toggle.setTextColor(Color.WHITE);
        toggle.setChecked(prefs.getBoolean(key, false));
        toggle.setOnCheckedChangeListener((button, checked) ->
                prefs.edit().putBoolean(key, checked).apply());
        row.addView(toggle);
        TextView hint = text(description, 12, 0xff9ba9bd);
        row.addView(hint);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(8);
        root.addView(row, lp);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        render();
    }
}
