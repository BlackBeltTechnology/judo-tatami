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
import hu.blackbelt.judo.tatami.common.ModelComparator;
import hu.blackbelt.judo.tatami.common.TransformationMode;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.executeEsm2PsmTransformation;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;

/**
 * Equivalence test that verifies EPSILON and ZETA transformations produce identical output.
 * 
 * This test runs the ESM to PSM transformation with both engines and compares
 * the resulting PSM models to ensure they are structurally equivalent.
 * 
 * NOTE: Currently ZETA transformation falls back to EPSILON, so the models will
 * be identical. Once actual ZETA implementation is available, this test will
 * verify that the new implementation produces correct results.
 */
@Slf4j
public class Esm2PsmEquivalenceTest {

    private final ModelComparator comparator = new ModelComparator();

    @Test
    void testEpsilonAndZetaProduceEquivalentOutput() throws Exception {
        log.info("");
        log.info("================================================================================");
        log.info("ESM to PSM Transformation Equivalence Test");
        log.info("================================================================================");
        log.info("Model: Northwind Demo");
        log.info("Comparing EPSILON (ETL) vs ZETA transformation output");
        log.info("--------------------------------------------------------------------------------");

        // Run EPSILON transformation
        log.info("Running EPSILON (ETL) transformation...");
        EsmModel esmModelForEpsilon = NorthwindEsmModel.fullDemo();
        PsmModel epsilonPsmModel = buildPsmModel().build();
        
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModelForEpsilon)
                .psmModel(epsilonPsmModel)
                .transformationMode(TransformationMode.EPSILON)
                .createTrace(false));
        
        log.info("  EPSILON transformation completed");

        // Run ZETA transformation
        log.info("Running ZETA transformation...");
        EsmModel esmModelForZeta = NorthwindEsmModel.fullDemo();
        PsmModel zetaPsmModel = buildPsmModel().build();
        
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModelForZeta)
                .psmModel(zetaPsmModel)
                .transformationMode(TransformationMode.ZETA)
                .createTrace(false));
        
        log.info("  ZETA transformation completed");

        // Compare the results
        log.info("");
        log.info("Comparing transformation outputs...");
        
        ModelComparator.ComparisonResult result = comparator.compare(
                epsilonPsmModel.getResource(),
                zetaPsmModel.getResource());

        if (result.isEqual()) {
            log.info("  Result: Models are EQUIVALENT");
            log.info("");
            log.info("================================================================================");
            log.info("SUCCESS: EPSILON and ZETA transformations produce identical output");
            log.info("================================================================================");
        } else {
            log.warn("  Result: Models have DIFFERENCES");
            log.warn("");
            log.warn("Differences found:");
            for (String diff : result.getDifferences()) {
                log.warn("  - {}", diff);
            }
            log.warn("");
            log.warn("================================================================================");
            log.warn("WARNING: EPSILON and ZETA transformations produce different output");
            log.warn("================================================================================");
        }

        // Assert equivalence
        assertTrue(result.isEqual(), 
                "EPSILON and ZETA transformations should produce equivalent output.\n" + result.getReport());
    }

}
