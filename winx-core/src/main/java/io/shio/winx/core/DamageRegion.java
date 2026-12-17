package io.shio.winx.core;

/** Bounding box of software writes since the last texture upload. Unknown damage wins. */
public final class DamageRegion {
    private int left, top, right, bottom;
    private boolean full = true;

    public void clear() {
        full = false;
        left = top = Integer.MAX_VALUE;
        right = bottom = 0;
    }

    public void invalidate() {
        full = true;
    }

    public void add(int x, int y, int width, int height) {
        if (full) return;
        if (x < 0 || y < 0 || width <= 0 || height <= 0
                || x > Integer.MAX_VALUE - width || y > Integer.MAX_VALUE - height) {
            full = true;
            return;
        }
        left = Math.min(left, x);
        top = Math.min(top, y);
        right = Math.max(right, x + width);
        bottom = Math.max(bottom, y + height);
    }

    public boolean partial(int width, int height) {
        return !full && left < right && top < bottom && right <= width && bottom <= height
                && (width() < width || height() < height);
    }

    public int x() { return left; }
    public int y() { return top; }
    public int width() { return right - left; }
    public int height() { return bottom - top; }
}
