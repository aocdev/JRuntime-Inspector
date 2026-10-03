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

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class MetricsTest {

    @BeforeEach
    void setUp() {
        Metrics.init(MetricsConfig.defaults());
        Metrics.reset();
        Metrics.startRun("test-run");
    }

    @AfterEach
    void tearDown() {
        Metrics.reset();
    }

    @Test
    void startEndCreatesChildNode() {
        Metrics.start("opA");
        Metrics.end();

        MetricReport report = Metrics.report();
        String md = report.toMarkdown();
        assertTrue(md.contains("opA"), "Report should contain the node name");
    }

    @Test
    void nestedNodesProduceTree() {
        Metrics.start("parent");
        Metrics.start("child");
        Metrics.end();
        Metrics.end();

        String md = Metrics.report().toMarkdown();
        assertTrue(md.contains("parent"));
        assertTrue(md.contains("child"));
    }

    @Test
    void trackAutoCloseable() throws Exception {
        try (MetricScope ignored = Metrics.track("autoOp")) {
            Thread.sleep(1);
        }
        String md = Metrics.report().toMarkdown();
        assertTrue(md.contains("autoOp"));
    }

    @Test
    void measureRunnable() {
        AtomicBoolean ran = new AtomicBoolean(false);
        Metrics.measure("runnableOp", () -> ran.set(true));

        assertTrue(ran.get(), "Runnable should have executed");
        assertTrue(Metrics.report().toMarkdown().contains("runnableOp"));
    }

    @Test
    void measureSupplier() {
        String result = Metrics.measure("supplierOp", () -> "hello");
        assertEquals("hello", result);
        assertTrue(Metrics.report().toMarkdown().contains("supplierOp"));
    }

    @Test
    void measureWithTags() {
        Metrics.measure("dbQuery", Map.of("table", "users"), () -> {});
        String md = Metrics.report().toMarkdown();
        assertTrue(md.contains("dbQuery"));
        assertTrue(md.contains("table=users"));
    }

    @Test
    void disabledConfigIsNoOp() {
        Metrics.reset();
        Metrics.init(MetricsConfig.builder().enabled(false).build());

        // These should not throw, and the context should remain null
        Metrics.startRun("disabled-run");
        Metrics.start("op");
        Metrics.end();
        Metrics.endRun();

        // Re-enable for teardown
        Metrics.init(MetricsConfig.defaults());
    }

    @Test
    void endRunFinalisesRoot() {
        Metrics.start("op");
        Metrics.end();
        Metrics.endRun();

        // After endRun, report should still be accessible
        String md = Metrics.report().toMarkdown();
        assertNotNull(md);
        assertTrue(md.contains("op"));
    }
}
