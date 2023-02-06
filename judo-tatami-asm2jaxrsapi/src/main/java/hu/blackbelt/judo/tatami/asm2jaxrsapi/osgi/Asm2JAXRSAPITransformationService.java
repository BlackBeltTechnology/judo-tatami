package hu.blackbelt.judo.tatami.asm2jaxrsapi.osgi;

import com.google.common.collect.Maps;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.impl.Slf4jLog;
import hu.blackbelt.epsilon.runtime.execution.impl.StringBuilderLogger;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.tatami.asm2jaxrsapi.Asm2JAXRSAPI;
import hu.blackbelt.judo.tatami.core.AnsiColor;
import lombok.extern.slf4j.Slf4j;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.BundleException;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.Map;

import static hu.blackbelt.judo.tatami.asm2jaxrsapi.Asm2JAXRSAPI.executeAsm2JAXRSAPIGeneration;
import static hu.blackbelt.judo.tatami.core.AnsiColor.red;
import static hu.blackbelt.judo.tatami.core.AnsiColor.yellow;

@Component(immediate = true, service = Asm2JAXRSAPITransformationService.class)
@Slf4j
public class Asm2JAXRSAPITransformationService {

    File tempDir;

    Map<AsmModel, Bundle> asm2jaxrsAPIBundles = Maps.newHashMap();

    BundleContext scriptBundleContext;

    @Activate
    public void activate(BundleContext bundleContext) {
        tempDir = bundleContext.getBundle().getDataFile("generated");
        tempDir.mkdirs();
        scriptBundleContext = bundleContext;
    }

    @Deactivate
    public void deactivate(BundleContext bundleContext) throws IOException {
        if (Files.exists(Paths.get(tempDir.getAbsolutePath()))) {
            Files.walk(Paths.get(tempDir.getAbsolutePath()))
                    .map(Path::toFile)
                    .sorted(Comparator.reverseOrder())
                    .forEach(File::delete);
        }
    }

    public void install(AsmModel asmModel, BundleContext bundleContext) throws Exception {
        StringBuilderLogger logger = new StringBuilderLogger(Slf4jLog.determinateLogLevel(log));
        try {

            java.net.URI scriptUri =
                    scriptBundleContext.getBundle()
                            .getEntry("/tatami/asm2jaxrsapi/templates/main.egl")
                            .toURI()
                            .resolve(".");

            asm2jaxrsAPIBundles.put(asmModel,
                    bundleContext.installBundle(this.getClass().getName(),
                            executeAsm2JAXRSAPIGeneration(Asm2JAXRSAPI.Asm2JAXRSAPIParameters.asm2JAXRSAPIParameter()
                                    .asmModel(asmModel)
                                    .log(logger)
                                    .scriptDir(scriptUri)
                                    .sourceCodeOutputDir(new File(tempDir.getAbsolutePath(), asmModel.getName())))
                    ));

            log.info(yellow("{}"), logger.getBuffer());
        } catch (Exception e) {
            log.info(red("{}"), logger.getBuffer());
            throw e;
        }
        asm2jaxrsAPIBundles.get(asmModel).start();
    }

    public void uninstall(AsmModel asmModel) throws BundleException {
        if (asm2jaxrsAPIBundles.containsKey(asmModel)) {
            asm2jaxrsAPIBundles.get(asmModel).uninstall();
        } else {
            log.error("ASM model is not installed: " + asmModel.toString());
        }
    }
}
