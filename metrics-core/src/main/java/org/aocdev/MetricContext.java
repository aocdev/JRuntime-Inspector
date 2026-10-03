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

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Per-thread execution state for a single profiling run.
 *
 * <p>Holds the virtual root node and a stack of currently open nodes.
 * Each call to {@link Metrics#start(String)} pushes a node; each call to
 * {@link Metrics#end()} pops and finalises it. The root acts as the implicit
 * parent of all top-level nodes and is never pushed onto the stack.
 *
 * <p>Instances are stored in a {@link ThreadLocal} and are not shared across threads.
 *
 * @see Metrics
 * @since 1.0.0
 */
final class MetricContext {

    private final String runName;
    private final MetricNode root;
    private final Deque<MetricNode> stack = new ArrayDeque<>();

    MetricContext(String runName) {
        this.runName = runName;
        // Virtual root to hold top-level nodes
        this.root = new MetricNode(runName, null, null);
    }

    String getRunName() {
        return runName;
    }

    MetricNode getRoot() {
        return root;
    }

    Deque<MetricNode> getStack() {
        return stack;
    }

    /** Returns the node currently at the top of the stack, or the virtual root if empty. */
    MetricNode currentParent() {
        return stack.isEmpty() ? root : stack.peek();
    }
}
