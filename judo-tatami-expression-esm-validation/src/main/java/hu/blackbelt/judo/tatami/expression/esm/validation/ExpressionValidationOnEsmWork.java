package hu.blackbelt.judo.tatami.expression.esm.validation;

/*-
 * #%L
 * Judo :: Tatami :: Expression Esm Validation
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.expression.runtime.ExpressionModel;
import hu.blackbelt.judo.tatami.core.etl.EtlEngineRegistry;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * expression-on-ESM validation work. ValidationMode ZETA (default) runs in this (Epsilon-free) artifact; EPSILON, DUAL and the
 * Zeta-to-Epsilon fallback delegate to the optional {@link ExpressionValidationOnEsmEtlEngine} add-on ({@code judo-tatami-expression-esm-validation-etl}).
 * See change: split-etl-artifacts.
 */
@Slf4j
public class ExpressionValidationOnEsmWork extends AbstractTransformationWork {

    @Getter
    @Builder(builderMethodName = "expressionValidationOnEsmWorkParameter")
    public static final class ExpressionValidationOnEsmWorkParameter {
        @Builder.Default
        ValidationMode validationMode = ValidationMode.ZETA;
    }

    final ExpressionValidationOnEsmWorkParameter workParameter;

    public ExpressionValidationOnEsmWork(TransformationContext transformationContext) {
        super(transformationContext);
        this.workParameter = null;
    }

    public ExpressionValidationOnEsmWork(TransformationContext transformationContext, ExpressionValidationOnEsmWorkParameter workParameter) {
        super(transformationContext);
        this.workParameter = workParameter;
    }

    @Override
    public void execute() throws Exception {

        Optional<ExpressionModel> expressionModel = getTransformationContext()
                .getByClass(ExpressionModel.class);

        expressionModel.orElseThrow(() -> new IllegalArgumentException("Expression Model does not found in transformation context"));

        Optional<EsmModel> esmModel = getTransformationContext()
                .getByClass(EsmModel.class);

        esmModel.orElseThrow(() -> new IllegalArgumentException("ESM Model does not found in transformation context"));

        ExpressionValidationOnEsmWorkParameter workParam = this.workParameter != null
                ? this.workParameter
                : getTransformationContext()
                        .getByClass(ExpressionValidationOnEsmWorkParameter.class)
                        .orElseGet(() -> ExpressionValidationOnEsmWorkParameter.expressionValidationOnEsmWorkParameter().build());

        ValidationMode mode = workParam.getValidationMode();

        switch (mode) {
            case EPSILON:
                executeEpsilon(esmModel.get(), expressionModel.get());
                break;
            case ZETA:
                executeZeta(esmModel.get(), expressionModel.get());
                break;
            case DUAL:
                executeDual(esmModel.get(), expressionModel.get());
                break;
            default:
                throw new IllegalArgumentException("Unknown validation mode: " + mode);
        }
    }

    private void executeEpsilon(EsmModel esmModel, ExpressionModel expressionModel) throws Exception {
        // EVL lives in the optional judo-tatami-expression-esm-validation-etl add-on (split-etl-artifacts)
        EtlEngineRegistry.require(ExpressionValidationOnEsmEtlEngine.class, ExpressionValidationOnEsmEtlEngine.ARTIFACT_COORDINATES).validate(esmModel, expressionModel, log);
    }

    private void executeZeta(EsmModel esmModel, ExpressionModel expressionModel) throws Exception {
        try {
            ExpressionValidationOnEsmZeta.validateExpressionOnEsm(
                    ExpressionValidationOnEsmZeta.ExpressionValidationOnEsmZetaParameter
                            .expressionValidationOnEsmZetaParameter()
                            .esmModel(esmModel)
                            .expressionModel(expressionModel)
                            .log(log)
                            .build()
            );
        } catch (UnsupportedOperationException e) {
            log.warn("Zeta validation not yet implemented, falling back to Epsilon: {}", e.getMessage());
            executeEpsilon(esmModel, expressionModel);
        }
    }

    private void executeDual(EsmModel esmModel, ExpressionModel expressionModel) throws Exception {
        // Execute Epsilon first
        log.info("Executing Epsilon Expression ESM validation");
        executeEpsilon(esmModel, expressionModel);

        // Try Zeta for comparison (when available)
        try {
            log.info("Executing Zeta Expression ESM validation for comparison");
            ExpressionValidationOnEsmZeta.validateExpressionOnEsm(
                    ExpressionValidationOnEsmZeta.ExpressionValidationOnEsmZetaParameter
                            .expressionValidationOnEsmZetaParameter()
                            .esmModel(esmModel)
                            .expressionModel(expressionModel)
                            .log(log)
                            .build()
            );
            // TODO: Add comparison logic when Zeta is implemented
        } catch (UnsupportedOperationException e) {
            log.warn("Zeta validation not yet implemented for dual mode comparison: {}", e.getMessage());
        } catch (Exception e) {
            log.warn("Zeta validation failed in dual mode: {}", e.getMessage());
        }
    }
}
