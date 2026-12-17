package com.winlator;

import com.winlator.core.ProcessHelper;

import org.junit.Test;
import java.io.IOException;
import java.io.File;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class GameLaunchTest {
    @Test public void keepsOnlyRecentBoundedMessages() {
        GameLaunch report = new GameLaunch();
        for (int i = 0; i < 20; i++) report.record("line " + i);
        report.record(" ");
        String[] lines = report.details().split("\n");
        assertEquals(12, lines.length);
        assertEquals("line 8", lines[0]);
        assertEquals("line 19", lines[11]);
    }

    @Test public void firstPreExecOnlyAndStageDeltasAreRecorded() {
        GameLaunch report = new GameLaunch();
        report.markPreExec();
        report.markPreExec();
        report.mark("First GL draw");
        String[] lines = report.details().split("\n");
        assertEquals(2, lines.length);
        assertTrue(lines[0].matches("[0-9]+ ms  First PRE_EXEC \\(\\+[0-9]+ ms\\)"));
        assertTrue(lines[1].contains("First GL draw"));
    }

    @Test(expected = IOException.class) public void startFailureReachesCaller() throws IOException {
        ProcessHelper.start(new File("missing/box64").getAbsolutePath(), null, null, null);
    }

    @Test public void reportsExitWithoutPrivatePidAccess() throws Exception {
        String java = new File(System.getProperty("java.home"), "bin/java").getAbsolutePath();
        org.junit.Assume.assumeTrue(new File(java).canExecute() && !java.contains(" "));
        CompletableFuture<Integer> result = new CompletableFuture<>();
        ProcessHelper.start(java + " -version", null, null, result::complete);
        assertEquals(Integer.valueOf(0), result.get(10, TimeUnit.SECONDS));
    }
}
