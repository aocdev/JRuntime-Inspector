package org.aocdev;

/**
 * Configuration for the metrics library.
 * Obtain an instance via the builder: {@code MetricsConfig.builder().enabled(true).build()}.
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

    public static final class Builder {

        private boolean enabled = true;
        private long thresholdMs = 0;
        private boolean includeThreadName = false;
        private double hotspotThresholdPercent = 50.0;

        private Builder() {}

        public Builder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }

        public Builder thresholdMs(long thresholdMs) {
            this.thresholdMs = thresholdMs;
            return this;
        }

        public Builder includeThreadName(boolean includeThreadName) {
            this.includeThreadName = includeThreadName;
            return this;
        }

        public Builder hotspotThresholdPercent(double hotspotThresholdPercent) {
            this.hotspotThresholdPercent = hotspotThresholdPercent;
            return this;
        }

        public MetricsConfig build() {
            return new MetricsConfig(this);
        }
    }
}
