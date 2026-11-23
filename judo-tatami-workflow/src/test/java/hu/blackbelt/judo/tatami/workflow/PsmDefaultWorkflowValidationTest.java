package hu.blackbelt.judo.tatami.workflow;

/*-
 * #%L
 * Judo :: Tatami :: Workflow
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

import ch.qos.logback.classic.Level;
import com.google.common.collect.ImmutableList;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.psm.data.AssociationEnd;
import hu.blackbelt.judo.meta.psm.data.EntityType;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.type.Cardinality;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import hu.blackbelt.judo.tatami.psm.validation.PsmValidationWork;
import hu.blackbelt.judo.tatami.psm2asm.Psm2AsmWork;
import hu.blackbelt.model.northwind.Demo;
import org.eclipse.emf.common.util.URI;
import org.junit.jupiter.api.Test;

import java.util.List;

import static hu.blackbelt.judo.meta.psm.data.util.builder.DataBuilders.newAssociationEndBuilder;
import static hu.blackbelt.judo.meta.psm.data.util.builder.DataBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.psm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.meta.psm.service.util.builder.ServiceBuilders.newMappedTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.psm.service.util.builder.ServiceBuilders.newTransferObjectRelationBuilder;
import static hu.blackbelt.judo.meta.psm.type.util.builder.TypeBuilders.newCardinalityBuilder;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The legacy {@link PsmDefaultWorkflow} validates a PSM input once before psm2asm, and an invalid PSM stops the
 * workflow before any ASM exists (TP-10, TP-11). See change: yaml-pipeline-adoption-blockers (D6).
 */
public class PsmDefaultWorkflowValidationTest {

    private static final String PSM_VALIDATION = "Executing PSM validation";
    private static final String PSM_TO_ASM = "Executing PSM to ASM transformation";

    private static DefaultWorkflowSetupParameters.DefaultWorkflowSetupParametersBuilder parameters(PsmModel psmModel,
                                                                                                   boolean runInParallel) {
        return DefaultWorkflowSetupParameters.defaultWorkflowSetupParameters()
                .psmModel(psmModel)
                .dialectList(List.of("hsqldb"))
                .validateModels(true)
                .runInParallel(runInParallel)
                .enableMetrics(true)
                .ignorePsm2Measure(true)
                .ignoreAsm2Rdbms(true)
                .ignoreAsm2Keycloak(true)
                .ignoreAsm2Expression(true)
                .ignoreAsm2Query(true)
                .ignoreAsm2Script(true)
                .ignoreScript2Operation(true);
    }

    private static Cardinality many() {
        return newCardinalityBuilder().withLower(0).withUpper(-1).build();
    }

    /** TP-1 shape: T1.r1 embedded -> T2, T2.r2 embedded -> T1, bindings are the partner ends of one association. */
    private static PsmModel psmWithEmbeddedCycle() {
        final EntityType e1 = newEntityTypeBuilder().withName("E1").build();
        final EntityType e2 = newEntityTypeBuilder().withName("E2").build();
        final AssociationEnd end1 = newAssociationEndBuilder().withName("end1").withTarget(e2).withCardinality(many()).build();
        final AssociationEnd end2 = newAssociationEndBuilder().withName("end2").withTarget(e1).withCardinality(many()).build();
        e1.getRelations().add(end1);
        e2.getRelations().add(end2);
        end1.setPartner(end2);
        end2.setPartner(end1);
        final MappedTransferObjectType t1 = newMappedTransferObjectTypeBuilder().withName("T1").withEntityType(e1).build();
        final MappedTransferObjectType t2 = newMappedTransferObjectTypeBuilder().withName("T2").withEntityType(e2).build();
        final TransferObjectRelation r1 = newTransferObjectRelationBuilder().withName("r1").withTarget(t2)
                .withEmbedded(true).withBinding(end1).withCardinality(many()).build();
        final TransferObjectRelation r2 = newTransferObjectRelationBuilder().withName("r2").withTarget(t1)
                .withEmbedded(true).withBinding(end2).withCardinality(many()).build();
        t1.getRelations().add(r1);
        t2.getRelations().add(r2);

        final PsmModel psmModel = buildPsmModel().uri(URI.createURI("memory:cycle-psm.model")).build();
        psmModel.addContent(newModelBuilder().withName("cycle").withElements(ImmutableList.of(e1, e2, t1, t2)).build());
        return psmModel;
    }

    /** TP-10: an invalid PSM fails the workflow in both modes; no ASM model is produced. */
    @Test
    void invalidPsmFailsBeforePsm2Asm() {
        for (boolean parallel : new boolean[]{false, true}) {
            final PsmDefaultWorkflow workflow = new PsmDefaultWorkflow(parameters(psmWithEmbeddedCycle(), parallel));
            try (WorkflowLogCapture log = new WorkflowLogCapture().capture(Psm2AsmWork.class, Level.INFO)) {
                final IllegalStateException failure = assertThrows(IllegalStateException.class,
                        workflow::startDefaultWorkflow, "parallel=" + parallel);
                assertEquals("Transformation failed", failure.getMessage());
                assertTrue(String.valueOf(failure.getCause()).contains("EmbeddedOnBothSidesAreNotAllowed"),
                        "parallel=" + parallel + ": " + failure.getCause());
                assertFalse(workflow.getTransformationContext().getByClass(AsmModel.class).isPresent(), "parallel=" + parallel);
                assertEquals(0, log.count(PSM_TO_ASM), "parallel=" + parallel);
            }
            assertThat(workflow.getMetrics().getInvocationCounts().get("PsmValidationWork"), equalTo(1));
            assertFalse(workflow.getMetrics().getInvocationCounts().containsKey("Psm2AsmWork"), "parallel=" + parallel);
        }
    }

    /** TP-11: a PSM input is validated exactly once, before psm2asm; the run completes. */
    @Test
    void psmInputIsValidatedOnceBeforePsm2Asm() throws Exception {
        for (boolean parallel : new boolean[]{false, true}) {
            final PsmDefaultWorkflow workflow = new PsmDefaultWorkflow(parameters(new Demo().fullDemo(), parallel));
            final WorkReport report;
            final WorkflowLogCapture log;
            try (WorkflowLogCapture capture = new WorkflowLogCapture()
                    .capture(PsmValidationWork.class, Level.INFO)
                    .capture(Psm2AsmWork.class, Level.INFO)) {
                report = workflow.startDefaultWorkflow();
                log = capture;

                assertThat("parallel=" + parallel, report.getStatus(), equalTo(WorkStatus.COMPLETED));
                assertThat(workflow.getMetrics().getInvocationCounts().get("PsmValidationWork"), equalTo(1));
                assertEquals(1, log.count(PSM_VALIDATION), log.messages().toString());
                assertThat(log.indexOf(PSM_TO_ASM), greaterThan(log.indexOf(PSM_VALIDATION)));
                assertThat(log.indexOf(PSM_VALIDATION), greaterThan(-1));
            }
            assertTrue(workflow.getTransformationContext().getByClass(AsmModel.class).isPresent(), "parallel=" + parallel);
        }
    }
}
