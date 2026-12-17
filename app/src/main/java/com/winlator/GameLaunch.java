package com.winlator;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayDeque;

final class GameLaunch {
    static final String CHECK_BITS = "winx_check_bits";
    static final String QUICK_2D = "winx_quick_2d";
    static final String COMPATIBILITY = "winx_compatibility";
    private final ArrayDeque<String> messages = new ArrayDeque<>();
    private final long started = System.nanoTime();
    private long lastMark;
    private boolean preExec;
    private final StringBuilder milestones = new StringBuilder();

    long elapsedMillis() {
        return (System.nanoTime() - started) / 1_000_000;
    }

    synchronized void mark(String stage) {
        long now = elapsedMillis();
        milestones.append(now).append(" ms  ").append(stage).append(" (+").append(now - lastMark).append(" ms)").append('\n');
        lastMark = now;
    }

    synchronized void markPreExec() {
        if (preExec) return;
        preExec = true;
        mark("First PRE_EXEC");
    }

    static void choose(Activity activity, Intent intent, String path) {
        File game = new File(path);
        if (!game.isFile() || !game.canRead()) {
            Toast.makeText(activity, R.string.winx_unreadable, Toast.LENGTH_LONG).show();
            return;
        }
        chooseMode(activity, intent, game.getName());
    }

    static void chooseMode(Activity activity, Intent intent, String title) {
        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setItems(new String[]{activity.getString(R.string.winx_fast_2d),
                        activity.getString(R.string.winx_2d),
                        activity.getString(R.string.winx_performance)}, (dialog, index) -> {
                    intent.putExtra(COMPATIBILITY, index < 2);
                    intent.putExtra(QUICK_2D, index == 0);
                    activity.startActivity(intent);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    synchronized void record(String line) {
        if (line == null || line.trim().isEmpty()) return;
        if (messages.size() == 12) messages.removeFirst();
        messages.addLast(line.substring(0, Math.min(line.length(), 240)));
    }

    synchronized String details() {
        return milestones.toString() + String.join("\n", messages);
    }
}
