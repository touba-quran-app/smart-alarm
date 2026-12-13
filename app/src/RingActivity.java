package com.kira.smartalarm;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Random;

/* loaded from: classes.dex */
public class RingActivity extends Activity implements SensorEventListener {
    static boolean visible = false;
    int diff;
    EditText in;
    int mode;
    Button ok;
    TextView prog;
    TextView q;
    LinearLayout root;
    SensorManager sm;
    int stage;
    TextView title;
    long lastShake = 0;
    long ringStart = 0;
    int shakes = 0;
    int mathDone = 0;
    int answer = 0;
    Random r = new Random();

    @Override // android.app.Activity, android.view.ContextThemeWrapper, android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(Loc.apply(context));
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }
        getWindow().addFlags(4194432);
        this.mode = Store.p(this).getInt("pend_mode", 0);
        this.diff = Store.p(this).getInt("pend_diff", 1);
        long j = Store.p(this).getLong("ring_start", 0L);
        this.ringStart = j;
        if (j == 0) {
            this.ringStart = System.currentTimeMillis();
            Store.p(this).edit().putLong("ring_start", this.ringStart).commit();
        }
        this.stage = this.mode == 1 ? 1 : 0;
        LinearLayout linearLayout = new LinearLayout(this);
        this.root = linearLayout;
        linearLayout.setOrientation(1);
        this.root.setGravity(17);
        this.root.setBackgroundColor(Color.parseColor("#B71C1C"));
        this.root.setPadding(48, 48, 48, 48);
        this.root.setLayoutDirection(3);
        String string = Store.p(this).getString("pend_label", "");
        this.title = tv(26, getString(R.string.ring_title) + (string.length() > 0 ? "\n" + string : ""));
        this.q = tv(48, "");
        this.prog = tv(20, "");
        EditText editText = new EditText(this);
        this.in = editText;
        editText.setInputType(4098);
        this.in.setTextSize(32.0f);
        this.in.setGravity(17);
        this.in.setTextColor(-1);
        this.in.setHintTextColor(-3355444);
        this.in.setHint(R.string.answer_hint);
        Button button = new Button(this);
        this.ok = button;
        button.setText(R.string.confirm);
        this.ok.setTextSize(22.0f);
        this.ok.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.RingActivity.1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                RingActivity.this.m31lambda$onCreate$0$comkirasmartalarmRingActivity(view);
            }
        });
        this.in.setSingleLine(true);
        this.in.setImeOptions(6);
        this.in.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.kira.smartalarm.RingActivity.2
            @Override // android.widget.TextView.OnEditorActionListener
            public final boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                return RingActivity.this.m32lambda$onCreate$1$comkirasmartalarmRingActivity(textView, i, keyEvent);
            }
        });
        this.root.addView(this.title);
        this.root.addView(this.q);
        this.root.addView(this.prog);
        this.root.addView(this.in);
        this.root.addView(this.ok);
        setContentView(this.root);
        this.sm = (SensorManager) getSystemService("sensor");
        try {
            if (((ActivityManager) getSystemService("activity")).getLockTaskModeState() == 0) {
                startLockTask();
            }
        } catch (Exception e) {
        }
        hideBars();
        startStage();
    }

    void m31lambda$onCreate$0$comkirasmartalarmRingActivity(View view) {
        check();
    }

    boolean m32lambda$onCreate$1$comkirasmartalarmRingActivity(TextView textView, int i, KeyEvent keyEvent) {
        boolean z = keyEvent != null && keyEvent.getKeyCode() == 66;
        if (i == 6 || (z && keyEvent.getAction() == 0)) {
            check();
            return true;
        }
        return z;
    }

    TextView tv(int i, String str) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(i);
        textView.setTextColor(-1);
        textView.setGravity(17);
        textView.setPadding(0, 24, 0, 24);
        return textView;
    }

    void startStage() {
        if (this.stage != 0) {
            this.in.setVisibility(8);
            this.ok.setVisibility(8);
            this.q.setText("🏋️");
            updateShake();
            Sensor defaultSensor = this.sm.getDefaultSensor(1);
            if (defaultSensor == null) {
                this.title.setText(R.string.no_sensor);
                this.stage = 0;
                startStage();
                return;
            }
            this.sm.registerListener(this, defaultSensor, 1);
            return;
        }
        this.in.setVisibility(0);
        this.ok.setVisibility(0);
        next();
    }

    void next() {
        String str;
        int i = this.diff;
        if (i == 1) {
            int nextInt = this.r.nextInt(90) + 10;
            int nextInt2 = this.r.nextInt(90) + 10;
            this.answer = nextInt + nextInt2;
            str = nextInt + " + " + nextInt2;
        } else if (i == 2) {
            int nextInt3 = this.r.nextInt(11) + 2;
            int nextInt4 = this.r.nextInt(11) + 2;
            int nextInt5 = this.r.nextInt(50) + 1;
            this.answer = (nextInt3 * nextInt4) + nextInt5;
            str = nextInt3 + " × " + nextInt4 + " + " + nextInt5;
        } else {
            int nextInt6 = this.r.nextInt(19) + 11;
            int nextInt7 = this.r.nextInt(9) + 3;
            int nextInt8 = this.r.nextInt(90) + 10;
            this.answer = (nextInt6 * nextInt7) - nextInt8;
            str = nextInt6 + " × " + nextInt7 + " − " + nextInt8;
        }
        this.q.setText(str + getString(R.string.equals_q));
        this.in.setText("");
        this.prog.setText(getString(R.string.q_progress, new Object[]{Integer.valueOf(this.mathDone + 1), 3}));
    }

    void check() {
        try {
            if (Integer.parseInt(this.in.getText().toString().trim()) != this.answer) {
                Toast.makeText(this, R.string.wrong, 0).show();
            } else {
                int i = this.mathDone + 1;
                this.mathDone = i;
                if (i >= 3) {
                    if (this.mode != 2) {
                        finishAlarm();
                        return;
                    } else {
                        this.stage = 1;
                        startStage();
                        return;
                    }
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, R.string.type_number, 0).show();
        }
        next();
    }

    void updateShake() {
        this.prog.setText(getString(R.string.shake_progress, new Object[]{Integer.valueOf(this.shakes), 30}));
    }

    @Override // android.hardware.SensorEventListener
    public void onSensorChanged(SensorEvent sensorEvent) {
        if (this.stage != 1) {
            return;
        }
        double sqrt = Math.sqrt((sensorEvent.values[0] * sensorEvent.values[0]) + (sensorEvent.values[1] * sensorEvent.values[1]) + (sensorEvent.values[2] * sensorEvent.values[2]));
        long elapsedRealtime = SystemClock.elapsedRealtime();
        if (Math.abs(sqrt - 9.81d) > 12.0d && elapsedRealtime - this.lastShake > 350) {
            this.lastShake = elapsedRealtime;
            this.shakes++;
            updateShake();
            if (this.shakes >= 30) {
                this.sm.unregisterListener(this);
                finishAlarm();
            }
        }
    }

    @Override // android.hardware.SensorEventListener
    public void onAccuracyChanged(Sensor sensor, int i) {
    }

    void finishAlarm() {
        Store.setPending(this, false);
        Store.cancelResume(this);
        ((NotificationManager) getSystemService("notification")).cancel(8);
        try {
            if (((ActivityManager) getSystemService("activity")).getLockTaskModeState() != 0) {
                stopLockTask();
            }
        } catch (Exception e) {
        }
        stopService(new Intent(this, (Class<?>) AlarmService.class));
        long currentTimeMillis = System.currentTimeMillis() - this.ringStart;
        Store.p(this).edit().remove("ring_start").commit();
        if (currentTimeMillis >= 1500 && currentTimeMillis < 3600000) {
            Leaderboard.submitAsync(this, currentTimeMillis);
        }
        Toast.makeText(this, R.string.woke, 1).show();
        finishAndRemoveTask();
    }

    void hideBars() {
        try {
            getWindow().getDecorView().setSystemUiVisibility(4358);
        } catch (Exception e) {
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean z) {
        super.onWindowFocusChanged(z);
        if (z) {
            hideBars();
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        visible = true;
        hideBars();
    }

    @Override // android.app.Activity
    protected void onPause() {
        visible = false;
        super.onPause();
        if (!isFinishing() && Store.pending(this)) {
            Store.log(this, "ring screen went to the back while ringing -> bringing it back");
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.kira.smartalarm.RingActivity.3
                @Override // java.lang.Runnable
                public void run() {
                    if (!RingActivity.this.isFinishing() && Store.pending(RingActivity.this)) {
                        Ring.show(RingActivity.this);
                    }
                }
            }, 900L);
        }
    }

    @Override // android.app.Activity
    public void onBackPressed() {
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        SensorManager sensorManager = this.sm;
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
        super.onDestroy();
    }

    @Override // android.app.Activity
    protected void onUserLeaveHint() {
        if (AlarmService.ringing) {
            final Intent addFlags = new Intent(this, (Class<?>) RingActivity.class).addFlags(268566528);
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.kira.smartalarm.RingActivity.4
                @Override // java.lang.Runnable
                public final void run() {
                    RingActivity.this.m33lambda$onUserLeaveHint$2$comkirasmartalarmRingActivity(addFlags);
                }
            }, 1500L);
        }
    }

    void m33lambda$onUserLeaveHint$2$comkirasmartalarmRingActivity(Intent intent) {
        if (AlarmService.ringing) {
            try {
                startActivity(intent);
            } catch (Exception e) {
            }
        }
    }
}
