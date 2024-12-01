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

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.contexts.EtlExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.asm.runtime.AsmUtils;
import hu.blackbelt.judo.meta.openapi.runtime.OpenapiModel;
import hu.blackbelt.judo.meta.openapi.runtime.OpenapiUtils;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.epsilon.common.util.UriUtil;
import org.eclipse.epsilon.emc.emf.EmfModel;

import java.io.Closeable;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EtlExecutionContext.etlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.ProgramParameter.programParameterBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.tatami.asm2openapi.Asm2OpenAPITransformationTrace.ASM_2_OPENAPI_URI_POSTFIX;
import static hu.blackbelt.judo.tatami.asm2openapi.Asm2OpenAPITransformationTrace.resolveAsm2OpenAPITrace;
import static hu.blackbelt.judo.tatami.core.TransformationTraceUtil.getTransformationTraceFromEtlExecutionContext;

@Slf4j
public class Asm2OpenAPI {

    public static final String SCRIPT_ROOT_TATAMI_ASM_2_OPENAPI = "tatami/asm2openapi/transformations/openapi/";

    @Builder(builderMethodName = "asm2OpenAPIParameter")
    public static final class Asm2OpenAPIParameter {

        @NonNull
        AsmModel asmModel;

        @NonNull
        OpenapiModel openAPIModel;

        Logger log;

        @Builder.Default
        java.net.URI scriptUri = calculateAsm2OpenapiTransformationScriptURI();

        @Builder.Default
        Boolean createTrace = false;

        @Builder.Default
        Boolean parallel = true;

        @Builder.Default
        boolean useCache = true;
    }

    public static Asm2OpenAPITransformationTrace executeAsm2OpenAPITransformation(Asm2OpenAPIParameter.Asm2OpenAPIParameterBuilder builder) throws Exception {
        return executeAsm2OpenAPITransformation(builder.build());
    }

    public static Asm2OpenAPITransformationTrace executeAsm2OpenAPITransformation(Asm2OpenAPIParameter parameter) throws Exception {
        final AtomicBoolean loggerToBeClosed = new AtomicBoolean(false);
        Logger log = Objects.requireNonNullElseGet(parameter.log,
                                                () -> {
                                                    loggerToBeClosed.set(true);
                                                    return new BufferedSlf4jLogger(Asm2OpenAPI.log);
                                                });

        try {
            WrappedEmfModelContext asmModelContext = wrappedEmfModelContextBuilder()
                    .log(log)
                    .name("ASM")
                    .useCache(parameter.useCache)
                    .parallel(parameter.parallel)
                    .validateModel(false)
                    .resource(parameter.asmModel.getResource())
                    .build();

            // Execution context
            ExecutionContext executionContext = executionContextBuilder()
                    .log(log)
                    .modelContexts(ImmutableList.of(
                                    asmModelContext,
                                    wrappedEmfModelContextBuilder()
                                            .log(log)
                                            .name("OPENAPI")
                                            .useCache(parameter.useCache)
                                            .parallel(parameter.parallel)
                                            .validateModel(false)
                                            .resource(parameter.openAPIModel.getResource())
                                            .build()
                            )
                    )
                    .injectContexts(ImmutableMap.of("asmUtils", new AsmUtils(parameter.asmModel.getResourceSet()),
                            "openapiUtils", new OpenapiUtils(parameter.openAPIModel.getResourceSet())))
                    .build();

            // run the model / metadata loading
            executionContext.load();

            EtlExecutionContext etlExecutionContext = etlExecutionContextBuilder()
                    .source(UriUtil.resolve("asmToOpenAPI.etl", parameter.scriptUri))
                    .parameters(ImmutableList.of(
                            programParameterBuilder().name("modelVersion").value(parameter.asmModel.getVersion()).build(),
                            programParameterBuilder().name("extendedMetadataURI")
                                    .value("http://blackbelt.hu/judo/meta/ExtendedMetadata").build()
                    ))
                    .parallel(parameter.parallel)
                    .build();

            // Transformation script
            executionContext.executeProgram(etlExecutionContext);

            executionContext.commit();
            executionContext.close();

            Map<EObject, List<EObject>> traceMap = new ConcurrentHashMap<>();

            if (parameter.createTrace) {
                List<EObject> traceModel = getTransformationTraceFromEtlExecutionContext(ASM_2_OPENAPI_URI_POSTFIX, etlExecutionContext);
                traceMap = resolveAsm2OpenAPITrace(traceModel, parameter.asmModel, parameter.openAPIModel);
            }

            return Asm2OpenAPITransformationTrace.asm2OpenAPITransformationTraceBuilder()
                    .asmModel(parameter.asmModel)
                    .openAPIModel(parameter.openAPIModel)
                    .trace(traceMap).build();
        } finally {
            if (loggerToBeClosed.get()) {
                try {
                    if (log instanceof Closeable) {
                        ((Closeable) log).close();
                    }
                } catch (Exception e) {
                    //noinspection ThrowFromFinallyBlock
                    throw new RuntimeException(e);
                }
            }
        }
    }

    @SneakyThrows(URISyntaxException.class)
    public static URI calculateAsm2OpenapiTransformationScriptURI() {
        URI psmRoot = Asm2OpenAPI.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        if (psmRoot.toString().endsWith(".jar")) {
            psmRoot = new URI("jar:" + psmRoot.toString() + "!/" + SCRIPT_ROOT_TATAMI_ASM_2_OPENAPI);
        } else if (psmRoot.toString().startsWith("jar:bundle:")) {
            psmRoot = new URI(psmRoot.toString().substring(4, psmRoot.toString().indexOf("!")) + SCRIPT_ROOT_TATAMI_ASM_2_OPENAPI);
        } else {
            psmRoot = new URI(psmRoot.toString() + "/" + SCRIPT_ROOT_TATAMI_ASM_2_OPENAPI);
        }
        return psmRoot;
    }

}
