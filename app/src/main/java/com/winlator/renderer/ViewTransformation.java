package com.winlator.renderer;

import com.winlator.math.XForm;

public class ViewTransformation {
    public int viewOffsetX;
    public int viewOffsetY;
    public int viewWidth;
    public int viewHeight;
    public float aspect;
    public float sceneScaleX;
    public float sceneScaleY;
    public float sceneOffsetX;
    public float sceneOffsetY;

    public void touchTransform(float[] matrix, int outerWidth, int outerHeight,
                               int innerWidth, int innerHeight, boolean fullscreen) {
        update(outerWidth, outerHeight, innerWidth, innerHeight);
        int width = fullscreen ? outerWidth : viewWidth;
        int height = fullscreen ? outerHeight : viewHeight;
        float sx = (float)innerWidth / width;
        float sy = (float)innerHeight / height;
        // glViewport measures its vertical offset from the bottom, Android from the top.
        int top = fullscreen ? 0 : outerHeight - viewOffsetY - viewHeight;
        XForm.set(matrix, fullscreen ? 0 : -viewOffsetX * sx, -top * sy, sx, sy);
    }

    public void update(int outerWidth, int outerHeight, int innerWidth, int innerHeight) {
        aspect = Math.min((float)outerWidth / innerWidth, (float)outerHeight / innerHeight);
        viewWidth = (int)Math.ceil(innerWidth * aspect);
        viewHeight = (int)Math.ceil(innerHeight * aspect);
        viewOffsetX = (int)((outerWidth - innerWidth * aspect) * 0.5f);
        viewOffsetY = (int)((outerHeight - innerHeight * aspect) * 0.5f);

        sceneScaleX = (innerWidth * aspect) / outerWidth;
        sceneScaleY = (innerHeight * aspect) / outerHeight;
        sceneOffsetX = (innerWidth - innerWidth * sceneScaleX) * 0.5f;
        sceneOffsetY = (innerHeight - innerHeight * sceneScaleY) * 0.5f;
    }
}
