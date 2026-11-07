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
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.validation.ExpressionZetaValidator;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;

/**
 * Zeta-based Expression ESM validation executor.
 * This class provides Java-based validation as an alternative to Epsilon EVL.
 */
@Slf4j
public class ExpressionValidationOnEsmZeta {

    @Builder(builderMethodName = "expressionValidationOnEsmZetaParameter")
    @Getter
    public static final class ExpressionValidationOnEsmZetaParameter {
        private EsmModel esmModel;
        private ExpressionModel expressionModel;
        private Logger log;
    }

    /**
     * Validates Expression model on ESM using Zeta framework.
     *
     * @param parameter the validation parameters
     * @throws Exception if validation fails
     */
    public static void validateExpressionOnEsm(ExpressionValidationOnEsmZetaParameter parameter) throws Exception {
        Logger logger = parameter.getLog() != null ? parameter.getLog() : log;
        
        logger.info("Starting Zeta Expression ESM validation");
        logger.info("  ESM Model: {}", parameter.getEsmModel().getName());
        logger.info("  Expression Model: {}", parameter.getExpressionModel().getName());
        
        // Java (Zeta) expression rules from judo-meta-expression, ESM adapter as in ExpressionValidationOnAsmZetaWork;
        // throws ExpressionValidationException on errors. Replaces the former UnsupportedOperation stub (which forced
        // the EVL fallback). See change: split-etl-artifacts.
        EsmModelAdapter modelAdapter = new EsmModelAdapter(
                parameter.getEsmModel().getResourceSet(),
                parameter.getEsmModel().getResourceSet());
        ExpressionZetaValidator.validateExpression(logger, parameter.getExpressionModel(), modelAdapter);
        logger.info("Zeta Expression ESM validation completed successfully");
    }
}
