package com.kira.smartalarm;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* loaded from: classes.dex */
public class HealthActivity extends Activity {
    LinearLayout box;
    TextView logv;

    @Override // android.app.Activity, android.view.ContextThemeWrapper, android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(Loc.apply(context));
    }

    TextView tv(String str, int i, int i2, boolean z) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        if (z) {
            textView.setTypeface(null, 1);
        }
        return textView;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean batteryOk(Context context) {
        try {
            return ((PowerManager) context.getSystemService("power")).isIgnoringBatteryOptimizations(context.getPackageName());
        } catch (Exception e) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean notifOk(Context context) {
        try {
            if (!((NotificationManager) context.getSystemService("notification")).areNotificationsEnabled()) {
                return false;
            }
            if (Build.VERSION.SDK_INT < 33) {
                return true;
            }
            return context.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == 0;
        } catch (Exception e) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean channelOk(Context context) {
        if (Build.VERSION.SDK_INT < 26) {
            return true;
        }
        try {
            NotificationChannel notificationChannel = ((NotificationManager) context.getSystemService("notification")).getNotificationChannel("ring2");
            if (notificationChannel != null) {
                return notificationChannel.getImportance() >= 4;
            }
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    static Integer aliveState(Context context) {
        if (!Store.anyOn(context)) {
            return -1;
        }
        long j = Store.p(context).getLong("beat", 0L);
        if (j == 0) {
            return -1;
        }
        return Integer.valueOf(System.currentTimeMillis() - j < 90000 ? 1 : 0);
    }

    String t(String str, String str2) {
        return "ar".equals(Loc.current(this)) ? str : str2;
    }

    String hm(long j) {
        return new SimpleDateFormat("HH:mm", Locale.US).format(new Date(j));
    }

    void diag() {
        String str;
        String str2;
        String str3;
        String str4;
        String str5;
        String str6;
        SharedPreferences p = Store.p(this);
        StringBuilder sb = new StringBuilder();
        long currentTimeMillis = System.currentTimeMillis();
        long j = p.getLong("beat", 0L);
        if (KeepAliveService.running && j > 0 && currentTimeMillis - j < 90000) {
            str = "✅ الخدمة اللي بتحافظ على المنبه شغالة";
            str2 = "✅ The keep-alive service is running";
        } else if (Store.anyOn(this)) {
            str = "⚠️ الخدمة واقفة. افتح التطبيق مرة تانية";
            str2 = "⚠️ The service is stopped. Open the app again";
        } else {
            str = "ℹ️ مفيش منبه شغال دلوقتي";
            str2 = "ℹ️ No alarm is on right now";
        }
        sb.append(t(str, str2)).append("\n\n");
        if (Store.anyOn(this)) {
            long j6 = p.getLong("master_at", 0L);
            boolean z4 = p.getBoolean("master_ok", false);
            long j7 = p.getLong("master_due", 0L);
            if (j6 == 0) {
                sb.append(t("❓ التطبيق لسه ماسجّلش منبهه في النظام من النسخة دي.", "❓ The app has not registered its own alarm in the system yet in this version.")).append("\n\n");
            } else if (z4) {
                sb.append(t("✅ التطبيق سجّل منبهه في النظام الساعة " + hm(j7) + " (آخر مرة " + hm(j6) + ").", "✅ The app registered its alarm in the system for " + hm(j7) + " (last time " + hm(j6) + ").")).append("\n\n");
            } else {
                sb.append(t("⚠️ آخر محاولة من التطبيق إنه يسجّل منبهه في النظام فشلت. دوس «إصلاح» تحت.", "⚠️ The app's last attempt to register its alarm in the system failed. Tap Fix below.")).append("\n\n");
            }
            JSONObject next = SysClock.nextOn(this);
            long due = next == null ? 0L : next.optLong("next");
            int st = next == null ? -1 : SysClock.copyState(this, due);
            if (st == SysClock.C_VERIFIED) {
                sb.append(t("✅ ساعة الموبايل نفسها فيها المنبه الساعة " + hm(due) + " — ده اللي هيرن حتى لو النظام قتل التطبيق.", "✅ The phone clock itself holds the " + hm(due) + " alarm - that is the one that rings even if the system kills the app.")).append("\n\n");
            } else if (st == SysClock.C_HIDDEN) {
                sb.append(t("❓ مش بنقدر نتأكد دلوقتي: فيه منبه تاني أقرب من منبهك في قراءة الساعة. لو مش متأكد، دوس «إصلاح» تحت.", "❓ Cannot tell right now: another alarm is nearer than yours in the clock reading. If unsure, tap Fix below.")).append("\n\n");
            } else if (st == SysClock.C_NONE) {
                sb.append(t("🔴 ساعة الموبايل مفيهاش المنبه ده. دي النسخة اللي بتفضل ترن لو النظام قتل التطبيق — دوس «إصلاح» تحت.", "🔴 The phone clock does not hold this alarm. That copy is what still rings if the system kills the app - tap Fix below.")).append("\n\n");
            } else if (st == SysClock.C_OURS) {
                sb.append(t("⚠️ اللي في النظام منبه التطبيق بس، مش نسخة ساعة الموبايل. دوس «إصلاح» تحت.", "⚠️ What the system shows is the app's own alarm, not a phone-clock copy. Tap Fix below.")).append("\n\n");
            } else {
                sb.append(t("❓ مش معروف إذا كانت ساعة الموبايل فيها المنبه.", "❓ It is unknown whether the phone clock holds the alarm.")).append("\n\n");
            }
        }
        if (notifOk(this) && channelOk(this)) {
            str3 = "✅ الإشعارات شغالة";
            str4 = "✅ Notifications are on";
        } else {
            str3 = "⚠️ الإشعارات أو قناة الرنين متقفلة";
            str4 = "⚠️ Notifications or the ring channel are blocked";
        }
        sb.append(t(str3, str4)).append("\n\n");
        long j2 = p.getLong("miss_due", 0L);
        if (j2 <= 0) {
            sb.append(t("✅ مفيش منبه فات من غير رنين", "✅ No alarm passed without ringing"));
        } else {
            long j3 = p.getLong("miss_beat", 0L);
            int i = p.getInt("miss_reg", -1);
            sb.append(t("🔴 منبه الساعة " + hm(j2) + " فات ومرنش.\n", "🔴 The " + hm(j2) + " alarm passed without ringing.\n"));
            if (j3 == 0) {
                sb.append(t("مفيش نبضات متسجلة قبله (التطبيق كان وقتها نسخة قديمة أو الخدمة مكانتش شغالة).", "No heartbeat was recorded before it (old version or the service was not running)."));
            } else if (j3 >= j2 - 90000) {
                sb.append(t("التطبيق كان شغال وقت الموعد، بس النظام ماشغّلش المنبه.", "The app was alive at the alarm time but the system did not deliver the alarm."));
            } else {
                long j4 = (j2 - j3) / 60000;
                sb.append(t("التطبيق وقف خالص الساعة " + hm(j3) + "، قبل الموعد بـ " + j4 + " دقيقة. النظام قتل التطبيق، والمنبه اللي جوه التطبيق بيموت معاه؛ اللي بيفضل هو نسخة ساعة الموبايل.", "The app stopped at " + hm(j3) + ", " + j4 + " min before the alarm. The system killed the app, and an alarm that lives inside the app dies with it; the phone clock copy is what survives."));
            }
            sb.append(t("\nكان متسجل وقتها؟ ", "\nWas it registered? ")).append(i == 1 ? t("أيوه", "yes") : i == 0 ? t("لأ", "no") : t("غير معروف", "unknown"));
            sb.append(t("\nالإشعارات كانت شغالة؟ ", "\nWere notifications on? ")).append(p.getBoolean("miss_notif", true) ? t("أيوه", "yes") : t("لأ", "no"));
        }
        long j5 = p.getLong("fire_at", 0L);
        if (j5 > 0) {
            sb.append(t("\n\nآخر منبه وصل للتطبيق فعلًا: ", "\n\nLast alarm that reached the app: ")).append(new SimpleDateFormat("MM-dd HH:mm", Locale.US).format(new Date(j5)));
        }
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(28, 24, 28, 24);
        linearLayout.setBackgroundColor(Color.parseColor("#FFF8E1"));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(0, 0, 0, 24);
        linearLayout.setLayoutParams(layoutParams);
        linearLayout.addView(tv(t("ᾧa تشخيص المنبه", "ᾧa Alarm diagnosis"), 18, -16777216, true));
        TextView tv = tv(sb.toString(), 15, -12303292, false);
        tv.setPadding(0, 10, 0, 0);
        linearLayout.addView(tv);
        this.box.addView(linearLayout);
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutDirection(3);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(36, 40, 36, 40);
        scrollView.addView(linearLayout);
        linearLayout.addView(tv(getString(R.string.health_title), 24, -16777216, true));
        TextView tv = tv(getString(R.string.health_sub), 14, -12303292, false);
        tv.setPadding(0, 8, 0, 20);
        linearLayout.addView(tv);
        LinearLayout linearLayout2 = new LinearLayout(this);
        this.box = linearLayout2;
        linearLayout2.setOrientation(1);
        linearLayout.addView(this.box);
        TextView tv2 = tv(getString(R.string.log_title), 18, -16777216, true);
        tv2.setPadding(0, 24, 0, 8);
        linearLayout.addView(tv2);
        TextView tv3 = tv("", 13, -12303292, false);
        this.logv = tv3;
        linearLayout.addView(tv3);
        setContentView(scrollView);
    }

    void row(String str, Integer num, String str2, final Runnable runnable) {
        String str3;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(28, 24, 28, 24);
        linearLayout.setBackgroundColor(Color.parseColor("#F1F3F5"));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(0, 0, 0, 20);
        linearLayout.setLayoutParams(layoutParams);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        linearLayout2.addView(tv(str, 16, -16777216, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (num == null) {
            str3 = "—";
        } else {
            str3 = num.intValue() == 1 ? "✅" : num.intValue() == 0 ? "⚠️" : "❓";
        }
        linearLayout2.addView(tv(str3, 20, -16777216, true));
        linearLayout.addView(linearLayout2);
        TextView tv = tv(str2, 13, -12303292, false);
        tv.setPadding(0, 8, 0, 10);
        linearLayout.addView(tv);
        if (runnable != null) {
            Button button = new Button(this);
            button.setText(R.string.h_fix);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.HealthActivity.1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    runnable.run();
                }
            });
            linearLayout.addView(button);
        }
        this.box.addView(linearLayout);
    }

    void open(Intent intent) {
        try {
            startActivity(intent);
        } catch (Exception e) {
            try {
                startActivity(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName())));
            } catch (Exception e2) {
            }
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        this.box.removeAllViews();
        diag();
        JSONObject nextAlarm = SysClock.nextOn(this);
        if (nextAlarm != null) {
            final JSONObject fixMe = nextAlarm;
            final long due = nextAlarm.optLong("next");
            final int st = SysClock.copyState(this, due);
            int mark = st == SysClock.C_VERIFIED ? 1 : st == SysClock.C_HIDDEN || st == SysClock.C_UNKNOWN ? 2 : 0;
            row(t("منبه ساعة الموبايل", "Phone clock alarm"), Integer.valueOf(mark), st == SysClock.C_VERIFIED ? t("ساعة الموبايل فيها المنبه الساعة " + hm(due) + ". ده اللي بيرن لو النظام قتل التطبيق.", "The phone clock holds the " + hm(due) + " alarm. This is what rings if the system kills the app.") : t("اضغط «إصلاح» وهنسجّله في ساعة الموبايل تاني ونتأكد.", "Tap Fix and we register it in the phone clock again and check."), new Runnable() { // from class: com.kira.smartalarm.HealthActivity.9
                @Override // java.lang.Runnable
                public final void run() {
                    SysClock.ensureCopy(HealthActivity.this, true);
                    recreate();
                }
            });
        }
        row(getString(R.string.h_battery), Integer.valueOf(batteryOk(this) ? 1 : 0), getString(R.string.h_battery_w), new Runnable() { // from class: com.kira.smartalarm.HealthActivity.2
            @Override // java.lang.Runnable
            public final void run() {
                HealthActivity.this.m8lambda$onResume$1$comkirasmartalarmHealthActivity();
            }
        });
        row(getString(R.string.h_oem), null, oemSteps(), new Runnable() { // from class: com.kira.smartalarm.HealthActivity.3
            @Override // java.lang.Runnable
            public final void run() {
                HealthActivity.this.m9lambda$onResume$2$comkirasmartalarmHealthActivity();
            }
        });
        row(getString(R.string.h_notif), Integer.valueOf(notifOk(this) ? 1 : 0), getString(R.string.h_notif_w), new Runnable() { // from class: com.kira.smartalarm.HealthActivity.4
            @Override // java.lang.Runnable
            public final void run() {
                HealthActivity.this.m10lambda$onResume$3$comkirasmartalarmHealthActivity();
            }
        });
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
            NotificationChannel notificationChannel = new NotificationChannel("ring2", getString(R.string.notif_channel), 4);
            notificationChannel.setSound(null, null);
            notificationChannel.enableVibration(false);
            notificationChannel.setLockscreenVisibility(1);
            notificationManager.createNotificationChannel(notificationChannel);
        }
        row(getString(R.string.h_channel), Integer.valueOf(channelOk(this) ? 1 : 0), getString(R.string.h_channel_w), new Runnable() { // from class: com.kira.smartalarm.HealthActivity.5
            @Override // java.lang.Runnable
            public final void run() {
                HealthActivity.this.m11lambda$onResume$4$comkirasmartalarmHealthActivity();
            }
        });
        row(getString(R.string.h_exact), Integer.valueOf(Store.exactOk(this) ? 1 : 0), getString(R.string.h_exact_w), Build.VERSION.SDK_INT < 31 ? null : new Runnable() { // from class: com.kira.smartalarm.HealthActivity.6
            @Override // java.lang.Runnable
            public final void run() {
                HealthActivity.this.m12lambda$onResume$5$comkirasmartalarmHealthActivity();
            }
        });
        Integer aliveState = aliveState(this);
        String string = getString(R.string.h_alive);
        if (aliveState == null || aliveState.intValue() < 0) {
            aliveState = null;
        }
        row(string, aliveState, t("بتتقاس بنبضة كل ٣٠ ثانية من الخدمة. لو ⚠️ يبقى النظام قفل التطبيق.", "Measured by a heartbeat every 30 seconds from the service. If ⚠️ the system closed the app."), null);
        this.logv.setText(Store.logText(this));
    }

    void m8lambda$onResume$1$comkirasmartalarmHealthActivity() {
        try {
            startActivity(new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS", Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            try {
                startActivity(new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"));
            } catch (Exception e2) {
            }
        }
    }

    void m9lambda$onResume$2$comkirasmartalarmHealthActivity() {
        open(oemIntent());
    }

    void m10lambda$onResume$3$comkirasmartalarmHealthActivity() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
            return;
        }
        try {
            startActivity(new Intent("android.settings.APP_NOTIFICATION_SETTINGS").putExtra("android.provider.extra.APP_PACKAGE", getPackageName()));
        } catch (Exception e) {
            open(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName())));
        }
    }

    void m11lambda$onResume$4$comkirasmartalarmHealthActivity() {
        if (Build.VERSION.SDK_INT >= 26) {
            try {
                startActivity(new Intent("android.settings.CHANNEL_NOTIFICATION_SETTINGS").putExtra("android.provider.extra.APP_PACKAGE", getPackageName()).putExtra("android.provider.extra.CHANNEL_ID", "ring2"));
                return;
            } catch (Exception e) {
            }
        }
        open(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName())));
    }

    void m12lambda$onResume$5$comkirasmartalarmHealthActivity() {
        try {
            startActivity(new Intent("android.settings.REQUEST_SCHEDULE_EXACT_ALARM", Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            open(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName())));
        }
    }

    String oemSteps() {
        String lowerCase = (Build.MANUFACTURER == null ? "" : Build.MANUFACTURER).toLowerCase();
        if (lowerCase.contains("infinix") || lowerCase.contains("tecno") || lowerCase.contains("itel")) {
            return getString(R.string.oem_infinix);
        }
        if (lowerCase.contains("xiaomi") || lowerCase.contains("redmi") || lowerCase.contains("poco")) {
            return getString(R.string.oem_xiaomi);
        }
        if (lowerCase.contains("oppo") || lowerCase.contains("realme") || lowerCase.contains("oneplus")) {
            return getString(R.string.oem_oppo);
        }
        if (lowerCase.contains("vivo")) {
            return getString(R.string.oem_vivo);
        }
        if (lowerCase.contains("samsung")) {
            return getString(R.string.oem_samsung);
        }
        if (lowerCase.contains("huawei") || lowerCase.contains("honor")) {
            return getString(R.string.oem_huawei);
        }
        return getString(R.string.oem_generic);
    }

    Intent oemIntent() {
        return oemIntentFor(this);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static Intent oemIntentFor(Context context) {
        String[][] strArr;
        String lowerCase = (Build.MANUFACTURER == null ? "" : Build.MANUFACTURER).toLowerCase();
        if (lowerCase.contains("infinix") || lowerCase.contains("tecno") || lowerCase.contains("itel")) {
            strArr = new String[][]{new String[]{"com.transsion.phonemaster", "com.transsion.phonemaster.MainActivity"}, new String[]{"com.transsion.phonemanager", "com.transsion.phonemanager.MainActivity"}};
        } else if (lowerCase.contains("xiaomi") || lowerCase.contains("redmi") || lowerCase.contains("poco")) {
            strArr = new String[][]{new String[]{"com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"}};
        } else if (lowerCase.contains("oppo") || lowerCase.contains("realme") || lowerCase.contains("oneplus")) {
            strArr = new String[][]{new String[]{"com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"}, new String[]{"com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity"}, new String[]{"com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity"}};
        } else if (lowerCase.contains("vivo")) {
            strArr = new String[][]{new String[]{"com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"}, new String[]{"com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"}};
        } else if (lowerCase.contains("huawei") || lowerCase.contains("honor")) {
            strArr = new String[][]{new String[]{"com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity"}, new String[]{"com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"}};
        } else {
            strArr = new String[0][];
        }
        Intent intent = null;
        for (String[] strArr2 : strArr) {
            try {
                Intent intent2 = new Intent();
                try {
                    intent2.setComponent(new ComponentName(strArr2[0], strArr2[1]));
                    intent = intent2;
                } catch (Exception e) {
                    intent = intent2;
                }
            } catch (Exception e2) {
            }
            if (intent != null && context.getPackageManager().resolveActivity(intent, 0) != null) {
                return intent;
            }
        }
        return new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + context.getPackageName()));
    }
}
