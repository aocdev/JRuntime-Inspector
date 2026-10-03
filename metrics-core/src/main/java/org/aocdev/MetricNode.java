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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Represents a single measured execution block in the profiling tree.
 *
 * <p>Nodes are created by {@link Metrics#start(String)} and finalised by
 * {@link Metrics#end()}. Each node references its parent and accumulates
 * children, producing a hierarchical breakdown that mirrors the call structure
 * of the instrumented code.
 *
 * <p>Duration is recorded in nanoseconds and only becomes meaningful after
 * {@link #finish()} is called. Before that point {@link #getDurationNanos()}
 * returns {@code 0}.
 *
 * @see Metrics
 * @see MetricContext
 * @since 1.0.0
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
