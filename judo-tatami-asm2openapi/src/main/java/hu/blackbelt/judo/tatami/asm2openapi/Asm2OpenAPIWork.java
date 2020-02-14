package hu.blackbelt.judo.tatami.asm2openapi;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.openapi.runtime.OpenapiModel;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWorkConfiguration;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.util.Optional;

import static hu.blackbelt.judo.meta.openapi.runtime.OpenapiModel.buildOpenapiModel;
import static hu.blackbelt.judo.tatami.asm2openapi.Asm2OpenAPI.executeAsm2OpenAPITransformation;

@Slf4j
public class Asm2OpenAPIWork extends AbstractTransformationWork {

    public static final String ASM_VALIDATION_SCRIPT_URI = "AsmValidationScriptUri";

    public Asm2OpenAPIWork(TransformationContext transformationContext, URI transformationScriptRoot) {
        this(AbstractTransformationWorkConfiguration.builder()
                .transformationContext(transformationContext)
                .transformationScriptRoot(transformationScriptRoot)
                .build());
    }

    public Asm2OpenAPIWork(AbstractTransformationWorkConfiguration configuration) {
        super(configuration);
    }

    @Override
    public void execute() throws Exception {
        Optional<AsmModel> asmModel = getTransformationContext().getByClass(AsmModel.class);
        asmModel.orElseThrow(() -> new IllegalArgumentException("ASM Model does not found in transformation context"));
        
        OpenapiModel openapiModel = getTransformationContext().getByClass(OpenapiModel.class)
        		.orElseGet( () -> buildOpenapiModel().name(asmModel.get().getName()).build());
        getTransformationContext().put(openapiModel);

        Asm2OpenAPITransformationTrace asm2OpenapiTransformationTrace = executeAsm2OpenAPITransformation(
                asmModel.get(),
                openapiModel,
                getTransformationContext().getByClass(Log.class).orElseGet(() -> new Slf4jLog(log)),
                configuration.getTransformationScriptRoot());

        getTransformationContext().put(asm2OpenapiTransformationTrace);
    }
}

