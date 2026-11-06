package hu.blackbelt.judo.tatami.esm2psm;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Psm
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.test.profiler.Profile;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.executeEsm2PsmTransformation;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;

/**
 * Performance comparison test between Epsilon ETL and Zeta transformation modes.
 *
 * <p>This test measures and compares the execution time of ESM to PSM transformations
 * using ETL, ZETA Sequential, and ZETA Parallel modes.</p>
 *
 * <p>JVM Profiling improvements based on Zeta framework best practices:</p>
 * <ul>
 *   <li>Configurable warmup and measurement iterations via system properties</li>
 *   <li>Nanosecond precision timing for accurate measurements</li>
 *   <li>Standard deviation calculation for statistical significance</li>
 *   <li>Tagged with "performance" for selective test execution</li>
 * </ul>
 *
 * <p>Configuration via system properties:</p>
 * <ul>
 *   <li>{@code esm2psm.test.warmup} - Warmup iterations (default: 3)</li>
 *   <li>{@code esm2psm.test.iterations} - Measurement iterations (default: 5)</li>
 * </ul>
 *
 * <p>Run with: {@code mvn test -Dtest=Esm2PsmPerformanceComparisonTest -Dgroups=performance}</p>
 *
 * <h3>JVM Profiler Support</h3>
 * <p>This test class is annotated with {@code @Profile} to enable JVM profiling using async-profiler.
 * The profiling is configured with:</p>
 * <ul>
 *   <li>{@code thresholdMs = 100} - Only profile tests taking longer than 100ms</li>
 *   <li>{@code format = "collapsed"} - Output in collapsed stack format for flame graph generation</li>
 *   <li>{@code event = "cpu"} - Profile CPU usage</li>
 * </ul>
 *
 * <p>Override profiler settings via system properties:</p>
 * <ul>
 *   <li>{@code -Djudo.test.profiler.enabled=true} - Enable profiling</li>
 *   <li>{@code -Djudo.test.profiler.outputPath=target/profiler-output/} - Output directory</li>
 *   <li>{@code -Djudo.test.profiler.format=collapsed} - Output format (collapsed, flamegraph, jfr)</li>
 *   <li>{@code -Djudo.test.profiler.event=cpu} - Profiling event (cpu, wall, alloc, lock)</li>
 *   <li>{@code -Djudo.test.profiler.thresholdMs=100} - Minimum test duration to profile</li>
 * </ul>
 *
 * <p>Run with profiling: {@code mvn test -pl judo-tatami-esm2psm -Pperformance-profiled}</p>
 */
@Slf4j
@Tag("performance")
@Profile(thresholdMs = 100)
public class Esm2PsmPerformanceComparisonTest {

    /** System property for warmup iterations */
    public static final String PROP_WARMUP = "esm2psm.test.warmup";

    /** System property for measurement iterations */
    public static final String PROP_ITERATIONS = "esm2psm.test.iterations";

    /** Default warmup iterations (allows JIT compilation to stabilize) */
    private static final int DEFAULT_WARMUP_RUNS = 3;

    /** Default measurement iterations */
    private static final int DEFAULT_BENCHMARK_RUNS = 5;

    /** Configured warmup iterations */
    private static final int WARMUP_RUNS = Integer.getInteger(PROP_WARMUP, DEFAULT_WARMUP_RUNS);

    /** Configured measurement iterations */
    private static final int BENCHMARK_RUNS = Integer.getInteger(PROP_ITERATIONS, DEFAULT_BENCHMARK_RUNS);

    @Test
    void compareAllTransformationModes() throws Exception {
        log.info("");
        log.info("================================================================================");
        log.info("ESM to PSM Transformation Performance Comparison");
        log.info("================================================================================");
        log.info("Model: Northwind Demo");
        log.info("Warmup runs: {}", WARMUP_RUNS);
        log.info("Benchmark runs: {}", BENCHMARK_RUNS);
        log.info("--------------------------------------------------------------------------------");

        // Warmup all engines
        log.info("Warming up ETL engine...");
        for (int i = 0; i < WARMUP_RUNS; i++) {
            runTransformation(TransformationMode.ETL, false);
        }

        log.info("Warming up ZETA Sequential engine...");
        for (int i = 0; i < WARMUP_RUNS; i++) {
            runTransformation(TransformationMode.ZETA, false);
        }

        log.info("Warming up ZETA Parallel engine...");
        for (int i = 0; i < WARMUP_RUNS; i++) {
            runTransformation(TransformationMode.ZETA, true);
        }

        // Benchmark ETL
        log.info("");
        log.info("Benchmarking ETL engine...");
        List<Long> etlTimes = new ArrayList<>();
        for (int i = 0; i < BENCHMARK_RUNS; i++) {
            long timeNanos = runTransformation(TransformationMode.ETL, false);
            etlTimes.add(timeNanos);
            log.info("  Run {}: {} ms", i + 1, String.format("%.2f", timeNanos / 1_000_000.0));
        }

        // Benchmark ZETA Sequential
        log.info("");
        log.info("Benchmarking ZETA Sequential engine...");
        List<Long> zetaSeqTimes = new ArrayList<>();
        for (int i = 0; i < BENCHMARK_RUNS; i++) {
            long timeNanos = runTransformation(TransformationMode.ZETA, false);
            zetaSeqTimes.add(timeNanos);
            log.info("  Run {}: {} ms", i + 1, String.format("%.2f", timeNanos / 1_000_000.0));
        }

        // Benchmark ZETA Parallel
        log.info("");
        log.info("Benchmarking ZETA Parallel engine...");
        List<Long> zetaParTimes = new ArrayList<>();
        for (int i = 0; i < BENCHMARK_RUNS; i++) {
            long timeNanos = runTransformation(TransformationMode.ZETA, true);
            zetaParTimes.add(timeNanos);
            log.info("  Run {}: {} ms", i + 1, String.format("%.2f", timeNanos / 1_000_000.0));
        }

        // Calculate statistics
        BenchmarkStats etlStats = calculateStats(etlTimes);
        BenchmarkStats zetaSeqStats = calculateStats(zetaSeqTimes);
        BenchmarkStats zetaParStats = calculateStats(zetaParTimes);

        // Print results
        log.info("");
        log.info("================================================================================");
        log.info("RESULTS - Northwind Demo Model");
        log.info("================================================================================");
        log.info("");
        log.info("                          ETL            ZETA Seq        ZETA Par");
        log.info("------------------------------------------------------------------------");
        log.info("Average:        {} ms     {} ms     {} ms",
                String.format("%8.2f", etlStats.avg),
                String.format("%8.2f", zetaSeqStats.avg),
                String.format("%8.2f", zetaParStats.avg));
        log.info("Std Dev:        {} ms     {} ms     {} ms",
                String.format("%8.2f", etlStats.stdDev),
                String.format("%8.2f", zetaSeqStats.stdDev),
                String.format("%8.2f", zetaParStats.stdDev));
        log.info("Min:            {} ms     {} ms     {} ms",
                String.format("%8.2f", etlStats.min),
                String.format("%8.2f", zetaSeqStats.min),
                String.format("%8.2f", zetaParStats.min));
        log.info("Max:            {} ms     {} ms     {} ms",
                String.format("%8.2f", etlStats.max),
                String.format("%8.2f", zetaSeqStats.max),
                String.format("%8.2f", zetaParStats.max));
        log.info("");
        log.info("------------------------------------------------------------------------");
        log.info("SUMMARY:");
        log.info("  ETL:           {}", etlStats.format());
        log.info("  ZETA Seq:      {}", zetaSeqStats.format());
        log.info("  ZETA Par:      {}", zetaParStats.format());
        log.info("");
        log.info("------------------------------------------------------------------------");
        log.info("SPEEDUP vs ETL:");
        log.info("  ZETA Sequential: {}x", String.format("%6.2f", etlStats.avg / zetaSeqStats.avg));
        log.info("  ZETA Parallel:   {}x", String.format("%6.2f", etlStats.avg / zetaParStats.avg));
        log.info("");
        log.info("ZETA Parallel vs Sequential: {}x", String.format("%.2f", zetaSeqStats.avg / zetaParStats.avg));
        log.info("================================================================================");
    }

    /**
     * Run a single transformation and return execution time in nanoseconds.
     *
     * @param mode transformation mode (ETL or ZETA)
     * @param parallel whether to use parallel execution (ZETA only)
     * @return execution time in nanoseconds
     */
    private long runTransformation(TransformationMode mode, boolean parallel) throws Exception {
        // Reload ESM model for each run to ensure fair comparison
        EsmModel freshEsmModel = NorthwindEsmModel.fullDemo();

        // Create fresh PSM model
        PsmModel psmModel = buildPsmModel().build();

        // Use nanosecond precision for more accurate measurements
        long startTime = System.nanoTime();

        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(freshEsmModel)
                .psmModel(psmModel)
                .transformationMode(mode)
                .parallel(parallel)
                .createTrace(false));

        long endTime = System.nanoTime();

        return endTime - startTime;
    }

    /**
     * Calculate benchmark statistics from timing data.
     *
     * @param timesNanos list of execution times in nanoseconds
     * @return statistics including average, min, max, and standard deviation
     */
    private BenchmarkStats calculateStats(List<Long> timesNanos) {
        BenchmarkStats stats = new BenchmarkStats();

        // Convert to milliseconds for reporting
        List<Double> timesMs = timesNanos.stream()
                .map(ns -> ns / 1_000_000.0)
                .toList();

        stats.avg = timesMs.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        stats.min = timesMs.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        stats.max = timesMs.stream().mapToDouble(Double::doubleValue).max().orElse(0);

        // Calculate standard deviation
        if (timesMs.size() > 1) {
            double sumSquaredDiff = timesMs.stream()
                    .mapToDouble(t -> Math.pow(t - stats.avg, 2))
                    .sum();
            stats.stdDev = Math.sqrt(sumSquaredDiff / (timesMs.size() - 1));
        } else {
            stats.stdDev = 0;
        }

        return stats;
    }

    /**
     * Benchmark statistics container.
     */
    private static class BenchmarkStats {
        /** Average execution time in milliseconds */
        double avg;
        /** Minimum execution time in milliseconds */
        double min;
        /** Maximum execution time in milliseconds */
        double max;
        /** Standard deviation in milliseconds */
        double stdDev;

        /**
         * Format statistics as a summary string.
         */
        String format() {
            return String.format("%.2f ± %.2f ms (min: %.2f, max: %.2f)",
                    avg, stdDev, min, max);
        }
    }
}
