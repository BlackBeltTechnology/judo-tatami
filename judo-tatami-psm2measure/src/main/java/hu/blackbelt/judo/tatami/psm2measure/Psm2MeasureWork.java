package hu.blackbelt.judo.tatami.psm2measure;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.ThrowingConsumer;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWorkConfiguration;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.net.URI;
import java.util.Optional;

import static hu.blackbelt.judo.meta.measure.runtime.MeasureEpsilonValidator.calculateMeasureValidationScriptURI;
import static hu.blackbelt.judo.meta.measure.runtime.MeasureEpsilonValidator.validateMeasure;
import static hu.blackbelt.judo.meta.measure.runtime.MeasureModel.SaveArguments.measureSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.measure.runtime.MeasureModel.buildMeasureModel;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.validatePsm;
import static hu.blackbelt.judo.tatami.psm2measure.Psm2Measure.executePsm2MeasureTransformation;

@Slf4j
public class Psm2MeasureWork extends AbstractTransformationWork {

	public static final String PSM_VALIDATION_SCRIPT_URI = "psmValidationScriptUri";
	
	public Psm2MeasureWork(TransformationContext transformationContext, URI transformationScriptRoot) {
		this(AbstractTransformationWorkConfiguration.builder()
				.transformationContext(transformationContext)
				.transformationScriptRoot(transformationScriptRoot)
				.build());
	}

	public Psm2MeasureWork(AbstractTransformationWorkConfiguration configuration) {
		super(configuration);
	}

	@Override
	public void execute() throws Exception {

		Optional<PsmModel> psmModel = getTransformationContext().getByClass(PsmModel.class);
		psmModel.orElseThrow(() -> new IllegalArgumentException("PSM Model does not found in transformation context"));

		getTransformationContext().get(URI.class, PSM_VALIDATION_SCRIPT_URI)
				.ifPresent(ThrowingConsumer.throwingConsumerWrapper(validationScriptUri -> validatePsm(
						getTransformationContext().getByClass(Log.class).orElseGet(() -> new Slf4jLog(log)),
						psmModel.get(),
						validationScriptUri)));

		MeasureModel measureModel = getTransformationContext().getByClass(MeasureModel.class)
				.orElseGet(() -> buildMeasureModel().name(psmModel.get().getName()).build());
		getTransformationContext().put(measureModel);

		Psm2MeasureTransformationTrace psm2measureTransformationTrace = executePsm2MeasureTransformation(
				psmModel.get(),
				measureModel,
				getTransformationContext().getByClass(Log.class).orElseGet(() -> new Slf4jLog(log)),
				configuration.getTransformationScriptRoot());

		getTransformationContext().put(psm2measureTransformationTrace);

		if (configuration.isSaveOutputModel()) {
			final File outputFile = new File(configuration.getTargetDirectory(), measureModel.getName() + "-measure-" + measureModel.getVersion() + ".model");
			final File traceFile = new File(configuration.getTargetDirectory(), measureModel.getName() + "-psm2meausre-" + measureModel.getVersion() + ".model");
			if (configuration.isDeleteOutputModelOnExit()) {
				outputFile.deleteOnExit();
				traceFile.deleteOnExit();
			}

			measureModel.saveMeasureModel(measureSaveArgumentsBuilder()
					.file(outputFile)
					.build());

			psm2measureTransformationTrace.save(traceFile);
		}

		if (configuration.isValidate()) {
			validateMeasure(getLog(), measureModel, calculateMeasureValidationScriptURI());
		}
	}
}