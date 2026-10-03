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
