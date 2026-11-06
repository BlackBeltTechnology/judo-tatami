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

import hu.blackbelt.judo.tatami.esm2psm.Esm2PsmTransformationTrace;
import hu.blackbelt.judo.tatami.esm2psm.Esm2PsmZeta;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.model.emf.EmfModelContext;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.contexts.EtlExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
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
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.tatami.util.etl.EtlTransformationTraceExtractor.getTransformationTraceFromEtlExecutionContext;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2PsmTransformationTrace.ESM_2_PSM_URI_POSTFIX;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2PsmTransformationTrace.resolveEsm2PsmTrace;

@Slf4j
public class Esm2Psm {

    public static final String SCRIPT_ROOT_TATAMI_ESM_2_PSM = "tatami/esm2psm/transformations/psm/";

    @Builder(builderMethodName = "esm2PsmParameter")
    public static class Esm2PsmParameter {

        @NonNull
        EsmModel esmModel;

        @NonNull
        PsmModel psmModel;

        @Builder.Default
        Integer stringMaxLength = 65536;

        Logger log;

        @Builder.Default
        java.net.URI scriptUri = Esm2Psm.calculateEsm2PsmTransformationScriptURI();

        @Builder.Default
        Boolean createTrace = false;

        @Builder.Default
        Boolean parallel = true;

        @Builder.Default
        boolean useCache = true;

        @Builder.Default
        boolean generateActors = true;

        @Builder.Default
        boolean generateOperations = true;

        @Builder.Default
        boolean generateBehaviours = true;

        @Builder.Default
        boolean generateTransferObjectTypes = true;

        @Builder.Default
        boolean generateDefaultTransferObjectTypes = true;

        @Builder.Default
        TransformationMode transformationMode = TransformationMode.ZETA;

    }


    public static Esm2PsmTransformationTrace executeEsm2PsmTransformation(Esm2PsmParameter.Esm2PsmParameterBuilder builder) throws Exception {
        return executeEsm2PsmTransformation(builder.build());
    }

    public static Esm2PsmTransformationTrace executeEsm2PsmTransformation(Esm2PsmParameter parameter) throws Exception {
        TransformationMode mode = parameter.transformationMode;

        switch (mode) {
            case ETL:
                return executeEtlTransformation(parameter);
            case ZETA:
                return executeZetaTransformation(parameter);
            case DUAL:
                return executeDualTransformation(parameter);
            default:
                throw new IllegalArgumentException("Unknown transformation mode: " + mode);
        }
    }

    private static Esm2PsmTransformationTrace executeZetaTransformation(Esm2PsmParameter parameter) throws Exception {
        return Esm2PsmZeta.executeEsm2PsmTransformation(
                Esm2PsmZeta.Esm2PsmZetaParameter.esm2PsmZetaParameter()
                        .esmModel(parameter.esmModel)
                        .psmModel(parameter.psmModel)
                        .stringMaxLength(parameter.stringMaxLength)
                        .createTrace(parameter.createTrace)
                        .parallel(parameter.parallel)
                        .useCache(parameter.useCache)
                        .generateActors(parameter.generateActors)
                        .generateOperations(parameter.generateOperations)
                        .generateBehaviours(parameter.generateBehaviours)
                        .generateTransferObjectTypes(parameter.generateTransferObjectTypes)
                        .generateDefaultTransferObjectTypes(parameter.generateDefaultTransferObjectTypes)
                        .log(parameter.log)
                        .build()
        );
    }

    private static Esm2PsmTransformationTrace executeDualTransformation(Esm2PsmParameter parameter) throws Exception {
        // Dual mode not yet fully implemented, fall back to Epsilon
        log.warn("Dual transformation mode not yet fully implemented, falling back to ETL");
        return executeEtlTransformation(parameter);
    }

    private static Esm2PsmTransformationTrace executeEtlTransformation(Esm2PsmParameter parameter) throws Exception {

        final AtomicBoolean loggerToBeClosed = new AtomicBoolean(false);
        Logger log = Objects.requireNonNullElseGet(parameter.log,
                                                 () -> {
                                                     loggerToBeClosed.set(true);
                                                     return new BufferedSlf4jLogger(Esm2Psm.log);
                                                 });

        try {
            WrappedEmfModelContext esmModelContext = wrappedEmfModelContextBuilder()
                    .log(log)
                    .name("ESM")
                    .resource(parameter.esmModel.getResource())
                    .useCache(parameter.useCache)
                    .parallel(parameter.parallel)
                    .validateModel(false)
                    .build();

            WrappedEmfModelContext psmModelContext = wrappedEmfModelContextBuilder()
                    .log(log)
                    .name("JUDOPSM")
                    .resource(parameter.psmModel.getResource())
                    .useCache(parameter.useCache)
                    .parallel(parameter.parallel)
                    .validateModel(false)
                    .build();


            // Execution context
            ExecutionContext executionContext = executionContextBuilder()
                    .log(log)
                    .modelContexts(ImmutableList.of(
                                    esmModelContext,
                                    psmModelContext
                            )
                    )
                    .injectContexts(ImmutableMap.<String, Object>builder()
                                    .put("stringMaxLength", parameter.stringMaxLength)
                                    .put("esmUtils", new EsmUtils())
                                    .put("psmUtils", new PsmUtils(parameter.psmModel.getResourceSet()))
                                    .put("generateActors", parameter.generateActors)
                                    .put("generateOperations", parameter.generateOperations)
                                    .put("generateBehaviours", parameter.generateBehaviours)
                                    .put("generateTransferObjectTypes", parameter.generateTransferObjectTypes)
                                    .put("generateDefaultTransferObjectTypes", parameter.generateDefaultTransferObjectTypes)
                                    .put("ecoreUtil", new EcoreUtil())
                            .build()
                    ).build();

            // run the model / metadata loading
            executionContext.load();

            EtlExecutionContext etlExecutionContext = etlExecutionContextBuilder()
                    .source(UriUtil.resolve("esmToPsm.etl", parameter.scriptUri))
                    .parallel(parameter.parallel)
                    .build();

            // Transformation script
            executionContext.executeProgram(etlExecutionContext);
            executionContext.commit();
            executionContext.close();

            Map<EObject, List<EObject>> traceMap = new ConcurrentHashMap<>();
            if (parameter.createTrace) {
                List<EObject> traceModel = getTransformationTraceFromEtlExecutionContext(ESM_2_PSM_URI_POSTFIX, etlExecutionContext);
                traceMap = resolveEsm2PsmTrace(traceModel, parameter.esmModel, parameter.psmModel);
            }

            return Esm2PsmTransformationTrace.esm2PsmTransformationTraceBuilder()
                    .esmModel(parameter.esmModel)
                    .psmModel(parameter.psmModel)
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
    public static URI calculateEsm2PsmTransformationScriptURI() {
        return calculateURI(SCRIPT_ROOT_TATAMI_ESM_2_PSM);
    }

    public static URI calculateURI(String path) throws URISyntaxException {
        URI psmRoot = Esm2Psm.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        if (psmRoot.toString().endsWith(".jar")) {
            psmRoot = new URI("jar:" + psmRoot.toString() + "!/" + path);
        } else if (psmRoot.toString().startsWith("jar:bundle:")) {
            psmRoot = new URI(psmRoot.toString().substring(4, psmRoot.toString().indexOf("!")) + path);
        } else {
            psmRoot = new URI(psmRoot.toString() + "/" + path);
        }
        return psmRoot;
    }

}
