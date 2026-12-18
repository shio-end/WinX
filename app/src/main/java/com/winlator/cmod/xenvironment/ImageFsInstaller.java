package com.winlator.cmod.xenvironment;

import android.content.Context;
import android.os.SystemClock;

import androidx.appcompat.app.AppCompatActivity;

import com.winlator.cmod.MainActivity;
import com.winlator.cmod.R;
import com.winlator.cmod.SettingsFragment;
import com.winlator.cmod.container.Container;
import com.winlator.cmod.container.ContainerManager;
import com.winlator.cmod.contents.AdrenotoolsManager;
import com.winlator.cmod.core.AppUtils;
import com.winlator.cmod.core.DownloadProgressDialog;
import com.winlator.cmod.core.FileUtils;
import com.winlator.cmod.core.PreloaderDialog;
import com.winlator.cmod.core.TarCompressorUtils;
import com.winlator.cmod.core.WineInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public abstract class ImageFsInstaller {
    public static final byte LATEST_VERSION = 22;
    
    public abstract interface onInstallationFinish {
        public void call();
    }

    public interface InstallationProgressListener {
        void onProgress(int progress);
        void onFinished(boolean success);
    }

    private static void resetContainerImgVersions(Context context) {
        ContainerManager manager = new ContainerManager(context);
        for (Container container : manager.getContainers()) {
            container.putExtra("imgVersion", null);
            container.saveData();
        }
    }

    public static boolean installWineArchive(final Context context, String version, File archiveFile) {
        File rootDir = ImageFs.find(context).getRootDir();
        File outFile = new File(rootDir, "opt/" + version);
        FileUtils.delete(outFile);
        outFile.mkdirs();
        boolean success = TarCompressorUtils.extract(TarCompressorUtils.Type.ZSTD, archiveFile, outFile);
        if (!success) success = TarCompressorUtils.extract(TarCompressorUtils.Type.XZ, archiveFile, outFile);
        if (!success) FileUtils.delete(outFile);
        return success;
    }

    private static final java.util.concurrent.Executor INSTALL = Executors.newSingleThreadExecutor();

    private static boolean unpackProton(Context context, File archive) {
        File dir = new File(ImageFs.find(context).getRootDir(), "opt/" + WineInfo.MAIN_WINE_VERSION.identifier());
        dir.mkdirs();
        return TarCompressorUtils.extract(TarCompressorUtils.Type.ZSTD, archive, dir)
                && com.winlator.cmod.core.WineRuntimeGuard.isBundledMainInstalled(context);
    }

    public static synchronized void installWineFromAssets(DownloadProgressDialog dialog, AppCompatActivity activity) {
        try {
            File archive = LitePack.PROTON.fetch(activity.getNoBackupFilesDir(), n -> {});
            if (!unpackProton(activity, archive)) throw new java.io.IOException("Cannot install Proton");
            archive.delete();
        } catch (Exception e) {
            throw new IllegalStateException("Cannot prepare Proton", e);
        }
    }

    public static void installDriversFromAssets(final DownloadProgressDialog dialog, final AppCompatActivity activity) {
        
        if (dialog != null) activity.runOnUiThread(() -> dialog.setMessage(R.string.installing_drivers_files));
        AdrenotoolsManager adrenotoolsManager = new AdrenotoolsManager(activity);
        String[] adrenotoolsAssetDrivers = activity.getResources().getStringArray(R.array.wrapper_graphics_driver_version_entries);

        for (String driver : adrenotoolsAssetDrivers) {
            if (driver.equalsIgnoreCase("System") || !adrenotoolsManager.isFromResources(driver))
                continue;
            final byte compressionRatio = 22;
            final long contentLength = (long)(FileUtils.getSize(activity, adrenotoolsManager.getAssetPath(driver)) * (100.0f / compressionRatio));
            AtomicLong totalSizeRef = new AtomicLong();
            adrenotoolsManager.extractDriverFromResources(driver, (file, size) -> {
                if (size > 0) {
                    long totalSize = totalSizeRef.addAndGet(size);
                    final int progress = (int)(((float)totalSize / contentLength) * 100);
                    if (dialog != null) activity.runOnUiThread(() -> dialog.setProgress(progress));
                }
                return file;
            });
         }   
    }

    public static void installFromAssets(final MainActivity activity, onInstallationFinish callback) {
        DownloadProgressDialog dialog = new DownloadProgressDialog(activity);
        dialog.show(R.string.installing_system_files);
        installFromAssetsSilently(activity, new InstallationProgressListener() {
            public void onProgress(int value) { dialog.setProgress(value); }
            public void onFinished(boolean success) {
                dialog.closeOnUiThread();
                if (success && callback != null) callback.call();
                if (!success) AppUtils.showToast(activity, R.string.winx_failed);
            }
        });
    }

    public static void installFromAssetsSilently(AppCompatActivity activity, InstallationProgressListener listener) {
        AppUtils.keepScreenOn(activity);
        INSTALL.execute(() -> {
            android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
            java.util.function.IntConsumer notify = n -> activity.runOnUiThread(() -> listener.onProgress(n));
            boolean success = false;
            try {
                installCore(activity, notify);
                success = true;
            } catch (Exception error) {
                android.util.Log.e("WinXLite", "Core setup failed", error);
            }
            final boolean completed = success;
            activity.runOnUiThread(() -> listener.onFinished(completed));
        });
    }

    private static synchronized void installCore(AppCompatActivity activity, java.util.function.IntConsumer notify) throws Exception {
        File staging = activity.getNoBackupFilesDir();
        long total = LitePack.IMAGE.size + LitePack.PROTON.size;
        File image = LitePack.IMAGE.fetch(staging, n -> notify.accept((int)(60 * n / total)));
        File proton = LitePack.PROTON.fetch(staging, n -> notify.accept((int)(60 * (LitePack.IMAGE.size + n) / total)));
        ImageFs fs = ImageFs.find(activity);
        File root = fs.getRootDir();
        SettingsFragment.resetEmulatorsVersion(activity);
        clearRootDir(root);
        AtomicLong bytes = new AtomicLong();
        AtomicInteger last = new AtomicInteger(60);
        if (!TarCompressorUtils.extract(TarCompressorUtils.Type.ZSTD, image, root, (file, size) -> {
            int percent = 60 + (int)Math.min(24, bytes.addAndGet(Math.max(0, size)) * 5 / LitePack.IMAGE.size);
            if (last.getAndSet(percent) != percent) notify.accept(percent);
            return file;
        })) throw new java.io.IOException("ImageFS extraction failed");
        image.delete();
        notify.accept(85);
        if (!unpackProton(activity, proton)) throw new java.io.IOException("Proton extraction failed");
        proton.delete();
        notify.accept(95);
        installDriversFromAssets(null, activity);
        FileUtils.symlink("libSDL2-2.0.so", new File(fs.getLibDir(), "libSDL2-2.0.so.0").getAbsolutePath());
        resetContainerImgVersions(activity);
        fs.createImgVersionFile(LATEST_VERSION);
        notify.accept(100);
    }

    public static boolean installIfNeeded(final MainActivity activity, onInstallationFinish callback) {
        ImageFs imageFs = ImageFs.find(activity);
        
        if (!imageFs.isValid() || imageFs.getVersion() < LATEST_VERSION) {
            installFromAssets(activity, callback);
            return true;
        }    
        
        return false;
    }

    private static void clearOptDir(File optDir) {
        File[] files = optDir.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.getName().equals("installed-wine")) continue;
                FileUtils.delete(file);
            }
        }
    }

    private static void clearRootDir(File rootDir) {
        if (rootDir.isDirectory()) {
            File[] files = rootDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        String name = file.getName();
                        if (name.equals("home")) {
                            continue;
                        }
                    }
                    FileUtils.delete(file);
                }
            }
        }
        else rootDir.mkdirs();
    }
}