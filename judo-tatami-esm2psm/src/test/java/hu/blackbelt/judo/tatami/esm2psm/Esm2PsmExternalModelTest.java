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

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.test.util.AbstractExternalModelTest;
import hu.blackbelt.judo.tatami.test.util.ExternalModelConfig;
import hu.blackbelt.judo.tatami.test.util.ModelComparator;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.SaveArguments.psmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.executeEsm2PsmTransformation;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Parametrized external model test for ESM2PSM transformation.
 *
 * <p>Configure external models in {@code src/test/resources/external-model-tests.properties}:
 * <pre>
 * # Simple format
 * rackinspect=../../../../rackinspect/application/model/target/generated-resources/model
 *
 * # Extended format with warmup and iterations
 * mymodel=/path/to/models;warmup=true;iterations=3;parallel=true
 * </pre>
 *
 * <p>Run with: {@code mvn test -pl judo-tatami-esm2psm -Dtest=Esm2PsmExternalModelTest -DexcludedGroups=}
 *
 * <p>Configuration via system properties:
 * <ul>
 *   <li>{@code judo.test.comparison.mode} - STRICT, STRUCTURAL, or LENIENT (default: STRUCTURAL)</li>
 *   <li>{@code judo.test.comparison.maxDifferences} - max differences to report (default: 50)</li>
 *   <li>{@code judo.test.comparison.xmiIds} - enable XMI ID comparison (default: false)</li>
 * </ul>
 */
@Slf4j
@Tag("performance")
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
        log.info("Comparison mode: {}", ModelComparator.getConfiguredMode());

        boolean parallelMode = isParallelEnabled(config);
        log.info("Parallel mode: {}", parallelMode);

        // Optional warmup
        if (config.isWarmupEnabled()) {
            log.info("");
            log.info("--- Warmup ---");
            log.info("Warming up ETL...");
            EsmModel warmupEtl = loadEsmModel(modelFile);
            executeTransformation(warmupEtl, TransformationMode.ETL, false);

            log.info("Warming up ZETA...");
            EsmModel warmupZeta = loadEsmModel(modelFile);
            executeTransformation(warmupZeta, TransformationMode.ZETA, parallelMode);
            log.info("Warmup complete");
        }

        // Count input elements
        EsmModel countModel = loadEsmModel(modelFile);
        int totalElements = countElements(countModel.getResourceSet());
        log.info("");
        log.info("Model statistics:");
        log.info("  Total ESM Elements: {}", totalElements);

        // ETL measurement
        log.info("");
        log.info("--- ETL Transformation (measured) ---");
        long etlTotalTime = 0;
        int etlElementCount = 0;
        PsmModel etlResult = null;
        for (int i = 0; i < config.getIterations(); i++) {
            EsmModel etlModel = loadEsmModel(modelFile);
            long etlStart = System.currentTimeMillis();
            etlResult = executeTransformation(etlModel, TransformationMode.ETL, false);
            etlTotalTime += System.currentTimeMillis() - etlStart;
            etlElementCount = countPsmElements(etlResult);
        }
        long etlTime = etlTotalTime / config.getIterations();
        log.info("ETL completed in {}ms (avg of {}), produced {} PSM elements",
                etlTime, config.getIterations(), etlElementCount);

        // ZETA measurement
        log.info("");
        log.info("--- ZETA Transformation (measured, parallel={}) ---", parallelMode);
        long zetaTotalTime = 0;
        int zetaElementCount = 0;
        PsmModel zetaResult = null;
        for (int i = 0; i < config.getIterations(); i++) {
            EsmModel zetaModel = loadEsmModel(modelFile);
            long zetaStart = System.currentTimeMillis();
            zetaResult = executeTransformation(zetaModel, TransformationMode.ZETA, parallelMode);
            zetaTotalTime += System.currentTimeMillis() - zetaStart;
            zetaElementCount = countPsmElements(zetaResult);
        }
        long zetaTime = zetaTotalTime / config.getIterations();
        log.info("Zeta completed in {}ms (avg of {}), produced {} PSM elements",
                zetaTime, config.getIterations(), zetaElementCount);

        // Save models for debugging
        saveModelsForDebugging(config, etlResult, zetaResult);

        // Element type count comparison
        Map<String, Integer> etlTypeCounts = countElementsByType(etlResult);
        Map<String, Integer> zetaTypeCounts = countElementsByType(zetaResult);
        logElementTypeComparison(etlTypeCounts, zetaTypeCounts);

        // Results
        printResults(config.modelName() + " ESM2PSM", totalElements,
                etlTime, zetaTime, etlElementCount, zetaElementCount, "PSM Elements");

        // Model comparison
        log.info("");
        log.info("--- Model Comparison ---");

        ModelComparator.ComparisonResult result = ModelComparator.compare(
                etlResult.getResource().getContents().get(0),
                zetaResult.getResource().getContents().get(0),
                ModelComparator.getConfiguredMode()
        );

        if (result.isEquivalent()) {
            log.info("SUCCESS: ETL and Zeta models are EQUIVALENT");
        } else {
            log.error("Models have {} difference(s):\n{}",
                    result.getDifferenceList().size(), result.getSummary());
        }

        // Assertions
        assertEquals(etlElementCount, zetaElementCount,
                "Element count mismatch between ETL and Zeta");

        // Assert element type counts match
        assertElementTypeCounts(etlTypeCounts, zetaTypeCounts);

        assertTrue(result.isEquivalent(),
                "ETL and Zeta models are not equivalent:\n" + result.getDetailedReport());
    }

    static Stream<ExternalModelConfig> externalModels() {
        return loadModelConfigs(Esm2PsmExternalModelTest.class);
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
