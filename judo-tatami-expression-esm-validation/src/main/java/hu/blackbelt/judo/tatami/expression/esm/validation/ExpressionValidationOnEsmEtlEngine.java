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
import org.slf4j.Logger;

/**
 * EVL (Epsilon) expression-on-ESM validation engine, contributed by the optional {@code judo-tatami-expression-esm-validation-etl} add-on.
 * ExpressionValidationOnEsmWork looks it up via {@link hu.blackbelt.judo.tatami.core.etl.EtlEngineRegistry} for ValidationMode EPSILON,
 * and DUAL only (ZETA never falls back to EVL). See change: split-etl-artifacts.
 */
public interface ExpressionValidationOnEsmEtlEngine {

    /** Maven coordinates of the add-on implementing this engine (named in EtlEngineMissingException). */
    String ARTIFACT_COORDINATES = "hu.blackbelt.judo.tatami:judo-tatami-expression-esm-validation-etl";

    /** Runs the EVL validation; throws when the model is invalid. {@code log} may be {@code null}. */
    void validate(EsmModel esmModel, ExpressionModel expressionModel, Logger log) throws Exception;
}
