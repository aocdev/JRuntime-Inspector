package org.aocdev.reporter;

import org.aocdev.MetricNode;
import org.aocdev.MetricsConfig;

/**
 * Strategy interface for generating reports from a completed metric tree.
 * Implement this to add custom output formats (JSON, HTML, etc.).
 */
public interface MetricsReporter {

    /**
     * Generates a report string from the given root node.
     *
     * @param root   the virtual root node of the execution tree
     * @param config the active metrics configuration
     * @return the report as a string
     */
    String generate(MetricNode root, MetricsConfig config);
}
