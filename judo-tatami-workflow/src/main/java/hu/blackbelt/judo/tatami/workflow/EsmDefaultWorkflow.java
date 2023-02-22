package hu.blackbelt.judo.tatami.workflow;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EsmDefaultWorkflow extends AbstractTatamiPipelineWorkflow {

	public EsmDefaultWorkflow(DefaultWorkflowSetupParameters.DefaultWorkflowSetupParametersBuilder builder) {
		super(builder);
	}

	public EsmDefaultWorkflow(DefaultWorkflowSetupParameters params) {
		super(params);
	}

	@Override
	public void loadModels(WorkflowHelper workflowHelper, WorkflowMetrics metrics, TransformationContext transformationContext, DefaultWorkflowSetupParameters parameters) {
		workflowHelper.loadEsmModel(parameters.getModelName(), parameters.getEsmModel(), parameters.getEsmModelSourceURI(), null);
	}
}
