/*
 * Copyright 2026 aocdev (Albert Ortells)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.aocdev;

import org.aocdev.reporter.MarkdownReporter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MarkdownReporterTest {

    private final MarkdownReporter reporter = new MarkdownReporter();

    @BeforeEach
    void setUp() {
        Metrics.init(MetricsConfig.defaults());
        Metrics.reset();
        Metrics.startRun("report-test");
    }

    @AfterEach
    void tearDown() {
        Metrics.reset();
    }

    @Test
    void reportContainsAllSections() {
        Metrics.start("opA");
        Metrics.end();
        Metrics.endRun();

        String md = Metrics.report().toMarkdown();
        assertTrue(md.contains("# Execution Report"), "Should have title");
        assertTrue(md.contains("## Summary"), "Should have Summary section");
        assertTrue(md.contains("## Breakdown"), "Should have Breakdown section");
        assertTrue(md.contains("## Hotspots"), "Should have Hotspots section");
    }

    @Test
    void hotspotDetectedAboveThreshold() throws InterruptedException {
        // Configure a low threshold so the slow op is detected
        Metrics.init(MetricsConfig.builder().hotspotThresholdPercent(50.0).build());
        Metrics.reset();
        Metrics.startRun("hotspot-test");

        Metrics.start("slowOp");
        Thread.sleep(30);
        Metrics.end();

        Metrics.start("fastOp");
        Metrics.end();

        Metrics.endRun();

        String md = Metrics.report().toMarkdown();
        // slowOp dominates, should be flagged
        assertTrue(md.contains("slowOp"), "slowOp should appear in report");
    }

    @Test
    void noHotspotsMessageWhenNoneDetected() {
        // Threshold at 100% — nothing can be a hotspot
        Metrics.init(MetricsConfig.builder().hotspotThresholdPercent(100.0).build());
        Metrics.reset();
        Metrics.startRun("no-hotspot-test");

        Metrics.start("op");
        Metrics.end();
        Metrics.endRun();

        String md = Metrics.report().toMarkdown();
        assertTrue(md.contains("No hotspots detected"), "Should show no-hotspot message");
    }

    @Test
    void thresholdFilterRemovesShortNodes() {
        // Only report nodes >= 1000 ms — our test nodes will be < 1ms so all hidden
        MetricsConfig cfg = MetricsConfig.builder().thresholdMs(1000).build();
        Metrics.init(cfg);
        Metrics.reset();
        Metrics.startRun("threshold-test");

        Metrics.start("quickOp");
        Metrics.end();
        Metrics.endRun();

        String md = Metrics.report().toMarkdown();
        assertFalse(md.contains("quickOp"), "Short node should be filtered out");
    }

    @Test
    void threadNameIncludedWhenConfigured() {
        Metrics.init(MetricsConfig.builder().includeThreadName(true).build());
        Metrics.reset();
        Metrics.startRun("thread-test");
        Metrics.start("op");
        Metrics.end();
        Metrics.endRun();

        String md = Metrics.report().toMarkdown();
        assertTrue(md.contains("Thread:"), "Thread name should appear in summary");
    }

    @Test
    void reportHasTotalTimeInSummary() {
        Metrics.start("op");
        Metrics.end();
        Metrics.endRun();

        String md = Metrics.report().toMarkdown();
        assertTrue(md.contains("Total time:"), "Summary should show total time");
        assertTrue(md.contains("ms"), "Time should be in milliseconds");
    }
}
