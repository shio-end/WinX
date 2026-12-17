package com.winlator;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayDeque;

final class GameLaunch {
    static final String COMPATIBILITY = "winx_compatibility";
    private final ArrayDeque<String> messages = new ArrayDeque<>();

    static void choose(Activity activity, Intent intent, String path) {
        File game = new File(path);
        if (!game.isFile() || !game.canRead()) {
            Toast.makeText(activity, R.string.winx_unreadable, Toast.LENGTH_LONG).show();
            return;
        }
        new AlertDialog.Builder(activity)
                .setTitle(game.getName())
                .setItems(new String[]{activity.getString(R.string.winx_2d),
                        activity.getString(R.string.winx_performance)}, (dialog, index) -> {
                    intent.putExtra(COMPATIBILITY, index == 0);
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
        return String.join("\n", messages);
    }
}
