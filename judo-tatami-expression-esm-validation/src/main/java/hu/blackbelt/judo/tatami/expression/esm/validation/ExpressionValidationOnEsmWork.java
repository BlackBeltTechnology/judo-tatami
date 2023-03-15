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

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.epsilon.runtime.execution.impl.StringBuilderLogger;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.expression.adapters.esm.ExpressionEpsilonValidatorOnEsm;
import hu.blackbelt.judo.meta.expression.runtime.ExpressionModel;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

import static hu.blackbelt.judo.meta.expression.runtime.ExpressionEpsilonValidator.calculateExpressionValidationScriptURI;

@Slf4j
public class ExpressionValidationOnEsmWork extends AbstractTransformationWork {

    public ExpressionValidationOnEsmWork(TransformationContext transformationContext) {
        super(transformationContext);
    }

    @Override
    public void execute() throws Exception {

        Optional<ExpressionModel> expressionModel = getTransformationContext()
                .getByClass(ExpressionModel.class);

        expressionModel.orElseThrow(() -> new IllegalArgumentException("Expression Model does not found in transformation context"));

        Optional<EsmModel> esmModel = getTransformationContext()
                .getByClass(EsmModel.class);

        esmModel.orElseThrow(() -> new IllegalArgumentException("ESM Model does not found in transformation context"));

        try (final Log logger = new StringBuilderLogger(log)) {
            ExpressionEpsilonValidatorOnEsm.validateExpressionOnEsm(logger,
                    esmModel.get(),
                    expressionModel.get(),
                    calculateExpressionValidationScriptURI());
        }
    }
}
