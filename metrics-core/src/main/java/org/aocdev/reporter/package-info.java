/**
 * Report-generation strategy for jruntime-inspector.
 *
 * <p>The {@link org.aocdev.reporter.MetricsReporter} interface decouples the profiling
 * core from its output format. The built-in implementation is
 * {@link org.aocdev.reporter.MarkdownReporter}, which produces a structured Markdown
 * document with Summary, Breakdown, and Hotspots sections.
 *
 * <p>Custom formats (JSON, HTML, CSV, …) can be added by implementing
 * {@link org.aocdev.reporter.MetricsReporter} and passing the instance to
 * {@link org.aocdev.MetricReport} directly.
 *
 * @see org.aocdev.MetricReport
 * @since 1.0.0
 */
package org.aocdev.reporter;
