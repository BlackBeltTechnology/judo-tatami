package org.judo.tatami.workflow;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import hu.blackbelt.judo.tatami.workflow.DefaultWorkflowSetupParameters;
import hu.blackbelt.judo.tatami.workflow.EsmDefaultWorkflow;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.loadEsmModel;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

@Slf4j
public class EsmDefaultWorkflowWithCalculatedUriTest {

    EsmDefaultWorkflow defaultWorkflow;

    private WorkReport workReport;

    public static final String MODEL_NAME = "northwind2";
    public static final String TARGET_CLASSES = "target/test-classes";
    public static final String ESM_MODEL = "northwind2-esm.model";

    public static final File TARGET_TEST_CLASSES = new File("target/test-classes");
    public static final List<String> DIALECT_LIST = new ArrayList<>(Arrays.asList("hsqldb", "oracle", "postgresql"));

    @Test
    void testDefaultWorkflowWithCalculatedUri() throws URISyntaxException, IOException, EsmModel.EsmValidationException {
        final EsmModel esmModel = loadEsmModel(esmLoadArgumentsBuilder()
                .name(MODEL_NAME)
                .file(new File(TARGET_CLASSES, ESM_MODEL))
                .build());

        defaultWorkflow = new EsmDefaultWorkflow(
                DefaultWorkflowSetupParameters.addTransformerCalculatedUris(
                        DefaultWorkflowSetupParameters.defaultWorkflowSetupParameters())
                        .validateModels(true)
                        .saveModels(true)
                        .targetDirectory(TARGET_TEST_CLASSES)
                        .esmModel(esmModel)
                        .modelName(MODEL_NAME)
                        .dialectList(DIALECT_LIST));
        workReport = defaultWorkflow.startDefaultWorkflow();
        //saveModels(defaultWorkflow.getTransformationContext(), TARGET_TEST_CLASSES, DIALECT_LIST);
        //validateModels(defaultWorkflow.getTransformationContext(), DIALECT_LIST);
        assertThat(workReport.getStatus(), equalTo(WorkStatus.COMPLETED));
    }
}