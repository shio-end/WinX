package com.winlator;

final class PerformancePolicy {
    private PerformancePolicy() {}

    static String resolution(long ramMiB, int cores, int adreno) {
        if (ramMiB < 3500 || cores < 4) return "854x480";
        if (ramMiB < 7000 || cores < 6 || (adreno > 0 && adreno < 650)) return "960x544";
        return "1280x720";
    }

    // Stay at the panel's current physical resolution to avoid mode changes that resize the game.
    static boolean prefer(float candidate, float best, boolean hot) {
        if (hot) return Math.abs(candidate - 60) < Math.abs(best - 60);
        return candidate > best;
    }
}
