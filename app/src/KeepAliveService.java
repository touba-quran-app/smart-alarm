package com.kira.smartalarm;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

/* loaded from: classes.dex */
public class KeepAliveService extends Service {
    static boolean running = false;
    Handler h = new Handler(Looper.getMainLooper());
    Runnable beat = new Runnable() { // from class: com.kira.smartalarm.KeepAliveService.1
        @Override // java.lang.Runnable
        public void run() {
            if (!Store.anyOn(KeepAliveService.this)) {
                KeepAliveService.this.stopSelf();
                return;
            }
            if (!Store.pending(KeepAliveService.this) && Store.ringDueNow(KeepAliveService.this, 120000L)) {
                AlarmReceiver.start(KeepAliveService.this);
                Store.scheduleMaster(KeepAliveService.this);
            }
            int regState = Store.regState(KeepAliveService.this);
            boolean z = HealthActivity.notifOk(KeepAliveService.this) && HealthActivity.channelOk(KeepAliveService.this);
            SharedPreferences p = Store.p(KeepAliveService.this);
            int i = p.getInt("beat_reg", -1);
            boolean z2 = p.getBoolean("beat_notif", true);
            long currentTimeMillis = System.currentTimeMillis();
            String string = p.getString("beat_hist", "");
            StringBuilder sb = new StringBuilder();
            if (!string.isEmpty()) {
                String[] split = string.split(",");
                for (int max = Math.max(0, split.length - 39); max < split.length; max++) {
                    if (split[max].length() > 0) {
                        sb.append(split[max]).append(",");
                    }
                }
            }
            sb.append(currentTimeMillis);
            p.edit().putLong("beat", currentTimeMillis).putInt("beat_reg", regState).putBoolean("beat_notif", z).putString("beat_hist", sb.toString()).commit();
            if (regState != i) {
                Store.log(KeepAliveService.this, "alarm registered in system: " + (regState == 1 ? "yes" : regState == 0 ? "NO" : "unknown"));
            }
            if (z != z2) {
                Store.log(KeepAliveService.this, "notifications ok: " + z);
            }
            if (regState == 0) {
                Store.log(KeepAliveService.this, "!! alarm was missing, re-registering");
                Store.scheduleMaster(KeepAliveService.this);
            }
            try {
                SysClock.watch(KeepAliveService.this);
            } catch (Throwable th) {
            }
            Store.detectMiss(KeepAliveService.this);
            if (!Store.pending(KeepAliveService.this)) {
                Store.reconcile(KeepAliveService.this);
            }
            KeepAliveService.this.h.postDelayed(this, 30000L);
        }
    };

    @Override // android.app.Service, android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(Loc.apply(context));
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    static PendingIntent restartPI(Context context) {
        Intent intent = new Intent(context, (Class<?>) KeepAliveService.class);
        return Build.VERSION.SDK_INT >= 26 ? PendingIntent.getForegroundService(context, 9, intent, 201326592) : PendingIntent.getService(context, 9, intent, 201326592);
    }

    static void scheduleRestart(Context context, long j) {
        try {
            Store.am(context).setExactAndAllowWhileIdle(0, System.currentTimeMillis() + j, restartPI(context));
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void sync(Context context) {
        try {
            if (Store.anyOn(context)) {
                Intent intent = new Intent(context, (Class<?>) KeepAliveService.class);
                if (Build.VERSION.SDK_INT >= 26) {
                    context.startForegroundService(intent);
                    return;
                } else {
                    context.startService(intent);
                    return;
                }
            }
            context.stopService(new Intent(context, (Class<?>) KeepAliveService.class));
            try {
                Store.am(context).cancel(restartPI(context));
            } catch (Throwable th) {
            }
        } catch (Throwable th2) {
            Store.log(context, "!! keep-alive service start failed: " + th2.getClass().getSimpleName() + " " + th2.getMessage());
        }
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        try {
            startForeground(9, build());
        } catch (Throwable th) {
            Store.log(this, "!! startForeground failed: " + th.getMessage());
        }
        Store.detectMiss(this);
        if (!running) {
            running = true;
            Store.log(this, "keep-alive service started");
        }
        this.h.removeCallbacks(this.beat);
        this.h.post(this.beat);
        return 1;
    }

    Notification build() {
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel notificationChannel = new NotificationChannel("keep", getString(R.string.keep_channel), 2);
            notificationChannel.setSound(null, null);
            notificationChannel.enableVibration(false);
            notificationChannel.setShowBadge(false);
            notificationManager.createNotificationChannel(notificationChannel);
        }
        PendingIntent activity = PendingIntent.getActivity(this, 10, new Intent(this, (Class<?>) MainActivity.class), 201326592);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, "keep") : new Notification.Builder(this);
        builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle(getString(R.string.keep_title)).setContentText(getString(R.string.keep_text)).setOngoing(true).setContentIntent(activity).setCategory("service");
        return builder.build();
    }

    @Override // android.app.Service
    public void onTaskRemoved(Intent intent) {
        Store.log(this, "app swiped from recents (service restart scheduled)");
        if (Store.anyOn(this)) {
            scheduleRestart(this, 1500L);
        }
        super.onTaskRemoved(intent);
    }

    @Override // android.app.Service
    public void onDestroy() {
        running = false;
        this.h.removeCallbacks(this.beat);
        if (Store.anyOn(this)) {
            Store.log(this, "keep-alive service destroyed (restart scheduled)");
            scheduleRestart(this, 1500L);
        }
        super.onDestroy();
    }
}
