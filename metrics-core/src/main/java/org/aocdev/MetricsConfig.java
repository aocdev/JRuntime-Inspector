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
 * Immutable configuration for the metrics library.
 *
 * <p>Obtain an instance via the fluent builder:
 * <pre>{@code
 * MetricsConfig config = MetricsConfig.builder()
 *         .enabled(true)
 *         .thresholdMs(10)
 *         .includeThreadName(true)
 *         .hotspotThresholdPercent(40.0)
 *         .build();
 * Metrics.init(config);
 * }</pre>
 *
 * <p>Call {@link Metrics#init(MetricsConfig)} once at application startup to
 * replace the default configuration. All subsequent measurements on every thread
 * will use the new settings.
 *
 * @see Metrics#init(MetricsConfig)
 * @see MetricsConfig#defaults()
 * @since 1.0.0
 */
public final class MetricsConfig {

    private final boolean enabled;
    private final long thresholdMs;
    private final boolean includeThreadName;
    private final double hotspotThresholdPercent;

    private MetricsConfig(Builder builder) {
        this.enabled = builder.enabled;
        this.thresholdMs = builder.thresholdMs;
        this.includeThreadName = builder.includeThreadName;
        this.hotspotThresholdPercent = builder.hotspotThresholdPercent;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Returns a default config with all defaults applied. */
    public static MetricsConfig defaults() {
        return builder().build();
    }

    public boolean isEnabled() {
        return enabled;
    }

    /** Nodes with duration below this threshold are omitted from reports. */
    public long getThresholdMs() {
        return thresholdMs;
    }

    public boolean isIncludeThreadName() {
        return includeThreadName;
    }

    /** Percentage of root duration above which a node is flagged as a hotspot (0–100). */
    public double getHotspotThresholdPercent() {
        return hotspotThresholdPercent;
    }

    /**
     * Fluent builder for {@link MetricsConfig}.
     *
     * @since 1.0.0
     */
    public static final class Builder {

        private boolean enabled = true;
        private long thresholdMs = 0;
        private boolean includeThreadName = false;
        private double hotspotThresholdPercent = 50.0;

        private Builder() {}

        /**
         * Master switch for the library. Default: {@code true}.
         * When {@code false} all {@link Metrics} calls become no-ops with zero overhead.
         */
        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        /**
         * Minimum node duration (ms) to include in reports. Default: {@code 0} (show everything).
         * Nodes with a recorded duration below this value are omitted from both the Breakdown
         * and Hotspots sections.
         */
        public Builder thresholdMs(long thresholdMs) {
            this.thresholdMs = thresholdMs;
            return this;
        }

        /**
         * When {@code true}, the thread name is printed in the Summary section. Default: {@code false}.
         */
        public Builder includeThreadName(boolean includeThreadName) {
            this.includeThreadName = includeThreadName;
            return this;
        }

        /**
         * Percentage of total run time above which a node is flagged as a hotspot. Default: {@code 50.0}.
         * Valid range is {@code 0.0–100.0}; set to {@code 100.0} to disable hotspot detection.
         */
        public Builder hotspotThresholdPercent(double hotspotThresholdPercent) {
            this.hotspotThresholdPercent = hotspotThresholdPercent;
            return this;
        }

        /** Builds the immutable {@link MetricsConfig}. */
        public MetricsConfig build() {
            return new MetricsConfig(this);
        }
    }
}
