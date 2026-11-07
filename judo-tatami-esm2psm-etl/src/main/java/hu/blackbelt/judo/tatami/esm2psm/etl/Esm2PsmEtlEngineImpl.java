package hu.blackbelt.judo.tatami.esm2psm.etl;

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
import hu.blackbelt.judo.tatami.esm2psm.Esm2PsmEtlEngine;
import hu.blackbelt.judo.tatami.esm2psm.Esm2PsmTransformationTrace;
import hu.blackbelt.judo.tatami.esm2psm.Esm2PsmWork;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;

/**
 * ETL implementation of {@link Esm2PsmEtlEngine}: runs {@link Esm2Psm#executeEsm2PsmTransformation} in ETL mode.
 * Found via META-INF/services (plain Java) or registered by {@code Esm2PsmEtlEngineComponent} (OSGi, with the
 * bundle's script root). See change: split-etl-artifacts.
 */
public class Esm2PsmEtlEngineImpl implements Esm2PsmEtlEngine {

    private final URI scriptRoot;

    /** Scripts resolved next to this class (jar / target/classes). */
    public Esm2PsmEtlEngineImpl() {
        this(Esm2Psm.calculateEsm2PsmTransformationScriptURI());
    }

    public Esm2PsmEtlEngineImpl(URI scriptRoot) {
        this.scriptRoot = scriptRoot;
    }

    @Override
    public Esm2PsmTransformationTrace execute(EsmModel esmModel, PsmModel psmModel, Logger log,
                                              Esm2PsmWork.Esm2PsmWorkParameter p) throws Exception {
        return Esm2Psm.executeEsm2PsmTransformation(Esm2Psm.Esm2PsmParameter.esm2PsmParameter()
                .transformationMode(TransformationMode.ETL)
                .esmModel(esmModel)
                .psmModel(psmModel)
                .log(log != null ? log : LoggerFactory.getLogger(Esm2PsmEtlEngineImpl.class))
                .scriptUri(scriptRoot)
                .stringMaxLength(p.getStringMaxLength())
                .createTrace(p.getCreateTrace())
                .useCache(p.getUseCache())
                .parallel(p.getParallel())
                .generateActors(p.isGenerateActors())
                .generateOperations(p.isGenerateOperations())
                .generateBehaviours(p.isGenerateBehaviours())
                .generateTransferObjectTypes(p.isGenerateTransferObjectTypes())
                .generateDefaultTransferObjectTypes(p.isGenerateDefaultTransferObjectTypes()));
    }
}
