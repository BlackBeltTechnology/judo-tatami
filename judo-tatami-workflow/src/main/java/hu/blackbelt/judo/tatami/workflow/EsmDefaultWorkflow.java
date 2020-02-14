package hu.blackbelt.judo.tatami.workflow;

import com.google.common.collect.Lists;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.workflow.flow.WorkFlow;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReportPredicate;
import hu.blackbelt.judo.tatami.esm2psm.Esm2PsmTransformationTrace;
import hu.blackbelt.judo.tatami.esm2psm.Esm2PsmWork;

import java.util.List;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.loadEsmModel;
import static hu.blackbelt.judo.tatami.core.ThrowingSupplier.sneakyThrows;
import static hu.blackbelt.judo.tatami.core.workflow.flow.ConditionalFlow.Builder.aNewConditionalFlow;
import static hu.blackbelt.judo.tatami.core.workflow.flow.SequentialFlow.Builder.aNewSequentialFlow;
import static java.util.Optional.of;
import static java.util.Optional.ofNullable;

public class EsmDefaultWorkflow extends PsmDefaultWorkflow {

    private final List<AbstractTransformationWork> esmWorks = Lists.newArrayList();

    public EsmDefaultWorkflow(DefaultWorkflowSetupParameters.DefaultWorkflowSetupParametersBuilder builder) {
        this(builder.build());
    }

    public EsmDefaultWorkflow(DefaultWorkflowSetupParameters params) {
        super(params);
    }

    @Override
    protected void configure() {
        if (!parameters.getIgnoreEsm2Psm()) {
            Esm2PsmWork esm2PsmWork = new Esm2PsmWork(configurationBuilder()
                    .transformationContext(transformationContext)
                    .transformationScriptRoot(parameters.getEsm2PsmModelTransformationScriptURI())
                    .build());
            esmWorks.add(esm2PsmWork);

            super.configure();
        }
    }

    @Override
    protected WorkFlow createWorkflow() {
        return aNewConditionalFlow()
                .named("Conditional when all ESM Transformations COMPLETED Run All PSM Transformations")
                .execute(aNewSequentialFlow()
                        .named("ESM Transformations")
                        .execute(esmWorks.toArray(new AbstractTransformationWork[esmWorks.size()]))
                        .build())
                .when(WorkReportPredicate.COMPLETED)
                .then(super.createWorkflow())
                .build();
    }

    @Override
    protected void verify() {
        TransformationContext.TransformationContextVerifier verifier = transformationContext.transformationContextVerifier;

        if (!parameters.getIgnoreEsm2Psm()) {
            verifier.isClassExists(PsmModel.class);
            verifier.isClassExists(Esm2PsmTransformationTrace.class);
        }

        if (!verifier.isAllExists()) {
            throw new IllegalStateException("One or more models are missing for the transformation context.");
        }

        super.verify();
    }

    @Override
    public WorkReport startDefaultWorkflow() {
        // Loading Psm model here if it is not presented.
        EsmModel esmModel = ofNullable(parameters.getEsmModel()).orElseGet(() ->
                sneakyThrows(() -> loadEsmModel(esmLoadArgumentsBuilder()
                        .inputStream(
                                of(parameters.getEsmModelSourceURI()).orElseThrow(() ->
                                        new IllegalArgumentException("An esmModel or esmModelSourceUri have to be defined"))
                                        .toURL().openStream())
                        .name(parameters.getModelName()))));
        transformationContext.put(esmModel);

        if (parameters.getIgnoreEsm2Psm()) {
            throw new IllegalArgumentException("All transformation paths are ignored");
        }

        configure();
        process();
        verify();

        return workReport;
    }
}
