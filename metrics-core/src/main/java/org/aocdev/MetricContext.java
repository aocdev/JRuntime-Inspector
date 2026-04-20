package org.aocdev;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Holds the per-thread execution state: the active node stack and the run's root node.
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
