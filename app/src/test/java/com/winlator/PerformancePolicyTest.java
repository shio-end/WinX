package com.winlator;

import org.junit.Test;
import static org.junit.Assert.*;

public class PerformancePolicyTest {
    @Test public void memoryAndProcessorLimitsReducePixelCount() {
        assertEquals("854x480", PerformancePolicy.resolution(3000, 8, 740));
        assertEquals("854x480", PerformancePolicy.resolution(8000, 2, 740));
        assertEquals("960x544", PerformancePolicy.resolution(8000, 8, 618));
        assertEquals("960x544", PerformancePolicy.resolution(6000, 8, 0));
        assertEquals("1280x720", PerformancePolicy.resolution(8000, 8, 740));
    }

    @Test public void displayPrefersHighRefreshUntilConstrained() {
        assertTrue(PerformancePolicy.prefer(120, 90, false));
        assertFalse(PerformancePolicy.prefer(60, 120, false));
        assertTrue(PerformancePolicy.prefer(59.94f, 120, true));
        assertFalse(PerformancePolicy.prefer(120, 60, true));
        assertFalse(PerformancePolicy.prefer(30, 60, true));
    }
}
