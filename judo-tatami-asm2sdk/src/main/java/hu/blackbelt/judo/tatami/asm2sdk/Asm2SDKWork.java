package hu.blackbelt.judo.tatami.asm2sdk;

import com.google.common.io.ByteStreams;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWorkConfiguration;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.util.Optional;

import static com.google.common.base.Preconditions.checkState;
import static hu.blackbelt.judo.tatami.asm2sdk.Asm2SDK.executeAsm2SDKGeneration;

@Slf4j
public class Asm2SDKWork extends AbstractTransformationWork {

	public static final String SDK_OUTPUT = "asm2SDK:output";

	public Asm2SDKWork(TransformationContext transformationContext, URI transformationScriptRoot) {
		this(AbstractTransformationWorkConfiguration.builder()
				.transformationContext(transformationContext)
				.transformationScriptRoot(transformationScriptRoot)
				.build());
	}

	public Asm2SDKWork(AbstractTransformationWorkConfiguration configuration) {
		super(configuration);
	}

	@Override
	public void execute() throws Exception {

		Optional<AsmModel> asmModel = getTransformationContext().getByClass(AsmModel.class);
		asmModel.orElseThrow(() -> new IllegalArgumentException("ASM Model does not found in transformation context"));

		File temporaryDirectory = File.createTempFile(Asm2SDK.class.getName(), asmModel.get().getName());
		if (temporaryDirectory.exists()) {
			temporaryDirectory.delete();
		}
		temporaryDirectory.deleteOnExit();
		temporaryDirectory.mkdir();

		InputStream asm2SDKBundle = executeAsm2SDKGeneration(asmModel.get(),
				getTransformationContext().getByClass(Log.class).orElseGet(() -> new Slf4jLog(log)),
				configuration.getTransformationScriptRoot(),
				temporaryDirectory);

		checkState(asm2SDKBundle != null, "No InputStream created");

		getTransformationContext().put(SDK_OUTPUT, asm2SDKBundle);

		if (configuration.isSaveOutputModel()) {
			byte[] bytes = ByteStreams.toByteArray(asm2SDKBundle);

			final File outputFile = new File(configuration.getTargetDirectory(), asmModel.get().getName() + "-sdk-" + asmModel.get().getVersion() + ".jar");
			if (configuration.isDeleteOutputModelOnExit()) {
				outputFile.deleteOnExit();
			}
			new FileOutputStream(outputFile).write(bytes);

			getTransformationContext().put(SDK_OUTPUT, new ByteArrayInputStream(bytes));
		} else {
			getTransformationContext().put(SDK_OUTPUT, asm2SDKBundle);
		}
	}
}
