package hu.blackbelt.judo.tatami.script2operation;

import com.google.common.io.ByteStreams;
import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWorkConfiguration;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Optional;

import static com.google.common.base.Preconditions.checkState;
import static hu.blackbelt.judo.tatami.script2operation.Script2Operation.executeScript2OperationGeneration;

@Slf4j
public class Script2OperationWork extends AbstractTransformationWork {

	public static final String OPERATION_OUTPUT = "script2Operation:output";


	public Script2OperationWork(TransformationContext transformationContext) {
		this(AbstractTransformationWorkConfiguration.builder()
				.transformationContext(transformationContext)
				.build());
	}

	public Script2OperationWork(AbstractTransformationWorkConfiguration configuration) {
		super(configuration);
	}

	@Override
	public void execute() throws Exception {

		Optional<ScriptModel> scriptModel = getTransformationContext().getByClass(ScriptModel.class);
		scriptModel.orElseThrow(() -> new IllegalArgumentException("Script Model does not found in transformation context"));

		InputStream script2OperationBundle = executeScript2OperationGeneration(scriptModel.get());

		checkState(script2OperationBundle != null, "No InputStream created");

		getTransformationContext().put(OPERATION_OUTPUT, script2OperationBundle);

		if (configuration.isSaveOutputModel()) {
			byte[] bytes = ByteStreams.toByteArray(script2OperationBundle);

			final File outputFile = new File(configuration.getTargetDirectory(), scriptModel.get().getName() + "-operation-" + scriptModel.get().getVersion() + ".jar");
			if (configuration.isDeleteOutputModelOnExit()) {
				outputFile.deleteOnExit();
			}
			new FileOutputStream(outputFile).write(bytes);

			getTransformationContext().put(OPERATION_OUTPUT, new ByteArrayInputStream(bytes));
		} else {
			getTransformationContext().put(OPERATION_OUTPUT, script2OperationBundle);
		}
	}
}
