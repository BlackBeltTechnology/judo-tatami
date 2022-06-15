package hu.blackbelt.judo.tatami.psm2measure.osgi;

import com.google.common.collect.Maps;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.measure.runtime.MeasureModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.TransformationTrace;
import hu.blackbelt.judo.tatami.psm2measure.Psm2Measure;
import hu.blackbelt.judo.tatami.psm2measure.Psm2MeasureTransformationTrace;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;

import java.util.Hashtable;
import java.util.Map;

import static hu.blackbelt.judo.tatami.psm2measure.Psm2Measure.executePsm2MeasureTransformation;


@Component(immediate = true, service = Psm2MeasureTransformationService.class)
@Slf4j
public class Psm2MeasureTransformationService {

    Map<PsmModel, ServiceRegistration<TransformationTrace>> psm2MeasureTransformationTraceRegistration = Maps.newHashMap();

    BundleContext bundleContext;

    @Activate
    public void activate(BundleContext bundleContext) {
        this.bundleContext = bundleContext;
    }

    public MeasureModel install(PsmModel psmModel) throws Exception {

        MeasureModel measureModel = MeasureModel.buildMeasureModel()
                .name(psmModel.getName())
                .version(psmModel.getVersion())
                .uri(URI.createURI("measure:" + psmModel.getName() + ".measure"))
                .checksum(psmModel.getChecksum())
                .tags(psmModel.getTags())
                .build();

        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            java.net.URI scriptUri =
                    bundleContext.getBundle()
                            .getEntry("/tatami/psm2measure/transformations/measure/psmToMeasure.etl")
                            .toURI()
                            .resolve(".");

            Psm2MeasureTransformationTrace psm2MeasureTransformationTrace =
                    executePsm2MeasureTransformation(Psm2Measure.Psm2MeasureParameter.psm2MeasureParameter()
                            .psmModel(psmModel)
                            .measureModel(measureModel)
                            .log(bufferedLog)
                            .scriptUri(scriptUri));

            psm2MeasureTransformationTraceRegistration.put(psmModel,
                    bundleContext.registerService(TransformationTrace.class, psm2MeasureTransformationTrace, new Hashtable<>()));
        }

        return measureModel;
    }

    public void uninstall(PsmModel psmModel) {
        if (psm2MeasureTransformationTraceRegistration.containsKey(psmModel)) {
            psm2MeasureTransformationTraceRegistration.get(psmModel).unregister();
        } else {
            log.error("PSM model is not installed: " + psmModel.toString());
        }
    }
}
