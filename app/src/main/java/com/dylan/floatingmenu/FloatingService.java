package com.dylan.floatingmenu;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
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

public class FloatingService extends Service {
    private static final String CHANNEL_ID = "dylan_overlay";
    private WindowManager windowManager;
    private View bubble;
    private View panel;
    private WindowManager.LayoutParams bubbleParams;
    private WindowManager.LayoutParams panelParams;
    private boolean panelVisible = false;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        startForeground(7, buildNotification());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            stopSelf();
            return;
        }
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        showBubble();
    }

    private int overlayType() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void showBubble() {
        if (bubble != null) return;
        TextView logo = text("D", 18, Color.WHITE, true);
        logo.setBackground(shape(0xFF4558D8, 100));
        bubble = logo;

        bubbleParams = new WindowManager.LayoutParams(
                dp(52), dp(52), overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        bubbleParams.gravity = Gravity.TOP | Gravity.START;
        bubbleParams.x = dp(18);
        bubbleParams.y = dp(180);

        logo.setOnClickListener(v -> showPanel());
        makeDraggable(logo, bubbleParams, false);
        windowManager.addView(bubble, bubbleParams);
    }

    private void showPanel() {
        if (panelVisible || windowManager == null) return;
        if (bubble != null) {
            try { windowManager.removeView(bubble); } catch (Exception ignored) {}
            bubble = null;
        }

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(8), dp(12), dp(12));
        card.setBackground(shape(Color.WHITE, dp(16)));
        card.setElevation(dp(10));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView name = text("Dylan", 16, 0xFF20243A, true);
        name.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        header.addView(name, new LinearLayout.LayoutParams(0, dp(42), 1));

        TextView minimize = text("−", 25, 0xFF343A50, false);
        minimize.setBackground(shape(0xFFEFF1F7, dp(9)));
        LinearLayout.LayoutParams control = new LinearLayout.LayoutParams(dp(38), dp(34));
        control.setMargins(dp(4), 0, dp(4), 0);
        header.addView(minimize, control);

        TextView close = text("×", 23, Color.WHITE, false);
        close.setBackground(shape(0xFFE34D59, dp(9)));
        header.addView(close, new LinearLayout.LayoutParams(dp(38), dp(34)));

        TextView content = text("Menú flotante activo", 14, 0xFF656B7C, false);
        content.setPadding(0, dp(14), 0, dp(6));

        card.addView(header);
        card.addView(content);
        panel = card;

        panelParams = new WindowManager.LayoutParams(
                dp(240), WindowManager.LayoutParams.WRAP_CONTENT, overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        panelParams.gravity = Gravity.TOP | Gravity.START;
        panelParams.x = dp(18);
        panelParams.y = dp(180);

        minimize.setOnClickListener(v -> minimizePanel());
        close.setOnClickListener(v -> stopSelf());
        makeDraggable(header, panelParams, true);
        windowManager.addView(panel, panelParams);
        panelVisible = true;
    }

    private void minimizePanel() {
        removePanel();
        showBubble();
    }

    private void removePanel() {
        if (panel != null && windowManager != null) {
            try { windowManager.removeView(panel); } catch (Exception ignored) {}
        }
        panel = null;
        panelVisible = false;
    }

    private void makeDraggable(View view, WindowManager.LayoutParams params, boolean isPanel) {
        view.setOnTouchListener(new View.OnTouchListener() {
            int startX, startY;
            float downX, downY;
            boolean moved;

            @Override public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = params.x;
                    startY = params.y;
                    downX = event.getRawX();
                    downY = event.getRawY();
                    moved = false;
                    return false;
                } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    float dx = event.getRawX() - downX;
                    float dy = event.getRawY() - downY;
                    if (Math.abs(dx) > dp(5) || Math.abs(dy) > dp(5)) moved = true;
                    if (moved) {
                        params.x = startX + (int) dx;
                        params.y = startY + (int) dy;
                        try { windowManager.updateViewLayout(isPanel ? panel : bubble, params); }
                        catch (Exception ignored) {}
                        return true;
                    }
                }
                return false;
            }
        });
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Menú flotante Dylan", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Mantiene activo el botón flotante");
            getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }

    private Notification buildNotification() {
        Intent open = new Intent(this, MainActivity.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pending = PendingIntent.getActivity(this, 0, open, flags);
        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        return builder.setContentTitle("Dylan está activo")
                .setContentText("El botón flotante está disponible")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentIntent(pending)
                .setOngoing(true)
                .build();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        removePanel();
        if (bubble != null && windowManager != null) {
            try { windowManager.removeView(bubble); } catch (Exception ignored) {}
            bubble = null;
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
