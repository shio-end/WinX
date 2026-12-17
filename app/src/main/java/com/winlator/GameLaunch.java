package com.winlator;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayDeque;

final class GameLaunch {
    static final String QUICK_2D = "winx_quick_2d";
    static final String COMPATIBILITY = "winx_compatibility";
    private final ArrayDeque<String> messages = new ArrayDeque<>();
    private final long started = System.nanoTime();
    private final StringBuilder milestones = new StringBuilder();

    long elapsedMillis() {
        return (System.nanoTime() - started) / 1_000_000;
    }

    synchronized void mark(String stage) {
        milestones.append(elapsedMillis()).append(" ms  ").append(stage).append('\n');
    }

    static void choose(Activity activity, Intent intent, String path) {
        File game = new File(path);
        if (!game.isFile() || !game.canRead()) {
            Toast.makeText(activity, R.string.winx_unreadable, Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(activity)
                .setTitle(game.getName())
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
