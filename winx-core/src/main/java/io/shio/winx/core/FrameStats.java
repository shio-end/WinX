package io.shio.winx.core;

import java.util.Arrays;

/** Intervals between completed compositor callbacks. No polling or allocation during drawing. */
public final class FrameStats {
    private final long[] intervals = new long[600];
    private int count, next;
    private long previous, frames, skippedLayers;
    private boolean continuous, paused;

    public synchronized void frame(long nanos, int skipped) {
        if (paused) return;
        if (continuous && nanos > previous) {
            intervals[next] = nanos - previous;
            next = (next + 1) % intervals.length;
            if (count < intervals.length) count++;
        }
        previous = nanos;
        continuous = true;
        frames++;
        skippedLayers += skipped;
    }

    public synchronized void pause(boolean value) {
        paused = value;
        continuous = false;
    }

    public Snapshot snapshot() {
        long[] sample;
        long total, skipped;
        synchronized (this) {
            sample = Arrays.copyOf(intervals, count);
            total = frames;
            skipped = skippedLayers;
        }
        Arrays.sort(sample);
        return new Snapshot(total, skipped, sample);
    }

    public static final class Snapshot {
        public final long frames, skippedLayers;
        public final int samples;
        public final double p50Millis, p99Millis;

        private Snapshot(long frames, long skippedLayers, long[] sorted) {
            this.frames = frames;
            this.skippedLayers = skippedLayers;
            samples = sorted.length;
            p50Millis = percentile(sorted, 50);
            p99Millis = percentile(sorted, 99);
        }

        private static double percentile(long[] sorted, int percent) {
            if (sorted.length == 0) return 0;
            return sorted[(sorted.length * percent - 1) / 100] / 1_000_000.0;
        }
    }
}
