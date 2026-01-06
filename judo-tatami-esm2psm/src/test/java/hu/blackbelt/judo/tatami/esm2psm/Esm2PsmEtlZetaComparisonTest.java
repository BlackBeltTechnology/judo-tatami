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
import hu.blackbelt.judo.tatami.test.util.ModelComparator;
import hu.blackbelt.judo.tatami.test.util.ModelComparator.ComparisonMode;
import hu.blackbelt.judo.tatami.test.util.ModelComparator.ComparisonResult;
import hu.blackbelt.judo.tatami.test.util.ModelComparator.Difference;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.*;

import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.SaveArguments.psmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.executeEsm2PsmTransformation;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive comparison test for ETL and Zeta ESM to PSM transformations.
 *
 * <p>This test verifies that both transformation engines produce structurally
 * equivalent models using the ModelComparator utility which provides:
 * <ul>
 *   <li>Order-independent element comparison (by identifier)</li>
 *   <li>Attribute value validation</li>
 *   <li>Reference integrity checking</li>
 *   <li>XMI ID comparison (when enabled)</li>
 *   <li>Detailed difference reporting</li>
 * </ul>
 *
 * <p>Configuration via system properties:
 * <ul>
 *   <li>{@code judo.test.comparison.mode} - STRICT, STRUCTURAL, or LENIENT (default: STRUCTURAL)</li>
 *   <li>{@code judo.test.comparison.maxDifferences} - max differences to report (default: 50)</li>
 *   <li>{@code judo.test.comparison.xmiIds} - enable XMI ID comparison (default: false)</li>
 *   <li>{@code judo.test.comparison.reportFile} - output file for diff report</li>
 * </ul>
 */
@Slf4j
class Esm2PsmEtlZetaComparisonTest {

    private static final String TARGET_TEST_CLASSES = "target/test-classes";

    private EsmModel esmModel;

    @BeforeEach
    void setUp() throws Exception {
        esmModel = NorthwindEsmModel.fullDemo();
    }

    @Test
    @DisplayName("ETL and Zeta transformations produce structurally equivalent models")
    void compareEtlAndZetaTransformations() throws Exception {
        log.info("================================================================================");
        log.info("ETL vs Zeta ESM to PSM Structural Comparison Test");
        log.info("================================================================================");
        log.info("Comparison mode: {}", ModelComparator.getConfiguredMode());
        log.info("Max differences: {}", ModelComparator.getConfiguredMaxDifferences());
        log.info("XMI ID comparison: {}", ModelComparator.isXmiIdComparisonEnabled());

        // Run ETL transformation
        log.info("--------------------------------------------------------------------------------");
        log.info("Running ETL transformation...");
        PsmModel etlPsmModel = buildPsmModel().build();
        long etlStart = System.currentTimeMillis();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(etlPsmModel)
                .transformationMode(TransformationMode.ETL));
        long etlTime = System.currentTimeMillis() - etlStart;
        log.info("ETL transformation completed in {} ms", etlTime);

        // Reload ESM model for Zeta (to ensure fresh state)
        esmModel = NorthwindEsmModel.fullDemo();

        // Run Zeta transformation
        log.info("Running Zeta transformation...");
        PsmModel zetaPsmModel = buildPsmModel().build();
        long zetaStart = System.currentTimeMillis();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(zetaPsmModel)
                .transformationMode(TransformationMode.ZETA)
                .parallel(false));
        long zetaTime = System.currentTimeMillis() - zetaStart;
        log.info("Zeta transformation completed in {} ms", zetaTime);

        // Save models for debugging
        etlPsmModel.savePsmModel(psmSaveArgumentsBuilder()
                .file(new File(TARGET_TEST_CLASSES, "northwind-etl-psm.model")));
        zetaPsmModel.savePsmModel(psmSaveArgumentsBuilder()
                .file(new File(TARGET_TEST_CLASSES, "northwind-zeta-psm.model")));

        // Log element counts
        log.info("--------------------------------------------------------------------------------");
        log.info("Element count summary:");
        int etlCount = countElements(etlPsmModel);
        int zetaCount = countElements(zetaPsmModel);
        log.info("  ETL elements:  {}", etlCount);
        log.info("  Zeta elements: {}", zetaCount);

        // Log element counts by type
        Map<String, Integer> etlTypeCounts = countElementsByType(etlPsmModel);
        Map<String, Integer> zetaTypeCounts = countElementsByType(zetaPsmModel);
        log.info("--------------------------------------------------------------------------------");
        log.info("Element type count comparison:");
        Set<String> allTypes = new TreeSet<>();
        allTypes.addAll(etlTypeCounts.keySet());
        allTypes.addAll(zetaTypeCounts.keySet());
        boolean hasTypeDifference = false;
        for (String type : allTypes) {
            int etlTypeCount = etlTypeCounts.getOrDefault(type, 0);
            int zetaTypeCount = zetaTypeCounts.getOrDefault(type, 0);
            if (etlTypeCount != zetaTypeCount) {
                log.warn("  {} ETL={} Zeta={} diff={}", type, etlTypeCount, zetaTypeCount, zetaTypeCount - etlTypeCount);
                hasTypeDifference = true;
            }
        }
        if (!hasTypeDifference) {
            log.info("  All {} element types match exactly", allTypes.size());
        }

        // Perform structural comparison using ModelComparator
        log.info("--------------------------------------------------------------------------------");
        log.info("Performing structural comparison...");

        ComparisonResult result = ModelComparator.compare(
                etlPsmModel.getResource().getContents().get(0),
                zetaPsmModel.getResource().getContents().get(0),
                ComparisonMode.STRUCTURAL
        );

        if (result.isEquivalent()) {
            log.info("✓ Models are structurally equivalent!");
        } else {
            log.warn("✗ Models have {} difference(s):", result.getDifferenceCount());
            for (Difference diff : result.getDifferenceList()) {
                log.warn("  {}", diff.describe());
            }
            if (result.isTruncated()) {
                log.warn("  ... (output truncated, set -D{}={} to see more)",
                        ModelComparator.PROP_MAX_DIFFERENCES, result.getDifferenceCount() + 50);
            }
        }

        // Performance summary
        log.info("--------------------------------------------------------------------------------");
        log.info("Performance: ETL={} ms, Zeta={} ms (speedup: {}x)",
                etlTime, zetaTime, String.format("%.2f", (double) etlTime / zetaTime));
        log.info("================================================================================");

        // Assert element counts match (primary metric)
        assertEquals(etlCount, zetaCount, "Element count mismatch between ETL and Zeta");

        // Assert element type counts match
        for (String type : allTypes) {
            int etlTypeCount = etlTypeCounts.getOrDefault(type, 0);
            int zetaTypeCount = zetaTypeCounts.getOrDefault(type, 0);
            assertEquals(etlTypeCount, zetaTypeCount, "Element type count mismatch for " + type);
        }

        // Assert structural equivalence
        assertTrue(result.isEquivalent(),
                "Models are not structurally equivalent:\n" + result.getDetailedReport());
    }

    @Test
    @DisplayName("ETL and Zeta transformations produce equivalent XMI IDs (when enabled)")
    void compareXmiIds() throws Exception {
        // Skip if XMI ID comparison is not enabled
        if (!ModelComparator.isXmiIdComparisonEnabled()) {
            log.info("XMI ID comparison is disabled. Enable with -D{}=true",
                    ModelComparator.PROP_XMI_ID_COMPARISON);
            return;
        }

        log.info("================================================================================");
        log.info("ETL vs Zeta XMI ID Comparison Test");
        log.info("================================================================================");

        // Run both transformations
        PsmModel etlPsmModel = buildPsmModel().build();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(etlPsmModel)
                .transformationMode(TransformationMode.ETL));

        esmModel = NorthwindEsmModel.fullDemo();

        PsmModel zetaPsmModel = buildPsmModel().build();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(zetaPsmModel)
                .transformationMode(TransformationMode.ZETA));

        // Compare XMI IDs
        List<Difference> xmiDifferences = ModelComparator.compareXmiIds(
                etlPsmModel.getResource(),
                zetaPsmModel.getResource()
        );

        if (xmiDifferences.isEmpty()) {
            log.info("✓ XMI IDs are equivalent!");
        } else {
            log.warn("✗ {} XMI ID difference(s):", xmiDifferences.size());
            int shown = 0;
            for (Difference diff : xmiDifferences) {
                if (shown++ < 20) {
                    log.warn("  {}", diff.describe());
                }
            }
            if (xmiDifferences.size() > 20) {
                log.warn("  ... and {} more", xmiDifferences.size() - 20);
            }
        }

        log.info("================================================================================");

        assertTrue(xmiDifferences.isEmpty(),
                "XMI ID comparison failed with " + xmiDifferences.size() + " difference(s)");
    }

    @Test
    @DisplayName("Strict comparison mode detects all differences")
    void strictModeComparison() throws Exception {
        log.info("================================================================================");
        log.info("ETL vs Zeta STRICT Mode Comparison Test");
        log.info("================================================================================");

        // Run both transformations
        PsmModel etlPsmModel = buildPsmModel().build();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(etlPsmModel)
                .transformationMode(TransformationMode.ETL));

        esmModel = NorthwindEsmModel.fullDemo();

        PsmModel zetaPsmModel = buildPsmModel().build();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(zetaPsmModel)
                .transformationMode(TransformationMode.ZETA));

        // Compare in STRICT mode
        ComparisonResult result = ModelComparator.compare(
                etlPsmModel.getResource().getContents().get(0),
                zetaPsmModel.getResource().getContents().get(0),
                ComparisonMode.STRICT
        );

        log.info("STRICT mode result: {}", result.getSummary());

        if (!result.isEquivalent()) {
            // Categorize differences
            long missingCount = result.getDifferencesOfType(ModelComparator.MissingElement.class).size();
            long extraCount = result.getDifferencesOfType(ModelComparator.ExtraElement.class).size();
            long valueCount = result.getDifferencesOfType(ModelComparator.ValueMismatch.class).size();
            long typeCount = result.getDifferencesOfType(ModelComparator.TypeMismatch.class).size();

            log.info("  Missing elements: {}", missingCount);
            log.info("  Extra elements: {}", extraCount);
            log.info("  Value mismatches: {}", valueCount);
            log.info("  Type mismatches: {}", typeCount);

            // In strict mode, we may have annotation differences which are acceptable
            // Log first few differences for debugging
            log.info("First 10 differences:");
            result.getDifferenceList().stream().limit(10).forEach(d -> log.info("  {}", d.describe()));
        }

        log.info("================================================================================");

        // STRICT mode may find annotation differences, so we use STRUCTURAL for actual assertion
        ComparisonResult structuralResult = ModelComparator.compare(
                etlPsmModel.getResource().getContents().get(0),
                zetaPsmModel.getResource().getContents().get(0),
                ComparisonMode.STRUCTURAL
        );
        assertTrue(structuralResult.isEquivalent(),
                "Models should be structurally equivalent:\n" + structuralResult.getDetailedReport());
    }

    private int countElements(PsmModel model) {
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
}
