package com.kira.smartalarm;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.Vibrator;

/* loaded from: classes.dex */
public class AlarmService extends Service {
    static boolean ringing = false;
    MediaPlayer mp;
    BroadcastReceiver screenRx;
    Vibrator vib;
    PowerManager.WakeLock wl;
    Handler h = new Handler(Looper.getMainLooper());
    Runnable tick = new Runnable() { // from class: com.kira.smartalarm.AlarmService.1
        @Override // java.lang.Runnable
        public void run() {
            if (!Store.pending(AlarmService.this)) {
                AlarmService.this.stopSelf();
                return;
            }
            try {
                AudioManager audioManager = (AudioManager) AlarmService.this.getSystemService("audio");
                audioManager.setStreamVolume(4, audioManager.getStreamMaxVolume(4), 0);
                if (AlarmService.this.mp != null && !AlarmService.this.mp.isPlaying()) {
                    AlarmService.this.mp.start();
                }
            } catch (Exception e) {
            }
            if (AlarmService.this.wl != null && !AlarmService.this.wl.isHeld()) {
                AlarmService.this.wl.acquire(1800000L);
            }
            Store.resumeIn(AlarmService.this, 12000L);
            if (!RingActivity.visible) {
                ((NotificationManager) AlarmService.this.getSystemService("notification")).notify(8, AlarmService.this.build());
                Ring.show(AlarmService.this);
            }
            AlarmService.this.h.postDelayed(this, 4000L);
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

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        if (!Store.pending(this)) {
            stopSelf();
            return 2;
        }
        if (ringing) {
            return 1;
        }
        ringing = true;
        Store.log(this, "AlarmService started, ringing");
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel notificationChannel = new NotificationChannel("ring2", getString(R.string.notif_channel), 4);
            notificationChannel.setSound(null, null);
            notificationChannel.enableVibration(false);
            notificationChannel.setLockscreenVisibility(1);
            notificationManager.createNotificationChannel(notificationChannel);
        }
        new Intent(this, (Class<?>) RingActivity.class).addFlags(335544320);
        Notification build = build();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(7, build, 2);
        } else {
            startForeground(7, build);
        }
        PowerManager.WakeLock newWakeLock = ((PowerManager) getSystemService("power")).newWakeLock(1, "smartalarm:ring");
        this.wl = newWakeLock;
        newWakeLock.acquire(1800000L);
        AudioManager audioManager = (AudioManager) getSystemService("audio");
        try {
            audioManager.setStreamVolume(4, audioManager.getStreamMaxVolume(4), 0);
        } catch (Exception e) {
        }
        try {
            Uri defaultUri = RingtoneManager.getDefaultUri(4);
            if (defaultUri == null) {
                defaultUri = RingtoneManager.getDefaultUri(1);
            }
            MediaPlayer mediaPlayer = new MediaPlayer();
            this.mp = mediaPlayer;
            mediaPlayer.setDataSource(this, defaultUri);
            this.mp.setAudioAttributes(new AudioAttributes.Builder().setUsage(4).setContentType(4).build());
            this.mp.setLooping(true);
            this.mp.prepare();
            this.mp.start();
        } catch (Exception e2) {
        }
        Vibrator vibrator = (Vibrator) getSystemService("vibrator");
        this.vib = vibrator;
        if (vibrator != null) {
            vibrator.vibrate(new long[]{0, 800, 600}, 0);
        }
        registerScreen();
        Ring.show(this);
        this.h.postDelayed(this.tick, 4000L);
        return 1;
    }

    Notification build() {
        PendingIntent activity = PendingIntent.getActivity(this, 3, new Intent(this, (Class<?>) RingActivity.class).addFlags(335544320), 201326592);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, "ring2") : new Notification.Builder(this);
        builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle(getString(R.string.notif_title)).setContentText(getString(R.string.notif_text)).setCategory("alarm").setOngoing(true).setContentIntent(activity).setFullScreenIntent(activity, true);
        return builder.build();
    }

    @Override // android.app.Service
    public void onTaskRemoved(Intent intent) {
        if (Store.pending(this)) {
            Store.resumeIn(this, 1500L);
        }
        super.onTaskRemoved(intent);
    }

    void registerScreen() {
        if (this.screenRx != null) {
            return;
        }
        this.screenRx = new BroadcastReceiver() { // from class: com.kira.smartalarm.AlarmService.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if (!Store.pending(AlarmService.this)) {
                    return;
                }
                String action = intent == null ? "" : intent.getAction();
                if ("android.intent.action.SCREEN_ON".equals(action) || "android.intent.action.USER_PRESENT".equals(action)) {
                    Store.log(AlarmService.this, "screen is on and the alarm is still ringing -> ring screen back on top");
                    Ring.show(AlarmService.this);
                }
            }
        };
        try {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("android.intent.action.SCREEN_ON");
            intentFilter.addAction("android.intent.action.USER_PRESENT");
            registerReceiver(this.screenRx, intentFilter);
        } catch (Throwable th) {
            Store.log(this, "!! screen receiver failed: " + th.getMessage());
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        ringing = false;
        BroadcastReceiver broadcastReceiver = this.screenRx;
        if (broadcastReceiver != null) {
            try {
                unregisterReceiver(broadcastReceiver);
            } catch (Throwable th) {
            }
            this.screenRx = null;
        }
        this.h.removeCallbacks(this.tick);
        if (Store.pending(this)) {
            Store.resumeIn(this, 1500L);
        } else {
            Store.cancelResume(this);
        }
        try {
            MediaPlayer mediaPlayer = this.mp;
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                this.mp.release();
            }
        } catch (Exception e) {
        }
        Vibrator vibrator = this.vib;
        if (vibrator != null) {
            vibrator.cancel();
        }
        PowerManager.WakeLock wakeLock = this.wl;
        if (wakeLock != null && wakeLock.isHeld()) {
            this.wl.release();
        }
        super.onDestroy();
    }
}
