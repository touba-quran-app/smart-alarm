package com.kira.smartalarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/* loaded from: classes.dex */
public class BootReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String valueOf = "";
        if (intent == null) {
            valueOf = "";
        } else {
            try {
                valueOf = String.valueOf(intent.getAction());
            } catch (Throwable th) {
                Store.log(context, "!! boot receiver bookkeeping failed: " + th.getMessage());
            }
        }
        Store.log(context, "phone started / time changed: " + valueOf);
        Store.p(context).edit().putLong("boot_seen_at", System.currentTimeMillis()).commit();
        BootJob.schedule(context);
        Store.ensure(context);
    }
}
