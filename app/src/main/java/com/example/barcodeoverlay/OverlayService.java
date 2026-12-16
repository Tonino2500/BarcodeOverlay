package com.example.barcodeoverlay;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;

public class OverlayService extends Service {

    private WindowManager windowManager;
    private LinearLayout containerView;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        showOrUpdateOverlay();
        return START_STICKY;
    }

    private void showOrUpdateOverlay() {
        removeOverlay();

        SharedPreferences prefs = getSharedPreferences("BarcodePrefs", MODE_PRIVATE);
        String barcodeText = prefs.getString("barcode_value", "1234567890");

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        DisplayMetrics metrics = getResources().getDisplayMetrics();

        // Conversione esatta di 5 mm in pixel dello schermo
        int heightPx = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_MM, 5f, metrics));
        if (heightPx < 4) {
            heightPx = 4;
        }

        int screenWidth = metrics.widthPixels;
        int barcodeTargetWidth = (int) (screenWidth * 0.75f);

        containerView = new LinearLayout(this);
        containerView.setBackgroundColor(Color.WHITE);
        containerView.setGravity(Gravity.CENTER);

        ImageView imageView = new ImageView(this);
        Bitmap bmp = Code128Generator.encode(barcodeText, barcodeTargetWidth, heightPx);
        imageView.setImageBitmap(bmp);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);

        LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                heightPx
        );
        containerView.addView(imageView, imgParams);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                heightPx,
                WindowManager.LayoutParams.TYPE_PHONE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.OPAQUE
        );

        params.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        params.x = 0;
        params.y = 0;

        windowManager.addView(containerView, params);
    }

    private void removeOverlay() {
        if (windowManager != null && containerView != null) {
            try {
                windowManager.removeView(containerView);
            } catch (Exception ignored) {
            }
            containerView = null;
        }
    }

    @Override
    public void onDestroy() {
        removeOverlay();
        super.onDestroy();
    }
}
