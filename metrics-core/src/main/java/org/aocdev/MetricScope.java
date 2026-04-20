package org.aocdev;

/**
 * AutoCloseable handle returned by {@link Metrics#track(String)}.
 * Automatically calls {@link Metrics#end()} when the try-with-resources block exits.
 *
 * <pre>{@code
 * try (MetricScope ignored = Metrics.track("operation")) {
 *     // instrumented code
 * }
 * }</pre>
 */
public final class MetricScope implements AutoCloseable {

    @Override
    public void close() {
        Metrics.end();
    }
}
