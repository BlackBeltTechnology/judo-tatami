package hu.blackbelt.judo.tatami.esm2psm;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Psm
 * %%
 * Copyright (C) 2018 - 2024 BlackBelt Technology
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
import hu.blackbelt.judo.tatami.test.profiler.ProfilingExtension;
import hu.blackbelt.judo.tatami.test.util.AbstractExternalModelTest;
import hu.blackbelt.judo.tatami.test.util.ExternalModelConfig;
import hu.blackbelt.judo.tatami.test.util.ModelComparator;
import hu.blackbelt.judo.tatami.test.util.comparison.ComparisonResult;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.SaveArguments.psmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.executeEsm2PsmTransformation;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Parametrized external model test for ESM2PSM transformation.
 *
 * <p>Model sources (merged, properties override discovered):
 * <ol>
 *   <li><b>Auto-discovery</b>: scans {@code ../../judo-tatami-tests/models/} by convention
 *       ({@code {name}/application/model/target/generated-resources/model/{name}-esm.model})</li>
 *   <li><b>Properties file</b>: {@code src/test/resources/external-model-tests.properties} for
 *       additional models (e.g., rackinspect) or parameter overrides (warmup, iterations, parallel)</li>
 * </ol>
 *
 * # Extended format with warmup and iterations
 * mymodel=/path/to/models;warmup=true;iterations=3;parallel=true
 * </pre>
 *
 * <p>Run with: {@code mvn test -pl judo-tatami-esm2psm -Dtest=Esm2PsmExternalModelTest -Pperformance}
 *
 * <p>Configuration via system properties:
 * <ul>
 *   <li><b>Transformation mode:</b></li>
 *   <li>{@code judo.test.transformation.mode} - ZETA, ETL, or DUAL (default: DUAL)</li>
 *   <li>{@code judo.test.profiler.enabled} - enable JVM profiling (default: false)</li>
 *   <li><b>Comparison options:</b></li>
 *   <li>{@code judo.test.comparison.mode} - STRICT, STRUCTURAL, or LENIENT (default: STRUCTURAL)</li>
 *   <li>{@code judo.test.comparison.maxDifferences} - max differences to report (default: 50)</li>
 *   <li>{@code judo.test.comparison.xmiIds} - enable XMI ID comparison (default: false)</li>
 *   <li>{@code judo.test.comparison.structural} - enable checksum-based structural comparison (default: false)</li>
 *   <li>{@code judo.test.structural.exportJson} - export model structures to JSON (default: false)</li>
 *   <li>{@code judo.test.structural.outputDir} - JSON output directory (default: target/comparison)</li>
 * </ul>
 *
 * <p>Usage examples:
 * <pre>
 * # ZETA-only for profiling (recommended)
 * mvn test -Dtest=Esm2PsmExternalModelTest -Djudo.test.transformation.mode=ZETA -Pperformance
 *
 * # Full validation with comparison (default)
 * mvn test -Dtest=Esm2PsmExternalModelTest -Djudo.test.transformation.mode=DUAL -Pperformance
 *
 * # Strict comparison with XMI IDs
 * mvn test -Dtest=Esm2PsmExternalModelTest -Djudo.test.comparison.mode=STRICT -Djudo.test.comparison.xmiIds=true -Pperformance
 * </pre>
 */
@Slf4j
@Tag("performance")
@ExtendWith(ProfilingExtension.class)
@Profile(thresholdMs = 100)
public class Esm2PsmExternalModelTest extends AbstractExternalModelTest {

    private static final String TARGET_TEST_CLASSES = "target/test-classes";

    @ParameterizedTest(name = "{0}")
    @MethodSource("externalModels")
    void testExternalModel(ExternalModelConfig config) throws Exception {
        // Skip if model directory doesn't exist
        Assumptions.assumeTrue(checkModelExists(config),
                "Model directory does not exist: " + config.modelDirectory());

        logTestHeader("ESM2PSM", config);

        Path modelFile = config.getModelFile("esm");
        assertTrue(modelFile.toFile().exists(),
                "ESM model file not found: " + modelFile + "\n" +
                "Expected file: " + config.modelName() + "-esm.model");

        log.info("Model file: {}", modelFile);
        log.info("Model file size: {} KB", modelFile.toFile().length() / 1024);

        boolean parallelMode = isParallelEnabled(config);
        log.info("Parallel mode: {}", parallelMode);

        // Optional warmup (only for engines that will be used)
        if (config.isWarmupEnabled()) {
            log.info("");
            log.info("--- Warmup ---");
            if (shouldRunEtl()) {
                log.info("Warming up ETL...");
                EsmModel warmupEtl = loadEsmModel(modelFile);
                executeTransformation(warmupEtl, TransformationMode.ETL, false);
            }
            if (shouldRunZeta()) {
                log.info("Warming up ZETA...");
                EsmModel warmupZeta = loadEsmModel(modelFile);
                executeTransformation(warmupZeta, TransformationMode.ZETA, parallelMode);
            }
            log.info("Warmup complete");
        }

        // Count input elements
        EsmModel countModel = loadEsmModel(modelFile);
        int totalElements = countElements(countModel.getResourceSet());
        log.info("");
        log.info("Model statistics:");
        log.info("  Total ESM Elements: {}", totalElements);

        // ETL measurement (if enabled)
        long etlTime = 0;
        int etlElementCount = 0;
        PsmModel etlResult = null;
        Map<String, Integer> etlTypeCounts = null;

        if (shouldRunEtl()) {
            log.info("");
            log.info("--- ETL Transformation (measured) ---");
            long etlTotalTime = 0;
            for (int i = 0; i < config.getIterations(); i++) {
                EsmModel etlModel = loadEsmModel(modelFile);
                long etlStart = System.currentTimeMillis();
                etlResult = executeTransformation(etlModel, TransformationMode.ETL, false);
                etlTotalTime += System.currentTimeMillis() - etlStart;
                etlElementCount = countPsmElements(etlResult);
            }
            etlTime = etlTotalTime / config.getIterations();
            etlTypeCounts = countElementsByType(etlResult);
            log.info("ETL completed in {}ms (avg of {}), produced {} PSM elements",
                    etlTime, config.getIterations(), etlElementCount);
        }

        // ZETA measurement (if enabled)
        long zetaTime = 0;
        int zetaElementCount = 0;
        PsmModel zetaResult = null;
        Map<String, Integer> zetaTypeCounts = null;

        if (shouldRunZeta()) {
            log.info("");
            log.info("--- ZETA Transformation (measured, parallel={}) ---", parallelMode);
            long zetaTotalTime = 0;
            for (int i = 0; i < config.getIterations(); i++) {
                EsmModel zetaModel = loadEsmModel(modelFile);
                long zetaStart = System.currentTimeMillis();
                zetaResult = executeTransformation(zetaModel, TransformationMode.ZETA, parallelMode);
                zetaTotalTime += System.currentTimeMillis() - zetaStart;
                zetaElementCount = countPsmElements(zetaResult);
            }
            zetaTime = zetaTotalTime / config.getIterations();
            zetaTypeCounts = countElementsByType(zetaResult);
            log.info("Zeta completed in {}ms (avg of {}), produced {} PSM elements",
                    zetaTime, config.getIterations(), zetaElementCount);
        }

        // Results output depends on mode
        if (shouldCompareResults()) {
            // DUAL mode: save models, compare, and show comparison results
            saveModelsForDebugging(config, etlResult, zetaResult);
            logElementTypeComparison(etlTypeCounts, zetaTypeCounts);
            printResults(config.modelName() + " ESM2PSM", totalElements,
                    etlTime, zetaTime, etlElementCount, zetaElementCount, "PSM Elements");

            // Get resources for comparison
            var etlResource = etlResult.getResource();
            var zetaResource = zetaResult.getResource();

            // Export model structures if enabled
            exportModelStructures(etlResource, zetaResource, config.modelName() + "-esm2psm");

            // Model comparison
            log.info("");
            log.info("--- Model Comparison ---");

            // Assertions for element counts
            assertEquals(etlElementCount, zetaElementCount,
                    "Element count mismatch between ETL and Zeta");
            assertElementTypeCounts(etlTypeCounts, zetaTypeCounts);

            if (isStructuralComparisonEnabled()) {
                log.info("Using structural comparison (checksum-based)");
                ComparisonResult structuralResult = compareModelsStructural(etlResource, zetaResource);

                if (structuralResult.isMatch()) {
                    log.info("SUCCESS: ETL and Zeta models are STRUCTURALLY EQUIVALENT");
                } else {
                    log.error("Structural comparison found {} difference(s)", structuralResult.getDifferenceCount());
                    fail("ETL and Zeta models are not structurally equivalent: " +
                            structuralResult.getDifferenceCount() + " differences found");
                }
            } else {
                log.info("Comparison mode: {}", ModelComparator.getConfiguredMode());
                ModelComparator.ComparisonResult result = ModelComparator.compare(
                        etlResource.getContents().get(0),
                        zetaResource.getContents().get(0),
                        ModelComparator.getConfiguredMode()
                );

                if (result.isEquivalent()) {
                    log.info("SUCCESS: ETL and Zeta models are EQUIVALENT");
                } else {
                    log.error("Models have {} difference(s):\n{}",
                            result.getDifferenceList().size(), result.getSummary());
                    fail("ETL and Zeta models are not equivalent:\n" + result.getDetailedReport());
                }
            }
        } else {
            // Single engine mode: just report results
            log.info("");
            log.info("================================================================");
            log.info("RESULTS: {} ESM2PSM ({} elements)", config.modelName(), totalElements);
            log.info("================================================================");

            if (shouldRunZeta()) {
                log.info("ZETA Time: {}ms", zetaTime);
                log.info("ZETA PSM Elements: {}", zetaElementCount);
                log.info("ZETA Throughput: {}/s", zetaTime > 0 ? totalElements / (zetaTime / 1000.0) : 0);

                // Save ZETA model for inspection
                if (zetaResult != null) {
                    try {
                        zetaResult.savePsmModel(psmSaveArgumentsBuilder()
                                .file(new File(TARGET_TEST_CLASSES, config.modelName() + "-zeta-psm.model")));
                        log.info("ZETA model saved to {}", TARGET_TEST_CLASSES);
                    } catch (Exception e) {
                        log.warn("Failed to save ZETA model: {}", e.getMessage());
                    }
                }
            }

            if (shouldRunEtl()) {
                log.info("ETL Time: {}ms", etlTime);
                log.info("ETL PSM Elements: {}", etlElementCount);
                log.info("ETL Throughput: {}/s", etlTime > 0 ? totalElements / (etlTime / 1000.0) : 0);

                // Save ETL model for inspection
                if (etlResult != null) {
                    try {
                        etlResult.savePsmModel(psmSaveArgumentsBuilder()
                                .file(new File(TARGET_TEST_CLASSES, config.modelName() + "-etl-psm.model")));
                        log.info("ETL model saved to {}", TARGET_TEST_CLASSES);
                    } catch (Exception e) {
                        log.warn("Failed to save ETL model: {}", e.getMessage());
                    }
                }
            }

            log.info("================================================================");
        }
    }

    static Stream<ExternalModelConfig> externalModels() {
        // Auto-discover models from tatami-tests
        Stream<ExternalModelConfig> discovered = discoverModels(
                Paths.get("../../judo-tatami-tests/models"),
                "esm",
                "application/model/target/generated-resources/model"
        );

        // Also load from properties file (for additional models like rackinspect, or parameter overrides)
        Stream<ExternalModelConfig> configured = loadModelConfigs(Esm2PsmExternalModelTest.class);

        // Merge: properties-based configs override discovered ones by name
        Map<String, ExternalModelConfig> merged = new java.util.LinkedHashMap<>();
        discovered.forEach(c -> merged.put(c.modelName(), c));
        configured.forEach(c -> merged.put(c.modelName(), c));
        return merged.values().stream();
    }

    private EsmModel loadEsmModel(Path modelFile) throws Exception {
        return EsmModel.loadEsmModel(
                EsmModel.LoadArguments.esmLoadArgumentsBuilder()
                        .file(modelFile.toFile())
                        .build());
    }

    private PsmModel executeTransformation(EsmModel esmModel, TransformationMode mode, boolean parallel) throws Exception {
        PsmModel psmModel = buildPsmModel().build();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(psmModel)
                .parallel(parallel)
                .transformationMode(mode));
        return psmModel;
    }

    private int countPsmElements(PsmModel model) {
        int count = 0;
        TreeIterator<EObject> iterator = model.getResource().getAllContents();
        while (iterator.hasNext()) {
            iterator.next();
            count++;
        }
        return count;
    }

    private Map<String, Integer> countElementsByType(PsmModel model) {
        Map<String, Integer> counts = new TreeMap<>();
        TreeIterator<EObject> iterator = model.getResource().getAllContents();
        while (iterator.hasNext()) {
            EObject element = iterator.next();
            String typeName = element.eClass().getName();
            counts.merge(typeName, 1, Integer::sum);
        }
        return counts;
    }

    private void logElementTypeComparison(Map<String, Integer> etlCounts, Map<String, Integer> zetaCounts) {
        log.info("");
        log.info("--- Element Type Count Comparison ---");
        Set<String> allTypes = new TreeSet<>();
        allTypes.addAll(etlCounts.keySet());
        allTypes.addAll(zetaCounts.keySet());

        boolean hasTypeDifference = false;
        for (String type : allTypes) {
            int etlCount = etlCounts.getOrDefault(type, 0);
            int zetaCount = zetaCounts.getOrDefault(type, 0);
            if (etlCount != zetaCount) {
                log.warn("  {} ETL={} Zeta={} diff={}", type, etlCount, zetaCount, zetaCount - etlCount);
                hasTypeDifference = true;
            }
        }
        if (!hasTypeDifference) {
            log.info("  All {} element types match exactly", allTypes.size());
        }
    }

    private void assertElementTypeCounts(Map<String, Integer> etlCounts, Map<String, Integer> zetaCounts) {
        Set<String> allTypes = new TreeSet<>();
        allTypes.addAll(etlCounts.keySet());
        allTypes.addAll(zetaCounts.keySet());

        for (String type : allTypes) {
            int etlCount = etlCounts.getOrDefault(type, 0);
            int zetaCount = zetaCounts.getOrDefault(type, 0);
            assertEquals(etlCount, zetaCount, "Element type count mismatch for " + type);
        }
    }

    private void saveModelsForDebugging(ExternalModelConfig config, PsmModel etlModel, PsmModel zetaModel) {
        try {
            etlModel.savePsmModel(psmSaveArgumentsBuilder()
                    .file(new File(TARGET_TEST_CLASSES, config.modelName() + "-etl-psm.model")));
            zetaModel.savePsmModel(psmSaveArgumentsBuilder()
                    .file(new File(TARGET_TEST_CLASSES, config.modelName() + "-zeta-psm.model")));
            log.info("Models saved to {} for debugging", TARGET_TEST_CLASSES);
        } catch (Exception e) {
            log.warn("Failed to save models for debugging: {}", e.getMessage());
        }
    }

    private boolean isParallelEnabled(ExternalModelConfig config) {
        return Boolean.parseBoolean(config.parameters().getOrDefault("parallel", "false"));
    }
}
