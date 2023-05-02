package hu.blackbelt.judo.tatami.asm2openapi;

/*-
 * #%L
 * Judo :: Tatami :: Asm2OpenApi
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
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.openapi.runtime.OpenapiModel;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.util.Optional;

import static hu.blackbelt.judo.tatami.asm2openapi.Asm2OpenAPI.executeAsm2OpenAPITransformation;
import static hu.blackbelt.judo.meta.openapi.runtime.OpenapiModel.buildOpenapiModel;

@Slf4j
public class Asm2OpenAPIWork extends AbstractTransformationWork {

    @Builder(builderMethodName = "asm2OpenAPIWork")
    public static final class Asm2OpenAPIWorkParameter {
        @Builder.Default
        Boolean createTrace = false;
        @Builder.Default
        Boolean parallel = true;

        @Builder.Default
        Boolean useCache = false;
    }

    final URI transformationScriptRoot;

    public Asm2OpenAPIWork(TransformationContext transformationContext, URI transformationScriptRoot) {
        super(transformationContext);
        this.transformationScriptRoot = transformationScriptRoot;
    }

    public Asm2OpenAPIWork(TransformationContext transformationContext) {
        this(transformationContext, Asm2OpenAPI.calculateAsm2OpenapiTransformationScriptURI());
    }

    @Override
    public void execute() throws Exception {
        Optional<AsmModel> asmModel = getTransformationContext().getByClass(AsmModel.class);
        asmModel.orElseThrow(() -> new IllegalArgumentException("ASM Model does not found in transformation context"));

        OpenapiModel openapiModel = getTransformationContext().getByClass(OpenapiModel.class)
                .orElseGet( () -> buildOpenapiModel()
                        .name(asmModel.get().getName())
                        .version(asmModel.get().getVersion()).build());
        getTransformationContext().put(openapiModel);

        Asm2OpenAPIWorkParameter workParameter = getTransformationContext().getByClass(Asm2OpenAPIWorkParameter.class)
                .orElseGet(() -> Asm2OpenAPIWork.Asm2OpenAPIWorkParameter.asm2OpenAPIWork().build());

        try (final Log logger = new StringBuilderLogger(log)) {

            Asm2OpenAPITransformationTrace asm2OpenapiTransformationTrace = executeAsm2OpenAPITransformation(
                    Asm2OpenAPI.Asm2OpenAPIParameter.asm2OpenAPIParameter()
                            .asmModel(asmModel.get())
                            .openAPIModel(openapiModel)
                            .log(getTransformationContext().getByClass(Log.class).orElseGet(() -> logger))
                            .scriptUri(transformationScriptRoot)
                            .createTrace(workParameter.createTrace)
                            .useCache(workParameter.useCache)
                            .parallel(workParameter.parallel));

            getTransformationContext().put(asm2OpenapiTransformationTrace);
        }
    }
}

