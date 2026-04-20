/**
 * Core profiling API for jruntime-inspector.
 *
 * <p>Entry point is {@link org.aocdev.Metrics} — a static, thread-safe facade
 * that records execution time as a hierarchical tree of {@link org.aocdev.MetricNode}s.
 *
 * <p><b>Key types:</b>
 * <ul>
 *   <li>{@link org.aocdev.Metrics} — instrumentation API (start/end, track, measure)</li>
 *   <li>{@link org.aocdev.MetricsConfig} — configures thresholds, thread names, hotspot detection</li>
 *   <li>{@link org.aocdev.MetricReport} — renders the completed tree via a {@link org.aocdev.reporter.MetricsReporter}</li>
 *   <li>{@link org.aocdev.MetricScope} — AutoCloseable handle for try-with-resources instrumentation</li>
 * </ul>
 *
 * @see org.aocdev.reporter
 * @since 1.0.0
 */
package org.aocdev;
