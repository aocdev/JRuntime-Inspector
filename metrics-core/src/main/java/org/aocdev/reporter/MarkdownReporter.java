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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Built-in {@link MetricsReporter} that produces a human-readable Markdown report.
 *
 * <p>The report contains three sections:
 * <ol>
 *   <li><b>Summary</b> — total elapsed time and, optionally, the thread name</li>
 *   <li><b>Breakdown</b> — indented execution tree with per-node duration and percentage of total</li>
 *   <li><b>Hotspots</b> — flat list of nodes whose share of root duration exceeds
 *       {@link MetricsConfig#getHotspotThresholdPercent()}</li>
 * </ol>
 *
 * <p>Nodes with a duration below {@link MetricsConfig#getThresholdMs()} are excluded from
 * both the Breakdown and Hotspots sections.
 *
 * @see MetricsReporter
 * @see MetricsConfig
 * @since 1.0.0
 */
public final class MarkdownReporter implements MetricsReporter {

    @Override
    public String generate(MetricNode root, MetricsConfig config) {
        StringBuilder sb = new StringBuilder();

        long totalNanos = totalDuration(root);
        long totalMs = totalNanos / 1_000_000L;

        // Title
        sb.append("# Execution Report — ").append(root.getName()).append("\n\n");

        // Summary
        sb.append("## Summary\n\n");
        sb.append("- **Total time:** ").append(totalMs).append(" ms\n");
        if (config.isIncludeThreadName()) {
            sb.append("- **Thread:** ").append(Thread.currentThread().getName()).append("\n");
        }
        sb.append("\n");

        // Breakdown
        sb.append("## Breakdown\n\n");
        if (root.getChildren().isEmpty()) {
            sb.append("_No metrics recorded._\n\n");
        } else {
            for (MetricNode child : root.getChildren()) {
                renderNode(sb, child, totalNanos, config, 0);
            }
            sb.append("\n");
        }

        // Hotspots
        List<MetricNode> hotspots = new ArrayList<>();
        collectHotspots(root, totalNanos, config.getHotspotThresholdPercent(), hotspots, config);

        sb.append("## Hotspots\n\n");
        if (hotspots.isEmpty()) {
            sb.append("_No hotspots detected._\n");
        } else {
            for (MetricNode h : hotspots) {
                double pct = percent(h.getDurationNanos(), totalNanos);
                sb.append("- **").append(h.getName()).append("** — ")
                  .append(h.getDurationMs()).append(" ms")
                  .append(" (").append(String.format("%.1f", pct)).append("% of total) ⚠️\n");
            }
        }

        return sb.toString();
    }

    private void renderNode(StringBuilder sb, MetricNode node, long rootNanos,
                            MetricsConfig config, int depth) {
        // Apply threshold filter
        if (node.getDurationMs() < config.getThresholdMs()) {
            return;
        }

        String indent = "  ".repeat(depth);
        double pct = percent(node.getDurationNanos(), rootNanos);

        sb.append(indent).append("- **").append(node.getName()).append("**")
          .append(" (").append(node.getDurationMs()).append(" ms)")
          .append(" → ").append(String.format("%.1f", pct)).append("%");

        if (node.getTags() != null && !node.getTags().isEmpty()) {
            sb.append(" `");
            boolean first = true;
            for (Map.Entry<String, String> e : node.getTags().entrySet()) {
                if (!first) sb.append(", ");
                sb.append(e.getKey()).append("=").append(e.getValue());
                first = false;
            }
            sb.append("`");
        }
        sb.append("\n");

        for (MetricNode child : node.getChildren()) {
            renderNode(sb, child, rootNanos, config, depth + 1);
        }
    }

    private void collectHotspots(MetricNode node, long rootNanos, double threshold,
                                  List<MetricNode> result, MetricsConfig config) {
        for (MetricNode child : node.getChildren()) {
            if (child.getDurationMs() >= config.getThresholdMs()
                    && percent(child.getDurationNanos(), rootNanos) >= threshold) {
                result.add(child);
            }
            collectHotspots(child, rootNanos, threshold, result, config);
        }
    }

    /** Computes the total duration by summing all top-level children of the root. */
    private long totalDuration(MetricNode root) {
        // If root itself has a duration (startRun/endRun sets it), use it.
        if (root.getDurationNanos() > 0) {
            return root.getDurationNanos();
        }
        // Otherwise sum top-level children.
        return root.getChildren().stream()
                .mapToLong(MetricNode::getDurationNanos)
                .sum();
    }

    private double percent(long part, long total) {
        if (total == 0) return 0.0;
        return (part * 100.0) / total;
    }
}
