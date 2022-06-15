package hu.blackbelt.judo.tatami.asm2expression.osgi;

import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.expression.runtime.ExpressionModel;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.tatami.asm2expression.Asm2Expression;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.osgi.service.component.annotations.Component;

@Component(immediate = true, service = Asm2ExpressionTranformationSerivce.class)
@Slf4j
public class Asm2ExpressionTranformationSerivce {

    public ExpressionModel install(AsmModel asmModel, MeasureModel measureModel) {
        ExpressionModel expressionModel = ExpressionModel.buildExpressionModel()
                .name(asmModel.getName())
                .version(asmModel.getVersion())
                .uri(URI.createURI("expression:" + asmModel.getName() + ".model"))
                .checksum(asmModel.getChecksum())
                .tags(asmModel.getTags())
                .build();

        Asm2Expression.executeAsm2Expression(Asm2Expression.Asm2ExpressionParameter.asm2ExpressionParameter()
                .asmModel(asmModel)
                .measureModel(measureModel)
                .expressionModel(expressionModel));
        return expressionModel;
    }
}
