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
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;

import java.io.File;

import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.executeEsm2PsmTransformation;

/**
 * Test to compare ETL and Zeta ESM to PSM transformations using RackInspect model.
 */
@Slf4j
@EnabledIf("modelExists")
class RackInspectEsm2PsmComparisonTest {

    private static final String RACKINSPECT_ESM_MODEL_PATH =
            "/Users/robson/Project/rackinspect/application/model/target/generated-resources/model/rackinspect-esm.model";
    private static final String MODEL_NAME = "rackinspect";

    private static EsmModel esmModel;

    static boolean modelExists() {
        return new File(RACKINSPECT_ESM_MODEL_PATH).exists();
    }

    @BeforeAll
    static void loadModel() throws Exception {
        log.info("Loading RackInspect ESM model from: {}", RACKINSPECT_ESM_MODEL_PATH);
        esmModel = EsmModel.loadEsmModel(
                EsmModel.LoadArguments.esmLoadArgumentsBuilder()
                        .file(new File(RACKINSPECT_ESM_MODEL_PATH))
                        .build());
        log.info("RackInspect ESM model loaded successfully: {}", esmModel.getName());
    }

    @Test
    void testZetaTransformationSequential() throws Exception {
        log.info("Executing Zeta transformation (sequential mode)...");
        long zetaStart = System.currentTimeMillis();
        PsmModel zetaPsmModel = buildPsmModel().build();
        try {
            executeEsm2PsmTransformation(esm2PsmParameter()
                    .esmModel(esmModel)
                    .psmModel(zetaPsmModel)
                    .parallel(false)  // Run sequentially to verify logic
                    .transformationMode(TransformationMode.ZETA));
            long zetaTime = System.currentTimeMillis() - zetaStart;
            log.info("Zeta transformation (sequential) completed in {} ms", zetaTime);
        } catch (Exception e) {
            log.error("Zeta transformation (sequential) failed", e);
            throw e;
        }
    }

    /**
     * Parallel mode test - currently disabled due to EMF thread-safety limitations.
     * The Zeta framework needs full EMF thread-safety implementation (deferred writes)
     * to support parallel execution reliably. See:
     * judo-zeta/openspec/changes/fix-parallel-emf-thread-safety/design.md
     */
    @Test
    @Disabled("Parallel mode has non-deterministic failures due to EMF thread-safety issues")
    void testZetaTransformationParallel() throws Exception {
        log.info("Executing Zeta transformation (parallel mode)...");
        long zetaStart = System.currentTimeMillis();
        PsmModel zetaPsmModel = buildPsmModel().build();
        try {
            executeEsm2PsmTransformation(esm2PsmParameter()
                    .esmModel(esmModel)
                    .psmModel(zetaPsmModel)
                    .parallel(true)  // Run in parallel
                    .transformationMode(TransformationMode.ZETA));
            long zetaTime = System.currentTimeMillis() - zetaStart;
            log.info("Zeta transformation (parallel) completed in {} ms", zetaTime);
        } catch (Exception e) {
            log.error("Zeta transformation (parallel) failed", e);
            throw e;
        }
    }
}
