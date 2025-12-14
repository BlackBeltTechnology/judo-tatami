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

import hu.blackbelt.epsilon.runtime.execution.exceptions.ScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.epsilon.runtime.execution.impl.StringBuilderLogger;
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.judo.tatami.common.TransformationMode;
import hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngine;
import hu.blackbelt.judo.tatami.core.workflow.flow.WorkFlow;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import org.slf4j.Logger;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.SaveArguments.psmSaveArgumentsBuilder;
import static hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngineBuilder.aNewWorkFlowEngine;
import static hu.blackbelt.judo.tatami.core.workflow.flow.SequentialFlow.Builder.aNewSequentialFlow;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Optional;

import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.*;

@Slf4j
public class Esm2PsmWork extends AbstractTransformationWork {

    @Getter
    @Builder(builderMethodName = "esm2PsmWorkParameter")
    public static final class Esm2PsmWorkParameter {
        @Builder.Default
        TransformationMode transformationMode = TransformationMode.ZETA;
        @Builder.Default
        Integer stringMaxLength = 65536;
        @Builder.Default
        Boolean createTrace = false;
        @Builder.Default
        Boolean parallel = true;
        @Builder.Default
        Boolean useCache = true;
        @Builder.Default
        boolean generateActors = true;
        @Builder.Default
        boolean generateOperations = true;
        @Builder.Default
        boolean generateBehaviours = true;
        @Builder.Default
        boolean generateTransferObjectTypes = true;
        @Builder.Default
        boolean generateDefaultTransferObjectTypes = true;
    }

    final URI transformationScriptRoot;
    final Esm2PsmWorkParameter workParameter;

    public Esm2PsmWork(TransformationContext transformationContext, URI transformationScriptRoot) {
        super(transformationContext);
        this.transformationScriptRoot = transformationScriptRoot;
        this.workParameter = null;
    }

    public Esm2PsmWork(TransformationContext transformationContext, URI transformationScriptRoot, Esm2PsmWorkParameter workParameter) {
        super(transformationContext);
        this.transformationScriptRoot = transformationScriptRoot;
        this.workParameter = workParameter;
    }

    public Esm2PsmWork(TransformationContext transformationContext) {
        this(transformationContext, calculateEsm2PsmTransformationScriptURI());
    }

    @Override
    public void execute() throws Exception {
        Optional<EsmModel> esmModel = getTransformationContext().getByClass(EsmModel.class);
        esmModel.orElseThrow(() -> new IllegalArgumentException("ESM Model does not found in transformation context"));

        PsmModel psmModel = getTransformationContext().getByClass(PsmModel.class)
                .orElseGet(() -> buildPsmModel()
                        .build());
        getTransformationContext().put(psmModel);

        // Use workParameter from constructor if available, otherwise check context, otherwise use defaults
        Esm2PsmWorkParameter workParam = this.workParameter != null 
                ? this.workParameter 
                : getTransformationContext().getByClass(Esm2PsmWorkParameter.class)
                        .orElseGet(() -> Esm2PsmWorkParameter.esm2PsmWorkParameter().build());

        TransformationMode mode = workParam.getTransformationMode();
        
        switch (mode) {
            case EPSILON:
                executeEpsilon(esmModel.get(), psmModel, workParam);
                break;
            case ZETA:
                executeZeta(esmModel.get(), psmModel, workParam);
                break;
            case DUAL:
                executeDual(esmModel.get(), psmModel, workParam);
                break;
            default:
                throw new IllegalArgumentException("Unknown transformation mode: " + mode);
        }
    }

    private void executeEpsilon(EsmModel esmModel, PsmModel psmModel, Esm2PsmWorkParameter workParam) throws Exception {
        try (final StringBuilderLogger logger = new StringBuilderLogger(log)) {
            Esm2PsmTransformationTrace esm2PsmTransformationTrace = executeEsm2PsmTransformation(Esm2Psm.Esm2PsmParameter.esm2PsmParameter()
                    .esmModel(esmModel)
                    .psmModel(psmModel)
                    .stringMaxLength(workParam.stringMaxLength)
                    .log(getTransformationContext().getByClass(Logger.class).orElseGet(() -> logger))
                    .scriptUri(transformationScriptRoot)
                    .createTrace(workParam.createTrace)
                    .useCache(workParam.useCache)
                    .parallel(workParam.parallel)
                    .generateActors(workParam.generateActors)
                    .generateOperations(workParam.generateOperations)
                    .generateBehaviours(workParam.generateBehaviours)
                    .generateTransferObjectTypes(workParam.generateTransferObjectTypes)
                    .generateDefaultTransferObjectTypes(workParam.generateDefaultTransferObjectTypes)
            );

            getTransformationContext().put(esm2PsmTransformationTrace);
        }
    }

    private void executeZeta(EsmModel esmModel, PsmModel psmModel, Esm2PsmWorkParameter workParam) throws Exception {
        try {
            Esm2PsmTransformationTrace esm2PsmTransformationTrace = Esm2PsmZeta.executeEsm2PsmTransformation(
                    Esm2PsmZeta.Esm2PsmZetaParameter.esm2PsmZetaParameter()
                            .esmModel(esmModel)
                            .psmModel(psmModel)
                            .stringMaxLength(workParam.stringMaxLength)
                            .log(getTransformationContext().getByClass(Logger.class).orElse(log))
                            .createTrace(workParam.createTrace)
                            .useCache(workParam.useCache)
                            .parallel(workParam.parallel)
                            .generateActors(workParam.generateActors)
                            .generateOperations(workParam.generateOperations)
                            .generateBehaviours(workParam.generateBehaviours)
                            .generateTransferObjectTypes(workParam.generateTransferObjectTypes)
                            .generateDefaultTransferObjectTypes(workParam.generateDefaultTransferObjectTypes)
                            .build()
            );
            getTransformationContext().put(esm2PsmTransformationTrace);
        } catch (UnsupportedOperationException e) {
            log.warn("Zeta transformation not yet implemented, falling back to Epsilon: {}", e.getMessage());
            executeEpsilon(esmModel, psmModel, workParam);
        }
    }

    private void executeDual(EsmModel esmModel, PsmModel psmModel, Esm2PsmWorkParameter workParam) throws Exception {
        try {
            Esm2PsmDual.DualModeResult result = Esm2PsmDual.executeEsm2PsmDualTransformation(
                    Esm2PsmDual.Esm2PsmDualParameter.esm2PsmDualParameter()
                            .esmModel(esmModel)
                            .psmModel(psmModel)
                            .scriptUri(transformationScriptRoot)
                            .stringMaxLength(workParam.stringMaxLength)
                            .log(getTransformationContext().getByClass(Logger.class).orElse(log))
                            .createTrace(workParam.createTrace)
                            .useCache(workParam.useCache)
                            .parallel(workParam.parallel)
                            .generateActors(workParam.generateActors)
                            .generateOperations(workParam.generateOperations)
                            .generateBehaviours(workParam.generateBehaviours)
                            .generateTransferObjectTypes(workParam.generateTransferObjectTypes)
                            .generateDefaultTransferObjectTypes(workParam.generateDefaultTransferObjectTypes)
                            .build()
            );
            
            // Use Epsilon trace as the primary result (Zeta result used for comparison)
            if (result.getEpsilonTrace() != null) {
                getTransformationContext().put(result.getEpsilonTrace());
            }
            
            // Store dual mode result for inspection
            getTransformationContext().put(result);
            
            // Log performance comparison if available
            if (result.getEpsilonMetrics() != null && result.getZetaMetrics() != null) {
                log.info(result.getPerformanceReport());
            }
        } catch (Exception e) {
            log.warn("Dual mode transformation failed, falling back to Epsilon: {}", e.getMessage());
            executeEpsilon(esmModel, psmModel, workParam);
        }
    }

    public static void main(String[] args) throws Exception {

        File esmModelFile = new File(args[0]);
        String modelName = args[1];
        File psmModelFile = new File(args[2]);
        Boolean validate = true;

        if (args.length >= 4) {
            try {
                validate = Boolean.parseBoolean(args[3]);
            } catch (Exception e) {
            }
        }

        Esm2PsmWork esm2PsmWork;
        TransformationContext transformationContext;

        EsmModel esmModel = EsmModel.loadEsmModel(
                esmLoadArgumentsBuilder().file(esmModelFile));

        if (validate) {
            try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
                EsmEpsilonValidator.validateEsm(bufferedLog, esmModel, EsmEpsilonValidator.calculateEsmValidationScriptURI());
            }
        }

        transformationContext = new TransformationContext(modelName);
        transformationContext.put(esmModel);

        esm2PsmWork = new Esm2PsmWork(transformationContext, Esm2Psm.calculateEsm2PsmTransformationScriptURI());

        WorkFlow workflow = aNewSequentialFlow().execute(esm2PsmWork).build();
        WorkFlowEngine workFlowEngine = aNewWorkFlowEngine().build();
        WorkReport workReport = workFlowEngine.run(workflow);

        PsmModel psmModel = transformationContext.getByClass(PsmModel.class).get();
        psmModel.savePsmModel(psmSaveArgumentsBuilder().file(psmModelFile).build());
    }

}
