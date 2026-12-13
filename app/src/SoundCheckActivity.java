package com.kira.smartalarm;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class SoundCheckActivity extends Activity {
    static final String ZEN = "android.settings.ZEN_MODE_SETTINGS";
    LinearLayout box;
    Runnable firstFix;
    String firstFixLabel;
    Handler h = new Handler(Looper.getMainLooper());
    Ringtone rn;
    static final int GREEN = Color.parseColor("#2E7D32");
    static final int RED = Color.parseColor("#B71C1C");
    static final int AMBER = Color.parseColor("#6D4C41");

    @Override // android.app.Activity, android.view.ContextThemeWrapper, android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(Loc.apply(context));
    }

    String t(String str, String str2) {
        return "ar".equals(Loc.current(this)) ? str : str2;
    }

    TextView tv(String str, int i, int i2, boolean z) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        if (z) {
            textView.setTypeface(null, 1);
        }
        textView.setPadding(0, 8, 0, 8);
        return textView;
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutDirection(3);
        LinearLayout linearLayout = new LinearLayout(this);
        this.box = linearLayout;
        linearLayout.setOrientation(1);
        this.box.setPadding(40, 50, 40, 40);
        scrollView.addView(this.box);
        setContentView(scrollView);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        render();
    }

    void line(String str, String str2, int i) {
        this.box.addView(tv(str, 19, -16777216, true));
        this.box.addView(tv(str2, 17, i, false));
    }

    Button btn(String str, final Runnable runnable) {
        Button button = new Button(this);
        button.setText(str);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.SoundCheckActivity.1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                runnable.run();
            }
        });
        return button;
    }

    void fail(String str, Runnable runnable) {
        if (this.firstFix == null) {
            this.firstFixLabel = str;
            this.firstFix = runnable;
        }
    }

    void render() {
        String str;
        String str2;
        String t;
        String str3;
        String str4;
        boolean z;
        String str5;
        String str6;
        this.box.removeAllViews();
        this.firstFix = null;
        this.firstFixLabel = null;
        this.box.addView(tv(t("الفحص الذاتي للمنبه", "Alarm self-check"), 26, -16777216, true));
        this.box.addView(tv(t("التطبيق بيقرا حالة الموبايل بنفسه ويقولك إيه اللي ناقص.", "The app reads the phone's state itself and tells you what is wrong."), 15, -12303292, false));
        final AudioManager audioManager = (AudioManager) getSystemService("audio");
        int streamVolume = audioManager.getStreamVolume(4);
        final int streamMaxVolume = audioManager.getStreamMaxVolume(4);
        if (streamVolume <= 0) {
            line(t("١) صوت المنبه", "1) Alarm volume"), t("فاشل ❌ صوت المنبه مقفول (٠ من " + streamMaxVolume + ")", "FAIL ❌ alarm volume is 0 of " + streamMaxVolume), RED);
            fail(t("ارفع صوت المنبه", "Raise the alarm volume"), new Runnable() { // from class: com.kira.smartalarm.SoundCheckActivity.2
                @Override // java.lang.Runnable
                public final void run() {
                    SoundCheckActivity.this.m39lambda$render$1$comkirasmartalarmSoundCheckActivity(audioManager, streamMaxVolume);
                }
            });
        } else if (streamVolume <= Math.max(1, streamMaxVolume / 3)) {
            line(t("١) صوت المنبه", "1) Alarm volume"), t("ضعيف ⚠️ الصوت " + streamVolume + " من " + streamMaxVolume, "Weak ⚠️ volume " + streamVolume + " of " + streamMaxVolume), AMBER);
            fail(t("ارفع صوت المنبه", "Raise the alarm volume"), new Runnable() { // from class: com.kira.smartalarm.SoundCheckActivity.3
                @Override // java.lang.Runnable
                public final void run() {
                    SoundCheckActivity.this.m41lambda$render$2$comkirasmartalarmSoundCheckActivity(audioManager, streamMaxVolume);
                }
            });
        } else {
            line(t("١) صوت المنبه", "1) Alarm volume"), t("تمام ✅ الصوت " + streamVolume + " من " + streamMaxVolume, "PASS ✅ volume " + streamVolume + " of " + streamMaxVolume), GREEN);
        }
        int currentInterruptionFilter = ((NotificationManager) getSystemService("notification")).getCurrentInterruptionFilter();
        if (currentInterruptionFilter == 1) {
            line(t("٢) عدم الإزعاج", "2) Do Not Disturb"), t("مقفول ✅", "Off ✅"), GREEN);
        } else {
            if (currentInterruptionFilter == 2) {
                t = t("الأولويات بس", "priority only");
            } else if (currentInterruptionFilter == 4) {
                t = t("المنبهات بس", "alarms only");
            } else {
                if (currentInterruptionFilter == 3) {
                    str = "صامت تمامًا";
                    str2 = "total silence";
                } else {
                    str = "مش معروف";
                    str2 = "unknown";
                }
                t = t(str, str2);
            }
            line(t("٢) عدم الإزعاج", "2) Do Not Disturb"), t("شغال ⚠️ (" + t + "). لو «المنبهات» مش مسموحة جوّاه، المنبه مش هيعمل صوت.", "On ⚠️ (" + t + "). If alarms are not allowed inside it, the alarm will be silent."), AMBER);
            fail(t("إعدادات عدم الإزعاج", "Do Not Disturb settings"), new Runnable() { // from class: com.kira.smartalarm.SoundCheckActivity.4
                @Override // java.lang.Runnable
                public final void run() {
                    SoundCheckActivity.this.m42lambda$render$3$comkirasmartalarmSoundCheckActivity();
                }
            });
        }
        final JSONObject nextOn = SysClock.nextOn(this);
        if (nextOn == null) {
            line(t("٣) منبه التطبيق في ساعة الموبايل", "3) Our alarm in the phone clock"), t("مفيش منبه شغال في التطبيق، فمفيش حاجة تتسجل.", "No alarm is on in the app, so nothing is registered."), AMBER);
        } else {
            SysClock.checkNow(this, nextOn);
            int verify = SysClock.getVerify(this, SysClock.label(nextOn));
            long optLong = nextOn.optLong("next");
            String format = optLong > 0 ? new SimpleDateFormat("h:mm", Locale.US).format(new Date(optLong)) : "";
            long j = Store.p(this).getLong("clk_fix_at", 0L);
            boolean z2 = j > 0 && System.currentTimeMillis() - j < 21600000;
            if (verify == 1 && SysClock.clockHolds(this, optLong)) {
                line(t("٣) منبه التطبيق في ساعة الموبايل", "3) Our alarm in the phone clock"), t("منبهك متسجل وشغال ✅ الساعة " + format, "Your alarm is registered and on ✅ at " + format), GREEN);
            } else if (verify == 0) {
                line(t("٣) منبه التطبيق في ساعة الموبايل", "3) Our alarm in the phone clock"), t("منبهك مقفول في الساعة ❌ مش موجود فيها أو مفتاحه مقفول", "Your alarm is OFF in the clock ❌ missing, or its switch is off"), RED);
                fail(t("شغّله في الساعة دلوقتي", "Switch it back on in the clock now"), new Runnable() { // from class: com.kira.smartalarm.SoundCheckActivity.5
                    @Override // java.lang.Runnable
                    public final void run() {
                        SoundCheckActivity.this.m43lambda$render$4$comkirasmartalarmSoundCheckActivity(nextOn);
                    }
                });
            } else if (verify == 1) {
                line(t("٣) منبه التطبيق في ساعة الموبايل", "3) Our alarm in the phone clock"), t("منبهك متسجل وشغال ✅ الساعة " + format, "Your alarm is registered and on ✅ at " + format), GREEN);
            } else {
                String t2 = t("٣) منبه التطبيق في ساعة الموبايل", "3) Our alarm in the phone clock");
                if (z2) {
                    str3 = "سجّلناه " + Store.hm(j) + " ✅ ومحفوظ في الساعة، بس فيه منبه تاني أقرب منه فمش بنشوفه دلوقتي.";
                    str4 = "We registered it at " + Store.hm(j) + " ✅. It is in the clock; an earlier alarm just hides it right now.";
                } else {
                    str3 = "مش بنشوفه دلوقتي لأن فيه منبه تاني أقرب. دوس الزرار وهنسجله في الساعة من جديد.";
                    str4 = "An earlier alarm hides it right now. Tap the button and we will put it back in the clock.";
                }
                line(t2, t(str3, str4), AMBER);
                fail(t("سجّله في الساعة من جديد", "Put it back in the clock"), new Runnable() { // from class: com.kira.smartalarm.SoundCheckActivity.6
                    @Override // java.lang.Runnable
                    public final void run() {
                        SoundCheckActivity.this.m44lambda$render$5$comkirasmartalarmSoundCheckActivity(nextOn);
                    }
                });
            }
        }
        line(t("٤) صوت المنبه ومدة الرنين جوه تطبيق الساعة", "4) The clock's own sound and ring duration"), t("مش مقروء من التطبيق ؟ افتح الساعة، دوس السهم جنب المنبه، وشوف «صوت المنبه» مش None و«مدة الرنين» مش صفر.", "Not readable ? open the clock, tap the arrow beside the alarm, and check the sound is not None and the duration is not zero."), AMBER);
        this.box.addView(btn(t("افتح قائمة منبهات الساعة", "Open the clock's alarm list"), new Runnable() { // from class: com.kira.smartalarm.SoundCheckActivity.7
            @Override // java.lang.Runnable
            public final void run() {
                SoundCheckActivity.this.m45lambda$render$6$comkirasmartalarmSoundCheckActivity();
            }
        }));
        try {
            z = ((PowerManager) getSystemService("power")).isIgnoringBatteryOptimizations(getPackageName());
        } catch (Throwable th) {
            z = false;
        }
        if (z) {
            line(t("٥) البطارية", "5) Battery"), t("التطبيق مستثنى من توفير البطارية ✅", "The app is exempt from battery optimisation ✅"), GREEN);
        } else {
            line(t("٥) البطارية", "5) Battery"), t("فاشل ❌ النظام مسموح له يقفل التطبيق في الخلفية", "FAIL ❌ the system may close the app in the background"), RED);
            fail(t("اسمح للمنبه يشتغل في الخلفية", "Let the alarm run in the background"), new Runnable() { // from class: com.kira.smartalarm.SoundCheckActivity.8
                @Override // java.lang.Runnable
                public final void run() {
                    SoundCheckActivity.this.m46lambda$render$7$comkirasmartalarmSoundCheckActivity();
                }
            });
        }
        long j2 = Store.p(this).getLong("beat", 0L);
        boolean z3 = j2 > 0 && System.currentTimeMillis() - j2 < 90000;
        String t3 = t("٦) خدمة التطبيق في الخلفية", "6) The app's background service");
        if (z3) {
            str5 = "شغالة دلوقتي ✅";
            str6 = "Running now ✅";
        } else if (Store.anyOn(this)) {
            str5 = "واقفة ⚠️ افتح التطبيق تاني (النظام قفلها)";
            str6 = "Stopped ⚠️ open the app again (the system closed it)";
        } else {
            str5 = "مفيش منبه شغال";
            str6 = "No alarm is on";
        }
        line(t3, t(str5, str6), z3 ? GREEN : AMBER);
        this.box.addView(tv(t("٧) اختبار الصوت", "7) Sound test"), 19, -16777216, true));
        this.box.addView(btn(t("شغّل صوت المنبه ٣ ثواني", "Play the alarm sound for 3 seconds"), new Runnable() { // from class: com.kira.smartalarm.SoundCheckActivity.9
            @Override // java.lang.Runnable
            public final void run() {
                SoundCheckActivity.this.m48lambda$render$9$comkirasmartalarmSoundCheckActivity();
            }
        }));
        this.box.addView(tv(t("لو ما سمعتش حاجة من الاختبار ده، المشكلة في صوت الموبايل نفسه مش في التطبيق.", "If you hear nothing from this test, the problem is the phone's sound, not the app."), 15, -12303292, false));
        if (this.firstFix != null) {
            Button button = new Button(this);
            button.setText("🔧 " + this.firstFixLabel);
            button.setTextSize(18.0f);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.SoundCheckActivity.10
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    SoundCheckActivity.this.m40lambda$render$10$comkirasmartalarmSoundCheckActivity(view);
                }
            });
            this.box.addView(button, 0);
            return;
        }
        this.box.addView(tv(t("✅ كل حاجة التطبيق يقدر يقراها سليمة.", "✅ Everything the app can read is fine."), 17, GREEN, true), 0);
    }

    void m39lambda$render$1$comkirasmartalarmSoundCheckActivity(AudioManager audioManager, int i) {
        try {
            audioManager.setStreamVolume(4, i, 0);
        } catch (Throwable th) {
        }
        render();
    }

    void m41lambda$render$2$comkirasmartalarmSoundCheckActivity(AudioManager audioManager, int i) {
        try {
            audioManager.setStreamVolume(4, i, 0);
        } catch (Throwable th) {
        }
        render();
    }

    void m42lambda$render$3$comkirasmartalarmSoundCheckActivity() {
        try {
            startActivity(new Intent(ZEN));
        } catch (Throwable th) {
            try {
                startActivity(new Intent("android.settings.SOUND_SETTINGS"));
            } catch (Throwable th2) {
            }
        }
    }

    void m43lambda$render$4$comkirasmartalarmSoundCheckActivity(JSONObject jSONObject) {
        SysClock.fix(this, jSONObject);
        render();
    }

    void m44lambda$render$5$comkirasmartalarmSoundCheckActivity(JSONObject jSONObject) {
        SysClock.fix(this, jSONObject);
        render();
    }

    void m45lambda$render$6$comkirasmartalarmSoundCheckActivity() {
        try {
            startActivity(new Intent("android.intent.action.SHOW_ALARMS"));
        } catch (Throwable th) {
        }
    }

    void m46lambda$render$7$comkirasmartalarmSoundCheckActivity() {
        try {
            startActivity(new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS", Uri.parse("package:" + getPackageName())));
        } catch (Throwable th) {
            try {
                startActivity(new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"));
            } catch (Throwable th2) {
            }
        }
    }

    void m48lambda$render$9$comkirasmartalarmSoundCheckActivity() {
        try {
            Ringtone ringtone = this.rn;
            if (ringtone != null && ringtone.isPlaying()) {
                this.rn.stop();
            }
            Uri defaultUri = RingtoneManager.getDefaultUri(4);
            if (defaultUri == null) {
                defaultUri = RingtoneManager.getDefaultUri(1);
            }
            Ringtone ringtone2 = RingtoneManager.getRingtone(this, defaultUri);
            this.rn = ringtone2;
            if (ringtone2 != null) {
                ringtone2.play();
                this.h.postDelayed(new Runnable() { // from class: com.kira.smartalarm.SoundCheckActivity.11
                    @Override // java.lang.Runnable
                    public final void run() {
                        SoundCheckActivity.this.m47lambda$render$8$comkirasmartalarmSoundCheckActivity();
                    }
                }, 3000L);
            }
        } catch (Throwable th) {
            Store.log(this, "sound test failed: " + th.getMessage());
        }
    }

    void m47lambda$render$8$comkirasmartalarmSoundCheckActivity() {
        try {
            Ringtone ringtone = this.rn;
            if (ringtone != null && ringtone.isPlaying()) {
                this.rn.stop();
            }
        } catch (Throwable th) {
        }
    }

    void m40lambda$render$10$comkirasmartalarmSoundCheckActivity(View view) {
        this.firstFix.run();
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        try {
            Ringtone ringtone = this.rn;
            if (ringtone != null && ringtone.isPlaying()) {
                this.rn.stop();
            }
        } catch (Throwable th) {
        }
    }
}
