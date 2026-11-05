package hu.blackbelt.judo.tatami.esm.validation.etl;

/*-
 * #%L
 * Judo :: Tatami :: Esm Validation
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
import hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator;
import hu.blackbelt.epsilon.runtime.execution.impl.StringBuilderLogger;
import hu.blackbelt.judo.tatami.esm.validation.EsmValidationEtlEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * EVL implementation of {@link EsmValidationEtlEngine}: the former {@code EsmValidationWork#executeEpsilon} body.
 * Found via META-INF/services or registered by an OSGi DS component. See change: split-etl-artifacts.
 */
public class EsmValidationEtlEngineImpl implements EsmValidationEtlEngine {

    @Override
    public void validate(EsmModel esmModel, Logger log) throws Exception {
        try (final StringBuilderLogger logger = new StringBuilderLogger(log != null ? log : LoggerFactory.getLogger(EsmValidationEtlEngineImpl.class))) {
            EsmEpsilonValidator.validateEsm(logger, esmModel, EsmEpsilonValidator.calculateEsmValidationScriptURI());
        }
    }
}
