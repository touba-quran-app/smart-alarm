package com.kira.smartalarm;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class MainActivity extends Activity {
    LinearLayout box;
    TextView guardState;
    LinearLayout pinBox;
    TextView pinHint;
    TextView sumv;

    @Override // android.app.Activity, android.view.ContextThemeWrapper, android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(Loc.apply(context));
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        boolean z;
        super.onCreate(bundle);
        if (!SetupActivity.done(this)) {
            startActivity(new Intent(this, (Class<?>) SetupActivity.class).putExtra("first", true));
            finish();
            return;
        }
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutDirection(3);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(32, 40, 32, 40);
        scrollView.addView(linearLayout);
        TextView textView = new TextView(this);
        textView.setText(R.string.main_title);
        textView.setTextSize(28.0f);
        textView.setTypeface(null, 1);
        linearLayout.addView(textView);
        TextView textView2 = new TextView(this);
        textView2.setText(R.string.main_subtitle);
        textView2.setTextSize(15.0f);
        textView2.setPadding(0, 8, 0, 16);
        linearLayout.addView(textView2);
        TextView textView3 = new TextView(this);
        this.sumv = textView3;
        textView3.setTextSize(16.0f);
        this.sumv.setPadding(24, 20, 24, 20);
        this.sumv.setBackgroundColor(Color.parseColor("#FFF8E1"));
        this.sumv.setTextColor(-16777216);
        this.sumv.setVisibility(8);
        linearLayout.addView(this.sumv);
        if (!Ring.canShowOver(this)) {
            TextView textView4 = new TextView(this);
            textView4.setText("ar".equals(Loc.current(this)) ? "خطوة ناقصة: اسمح للتطبيق «بالظهور فوق التطبيقات التانية». من غير الإذن ده شاشة المنبه مش هتقدر ترجع فوق شاشة القفل لما تقفل الشاشة بزرار الباور." : "One step missing: allow this app to display over other apps. Without it the ring screen cannot come back over the lock screen when you press the power button.");
            textView4.setTextSize(15.0f);
            textView4.setTextColor(-16777216);
            textView4.setPadding(24, 20, 24, 20);
            textView4.setBackgroundColor(Color.parseColor("#FFCDD2"));
            linearLayout.addView(textView4);
            Button button = new Button(this);
            button.setText("ar".equals(Loc.current(this)) ? "اسمح بالظهور فوق التطبيقات" : "Allow display over other apps");
            linearLayout.addView(button);
            button.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    try {
                        MainActivity.this.startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + MainActivity.this.getPackageName())));
                    } catch (Exception e) {
                        try {
                            MainActivity.this.startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION"));
                        } catch (Exception e2) {
                        }
                    }
                }
            });
        }
        Button button2 = new Button(this);
        button2.setText("ar".equals(Loc.current(this)) ? "🔧 إعداد المنبه خطوة خطوة" : "🔧 Set up step by step");
        linearLayout.addView(button2);
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m14lambda$onCreate$0$comkirasmartalarmMainActivity(view);
            }
        });
        Button button3 = new Button(this);
        button3.setText(R.string.add_alarm);
        linearLayout.addView(button3);
        Button button4 = new Button(this);
        button4.setText(R.string.leaderboard_btn);
        linearLayout.addView(button4);
        button4.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m15lambda$onCreate$1$comkirasmartalarmMainActivity(view);
            }
        });
        Button button5 = new Button(this);
        button5.setText(R.string.room_btn);
        linearLayout.addView(button5);
        button5.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m18lambda$onCreate$2$comkirasmartalarmMainActivity(view);
            }
        });
        Button button6 = new Button(this);
        button6.setText(R.string.lang_toggle);
        linearLayout.addView(button6);
        button6.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m19lambda$onCreate$3$comkirasmartalarmMainActivity(view);
            }
        });
        Button button7 = new Button(this);
        button7.setText(R.string.test_minute_btn);
        linearLayout.addView(button7);
        button7.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m20lambda$onCreate$4$comkirasmartalarmMainActivity(view);
            }
        });
        Button button8 = new Button(this);
        button8.setText("ar".equals(Loc.current(this)) ? "ᾧa الفحص الذاتي: ليه المنبه مش بيرن؟" : "ᾧa Self-check: why is the alarm silent?");
        linearLayout.addView(button8);
        button8.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m21lambda$onCreate$5$comkirasmartalarmMainActivity(view);
            }
        });
        Button button9 = new Button(this);
        button9.setText(R.string.health_btn);
        linearLayout.addView(button9);
        button9.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m22lambda$onCreate$6$comkirasmartalarmMainActivity(view);
            }
        });
        TextView textView5 = new TextView(this);
        textView5.setText(R.string.saved_alarms);
        textView5.setTextSize(20.0f);
        textView5.setTypeface(null, 1);
        textView5.setPadding(0, 24, 0, 12);
        linearLayout.addView(textView5);
        LinearLayout linearLayout2 = new LinearLayout(this);
        this.box = linearLayout2;
        linearLayout2.setOrientation(1);
        linearLayout.addView(this.box);
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.9
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m23lambda$onCreate$7$comkirasmartalarmMainActivity(view);
            }
        });
        try {
            Class.forName("com.kira.smartalarm.PowerGuardService");
            z = true;
        } catch (Exception e) {
            z = false;
        }
        if (z) {
            Button button10 = new Button(this);
            button10.setText(R.string.guard_btn);
            linearLayout.addView(button10);
            button10.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.10
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.this.m24lambda$onCreate$8$comkirasmartalarmMainActivity(view);
                }
            });
            TextView textView6 = new TextView(this);
            this.guardState = textView6;
            textView6.setTextSize(14.0f);
            linearLayout.addView(this.guardState);
        }
        TextView textView7 = new TextView(this);
        this.pinHint = textView7;
        textView7.setTextSize(14.0f);
        this.pinHint.setTextColor(Color.parseColor("#B71C1C"));
        this.pinHint.setPadding(0, 16, 0, 16);
        this.pinHint.setText(R.string.pin_hint);
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.pinBox = linearLayout3;
        linearLayout3.setOrientation(1);
        Button button11 = new Button(this);
        button11.setText(R.string.pin_open);
        button11.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.11
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m25lambda$onCreate$9$comkirasmartalarmMainActivity(view);
            }
        });
        TextView textView8 = new TextView(this);
        textView8.setText(R.string.pin_link);
        textView8.setTextSize(14.0f);
        textView8.setTextColor(Color.parseColor("#1565C0"));
        textView8.setPaintFlags(textView8.getPaintFlags() | 8);
        textView8.setPadding(0, 8, 0, 8);
        textView8.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.12
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m16lambda$onCreate$10$comkirasmartalarmMainActivity(view);
            }
        });
        this.pinBox.addView(button11);
        this.pinBox.addView(textView8);
        this.pinBox.addView(this.pinHint);
        linearLayout.addView(this.pinBox);
        Button button12 = new Button(this);
        button12.setText(R.string.setup_btn);
        linearLayout.addView(button12);
        button12.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.13
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.m17lambda$onCreate$11$comkirasmartalarmMainActivity(view);
            }
        });
        setContentView(scrollView);
        if (!Store.p(this).getBoolean("guide37", false)) {
            startActivity(new Intent(this, (Class<?>) GuideActivity.class));
        }
    }

    void m14lambda$onCreate$0$comkirasmartalarmMainActivity(View view) {
        startActivity(new Intent(this, (Class<?>) GuideActivity.class));
    }

    void m15lambda$onCreate$1$comkirasmartalarmMainActivity(View view) {
        startActivity(new Intent(this, (Class<?>) LeaderboardActivity.class));
    }

    void m18lambda$onCreate$2$comkirasmartalarmMainActivity(View view) {
        startActivity(new Intent(this, (Class<?>) RoomActivity.class));
    }

    void m19lambda$onCreate$3$comkirasmartalarmMainActivity(View view) {
        Loc.toggle(this);
        recreate();
    }

    void m20lambda$onCreate$4$comkirasmartalarmMainActivity(View view) {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.add(12, 1);
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("id", System.currentTimeMillis());
            jSONObject.put("h", calendar.get(11));
            jSONObject.put("m", calendar.get(12));
            jSONObject.put("label", getString(R.string.test_alarm_label));
            jSONObject.put("days", 0);
            jSONObject.put("mode", 0);
            jSONObject.put("diff", 1);
            jSONObject.put("on", true);
            Store.put(this, jSONObject);
            Store.log(this, "1-minute test alarm saved (" + jSONObject.optInt("h") + ":" + jSONObject.optInt("m") + ")");
            SysClock.set(this, jSONObject);
            Toast.makeText(this, R.string.test_minute_saved, 1).show();
            refresh();
        } catch (Exception e) {
            Store.log(this, "!! test alarm save failed: " + e.getMessage());
        }
    }

    void m21lambda$onCreate$5$comkirasmartalarmMainActivity(View view) {
        startActivity(new Intent(this, (Class<?>) SoundCheckActivity.class));
    }

    void m22lambda$onCreate$6$comkirasmartalarmMainActivity(View view) {
        startActivity(new Intent(this, (Class<?>) HealthActivity.class));
    }

    void m23lambda$onCreate$7$comkirasmartalarmMainActivity(View view) {
        startActivity(new Intent(this, (Class<?>) AlarmEditActivity.class).putExtra("id", -1L));
    }

    void m24lambda$onCreate$8$comkirasmartalarmMainActivity(View view) {
        startActivity(new Intent("android.settings.ACCESSIBILITY_SETTINGS"));
    }

    void m25lambda$onCreate$9$comkirasmartalarmMainActivity(View view) {
        openSecurity();
    }

    void m16lambda$onCreate$10$comkirasmartalarmMainActivity(View view) {
        openSecurity();
    }

    void m17lambda$onCreate$11$comkirasmartalarmMainActivity(View view) {
        startActivity(new Intent(this, (Class<?>) SetupActivity.class));
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.box == null) {
            return;
        }
        Leaderboard.retryOnce(this);
        Store.ensure(this);
        JSONArray list = Store.list(this);
        for (int i = 0; i < list.length(); i++) {
            JSONObject optJSONObject = list.optJSONObject(i);
            if (optJSONObject != null && optJSONObject.optBoolean("on")) {
                SysClock.checkNow(this, optJSONObject);
            }
        }
        SysClock.refreshOnOpen(this);
        SysClock.ensureCopy(this, false);
        if (SysClock.cleanup(this)) {
            Toast.makeText(this, "ar".equals(Loc.current(this)) ? "بنشيل منبه قديم من ساعة الموبايل. لو فتحت الساعة، اخرج منها ورجع." : "Removing an old alarm from the phone clock. If the clock opens, just go back.", 1).show();
        }
        String summary = Store.summary(this);
        this.sumv.setText(summary);
        this.sumv.setVisibility(summary.isEmpty() ? 8 : 0);
        if (Store.pending(this) && !AlarmService.ringing) {
            AlarmReceiver.start(this);
        }
        if (this.guardState != null) {
            String string = Settings.Secure.getString(getContentResolver(), "enabled_accessibility_services");
            this.guardState.setText(getString((string == null || !string.contains(getPackageName())) ? R.string.guard_off : R.string.guard_on));
        }
        boolean pinOk = SetupActivity.pinOk(this);
        LinearLayout linearLayout = this.pinBox;
        if (linearLayout != null) {
            linearLayout.setVisibility(pinOk ? 8 : 0);
        }
        refresh();
    }

    void offerClockCleanup(JSONObject jSONObject) {
        new AlertDialog.Builder(this).setMessage("ar".equals(Loc.current(this)) ? "المنبه ده لسه متسجل في ساعة الموبايل وهيرن. تحب تفتح الساعة وتشيله؟" : "This alarm is still in the phone clock and will ring. Open the clock and remove it?").setPositiveButton("ar".equals(Loc.current(this)) ? "افتح الساعة" : "Open clock", new DialogInterface.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.14
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m13lambda$offerClockCleanup$12$comkirasmartalarmMainActivity(dialogInterface, i);
            }
        }).setNegativeButton("ar".equals(Loc.current(this)) ? "سيبه" : "Leave it", (DialogInterface.OnClickListener) null).show();
    }

    void m13lambda$offerClockCleanup$12$comkirasmartalarmMainActivity(DialogInterface dialogInterface, int i) {
        try {
            startActivity(new Intent("android.intent.action.SHOW_ALARMS"));
        } catch (Exception e) {
        }
    }

    void openSecurity() {
        try {
            startActivity(new Intent("android.settings.SECURITY_SETTINGS"));
        } catch (Exception e) {
            try {
                startActivity(new Intent("android.settings.SETTINGS"));
            } catch (Exception e2) {
            }
        }
    }

    static String timeStr(Context context, int i, int i2) {
        StringBuilder sb = new StringBuilder();
        int i3 = i % 12;
        if (i3 == 0) {
            i3 = 12;
        }
        return sb.append(i3).append(":").append(i2 < 10 ? "0" : "").append(i2).append(" ").append(context.getString(i < 12 ? R.string.time_am : R.string.time_pm)).toString();
    }

    static String daysStr(Context context, int i) {
        int i2;
        if (i == 0) {
            i2 = R.string.once;
        } else {
            if (i != 127) {
                String[] stringArray = context.getResources().getStringArray(R.array.days);
                StringBuilder sb = new StringBuilder();
                for (int i3 = 0; i3 < 7; i3++) {
                    if (((1 << i3) & i) != 0) {
                        if (sb.length() > 0) {
                            sb.append("، ");
                        }
                        sb.append(stringArray[i3]);
                    }
                }
                return sb.toString();
            }
            i2 = R.string.every_day;
        }
        return context.getString(i2);
    }

    void refresh() {
        JSONArray jSONArray;
        int i;
        this.box.removeAllViews();
        JSONArray list = Store.list(this);
        String[] stringArray = getResources().getStringArray(R.array.modes);
        int i2 = 24;
        int i3 = 0;
        if (list.length() == 0) {
            TextView textView = new TextView(this);
            textView.setText(R.string.no_alarms);
            textView.setPadding(0, 24, 0, 24);
            this.box.addView(textView);
        }
        int i4 = 0;
        while (i4 < list.length()) {
            final JSONObject optJSONObject = list.optJSONObject(i4);
            if (optJSONObject != null) {
                LinearLayout linearLayout = new LinearLayout(this);
                linearLayout.setOrientation(i3);
                linearLayout.setGravity(16);
                linearLayout.setPadding(i2, 20, i2, 20);
                linearLayout.setBackgroundColor(Color.parseColor("#EEEEEE"));
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.setMargins(i3, i3, i3, 16);
                linearLayout.setLayoutParams(layoutParams);
                LinearLayout linearLayout2 = new LinearLayout(this);
                linearLayout2.setOrientation(1);
                TextView textView2 = new TextView(this);
                textView2.setTextSize(30.0f);
                textView2.setText(timeStr(this, optJSONObject.optInt("h"), optJSONObject.optInt("m")));
                textView2.setTextColor(-16777216);
                String optString = optJSONObject.optString("label", "");
                TextView textView3 = new TextView(this);
                textView3.setTextSize(14.0f);
                textView3.setTextColor(-12303292);
                textView3.setText((optString.length() > 0 ? optString + " · " : "") + daysStr(this, optJSONObject.optInt("days")) + " · " + stringArray[Math.max(i3, Math.min(2, optJSONObject.optInt("mode")))]);
                int verify = SysClock.getVerify(this, SysClock.label(optJSONObject));
                TextView textView4 = new TextView(this);
                textView4.setTextSize(14.0f);
                textView4.setPadding(i3, 6, i3, i3);
                long j = Store.p(this).getLong("clk_fix_at", 0L);
                boolean z = j > 0 && System.currentTimeMillis() - j < 21600000;
                if (optJSONObject.optBoolean("on")) {
                    jSONArray = list;
                    if (verify == 1) {
                        textView4.setText("ساعة الموبايل: منبهك متسجل وشغال ✅");
                        textView4.setTextColor(Color.parseColor("#2E7D32"));
                    } else if (verify == 0) {
                        textView4.setText("ساعة الموبايل: منبهك مقفول فيها أو مش متسجل ❌");
                        textView4.setTextColor(Color.parseColor("#B71C1C"));
                    } else if (z) {
                        textView4.setText("ساعة الموبايل: سجّلناه " + Store.hm(j) + " ✅ (منبه تاني أقرب مخبّيه)");
                        textView4.setTextColor(Color.parseColor("#2E7D32"));
                    } else {
                        textView4.setText("ساعة الموبايل: مش بنشوفه (فيه منبه تاني أقرب) — دوس «سجّله»");
                        textView4.setTextColor(Color.parseColor("#6D4C41"));
                    }
                } else {
                    jSONArray = list;
                    textView4.setText("");
                }
                linearLayout2.addView(textView2);
                linearLayout2.addView(textView3);
                linearLayout2.addView(textView4);
                i = 0;
                linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
                Switch r1 = new Switch(this);
                r1.setChecked(optJSONObject.optBoolean("on"));
                final long optLong = optJSONObject.optLong("id");
                r1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.kira.smartalarm.MainActivity.15
                    @Override // android.widget.CompoundButton.OnCheckedChangeListener
                    public final void onCheckedChanged(CompoundButton compoundButton, boolean z2) {
                        MainActivity.this.m26lambda$refresh$13$comkirasmartalarmMainActivity(optLong, compoundButton, z2);
                    }
                });
                linearLayout.addView(r1);
                if (optJSONObject.optBoolean("on") && verify != 1) {
                    Button button = new Button(this);
                    button.setText("سجّله في الساعة");
                    button.setTextSize(13.0f);
                    button.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.16
                        @Override // android.view.View.OnClickListener
                        public final void onClick(View view) {
                            MainActivity.this.m27lambda$refresh$14$comkirasmartalarmMainActivity(optJSONObject, view);
                        }
                    });
                    linearLayout.addView(button);
                }
                Button button2 = new Button(this);
                button2.setText(R.string.delete);
                button2.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.17
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        MainActivity.this.m29lambda$refresh$16$comkirasmartalarmMainActivity(optLong, view);
                    }
                });
                linearLayout.addView(button2);
                linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.18
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view) {
                        MainActivity.this.m30lambda$refresh$17$comkirasmartalarmMainActivity(optLong, view);
                    }
                });
                this.box.addView(linearLayout);
            } else {
                jSONArray = list;
                i = i3;
            }
            i4++;
            i3 = i;
            list = jSONArray;
            i2 = 24;
        }
    }

    void m26lambda$refresh$13$comkirasmartalarmMainActivity(long j, CompoundButton compoundButton, boolean z) {
        Store.setOn(this, j, z);
        JSONObject jSONObject = Store.get(this, j);
        if (jSONObject != null) {
            if (z) {
                SysClock.set(this, jSONObject);
            } else {
                offerClockCleanup(jSONObject);
            }
        }
    }

    void m27lambda$refresh$14$comkirasmartalarmMainActivity(JSONObject jSONObject, View view) {
        Toast.makeText(this, SysClock.fix(this, jSONObject) ? "سجّلناه في ساعة الموبايل من جديد. لو الساعة فتحت، اخرج منها ورجع." : "مفيش تطبيق ساعة بيقبل المنبه على الموبايل ده.", 1).show();
        refresh();
    }

    void m28lambda$refresh$15$comkirasmartalarmMainActivity(long j, DialogInterface dialogInterface, int i) {
        JSONObject jSONObject = Store.get(this, j);
        Store.delete(this, j);
        if (jSONObject != null) {
            offerClockCleanup(jSONObject);
        }
        refresh();
    }

    void m29lambda$refresh$16$comkirasmartalarmMainActivity(final long j, View view) {
        new AlertDialog.Builder(this).setMessage(R.string.delete_confirm).setPositiveButton(R.string.delete_yes, new DialogInterface.OnClickListener() { // from class: com.kira.smartalarm.MainActivity.19
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.m28lambda$refresh$15$comkirasmartalarmMainActivity(j, dialogInterface, i);
            }
        }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
    }

    void m30lambda$refresh$17$comkirasmartalarmMainActivity(long j, View view) {
        startActivity(new Intent(this, (Class<?>) AlarmEditActivity.class).putExtra("id", j));
    }
}
