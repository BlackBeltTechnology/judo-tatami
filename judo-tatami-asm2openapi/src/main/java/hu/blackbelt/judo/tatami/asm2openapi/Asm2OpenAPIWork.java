package hu.blackbelt.judo.tatami.asm2openapi;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.openapi.API;
import hu.blackbelt.judo.meta.openapi.runtime.OpenapiModel;
import hu.blackbelt.judo.meta.openapi.runtime.exporter.OpenAPIExporter;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWorkConfiguration;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.notify.Notifier;
import org.eclipse.emf.ecore.resource.ResourceSet;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.net.URI;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.meta.openapi.runtime.OpenapiEpsilonValidator.calculateOpenapiValidationScriptURI;
import static hu.blackbelt.judo.meta.openapi.runtime.OpenapiEpsilonValidator.validateOpenapi;
import static hu.blackbelt.judo.meta.openapi.runtime.OpenapiModel.SaveArguments.openapiSaveArgumentsBuilder;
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

        if (configuration.isSaveOutputModel()) {
            final File outputFile = new File(configuration.getTargetDirectory(), openapiModel.getName() + "-openapi-" + openapiModel.getVersion() + ".model");
            final File traceFile = new File(configuration.getTargetDirectory(), openapiModel.getName() + "-asm2openapi-" + openapiModel.getVersion() + ".model");
            if (configuration.isDeleteOutputModelOnExit()) {
                outputFile.deleteOnExit();
                traceFile.deleteOnExit();
            }

            openapiModel.saveOpenapiModel(openapiSaveArgumentsBuilder()
                    .file(outputFile)
                    .build());

            getAllContents(openapiModel.getResourceSet(), API.class).forEach(api -> {
                final File swaggerFile = new File(configuration.getTargetDirectory(), openapiModel.getName() + "-" + (api.getInfo() != null ? api.getInfo().getTitle() : "") + "-" + openapiModel.getVersion() + ".yaml");
                if (configuration.isDeleteOutputModelOnExit()) {
                    swaggerFile.deleteOnExit();
                }
                try {
                    OpenAPIExporter.convertModelToStream(api, new FileOutputStream(swaggerFile), OpenAPIExporter.Format.YAML);
                } catch (FileNotFoundException e) {
                    log.error("Unable to save Swagger file", e);
                }
            });

            asm2OpenapiTransformationTrace.save(traceFile);
        }

        if (configuration.isValidate()) {
            validateOpenapi(getLog(), openapiModel, calculateOpenapiValidationScriptURI());
        }
    }

    private static <T> Stream<T> getAllContents(final ResourceSet resourceSet, final Class<T> clazz) {
        final Iterable<Notifier> asmContents = resourceSet::getAllContents;
        return StreamSupport.stream(asmContents.spliterator(), true)
                .filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }
}

