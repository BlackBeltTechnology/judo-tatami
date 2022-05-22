package hu.blackbelt.judo.tatami.esm2psm;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.contexts.EtlExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import lombok.Builder;
import lombok.NonNull;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.epsilon.common.util.UriUtil;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EtlExecutionContext.etlExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.judo.tatami.core.TransformationTraceUtil.getTransformationTraceFromEtlExecutionContext;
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
        Log log = new BufferedSlf4jLogger(LoggerFactory.getLogger(Esm2Psm.class));

        @Builder.Default
        java.net.URI scriptUri = Esm2Psm.calculateEsm2PsmTransformationScriptURI();

        @Builder.Default
        Boolean createTrace = false;

        @Builder.Default
        Boolean parallel = true;
    }


    public static Esm2PsmTransformationTrace executeEsm2PsmTransformation(Esm2PsmParameter.Esm2PsmParameterBuilder builder) throws Exception {
        return executeEsm2PsmTransformation(builder.build());
    }

    public static Esm2PsmTransformationTrace executeEsm2PsmTransformation(Esm2PsmParameter parameter) throws Exception {

        try (final Log logger = parameter.log) {
            // Execution context
            ExecutionContext executionContext = executionContextBuilder()
                    .log(logger)
                    .modelContexts(ImmutableList.of(
                                    wrappedEmfModelContextBuilder()
                                            .log(logger)
                                            .name("ESM")
                                            .resource(parameter.esmModel.getResource())
                                            .build(),
                                    wrappedEmfModelContextBuilder()
                                            .log(logger)
                                            .name("JUDOPSM")
                                            .resource(parameter.psmModel.getResource())
                                            .build()
                            )
                    )
                    .injectContexts(ImmutableMap.of(
                            "esmUtils", new EsmUtils(),
                            "psmUtils", new PsmUtils(parameter.psmModel.getResourceSet())
                    ))
                    .build();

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
