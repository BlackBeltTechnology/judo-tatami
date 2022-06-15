package hu.blackbelt.judo.tatami.asm2keycloak.osgi;

import com.google.common.collect.Maps;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.keycloak.runtime.KeycloakModel;
import hu.blackbelt.judo.tatami.asm2keycloak.Asm2Keycloak;
import hu.blackbelt.judo.tatami.asm2keycloak.Asm2KeycloakTransformationTrace;
import hu.blackbelt.judo.tatami.core.TransformationTrace;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.URI;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;

import java.util.Hashtable;
import java.util.Map;

import static hu.blackbelt.judo.tatami.asm2keycloak.Asm2Keycloak.executeAsm2KeycloakTransformation;

@Component(immediate = true, service = Asm2KeycloakTransformationSerivce.class)
@Slf4j
public class Asm2KeycloakTransformationSerivce {

    Map<AsmModel, ServiceRegistration<TransformationTrace>> asm2keycloakTransformationTraceRegistration = Maps.newHashMap();
    BundleContext bundleContext;

    @Activate
    public void activate(BundleContext bundleContext) {
        this.bundleContext = bundleContext;
    }


    public KeycloakModel install(AsmModel asmModel) throws Exception {

        KeycloakModel keycloakModel = KeycloakModel.buildKeycloakModel()
                .name(asmModel.getName())
                .version(asmModel.getVersion())
                .uri(URI.createURI("keycloak:" + asmModel.getName() + ".model"))
                .checksum(asmModel.getChecksum())
                .tags(asmModel.getTags())
                .build();

        java.net.URI scriptUri =
                bundleContext.getBundle()
                             .getEntry("/tatami/asm2keycloak/transformations/asmToKeycloak.etl")
                             .toURI()
                             .resolve(".");
        Asm2KeycloakTransformationTrace asm2KeycloakTransformationTrace;
        try (Log bufferedLog = new BufferedSlf4jLogger(log)) {
            asm2KeycloakTransformationTrace = executeAsm2KeycloakTransformation(
                    Asm2Keycloak.Asm2KeycloakParameter.asm2KeycloakParameter()
                                                      .asmModel(asmModel)
                                                      .keycloakModel(keycloakModel)
                                                      .log(bufferedLog)
                                                      .scriptUri(scriptUri));
        }
        asm2keycloakTransformationTraceRegistration.put(asmModel, bundleContext.registerService(TransformationTrace.class, asm2KeycloakTransformationTrace, new Hashtable<>()));
        return keycloakModel;
    }

    public void uninstall(AsmModel asmModel) {
        if (asm2keycloakTransformationTraceRegistration.containsKey(asmModel)) {
            asm2keycloakTransformationTraceRegistration.get(asmModel).unregister();
        } else {
            log.error("ASM model is not installed: " + asmModel.toString());
        }
    }
}
