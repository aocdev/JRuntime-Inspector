package org.aocdev;

/**
 * AutoCloseable handle returned by {@link Metrics#track(String)}.
 *
 * <p>Automatically calls {@link Metrics#end()} when the try-with-resources block exits,
 * guaranteeing that every opened node is closed even if the block throws.
 *
 * <p><b>Example usage:</b>
 * <pre>{@code
 * try (MetricScope ignored = Metrics.track("operation")) {
 *     // instrumented code
 * }
 * }</pre>
 *
 * @see Metrics#track(String)
 * @since 1.0.0
 */
public final class MetricScope implements AutoCloseable {

    @Override
    public void close() {
        Metrics.end();
    }
}
