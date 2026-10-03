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

import org.aocdev.reporter.MetricsReporter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Holds a completed metric tree and renders it via a {@link MetricsReporter}.
 *
 * <p>Obtain an instance by calling {@link Metrics#report()} after {@link Metrics#endRun()}.
 * The same report object can be rendered multiple times or with different reporters.
 *
 * <p><b>Example usage:</b>
 * <pre>{@code
 * Metrics.endRun();
 * MetricReport report = Metrics.report();
 * System.out.println(report.toMarkdown());
 * report.writeToFile("output/report.md");
 * }</pre>
 *
 * @see Metrics#report()
 * @see MetricsReporter
 * @since 1.0.0
 */
public final class MetricReport {

    private final MetricNode root;
    private final MetricsConfig config;
    private final MetricsReporter reporter;

    MetricReport(MetricNode root, MetricsConfig config, MetricsReporter reporter) {
        this.root = root;
        this.config = config;
        this.reporter = reporter;
    }

    /**
     * Renders the report as a Markdown string.
     *
     * @return the full Markdown output produced by the active {@link MetricsReporter}
     */
    public String toMarkdown() {
        return reporter.generate(root, config);
    }

    /**
     * Renders the report and writes it to the given file path (UTF-8).
     * Parent directories are created if they do not exist.
     *
     * @param path file path, relative or absolute
     */
    public void writeToFile(String path) {
        Path target = Path.of(path);
        try {
            if (target.getParent() != null) {
                Files.createDirectories(target.getParent());
            }
            Files.writeString(target, toMarkdown(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write metrics report to " + path, e);
        }
    }
}
