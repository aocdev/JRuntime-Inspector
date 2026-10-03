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
