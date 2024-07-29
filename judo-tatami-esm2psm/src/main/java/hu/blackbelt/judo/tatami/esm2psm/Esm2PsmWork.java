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
import hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngine;
import hu.blackbelt.judo.tatami.core.workflow.flow.WorkFlow;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import lombok.Builder;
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

    @Builder(builderMethodName = "esm2PsmWorkParameter")
    public static final class Esm2PsmWorkParameter {
        @Builder.Default
        Integer stringMaxLength = 65536;
        @Builder.Default
        Boolean createTrace = false;
        @Builder.Default
        Boolean parallel = true;
        @Builder.Default
        Boolean useCache = false;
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
        @Builder.Default
        boolean generateOptionalTransferObjectTypes = false;
    }

    final URI transformationScriptRoot;

    public Esm2PsmWork(TransformationContext transformationContext, URI transformationScriptRoot) {
        super(transformationContext);
        this.transformationScriptRoot = transformationScriptRoot;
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

        Esm2PsmWorkParameter workParam = getTransformationContext().getByClass(Esm2PsmWorkParameter.class)
                .orElseGet(() -> Esm2PsmWorkParameter.esm2PsmWorkParameter().build());

        try (final StringBuilderLogger logger = new StringBuilderLogger(log)) {
            Esm2PsmTransformationTrace esm2PsmTransformationTrace = executeEsm2PsmTransformation(Esm2Psm.Esm2PsmParameter.esm2PsmParameter()
                    .esmModel(esmModel.get())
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
                    .generateOptionalTransferObjectTypes(workParam.generateOptionalTransferObjectTypes)
            );

            getTransformationContext().put(esm2PsmTransformationTrace);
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
