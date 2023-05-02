package hu.blackbelt.judo.tatami.asm2jaxrsapi;

/*-
 * #%L
 * Judo :: Tatami :: Asm2JAXRSApi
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

import static com.google.common.base.Preconditions.checkState;
import static hu.blackbelt.judo.tatami.asm2jaxrsapi.Asm2JAXRSAPI.executeAsm2JAXRSAPIGeneration;

import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.util.Optional;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.epsilon.runtime.execution.impl.StringBuilderLogger;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Asm2JAXRSAPIWork extends AbstractTransformationWork {

    private static final String JAXRSAPI_OUTPUT = "asm2JAXRSAPI:output";

    final URI transformationScriptRoot;

    public Asm2JAXRSAPIWork(TransformationContext transformationContext, URI transformationScriptRoot) {
        super(transformationContext);
        this.transformationScriptRoot = transformationScriptRoot;
    }

    public Asm2JAXRSAPIWork(TransformationContext transformationContext) {
        this(transformationContext, Asm2JAXRSAPI.calculateAsm2JaxrsapiTemplateScriptURI());
    }

    public static void putJaxrsStream(TransformationContext transformationContext, InputStream inputStream) {
        transformationContext.put(JAXRSAPI_OUTPUT, inputStream);
    }

    public static Optional<InputStream> getJaxrsStream(TransformationContext transformationContext) {
        return transformationContext.get(InputStream.class, JAXRSAPI_OUTPUT);
    }

    public static boolean verifyJaxrsStream(TransformationContext transformationContext) {
        return transformationContext.transformationContextVerifier.verifyKeyPresent(InputStream.class, JAXRSAPI_OUTPUT);
    }

    @Override
    public void execute() throws Exception {

        Optional<AsmModel> asmModel = getTransformationContext().getByClass(AsmModel.class);
        asmModel.orElseThrow(() -> new IllegalArgumentException("ASM Model does not found in transformation context"));

        File temporaryDirectory = File.createTempFile(Asm2JAXRSAPI.class.getName(), asmModel.get().getName());
        if (temporaryDirectory.exists()) {
            temporaryDirectory.delete();
        }
        temporaryDirectory.deleteOnExit();
        temporaryDirectory.mkdir();

        try (final Log logger = new StringBuilderLogger(log)) {
            InputStream asm2JAXRSBundle = executeAsm2JAXRSAPIGeneration(Asm2JAXRSAPI.Asm2JAXRSAPIParameters.asm2JAXRSAPIParameter()
                    .asmModel(asmModel.get())
                    .useCache(true)
                    .log(getTransformationContext().getByClass(Log.class).orElseGet(() -> new BufferedSlf4jLogger(log)))
                    .scriptDir(transformationScriptRoot).sourceCodeOutputDir(temporaryDirectory)
                    .metricsCollector(metricsCollector));

            checkState(asm2JAXRSBundle != null, "No InputStream created");

            getTransformationContext().put(JAXRSAPI_OUTPUT, asm2JAXRSBundle);
        }

    }

}
