package com.winlator;

import android.app.Activity;
import android.app.ActivityManager;
import android.os.Build;
import android.os.PowerManager;
import android.widget.Toast;

import com.winlator.box64.Box64Preset;
import com.winlator.container.Container;
import com.winlator.container.ContainerManager;
import com.winlator.container.GraphicsDrivers;
import com.winlator.core.AppUtils;
import com.winlator.core.GPUHelper;
import com.winlator.widget.FrameRating;
import com.winlator.xenvironment.RootFS;
import com.winlator.xenvironment.RootFSInstaller;

import org.json.JSONException;
import org.json.JSONObject;

final class QuickPlay {
    private static final String MARKER = "winxQuickPlay";

    static Container find(ContainerManager manager) {
        for (Container item : manager.getContainers()) {
            if ("1".equals(item.getExtra(MARKER))) return item;
        }
        return null;
    }

    static void open(MainActivity activity, ContainerManager manager) {
        open(activity, manager, false);
    }

    static void open(MainActivity activity, ContainerManager manager, boolean check) {
        if (!RootFS.find(activity).isValid()) {
            RootFSInstaller.installIfNeeded(activity);
            return;
        }
        Container existing = find(manager);
        if (existing != null) {
            proceed(activity, existing, check);
            return;
        }
        activity.preloaderDialog.show(R.string.creating_container);
        manager.createContainerAsync(settings(activity), created -> {
            activity.preloaderDialog.close();
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (created == null) {
                Toast.makeText(activity, R.string.winx_error, Toast.LENGTH_LONG).show();
                return;
            }
            proceed(activity, created, check);
        });
    }

    private static void proceed(MainActivity activity, Container container, boolean check) {
        if (check) {
            new android.app.AlertDialog.Builder(activity)
                    .setTitle(R.string.winx_check)
                    .setItems(new String[]{"Windows 64-bit (x64)", activity.getString(R.string.winx_x86)}, (dialog, index) -> {
                        int bits = index == 0 ? 64 : 32;
                        android.content.Intent intent = new android.content.Intent(activity, XServerDisplayActivity.class)
                                .putExtra("container_id", container.id)
                                .putExtra(GameLaunch.CHECK_BITS, bits);
                        GameLaunch.chooseMode(activity, intent, "WinXCheck" + bits + ".exe");
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
            return;
        }
        String path = container.getDrives().equals("D:" + AppUtils.DIRECTORY_DOWNLOADS)
                ? AppUtils.DIRECTORY_DOWNLOADS : null;
        activity.showFragment(new ContainerFileManagerFragment(container.id, path));
    }

    private static JSONObject settings(MainActivity activity) {
        ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
        activity.getSystemService(ActivityManager.class).getMemoryInfo(memory);
        int cores = Runtime.getRuntime().availableProcessors();
        int adreno = GPUHelper.getAdrenoModelId(activity);
        String resolution = PerformancePolicy.resolution(memory.totalMem >> 20, cores, adreno);
        try {
            return new JSONObject()
                    .put("name", "WinX • Performance")
                    .put("screenSize", resolution)
                    .put("graphicsDriver", GraphicsDrivers.getDefaultDriver(activity))
                    .put("wincomponents", Container.DEFAULT_WINCOMPONENTS)
                    .put("box64Preset", Box64Preset.PERFORMANCE)
                    .put("hudMode", FrameRating.Mode.SIMPLE.ordinal())
                    .put("drives", "D:" + AppUtils.DIRECTORY_DOWNLOADS)
                    .put("extraData", new JSONObject().put(MARKER, "1").put("winxInitialSize", resolution));
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    static String sessionSize(Activity activity, Container container) {
        String size = container.getScreenSize();
        if (!"1".equals(container.getExtra(MARKER))) return size;
        ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
        activity.getSystemService(ActivityManager.class).getMemoryInfo(memory);
        PowerManager power = activity.getSystemService(PowerManager.class);
        boolean hot = Build.VERSION.SDK_INT >= 29
                && power.getCurrentThermalStatus() >= PowerManager.THERMAL_STATUS_SEVERE;
        if ((hot || memory.lowMemory) && size.equals(container.getExtra("winxInitialSize"))) {
            return "854x480";
        }
        return size;
    }
}
