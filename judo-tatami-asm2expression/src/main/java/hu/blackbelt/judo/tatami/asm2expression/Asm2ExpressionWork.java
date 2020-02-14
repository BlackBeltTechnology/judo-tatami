package hu.blackbelt.judo.tatami.asm2expression;

import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.expression.runtime.ExpressionModel;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWorkConfiguration;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.Optional;

import static hu.blackbelt.judo.meta.expression.runtime.ExpressionModel.buildExpressionModel;

@Slf4j
public class Asm2ExpressionWork extends AbstractTransformationWork {

	public Asm2ExpressionWork(TransformationContext transformationContext) {
		this(AbstractTransformationWorkConfiguration.builder()
				.transformationContext(transformationContext)
				.build());
	}

	public Asm2ExpressionWork(AbstractTransformationWorkConfiguration configuration) {
		super(configuration);
	}

	@Override
	public void execute() throws Exception {

		Optional<AsmModel> asmModel = getTransformationContext().getByClass(AsmModel.class);
		asmModel.orElseThrow(() -> new IllegalArgumentException("ASM Model does not found in transformation context"));

		Optional<MeasureModel> measureModel = getTransformationContext().getByClass(MeasureModel.class);

		File temporaryDirectory = File.createTempFile(Asm2Expression.class.getName(), asmModel.get().getName());
		if (temporaryDirectory.exists()) {
			temporaryDirectory.delete();
		}
		temporaryDirectory.deleteOnExit();
		temporaryDirectory.mkdir();

		ExpressionModel
				expressionModel = getTransformationContext().getByClass(ExpressionModel.class)
				.orElseGet(() -> buildExpressionModel().name(asmModel.get().getName()).build());
		getTransformationContext().put(expressionModel);

		Asm2Expression.executeAsm2Expression(asmModel.get(), measureModel.orElse(null), expressionModel);
	}
}
