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
