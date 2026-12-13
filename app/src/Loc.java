package com.kira.smartalarm;

import android.content.Context;
import android.content.res.Configuration;
import java.util.Locale;

/* loaded from: classes.dex */
public class Loc {
    /* JADX INFO: Access modifiers changed from: package-private */
    public static Context apply(Context context) {
        Locale locale;
        String string = Store.p(context).getString("lang", "");
        if (string.isEmpty()) {
            locale = "ar".equals(Locale.getDefault().getLanguage()) ? new Locale("ar") : new Locale("en");
        } else {
            locale = new Locale(string);
        }
        Locale.setDefault(locale);
        Configuration configuration = new Configuration(context.getResources().getConfiguration());
        configuration.setLocale(locale);
        configuration.setLayoutDirection(locale);
        return context.createConfigurationContext(configuration);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String current(Context context) {
        String string = Store.p(context).getString("lang", "");
        return !string.isEmpty() ? string : "ar".equals(Locale.getDefault().getLanguage()) ? "ar" : "en";
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void toggle(Context context) {
        Store.p(context).edit().putString("lang", current(context).equals("ar") ? "en" : "ar").commit();
    }
}
