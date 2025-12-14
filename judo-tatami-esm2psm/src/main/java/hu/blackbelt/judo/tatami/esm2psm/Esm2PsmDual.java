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
import hu.blackbelt.judo.tatami.common.PerformanceMetrics;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;

import java.net.URI;

import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.executeEsm2PsmTransformation;

/**
 * Dual mode ESM to PSM transformation executor.
 * Runs both Epsilon and Zeta transformations and compares results.
 */
@Slf4j
public class Esm2PsmDual {

    @Builder(builderMethodName = "esm2PsmDualParameter")
    @Getter
    public static final class Esm2PsmDualParameter {
        private EsmModel esmModel;
        private PsmModel psmModel;
        private URI scriptUri;
        
        @Builder.Default
        private Integer stringMaxLength = 65536;
        
        @Builder.Default
        private Boolean createTrace = false;
        
        @Builder.Default
        private Boolean parallel = true;
        
        @Builder.Default
        private Boolean useCache = true;
        
        @Builder.Default
        private boolean generateActors = true;
        
        @Builder.Default
        private boolean generateOperations = true;
        
        @Builder.Default
        private boolean generateBehaviours = true;
        
        @Builder.Default
        private boolean generateTransferObjectTypes = true;
        
        @Builder.Default
        private boolean generateDefaultTransferObjectTypes = true;
        
        @Builder.Default
        private boolean failOnDifference = false;
        
        private Logger log;
    }

    /**
     * Result of dual mode transformation.
     */
    @Getter
    public static class DualModeResult {
        private final Esm2PsmTransformationTrace epsilonTrace;
        private final Esm2PsmTransformationTrace zetaTrace;
        private final ModelComparator.ComparisonResult comparisonResult;
        private final PerformanceMetrics epsilonMetrics;
        private final PerformanceMetrics zetaMetrics;

        public DualModeResult(
                Esm2PsmTransformationTrace epsilonTrace,
                Esm2PsmTransformationTrace zetaTrace,
                ModelComparator.ComparisonResult comparisonResult,
                PerformanceMetrics epsilonMetrics,
                PerformanceMetrics zetaMetrics) {
            this.epsilonTrace = epsilonTrace;
            this.zetaTrace = zetaTrace;
            this.comparisonResult = comparisonResult;
            this.epsilonMetrics = epsilonMetrics;
            this.zetaMetrics = zetaMetrics;
        }

        public boolean isEqual() {
            return comparisonResult != null && comparisonResult.isEqual();
        }

        public String getPerformanceReport() {
            if (epsilonMetrics == null || zetaMetrics == null) {
                return "Performance metrics not available";
            }
            return zetaMetrics.generateComparisonReport(epsilonMetrics, "Epsilon");
        }
    }

    /**
     * Executes dual mode ESM to PSM transformation.
     * Runs both Epsilon and Zeta transformations and compares results.
     *
     * @param parameter the transformation parameters
     * @return dual mode result containing both traces and comparison
     * @throws Exception if transformation fails
     */
    public static DualModeResult executeEsm2PsmDualTransformation(Esm2PsmDualParameter parameter) throws Exception {
        Logger logger = parameter.getLog() != null ? parameter.getLog() : log;
        
        logger.info("Starting dual mode ESM to PSM transformation");
        
        // Epsilon transformation
        PerformanceMetrics epsilonMetrics = new PerformanceMetrics("Epsilon");
        PsmModel epsilonPsmModel = buildPsmModel().build();
        
        Esm2PsmTransformationTrace epsilonTrace;
        epsilonMetrics.startPhase("transformation");
        try {
            epsilonTrace = executeEsm2PsmTransformation(Esm2Psm.Esm2PsmParameter.esm2PsmParameter()
                    .esmModel(parameter.getEsmModel())
                    .psmModel(epsilonPsmModel)
                    .stringMaxLength(parameter.getStringMaxLength())
                    .log(logger)
                    .scriptUri(parameter.getScriptUri())
                    .createTrace(parameter.getCreateTrace())
                    .useCache(parameter.getUseCache())
                    .parallel(parameter.getParallel())
                    .generateActors(parameter.isGenerateActors())
                    .generateOperations(parameter.isGenerateOperations())
                    .generateBehaviours(parameter.isGenerateBehaviours())
                    .generateTransferObjectTypes(parameter.isGenerateTransferObjectTypes())
                    .generateDefaultTransferObjectTypes(parameter.isGenerateDefaultTransferObjectTypes())
            );
        } finally {
            epsilonMetrics.endPhase();
        }
        logger.info("Epsilon transformation completed in {} ms", epsilonMetrics.getTotalTimingMillis());

        // Zeta transformation
        PerformanceMetrics zetaMetrics = new PerformanceMetrics("Zeta");
        Esm2PsmTransformationTrace zetaTrace = null;
        
        try {
            zetaMetrics.startPhase("transformation");
            zetaTrace = Esm2PsmZeta.executeEsm2PsmTransformation(Esm2PsmZeta.Esm2PsmZetaParameter.esm2PsmZetaParameter()
                    .esmModel(parameter.getEsmModel())
                    .psmModel(parameter.getPsmModel())
                    .stringMaxLength(parameter.getStringMaxLength())
                    .log(logger)
                    .createTrace(parameter.getCreateTrace())
                    .useCache(parameter.getUseCache())
                    .parallel(parameter.getParallel())
                    .generateActors(parameter.isGenerateActors())
                    .generateOperations(parameter.isGenerateOperations())
                    .generateBehaviours(parameter.isGenerateBehaviours())
                    .generateTransferObjectTypes(parameter.isGenerateTransferObjectTypes())
                    .generateDefaultTransferObjectTypes(parameter.isGenerateDefaultTransferObjectTypes())
                    .build()
            );
            zetaMetrics.endPhase();
            logger.info("Zeta transformation completed in {} ms", zetaMetrics.getTotalTimingMillis());
        } catch (UnsupportedOperationException e) {
            logger.warn("Zeta transformation not yet implemented: {}", e.getMessage());
            logger.warn("Falling back to Epsilon result only");
            zetaMetrics.endPhase();
            
            // Return Epsilon result only
            return new DualModeResult(epsilonTrace, null, null, epsilonMetrics, zetaMetrics);
        }

        // Compare results
        logger.info("Comparing transformation results...");
        ModelComparator comparator = new ModelComparator();
        ModelComparator.ComparisonResult comparisonResult = comparator.compare(
                epsilonPsmModel.getResource(),
                parameter.getPsmModel().getResource()
        );

        if (comparisonResult.isEqual()) {
            logger.info("Transformation results are structurally identical");
        } else {
            logger.warn("Found {} differences between Epsilon and Zeta results", 
                    comparisonResult.getDifferenceCount());
            if (logger.isDebugEnabled()) {
                logger.debug(comparisonResult.getReport());
            }
            
            if (parameter.isFailOnDifference()) {
                throw new IllegalStateException(
                        "Dual mode transformation produced different results:\n" + comparisonResult.getReport()
                );
            }
        }

        // Log performance comparison
        double speedup = zetaMetrics.getSpeedupFactor(epsilonMetrics);
        if (!Double.isNaN(speedup)) {
            logger.info("Zeta speedup: {}x", String.format("%.2f", speedup));
        }

        return new DualModeResult(epsilonTrace, zetaTrace, comparisonResult, epsilonMetrics, zetaMetrics);
    }
}
