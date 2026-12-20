package com.denizafer.ruhunbaslat;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;

/** Seçilen uygulamayı saklar ve başlatır. */
final class Launcher {
    private static final String PREFS = "ayarlar";
    private static final String KEY_PACKAGE = "paket";
    private static final String KEY_LABEL = "isim";

    private Launcher() {}

    static void save(Context c, String pkg, String label) {
        prefs(c).edit().putString(KEY_PACKAGE, pkg).putString(KEY_LABEL, label).apply();
    }

    static String savedPackage(Context c) {
        return prefs(c).getString(KEY_PACKAGE, null);
    }

    static String savedLabel(Context c) {
        return prefs(c).getString(KEY_LABEL, null);
    }

    /** Uygulamayı açar; açabildiyse true döner. */
    static boolean launch(Context c, String pkg) {
        if (pkg == null) return false;
        PackageManager pm = c.getPackageManager();
        Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
        if (i == null) i = pm.getLaunchIntentForPackage(pkg);
        if (i == null) return false;
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        try {
            c.startActivity(i);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
