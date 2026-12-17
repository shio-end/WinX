package io.shio.winx.core;

/** An opaque, untransformed layer covering the viewport makes lower layers redundant. */
public final class LayerPolicy {
    private LayerPolicy() {}

    public static boolean covers(int viewWidth, int viewHeight, int x, int y,
                                 int width, int height, boolean transparent,
                                 boolean transformed, boolean drawableReady) {
        return drawableReady && !transparent && !transformed && viewWidth > 0 && viewHeight > 0
                && x <= 0 && y <= 0 && (long)x + width >= viewWidth && (long)y + height >= viewHeight;
    }
}
