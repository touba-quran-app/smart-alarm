package com.kira.smartalarm;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.kira.smartalarm.Leaderboard;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class RoomActivity extends Activity {
    EditText in;
    LinearLayout msgBox;
    ScrollView scroll;
    Button send;
    TextView status;
    Handler h = new Handler(Looper.getMainLooper());
    long lastId = 0;
    boolean chatOn = false;
    Runnable poll = new Runnable() { // from class: com.kira.smartalarm.RoomActivity.1
        @Override // java.lang.Runnable
        public void run() {
            RoomActivity.this.load();
            RoomActivity.this.h.postDelayed(this, 8000L);
        }
    };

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
        if (Store.p(this).getBoolean("room_rules_ok", false)) {
            if (Leaderboard.token(this) != null) {
                buildChat();
                return;
            } else {
                showRegister();
                return;
            }
        }
        showRules();
    }

    void next() {
        if (Leaderboard.token(this) == null) {
            showRegister();
        } else {
            buildChat();
        }
    }

    void showRules() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutDirection(3);
        scrollView.setBackgroundColor(-1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(40, 48, 40, 40);
        scrollView.addView(linearLayout);
        linearLayout.addView(tv(getString(R.string.room_title), 26, -16777216, true));
        TextView tv = tv(getString(R.string.room_rules), 16, -12303292, false);
        tv.setPadding(0, 16, 0, 24);
        linearLayout.addView(tv);
        Button button = new Button(this);
        button.setText(R.string.ok);
        button.setTextSize(18.0f);
        linearLayout.addView(button);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.RoomActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Store.p(RoomActivity.this).edit().putBoolean("room_rules_ok", true).commit();
                RoomActivity.this.next();
            }
        });
        setContentView(scrollView);
    }

    void showRegister() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutDirection(3);
        scrollView.setBackgroundColor(-1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(40, 48, 40, 40);
        scrollView.addView(linearLayout);
        linearLayout.addView(tv(getString(R.string.room_title), 26, -16777216, true));
        TextView tv = tv(getString(R.string.room_reg_why), 15, -12303292, false);
        tv.setPadding(0, 16, 0, 16);
        linearLayout.addView(tv);
        EditText editText = new EditText(this);
        editText.setHint(R.string.room_nick_hint);
        editText.setTextSize(20.0f);
        editText.setGravity(17);
        editText.setSingleLine(true);
        linearLayout.addView(editText);
        Button button = new Button(this);
        button.setText(R.string.room_reg_btn);
        button.setTextSize(18.0f);
        linearLayout.addView(button);
        TextView tv2 = tv("", 14, Color.parseColor("#B71C1C"), false);
        tv2.setGravity(17);
        tv2.setPadding(0, 14, 0, 0);
        linearLayout.addView(tv2);
        button.setOnClickListener(new ViewOnClickListenerC0005AnonymousClass3(editText, tv2, button));
        setContentView(scrollView);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.kira.smartalarm.RoomActivity$AnonymousClass3, reason: case insensitive filesystem */
    /* loaded from: classes.dex */
    public class ViewOnClickListenerC0005AnonymousClass3 implements View.OnClickListener {
        final TextView val$err;
        final EditText val$nick;
        final Button val$reg;

        ViewOnClickListenerC0005AnonymousClass3(EditText editText, TextView textView, Button button) {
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
            new Thread(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.AnonymousClass3.1
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        Leaderboard.register(RoomActivity.this, trim);
                        RoomActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.AnonymousClass3.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                RoomActivity.this.next();
                            }
                        });
                    } catch (Leaderboard.ApiException e) {
                        RoomActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.AnonymousClass3.1.2
                            @Override // java.lang.Runnable
                            public void run() {
                                RoomActivity roomActivity;
                                int i;
                                ViewOnClickListenerC0005AnonymousClass3.this.val$reg.setEnabled(true);
                                TextView textView = ViewOnClickListenerC0005AnonymousClass3.this.val$err;
                                if (e.code == 400) {
                                    roomActivity = RoomActivity.this;
                                    i = R.string.reg_bad_name;
                                } else {
                                    roomActivity = RoomActivity.this;
                                    i = R.string.reg_rejected;
                                }
                                textView.setText(roomActivity.getString(i));
                            }
                        });
                    } catch (Exception e2) {
                        RoomActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.AnonymousClass3.1.3
                            @Override // java.lang.Runnable
                            public void run() {
                                ViewOnClickListenerC0005AnonymousClass3.this.val$reg.setEnabled(true);
                                ViewOnClickListenerC0005AnonymousClass3.this.val$err.setText(R.string.no_server);
                            }
                        });
                    }
                }
            }).start();
        }
    }

    void buildChat() {
        this.chatOn = true;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setLayoutDirection(3);
        linearLayout.setPadding(24, 24, 24, 16);
        linearLayout.setBackgroundColor(-1);
        linearLayout.addView(tv(getString(R.string.room_title), 20, -16777216, true));
        TextView tv = tv("", 13, Color.parseColor("#B71C1C"), false);
        this.status = tv;
        tv.setGravity(17);
        linearLayout.addView(this.status);
        this.scroll = new ScrollView(this);
        LinearLayout linearLayout2 = new LinearLayout(this);
        this.msgBox = linearLayout2;
        linearLayout2.setOrientation(1);
        this.msgBox.setPadding(0, 8, 0, 8);
        this.scroll.addView(this.msgBox);
        linearLayout.addView(this.scroll, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(0);
        EditText editText = new EditText(this);
        this.in = editText;
        editText.setHint(R.string.msg_hint);
        this.in.setTextSize(16.0f);
        this.in.setSingleLine(true);
        this.in.setImeOptions(4);
        this.in.setOnEditorActionListener(new TextView.OnEditorActionListener() { // from class: com.kira.smartalarm.RoomActivity.3
            @Override // android.widget.TextView.OnEditorActionListener
            public boolean onEditorAction(TextView textView, int i, KeyEvent keyEvent) {
                if (i != 4) {
                    return false;
                }
                RoomActivity.this.doSend();
                return true;
            }
        });
        linearLayout3.addView(this.in, new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button button = new Button(this);
        this.send = button;
        button.setText(R.string.send);
        linearLayout3.addView(this.send);
        this.send.setOnClickListener(new View.OnClickListener() { // from class: com.kira.smartalarm.RoomActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                RoomActivity.this.doSend();
            }
        });
        linearLayout.addView(linearLayout3);
        setContentView(linearLayout);
        load();
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        if (this.chatOn) {
            this.h.removeCallbacks(this.poll);
            this.h.postDelayed(this.poll, 8000L);
        }
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.h.removeCallbacks(this.poll);
    }

    void load() {
        if (this.chatOn) {
            new Thread(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.5
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        final JSONArray jSONArray = Leaderboard.roomGet(RoomActivity.this.lastId).getJSONArray("messages");
                        RoomActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.5.1
                            @Override // java.lang.Runnable
                            public void run() {
                                RoomActivity.this.append(jSONArray);
                            }
                        });
                    } catch (Exception e) {
                        RoomActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.5.2
                            @Override // java.lang.Runnable
                            public void run() {
                                if (RoomActivity.this.status != null) {
                                    RoomActivity.this.status.setText(RoomActivity.this.getString(R.string.no_server_x, new Object[]{e.getClass().getSimpleName()}));
                                }
                            }
                        });
                    }
                }
            }).start();
        }
    }

    void append(JSONArray jSONArray) {
        TextView textView;
        TextView textView2;
        boolean z;
        if (this.msgBox == null) {
            return;
        }
        String nick = Leaderboard.nick(this);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm");
        int i = 0;
        while (true) {
            if (i >= jSONArray.length()) {
                break;
            }
            JSONObject optJSONObject = jSONArray.optJSONObject(i);
            if (optJSONObject != null) {
                long optLong = optJSONObject.optLong("id");
                if (optLong > this.lastId) {
                    this.lastId = optLong;
                }
                String optString = optJSONObject.optString("nickname");
                if (nick == null || !optString.equals(nick)) {
                    z = false;
                } else {
                    z = true;
                }
                LinearLayout linearLayout = new LinearLayout(this);
                linearLayout.setOrientation(1);
                linearLayout.setPadding(20, 14, 20, 14);
                linearLayout.setBackgroundColor(Color.parseColor(z ? "#E3F2FD" : "#F1F3F5"));
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.setMargins(0, 0, 0, 10);
                linearLayout.setLayoutParams(layoutParams);
                linearLayout.addView(tv(optString + (z ? getString(R.string.you) : "") + "  ·  " + simpleDateFormat.format(new Date(optJSONObject.optLong("ts"))), 12, -7829368, z));
                TextView tv = tv(optJSONObject.optString("body"), 16, -16777216, false);
                tv.setPadding(0, 4, 0, 0);
                linearLayout.addView(tv);
                if (!z) {
                    linearLayout.setOnLongClickListener(new ViewOnLongClickListenerC0006AnonymousClass7(optLong));
                }
                this.msgBox.addView(linearLayout);
            }
            i++;
        }
        if (jSONArray.length() > 0 && (textView2 = this.status) != null) {
            textView2.setText("");
        }
        if (jSONArray.length() > 0) {
            this.scroll.post(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.6
                @Override // java.lang.Runnable
                public void run() {
                    RoomActivity.this.scroll.fullScroll(130);
                }
            });
        }
        if (this.lastId == 0 && jSONArray.length() == 0 && (textView = this.status) != null && textView.getText().length() == 0) {
            this.status.setText(R.string.no_msgs);
            this.status.setTextSize(16.0f);
            this.status.setTextColor(Color.parseColor("#444444"));
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.kira.smartalarm.RoomActivity$AnonymousClass7, reason: case insensitive filesystem */
    /* loaded from: classes.dex */
    public class ViewOnLongClickListenerC0006AnonymousClass7 implements View.OnLongClickListener {
        final long val$id;

        ViewOnLongClickListenerC0006AnonymousClass7(long j) {
            this.val$id = j;
        }

        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View view) {
            AlertDialog.Builder message = new AlertDialog.Builder(RoomActivity.this).setMessage(R.string.report_q);
            final long j = this.val$id;
            message.setPositiveButton(R.string.report_yes, new DialogInterface.OnClickListener() { // from class: com.kira.smartalarm.RoomActivity.AnonymousClass7.1
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    ViewOnLongClickListenerC0006AnonymousClass7.this.m34lambda$onLongClick$0$comkirasmartalarmRoomActivity$7(j, dialogInterface, i);
                }
            }).setNegativeButton(R.string.no, (DialogInterface.OnClickListener) null).show();
            return true;
        }

        void m34lambda$onLongClick$0$comkirasmartalarmRoomActivity$7(long j, DialogInterface dialogInterface, int i) {
            RoomActivity.this.report(j);
        }
    }

    void report(final long j) {
        new Thread(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.7
            @Override // java.lang.Runnable
            public void run() {
                final boolean report = Leaderboard.report(RoomActivity.this, j);
                RoomActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.7.1
                    @Override // java.lang.Runnable
                    public void run() {
                        RoomActivity roomActivity;
                        int i;
                        RoomActivity roomActivity2 = RoomActivity.this;
                        if (report) {
                            roomActivity = RoomActivity.this;
                            i = R.string.report_ok;
                        } else {
                            roomActivity = RoomActivity.this;
                            i = R.string.no_server;
                        }
                        Toast.makeText(roomActivity2, roomActivity.getString(i), 0).show();
                    }
                });
            }
        }).start();
    }

    void doSend() {
        EditText editText = this.in;
        if (editText == null || this.send == null) {
            return;
        }
        final String trim = editText.getText().toString().trim();
        if (trim.length() == 0) {
            return;
        }
        this.send.setEnabled(false);
        new Thread(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.8
            @Override // java.lang.Runnable
            public void run() {
                try {
                    Leaderboard.roomSend(RoomActivity.this, trim);
                    RoomActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.8.1
                        @Override // java.lang.Runnable
                        public void run() {
                            RoomActivity.this.in.setText("");
                            RoomActivity.this.send.setEnabled(true);
                            RoomActivity.this.status.setText("");
                            RoomActivity.this.load();
                        }
                    });
                } catch (Leaderboard.ApiException e) {
                    RoomActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.8.2
                        @Override // java.lang.Runnable
                        public void run() {
                            RoomActivity.this.send.setEnabled(true);
                            if (e.code != 429) {
                                if (e.code != 400) {
                                    RoomActivity.this.status.setText(R.string.server_rejected);
                                    return;
                                } else {
                                    RoomActivity.this.status.setText(R.string.msg_rejected);
                                    return;
                                }
                            }
                            RoomActivity.this.status.setText(R.string.slow_down);
                        }
                    });
                } catch (Exception e2) {
                    RoomActivity.this.h.post(new Runnable() { // from class: com.kira.smartalarm.RoomActivity.8.3
                        @Override // java.lang.Runnable
                        public void run() {
                            RoomActivity.this.send.setEnabled(true);
                            RoomActivity.this.status.setText(RoomActivity.this.getString(R.string.no_server_x, new Object[]{e2.getClass().getSimpleName()}));
                        }
                    });
                }
            }
        }).start();
    }
}
