package hu.blackbelt.judo.tatami.asm2script;

/*-
 * #%L
 * Judo :: Tatami :: Asm2Script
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

import static hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngineBuilder.aNewWorkFlowEngine;
import static hu.blackbelt.judo.tatami.core.workflow.flow.SequentialFlow.Builder.aNewSequentialFlow;
import static hu.blackbelt.judo.tatami.psm2asm.etl.Psm2Asm.Psm2AsmParameter.psm2AsmParameter;
import static hu.blackbelt.judo.tatami.psm2asm.etl.Psm2Asm.executePsm2AsmTransformation;
import static hu.blackbelt.judo.tatami.psm2measure.etl.Psm2Measure.Psm2MeasureParameter.psm2MeasureParameter;
import static hu.blackbelt.judo.tatami.psm2measure.etl.Psm2Measure.executePsm2MeasureTransformation;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.stream.Stream;

import hu.blackbelt.judo.tatami.core.TransformationMode;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.ecore.util.builder.EPackageBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngine;
import hu.blackbelt.judo.tatami.core.workflow.flow.WorkFlow;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import hu.blackbelt.model.northwind.Demo;

@Slf4j
public class Asm2ScriptWorkTest {

    AsmModel asmModel;
    MeasureModel measureModel;

    static Stream<Arguments> transformationModes() {
        return Stream.of(
                Arguments.of(TransformationMode.ETL),
                Arguments.of(TransformationMode.ZETA)
        );
    }

    @BeforeEach
    void setUp() throws Exception {
        final PsmModel psmModel = new Demo().fullDemo();

        // Create empty ASM model
        asmModel = AsmModel.buildAsmModel()
                .build();

        asmModel.getAsmModelResourceSupport().addContent(EPackageBuilder.create()
                .withName("test")
                .withNsPrefix("test")
                .withNsURI("http://blackbelt.hu/judo/test")
                .build());

        // Create empty Measure model
        measureModel = MeasureModel.buildMeasureModel()
                .name(asmModel.getName())
                .build();

        executePsm2AsmTransformation(psm2AsmParameter().psmModel(psmModel).asmModel(asmModel));
        executePsm2MeasureTransformation(psm2MeasureParameter().psmModel(psmModel).measureModel(measureModel));
    }

    @ParameterizedTest(name = "testSimpleWorkflow with {0} mode")
    @MethodSource("transformationModes")
    void testSimpleWorkflow(TransformationMode mode) {
        TransformationContext transformationContext = new TransformationContext(asmModel.getName());
        transformationContext.put(asmModel);
        transformationContext.put(measureModel);

        Asm2ScriptWork asm2ScriptWork = new Asm2ScriptWork(transformationContext,
                Asm2ScriptWork.Asm2ScriptWorkParameter.asm2ScriptWorkParameter()
                        .transformationMode(mode)
                        .build());

        WorkFlow workflow = aNewSequentialFlow().execute(asm2ScriptWork).build();

        WorkFlowEngine workFlowEngine = aNewWorkFlowEngine().build();
        WorkReport workReport = workFlowEngine.run(workflow);

        log.info("Workflow completed with status {} using {} mode", workReport.getStatus(), mode, workReport.getError());
        assertThat(workReport.getStatus(), equalTo(WorkStatus.COMPLETED));
    }
}
