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

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.util.EContentAdapter;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

/**
 * TP-38 (JNG-6461): the legacy workflow, run in parallel on the Northwind ESM, leaves exactly one measure-change
 * content adapter on the measure ResourceSet. Every {@code AsmModelAdapter} (asm2expression, asm2script, expression
 * validation, asm2query) used to attach its own {@code EContentAdapter}, concurrently, which raced (up to 4 adapters).
 */
public class EsmDefaultWorkflowMeasureAdapterTest {

    @Test
    void parallelLegacyRunLeavesOneMeasureContentAdapter() throws Exception {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        NorthwindEsmModel.fullDemo().saveEsmModel(esmSaveArgumentsBuilder().validateModel(false).outputStream(bytes));
        final EsmModel esm = EsmModel.loadEsmModel(esmLoadArgumentsBuilder()
                .inputStream(new ByteArrayInputStream(bytes.toByteArray())));

        final EsmDefaultWorkflow workflow = new EsmDefaultWorkflow(DefaultWorkflowSetupParameters.defaultWorkflowSetupParameters()
                .esmModel(esm)
                .dialectList(List.of("hsqldb"))
                .runInParallel(true)
                .validateModels(true));
        final WorkReport report = workflow.startDefaultWorkflow();
        assertThat(report.getStatus(), equalTo(WorkStatus.COMPLETED));

        final ResourceSet measureResourceSet = workflow.getTransformationContext().getByClass(MeasureModel.class)
                .orElseThrow(() -> new AssertionError("no measure model in the transformation context"))
                .getResourceSet();
        final List<String> contentAdapters = measureResourceSet.eAdapters().stream()
                .filter(EContentAdapter.class::isInstance)
                .map(a -> a.getClass().getName())
                .collect(Collectors.toList());
        assertThat("content adapters on the measure ResourceSet: " + contentAdapters, contentAdapters, hasSize(1));
    }
}
