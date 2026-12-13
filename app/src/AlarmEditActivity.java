package com.kira.smartalarm;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class AlarmEditActivity extends Activity {
    CheckBox[] day = new CheckBox[7];
    RadioGroup diff;
    CheckBox every;
    long id;
    EditText label;
    RadioGroup mode;
    TimePicker tp;

    @Override // android.app.Activity, android.view.ContextThemeWrapper, android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(Loc.apply(context));
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        boolean z;
        super.onCreate(bundle);
        long longExtra = getIntent().getLongExtra("id", -1L);
        this.id = longExtra;
        JSONObject jSONObject = longExtra > 0 ? Store.get(this, longExtra) : null;
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutDirection(3);
        LinearLayout linearLayout = new LinearLayout(this);
        boolean z2 = true;
        linearLayout.setOrientation(1);
        linearLayout.setPadding(32, 32, 32, 32);
        scrollView.addView(linearLayout);
        linearLayout.addView(t(getString(jSONObject == null ? R.string.edit_new : R.string.edit_edit), 24, true));
        TimePicker timePicker = new TimePicker(this);
        this.tp = timePicker;
        timePicker.setIs24HourView(false);
        linearLayout.addView(this.tp);
        EditText editText = new EditText(this);
        this.label = editText;
        editText.setHint(R.string.label_hint);
        linearLayout.addView(this.label);
        linearLayout.addView(t(getString(R.string.repeat_title), 16, true));
        CheckBox checkBox = new CheckBox(this);
        this.every = checkBox;
        checkBox.setText(R.string.every_day);
        linearLayout.addView(this.every);
        String[] stringArray = getResources().getStringArray(R.array.days);
        for (int i6 = 0; i6 < 7; i6++) {
            this.day[i6] = new CheckBox(this);
            this.day[i6].setText(stringArray[i6]);
            linearLayout.addView(this.day[i6]);
        }
        this.every.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.kira.smartalarm.AlarmEditActivity.1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z3) {
                AlarmEditActivity.this.m0lambda$onCreate$0$comkirasmartalarmAlarmEditActivity(compoundButton, z3);
            }
        });
        linearLayout.addView(t(getString(R.string.mode_title), 16, true));
        this.mode = new RadioGroup(this);
        String[] stringArray2 = getResources().getStringArray(R.array.mode_opts);
        for (int i7 = 0; i7 < 3; i7++) {
            RadioButton radioButton = new RadioButton(this);
            radioButton.setText(stringArray2[i7]);
            radioButton.setId(i7 + 100);
            this.mode.addView(radioButton);
        }
        linearLayout.addView(this.mode);
        linearLayout.addView(t(getString(R.string.diff_title), 16, true));
        this.diff = new RadioGroup(this);
        String[] stringArray3 = getResources().getStringArray(R.array.diff_opts);
        for (int i8 = 0; i8 < 3; i8++) {
            RadioButton radioButton2 = new RadioButton(this);
            radioButton2.setText(stringArray3[i8]);
            radioButton2.setId(i8 + 201);
            this.diff.addView(radioButton2);
        }
        linearLayout.addView(this.diff);
        String str = "";
        if (jSONObject != null) {
            i5 = jSONObject.optInt("h");
            i3 = jSONObject.optInt("m");
            i = jSONObject.optInt("days");
            i4 = jSONObject.optInt("mode");
            i2 = jSONObject.optInt("diff", 1);
            str = jSONObject.optString("label", "");
        } else {
            i = 127;
            i2 = 1;
            i3 = 0;
            i4 = 0;
            i5 = 7;
        }
        this.tp.setHour(i5);
        this.tp.setMinute(i3);
        this.label.setText(str);
        this.mode.check(i4 + 100);
        this.diff.check(i2 + 200);
        for (int i9 = 0; i9 < 7; i9++) {
            CheckBox checkBox2 = this.day[i9];
            if (((1 << i9) & i) != 0) {
                z = true;
            } else {
                z = false;
            }
            checkBox2.setChecked(z);
        }
        CheckBox checkBox3 = this.every;
        if (i != 127) {
            z2 = false;
        }
        checkBox3.setChecked(z2);
        Button button = new Button(this);
        button.setText(R.string.save);
        linearLayout.addView(button);
        Button button2 = new Button(this);
        button2.setText(R.string.test_btn);
        linearLayout.addView(button2);
        if (jSONObject != null) {
            Button button3 = new Button(this);
            button3.setText(R.string.delete_alarm);
            linearLayout.addView(button3);
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.AlarmEditActivity.2
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    AlarmEditActivity.this.m2lambda$onCreate$2$comkirasmartalarmAlarmEditActivity(view);
                }
            });
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.AlarmEditActivity.3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AlarmEditActivity.this.m3lambda$onCreate$3$comkirasmartalarmAlarmEditActivity(view);
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.AlarmEditActivity.4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AlarmEditActivity.this.m4lambda$onCreate$4$comkirasmartalarmAlarmEditActivity(view);
            }
        });
        setContentView(scrollView);
    }

    void m0lambda$onCreate$0$comkirasmartalarmAlarmEditActivity(CompoundButton compoundButton, boolean z) {
        if (compoundButton.isPressed()) {
            for (CheckBox checkBox : this.day) {
                checkBox.setChecked(z);
            }
        }
    }

    void m1lambda$onCreate$1$comkirasmartalarmAlarmEditActivity(DialogInterface dialogInterface, int i) {
        JSONObject jSONObject = Store.get(this, this.id);
        Store.delete(this, this.id);
        if (jSONObject != null) {
            Toast.makeText(this, "ar".equals(Loc.current(this)) ? "اتشال من التطبيق. لسه في ساعة الموبايل — شيله من هناك." : "Removed here. It is still in the phone clock - remove it there.", 1).show();
        }
        finish();
    }

    void m2lambda$onCreate$2$comkirasmartalarmAlarmEditActivity(View view) {
        new AlertDialog.Builder(this).setMessage(R.string.delete_confirm).setPositiveButton(R.string.delete_yes, new DialogInterface.OnClickListener() { // from class: com.kira.smartalarm.AlarmEditActivity.5
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                AlarmEditActivity.this.m1lambda$onCreate$1$comkirasmartalarmAlarmEditActivity(dialogInterface, i);
            }
        }).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).show();
    }

    void m3lambda$onCreate$3$comkirasmartalarmAlarmEditActivity(View view) {
        JSONObject build = build();
        if (build == null) {
            return;
        }
        Store.put(this, build);
        if (build.optBoolean("on")) {
            SysClock.set(this, build);
        }
        Toast.makeText(this, getString(R.string.saved), 0).show();
        if (build.optBoolean("on")) {
            final JSONObject saved = build;
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.kira.smartalarm.AlarmEditActivity.9
                @Override // java.lang.Runnable
                public final void run() {
                    long due = saved.optLong("next");
                    int st = SysClock.copyState(AlarmEditActivity.this, due);
                    String msg;
                    if (st == SysClock.C_VERIFIED) {
                        msg = "ar".equals(Loc.current(AlarmEditActivity.this)) ? "اتحفظ ✅ وساعة الموبايل سجّلته — هيرن حتى لو النظام قتل التطبيق" : "Saved ✅ and the phone clock holds it - it rings even if the system kills the app";
                    } else if (st == SysClock.C_HIDDEN) {
                        msg = "ar".equals(Loc.current(AlarmEditActivity.this)) ? "اتحفظ ✅ بس مش قادرين نتأكد من ساعة الموبايل دلوقتي (فيه منبه أقرب). بص على «فحص الجاهزية»" : "Saved ✅ but the phone clock copy cannot be checked right now (a nearer alarm hides it). See the readiness check";
                    } else {
                        msg = "ar".equals(Loc.current(AlarmEditActivity.this)) ? "اتحفظ ✅ بس ساعة الموبايل لسه مفيهاش المنبه — افتح «فحص الجاهزية» ودوس إصلاح" : "Saved ✅ but the phone clock still does not hold it - open the readiness check and tap Fix";
                    }
                    Toast.makeText(AlarmEditActivity.this, msg, 1).show();
                }
            }, 2600L);
        }
        finish();
    }

    void m4lambda$onCreate$4$comkirasmartalarmAlarmEditActivity(View view) {
        JSONObject build = build();
        if (build == null) {
            return;
        }
        Store.put(this, build);
        this.id = build.optLong("id");
        Store.setPend(this, build);
        Store.testIn(this, 10000L);
        Toast.makeText(this, R.string.saved_test, 1).show();
    }

    JSONObject build() {
        int i = 0;
        for (int i2 = 0; i2 < 7; i2++) {
            try {
                if (this.day[i2].isChecked()) {
                    i |= 1 << i2;
                }
            } catch (Exception e) {
                return null;
            }
        }
        JSONObject jSONObject = new JSONObject();
        long j = this.id;
        if (j > 0) {
            Store.get(this, j);
        }
        long j2 = this.id;
        if (j2 <= 0) {
            j2 = System.currentTimeMillis();
        }
        try {
            jSONObject.put("id", j2).put("h", this.tp.getHour()).put("m", this.tp.getMinute()).put("label", this.label.getText().toString().trim()).put("days", i).put("mode", this.mode.getCheckedRadioButtonId() - 100).put("diff", this.diff.getCheckedRadioButtonId() - 200).put("on", true).put("next", 0);
            return jSONObject;
        } catch (Exception e2) {
            return null;
        }
    }

    TextView t(String str, int i, boolean z) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setPadding(0, 16, 0, 8);
        if (z) {
            textView.setTypeface(null, 1);
        }
        return textView;
    }
}
