package hu.blackbelt.judo.tatami.asm2jaxrsapi;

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
import static hu.blackbelt.judo.tatami.asm2jaxrsapi.Asm2JAXRSAPI.executeAsm2JAXRSAPIGeneration;

@Slf4j
public class Asm2JAXRSAPIWork extends AbstractTransformationWork {
	
	public static final String JAXRSAPI_OUTPUT = "asm2JAXRSAPI:output";

	public Asm2JAXRSAPIWork(TransformationContext transformationContext, URI transformationScriptRoot) {
		this(AbstractTransformationWorkConfiguration.builder()
				.transformationContext(transformationContext)
				.transformationScriptRoot(transformationScriptRoot)
				.build());
	}

	public Asm2JAXRSAPIWork(AbstractTransformationWorkConfiguration configuration) {
		super(configuration);
	}

	@Override
	public void execute() throws Exception {

		Optional<AsmModel> asmModel = getTransformationContext().getByClass(AsmModel.class);
		asmModel.orElseThrow(() -> new IllegalArgumentException("ASM Model does not found in transformation context"));

		File temporaryDirectory = File.createTempFile(Asm2JAXRSAPI.class.getName(), asmModel.get().getName());
		if (temporaryDirectory.exists()) {
			temporaryDirectory.delete();
		}
		temporaryDirectory.deleteOnExit();
		temporaryDirectory.mkdir();

		InputStream asm2JAXRSBundle = executeAsm2JAXRSAPIGeneration(asmModel.get(),
				getTransformationContext().getByClass(Log.class).orElseGet(() -> new Slf4jLog(log)),
				configuration.getTransformationScriptRoot(),
				temporaryDirectory);
		
		checkState(asm2JAXRSBundle != null, "No InputStream created");

		if (configuration.isSaveOutputModel()) {
			byte[] bytes = ByteStreams.toByteArray(asm2JAXRSBundle);

			final File outputFile = new File(configuration.getTargetDirectory(), asmModel.get().getName() + "-jaxrs-" + asmModel.get().getVersion() + ".jar");
			if (configuration.isDeleteOutputModelOnExit()) {
				outputFile.deleteOnExit();
			}
			new FileOutputStream(outputFile).write(bytes);

			getTransformationContext().put(JAXRSAPI_OUTPUT, new ByteArrayInputStream(bytes));
		} else {
			getTransformationContext().put(JAXRSAPI_OUTPUT, asm2JAXRSBundle);
		}
	}

}
