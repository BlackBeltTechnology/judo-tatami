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

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.executeEsm2PsmTransformation;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;

/**
 * Performance comparison test between Epsilon ETL and Zeta transformation modes.
 *
 * This test measures and compares the execution time of ESM to PSM transformations
 * using ETL, ZETA Sequential, and ZETA Parallel modes.
 */
@Slf4j
public class Esm2PsmPerformanceComparisonTest {

    private static final int WARMUP_RUNS = 2;
    private static final int BENCHMARK_RUNS = 3;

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
            long time = runTransformation(TransformationMode.ETL, false);
            etlTimes.add(time);
            log.info("  Run {}: {} ms", i + 1, time);
        }

        // Benchmark ZETA Sequential
        log.info("");
        log.info("Benchmarking ZETA Sequential engine...");
        List<Long> zetaSeqTimes = new ArrayList<>();
        for (int i = 0; i < BENCHMARK_RUNS; i++) {
            long time = runTransformation(TransformationMode.ZETA, false);
            zetaSeqTimes.add(time);
            log.info("  Run {}: {} ms", i + 1, time);
        }

        // Benchmark ZETA Parallel
        log.info("");
        log.info("Benchmarking ZETA Parallel engine...");
        List<Long> zetaParTimes = new ArrayList<>();
        for (int i = 0; i < BENCHMARK_RUNS; i++) {
            long time = runTransformation(TransformationMode.ZETA, true);
            zetaParTimes.add(time);
            log.info("  Run {}: {} ms", i + 1, time);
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
        log.info("                        ETL          ZETA Seq      ZETA Par");
        log.info("----------------------------------------------------------------");
        log.info("Average:       {} ms      {} ms      {} ms",
                String.format("%6.0f", etlStats.avg),
                String.format("%6.0f", zetaSeqStats.avg),
                String.format("%6.0f", zetaParStats.avg));
        log.info("Min:           {} ms      {} ms      {} ms",
                String.format("%6.0f", etlStats.min),
                String.format("%6.0f", zetaSeqStats.min),
                String.format("%6.0f", zetaParStats.min));
        log.info("Max:           {} ms      {} ms      {} ms",
                String.format("%6.0f", etlStats.max),
                String.format("%6.0f", zetaSeqStats.max),
                String.format("%6.0f", zetaParStats.max));
        log.info("");
        log.info("----------------------------------------------------------------");
        log.info("SPEEDUP vs ETL:");
        log.info("  ZETA Sequential: {}x", String.format("%6.2f", etlStats.avg / zetaSeqStats.avg));
        log.info("  ZETA Parallel:   {}x", String.format("%6.2f", etlStats.avg / zetaParStats.avg));
        log.info("");
        log.info("ZETA Parallel vs Sequential: {}x", String.format("%.2f", zetaSeqStats.avg / zetaParStats.avg));
        log.info("================================================================================");
    }

    private long runTransformation(TransformationMode mode, boolean parallel) throws Exception {
        // Reload ESM model for each run to ensure fair comparison
        EsmModel freshEsmModel = NorthwindEsmModel.fullDemo();

        // Create fresh PSM model
        PsmModel psmModel = buildPsmModel().build();

        long startTime = System.currentTimeMillis();

        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(freshEsmModel)
                .psmModel(psmModel)
                .transformationMode(mode)
                .parallel(parallel)
                .createTrace(false));

        long endTime = System.currentTimeMillis();

        return endTime - startTime;
    }

    private BenchmarkStats calculateStats(List<Long> times) {
        BenchmarkStats stats = new BenchmarkStats();
        stats.avg = times.stream().mapToLong(Long::longValue).average().orElse(0);
        stats.min = times.stream().mapToLong(Long::longValue).min().orElse(0);
        stats.max = times.stream().mapToLong(Long::longValue).max().orElse(0);
        return stats;
    }

    private static class BenchmarkStats {
        double avg;
        double min;
        double max;
    }
}
