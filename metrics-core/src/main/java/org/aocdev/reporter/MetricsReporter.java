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
package org.aocdev.reporter;

import org.aocdev.MetricNode;
import org.aocdev.MetricsConfig;

/**
 * Strategy interface for rendering a completed metric tree into a string report.
 *
 * <p>Implement this interface to produce any output format — JSON, HTML, CSV, etc.
 * The built-in implementation is {@link MarkdownReporter}.
 *
 * <p><b>Example custom implementation:</b>
 * <pre>{@code
 * public class JsonReporter implements MetricsReporter {
 *
 *     @Override
 *     public String generate(MetricNode root, MetricsConfig config) {
 *         // traverse root.getChildren() recursively and build JSON
 *     }
 * }
 * }</pre>
 *
 * @see MarkdownReporter
 * @see MetricReport
 * @since 1.0.0
 */
public interface MetricsReporter {

    /**
     * Renders the metric tree rooted at {@code root} into a report string.
     *
     * @param root   the virtual root node of the execution tree (never {@code null})
     * @param config the active metrics configuration (never {@code null})
     * @return the rendered report; never {@code null}
     */
    String generate(MetricNode root, MetricsConfig config);
}
