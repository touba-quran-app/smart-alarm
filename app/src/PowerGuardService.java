package com.kira.smartalarm;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Iterator;
import java.util.Locale;

/* loaded from: classes.dex */
public class PowerGuardService extends AccessibilityService {
    static final String[] KEYS = {"power off", "poweroff", "restart", "reboot", "shut down", "shutdown", "emergency", "إيقاف التشغيل", "ايقاف التشغيل", "إعادة التشغيل", "اعادة التشغيل", "إعادة تشغيل", "إغلاق", "إطفاء"};
    long last = 0;
    Handler h = new Handler(Looper.getMainLooper());
    Runnable beat = new Runnable() { // from class: com.kira.smartalarm.PowerGuardService.1
        @Override // java.lang.Runnable
        public void run() {
            try {
                if (Store.anyOn(PowerGuardService.this)) {
                    if (!Store.pending(PowerGuardService.this) && Store.ringDueNow(PowerGuardService.this, 120000L)) {
                        Store.log(PowerGuardService.this, "guard watchdog: an alarm was due -> ringing it");
                        AlarmReceiver.start(PowerGuardService.this);
                        Store.scheduleMaster(PowerGuardService.this);
                    }
                    if (Store.regState(PowerGuardService.this) == 0) {
                        Store.log(PowerGuardService.this, "guard watchdog: alarm was missing from the system -> re-registering");
                        Store.scheduleMaster(PowerGuardService.this);
                    }
                }
            } catch (Throwable th) {
            }
            PowerGuardService.this.h.postDelayed(this, 20000L);
        }
    };

    @Override // android.accessibilityservice.AccessibilityService
    protected void onServiceConnected() {
        super.onServiceConnected();
        try {
            this.h.removeCallbacks(this.beat);
            this.h.post(this.beat);
        } catch (Throwable th) {
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.h.removeCallbacks(this.beat);
        super.onDestroy();
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        if (Store.pending(this)) {
            CharSequence packageName = accessibilityEvent.getPackageName();
            String charSequence = packageName == null ? "" : packageName.toString();
            if (charSequence.equals(getPackageName())) {
                return;
            }
            boolean z = charSequence.contains("systemui") || charSequence.equals("android");
            long currentTimeMillis = System.currentTimeMillis();
            if (z) {
                if (looksLikePowerMenu(accessibilityEvent)) {
                    performGlobalAction(1);
                    performGlobalAction(1);
                    bring(currentTimeMillis, true);
                    return;
                }
                return;
            }
            bring(currentTimeMillis, false);
        }
    }

    boolean looksLikePowerMenu(AccessibilityEvent accessibilityEvent) {
        CharSequence className = accessibilityEvent.getClassName();
        String lowerCase = className == null ? "" : className.toString().toLowerCase(Locale.ROOT);
        if (lowerCase.contains("globalactions") || lowerCase.contains("poweroff") || lowerCase.contains("shutdown") || lowerCase.contains("powermenu") || lowerCase.contains("reboot")) {
            return true;
        }
        Iterator<CharSequence> it = accessibilityEvent.getText().iterator();
        while (it.hasNext()) {
            if (hit(it.next())) {
                return true;
            }
        }
        try {
            AccessibilityNodeInfo rootInActiveWindow = getRootInActiveWindow();
            if (rootInActiveWindow != null) {
                if (scan(rootInActiveWindow, 0)) {
                    return true;
                }
            }
        } catch (Exception e) {
        }
        return false;
    }

    boolean hit(CharSequence charSequence) {
        if (charSequence == null) {
            return false;
        }
        String lowerCase = charSequence.toString().toLowerCase(Locale.ROOT);
        for (String str : KEYS) {
            if (lowerCase.contains(str)) {
                return true;
            }
        }
        return false;
    }

    boolean scan(AccessibilityNodeInfo accessibilityNodeInfo, int i) {
        if (accessibilityNodeInfo == null || i > 6) {
            return false;
        }
        if (hit(accessibilityNodeInfo.getText()) || hit(accessibilityNodeInfo.getContentDescription())) {
            return true;
        }
        for (int i2 = 0; i2 < accessibilityNodeInfo.getChildCount(); i2++) {
            if (scan(accessibilityNodeInfo.getChild(i2), i + 1)) {
                return true;
            }
        }
        return false;
    }

    void bring(long j, boolean z) {
        if (z || j - this.last >= 1200) {
            this.last = j;
            try {
                startActivity(new Intent(this, (Class<?>) RingActivity.class).addFlags(268566528));
            } catch (Exception e) {
            }
        }
    }

    @Override // android.accessibilityservice.AccessibilityService
    public void onInterrupt() {
    }
}
