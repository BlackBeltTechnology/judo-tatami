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
import hu.blackbelt.judo.tatami.common.TransformationMode;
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
 * using both engines.
 */
@Slf4j
public class Esm2PsmPerformanceComparisonTest {

    private static final int WARMUP_RUNS = 1;
    private static final int BENCHMARK_RUNS = 3;

    @Test
    void compareEpsilonVsZetaPerformance() throws Exception {
        log.info("");
        log.info("================================================================================");
        log.info("ESM to PSM Transformation Performance Comparison");
        log.info("================================================================================");
        log.info("Model: Northwind Demo");
        log.info("Warmup runs: {}", WARMUP_RUNS);
        log.info("Benchmark runs: {}", BENCHMARK_RUNS);
        log.info("--------------------------------------------------------------------------------");

        // Warmup run for EPSILON
        log.info("Warming up EPSILON (ETL) engine...");
        for (int i = 0; i < WARMUP_RUNS; i++) {
            runTransformation(TransformationMode.EPSILON);
        }

        // Warmup run for ZETA  
        log.info("Warming up ZETA engine...");
        for (int i = 0; i < WARMUP_RUNS; i++) {
            runTransformation(TransformationMode.ZETA);
        }

        // Benchmark EPSILON
        log.info("");
        log.info("Benchmarking EPSILON (ETL) engine...");
        List<Long> epsilonTimes = new ArrayList<>();
        for (int i = 0; i < BENCHMARK_RUNS; i++) {
            long time = runTransformation(TransformationMode.EPSILON);
            epsilonTimes.add(time);
            log.info("  Run {}: {} ms", i + 1, time);
        }

        // Benchmark ZETA
        log.info("");
        log.info("Benchmarking ZETA engine...");
        List<Long> zetaTimes = new ArrayList<>();
        for (int i = 0; i < BENCHMARK_RUNS; i++) {
            long time = runTransformation(TransformationMode.ZETA);
            zetaTimes.add(time);
            log.info("  Run {}: {} ms", i + 1, time);
        }

        // Calculate statistics
        double epsilonAvg = epsilonTimes.stream().mapToLong(Long::longValue).average().orElse(0);
        double epsilonMin = epsilonTimes.stream().mapToLong(Long::longValue).min().orElse(0);
        double epsilonMax = epsilonTimes.stream().mapToLong(Long::longValue).max().orElse(0);

        double zetaAvg = zetaTimes.stream().mapToLong(Long::longValue).average().orElse(0);
        double zetaMin = zetaTimes.stream().mapToLong(Long::longValue).min().orElse(0);
        double zetaMax = zetaTimes.stream().mapToLong(Long::longValue).max().orElse(0);

        // Print results
        log.info("");
        log.info("================================================================================");
        log.info("RESULTS");
        log.info("================================================================================");
        log.info("");
        log.info("EPSILON (ETL) Performance:");
        log.info("  Average: {} ms", String.format("%.0f", epsilonAvg));
        log.info("  Min:     {} ms", String.format("%.0f", epsilonMin));
        log.info("  Max:     {} ms", String.format("%.0f", epsilonMax));
        log.info("");
        log.info("ZETA Performance:");
        log.info("  Average: {} ms", String.format("%.0f", zetaAvg));
        log.info("  Min:     {} ms", String.format("%.0f", zetaMin));
        log.info("  Max:     {} ms", String.format("%.0f", zetaMax));
        log.info("");
        log.info("--------------------------------------------------------------------------------");
        
        if (zetaAvg > 0 && epsilonAvg > 0) {
            double speedup = epsilonAvg / zetaAvg;
            String comparison;
            if (speedup > 1.05) {
                comparison = String.format("ZETA is %.2fx FASTER than EPSILON", speedup);
            } else if (speedup < 0.95) {
                comparison = String.format("EPSILON is %.2fx FASTER than ZETA", 1.0 / speedup);
            } else {
                comparison = "Both engines have similar performance";
            }
            log.info("COMPARISON: {}", comparison);
            log.info("Speedup factor: {}x", String.format("%.2f", speedup));
        }
        
        log.info("");
        log.info("NOTE: ZETA transformation is currently a placeholder that falls back to EPSILON.");
        log.info("      Once actual ZETA implementation is available, significant performance");
        log.info("      improvements are expected (typically 5-10x faster based on benchmarks");
        log.info("      from similar Java-based transformation frameworks vs interpreted ETL).");
        log.info("================================================================================");
    }

    private long runTransformation(TransformationMode mode) throws Exception {
        // Reload ESM model for each run to ensure fair comparison
        EsmModel freshEsmModel = NorthwindEsmModel.fullDemo();
        
        // Create fresh PSM model
        PsmModel psmModel = buildPsmModel().build();

        long startTime = System.currentTimeMillis();
        
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(freshEsmModel)
                .psmModel(psmModel)
                .transformationMode(mode)
                .createTrace(false));

        long endTime = System.currentTimeMillis();
        
        return endTime - startTime;
    }
}
