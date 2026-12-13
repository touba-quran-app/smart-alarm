package com.kira.smartalarm;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.kira.smartalarm.Leaderboard;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class LeaderboardActivity extends Activity {
    Button bStreak;
    Button bWeek;
    LinearLayout listBox;
    TextView status;
    String view = "streak";
    Handler h = new Handler(Looper.getMainLooper());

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

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        Leaderboard.retryOnce(this);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutDirection(3);
        scrollView.setBackgroundColor(-1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(40, 48, 40, 40);
        scrollView.addView(linearLayout);
        linearLayout.addView(tv(getString(R.string.lb_title), 26, -16777216, true));
        TextView tv = tv(getString(R.string.lb_sub), 14, -12303292, false);
        tv.setPadding(0, 8, 0, 20);
        linearLayout.addView(tv);
        if (Leaderboard.token(this) == null) {
            buildRegister(linearLayout);
        } else {
            buildBoard(linearLayout);
        }
        setContentView(scrollView);
    }

    void buildRegister(LinearLayout linearLayout) {
        TextView tv = tv(getString(R.string.reg_why), 15, -12303292, false);
        tv.setPadding(0, 0, 0, 16);
        linearLayout.addView(tv);
        EditText editText = new EditText(this);
        editText.setHint(R.string.nick_hint);
        editText.setTextSize(20.0f);
        editText.setGravity(17);
        editText.setSingleLine(true);
        linearLayout.addView(editText);
        Button button = new Button(this);
        button.setText(R.string.reg_btn);
        button.setTextSize(18.0f);
        linearLayout.addView(button);
        TextView tv2 = tv("", 14, Color.parseColor("#B71C1C"), false);
        tv2.setGravity(17);
        tv2.setPadding(0, 14, 0, 0);
        linearLayout.addView(tv2);
        button.setOnClickListener(new ViewOnClickListenerC0004AnonymousClass1(editText, tv2, button));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.kira.smartalarm.LeaderboardActivity$AnonymousClass1, reason: case insensitive filesystem */
    /* loaded from: classes.dex */
    public class ViewOnClickListenerC0004AnonymousClass1 implements View.OnClickListener {
        final TextView val$err;
        final EditText val$nick;
        final Button val$reg;

        ViewOnClickListenerC0004AnonymousClass1(EditText editText, TextView textView, Button button) {
            this.val$nick = editText;
            this.val$err = textView;
            this.val$reg = button;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            final String trim = this.val$nick.getText().toString().trim();
            if (trim.length() == 0) {
                this.val$err.setText(R.string.nick_empty);
                return;
            }
            this.val$reg.setEnabled(false);
            this.val$err.setText(R.string.registering);
            new Thread(new Runnable() { // from class: com.kira.smartalarm.LeaderboardActivity.AnonymousClass1.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Leaderboard.register(LeaderboardActivity.this, trim);
                        LeaderboardActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.LeaderboardActivity.AnonymousClass1.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                LeaderboardActivity.this.recreate();
                            }
                        });
                    } catch (Leaderboard.ApiException e) {
                        LeaderboardActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.LeaderboardActivity.AnonymousClass1.1.2
                            @Override // java.lang.Runnable
                            public void run() {
                                LeaderboardActivity leaderboardActivity;
                                int i;
                                ViewOnClickListenerC0004AnonymousClass1.this.val$reg.setEnabled(true);
                                TextView textView = ViewOnClickListenerC0004AnonymousClass1.this.val$err;
                                if (e.code == 400) {
                                    leaderboardActivity = LeaderboardActivity.this;
                                    i = R.string.reg_bad_name;
                                } else {
                                    leaderboardActivity = LeaderboardActivity.this;
                                    i = R.string.reg_rejected;
                                }
                                textView.setText(leaderboardActivity.getString(i));
                            }
                        });
                    } catch (Exception e2) {
                        LeaderboardActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.LeaderboardActivity.AnonymousClass1.1.3
                            @Override // java.lang.Runnable
                            public void run() {
                                ViewOnClickListenerC0004AnonymousClass1.this.val$reg.setEnabled(true);
                                ViewOnClickListenerC0004AnonymousClass1.this.val$err.setText(R.string.no_server);
                            }
                        });
                    }
                }
            }).start();
        }
    }

    void buildBoard(LinearLayout linearLayout) {
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        Button button = new Button(this);
        this.bStreak = button;
        button.setText(R.string.tab_streak);
        Button button2 = new Button(this);
        this.bWeek = button2;
        button2.setText(R.string.tab_week);
        linearLayout2.addView(this.bStreak, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout2.addView(this.bWeek, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout.addView(linearLayout2);
        this.bStreak.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.LeaderboardActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                LeaderboardActivity.this.view = "streak";
                LeaderboardActivity.this.load();
            }
        });
        this.bWeek.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.LeaderboardActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                LeaderboardActivity.this.view = "fastest_week";
                LeaderboardActivity.this.load();
            }
        });
        Button button3 = new Button(this);
        button3.setText(R.string.refresh);
        linearLayout.addView(button3);
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.LeaderboardActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                LeaderboardActivity.this.load();
            }
        });
        TextView tv = tv("", 15, -12303292, false);
        this.status = tv;
        tv.setGravity(17);
        this.status.setPadding(0, 20, 0, 12);
        linearLayout.addView(this.status);
        LinearLayout linearLayout3 = new LinearLayout(this);
        this.listBox = linearLayout3;
        linearLayout3.setOrientation(1);
        linearLayout.addView(this.listBox);
        load();
    }

    void load() {
        this.status.setText(R.string.loading);
        this.listBox.removeAllViews();
        this.bStreak.setAlpha(this.view.equals("streak") ? 1.0f : 0.55f);
        this.bWeek.setAlpha(this.view.equals("fastest_week") ? 1.0f : 0.55f);
        final String str = this.view;
        new Thread(new Runnable() { // from class: com.kira.smartalarm.LeaderboardActivity.4
            @Override // java.lang.Runnable
            public void run() {
                try {
                    final JSONArray jSONArray = Leaderboard.top(LeaderboardActivity.this, str).getJSONArray("entries");
                    LeaderboardActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.LeaderboardActivity.4.1
                        @Override // java.lang.Runnable
                        public void run() {
                            LeaderboardActivity.this.showEntries(str, jSONArray);
                        }
                    });
                } catch (Exception e) {
                    LeaderboardActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.LeaderboardActivity.4.2
                        @Override // java.lang.Runnable
                        public void run() {
                            LeaderboardActivity.this.status.setText(LeaderboardActivity.this.getString(R.string.no_server_x, new Object[]{e.getClass().getSimpleName()}));
                        }
                    });
                }
            }
        }).start();
    }

    void showEntries(String str, JSONArray jSONArray) {
        this.listBox.removeAllViews();
        String nick = Leaderboard.nick(this);
        if (jSONArray.length() == 0) {
            this.status.setText(R.string.empty_lb);
            return;
        }
        this.status.setText(getString(str.equals("streak") ? R.string.streak_header : R.string.week_header));
        for (int i = 0; i < jSONArray.length(); i++) {
            JSONObject optJSONObject = jSONArray.optJSONObject(i);
            if (optJSONObject != null) {
                String optString = optJSONObject.optString("nickname");
                boolean z = nick != null && optString.equals(nick);
                TextView tv = tv((i + 1) + ".  " + optString + (z ? " " + getString(R.string.you) : "") + "  —  " + (str.equals("streak") ? getString(R.string.days_count, new Object[]{Integer.valueOf(optJSONObject.optInt("streak"))}) : getString(R.string.secs, new Object[]{Double.valueOf(optJSONObject.optLong("week_best_ms") / 1000.0d)})), 18, -16777216, z);
                tv.setPadding(24, 18, 24, 18);
                tv.setBackgroundColor(Color.parseColor(z ? "#FFF59D" : i % 2 == 0 ? "#F1F3F5" : "#FFFFFF"));
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.setMargins(0, 0, 0, 6);
                tv.setLayoutParams(layoutParams);
                this.listBox.addView(tv);
            }
        }
    }
}
