package hu.blackbelt.judo.tatami.esm.validation;

/*-
 * #%L
 * Judo :: Tatami :: Esm Validation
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
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.tatami.common.ValidationMode;
import hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngine;
import hu.blackbelt.judo.tatami.core.workflow.flow.WorkFlow;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class EsmValidationWorkTest {

    public static final String NORTHWIND = "northwind";

    TransformationContext transformationContext;

    static Stream<Arguments> validationModes() {
        return Stream.of(
                Arguments.of(ValidationMode.EPSILON),
                Arguments.of(ValidationMode.ZETA)
        );
    }

    @BeforeEach
    void setUp() throws Exception {
        EsmModel esmModel = NorthwindEsmModel.fullDemo();
        transformationContext = new TransformationContext(NORTHWIND);
        transformationContext.put(esmModel);
    }

    @ParameterizedTest(name = "testSimpleWorkflow with {0} mode")
    @MethodSource("validationModes")
    void testSimpleWorkflow(ValidationMode mode) {
        EsmValidationWork esmValidationWork = new EsmValidationWork(transformationContext,
                EsmValidationWork.EsmValidationWorkParameter.esmValidationWorkParameter()
                        .validationMode(mode)
                        .build());

        WorkFlow workflow = aNewSequentialFlow().execute(esmValidationWork).build();

        WorkFlowEngine workFlowEngine = aNewWorkFlowEngine().build();
        WorkReport workReport = workFlowEngine.run(workflow);

        log.info("Workflow completed with status {}", workReport.getStatus(), workReport.getError());
        assertThat(workReport.getStatus(), equalTo(WorkStatus.COMPLETED));
    }

}
