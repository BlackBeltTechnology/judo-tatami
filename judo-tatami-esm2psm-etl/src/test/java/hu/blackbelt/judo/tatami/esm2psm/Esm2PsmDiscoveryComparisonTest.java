package hu.blackbelt.judo.tatami.esm2psm.perf;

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
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.TestFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.executeEsm2PsmTransformation;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Unified external model test for ESM2PSM transformation.
 *
 * <p>Collects models from two sources:
 * <ul>
 *   <li>Auto-discovery via system property {@code judo.test.discovery.basedir}</li>
 *   <li>Properties file {@code external-model-tests.properties} in classpath</li>
 * </ul>
 *
 * <p>Properties-file models override discovered models with the same name
 * (to allow custom warmup/iterations settings).
 *
 * <p>Run with:
 * <pre>
 * mvn test -pl judo-tatami-esm2psm -Dtest=Esm2PsmDiscoveryComparisonTest \
 *     -Djudo.test.discovery.basedir=/path/to/models
 * </pre>
 */
@Slf4j
@Tag("comparison")
@Tag("performance")
public class Esm2PsmDiscoveryComparisonTest extends AbstractExternalModelTest {

    private static final String BASEDIR_PROPERTY = "judo.test.discovery.basedir";
    private static final String MODEL_CONVENTION_PATH = "application/model/target/generated-resources/model";

    private record TestResult(
            String modelName,
            long etlTimeMs,
            long zetaTimeMs,
            double speedup,
            int etlOutputCount,
            int zetaOutputCount,
            String comparisonResult,
            int differenceCount
    ) {}

    private final List<TestResult> testResults = new CopyOnWriteArrayList<>();

    @TestFactory
    Collection<DynamicTest> compareEtlAndZetaForExternalModels() {
        Map<String, ExternalModelConfig> models = new LinkedHashMap<>();

        // 1. Auto-discovery
        String baseDirValue = System.getProperty(BASEDIR_PROPERTY);
        if (baseDirValue != null && !baseDirValue.isEmpty()) {
            Path baseDir = Paths.get(baseDirValue).toAbsolutePath().normalize();
            if (baseDir.toFile().isDirectory()) {
                log.info("Discovering ESM models in: {}", baseDir);
                discoverModels(baseDir, "esm", MODEL_CONVENTION_PATH)
                        .forEach(config -> models.put(config.modelName(), config));
            }
        }

        // 2. Properties file (overrides discovery for same name)
        loadModelConfigs(Esm2PsmDiscoveryComparisonTest.class)
                .forEach(config -> models.put(config.modelName(), config));

        Assumptions.assumeTrue(!models.isEmpty(),
                "No models found (set '" + BASEDIR_PROPERTY + "' or configure external-model-tests.properties)");

        testResults.clear();
        List<DynamicTest> tests = models.values().stream()
                .map(config -> DynamicTest.dynamicTest(config.modelName(), () -> testModel(config)))
                .collect(Collectors.toList());
        tests.add(DynamicTest.dynamicTest("== Summary ==", () -> {
            printSummary();
            writeJsonResults(Paths.get("target"));
        }));
        return tests;
    }

    private void testModel(ExternalModelConfig config) throws Exception {
        // Skip if model directory doesn't exist
        Assumptions.assumeTrue(checkModelExists(config),
                "Model directory does not exist: " + config.modelDirectory());

        logTestHeader("ESM2PSM", config);

        Path modelFile = config.getModelFile("esm");
        assertTrue(modelFile.toFile().exists(),
                "ESM model file not found: " + modelFile);

        log.info("Model file: {}", modelFile);
        log.info("Model file size: {} KB", modelFile.toFile().length() / 1024);

        // Count input elements - skip if model can't be loaded (metamodel incompatibility)
        EsmModel countModel;
        try {
            countModel = loadEsmModel(modelFile);
        } catch (Exception e) {
            log.warn("Skipping {} - model cannot be loaded: {}", config.modelName(), e.getMessage());
            Assumptions.assumeTrue(false, "Model cannot be loaded (metamodel incompatibility): " + e.getMessage());
            return;
        }
        int totalElements = countElements(countModel.getResourceSet());
        log.info("Total Elements: {}", totalElements);

        // Optional warmup
        if (config.isWarmupEnabled()) {
            log.info("--- Warmup ---");
            EsmModel warmupEtl = loadEsmModel(modelFile);
            executeTransformation(warmupEtl, TransformationMode.ETL);
            EsmModel warmupZeta = loadEsmModel(modelFile);
            executeTransformation(warmupZeta, TransformationMode.ZETA);
            log.info("Warmup complete");
        }

        // ETL measurement
        long etlTotalTime = 0;
        int etlElementCount = 0;
        PsmModel etlResult = null;
        for (int i = 0; i < config.getIterations(); i++) {
            EsmModel etlSource = loadEsmModel(modelFile);
            long etlStart = System.currentTimeMillis();
            etlResult = executeTransformation(etlSource, TransformationMode.ETL);
            etlTotalTime += System.currentTimeMillis() - etlStart;
            etlElementCount = countPsmElements(etlResult);
        }
        long etlTime = etlTotalTime / config.getIterations();

        // Zeta measurement
        long zetaTotalTime = 0;
        int zetaElementCount = 0;
        PsmModel zetaResult = null;
        for (int i = 0; i < config.getIterations(); i++) {
            EsmModel zetaSource = loadEsmModel(modelFile);
            long zetaStart = System.currentTimeMillis();
            zetaResult = executeTransformation(zetaSource, TransformationMode.ZETA);
            zetaTotalTime += System.currentTimeMillis() - zetaStart;
            zetaElementCount = countPsmElements(zetaResult);
        }
        long zetaTime = zetaTotalTime / config.getIterations();

        // Performance summary
        printResults(config.modelName() + " ESM2PSM", totalElements,
                etlTime, zetaTime, etlElementCount, zetaElementCount, "PSM Elements");

        // Model comparison
        if (!ModelComparator.isComparisonEnabled()) {
            log.info("Model comparison skipped (disabled via system property)");
            addResult(config.modelName(), etlTime, zetaTime, etlElementCount, zetaElementCount, "SKIPPED", 0);
            return;
        }

        log.info("Comparison mode: {}", ModelComparator.getConfiguredMode());

        ModelComparator.ComparisonResult result = ModelComparator.compare(
                etlResult.getResource().getContents().get(0),
                zetaResult.getResource().getContents().get(0),
                ModelComparator.getConfiguredMode()
        );

        if (result.isEquivalent()) {
            log.info("SUCCESS: {} - ETL and Zeta models are EQUIVALENT", config.modelName());
            addResult(config.modelName(), etlTime, zetaTime, etlElementCount, zetaElementCount, "EQUIVALENT", 0);
        } else {
            addResult(config.modelName(), etlTime, zetaTime, etlElementCount, zetaElementCount, "FAILED", result.getDifferenceList().size());
            log.error("{} - Models have {} difference(s):\n{}",
                    config.modelName(), result.getDifferenceList().size(), result.getSummary());
            fail("ETL and Zeta models are not equivalent for " + config.modelName() + ":\n" + result.getDetailedReport());
        }
    }

    private void addResult(String modelName, long etlTimeMs, long zetaTimeMs,
                           int etlOutputCount, int zetaOutputCount,
                           String comparisonResult, int differenceCount) {
        double speedup = zetaTimeMs > 0 ? (double) etlTimeMs / zetaTimeMs : 0;
        testResults.add(new TestResult(modelName, etlTimeMs, zetaTimeMs, speedup,
                etlOutputCount, zetaOutputCount, comparisonResult, differenceCount));
    }

    private void printSummary() {
        if (testResults.isEmpty()) {
            log.info("No results to summarize");
            return;
        }

        int passed = (int) testResults.stream().filter(r -> "EQUIVALENT".equals(r.comparisonResult())).count();
        int failed = (int) testResults.stream().filter(r -> "FAILED".equals(r.comparisonResult())).count();
        int skipped = (int) testResults.stream().filter(r -> "SKIPPED".equals(r.comparisonResult())).count();

        log.info("");
        log.info("================================================================");
        log.info("SUMMARY: ESM2PSM ({} models, {} passed, {} failed, {} skipped)",
                testResults.size(), passed, failed, skipped);
        log.info("================================================================");
        log.info(String.format("%-28s | %8s | %8s | %8s | %s",
                "Model", "ETL(ms)", "Zeta(ms)", "Speedup", "Comparison"));
        log.info("-----------------------------+----------+----------+----------+------------");

        long totalEtl = 0;
        long totalZeta = 0;
        for (TestResult r : testResults) {
            totalEtl += r.etlTimeMs();
            totalZeta += r.zetaTimeMs();
            String speedupStr = r.speedup() >= 1.0
                    ? String.format("%.2fx", r.speedup())
                    : String.format("%.2fx SLOW", r.speedup());
            log.info(String.format("%-28s | %8d | %8d | %8s | %s",
                    truncate(r.modelName(), 28), r.etlTimeMs(), r.zetaTimeMs(),
                    speedupStr, r.comparisonResult()));
        }

        double avgSpeedup = totalZeta > 0 ? (double) totalEtl / totalZeta : 0;
        log.info("-----------------------------+----------+----------+----------+------------");
        log.info(String.format("%-28s | %8d | %8d | %8s | %d/%d PASS",
                "TOTAL", totalEtl, totalZeta,
                String.format("%.2fx", avgSpeedup),
                passed, testResults.size()));
        log.info("================================================================");
    }

    private void writeJsonResults(Path targetDir) {
        if (testResults.isEmpty()) {
            return;
        }

        try {
            Files.createDirectories(targetDir);
            Path jsonFile = targetDir.resolve("comparison-results.json");

            String comparisonMode = System.getProperty("judo.test.comparison.mode", "STRUCTURAL");
            boolean comparisonEnabled = !"false".equalsIgnoreCase(
                    System.getProperty("judo.test.comparison.enabled", "true"));

            int passed = (int) testResults.stream().filter(r -> "EQUIVALENT".equals(r.comparisonResult())).count();
            int failed = (int) testResults.stream().filter(r -> "FAILED".equals(r.comparisonResult())).count();
            int skipped = (int) testResults.stream().filter(r -> "SKIPPED".equals(r.comparisonResult())).count();
            long totalEtl = testResults.stream().mapToLong(TestResult::etlTimeMs).sum();
            long totalZeta = testResults.stream().mapToLong(TestResult::zetaTimeMs).sum();
            double avgSpeedup = totalZeta > 0 ? (double) totalEtl / totalZeta : 0;

            StringBuilder sb = new StringBuilder();
            sb.append("{\n");
            sb.append("  \"module\": \"esm2psm\",\n");
            sb.append("  \"timestamp\": \"").append(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append("\",\n");
            sb.append("  \"comparisonMode\": \"").append(comparisonEnabled ? comparisonMode : "DISABLED").append("\",\n");
            sb.append("  \"results\": [\n");

            for (int i = 0; i < testResults.size(); i++) {
                TestResult r = testResults.get(i);
                sb.append("    {\n");
                sb.append("      \"model\": \"").append(escapeJson(r.modelName())).append("\",\n");
                sb.append("      \"etlTimeMs\": ").append(r.etlTimeMs()).append(",\n");
                sb.append("      \"zetaTimeMs\": ").append(r.zetaTimeMs()).append(",\n");
                sb.append("      \"speedup\": ").append(String.format("%.2f", r.speedup())).append(",\n");
                sb.append("      \"etlOutputCount\": ").append(r.etlOutputCount()).append(",\n");
                sb.append("      \"zetaOutputCount\": ").append(r.zetaOutputCount()).append(",\n");
                sb.append("      \"comparisonResult\": \"").append(r.comparisonResult()).append("\",\n");
                sb.append("      \"differenceCount\": ").append(r.differenceCount()).append("\n");
                sb.append("    }").append(i < testResults.size() - 1 ? "," : "").append("\n");
            }

            sb.append("  ],\n");
            sb.append("  \"summary\": {\n");
            sb.append("    \"totalModels\": ").append(testResults.size()).append(",\n");
            sb.append("    \"passed\": ").append(passed).append(",\n");
            sb.append("    \"failed\": ").append(failed).append(",\n");
            sb.append("    \"skipped\": ").append(skipped).append(",\n");
            sb.append("    \"totalEtlTimeMs\": ").append(totalEtl).append(",\n");
            sb.append("    \"totalZetaTimeMs\": ").append(totalZeta).append(",\n");
            sb.append("    \"avgSpeedup\": ").append(String.format("%.2f", avgSpeedup)).append("\n");
            sb.append("  }\n");
            sb.append("}\n");

            Files.writeString(jsonFile, sb.toString(), StandardCharsets.UTF_8);
            log.info("Results written to: {}", jsonFile);
        } catch (IOException e) {
            log.warn("Failed to write JSON results: {}", e.getMessage());
        }
    }

    private EsmModel loadEsmModel(Path modelFile) throws Exception {
        return EsmModel.loadEsmModel(
                EsmModel.LoadArguments.esmLoadArgumentsBuilder()
                        .file(modelFile.toFile())
                        .build());
    }

    private PsmModel executeTransformation(EsmModel esmModel, TransformationMode mode) throws Exception {
        PsmModel psmModel = buildPsmModel().build();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(psmModel)
                .transformationMode(mode)
                .parallel(false)
                .createTrace(false));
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

    private static String truncate(String s, int maxLen) {
        return s.length() <= maxLen ? s : s.substring(0, maxLen - 2) + "..";
    }

    private static String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
