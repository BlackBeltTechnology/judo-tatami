package hu.blackbelt.judo.tatami.esm.validation;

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

import hu.blackbelt.judo.tatami.core.etl.EtlEngineMissingException;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Core artifact without judo-tatami-esm-validation-etl: EPSILON fails fast naming the artifact, ZETA runs. See change: split-etl-artifacts. */
class EsmValidationWorkEtlMissingTest {

    private TransformationContext context(ValidationMode mode) {
        TransformationContext context = new TransformationContext("test");
        hu.blackbelt.judo.meta.esm.runtime.EsmModel esmModel = hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel().build();
        esmModel.addContent(hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder().withName("test").build());
        context.put(esmModel);
        context.put(EsmValidationWork.EsmValidationWorkParameter.esmValidationWorkParameter().validationMode(mode).build());
        return context;
    }

    @Test
    void epsilonModeWithoutAddOnFailsNamingTheArtifact() {
        EtlEngineMissingException e = assertThrows(EtlEngineMissingException.class,
                () -> new EsmValidationWork(context(ValidationMode.EPSILON)).execute());
        assertEquals(EsmValidationEtlEngine.class, e.getEngineType());
        assertTrue(e.getMessage().contains("hu.blackbelt.judo.tatami:judo-tatami-esm-validation-etl"), e.getMessage());
    }

    @Test
    void zetaModeRunsWithoutAddOn() {
        assertDoesNotThrow(() -> new EsmValidationWork(context(ValidationMode.ZETA)).execute());
    }
}
