package com.kira.smartalarm;

import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

/* loaded from: classes.dex */
public class Ring {
    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean canShowOver(Context context) {
        try {
            return Settings.canDrawOverlays(context);
        } catch (Throwable th) {
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean show(Context context) {
        try {
            context.startActivity(new Intent(context, (Class<?>) RingActivity.class).addFlags(335544320));
            return true;
        } catch (Throwable th) {
            Store.log(context, "!! could not bring the ring screen back: " + th.getClass().getSimpleName());
            return false;
        }
    }
}
