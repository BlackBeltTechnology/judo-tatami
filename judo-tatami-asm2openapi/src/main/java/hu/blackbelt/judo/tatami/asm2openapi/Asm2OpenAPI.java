package hu.blackbelt.judo.tatami.asm2openapi;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.contexts.EtlExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.asm.runtime.AsmUtils;
import hu.blackbelt.judo.meta.openapi.runtime.OpenapiModel;
import hu.blackbelt.judo.meta.openapi.runtime.OpenapiUtils;
import lombok.Builder;
import lombok.NonNull;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.epsilon.common.util.UriUtil;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EtlExecutionContext.etlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.ProgramParameter.programParameterBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.tatami.asm2openapi.Asm2OpenAPITransformationTrace.ASM_2_OPENAPI_URI_POSTFIX;
import static hu.blackbelt.judo.tatami.asm2openapi.Asm2OpenAPITransformationTrace.resolveAsm2OpenAPITrace;
import static hu.blackbelt.judo.tatami.core.TransformationTraceUtil.*;

@Slf4j
public class Asm2OpenAPI {

    public static final String SCRIPT_ROOT_TATAMI_ASM_2_OPENAPI = "tatami/asm2openapi/transformations/openapi/";

    @Builder(builderMethodName = "asm2OpenAPIParameter")
    public static final class Asm2OpenAPIParameter {

        @NonNull
        AsmModel asmModel;

        @NonNull
        OpenapiModel openAPIModel;

        @Builder.Default
        Log log = new BufferedSlf4jLogger(Asm2OpenAPI.log);

        @Builder.Default
        java.net.URI scriptUri = calculateAsm2OpenapiTransformationScriptURI();

        @Builder.Default
        Boolean createTrace = false;

        @Builder.Default
        Boolean parallel = true;
    }

    public static Asm2OpenAPITransformationTrace executeAsm2OpenAPITransformation(Asm2OpenAPIParameter.Asm2OpenAPIParameterBuilder builder) throws Exception {
        return executeAsm2OpenAPITransformation(builder.build());
    }

    public static Asm2OpenAPITransformationTrace executeAsm2OpenAPITransformation(Asm2OpenAPIParameter parameter) throws Exception {
        try (final Log logger = parameter.log) {
            // Execution context
            ExecutionContext executionContext = executionContextBuilder()
                    .log(logger)
                    .modelContexts(ImmutableList.of(
                                    wrappedEmfModelContextBuilder()
                                            .log(parameter.log)
                                            .name("ASM")
                                            .resource(parameter.asmModel.getResource())
                                            .build(),
                                    wrappedEmfModelContextBuilder()
                                            .log(parameter.log)
                                            .name("OPENAPI")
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
