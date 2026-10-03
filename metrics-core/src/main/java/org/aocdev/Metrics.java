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

import java.util.Map;
import java.util.function.Supplier;

/**
 * Main entry point for the jruntime-inspector library.
 *
 * <p>All methods are static and thread-safe via {@link ThreadLocal}.
 * Each thread maintains its own independent execution tree, so measurements
 * on different threads never interfere with each other.
 *
 * <p><b>Typical usage:</b>
 * <pre>{@code
 * // Optional: configure once at startup
 * Metrics.init(MetricsConfig.builder()
 *     .hotspotThresholdPercent(40.0)
 *     .includeThreadName(true)
 *     .build());
 *
 * Metrics.startRun("import-job");
 *
 * try (MetricScope ignored = Metrics.track("getUsers")) {
 *     Metrics.measure("dbQuery", () -> { ... });
 *     Metrics.measure("parse",   () -> { ... });
 * }
 *
 * Metrics.endRun();
 * Metrics.report().writeToFile("report.md");
 * }</pre>
 *
 * @see MetricsConfig
 * @see MetricReport
 * @see MetricScope
 * @since 1.0.0
 */
public final class Metrics {

    private static volatile MetricsConfig config = MetricsConfig.defaults();
    private static final ThreadLocal<MetricContext> CONTEXT = new ThreadLocal<>();

    private Metrics() {}

    // -------------------------------------------------------------------------
    // Configuration
    // -------------------------------------------------------------------------

    /** Replaces the global configuration. Call once before any measurements. */
    public static void init(MetricsConfig cfg) {
        config = cfg;
    }

    // -------------------------------------------------------------------------
    // Run lifecycle
    // -------------------------------------------------------------------------

    /**
     * Starts a named measurement run for the current thread.
     * Must be paired with {@link #endRun()}.
     */
    public static void startRun(String runName) {
        if (!config.isEnabled()) return;
        CONTEXT.set(new MetricContext(runName));
    }

    /** Ends the current run, finalising the root node's duration. */
    public static void endRun() {
        if (!config.isEnabled()) return;
        MetricContext ctx = CONTEXT.get();
        if (ctx != null) {
            ctx.getRoot().finish();
        }
    }

    // -------------------------------------------------------------------------
    // Manual start / end
    // -------------------------------------------------------------------------

    /** Starts measuring a named block. Must be paired with {@link #end()}. */
    public static void start(String name) {
        start(name, null);
    }

    /** Starts measuring a named block with tags. Must be paired with {@link #end()}. */
    public static void start(String name, Map<String, String> tags) {
        if (!config.isEnabled()) return;
        MetricContext ctx = requireContext();
        MetricNode node = new MetricNode(name, ctx.currentParent(), tags);
        ctx.currentParent().addChild(node);
        ctx.getStack().push(node);
    }

    /** Ends the most recently started block. */
    public static void end() {
        if (!config.isEnabled()) return;
        MetricContext ctx = requireContext();
        MetricNode node = ctx.getStack().poll();
        if (node != null) {
            node.finish();
        }
    }

    // -------------------------------------------------------------------------
    // try-with-resources
    // -------------------------------------------------------------------------

    /** Starts measuring and returns an {@link AutoCloseable} that calls {@link #end()} on close. */
    public static MetricScope track(String name) {
        start(name, null);
        return new MetricScope();
    }

    /** Starts measuring with tags and returns an {@link AutoCloseable}. */
    public static MetricScope track(String name, Map<String, String> tags) {
        start(name, tags);
        return new MetricScope();
    }

    // -------------------------------------------------------------------------
    // Functional
    // -------------------------------------------------------------------------

    /** Measures the execution of a {@link Runnable} block. */
    public static void measure(String name, Runnable block) {
        start(name, null);
        try {
            block.run();
        } finally {
            end();
        }
    }

    /** Measures the execution of a {@link Runnable} block with tags. */
    public static void measure(String name, Map<String, String> tags, Runnable block) {
        start(name, tags);
        try {
            block.run();
        } finally {
            end();
        }
    }

    /** Measures the execution of a {@link Supplier} block and returns its value. */
    public static <T> T measure(String name, Supplier<T> block) {
        start(name, null);
        try {
            return block.get();
        } finally {
            end();
        }
    }

    /** Measures the execution of a {@link Supplier} block with tags and returns its value. */
    public static <T> T measure(String name, Map<String, String> tags, Supplier<T> block) {
        start(name, tags);
        try {
            return block.get();
        } finally {
            end();
        }
    }

    // -------------------------------------------------------------------------
    // Reporting
    // -------------------------------------------------------------------------

    /**
     * Returns a {@link MetricReport} for the current thread's run.
     *
     * <p>Call after {@link #endRun()} to ensure the root node duration is finalised.
     * If called before {@code endRun()}, the root duration will reflect time elapsed
     * up to the moment of the call.
     *
     * @return the report for the current thread's execution tree; never {@code null}
     * @see MetricReport#toMarkdown()
     * @see MetricReport#writeToFile(String)
     */
    public static MetricReport report() {
        MetricContext ctx = requireContext();
        return new MetricReport(ctx.getRoot(), config, new MarkdownReporter());
    }

    // -------------------------------------------------------------------------
    // Internal
    // -------------------------------------------------------------------------

    private static MetricContext requireContext() {
        MetricContext ctx = CONTEXT.get();
        if (ctx == null) {
            // Auto-create an unnamed run so the library works without startRun/endRun
            ctx = new MetricContext("run");
            CONTEXT.set(ctx);
        }
        return ctx;
    }

    /** Clears the current thread's context. Useful in tests or after endRun(). */
    static void reset() {
        CONTEXT.remove();
    }
}
