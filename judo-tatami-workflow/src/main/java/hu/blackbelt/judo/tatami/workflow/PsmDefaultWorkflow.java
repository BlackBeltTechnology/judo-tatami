package hu.blackbelt.judo.tatami.workflow;

import com.google.common.collect.Lists;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.expression.runtime.ExpressionModel;
import hu.blackbelt.judo.meta.liquibase.runtime.LiquibaseModel;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.openapi.runtime.OpenapiModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.meta.rdbms.runtime.RdbmsModel;
import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import hu.blackbelt.judo.tatami.asm2expression.Asm2ExpressionWork;
import hu.blackbelt.judo.tatami.asm2jaxrsapi.Asm2JAXRSAPIWork;
import hu.blackbelt.judo.tatami.asm2openapi.Asm2OpenAPITransformationTrace;
import hu.blackbelt.judo.tatami.asm2openapi.Asm2OpenAPIWork;
import hu.blackbelt.judo.tatami.asm2rdbms.Asm2RdbmsTransformationTrace;
import hu.blackbelt.judo.tatami.asm2rdbms.Asm2RdbmsWork;
import hu.blackbelt.judo.tatami.asm2script.Asm2ScriptWork;
import hu.blackbelt.judo.tatami.asm2sdk.Asm2SDKWork;
import hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngine;
import hu.blackbelt.judo.tatami.core.workflow.flow.WorkFlow;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWorkConfiguration;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReportPredicate;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import hu.blackbelt.judo.tatami.psm2asm.Psm2AsmTransformationTrace;
import hu.blackbelt.judo.tatami.psm2asm.Psm2AsmWork;
import hu.blackbelt.judo.tatami.psm2measure.Psm2MeasureTransformationTrace;
import hu.blackbelt.judo.tatami.psm2measure.Psm2MeasureWork;
import hu.blackbelt.judo.tatami.rdbms2liquibase.Rdbms2LiquibaseWork;
import hu.blackbelt.judo.tatami.script2operation.Script2OperationWork;
import lombok.Getter;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.LoadArguments.psmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.loadPsmModel;
import static hu.blackbelt.judo.tatami.asm2jaxrsapi.Asm2JAXRSAPIWork.JAXRSAPI_OUTPUT;
import static hu.blackbelt.judo.tatami.asm2sdk.Asm2SDKWork.SDK_OUTPUT;
import static hu.blackbelt.judo.tatami.core.ThrowingSupplier.sneakyThrows;
import static hu.blackbelt.judo.tatami.core.workflow.engine.WorkFlowEngineBuilder.aNewWorkFlowEngine;
import static hu.blackbelt.judo.tatami.core.workflow.flow.ConditionalFlow.Builder.aNewConditionalFlow;
import static hu.blackbelt.judo.tatami.core.workflow.flow.SequentialFlow.Builder.aNewSequentialFlow;
import static hu.blackbelt.judo.tatami.script2operation.Script2OperationWork.OPERATION_OUTPUT;
import static hu.blackbelt.judo.tatami.workflow.DefaultWorkflowValidate.validateModels;
import static java.util.Optional.of;
import static java.util.Optional.ofNullable;

public class PsmDefaultWorkflow {

    @Getter
    protected TransformationContext transformationContext;

    protected DefaultWorkflowSetupParameters parameters;

    protected WorkFlow workflow;

    protected WorkReport workReport;

    protected final List<AbstractTransformationWork> psmWorks = Lists.newArrayList();
    protected final List<AbstractTransformationWork> asmWorks = Lists.newArrayList();
    protected final List<AbstractTransformationWork> rdbmsWorks = new ArrayList<>();
    protected final List<AbstractTransformationWork> scriptWorks = new ArrayList<>();

    public PsmDefaultWorkflow(DefaultWorkflowSetupParameters.DefaultWorkflowSetupParametersBuilder builder) {
        this(builder.build());
    }

    public PsmDefaultWorkflow(DefaultWorkflowSetupParameters params) {
        transformationContext = new TransformationContext(params.getModelName());
        this.parameters = params;
    }

    protected AbstractTransformationWorkConfiguration.AbstractTransformationWorkConfigurationBuilder configurationBuilder() {
        return AbstractTransformationWorkConfiguration.builder()
                .validate(parameters.getValidateModels())
                .saveOutputModel(parameters.getSaveModels())
                .deleteOutputModelOnExit(parameters.getDeleteSavedModelsOnExit())
                .targetDirectory(parameters.getTargetDirectory());
    }

    protected void configure() {
        if (!parameters.getIgnorePsm2Measure()) {
            Psm2MeasureWork psm2MeasureWork = new Psm2MeasureWork(configurationBuilder()
                    .transformationContext(transformationContext)
                    .transformationScriptRoot(parameters.getPsm2MeasureModelTransformationScriptURI())
                    .build());
            psmWorks.add(psm2MeasureWork);
        }
        if (!parameters.getIgnorePsm2Asm()) {
            Psm2AsmWork psm2AsmWork = new Psm2AsmWork(configurationBuilder()
                    .transformationContext(transformationContext)
                    .transformationScriptRoot(parameters.getPsm2AsmModelTransformationScriptURI())
                    .build());
            psmWorks.add(psm2AsmWork);

            if (!parameters.getIgnoreAsm2Rdbms()) {
                parameters.getDialectList().forEach(dialect -> asmWorks.add(new Asm2RdbmsWork(configurationBuilder()
                        .transformationContext(transformationContext)
                        .transformationScriptRoot(parameters.getAsm2RdbmsModelTransformationScriptURI())
                        .build(),
                        parameters.getAsm2RdbmsModelTransformationModelURI(),
                        dialect)));

                if (!parameters.getIgnoreRdbms2Liquibase()) {
                    parameters.getDialectList()
                            .forEach(dialect -> rdbmsWorks.add(new Rdbms2LiquibaseWork(configurationBuilder()
                                    .transformationContext(transformationContext)
                                    .transformationScriptRoot(parameters.getRdbms2LiquibaseModelTransformationScriptURI())
                                    .build(),
                                    dialect)));
                }
            }
            if (!parameters.getIgnoreAsm2Expression() && !parameters.getIgnorePsm2Measure()) {
                Asm2ExpressionWork asm2ExpressionWork = new Asm2ExpressionWork(configurationBuilder()
                        .transformationContext(transformationContext)
                        .build());
                asmWorks.add(asm2ExpressionWork);
            }
            if (!parameters.getIgnoreAsm2Script() && !parameters.getIgnorePsm2Measure()) {
                Asm2ScriptWork asm2ScriptWork = new Asm2ScriptWork(configurationBuilder()
                        .transformationContext(transformationContext)
                        .build());
                asmWorks.add(asm2ScriptWork);
            }

            if (!parameters.getIgnoreAsm2Openapi()) {
                Asm2OpenAPIWork asm2OpenapiWork = new Asm2OpenAPIWork(configurationBuilder()
                        .transformationContext(transformationContext)
                        .transformationScriptRoot(parameters.getAsm2OpenapiModelTransformationScriptURI())
                        .build());
                asmWorks.add(asm2OpenapiWork);
            }
            if (!parameters.getIgnoreAsm2jaxrsapi()) {
                Asm2JAXRSAPIWork asm2jaxrsapiWork = new Asm2JAXRSAPIWork(configurationBuilder()
                        .transformationContext(transformationContext)
                        .transformationScriptRoot(parameters.getAsm2jaxrsapiModelTransformationScriptURI())
                        .build());
                asmWorks.add(asm2jaxrsapiWork);
            }
            if (!parameters.getIgnoreAsm2sdk()) {
                Asm2SDKWork asm2sdkWork = new Asm2SDKWork(configurationBuilder()
                        .transformationContext(transformationContext)
                        .transformationScriptRoot(parameters.getAsm2sdkModelTransformationScriptURI())
                        .build());
                asmWorks.add(asm2sdkWork);
            }
            if (!parameters.getIgnoreScript2Operation() && !parameters.getIgnoreAsm2Script() && !parameters.getIgnorePsm2Measure()) {
                Script2OperationWork script2OperationWork = new Script2OperationWork(configurationBuilder()
                        .transformationContext(transformationContext)
                        .build());
                scriptWorks.add(script2OperationWork);
            }
        }

        workflow = createWorkflow();
    }

    protected WorkFlow createWorkflow() {
        return aNewConditionalFlow()
                .named("Conditional when all PSM Transformations COMPLETED Run All ASM Transformations")
                .execute(aNewSequentialFlow()
                        .named("PSM Transformations")
                        .execute(psmWorks.toArray(new AbstractTransformationWork[psmWorks.size()]))
                        .build())
                .when(WorkReportPredicate.COMPLETED)
                .then(aNewConditionalFlow()
                        .named("Conditional when all ASM Transformations COMPLETED Run All RDBMS Transformations")
                        .execute(aNewSequentialFlow()
                                .named("Sequential ASM Transformations")
                                .execute(asmWorks.toArray(new AbstractTransformationWork[asmWorks.size()]))
                                .build())
                        .when(WorkReportPredicate.COMPLETED)
                        .then(aNewConditionalFlow()
                                .named("Conditional when all RDBMS Transformations COMPLETED Run All Script Transformation")
                                .execute(aNewSequentialFlow()
                                        .named("Sequential RDBMS Transformations")
                                        .execute(rdbmsWorks.toArray(new AbstractTransformationWork[rdbmsWorks.size()]))
                                        .build())
                                .when(WorkReportPredicate.COMPLETED)
                                .then(aNewSequentialFlow()
                                        .named("Sequential Script Transformations")
                                        .execute(
                                                scriptWorks.toArray(new AbstractTransformationWork[scriptWorks.size()]))
                                        .build())
                                .build())
                        .build())
                .build();
    }

    protected void process() {
        WorkFlowEngine workFlowEngine = aNewWorkFlowEngine().build();
        workReport = workFlowEngine.run(workflow);

        if (workReport.getStatus() == WorkStatus.FAILED) {
            throw new IllegalStateException("Transformation failed", workReport.getError());
        }
    }

    protected void verify() {
        TransformationContext.TransformationContextVerifier verifier = transformationContext.transformationContextVerifier;

        if (!parameters.getIgnorePsm2Measure()) {
            verifier.isClassExists(MeasureModel.class);
            verifier.isClassExists(Psm2MeasureTransformationTrace.class);
        }
        if (!parameters.getIgnorePsm2Asm()) {
            verifier.isClassExists(AsmModel.class);
            verifier.isClassExists(Psm2AsmTransformationTrace.class);

            if (!parameters.getIgnoreAsm2Rdbms()) {
                verifier.isMultipleKeyExists(RdbmsModel.class, parameters.getDialectList().stream().map(d -> "rdbms:" + d).toArray());
                verifier.isMultipleKeyExists(Asm2RdbmsTransformationTrace.class, parameters.getDialectList().stream().map(d -> "asm2rdbmstrace:" + d).toArray());
                if (!parameters.getIgnoreRdbms2Liquibase()) {
                    verifier.isMultipleKeyExists(LiquibaseModel.class, parameters.getDialectList().stream().map(d -> "liquibase:" + d).toArray());
                }
            }
            if (!parameters.getIgnoreAsm2Expression() && !parameters.getIgnorePsm2Measure()) {
                verifier.isClassExists(ExpressionModel.class);
            }
            if (!parameters.getIgnoreAsm2Script() && !parameters.getIgnorePsm2Measure()) {
                verifier.isClassExists(ScriptModel.class);
            }
            if (!parameters.getIgnoreAsm2Openapi()) {
                verifier.isClassExists(OpenapiModel.class);
                verifier.isClassExists(Asm2OpenAPITransformationTrace.class);
            }
            if (!parameters.getIgnoreAsm2jaxrsapi()) {
                verifier.isKeyExists(InputStream.class, JAXRSAPI_OUTPUT);
            }
            if (!parameters.getIgnoreAsm2sdk()) {
                verifier.isKeyExists(InputStream.class, SDK_OUTPUT);
            }
            if (!parameters.getIgnoreScript2Operation() && !parameters.getIgnoreAsm2Script() && !parameters.getIgnorePsm2Measure()) {
                verifier.isKeyExists(InputStream.class, OPERATION_OUTPUT);
            }
        }

        if (!verifier.isAllExists()) {
            throw new IllegalStateException("One or more models are missing for the transformation context.");
        }

        if (parameters.getValidateModels()) {
            validateModels(transformationContext, parameters.getDialectList());
        }
    }

    public WorkReport startDefaultWorkflow() {
        // Loading Psm model here if it is not presented.
        PsmModel psmModel = ofNullable(parameters.getPsmModel()).orElseGet(() ->
                sneakyThrows(() -> loadPsmModel(psmLoadArgumentsBuilder()
                        .inputStream(
                                of(parameters.getPsmModelSourceURI()).orElseThrow(() ->
                                        new IllegalArgumentException("A psmModel and psmModelSourceUri have to be defined"))
                                        .toURL().openStream())
                        .name(parameters.getModelName()))));
        transformationContext.put(psmModel);

        if (parameters.getIgnorePsm2Asm() && parameters.getIgnorePsm2Measure()) {
            throw new IllegalArgumentException("All transformation paths are ignored");
        }

        configure();
        process();
        verify();

        return workReport;
    }
}
