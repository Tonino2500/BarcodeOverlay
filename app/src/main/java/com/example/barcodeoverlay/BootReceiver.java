package com.example.barcodeoverlay;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(final Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }

        final Context appContext = context.getApplicationContext();
        SharedPreferences prefs = appContext.getSharedPreferences("BarcodePrefs", Context.MODE_PRIVATE);
        final boolean overlayEnabled = prefs.getBoolean("overlay_enabled", false);

        if (!overlayEnabled) {
            return;
        }

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    appContext.startService(new Intent(appContext, OverlayService.class));
                } catch (Exception ignored) {
                }
            }
        }, 3000L);
    }
}
