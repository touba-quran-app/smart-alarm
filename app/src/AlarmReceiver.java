package com.kira.smartalarm;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class AlarmReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (action == null || action.equals("BACKUP")) {
            Store.log(context, action == null ? "FIRE broadcast received" : "BACKUP alarm fired (primary entry never arrived)");
            Store.p(context).edit().putLong("fire_at", System.currentTimeMillis()).commit();
            KeepAliveService.sync(context);
            Store.fireDue(context, 30000L, 43200000L);
            Store.armCheck(context);
            Store.scheduleMaster(context);
            if (!Store.pending(context)) {
                return;
            }
        } else if (action.equals("TEST")) {
            Store.log(context, "TEST broadcast received");
            Store.setPending(context, true);
        } else {
            if (action.equals("CLOCKFIX")) {
                JSONObject nextOn = SysClock.nextOn(context);
                Store.log(context, "notification action: put the alarm back in the phone clock");
                if (nextOn != null) {
                    Store.p(context).edit().putBoolean("fix_from_user", true).commit();
                    SysClock.fix(context, nextOn);
                    Store.p(context).edit().putBoolean("fix_from_user", false).commit();
                    return;
                }
                return;
            }
            if (action.equals("CHECK")) {
                Store.log(context, "6h self-check fired");
                Store.ensure(context);
                return;
            } else if (!Store.pending(context)) {
                return;
            }
        }
        start(context);
    }

    /* Posts the ring screen as a notification with a full-screen intent before the
       service starts, so the alarm still shows up when the system refuses the
       foreground-service start (Android 12+ background restrictions, OEM kills). */
    static void ringNotification(Context context) {
        try {
            NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
            if (notificationManager == null) {
                return;
            }
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel notificationChannel = new NotificationChannel("ring2", context.getString(R.string.notif_channel), 4);
                notificationChannel.setSound(null, null);
                notificationChannel.enableVibration(false);
                notificationChannel.setLockscreenVisibility(1);
                notificationManager.createNotificationChannel(notificationChannel);
            }
            PendingIntent activity = PendingIntent.getActivity(context, 3, new Intent(context, (Class<?>) RingActivity.class).addFlags(335544320), 201326592);
            Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(context, "ring2") : new Notification.Builder(context);
            builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle(context.getString(R.string.notif_title)).setContentText(context.getString(R.string.notif_text)).setCategory("alarm").setOngoing(true).setContentIntent(activity).setFullScreenIntent(activity, true);
            notificationManager.notify(8, builder.build());
        } catch (Throwable th) {
            Store.log(context, "!! ring notification failed: " + th.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void start(Context context) {
        ringNotification(context);
        try {
            Intent intent = new Intent(context, (Class<?>) AlarmService.class);
            if (Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(intent);
            } else {
                context.startService(intent);
            }
        } catch (Exception e) {
            Store.log(context, "!! startForegroundService failed: " + e.getMessage());
            Store.resumeIn(context, 2000L);
        }
    }
}
