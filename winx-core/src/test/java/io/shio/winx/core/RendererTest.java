package io.shio.winx.core;

import org.junit.Test;
import static org.junit.Assert.*;

public class RendererTest {
    @Test public void onlyAnOpaqueReadyLayerCanHideTheDesktop() {
        assertTrue(LayerPolicy.covers(1280, 720, 0, 0, 1280, 720, false, false, true));
        assertTrue(LayerPolicy.covers(1280, 720, -10, -20, 1290, 740, false, false, true));
        assertFalse(LayerPolicy.covers(1280, 720, 0, 0, 1280, 720, true, false, true));
        assertFalse(LayerPolicy.covers(1280, 720, 0, 0, 1280, 720, false, true, true));
        assertFalse(LayerPolicy.covers(1280, 720, 0, 0, 1280, 720, false, false, false));
    }

    @Test public void onePixelGapPreservesLowerLayers() {
        for (int[] bounds : new int[][]{{1,0,1280,720}, {0,1,1280,720}, {-1,0,1280,720}, {0,0,1280,719}}) {
            assertFalse(LayerPolicy.covers(1280,720,bounds[0],bounds[1],bounds[2],bounds[3],false,false,true));
        }
    }

    @Test public void onlySubsequentKnownSoftwareWritesMayUsePartialUploads() {
        DamageRegion region = new DamageRegion();
        region.add(1,2,12,7);
        assertFalse(region.partial(1280,720));
        region.clear();
        assertFalse(region.partial(1280,720));
        region.add(1,2,12,7);
        assertTrue(region.partial(1280,720));
        region.invalidate();
        region.add(13,2,12,7);
        assertFalse(region.partial(1280,720));
    }

    @Test public void dirtyUnionIncludesBothOldAndNewTextExtents() {
        DamageRegion region = new DamageRegion();
        region.clear();
        region.add(200,550,700,100);
        region.add(100,610,980,110);
        assertTrue(region.partial(1280,720));
        assertEquals(100, region.x());
        assertEquals(550, region.y());
        assertEquals(980, region.width());
        assertEquals(170, region.height());
    }

    @Test public void invalidBoundsAndFullFrameTakeSafePath() {
        for (int[] rect : new int[][]{{-1,0,1,2}, {0,0,1280,720}, {0,719,1,2},
                {0,0,0,10}, {10,0,Integer.MAX_VALUE,1}, {0,0,1281,10}}) {
            DamageRegion region = new DamageRegion();
            region.clear();
            region.add(rect[0],rect[1],rect[2],rect[3]);
            assertFalse(region.partial(1280,720));
        }
    }

    @Test public void intervalsUseNearestRankAndTrackSavedLayers() {
        FrameStats stats = new FrameStats();
        assertEquals(0, stats.snapshot().samples);
        long t = 0;
        stats.frame(t,0);
        for (int n=1; n<=100; n++) {
            t += n * 1_000_000L;
            stats.frame(t,2);
        }
        FrameStats.Snapshot s = stats.snapshot();
        assertEquals(101, s.frames);
        assertEquals(200, s.skippedLayers);
        assertEquals(50, s.p50Millis, 0);
        assertEquals(99, s.p99Millis, 0);
    }

    @Test public void pauseExcludesBackgroundTimeAndDraws() {
        FrameStats stats = new FrameStats();
        stats.frame(0,0);
        stats.pause(true);
        stats.frame(4_000_000_000L,2);
        stats.pause(false);
        stats.frame(6_000_000_000L,0);
        stats.frame(6_016_000_000L,1);
        assertEquals(1,stats.snapshot().samples);
        assertEquals(1,stats.snapshot().skippedLayers);
        assertEquals(16,stats.snapshot().p99Millis,0);
    }

    @Test public void oldestIntervalsAreEvicted() {
        FrameStats stats = new FrameStats();
        stats.frame(0,0);
        for (int i=1; i<=700; i++) stats.frame(i * 20_000_000L,0);
        for (int i=1; i<=600; i++) stats.frame(14_000_000_000L + i * 10_000_000L,0);
        assertEquals(600,stats.snapshot().samples);
        assertEquals(10,stats.snapshot().p99Millis,0);
    }
}
