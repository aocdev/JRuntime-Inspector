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
package org.aocdev.example;

import org.aocdev.MetricScope;
import org.aocdev.Metrics;
import org.aocdev.MetricsConfig;

import java.util.List;
import java.util.Map;

/**
 * Demonstrates the jruntime-inspector library with a simulated batch import job.
 *
 * <p>Run with:
 * <pre>
 *   ./mvnw -pl metrics-example exec:java
 * </pre>
 * This generates {@code report.md} in the working directory.
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {

        // 1. Configure the library
        MetricsConfig config = MetricsConfig.builder()
                .enabled(true)
                .includeThreadName(true)
                .hotspotThresholdPercent(30.0) // flag anything > 30% of total
                .thresholdMs(0)
                .build();
        Metrics.init(config);

        // 2. Start a named run
        Metrics.startRun("daily-import-job");

        // 3. Top-level operation using try-with-resources
        try (MetricScope ignored = Metrics.track("processUsers")) {

            // 3a. Database query — the slow part
            Metrics.measure("dbQuery", Map.of("table", "users"), () -> {
                simulateWork(120);
            });

            // 3b. Parse response
            List<String> parsed = Metrics.measure("parseResponse", () -> {
                simulateWork(40);
                return List.of("Alice", "Bob", "Charlie");
            });

            // 3c. Map to domain model — nested further
            try (MetricScope ignored2 = Metrics.track("mapToDomain")) {
                for (String user : parsed) {
                    Metrics.measure("mapUser", Map.of("user", user), () -> simulateWork(10));
                }
            }
        }

        // 4. A second top-level operation (manual start/end)
        Metrics.start("sendNotifications");
        simulateWork(25);
        Metrics.end();

        // 5. End the run
        Metrics.endRun();

        // 6. Print to console and write to file
        String markdown = Metrics.report().toMarkdown();
        System.out.println(markdown);
        Metrics.report().writeToFile("report.md");
        System.out.println("Report written to report.md");
    }

    private static void simulateWork(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
