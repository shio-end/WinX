package com.winlator;

import android.app.Activity;
import android.os.Build;
import android.os.PowerManager;
import android.view.Display;
import android.view.WindowManager;

final class GameDisplay {
    private final Activity activity;
    private final PowerManager power;
    private boolean hot;

    GameDisplay(Activity activity) {
        this.activity = activity;
        power = activity.getSystemService(PowerManager.class);
    }

    private final Runnable refresh = new Runnable() {
        @Override public void run() {
            if (Build.VERSION.SDK_INT >= 29) {
                int status = power.getCurrentThermalStatus();
                if (status >= PowerManager.THERMAL_STATUS_SEVERE) hot = true;
                else if (status <= PowerManager.THERMAL_STATUS_LIGHT) hot = false;
            }
            selectMode(hot || power.isPowerSaveMode());
            activity.getWindow().getDecorView().postDelayed(this, 10000);
        }
    };

    void start() {
        stop();
        refresh.run();
    }

    void stop() {
        activity.getWindow().getDecorView().removeCallbacks(refresh);
    }

    private void selectMode(boolean constrained) {
        Display display = activity.getWindowManager().getDefaultDisplay();
        Display.Mode current = display.getMode();
        Display.Mode best = current;
        for (Display.Mode mode : display.getSupportedModes()) {
            if (mode.getPhysicalWidth() != current.getPhysicalWidth()
                    || mode.getPhysicalHeight() != current.getPhysicalHeight()) continue;
            if (PerformancePolicy.prefer(mode.getRefreshRate(), best.getRefreshRate(), constrained)) {
                best = mode;
            }
        }
        WindowManager.LayoutParams params = activity.getWindow().getAttributes();
        if (params.preferredDisplayModeId != best.getModeId()) {
            params.preferredDisplayModeId = best.getModeId();
            activity.getWindow().setAttributes(params);
        }
    }
}
