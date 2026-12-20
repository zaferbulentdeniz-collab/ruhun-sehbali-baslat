package com.denizafer.ruhunbaslat;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;

/** Cihaz açıldığında seçilen uygulamayı birkaç saniye sonra başlatır. */
public class BootReceiver extends BroadcastReceiver {
    private static final long GECIKME_MS = 6000; // ana ekran yüklensin diye

    @Override
    public void onReceive(Context context, Intent intent) {
        final Context app = context.getApplicationContext();
        final String pkg = Launcher.savedPackage(app);
        if (pkg == null) return;

        final PendingResult result = goAsync();
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    Launcher.launch(app, pkg);
                } finally {
                    result.finish();
                }
            }
        }, GECIKME_MS);
    }
}
