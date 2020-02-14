package hu.blackbelt.judo.tatami.asm2script;

import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWorkConfiguration;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.Optional;

import static hu.blackbelt.judo.meta.script.runtime.ScriptModel.SaveArguments.scriptSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.script.runtime.ScriptModel.buildScriptModel;
import static hu.blackbelt.judo.tatami.asm2script.Asm2Script.executeAsm2Script;

@Slf4j
public class Asm2ScriptWork extends AbstractTransformationWork {

	public Asm2ScriptWork(TransformationContext transformationContext) {
		this(AbstractTransformationWorkConfiguration.builder()
				.transformationContext(transformationContext)
				.build());
	}

	public Asm2ScriptWork(AbstractTransformationWorkConfiguration configuration) {
		super(configuration);
	}

	@Override
	public void execute() throws Exception {

		Optional<AsmModel> asmModel = getTransformationContext().getByClass(AsmModel.class);
		asmModel.orElseThrow(() -> new IllegalArgumentException("ASM Model does not found in transformation context"));

		Optional<MeasureModel> measureModel = getTransformationContext().getByClass(MeasureModel.class);

		File temporaryDirectory = File.createTempFile(Asm2Script.class.getName(), asmModel.get().getName());
		if (temporaryDirectory.exists()) {
			temporaryDirectory.delete();
		}
		temporaryDirectory.deleteOnExit();
		temporaryDirectory.mkdir();

		ScriptModel
				scriptModel = getTransformationContext().getByClass(ScriptModel.class)
				.orElseGet(() -> buildScriptModel().name(asmModel.get().getName()).build());
		getTransformationContext().put(scriptModel);

		executeAsm2Script(asmModel.get(), measureModel.orElse(null), scriptModel);

		if (configuration.isSaveOutputModel()) {
			final File outputFile = new File(configuration.getTargetDirectory(), scriptModel.getName() + "-script-" + scriptModel.getVersion() + ".model");
			if (configuration.isDeleteOutputModelOnExit()) {
				outputFile.deleteOnExit();
			}

			scriptModel.saveScriptModel(scriptSaveArgumentsBuilder()
					.file(outputFile)
					.build());
		}

		if (configuration.isValidate()) {
			// TODO - not implemented yet
			//validateScript(getLog(), scriptModel, calculateExpressionValidationScriptURI());
		}
	}
}
