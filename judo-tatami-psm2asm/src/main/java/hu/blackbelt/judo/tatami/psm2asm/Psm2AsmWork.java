package hu.blackbelt.judo.tatami.psm2asm;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.ThrowingConsumer;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWorkConfiguration;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.net.URI;
import java.util.Optional;

import static hu.blackbelt.judo.meta.asm.runtime.AsmEpsilonValidator.calculateAsmValidationScriptURI;
import static hu.blackbelt.judo.meta.asm.runtime.AsmEpsilonValidator.validateAsm;
import static hu.blackbelt.judo.meta.asm.runtime.AsmModel.SaveArguments.asmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.asm.runtime.AsmModel.buildAsmModel;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.validatePsm;
import static hu.blackbelt.judo.tatami.psm2asm.Psm2Asm.executePsm2AsmTransformation;

@Slf4j
public class Psm2AsmWork extends AbstractTransformationWork {

	public static final String PSM_VALIDATON_SCRIPT_URI = "psmValidationScriptUri";

	public Psm2AsmWork(TransformationContext transformationContext, URI transformationScriptRoot) {
		this(AbstractTransformationWorkConfiguration.builder()
				.transformationContext(transformationContext)
				.transformationScriptRoot(transformationScriptRoot)
				.build());
	}

	public Psm2AsmWork(AbstractTransformationWorkConfiguration configuration) {
		super(configuration);
	}

	@Override
	public void execute() throws Exception {

		Optional<PsmModel> psmModel = getTransformationContext().getByClass(PsmModel.class);
		psmModel.orElseThrow(() -> new IllegalArgumentException("PSM Model does not found in transformation context"));
		getTransformationContext().get(URI.class, PSM_VALIDATON_SCRIPT_URI)
				.ifPresent(ThrowingConsumer.throwingConsumerWrapper(validationScriptUri -> validatePsm(
						getTransformationContext().getByClass(Log.class).orElseGet(() -> new Slf4jLog(log)),
						psmModel.get(),
						validationScriptUri)));

		AsmModel asmModel = getTransformationContext().getByClass(AsmModel.class)
				.orElseGet(() -> buildAsmModel().name(psmModel.get().getName()).build());
		getTransformationContext().put(asmModel);

		Psm2AsmTransformationTrace psm2AsmTransformationTrace = executePsm2AsmTransformation(psmModel.get(),
				asmModel,
				getTransformationContext().getByClass(Log.class).orElseGet(() -> new Slf4jLog(log)),
				configuration.getTransformationScriptRoot());

		getTransformationContext().put(psm2AsmTransformationTrace);

		if (configuration.isSaveOutputModel()) {
			final File outputFile = new File(configuration.getTargetDirectory(), asmModel.getName() + "-asm-" + asmModel.getVersion() + ".model");
			final File traceFile = new File(configuration.getTargetDirectory(), asmModel.getName() + "-psm2asm-" + asmModel.getVersion() + ".model");
			if (configuration.isDeleteOutputModelOnExit()) {
				outputFile.deleteOnExit();
				traceFile.deleteOnExit();
			}

			asmModel.saveAsmModel(asmSaveArgumentsBuilder()
					.file(outputFile)
					.build());

			psm2AsmTransformationTrace.save(traceFile);
		}

		if (configuration.isValidate()) {
			validateAsm(getLog(), asmModel, calculateAsmValidationScriptURI());
		}
	}
}
