package com.kira.smartalarm;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/* loaded from: classes.dex */
public class SetupActivity extends Activity {
    Button go;
    TextView missing;
    boolean strong;
    TextView[] st = new TextView[3];
    Button[] bt = new Button[3];

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean done(Context context) {
        return Store.p(context).getBoolean("setup_done", false);
    }

    static boolean batteryOk(Context context) {
        try {
            return ((PowerManager) context.getSystemService("power")).isIgnoringBatteryOptimizations(context.getPackageName());
        } catch (Exception e) {
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean pinOk(Context context) {
        try {
            if (Settings.System.getInt(context.getContentResolver(), "lock_to_app_enabled", 0) == 1) {
                return true;
            }
        } catch (Exception e) {
        }
        try {
            if (Settings.Secure.getInt(context.getContentResolver(), "lock_to_app_enabled", 0) == 1) {
                return true;
            }
        } catch (Exception e2) {
        }
        return Settings.Global.getInt(context.getContentResolver(), "lock_to_app_enabled", 0) == 1;
    }

    static boolean guardOk(Context context) {
        try {
            for (AccessibilityServiceInfo accessibilityServiceInfo : ((AccessibilityManager) context.getSystemService("accessibility")).getEnabledAccessibilityServiceList(-1)) {
                if (accessibilityServiceInfo.getId() != null && accessibilityServiceInfo.getId().startsWith(context.getPackageName() + "/")) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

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

    LinearLayout card(int i, String str, String str2, String str3, boolean z) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(32, 28, 32, 28);
        linearLayout.setBackgroundColor(Color.parseColor("#F1F3F5"));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.setMargins(0, 0, 0, 24);
        linearLayout.setLayoutParams(layoutParams);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setGravity(16);
        linearLayout2.addView(tv(str + getString(z ? R.string.opt : R.string.req), 17, -16777216, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.st[i] = tv("", 22, Color.parseColor("#2E7D32"), true);
        linearLayout2.addView(this.st[i]);
        linearLayout.addView(linearLayout2);
        TextView tv = tv(str2, 14, -12303292, false);
        tv.setPadding(0, 10, 0, 12);
        linearLayout.addView(tv);
        this.bt[i] = new Button(this);
        this.bt[i].setText(str3);
        linearLayout.addView(this.bt[i]);
        return linearLayout;
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        try {
            Class.forName("com.kira.smartalarm.PowerGuardService");
            this.strong = true;
        } catch (Exception e) {
        }
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutDirection(3);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(40, 48, 40, 40);
        scrollView.addView(linearLayout);
        linearLayout.addView(tv(getString(R.string.setup_title), 26, -16777216, true));
        TextView tv = tv(getString(this.strong ? R.string.intro3 : R.string.intro2), 15, -12303292, false);
        tv.setPadding(0, 8, 0, 24);
        linearLayout.addView(tv);
        linearLayout.addView(card(0, getString(R.string.card1_t), getString(R.string.card1_w), getString(R.string.card1_b), false));
        linearLayout.addView(card(1, getString(R.string.card2_t), getString(R.string.card2_w), getString(R.string.card2_b), false));
        if (this.strong) {
            linearLayout.addView(card(2, getString(R.string.card3_t), getString(R.string.card3_w), getString(R.string.card3_b), false));
        }
        Button button = new Button(this);
        this.go = button;
        button.setText(R.string.go);
        this.go.setTextSize(20.0f);
        linearLayout.addView(this.go);
        TextView tv2 = tv("", 14, Color.parseColor("#B71C1C"), false);
        this.missing = tv2;
        tv2.setPadding(0, 14, 0, 8);
        this.missing.setGravity(17);
        linearLayout.addView(this.missing);
        this.bt[0].setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.SetupActivity.1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SetupActivity.this.m35lambda$onCreate$0$comkirasmartalarmSetupActivity(view);
            }
        });
        this.bt[1].setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.SetupActivity.2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SetupActivity.this.m36lambda$onCreate$1$comkirasmartalarmSetupActivity(view);
            }
        });
        if (this.strong) {
            this.bt[2].setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.SetupActivity.3
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    SetupActivity.this.m37lambda$onCreate$2$comkirasmartalarmSetupActivity(view);
                }
            });
        }
        this.go.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.SetupActivity.4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SetupActivity.this.m38lambda$onCreate$3$comkirasmartalarmSetupActivity(view);
            }
        });
        setContentView(scrollView);
    }

    void m35lambda$onCreate$0$comkirasmartalarmSetupActivity(View view) {
        try {
            startActivity(new Intent("android.settings.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS", Uri.parse("package:" + getPackageName())));
        } catch (Exception e) {
            try {
                startActivity(new Intent("android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS"));
            } catch (Exception e2) {
            }
        }
    }

    void m36lambda$onCreate$1$comkirasmartalarmSetupActivity(View view) {
        try {
            startActivity(new Intent("android.settings.SECURITY_SETTINGS"));
        } catch (Exception e) {
            try {
                startActivity(new Intent("android.settings.SETTINGS"));
            } catch (Exception e2) {
            }
        }
    }

    void m37lambda$onCreate$2$comkirasmartalarmSetupActivity(View view) {
        try {
            startActivity(new Intent("android.settings.ACCESSIBILITY_SETTINGS"));
        } catch (Exception e) {
        }
    }

    void m38lambda$onCreate$3$comkirasmartalarmSetupActivity(View view) {
        if (allOk()) {
            finishSetup();
        }
    }

    boolean allOk() {
        return batteryOk(this) && pinOk(this) && (!this.strong || guardOk(this));
    }

    void finishSetup() {
        Store.p(this).edit().putBoolean("setup_done", true).commit();
        if (isTaskRoot() || getIntent().getBooleanExtra("first", false)) {
            startActivity(new Intent(this, (Class<?>) MainActivity.class));
        }
        finish();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        boolean[] zArr = new boolean[3];
        zArr[0] = batteryOk(this);
        zArr[1] = pinOk(this);
        zArr[2] = this.strong && guardOk(this);
        for (int i = 0; i < 3; i++) {
            TextView textView = this.st[i];
            if (textView != null) {
                textView.setText(zArr[i] ? "✅" : "⬜");
                this.bt[i].setEnabled(true);
            }
        }
        boolean allOk = allOk();
        this.go.setEnabled(allOk);
        this.go.setAlpha(allOk ? 1.0f : 0.45f);
        this.go.setBackgroundColor(Color.parseColor(allOk ? "#1B5E20" : "#9E9E9E"));
        this.go.setTextColor(-1);
        if (allOk) {
            this.missing.setText("");
            return;
        }
        String str = !zArr[0] ? "" + getString(R.string.m_battery) : "";
        if (!zArr[1]) {
            str = str + (str.isEmpty() ? "" : "، ") + getString(R.string.m_pin);
        }
        if (this.strong && !zArr[2]) {
            str = str + (str.isEmpty() ? "" : "، ") + getString(R.string.m_guard);
        }
        this.missing.setText(getString(R.string.missing_prefix) + str + getString(R.string.missing_suffix));
    }
}
