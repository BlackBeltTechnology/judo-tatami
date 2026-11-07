package hu.blackbelt.judo.tatami.esm2psm;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Psm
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
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.core.etl.EtlEngineMissingException;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import org.junit.jupiter.api.Test;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Core artifact without judo-tatami-esm2psm-etl: ETL fails fast naming the artifact, ZETA runs. See change: split-etl-artifacts. */
class Esm2PsmWorkEtlMissingTest {

    private TransformationContext context(TransformationMode mode) {
        TransformationContext context = new TransformationContext("test");
        EsmModel esmModel = EsmModel.buildEsmModel().build();
        esmModel.addContent(newModelBuilder().withName("test").build());
        context.put(esmModel);
        context.put(Esm2PsmWork.Esm2PsmWorkParameter.esm2PsmWorkParameter().transformationMode(mode).build());
        return context;
    }

    @Test
    void etlModeWithoutAddOnFailsNamingTheArtifact() {
        EtlEngineMissingException e = assertThrows(EtlEngineMissingException.class,
                () -> new Esm2PsmWork(context(TransformationMode.ETL)).execute());
        assertEquals(Esm2PsmEtlEngine.class, e.getEngineType());
        assertTrue(e.getMessage().contains("hu.blackbelt.judo.tatami:judo-tatami-esm2psm-etl"), e.getMessage());
    }

    @Test
    void zetaModeRunsWithoutAddOn() {
        TransformationContext context = context(TransformationMode.ZETA);
        assertDoesNotThrow(() -> new Esm2PsmWork(context).execute());
        assertTrue(context.getByClass(PsmModel.class).isPresent());
    }
}
