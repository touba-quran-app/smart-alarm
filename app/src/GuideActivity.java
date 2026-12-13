package com.kira.smartalarm;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class GuideActivity extends Activity {
    static final int AUTO = 3;
    static final int BATT = 0;
    static final int CLOCK = 7;
    static final int EXACT = 2;
    static final int INTRO = 6;
    static final int LOCK = 4;
    static final int NOTIF = 1;
    static final int TEST = 5;
    int idx;
    LinearLayout root;
    int[] steps;

    @Override // android.app.Activity, android.view.ContextThemeWrapper, android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(Loc.apply(context));
    }

    String t(String str, String str2) {
        return "ar".equals(Loc.current(this)) ? str : str2;
    }

    String num(int i) {
        if (!"ar".equals(Loc.current(this))) {
            return "" + i;
        }
        StringBuilder sb = new StringBuilder();
        String str = "" + i;
        for (int i2 = BATT; i2 < str.length(); i2 += NOTIF) {
            int charAt = str.charAt(i2) - '0';
            if (charAt >= 0 && charAt <= 9) {
                sb.append("٠١٢٣٤٥٦٧٨٩".charAt(charAt));
            } else {
                sb.append(str.charAt(i2));
            }
        }
        return sb.toString();
    }

    TextView tv(String str, int i, int i2, boolean z) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(i2);
        if (z) {
            textView.setTypeface(null, NOTIF);
        }
        return textView;
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        ArrayList arrayList = new ArrayList();
        arrayList.add(Integer.valueOf(INTRO));
        arrayList.add(Integer.valueOf(BATT));
        arrayList.add(Integer.valueOf(NOTIF));
        if (Build.VERSION.SDK_INT >= 31) {
            arrayList.add(Integer.valueOf(EXACT));
        }
        arrayList.add(Integer.valueOf(AUTO));
        arrayList.add(Integer.valueOf(LOCK));
        arrayList.add(Integer.valueOf(CLOCK));
        arrayList.add(Integer.valueOf(TEST));
        this.steps = new int[arrayList.size()];
        int i = BATT;
        while (true) {
            int[] iArr = this.steps;
            if (i >= iArr.length) {
                this.idx = Math.max(BATT, Math.min(iArr.length - NOTIF, Store.p(this).getInt("guide_idx", BATT)));
                ScrollView scrollView = new ScrollView(this);
                scrollView.setLayoutDirection(AUTO);
                LinearLayout linearLayout = new LinearLayout(this);
                this.root = linearLayout;
                linearLayout.setOrientation(NOTIF);
                this.root.setPadding(48, 64, 48, 48);
                scrollView.addView(this.root);
                setContentView(scrollView);
                return;
            }
            iArr[i] = ((Integer) arrayList.get(i)).intValue();
            i += NOTIF;
        }
    }

    boolean ok(int i) {
        if (i == 0) {
            return HealthActivity.batteryOk(this);
        }
        if (i == NOTIF) {
            return HealthActivity.notifOk(this) && HealthActivity.channelOk(this);
        }
        if (i != EXACT) {
            return true;
        }
        return Store.exactOk(this);
    }

    boolean readable(int i) {
        return i == 0 || i == NOTIF || i == EXACT;
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        render();
    }

    void go(int i) {
        this.idx = Math.max(BATT, Math.min(this.steps.length - 1, this.idx + i));
        Store.p(this).edit().putInt("guide_idx", this.idx).commit();
        render();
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

    void render() {
        String str;
        String str2;
        String str3;
        String str4;
        String str5;
        String str6;
        String str7;
        String t;
        int parseColor;
        this.root.removeAllViews();
        final int i = this.steps[this.idx];
        this.root.addView(tv(t("الخطوة " + num(this.idx + NOTIF) + " من " + num(this.steps.length), "Step " + num(this.idx + NOTIF) + " of " + num(this.steps.length)), 16, -7829368, false));
        if (i == INTRO) {
            str = t("المنبه اللي بيرن فعلًا", "What actually rings");
            str2 = t("على موبايلك، نظام إنفينيكس بيقفل التطبيقات اللي في الخلفية، فمنبه التطبيق لوحده مش مضمون.\n\nعشان كده أي منبه تحفظه، التطبيق بيبعته لساعة الموبايل كمان، وساعة الموبايل هي اللي بترن حتى لو التطبيق مقفول.\n\nلما التطبيق يكون شغال، بيرن هو كمان وتحل المسألة عشان توقفه.\n\nوالتطبيق بقى بيتأكد إن المنبه اتسجل في ساعة الموبايل فعلًا، وبيقولك ✅ أو ❌ في قائمة المنبهات.\n\nملاحظة: ساعة الموبايل بتسجله «كل يوم» لأنها مش بتقبل منبه لمرة واحدة من التطبيق. أول ما تفتح التطبيق بعد ما يرن، هو بيشيله من الساعة.", "On this phone the system closes background apps, so the app's own alarm alone is not guaranteed.\n\nSo every alarm you save is also sent to the phone's clock, and the phone's clock is what rings even when the app is closed.\n\nWhen the app is running it rings too and you solve the task to stop it.");
        } else {
            str = "";
            str2 = "";
        }
        if (i == CLOCK) {
            str = t("اتأكد إن ساعة الموبايل خدت المنبه", "Check the phone clock got the alarm");
            str2 = t("افتح تطبيق «الساعة» بتاع الموبايل (مش تطبيقنا) وشوف إن فيه منبه اسمه «المنبه الذكي» وإنه شغال.\n\nالتطبيق مش قادر يتأكد من ده بنفسه، فلازم تشوفه بعينك.\n\nلو لقيت منبه اسمه «المنبه الذكي» مكتوب تحته «كل يوم»، ده طبيعي: التطبيق بيشيله أول ما تفتحه بعد ما يرن. لو مش عايزه، احذفه من الساعة بإيدك.\n\nشوف كمان إن مفيش منبهات قديمة اسمها «المنبه الذكي» مش عايزها، واحذفها بإيدك.\n\nولو منبهك مش موجود، ظبّط المنبه تاني من التطبيق وجرب الخطوة دي تاني.", "Open the phone's Clock app (not ours) and check there is an alarm named Smart Alarm and that it is on.\n\nThe app cannot verify this itself, so you have to look.\n\nIf it is missing, save the alarm again from the app and repeat this step.");
            str3 = t("سجّله في الساعة من جديد", "Put it back in the clock");
        } else {
            str3 = null;
        }
        if (i == 0) {
            str = t("اسمح للمنبه يشتغل في الخلفية", "Let the alarm run in the background");
            str2 = t("اضغط الزرار اللي تحت، وهتظهر رسالة. اختار «سماح» (Allow).", "Tap the button below. A message appears. Choose Allow.");
            str3 = t("افتح الإعداد", "Open setting");
        }
        if (i == NOTIF) {
            str = t("شغّل الإشعارات", "Turn notifications on");
            str2 = t("اضغط الزرار، وتأكد إن مفتاح السماح بالإشعارات شغال.", "Tap the button and make sure the notifications switch is on.");
            str3 = t("افتح الإعداد", "Open setting");
        }
        if (i == EXACT) {
            str = t("اسمح بالمنبهات الدقيقة", "Allow exact alarms");
            str2 = t("اضغط الزرار وشغّل مفتاح «السماح بضبط المنبهات والتذكيرات».", "Tap the button and turn on the alarms and reminders switch.");
            str3 = t("افتح الإعداد", "Open setting");
        }
        if (i == AUTO) {
            str = t("شغّل التشغيل التلقائي", "Turn on autostart");
            str2 = t("اضغط الزرار. هيفتح تطبيق «Phone Master». ادخل على «Auto-start management» (إدارة التشغيل التلقائي) وشغّل «المنبه الذكي».\n\nالتطبيق مش قادر يتأكد من الخطوة دي. اضغط «عملتها» بس لو شغّلتها فعلًا.", "Tap the button. Phone Master opens. Go to Auto-start management and turn on Smart Alarm.\n\nThe app cannot verify this step. Tap Done only if you really turned it on.");
            str3 = t("افتح Phone Master", "Open Phone Master");
        }
        if (i == LOCK) {
            str = t("اقفل التطبيق في الشاشة الأخيرة", "Lock the app in Recents");
            str2 = t("افتح شاشة التطبيقات الأخيرة (الزرار المربع). دوس على صورة «المنبه الذكي» وشوف علامة القفل 🔒 وقفلها.\n\nبعد كده ماتسحبش التطبيق لفوق أبدًا.\n\nلو مش لاقي القفل، كمّل للخطوة اللي بعدها.", "Open Recents (the square button). Tap the Smart Alarm card and lock it with the lock icon.\n\nNever swipe the app away after that.\n\nIf you cannot find the lock, go to the next step.");
        }
        if (i == TEST) {
            str = t("جرّب المنبه بعد دقيقة", "Test the alarm in one minute");
            str2 = t("اضغط الزرار، وبعدين اقفل الشاشة بس (زرار الباور) واقفل التطبيق خالص وسيب الموبايل.\n\nبعد دقيقة المفروض ساعة الموبايل ترن. قولّي رنّت ولا لأ.", "Tap the button, then just lock the screen (power button) and leave the phone.\n\nDo not open or swipe away the app. The alarm must ring in one minute.");
            str3 = t("ظبّط منبه بعد دقيقة", "Set an alarm in one minute");
        }
        TextView tv = tv(str, 26, -16777216, true);
        tv.setPadding(BATT, 24, BATT, 24);
        this.root.addView(tv);
        TextView tv2 = tv(str2, 19, -12303292, false);
        tv2.setPadding(BATT, BATT, BATT, 32);
        tv2.setLineSpacing(6.0f, 1.0f);
        this.root.addView(tv2);
        if (i == CLOCK) {
            JSONObject nextOn = SysClock.nextOn(this);
            if (nextOn != null) {
                SysClock.checkNow(this, nextOn);
            }
            int verify = nextOn == null ? SysClock.C_UNKNOWN : SysClock.copyState(this, nextOn.optLong("next"));
            if (verify == SysClock.C_VERIFIED) {
                t = t("✅ منبهك متسجل وشغال في ساعة الموبايل — ده اللي بيرن حتى لو النظام قتل التطبيق", "✅ Your alarm is in the phone clock - that is what rings even if the system kills the app");
            } else if (verify == SysClock.C_NONE) {
                t = t("❌ ساعة الموبايل مفيهاش المنبه. دوس الزرار اللي تحت وهنسجّله فيها.", "❌ The phone clock does not hold your alarm. Tap the button below and we put it in.");
            } else if (verify == SysClock.C_OURS) {
                t = t("⚠️ اللي في النظام منبه التطبيق بس. دوس الزرار اللي تحت وهنحطه في ساعة الموبايل كمان.", "⚠️ The system only has the app's own alarm. Tap the button below to put it in the phone clock too.");
            } else {
                t = t("❓ مش بنقدر نتأكد دلوقتي (فيه منبه تاني أقرب). دوس الزرار اللي تحت وهنحطه في الساعة من جديد.", "❓ Cannot check right now (an earlier alarm hides it). Tap the button below to put it in the clock again.");
            }
            parseColor = verify == SysClock.C_VERIFIED ? Color.parseColor("#2E7D32") : verify == SysClock.C_NONE ? Color.parseColor("#B71C1C") : Color.parseColor("#6D4C41");
            TextView tv3 = tv(t, 18, parseColor, true);
            tv3.setPadding(BATT, BATT, BATT, 24);
            this.root.addView(tv3);
        }
        if (readable(i)) {
            boolean ok = ok(i);
            if (ok) {
                str6 = "✅ تمام، الخطوة دي متظبطة";
                str7 = "✅ Done, this step is set";
            } else {
                str6 = "⬜ لسه ما اتظبطتش";
                str7 = "⬜ Not set yet";
            }
            TextView tv4 = tv(t(str6, str7), 18, Color.parseColor(ok ? "#2E7D32" : "#B71C1C"), true);
            tv4.setPadding(BATT, BATT, BATT, 24);
            this.root.addView(tv4);
        }
        if (str3 != null) {
            Button button = new Button(this);
            button.setText(str3);
            button.setTextSize(20.0f);
            this.root.addView(button);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.GuideActivity.1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    GuideActivity.this.m5lambda$render$0$comkirasmartalarmGuideActivity(i, view);
                }
            });
        }
        final boolean z2 = this.idx == this.steps.length - 1;
        Button button2 = new Button(this);
        button2.setTextSize(18.0f);
        if (z2) {
            str4 = "خلصت ✅";
            str5 = "Finish ✅";
        } else if (readable(i)) {
            str4 = "التالي ←";
            str5 = "Next →";
        } else {
            str4 = "عملتها ✅ التالي";
            str5 = "Done ✅ Next";
        }
        button2.setText(t(str4, str5));
        boolean ok2 = ok(i);
        button2.setEnabled(ok2);
        button2.setAlpha(ok2 ? 1.0f : 0.4f);
        this.root.addView(button2);
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.GuideActivity.2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GuideActivity.this.m6lambda$render$1$comkirasmartalarmGuideActivity(z2, view);
            }
        });
        if (this.idx > 0) {
            Button button3 = new Button(this);
            button3.setText(t("→ رجوع", "← Back"));
            this.root.addView(button3);
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.GuideActivity.3
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    GuideActivity.this.m7lambda$render$2$comkirasmartalarmGuideActivity(view);
                }
            });
        }
    }

    void m5lambda$render$0$comkirasmartalarmGuideActivity(int i, View view) {
        if (i == 0) {
            try {
                startActivity(new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS", Uri.parse("package:" + getPackageName())));
                return;
            } catch (Exception e) {
                try {
                    startActivity(new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"));
                    return;
                } catch (Exception e2) {
                    return;
                }
            }
        }
        if (i == NOTIF) {
            if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, NOTIF);
                return;
            }
            try {
                startActivity(new Intent("android.settings.APP_NOTIFICATION_SETTINGS").putExtra("android.provider.extra.APP_PACKAGE", getPackageName()));
                return;
            } catch (Exception e3) {
                open(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName())));
                return;
            }
        }
        if (i == EXACT) {
            try {
                startActivity(new Intent("android.settings.REQUEST_SCHEDULE_EXACT_ALARM", Uri.parse("package:" + getPackageName())));
            } catch (Exception e4) {
                open(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + getPackageName())));
            }
        } else {
            if (i != AUTO) {
                if (i == CLOCK) {
                    JSONObject nextOn = SysClock.nextOn(this);
                    Toast.makeText(this, (nextOn == null || !SysClock.fix(this, nextOn)) ? "مفيش تطبيق ساعة بيقبل المنبه على الموبايل ده." : "سجّلناه في ساعة الموبايل من جديد. لو الساعة فتحت، اخرج منها ورجع.", 0).show();
                    render();
                    return;
                } else {
                    if (i == TEST) {
                        JSONObject testMinute = Store.testMinute(this);
                        if (testMinute != null) {
                            SysClock.set(this, testMinute);
                        }
                        Toast.makeText(this, t("اتظبط وبعت لساعة الموبايل. اقفل الشاشة وسيبه.", "Set, it rings in one minute. Lock the screen."), NOTIF).show();
                        return;
                    }
                    return;
                }
            }
            open(HealthActivity.oemIntentFor(this));
        }
    }

    void m6lambda$render$1$comkirasmartalarmGuideActivity(boolean z, View view) {
        if (z) {
            Store.p(this).edit().putBoolean("guide37", true).putInt("guide_idx", BATT).commit();
            finish();
        } else {
            go(NOTIF);
        }
    }

    void m7lambda$render$2$comkirasmartalarmGuideActivity(View view) {
        go(-1);
    }
}
