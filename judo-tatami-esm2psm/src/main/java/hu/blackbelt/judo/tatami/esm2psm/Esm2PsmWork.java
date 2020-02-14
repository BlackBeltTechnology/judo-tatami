package hu.blackbelt.judo.tatami.esm2psm;

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWork;
import hu.blackbelt.judo.tatami.core.workflow.work.AbstractTransformationWorkConfiguration;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;

import java.io.File;
import java.net.URI;
import java.util.Optional;

import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.calculatePsmValidationScriptURI;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.validatePsm;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.SaveArguments.psmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.executeEsm2PsmTransformation;

public class Esm2PsmWork extends AbstractTransformationWork {

    public Esm2PsmWork(TransformationContext transformationContext, URI transformationScriptRoot) {
        this(AbstractTransformationWorkConfiguration.builder()
                .transformationContext(transformationContext)
                .transformationScriptRoot(transformationScriptRoot)
                .build());
    }

    public Esm2PsmWork(AbstractTransformationWorkConfiguration configuration) {
        super(configuration);
    }

    @Override
    public void execute() throws Exception {
        Optional<EsmModel> esmModel = getTransformationContext().getByClass(EsmModel.class);
        esmModel.orElseThrow(() -> new IllegalArgumentException("ESM Model does not found in transformation context"));

        PsmModel psmModel = getTransformationContext().getByClass(PsmModel.class)
                .orElseGet(() -> buildPsmModel().name(esmModel.get().getName()).build());
        getTransformationContext().put(psmModel);

        Esm2PsmTransformationTrace esm2PsmTransformationTrace = executeEsm2PsmTransformation(esmModel.get(), psmModel,
                getLog(),
                configuration.getTransformationScriptRoot());

        getTransformationContext().put(esm2PsmTransformationTrace);

        if (configuration.isSaveOutputModel()) {
            final File outputFile = new File(configuration.getTargetDirectory(), psmModel.getName() + "-psm-" + psmModel.getVersion() + ".model");
            final File traceFile = new File(configuration.getTargetDirectory(), psmModel.getName() + "-esm2psm-" + psmModel.getVersion() + ".model");
            if (configuration.isDeleteOutputModelOnExit()) {
                outputFile.deleteOnExit();
                traceFile.deleteOnExit();
            }

            psmModel.savePsmModel(psmSaveArgumentsBuilder()
                    .file(outputFile)
                    .build());

            esm2PsmTransformationTrace.save(traceFile);
        }

        if (configuration.isValidate()) {
            validatePsm(getLog(), psmModel, calculatePsmValidationScriptURI());
        }
    }
}
