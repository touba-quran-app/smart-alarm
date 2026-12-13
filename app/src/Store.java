package com.kira.smartalarm;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.SystemClock;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class Store {
    static final int CHECK = 6;
    static int F = 201326592;
    static final int FIRE = 1;
    static final int RESUME = 4;
    static final int SHOW = 2;
    static final int TEST = 5;

    /* JADX INFO: Access modifiers changed from: package-private */
    public static SharedPreferences p(Context context) {
        return context.createDeviceProtectedStorageContext().getSharedPreferences("alarm", 0);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean pending(Context context) {
        return p(context).getBoolean("pending", false);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void setPending(Context context, boolean z) {
        p(context).edit().putBoolean("pending", z).commit();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static AlarmManager am(Context context) {
        return (AlarmManager) context.getSystemService("alarm");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static synchronized void log(Context context, String str) {
        synchronized (Store.class) {
            synchronized (Store.class) {
                try {
                    SharedPreferences p = p(context);
                    String str2 = p.getString("runlog", "") + new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date()) + "  " + str + "\n";
                    String[] split = str2.split("\\n");
                    if (split.length > 80) {
                        StringBuilder sb = new StringBuilder();
                        for (int length = split.length - 80; length < split.length; length += FIRE) {
                            sb.append(split[length]).append("\n");
                        }
                        str2 = sb.toString();
                    }
                    p.edit().putString("runlog", str2).commit();
                } catch (Exception e) {
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String logText(Context context) {
        return p(context).getString("runlog", "");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean exactOk(Context context) {
        try {
            if (Build.VERSION.SDK_INT < 31) {
                return true;
            }
            return am(context).canScheduleExactAlarms();
        } catch (Exception e) {
            return true;
        }
    }

    static boolean exactSet(Context context, long j, PendingIntent pendingIntent) {
        AlarmManager am = am(context);
        String str = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date(j));
        try {
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(j, show(context)), pendingIntent);
            log(context, "setAlarmClock OK: " + str);
            return true;
        } catch (Throwable th) {
            log(context, "!! setAlarmClock failed: " + th.getClass().getSimpleName() + " " + th.getMessage());
        }
        try {
            am.setExactAndAllowWhileIdle(0, j, pendingIntent);
            log(context, "fallback setExactAndAllowWhileIdle OK");
            return true;
        } catch (Throwable th2) {
            log(context, "!! setExactAndAllowWhileIdle failed: " + th2.getMessage());
        }
        try {
            am.setAndAllowWhileIdle(0, j, pendingIntent);
            log(context, "fallback setAndAllowWhileIdle OK (inexact)");
        } catch (Throwable th3) {
            log(context, "!! all scheduling failed: " + th3.getMessage());
        }
        return false;
    }

    static PendingIntent bc(Context context, int i, String str) {
        Intent intent = new Intent(context, (Class<?>) AlarmReceiver.class);
        if (str != null) {
            intent.setAction(str);
        }
        return PendingIntent.getBroadcast(context, i, intent, F);
    }

    static PendingIntent show(Context context) {
        return PendingIntent.getActivity(context, SHOW, new Intent(context, (Class<?>) MainActivity.class), F);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void resumeIn(Context context, long j) {
        exactSet(context, System.currentTimeMillis() + j, bc(context, RESUME, "RESUME"));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void cancelResume(Context context) {
        am(context).cancel(bc(context, RESUME, "RESUME"));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void testIn(Context context, long j) {
        exactSet(context, System.currentTimeMillis() + j, bc(context, TEST, "TEST"));
        log(context, "test alarm armed in " + (j / 1000) + "s");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void armCheck(Context context) {
        long currentTimeMillis = System.currentTimeMillis() + 21600000;
        AlarmManager am = am(context);
        p(context).edit().putLong("check_armed_at", System.currentTimeMillis()).commit();
        try {
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                am.setAndAllowWhileIdle(0, currentTimeMillis, bc(context, CHECK, "CHECK"));
            }
            am.setExactAndAllowWhileIdle(0, currentTimeMillis, bc(context, CHECK, "CHECK"));
        } catch (Exception e) {
            try {
                am.setAndAllowWhileIdle(0, currentTimeMillis, bc(context, CHECK, "CHECK"));
            } catch (Exception e2) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean anyOn(Context context) {
        JSONArray list = list(context);
        for (int i = 0; i < list.length(); i += FIRE) {
            JSONObject optJSONObject = list.optJSONObject(i);
            if (optJSONObject != null && optJSONObject.optBoolean("on")) {
                return true;
            }
        }
        return false;
    }

    static long nextDue(Context context) {
        JSONArray list = list(context);
        long currentTimeMillis = System.currentTimeMillis();
        long j = 0;
        for (int i = 0; i < list.length(); i += FIRE) {
            JSONObject optJSONObject = list.optJSONObject(i);
            if (optJSONObject != null && optJSONObject.optBoolean("on")) {
                long optLong = optJSONObject.optLong("next");
                if (optLong > currentTimeMillis - 1000 && (j == 0 || optLong < j)) {
                    j = optLong;
                }
            }
        }
        return j;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static int regState(Context context) {
        long nextDue = nextDue(context);
        return nextDue == 0 ? FIRE : SysClock.verify(context, nextDue);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void detectMiss(Context context) {
        try {
            if (pending(context)) {
                return;
            }
            JSONArray list = list(context);
            long currentTimeMillis = System.currentTimeMillis();
            SharedPreferences p = p(context);
            for (int i = 0; i < list.length(); i += FIRE) {
                JSONObject optJSONObject = list.optJSONObject(i);
                if (optJSONObject != null && optJSONObject.optBoolean("on")) {
                    long optLong = optJSONObject.optLong("next");
                    long j = 0;
                    if (optLong > 0 && optLong < currentTimeMillis - 60000) {
                        if (p.getLong("miss_due", 0L) == optLong) {
                            return;
                        }
                        long[] beats = beats(context);
                        int length = beats.length;
                        boolean z = false;
                        for (int i2 = 0; i2 < length; i2 += FIRE) {
                            long j2 = beats[i2];
                            if (j2 >= optLong - 60000 && j2 <= optLong + 90000) {
                                z = true;
                            }
                            if (j2 < optLong && j2 > j) {
                                j = j2;
                            }
                        }
                        p.edit().putLong("miss_due", optLong).putLong("miss_beat", j).putInt("miss_reg", p.getInt("beat_reg", -1)).putBoolean("miss_alive", z).putLong("miss_last_before", j).putBoolean("miss_hist", beats.length > 0).putBoolean("miss_notif", p.getBoolean("beat_notif", true)).putLong("miss_seen", currentTimeMillis).commit();
                        log(context, "!! MISSED alarm " + optJSONObject.optInt("h") + ":" + (optJSONObject.optInt("m") < 10 ? "0" : "") + optJSONObject.optInt("m") + " (no ring at its time)");
                        return;
                    }
                }
            }
        } catch (Throwable th) {
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static JSONObject testMinute(Context context) {
        JSONObject jSONObject = null;
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.add(12, FIRE);
            jSONObject = new JSONObject();
            jSONObject.put("id", System.currentTimeMillis());
            jSONObject.put("h", calendar.get(11));
            jSONObject.put("m", calendar.get(12));
            jSONObject.put("label", "test");
            jSONObject.put("days", 0);
            jSONObject.put("mode", 0);
            jSONObject.put("diff", FIRE);
            jSONObject.put("on", true);
            put(context, jSONObject);
            log(context, "1-minute test alarm saved (" + jSONObject.optInt("h") + ":" + jSONObject.optInt("m") + ")");
        } catch (Throwable th) {
            log(context, "!! test alarm save failed: " + th.getMessage());
        }
        return jSONObject;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void reconcile(Context context) {
        JSONArray list = list(context);
        long currentTimeMillis = System.currentTimeMillis();
        boolean z = false;
        for (int i = 0; i < list.length(); i += FIRE) {
            try {
                JSONObject jSONObject = list.getJSONObject(i);
                if (jSONObject.optBoolean("on")) {
                    long optLong = jSONObject.optLong("next");
                    if (optLong > 0 && optLong < currentTimeMillis - 180000) {
                        if (jSONObject.optInt("days") == 0) {
                            jSONObject.put("on", false);
                            log(context, "one-off alarm " + jSONObject.optInt("h") + ":" + (jSONObject.optInt("m") < 10 ? "0" : "") + jSONObject.optInt("m") + " passed without ringing, turned off");
                        } else {
                            jSONObject.put("next", nextOcc(jSONObject, 1000 + currentTimeMillis));
                            log(context, "repeating alarm rolled to its next occurrence");
                        }
                        z = true;
                    }
                }
            } catch (Exception e) {
                return;
            }
        }
        if (z) {
            save(context, list);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean ringDueNow(Context context, long j) {
        JSONArray list = list(context);
        long currentTimeMillis = System.currentTimeMillis();
        int i = 0;
        boolean z = false;
        while (i < list.length()) {
            try {
                JSONObject jSONObject = list.getJSONObject(i);
                if (jSONObject.optBoolean("on")) {
                    long optLong = jSONObject.optLong("next");
                    if (optLong > 0 && optLong <= 2000 + currentTimeMillis) {
                        long j2 = currentTimeMillis - optLong;
                        if (j2 <= j) {
                            setPend(context, jSONObject);
                            p(context).edit().putLong("rang_due", optLong).putLong("rang_late", j2).commit();
                            if (jSONObject.optInt("days") == 0) {
                                jSONObject.put("on", false);
                            } else {
                                jSONObject.put("next", nextOcc(jSONObject, 60000 + currentTimeMillis));
                            }
                            log(context, "watchdog: alarm due now, ringing from the service (no FIRE broadcast arrived)");
                            z = true;
                        }
                    }
                }
                i += FIRE;
            } catch (Exception e) {
            }
        }
        if (z) {
            save(context, list);
            setPending(context, true);
        }
        return z;
    }

    static long[] beats(Context context) {
        String string = p(context).getString("beat_hist", "");
        if (string.isEmpty()) {
            return new long[0];
        }
        String[] split = string.split(",");
        long[] jArr = new long[split.length];
        int length = split.length;
        int i = 0;
        for (int i2 = 0; i2 < length; i2 += FIRE) {
            try {
                jArr[i] = Long.parseLong(split[i2].trim());
                i += FIRE;
            } catch (Exception e) {
            }
        }
        return Arrays.copyOf(jArr, i);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String hm(long j) {
        return new SimpleDateFormat("h:mm", Locale.US).format(new Date(j));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String summary(Context context) {
        SharedPreferences p = p(context);
        long j = p.getLong("miss_due", 0L);
        long j2 = p.getLong("rang_due", 0L);
        long max = Math.max(j, j2);
        if (max == 0) {
            return "";
        }
        boolean z = p.getBoolean("sys_ok", false);
        if (j2 == max && p.getLong("rang_late", 0L) <= 90000) {
            return "آخر منبه (الساعة " + hm(max) + "): رنّ من التطبيق في ميعاده." + (z ? " وكان متسجل في ساعة الموبايل كمان." : "");
        }
        boolean z2 = p.getBoolean("miss_alive", false);
        boolean z3 = p.getBoolean("miss_hist", false);
        long j3 = p.getLong("miss_last_before", 0L);
        StringBuilder sb = new StringBuilder("آخر منبه (الساعة " + hm(max) + "): ما رنّش من التطبيق.");
        if (z2) {
            sb.append(" التطبيق كان شغال وقتها، بس النظام ماشغّلش منبه.");
        } else if (!z3 || j3 <= 0) {
            sb.append(" ومش معروف كان التطبيق شغال ولا لأ.");
        } else {
            sb.append(" والتطبيق كان مقفول وقتها (آخر نبضة " + hm(j3) + ").");
        }
        if (z) {
            sb.append(" وكان متسجل في ساعة الموبايل، والمفروض هي اللي رنّت. لو ماسمعتهاش قولّي، وشوف تطبيق الساعة.");
        } else {
            sb.append(" ومكنش متسجل في ساعة الموبايل.");
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static JSONArray list(Context context) {
        SharedPreferences p = p(context);
        String string = p.getString("alarms", null);
        if (string == null) {
            JSONArray jSONArray = new JSONArray();
            if (p.contains("h")) {
                try {
                    JSONObject jSONObject = new JSONObject();
                    jSONObject.put("id", 1L).put("h", p.getInt("h", 7)).put("m", p.getInt("m", 0)).put("label", "").put("days", p.getBoolean("rep", false) ? 127 : 0).put("mode", p.getInt("mode", 0)).put("diff", p.getInt("diff", FIRE)).put("on", p.getBoolean("on", false)).put("next", p.getLong("next", 0L));
                    jSONArray.put(jSONObject);
                } catch (Exception e) {
                }
            }
            p.edit().putString("alarms", jSONArray.toString()).commit();
            return jSONArray;
        }
        try {
            return new JSONArray(string);
        } catch (Exception e2) {
            return new JSONArray();
        }
    }

    static void save(Context context, JSONArray jSONArray) {
        p(context).edit().putString("alarms", jSONArray.toString()).commit();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static JSONObject get(Context context, long j) {
        JSONArray list = list(context);
        for (int i = 0; i < list.length(); i += FIRE) {
            JSONObject optJSONObject = list.optJSONObject(i);
            if (optJSONObject != null && optJSONObject.optLong("id") == j) {
                return optJSONObject;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void put(Context context, JSONObject jSONObject) {
        try {
            if (jSONObject.optBoolean("on")) {
                jSONObject.put("next", nextOcc(jSONObject, System.currentTimeMillis() + 1000));
            }
            JSONArray list = list(context);
            JSONArray jSONArray = new JSONArray();
            boolean z = false;
            for (int i = 0; i < list.length(); i += FIRE) {
                JSONObject jSONObject2 = list.getJSONObject(i);
                if (jSONObject2.optLong("id") == jSONObject.optLong("id")) {
                    jSONArray.put(jSONObject);
                    z = true;
                } else {
                    jSONArray.put(jSONObject2);
                }
            }
            if (!z) {
                jSONArray.put(jSONObject);
            }
            save(context, jSONArray);
        } catch (Exception e) {
        }
        armCheck(context);
        scheduleMaster(context);
        KeepAliveService.sync(context);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void delete(Context context, long j) {
        try {
            JSONArray list = list(context);
            JSONArray jSONArray = new JSONArray();
            for (int i = 0; i < list.length(); i += FIRE) {
                JSONObject jSONObject = list.getJSONObject(i);
                if (jSONObject.optLong("id") != j) {
                    jSONArray.put(jSONObject);
                }
            }
            save(context, jSONArray);
        } catch (Exception e) {
        }
        scheduleMaster(context);
        KeepAliveService.sync(context);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void setOn(Context context, long j, boolean z) {
        JSONObject jSONObject = get(context, j);
        if (jSONObject == null) {
            return;
        }
        try {
            jSONObject.put("on", z);
        } catch (Exception e) {
        }
        put(context, jSONObject);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static long nextOcc(JSONObject jSONObject, long j) {
        int optInt = jSONObject.optInt("h", 7);
        int optInt2 = jSONObject.optInt("m", 0);
        int optInt3 = jSONObject.optInt("days", 0);
        for (int i = 0; i <= 8; i += FIRE) {
            Calendar calendar = Calendar.getInstance();
            calendar.add(TEST, i);
            calendar.set(11, optInt);
            calendar.set(12, optInt2);
            calendar.set(13, 0);
            calendar.set(14, 0);
            if (calendar.getTimeInMillis() > j && (optInt3 == 0 || ((FIRE << (calendar.get(7) - FIRE)) & optInt3) != 0)) {
                return calendar.getTimeInMillis();
            }
        }
        return j + 86400000;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void scheduleMaster(Context context) {
        JSONArray list = list(context);
        long currentTimeMillis = System.currentTimeMillis();
        long j = 0;
        for (int i = 0; i < list.length(); i += FIRE) {
            JSONObject optJSONObject = list.optJSONObject(i);
            if (optJSONObject != null && optJSONObject.optBoolean("on")) {
                long optLong = optJSONObject.optLong("next");
                if (optLong > currentTimeMillis - 1000 && (j == 0 || optLong < j)) {
                    j = optLong;
                }
            }
        }
        if (j != 0) {
            if (!exactOk(context)) {
                log(context, "!! exact-alarm permission NOT granted (canScheduleExactAlarms=false)");
            }
            boolean masterOk = exactSet(context, j, bc(context, FIRE, null));
            p(context).edit().putBoolean("master_ok", masterOk).putLong("master_due", j).putLong("master_at", System.currentTimeMillis()).commit();
            try {
                am(context).setExactAndAllowWhileIdle(0, j + 5000, bc(context, 101, "BACKUP"));
                return;
            } catch (Throwable th) {
                log(context, "!! backup alarm failed: " + th.getMessage());
                return;
            }
        }
        am(context).cancel(bc(context, FIRE, null));
        am(context).cancel(bc(context, 101, "BACKUP"));
        log(context, "no enabled alarms, master cancelled");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void setPend(Context context, JSONObject jSONObject) {
        p(context).edit().putInt("pend_mode", jSONObject.optInt("mode")).putInt("pend_diff", jSONObject.optInt("diff", FIRE)).putString("pend_label", jSONObject.optString("label", "")).commit();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean fireDue(Context context, long j, long j2) {
        JSONArray list = list(context);
        long currentTimeMillis = System.currentTimeMillis();
        boolean z = false;
        for (int i = 0; i < list.length(); i += FIRE) {
            try {
                JSONObject jSONObject = list.getJSONObject(i);
                if (!jSONObject.optBoolean("on")) {
                    continue;
                }
                long optLong = jSONObject.optLong("next");
                if (optLong <= 0) {
                    jSONObject.put("next", nextOcc(jSONObject, 1000 + currentTimeMillis));
                    continue;
                }
                if (optLong > currentTimeMillis + j) {
                    continue;
                }
                long j3 = currentTimeMillis - optLong;
                if (j3 < j2) {
                    p(context).edit().putLong("rang_due", optLong).putLong("rang_late", j3).commit();
                    if (!z) {
                        setPend(context, jSONObject);
                        log(context, "RING due: " + jSONObject.optString("label", "") + " " + jSONObject.optInt("h") + ":" + jSONObject.optInt("m") + (j3 > 60000 ? " (late " + (j3 / 60000) + "m)" : ""));
                    }
                    z = true;
                } else {
                    log(context, "missed alarm (too late, skipped): " + jSONObject.optInt("h") + ":" + jSONObject.optInt("m"));
                }
                if (jSONObject.optInt("days") == 0) {
                    jSONObject.put("on", false);
                } else {
                    jSONObject.put("next", nextOcc(jSONObject, currentTimeMillis + 60000));
                }
            } catch (Exception e) {
            }
        }
        save(context, list);
        if (z) {
            setPending(context, true);
        }
        return z;
    }

    static boolean bootCheck(Context context) {
        boolean z = false;
        try {
            long currentTimeMillis = System.currentTimeMillis() - SystemClock.elapsedRealtime();
            SharedPreferences p = p(context);
            long j = p.getLong("boot_up", 0L);
            long j2 = p.getLong("boot_seen_at", 0L);
            if (j > 0 && Math.abs(currentTimeMillis - j) > 120000) {
                z = true;
                log(context, "phone was restarted since the last check");
                if (j2 < j) {
                    log(context, "!! the phone never told the app it restarted (autostart is blocked for the app)");
                    p.edit().putBoolean("boot_blocked", true).commit();
                }
            }
            if (j == 0 || Math.abs(currentTimeMillis - j) > 120000) {
                p.edit().putLong("boot_up", currentTimeMillis).commit();
            }
        } catch (Throwable th) {
        }
        return z;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void ensure(Context context) {
        long j;
        log(context, "ensure() (app opened or boot/update/time-change)");
        boolean bootCheck = bootCheck(context);
        BootJob.schedule(context);
        detectMiss(context);
        armCheck(context);
        KeepAliveService.sync(context);
        try {
            SysClock.watch(context);
        } catch (Throwable th) {
        }
        if (pending(context)) {
            if (!AlarmService.ringing) {
                resumeIn(context, 3000L);
            }
            scheduleMaster(context);
            return;
        }
        JSONArray list = list(context);
        long currentTimeMillis = System.currentTimeMillis();
        for (int i = 0; i < list.length(); i += FIRE) {
            try {
                JSONObject jSONObject = list.getJSONObject(i);
                if (jSONObject.optBoolean("on")) {
                    long j2 = 1000 + currentTimeMillis;
                    if (jSONObject.optLong("next") > j2) {
                        jSONObject.put("next", nextOcc(jSONObject, j2));
                    }
                }
            } catch (Exception e) {
            }
        }
        save(context, list);
        if (bootCheck) {
            j = 10800000;
        } else {
            j = p(context).getBoolean("sys_ok", false) ? 600000L : 43200000L;
        }
        if (fireDue(context, 1000L, j)) {
            log(context, "alarm was due while the phone was off or restarting -> ringing it now");
            resumeIn(context, 2000L);
        }
        p(context).edit().putBoolean("after_boot", false).commit();
        reconcile(context);
        scheduleMaster(context);
    }
}
