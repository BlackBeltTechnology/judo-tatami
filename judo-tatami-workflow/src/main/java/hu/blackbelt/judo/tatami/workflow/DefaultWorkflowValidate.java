package hu.blackbelt.judo.tatami.workflow;

import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.expression.runtime.ExpressionModel;
import hu.blackbelt.judo.meta.liquibase.runtime.LiquibaseModel;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.openapi.runtime.OpenapiModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.meta.rdbms.runtime.RdbmsModel;
import hu.blackbelt.judo.meta.script.runtime.ScriptModel;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

import static hu.blackbelt.judo.meta.asm.runtime.AsmEpsilonValidator.calculateAsmValidationScriptURI;
import static hu.blackbelt.judo.meta.asm.runtime.AsmEpsilonValidator.validateAsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.expression.adapters.asm.ExpressionEpsilonValidatorOnAsm.validateExpressionOnAsm;
import static hu.blackbelt.judo.meta.expression.runtime.ExpressionEpsilonValidator.calculateExpressionValidationScriptURI;
import static hu.blackbelt.judo.meta.liquibase.runtime.LiquibaseEpsilonValidator.calculateLiquibaseValidationScriptURI;
import static hu.blackbelt.judo.meta.liquibase.runtime.LiquibaseEpsilonValidator.validateLiquibase;
import static hu.blackbelt.judo.meta.measure.runtime.MeasureEpsilonValidator.calculateMeasureValidationScriptURI;
import static hu.blackbelt.judo.meta.measure.runtime.MeasureEpsilonValidator.validateMeasure;
import static hu.blackbelt.judo.meta.openapi.runtime.OpenapiEpsilonValidator.calculateOpenapiValidationScriptURI;
import static hu.blackbelt.judo.meta.openapi.runtime.OpenapiEpsilonValidator.validateOpenapi;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.calculatePsmValidationScriptURI;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.validatePsm;
import static hu.blackbelt.judo.meta.rdbms.runtime.RdbmsEpsilonValidator.calculateRdbmsValidationScriptURI;
import static hu.blackbelt.judo.meta.rdbms.runtime.RdbmsEpsilonValidator.validateRdbms;
import static hu.blackbelt.judo.tatami.core.ThrowingConsumer.throwingConsumerWrapper;

@Slf4j
public class DefaultWorkflowValidate {

    final static Slf4jLog LOG = new Slf4jLog(log);

    public static void validateModels(TransformationContext transformationContext, List<String> dialectList) {
        transformationContext.getByClass(EsmModel.class).ifPresent(throwingConsumerWrapper((m) ->
                validateEsm(LOG, m, calculateEsmValidationScriptURI())));

        transformationContext.getByClass(PsmModel.class).ifPresent(throwingConsumerWrapper((m) ->
                validatePsm(LOG, m, calculatePsmValidationScriptURI())));

        final Optional<AsmModel> asmModel = transformationContext.getByClass(AsmModel.class);
        asmModel.ifPresent(throwingConsumerWrapper((m) ->
                validateAsm(LOG, m, calculateAsmValidationScriptURI())));

        final Optional<MeasureModel> measureModel = transformationContext.getByClass(MeasureModel.class);
        measureModel.ifPresent(throwingConsumerWrapper((m) ->
                validateMeasure(LOG, m, calculateMeasureValidationScriptURI())));

        dialectList.forEach(dialect -> transformationContext.get(RdbmsModel.class, "rdbms:" + dialect).ifPresent(throwingConsumerWrapper((m) ->
                validateRdbms(LOG, m, calculateRdbmsValidationScriptURI()))));

        final Optional<ExpressionModel> expressionModel = transformationContext.getByClass(ExpressionModel.class);
        if (expressionModel.isPresent() && (!asmModel.isPresent() || !measureModel.isPresent())) {
            log.warn("Expression model validation skipped, ASM and measure models are required");
        } else {
            expressionModel.ifPresent(throwingConsumerWrapper((m) ->
                    validateExpressionOnAsm(LOG, asmModel.get(), measureModel.get(), m, calculateExpressionValidationScriptURI())));
        }

        final Optional<ScriptModel> scriptModel = transformationContext.getByClass(ScriptModel.class);
        if (scriptModel.isPresent() && (!asmModel.isPresent() || !measureModel.isPresent())) {
            log.warn("Script model validation skipped, ASM and measure models are required");
        } else {
            // FIXME
//            scriptModel.ifPresent(throwingConsumerWrapper((m) ->
//					validateScript(LOG, m, calculateExpressionValidationScriptURI())));
        }

        transformationContext.getByClass(OpenapiModel.class).ifPresent(throwingConsumerWrapper((m) ->
				validateOpenapi(LOG, m, calculateOpenapiValidationScriptURI())));

        dialectList.forEach(dialect -> transformationContext.get(LiquibaseModel.class, "liquibase:" + dialect).ifPresent(throwingConsumerWrapper((m) ->
				validateLiquibase(LOG, m, calculateLiquibaseValidationScriptURI()))));
    }

}
