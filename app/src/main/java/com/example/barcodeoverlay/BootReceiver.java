package com.example.barcodeoverlay;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }

        SharedPreferences prefs = context.getSharedPreferences("BarcodePrefs", Context.MODE_PRIVATE);
        boolean overlayEnabled = prefs.getBoolean("overlay_enabled", false);

        if (overlayEnabled) {
            context.startService(new Intent(context, OverlayService.class));
        }
    }
}
