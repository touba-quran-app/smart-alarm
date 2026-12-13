package com.kira.smartalarm;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class SysClock {
    static final int HID = -1;
    static final int NO = 0;
    static final int OK = 1;
    static final int UNK = -2;

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String label(JSONObject jSONObject) {
        String optString = jSONObject.optString("label", "");
        return "المنبه الذكي " + (jSONObject.optInt("h") < 10 ? "0" : "") + jSONObject.optInt("h") + ":" + (jSONObject.optInt("m") >= 10 ? "" : "0") + jSONObject.optInt("m") + ((optString.length() <= 0 || optString.equals("test")) ? "" : " " + optString) + (jSONObject.optInt("days") == 0 ? " (مرة واحدة)" : "");
    }

    static String clockPkg(Context context) {
        try {
            List<ResolveInfo> queryIntentActivities = context.getPackageManager().queryIntentActivities(new Intent("android.intent.action.SET_ALARM"), NO);
            if (queryIntentActivities != null && !queryIntentActivities.isEmpty()) {
                return queryIntentActivities.get(NO).activityInfo.packageName;
            }
            return null;
        } catch (Throwable th) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean set(final Context context, final JSONObject jSONObject) {
        try {
            Intent putExtra = new Intent("android.intent.action.SET_ALARM").putExtra("android.intent.extra.alarm.HOUR", jSONObject.optInt("h")).putExtra("android.intent.extra.alarm.MINUTES", jSONObject.optInt("m")).putExtra("android.intent.extra.alarm.MESSAGE", label(jSONObject)).putExtra("android.intent.extra.alarm.SKIP_UI", true).putExtra("android.intent.extra.alarm.VIBRATE", true);
            int optInt = jSONObject.optInt("days");
            if (optInt == 0) {
                long optLong = jSONObject.optLong("next");
                if (optLong <= 0) {
                    optLong = Store.nextOcc(jSONObject, System.currentTimeMillis());
                }
                remember(context, label(jSONObject), optLong);
                Store.log(context, "clock form: daily (ROM cannot express a one-off through this intent)");
            } else {
                forget(context, label(jSONObject));
            }
            if (optInt != 0) {
                ArrayList arrayList = new ArrayList();
                for (int i = NO; i < 7; i += OK) {
                    if (((OK << i) & optInt) != 0) {
                        arrayList.add(Integer.valueOf(i + OK));
                    }
                }
                putExtra.putExtra("android.intent.extra.alarm.DAYS", arrayList);
            }
            if (!(context instanceof Activity)) {
                putExtra.addFlags(268435456);
            }
            String clockPkg = clockPkg(context);
            if (clockPkg == null) {
                Store.log(context, "!! no clock app accepts SET_ALARM, system alarm NOT registered");
                Store.p(context).edit().putBoolean("sys_ok", false).commit();
                return false;
            }
            context.startActivity(putExtra);
            Store.p(context).edit().putBoolean("sys_ok", true).putString("sys_pkg", clockPkg).commit();
            Store.log(context, "system clock alarm requested (" + clockPkg + ") " + label(jSONObject));
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.kira.smartalarm.SysClock.1
                @Override // java.lang.Runnable
                public void run() {
                    int clockState = SysClock.clockState(context, jSONObject.optLong("next"));
                    SysClock.saveVerify(context, SysClock.label(jSONObject), clockState);
                    Store.log(context, "clock verify: " + (clockState == SysClock.OK ? "the clock holds it" : clockState == 0 ? "the clock does NOT hold it" : "cannot tell"));
                }
            }, 1800L);
            return true;
        } catch (Throwable th) {
            Store.log(context, "!! system clock request failed: " + th.getClass().getSimpleName() + " " + th.getMessage());
            Store.p(context).edit().putBoolean("sys_ok", false).commit();
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static int verify(Context context, long j) {
        try {
            AlarmManager.AlarmClockInfo nextAlarmClock = ((AlarmManager) context.getSystemService("alarm")).getNextAlarmClock();
            if (nextAlarmClock == null) {
                return NO;
            }
            long triggerTime = nextAlarmClock.getTriggerTime();
            if (Math.abs(triggerTime - j) <= 60000) {
                return OK;
            }
            if (triggerTime > j + 60000) {
                return NO;
            }
            return HID;
        } catch (Throwable th) {
            return UNK;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean clockHolds(Context context, long j) {
        try {
            AlarmManager.AlarmClockInfo nextAlarmClock = ((AlarmManager) context.getSystemService("alarm")).getNextAlarmClock();
            if (nextAlarmClock == null || Math.abs(nextAlarmClock.getTriggerTime() - j) > 60000) {
                return false;
            }
            PendingIntent showIntent = nextAlarmClock.getShowIntent();
            String creatorPackage = showIntent == null ? null : showIntent.getCreatorPackage();
            if (Store.p(context).getString("sys_pkg", null) == null) {
                clockPkg(context);
            }
            if (creatorPackage == null) {
                return false;
            }
            return !creatorPackage.equals(context.getPackageName());
        } catch (Throwable th) {
            return false;
        }
    }

    static final int C_NONE = 0;
    static final int C_VERIFIED = 1;
    static final int C_OURS = 2;
    static final int C_HIDDEN = 3;
    static final int C_UNKNOWN = 4;

    static String stateName(int i) {
        if (i == C_VERIFIED) {
            return "the phone clock holds it";
        }
        if (i == C_NONE) {
            return "the phone clock does NOT hold it";
        }
        if (i == C_OURS) {
            return "only the app's own system entry is there";
        }
        if (i == C_HIDDEN) {
            return "a nearer alarm hides the reading";
        }
        return "unknown";
    }

    /* Reads the truth about the phone clock itself: is there an alarm at exactly
       this time, and does it belong to the clock app rather than to us? */
    static int copyState(Context context, long j) {
        try {
            if (j <= 0) {
                return C_UNKNOWN;
            }
            AlarmManager.AlarmClockInfo nextAlarmClock = ((AlarmManager) context.getSystemService("alarm")).getNextAlarmClock();
            if (nextAlarmClock == null) {
                return C_NONE;
            }
            long triggerTime = nextAlarmClock.getTriggerTime();
            PendingIntent showIntent = nextAlarmClock.getShowIntent();
            String creatorPackage = showIntent == null ? null : showIntent.getCreatorPackage();
            if (Math.abs(triggerTime - j) <= 60000) {
                String clockPkg = clockPkg(context);
                if (clockPkg != null && clockPkg.equals(creatorPackage)) {
                    return C_VERIFIED;
                }
                if (context.getPackageName().equals(creatorPackage)) {
                    return C_OURS;
                }
                return C_UNKNOWN;
            }
            if (triggerTime < j - 60000) {
                return C_HIDDEN;
            }
            return C_NONE;
        } catch (Throwable th) {
            return C_UNKNOWN;
        }
    }

    /* Makes sure the phone clock itself holds the next alarm, and says what it found.
       Repairs only when the copy is provably missing, and backs off after repeated
       failures so it can never sit there popping the clock app at him. */
    static int ensureCopy(Context context, boolean force) {
        try {
            JSONObject nextOn = nextOn(context);
            if (nextOn == null) {
                return C_UNKNOWN;
            }
            long optLong = nextOn.optLong("next");
            if (optLong <= 0) {
                optLong = Store.nextOcc(nextOn, System.currentTimeMillis());
            }
            int copyState = copyState(context, optLong);
            long currentTimeMillis = System.currentTimeMillis();
            Store.p(context).edit().putInt("copy_state", copyState).putLong("copy_due", optLong).putLong("copy_check_at", currentTimeMillis).commit();
            if (copyState == C_VERIFIED) {
                Store.p(context).edit().putBoolean("copy_ok", true).putLong("copy_ok_at", currentTimeMillis).putInt("copy_fails", 0).putLong("copy_try_at", 0L).commit();
                return copyState;
            }
            long j = Store.p(context).getLong("copy_try_at", 0L);
            int i = Store.p(context).getInt("copy_fails", 0);
            if (j > 0 && currentTimeMillis - j > 3000L) {
                i = Math.min(i + 1, 10);
                Store.p(context).edit().putInt("copy_fails", i).putLong("copy_try_at", 0L).commit();
            }
            if (copyState == C_HIDDEN || copyState == C_UNKNOWN) {
                return copyState;
            }
            if (!(context instanceof Activity) && !canTouchClock(context)) {
                return copyState;
            }
            long j2 = i >= 3 ? 21600000L : 900000L;
            long j3 = Store.p(context).getLong("copy_try_at", 0L);
            if (j3 == 0 && currentTimeMillis - Store.p(context).getLong("copy_last_try", 0L) < j2 && !force) {
                return copyState;
            }
            if (j3 > 0 && !force) {
                return copyState;
            }
            Store.p(context).edit().putLong("copy_try_at", currentTimeMillis).putLong("copy_last_try", currentTimeMillis).commit();
            boolean fix = fix(context, nextOn);
            Store.p(context).edit().putBoolean("copy_ok", false).putLong("copy_fail_at", currentTimeMillis).commit();
            Store.log(context, "clock copy: " + stateName(copyState) + " -> repair " + (fix ? "asked the clock" : "failed (no clock app took it)"));
            if (!fix) {
                notifyFix(context, nextOn);
            }
            return copyState;
        } catch (Throwable th) {
            return C_UNKNOWN;
        }
    }

    static int clockState(Context context, long j) {
        int verify = verify(context, j);
        return (verify != OK || clockHolds(context, j)) ? verify : HID;
    }

    static boolean dismissSupported(Context context) {
        try {
            return !context.getPackageManager().queryIntentActivities(new Intent("android.intent.action.DISMISS_ALARM"), NO).isEmpty();
        } catch (Throwable th) {
            return false;
        }
    }

    static void rawDismiss(Context context, String str) {
        try {
            Intent putExtra = new Intent("android.intent.action.DISMISS_ALARM").putExtra("android.intent.extra.alarm.SEARCH_MODE", "android.label").putExtra("android.intent.extra.alarm.MESSAGE", str).putExtra("android.intent.extra.alarm.SKIP_UI", true);
            if (!(context instanceof Activity)) {
                putExtra.addFlags(268435456);
            }
            if (context.getPackageManager().queryIntentActivities(putExtra, NO).isEmpty()) {
                return;
            }
            context.startActivity(putExtra);
            Store.log(context, "clock: dropped the old copy of " + str + " before adding it again");
        } catch (Throwable th) {
            Store.log(context, "clock: could not drop the old copy: " + th.getMessage());
        }
    }

    static void dropStale(Context context) {
        try {
            HashSet hashSet = new HashSet();
            JSONArray list = Store.list(context);
            int i = NO;
            for (int i2 = NO; i2 < list.length(); i2 += OK) {
                JSONObject optJSONObject = list.optJSONObject(i2);
                if (optJSONObject != null) {
                    hashSet.add(label(optJSONObject));
                }
            }
            Iterator<String> keys = new JSONObject(Store.p(context).getString("sys_ver", "{}")).keys();
            while (keys.hasNext() && i < 3) {
                String next = keys.next();
                if (!hashSet.contains(next) && next.startsWith("المنبه الذكي ")) {
                    rawDismiss(context, next);
                    i += OK;
                }
            }
            if (i > 0) {
                Store.log(context, "clock: dropped " + i + " old copy(ies) of this alarm");
            }
        } catch (Throwable th) {
        }
    }

    /* The clock app can only be driven from the foreground (Android blocks background
       activity starts), so a repair from a service is refused instead of silently
       removing the clock copy and failing to put it back. */
    static boolean canTouchClock(Context context) {
        return (context instanceof Activity) || Store.p(context).getBoolean("fix_from_user", false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean fix(Context context, JSONObject jSONObject) {
        String label = label(jSONObject);
        if (!canTouchClock(context)) {
            Store.log(context, "clock fix skipped: the app is not in the foreground");
            return false;
        }
        Store.scheduleMaster(context);
        Store.p(context).edit().putLong("clk_fix_at", System.currentTimeMillis()).putString("clk_fix_lb", label).commit();
        if (!dismissSupported(context)) {
            openManual(context, jSONObject);
            Store.log(context, "clock cannot drop by label -> opened its own set-alarm screen for " + label);
            return true;
        }
        boolean z = set(context, jSONObject);
        if (z) {
            dropStale(context);
        }
        Store.log(context, "clock fix: " + (z ? "asked the clock for " : "no clock app took ") + label);
        return z;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void watch(Context context) {
        JSONObject nextOn = nextOn(context);
        if (nextOn == null) {
            return;
        }
        long optLong = nextOn.optLong("next");
        if (optLong <= 0) {
            optLong = Store.nextOcc(nextOn, System.currentTimeMillis());
        }
        int clockState = clockState(context, optLong);
        saveVerify(context, label(nextOn), clockState);
        long j = Store.p(context).getLong("clk_fix_at", 0L);
        long currentTimeMillis = System.currentTimeMillis();
        boolean z = true;
        try {
            z = !((PowerManager) context.getSystemService("power")).isInteractive();
        } catch (Throwable th) {
        }
        if (clockState != 0 || !z || currentTimeMillis - j < 1800000) {
            return;
        }
        Store.log(context, "clock copy was missing or off (repair left to the app's own screen)");
        Store.p(context).edit().putBoolean("copy_ok", false).commit();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void refreshOnOpen(Context context) {
        try {
            JSONObject nextOn = nextOn(context);
            if (nextOn == null) {
                return;
            }
            long optLong = nextOn.optLong("next");
            if (optLong <= 0) {
                optLong = Store.nextOcc(nextOn, System.currentTimeMillis());
            }
            int clockState = clockState(context, optLong);
            saveVerify(context, label(nextOn), clockState);
            long j = Store.p(context).getLong("clk_fix_at", 0L);
            if (clockState != OK && System.currentTimeMillis() - j > 43200000) {
                fix(context, nextOn);
                Store.log(context, "app opened -> clock copy refreshed (state was " + (clockState == 0 ? "off" : "not readable") + ")");
            }
        } catch (Throwable th) {
        }
    }

    static void notifyFix(Context context, JSONObject jSONObject) {
        try {
            NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
            if (Build.VERSION.SDK_INT >= 26) {
                NotificationChannel notificationChannel = new NotificationChannel("clockfix", "منبه ساعة الموبايل", 4);
                notificationChannel.setShowBadge(true);
                notificationManager.createNotificationChannel(notificationChannel);
            }
            PendingIntent broadcast = PendingIntent.getBroadcast(context, 77, new Intent(context, (Class<?>) AlarmReceiver.class).setAction("CLOCKFIX"), 201326592);
            Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(context, "clockfix") : new Notification.Builder(context);
            builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("منبهك مقفول في ساعة الموبايل").setContentText("منبه " + label(jSONObject) + " — دوس «شغّله» وهو هيتسجل تاني").setAutoCancel(true).setContentIntent(broadcast).addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_edit, "شغّله", broadcast).build());
            notificationManager.notify(78, builder.build());
            Store.log(context, "notified: clock copy is off");
        } catch (Throwable th) {
            Store.log(context, "!! clock notification failed: " + th.getMessage());
        }
    }

    static void saveVerify(Context context, String str, int i) {
        try {
            JSONObject jSONObject = new JSONObject(Store.p(context).getString("sys_ver", "{}"));
            jSONObject.put(str, i);
            Store.p(context).edit().putString("sys_ver", jSONObject.toString()).commit();
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static int getVerify(Context context, String str) {
        try {
            return new JSONObject(Store.p(context).getString("sys_ver", "{}")).optInt(str, UNK);
        } catch (Throwable th) {
            return UNK;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void checkNow(Context context, JSONObject jSONObject) {
        long optLong = jSONObject.optLong("next");
        if (optLong <= 0) {
            return;
        }
        saveVerify(context, label(jSONObject), clockState(context, optLong));
    }

    static void openManual(Context context, JSONObject jSONObject) {
        try {
            Intent putExtra = new Intent("android.intent.action.SET_ALARM").putExtra("android.intent.extra.alarm.HOUR", jSONObject.optInt("h")).putExtra("android.intent.extra.alarm.MINUTES", jSONObject.optInt("m")).putExtra("android.intent.extra.alarm.SKIP_UI", false).putExtra("android.intent.extra.alarm.MESSAGE", label(jSONObject));
            if (!(context instanceof Activity)) {
                putExtra.addFlags(268435456);
            }
            context.startActivity(putExtra);
            Store.log(context, "opened the clock's own set-alarm screen");
        } catch (Throwable th) {
            Store.log(context, "!! could not open the clock screen: " + th.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static JSONObject nextOn(Context context) {
        try {
            JSONArray list = Store.list(context);
            JSONObject jSONObject = null;
            long j = 0;
            for (int i = NO; i < list.length(); i += OK) {
                JSONObject optJSONObject = list.optJSONObject(i);
                if (optJSONObject != null && optJSONObject.optBoolean("on")) {
                    long optLong = optJSONObject.optLong("next");
                    if (optLong > 0 && (j == 0 || optLong < j)) {
                        jSONObject = optJSONObject;
                        j = optLong;
                    }
                }
            }
            return jSONObject;
        } catch (Throwable th) {
            return null;
        }
    }

    static void remember(Context context, String str, long j) {
        try {
            JSONArray jSONArray = new JSONArray(Store.p(context).getString("sys_once", "[]"));
            JSONArray jSONArray2 = new JSONArray();
            for (int i = NO; i < jSONArray.length(); i += OK) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                if (!str.equals(jSONObject.optString("l"))) {
                    jSONArray2.put(jSONObject);
                }
            }
            jSONArray2.put(new JSONObject().put("l", str).put("due", j));
            Store.p(context).edit().putString("sys_once", jSONArray2.toString()).commit();
        } catch (Throwable th) {
        }
    }

    static void forget(Context context, String str) {
        try {
            JSONArray jSONArray = new JSONArray(Store.p(context).getString("sys_once", "[]"));
            JSONArray jSONArray2 = new JSONArray();
            for (int i = NO; i < jSONArray.length(); i += OK) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                if (!str.equals(jSONObject.optString("l"))) {
                    jSONArray2.put(jSONObject);
                }
            }
            Store.p(context).edit().putString("sys_once", jSONArray2.toString()).commit();
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean cleanup(Context context) {
        try {
            if (!Store.p(context).getBoolean("sys_ok", false)) {
                return false;
            }
            JSONArray jSONArray = new JSONArray(Store.p(context).getString("sys_once", "[]"));
            long currentTimeMillis = System.currentTimeMillis();
            for (int i = NO; i < jSONArray.length(); i += OK) {
                JSONObject jSONObject = jSONArray.getJSONObject(i);
                if (jSONObject.optLong("due") + 180000 < currentTimeMillis) {
                    String optString = jSONObject.optString("l");
                    JSONArray list = Store.list(context);
                    int i2 = NO;
                    int i3 = i2;
                    while (i2 < list.length()) {
                        JSONObject optJSONObject = list.optJSONObject(i2);
                        if (optJSONObject != null && optJSONObject.optBoolean("on") && optJSONObject.optInt("days") == 0 && optString.equals(label(optJSONObject)) && optJSONObject.optLong("next") > currentTimeMillis) {
                            i3 = OK;
                        }
                        i2 += OK;
                    }
                    forget(context, optString);
                    if (i3 == 0 && optString.endsWith("(مرة واحدة)")) {
                        Intent putExtra = new Intent("android.intent.action.DISMISS_ALARM").putExtra("android.intent.extra.alarm.SEARCH_MODE", "android.label").putExtra("android.intent.extra.alarm.MESSAGE", optString).putExtra("android.intent.extra.alarm.SKIP_UI", true);
                        if (!(context instanceof Activity)) {
                            putExtra.addFlags(268435456);
                        }
                        if (context.getPackageManager().queryIntentActivities(putExtra, NO).isEmpty()) {
                            return false;
                        }
                        context.startActivity(putExtra);
                        Store.log(context, "cleanup: asked the clock to remove passed one-off alarm " + optString);
                        return true;
                    }
                    return false;
                }
            }
            return false;
        } catch (Throwable th) {
            Store.log(context, "cleanup failed: " + th.getMessage());
            return false;
        }
    }

    static void dismiss(Context context, JSONObject jSONObject) {
        try {
            if (Store.p(context).getBoolean("sys_ok", false)) {
                forget(context, label(jSONObject));
                Intent putExtra = new Intent("android.intent.action.DISMISS_ALARM").putExtra("android.intent.extra.alarm.SEARCH_MODE", "android.label").putExtra("android.intent.extra.alarm.MESSAGE", label(jSONObject)).putExtra("android.intent.extra.alarm.SKIP_UI", true);
                if (!(context instanceof Activity)) {
                    putExtra.addFlags(268435456);
                }
                if (context.getPackageManager().queryIntentActivities(putExtra, NO).isEmpty()) {
                    return;
                }
                context.startActivity(putExtra);
                Store.log(context, "system clock alarm removal requested");
            }
        } catch (Throwable th) {
            Store.log(context, "removal request failed: " + th.getMessage());
        }
    }
}
