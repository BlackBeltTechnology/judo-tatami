package hu.blackbelt.judo.tatami.asm2rdbms;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.rdbms.runtime.RdbmsEpsilonValidator;
import hu.blackbelt.judo.meta.rdbms.runtime.RdbmsModel;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWorkConfiguration;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.net.URI;
import java.util.Optional;

import static hu.blackbelt.judo.meta.rdbms.runtime.RdbmsEpsilonValidator.calculateRdbmsValidationScriptURI;
import static hu.blackbelt.judo.meta.rdbms.runtime.RdbmsModel.SaveArguments.rdbmsSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.rdbms.runtime.RdbmsModel.buildRdbmsModel;
import static hu.blackbelt.judo.meta.rdbmsDataTypes.support.RdbmsDataTypesModelResourceSupport.registerRdbmsDataTypesMetamodel;
import static hu.blackbelt.judo.meta.rdbmsNameMapping.support.RdbmsNameMappingModelResourceSupport.registerRdbmsNameMappingMetamodel;
import static hu.blackbelt.judo.meta.rdbmsRules.support.RdbmsTableMappingRulesModelResourceSupport.registerRdbmsTableMappingRulesMetamodel;
import static hu.blackbelt.judo.tatami.asm2rdbms.Asm2Rdbms.executeAsm2RdbmsTransformation;

@Slf4j
public class Asm2RdbmsWork extends AbstractTransformationWork {

    public static final String ASM_VALIDATION_SCRIPT_URI = "asmValidationScriptUri";

    final URI modelRoot;

    private String dialect;

    public Asm2RdbmsWork(TransformationContext transformationContext, URI transformationScriptRoot, URI excelModelRoot, String dialect) {
        this(AbstractTransformationWorkConfiguration.builder()
                .transformationContext(transformationContext)
                .transformationScriptRoot(transformationScriptRoot)
                .build(), excelModelRoot, dialect);
    }

    public Asm2RdbmsWork(AbstractTransformationWorkConfiguration configuration, URI excelModelRoot, String dialect) {
        super(configuration);
        this.modelRoot = excelModelRoot;
        this.dialect = dialect;
    }

    @Override
    public void execute() throws Exception {
        Optional<AsmModel> asmModel = getTransformationContext().getByClass(AsmModel.class);
        asmModel.orElseThrow(() -> new IllegalArgumentException("ASM Model does not found in transformation context"));

        RdbmsModel rdbmsModel = getTransformationContext().getByClass(RdbmsModel.class)
                .orElseGet(() -> buildRdbmsModel().name(asmModel.get().getName()).build());

        // The RDBMS model resources have to know the mapping models
        registerRdbmsNameMappingMetamodel(rdbmsModel.getResourceSet());
        registerRdbmsDataTypesMetamodel(rdbmsModel.getResourceSet());
        registerRdbmsTableMappingRulesMetamodel(rdbmsModel.getResourceSet());

        getTransformationContext().put("rdbms:" + dialect, rdbmsModel);

        Asm2RdbmsTransformationTrace asm2RdbmsTransformationTrace = executeAsm2RdbmsTransformation(asmModel.get(),
                rdbmsModel, getTransformationContext().getByClass(Log.class).orElseGet(() -> new Slf4jLog(log)),
                configuration.getTransformationScriptRoot(), modelRoot, dialect);

        getTransformationContext().put("asm2rdbmstrace:" + dialect, asm2RdbmsTransformationTrace);

        if (configuration.isSaveOutputModel()) {
            final File outputFile = new File(configuration.getTargetDirectory(), rdbmsModel.getName() + "-rdbms-" + dialect + "-" + rdbmsModel.getVersion() + ".model");
            final File traceFile = new File(configuration.getTargetDirectory(), rdbmsModel.getName() + "-asm2rdbms-" + dialect + "-" + rdbmsModel.getVersion() + ".model");
            if (configuration.isDeleteOutputModelOnExit()) {
                outputFile.deleteOnExit();
                traceFile.deleteOnExit();
            }

            rdbmsModel.saveRdbmsModel(rdbmsSaveArgumentsBuilder()
                    .file(outputFile)
                    .build());

            asm2RdbmsTransformationTrace.save(traceFile);
        }

        if (configuration.isValidate()) {
			RdbmsEpsilonValidator.validateRdbms(getLog(), rdbmsModel, calculateRdbmsValidationScriptURI());
        }
    }
}
