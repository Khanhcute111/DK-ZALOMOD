package com.duykhanh.zalomod;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Context;

public class FloatingMenuService extends Service {
    public static final String ACTION_SHOW = "com.duykhanh.zalomod.SHOW";
    private static final String CHANNEL = "dk_floating_menu";
    private WindowManager wm;
    private View bubble;
    private View panel;
    private WindowManager.LayoutParams bubbleParams, panelParams;
    private boolean expanded = false;

    @Override public void onCreate() {
        super.onCreate();
        createChannel();
        Notification.Builder nb = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        Notification n = nb.setSmallIcon(android.R.drawable.ic_menu_view)
                .setContentTitle("DK Zalo Mod đang hoạt động")
                .setContentText("Menu nổi sẵn sàng trên màn hình")
                .setOngoing(true).build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(77, n, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else startForeground(77, n);
        wm = (WindowManager)getSystemService(WINDOW_SERVICE);
        showBubble();
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel(CHANNEL, "DK Floating Menu", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);
        }
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private int overlayType() { return Build.VERSION.SDK_INT >= 26 ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE; }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(radius));
        d.setStroke(dp(1), 0xff3c526d);
        return d;
    }

    private TextView item(String label, boolean primary) {
        TextView t = new TextView(this);
        t.setText(label); t.setTextColor(Color.WHITE); t.setTextSize(13);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(13), dp(10), dp(13), dp(10));
        t.setBackground(bg(primary ? 0xff123a59 : 0xff182334, 15));
        return t;
    }

    private void showBubble() {
        if (!Settings.canDrawOverlays(this) || bubble != null) return;
        bubble = item("DK", true);
        bubble.setTextSize(15);
        bubbleParams = new WindowManager.LayoutParams(dp(54), dp(54), overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        bubbleParams.gravity = Gravity.TOP | Gravity.END;
        bubbleParams.x = dp(10); bubbleParams.y = dp(220);
        bubble.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY; int startX, startY; long downAt;
            @Override public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        downX=e.getRawX(); downY=e.getRawY();
                        startX=bubbleParams.x; startY=bubbleParams.y; downAt=System.currentTimeMillis(); return true;
                    case MotionEvent.ACTION_MOVE:
                        bubbleParams.x = Math.max(0, startX + (int)(downX-e.getRawX()));
                        bubbleParams.y = Math.max(0, startY + (int)(e.getRawY()-downY));
                        wm.updateViewLayout(bubble, bubbleParams); return true;
                    case MotionEvent.ACTION_UP:
                        if (Math.abs(e.getRawX()-downX)<dp(8) && Math.abs(e.getRawY()-downY)<dp(8)) togglePanel();
                        return true;
                }
                return true;
            }
        });
        wm.addView(bubble, bubbleParams);
    }

    private void togglePanel() {
        if (expanded) { removePanel(); return; }
        expanded = true;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(9), dp(9), dp(9), dp(9));
        box.setBackground(bg(0xee0b1422, 20));
        addAction(box, "DK ZALO MOD  ·  ×", true, this::removePanel);
        addAction(box, "Mở Zalo", false, this::openZalo);
        addAction(box, "Sao chép câu trả lời nhanh", false, this::copySnippet);
        addAction(box, "Mở ghi chú DK", false, this::openNotes);
        addAction(box, "Ẩn menu", false, this::removePanel);
        panel = box;
        panelParams = new WindowManager.LayoutParams(dp(228), -2, overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        panelParams.gravity = Gravity.TOP | Gravity.END;
        panelParams.x = bubbleParams.x;
        panelParams.y = bubbleParams.y + dp(60);
        try { wm.addView(panel, panelParams); } catch (Exception e) { expanded=false; panel=null; }
    }

    private void addAction(LinearLayout box, String label, boolean primary, Runnable action) {
        TextView t = item(label, primary);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(6);
        box.addView(t, lp);
        t.setOnClickListener(v -> action.run());
    }

    private void openZalo() {
        Intent i = getPackageManager().getLaunchIntentForPackage("com.zing.zalo");
        if (i == null) Toast.makeText(this, "Chưa tìm thấy ứng dụng Zalo", Toast.LENGTH_SHORT).show();
        else { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i); }
        removePanel();
    }

    private void copySnippet() {
        String value = getSharedPreferences("dk_zalo", MODE_PRIVATE).getString("snippet", "Mình sẽ phản hồi bạn sau nhé!");
        ClipboardManager cm = (ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("DK quick reply", value));
        Toast.makeText(this, "Đã sao chép. Bạn tự dán vào cuộc trò chuyện.", Toast.LENGTH_SHORT).show();
        removePanel();
    }

    private void openNotes() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i); removePanel();
    }

    private void removePanel() {
        expanded=false;
        if (panel != null) { try { wm.removeView(panel); } catch (Exception ignored) {} panel=null; }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (bubble == null) showBubble();
        return START_STICKY;
    }

    @Override public void onDestroy() {
        removePanel();
        if (bubble != null) { try { wm.removeView(bubble); } catch (Exception ignored) {} bubble=null; }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
