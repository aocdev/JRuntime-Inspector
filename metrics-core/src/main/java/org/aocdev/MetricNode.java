package org.aocdev;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Represents a single measured execution block.
 * Nodes form a tree: each node tracks its parent and children,
 * enabling hierarchical reporting of execution time.
 */
public final class MetricNode {

    private final String name;
    private final long startTime;
    private final Map<String, String> tags;
    private final MetricNode parent;
    private final List<MetricNode> children = new ArrayList<>();

    private long duration; // nanoseconds; set when end() is called

    MetricNode(String name, MetricNode parent, Map<String, String> tags) {
        this.name = name;
        this.startTime = System.nanoTime();
        this.parent = parent;
        this.tags = tags != null ? Map.copyOf(tags) : null;
    }

    void finish() {
        this.duration = System.nanoTime() - startTime;
    }

    void addChild(MetricNode child) {
        children.add(child);
    }

    public String getName() {
        return name;
    }

    public long getDurationNanos() {
        return duration;
    }

    public long getDurationMs() {
        return duration / 1_000_000L;
    }

    public MetricNode getParent() {
        return parent;
    }

    public List<MetricNode> getChildren() {
        return Collections.unmodifiableList(children);
    }

    public Map<String, String> getTags() {
        return tags;
    }
}
