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

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.SaveArguments.psmSaveArgumentsBuilder;
import static hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngineBuilder.aNewWorkFlowEngine;
import static hu.blackbelt.judo.tatami.core.workflow.flow.SequentialFlow.Builder.aNewSequentialFlow;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.calculateEsm2PsmTransformationScriptURI;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.util.Optional;
import java.util.stream.Stream;

import hu.blackbelt.judo.tatami.common.TransformationMode;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngine;
import hu.blackbelt.judo.tatami.core.workflow.flow.WorkFlow;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;

@Slf4j
class Esm2PsmWorkTest {

    public static final String NORTHWIND = "northwind";
    public static final String TARGET_TEST_CLASSES = "target/test-classes";

    EsmModel esmModel;
    TransformationContext transformationContext;

    static Stream<Arguments> transformationModes() {
        return Stream.of(
                Arguments.of(TransformationMode.EPSILON),
                Arguments.of(TransformationMode.ZETA)
        );
    }

    @BeforeEach
    void setUp() throws Exception {
        esmModel = NorthwindEsmModel.fullDemo();

        transformationContext = new TransformationContext(NORTHWIND);
        transformationContext.put(esmModel);

        esmModel.saveEsmModel(esmSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, NORTHWIND + "-esm.model")).build());
    }

    @ParameterizedTest(name = "testSimpleWorkflow with {0} mode")
    @MethodSource("transformationModes")
    void testSimpleWorkflow(TransformationMode mode) throws IOException, PsmModel.PsmValidationException {
        Esm2PsmWork esm2PsmWork = new Esm2PsmWork(transformationContext, calculateEsm2PsmTransformationScriptURI(),
                Esm2PsmWork.Esm2PsmWorkParameter.esm2PsmWorkParameter()
                        .transformationMode(mode)
                        .build());

        WorkFlow workflow = aNewSequentialFlow().execute(esm2PsmWork).build();

        WorkFlowEngine workFlowEngine = aNewWorkFlowEngine().build();
        WorkReport workReport = workFlowEngine.run(workflow);

        log.info("Workflow completed with status {} using {} mode", workReport.getStatus(), mode, workReport.getError());

        assertThat(workReport.getStatus(), equalTo(WorkStatus.COMPLETED));

        Optional<PsmModel> psmModel = transformationContext.getByClass(PsmModel.class);
        assertTrue(psmModel.isPresent());
        psmModel.get().savePsmModel(psmSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, NORTHWIND + "-" + mode.name().toLowerCase() + "-psm.model")));
    }

}
