package org.lineageos.settings.parts;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.WindowManager;
import android.util.Log;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class FpsInfoService extends Service {
    private static final String FPS_NODE = "/sys/class/drm/card0/sde-crtc-0/measured_fps";
    private static final long UPDATE_INTERVAL_MS = 500;

    private WindowManager mWindowManager;
    private TextView mFpsView;
    private Handler mHandler;
    private boolean mRunning;

    private final Runnable mUpdateRunnable = new Runnable() {
        @Override
        public void run() {
            if (!mRunning) return;
            mFpsView.setText(readFps());
            mHandler.postDelayed(this, UPDATE_INTERVAL_MS);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        mWindowManager = getSystemService(WindowManager.class);
        mHandler = new Handler(Looper.getMainLooper());

        mFpsView = new TextView(this);
        mFpsView.setTextColor(Color.GREEN);
        mFpsView.setBackgroundColor(Color.argb(160, 0, 0, 0));
        mFpsView.setPadding(16, 8, 16, 8);
        mFpsView.setTextSize(12);
        mFpsView.setText("FPS: --");

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 24;
        params.y = 80;

        mWindowManager.addView(mFpsView, params);
        mRunning = true;
        mHandler.post(mUpdateRunnable);
    }

    @Override
    public void onDestroy() {
        mRunning = false;
        if (mHandler != null) {
            mHandler.removeCallbacks(mUpdateRunnable);
        }
        if (mWindowManager != null && mFpsView != null) {
            mWindowManager.removeView(mFpsView);
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private String readFps() {
        try (BufferedReader reader = new BufferedReader(new FileReader(FPS_NODE))) {
            String line = reader.readLine();
            if (line != null) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length >= 2 && "fps:".equals(parts[0])) {
                    return "FPS: " + Math.round(Float.parseFloat(parts[1]));
                }
                return "FPS: " + line.trim();
            }
        } catch (IOException | NumberFormatException e) {
            // Do not swallow: EACCES here means the sepolicy grant for
            // vendor_sysfs_graphics is missing (overlay stuck at "--").
            Log.w("MotoParts-FpsInfo", "readFps failed: " + e.getMessage());
        }
        return "FPS: --";
    }
}
