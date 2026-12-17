package com.winlator;

import com.winlator.math.XForm;
import com.winlator.renderer.ViewTransformation;

import org.junit.Test;
import static org.junit.Assert.*;

public class TouchMappingTest {
    private final float[] matrix = XForm.getInstance();
    private final ViewTransformation viewport = new ViewTransformation();

    @Test public void padSevenLandscapeMapsVisibleGameAndExcludesBars() {
        viewport.touchTransform(matrix, 3200, 2136, 1280, 720, false);
        assertArrayEquals(new float[]{0, 0}, XForm.transformPoint(matrix, 0, 168), 0.01f);
        assertArrayEquals(new float[]{640, 360}, XForm.transformPoint(matrix, 1600, 1068), 0.01f);
        assertTrue(XForm.transformPoint(matrix, 900, 125)[1] < 0);
        assertTrue(XForm.transformPoint(matrix, 900, 2100)[1] >= 720);
    }

    @Test public void stretchedModeReplacesOldLetterboxTransform() {
        viewport.touchTransform(matrix, 3200, 2136, 1280, 720, false);
        viewport.touchTransform(matrix, 3200, 2136, 1280, 720, true);
        assertArrayEquals(new float[]{960, 180}, XForm.transformPoint(matrix, 2400, 534), 0.01f);
        assertArrayEquals(new float[]{640, 360}, XForm.transformPoint(matrix, 1600, 1068), 0.01f);
    }

    @Test public void narrowGameHasSideBorders() {
        viewport.touchTransform(matrix, 2400, 1080, 800, 600, false);
        assertArrayEquals(new float[]{0, 0}, XForm.transformPoint(matrix, 480, 0), 0.01f);
        assertArrayEquals(new float[]{400, 300}, XForm.transformPoint(matrix, 1200, 540), 0.01f);
    }

    @Test public void launchTimingsSurviveWineLogFlood() {
        GameLaunch launch = new GameLaunch();
        launch.mark("Starting Wine");
        for (int i = 0; i < 80; i++) launch.record("message " + i);
        launch.mark("Application window");
        String report = launch.details();
        assertTrue(report.contains("ms  Starting Wine"));
        assertTrue(report.contains("ms  Application window"));
        assertTrue(report.contains("message 79"));
        assertFalse(report.contains("message 11"));
    }
}
