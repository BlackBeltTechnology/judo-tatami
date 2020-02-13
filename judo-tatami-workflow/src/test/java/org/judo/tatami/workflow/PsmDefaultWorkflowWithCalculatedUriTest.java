package org.judo.tatami.workflow;

import com.google.common.collect.ImmutableList;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkReport;
import hu.blackbelt.judo.tatami.core.workflow.work.WorkStatus;
import hu.blackbelt.judo.tatami.workflow.DefaultWorkflowSetupParameters;
import hu.blackbelt.judo.tatami.workflow.PsmDefaultWorkflow;
import hu.blackbelt.model.northwind.Demo;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;

public class PsmDefaultWorkflowWithCalculatedUriTest {
	
	PsmDefaultWorkflow defaultWorkflow;


    private WorkReport workReport;
    

	@Test
	void testDefaultWorkflowWithCalculatedUri() throws URISyntaxException {
		defaultWorkflow = new PsmDefaultWorkflow(
				DefaultWorkflowSetupParameters.addTransformerCalculatedUris(
						DefaultWorkflowSetupParameters.defaultWorkflowSetupParameters())
						.psmModel(new Demo().fullDemo())
						.modelName("northwind")
						.dialectList(ImmutableList.of("hsqldb", "oracle")));
		workReport = defaultWorkflow.startDefaultWorkflow();
		assertThat(workReport.getStatus(), equalTo(WorkStatus.COMPLETED));
	}
}