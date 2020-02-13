package org.judo.tatami.workflow;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel.PsmValidationException;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import hu.blackbelt.judo.tatami.workflow.DefaultWorkflowSetupParameters;
import hu.blackbelt.judo.tatami.workflow.EsmDefaultWorkflow;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.loadEsmModel;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

@Slf4j
public class EsmDefaultWorkflowWithCalculatedUriTest {

    EsmDefaultWorkflow defaultWorkflow;

    private WorkReport workReport;

    public static final String MODEL_NAME = "northwind";
    public static final String TARGET_CLASSES = "target/test-classes";
    public static final String ESM_MODEL = MODEL_NAME + "-esm.model";

    @Test
    void testDefaultWorkflowWithCalculatedUri() throws URISyntaxException, IOException, PsmValidationException, EsmModel.EsmValidationException {
        final EsmModel esmModel = loadEsmModel(esmLoadArgumentsBuilder()
                .name(MODEL_NAME)
                .file(new File(TARGET_CLASSES, ESM_MODEL))
                .build());

        defaultWorkflow = new EsmDefaultWorkflow(
                DefaultWorkflowSetupParameters.addTransformerCalculatedUris(
                        DefaultWorkflowSetupParameters.defaultWorkflowSetupParameters())
                        .esmModel(esmModel)
                        .modelName(MODEL_NAME)
                        .dialectList(ImmutableList.of("hsqldb", "oracle")));
        workReport = defaultWorkflow.startDefaultWorkflow();
        assertThat(workReport.getStatus(), equalTo(WorkStatus.COMPLETED));
    }
}