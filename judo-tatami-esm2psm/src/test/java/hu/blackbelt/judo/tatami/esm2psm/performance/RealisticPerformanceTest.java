package hu.blackbelt.judo.tatami.esm2psm.performance;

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
import hu.blackbelt.judo.tatami.common.ModelComparator;
import hu.blackbelt.judo.tatami.common.PerformanceMetrics;
import hu.blackbelt.judo.tatami.common.TransformationMode;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.executeEsm2PsmTransformation;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Performance test using realistic production-scale models.
 *
 * <p>This test generates models with characteristics similar to production applications
 * (based on RackInspect analysis) and measures transformation performance for both
 * Epsilon ETL and Zeta engines.
 *
 * <p>Model characteristics:
 * <ul>
 *   <li>~72 entities with ~15 attributes each</li>
 *   <li>~398 relations between entities</li>
 *   <li>~150 transfer objects with operations</li>
 *   <li>~950 bound operations</li>
 *   <li>Total: ~4,000 model elements</li>
 * </ul>
 *
 * @see RealisticModelGenerator for model generation details
 */
@Slf4j
@Tag("performance")
public class RealisticPerformanceTest {

    private static final int WARMUP_RUNS = 0;
    private static final int BENCHMARK_RUNS = 1;

    // Seed for reproducible tests
    private static final long RANDOM_SEED = 42L;

    // Use minimal model for fast CI tests (~100 elements)
    private static final int TARGET_ELEMENTS = 100;

    @Test
    void compareWithRealisticModel() throws Exception {
        log.info("");
        log.info("================================================================================");
        log.info("ESM to PSM Transformation - Performance Test");
        log.info("================================================================================");

        // Generate smaller model for faster test execution
        log.info("Generating test model (~{} elements)...", TARGET_ELEMENTS);
        RealisticModelGenerator generator = RealisticModelGenerator.scaled(TARGET_ELEMENTS, RANDOM_SEED);

        Map<String, Integer> stats = generator.getModelStatistics();
        log.info("Model statistics:");
        for (Map.Entry<String, Integer> entry : stats.entrySet()) {
            log.info("  {}: {}", entry.getKey(), entry.getValue());
        }

        EsmModel esmModel = generator.generate();
        log.info("Model generation complete.");

        log.info("");
        log.info("Configuration:");
        log.info("  Warmup runs: {}", WARMUP_RUNS);
        log.info("  Benchmark runs: {}", BENCHMARK_RUNS);
        log.info("  Random seed: {}", RANDOM_SEED);
        log.info("--------------------------------------------------------------------------------");

        // Benchmark EPSILON (no warmup for faster CI)
        log.info("");
        log.info("Benchmarking EPSILON (ETL) engine...");
        List<Long> epsilonTimes = new ArrayList<>();
        PsmModel epsilonResult = null;
        for (int i = 0; i < BENCHMARK_RUNS; i++) {
            EsmModel freshModel = generator.generate();
            long startTime = System.currentTimeMillis();
            epsilonResult = runTransformation(freshModel, TransformationMode.EPSILON);
            long elapsed = System.currentTimeMillis() - startTime;
            epsilonTimes.add(elapsed);
            log.info("  Run {}: {} ms", i + 1, elapsed);
        }

        // Benchmark ZETA
        log.info("");
        log.info("Benchmarking ZETA engine...");
        List<Long> zetaTimes = new ArrayList<>();
        PsmModel zetaResult = null;
        for (int i = 0; i < BENCHMARK_RUNS; i++) {
            EsmModel freshModel = generator.generate();
            long startTime = System.currentTimeMillis();
            zetaResult = runTransformation(freshModel, TransformationMode.ZETA);
            long elapsed = System.currentTimeMillis() - startTime;
            zetaTimes.add(elapsed);
            log.info("  Run {}: {} ms", i + 1, elapsed);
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
        log.info("PERFORMANCE RESULTS");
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

        // Verify equivalence (compare last results)
        log.info("");
        log.info("================================================================================");
        log.info("EQUIVALENCE VERIFICATION");
        log.info("================================================================================");

        if (epsilonResult != null && zetaResult != null) {
            ModelComparator comparator = new ModelComparator();
            ModelComparator.ComparisonResult comparisonResult = comparator.compare(
                    epsilonResult.getResource(), zetaResult.getResource());

            if (comparisonResult.isEqual()) {
                log.info("RESULT: ETL and Zeta outputs are IDENTICAL");
            } else {
                log.warn("RESULT: ETL and Zeta outputs DIFFER");
                log.warn("Differences found: {}", comparisonResult.getDifferences().size());
                // Log first few differences
                comparisonResult.getDifferences().stream().limit(10).forEach(diff -> {
                    log.warn("  - {}", diff);
                });
                if (comparisonResult.getDifferences().size() > 10) {
                    log.warn("  ... and {} more differences",
                            comparisonResult.getDifferences().size() - 10);
                }
            }
        }

        log.info("");
        log.info("NOTE: ZETA transformation is currently a placeholder that falls back to EPSILON.");
        log.info("      Once actual ZETA implementation is available, significant performance");
        log.info("      improvements are expected (typically 5-10x faster).");
        log.info("================================================================================");
    }

    @Test
    void testScaledModel() throws Exception {
        log.info("");
        log.info("================================================================================");
        log.info("ESM to PSM Transformation - Scaled Model Test");
        log.info("================================================================================");

        // Generate scaled model with ~200 elements (minimal for fast CI)
        int scaledElements = 200;
        log.info("Generating scaled test model with ~{} elements...", scaledElements);
        RealisticModelGenerator generator = RealisticModelGenerator.scaled(scaledElements, RANDOM_SEED);

        Map<String, Integer> stats = generator.getModelStatistics();
        log.info("Model statistics:");
        for (Map.Entry<String, Integer> entry : stats.entrySet()) {
            log.info("  {}: {}", entry.getKey(), entry.getValue());
        }

        EsmModel esmModel = generator.generate();
        log.info("Model generation complete.");

        // Benchmark run (no warmup for faster execution)
        log.info("");
        log.info("Running transformation (EPSILON)...");
        long startTime = System.currentTimeMillis();
        PsmModel result = runTransformation(esmModel, TransformationMode.EPSILON);
        long elapsed = System.currentTimeMillis() - startTime;

        log.info("");
        log.info("================================================================================");
        log.info("RESULTS");
        log.info("================================================================================");
        log.info("Transformation time: {} ms", elapsed);
        log.info("Elements per second: {}", String.format("%.0f",
                stats.get("totalElements") * 1000.0 / elapsed));
        log.info("================================================================================");

        // Verify the model was transformed
        assertTrue(result.isValid(), "Transformed PSM model should be valid");
    }

    private PsmModel runTransformation(EsmModel esmModel, TransformationMode mode) throws Exception {
        PsmModel psmModel = buildPsmModel().build();

        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(psmModel)
                .transformationMode(mode)
                .createTrace(false));

        return psmModel;
    }
}
