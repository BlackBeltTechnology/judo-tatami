
package hu.blackbelt.judo.tatami.osgi.itest;

import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.core.etl.EtlEngineRegistry;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import hu.blackbelt.judo.tatami.psm2asm.Psm2AsmEtlEngine;
import hu.blackbelt.judo.tatami.psm2asm.Psm2AsmWork;
import org.apache.karaf.features.FeaturesService;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.ops4j.pax.exam.Configuration;
import org.ops4j.pax.exam.Option;
import org.ops4j.pax.exam.junit.PaxExam;
import org.ops4j.pax.exam.karaf.options.LogLevelOption;
import org.ops4j.pax.exam.spi.reactors.ExamReactorStrategy;
import org.ops4j.pax.exam.spi.reactors.PerClass;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.service.cm.ConfigurationAdmin;

import javax.inject.Inject;
import java.io.File;
import java.net.MalformedURLException;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Hashtable;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.meta.psm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.ops4j.pax.exam.CoreOptions.maven;
import static org.ops4j.pax.exam.CoreOptions.options;
import static org.ops4j.pax.exam.CoreOptions.systemProperty;
import static org.ops4j.pax.exam.CoreOptions.vmOption;
import static org.ops4j.pax.exam.karaf.options.KarafDistributionOption.configureConsole;
import static org.ops4j.pax.exam.karaf.options.KarafDistributionOption.features;
import static org.ops4j.pax.exam.karaf.options.KarafDistributionOption.karafDistributionConfiguration;
import static org.ops4j.pax.exam.karaf.options.KarafDistributionOption.keepRuntimeFolder;
import static org.ops4j.pax.exam.karaf.options.KarafDistributionOption.logLevel;
import static org.ops4j.pax.exam.OptionUtils.combine;

/**
 * split-etl-artifacts 7.3 / 7.4 in a real Karaf container (judo-tatami-karaf-features):
 * <ol>
 *   <li>core feature {@code judo-tatami-psm2asm} only: no Epsilon bundle, no ETL engine, Zeta transforms;</li>
 *   <li>{@code judo-tatami-psm2asm-etl} installed late + PID {@value TransformationMode#CONFIG_PID}
 *       ({@code mode = ETL}): the DS-registered ETL engine runs (start-order risk), deleting the PID restores ZETA.</li>
 * </ol>
 */
@RunWith(PaxExam.class)
@ExamReactorStrategy(PerClass.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TransformationModeKarafITest {

    private static final long TIMEOUT_MS = 120_000;

    @Inject
    BundleContext bundleContext;

    @Inject
    FeaturesService featuresService;

    @Inject
    ConfigurationAdmin configurationAdmin;

    @Configuration
    public Option[] config() throws MalformedURLException {
        String karafVersion = System.getProperty("karafVersion", "4.5.1");
        return combine(vmOptions(karafVersion),
                karafDistributionConfiguration()
                        .frameworkUrl(maven().groupId("org.apache.karaf").artifactId("apache-karaf")
                                .version(karafVersion).type("zip"))
                        .unpackDirectory(new File("target", "exam"))
                        .useDeployFolder(false),
                keepRuntimeFolder(),
                logLevel(LogLevelOption.LogLevel.INFO),
                configureConsole().ignoreLocalConsole(),
                features(new File("target/test-classes/test-features.xml").toURI().toURL().toString(), "test"));
    }

    private static Option[] vmOptions(String karafVersion) {
        return options(
                systemProperty("pax.exam.osgi.unresolved.fail").value("true"),
                vmOption("--add-reads=java.xml=java.logging"),
                vmOption("--add-exports=java.base/org.apache.karaf.specs.locator=java.xml,ALL-UNNAMED"),
                vmOption("--patch-module"),
                vmOption("java.base=lib/endorsed/org.apache.karaf.specs.locator-" + karafVersion + ".jar"),
                vmOption("--patch-module"),
                vmOption("java.xml=lib/endorsed/org.apache.karaf.specs.java.xml-" + karafVersion + ".jar"),
                vmOption("--add-opens"), vmOption("java.base/java.security=ALL-UNNAMED"),
                vmOption("--add-opens"), vmOption("java.base/java.net=ALL-UNNAMED"),
                vmOption("--add-opens"), vmOption("java.base/java.lang=ALL-UNNAMED"),
                vmOption("--add-opens"), vmOption("java.base/java.util=ALL-UNNAMED"),
                vmOption("--add-opens"), vmOption("java.base/jdk.internal.reflect=ALL-UNNAMED"),
                vmOption("--add-opens"), vmOption("java.naming/javax.naming.spi=ALL-UNNAMED"),
                vmOption("--add-opens"), vmOption("java.rmi/sun.rmi.transport.tcp=ALL-UNNAMED"),
                vmOption("--add-exports=java.base/sun.net.www.protocol.http=ALL-UNNAMED"),
                vmOption("--add-exports=java.base/sun.net.www.protocol.https=ALL-UNNAMED"),
                vmOption("--add-exports=java.base/sun.net.www.protocol.jar=ALL-UNNAMED"),
                vmOption("--add-exports=jdk.naming.rmi/com.sun.jndi.url.rmi=ALL-UNNAMED"),
                vmOption("-classpath"),
                vmOption("lib/jdk9plus/*" + File.pathSeparator + "lib/boot/*" + File.pathSeparator + "lib/endorsed/*"),
                vmOption("-Xmx1024M"),
                vmOption("-Djava.awt.headless=true"),
                vmOption("-Dfile.encoding=UTF8"));
    }

    @Test
    public void a_coreFeatureOnlyRunsZetaWithoutEpsilon() throws Exception {
        String epsilonBundles = Arrays.stream(bundleContext.getBundles())
                .map(Bundle::getSymbolicName)
                .filter(n -> n != null && n.toLowerCase().contains("epsilon"))
                .collect(Collectors.joining(", "));
        assertTrue("core feature must install no Epsilon bundle, found: " + epsilonBundles, epsilonBundles.isEmpty());
        assertFalse("no ETL add-on installed yet", EtlEngineRegistry.find(Psm2AsmEtlEngine.class).isPresent());
        assertEquals(TransformationMode.ZETA, TransformationMode.fromSystemProperty());

        AsmModel asmModel = transform("core");
        assertFalse("Zeta produced no ASM content", asmModel.getResource().getContents().isEmpty());
    }

    @Test
    public void b_lateEtlFeatureAndPidSwitchToEtl() throws Exception {
        // No auto refresh: a refresh would rewire (invalidate) the test probe; the -etl bundle wires to Epsilon itself.
        featuresService.installFeature("judo-tatami-psm2asm-etl", EnumSet.of(FeaturesService.Option.NoAutoRefreshBundles));
        waitFor(() -> EtlEngineRegistry.find(Psm2AsmEtlEngine.class).isPresent(), "ETL engine registered by DS");

        org.osgi.service.cm.Configuration pid = configurationAdmin.getConfiguration(TransformationMode.CONFIG_PID, "?");
        Hashtable<String, Object> props = new Hashtable<>();
        props.put(TransformationMode.CONFIG_KEY, "ETL");
        pid.update(props);
        waitFor(() -> TransformationMode.fromSystemProperty() == TransformationMode.ETL, "PID mode = ETL applied");

        Psm2AsmEtlEngine real = EtlEngineRegistry.require(Psm2AsmEtlEngine.class, Psm2AsmEtlEngine.ARTIFACT_COORDINATES);
        AtomicInteger calls = new AtomicInteger();
        Psm2AsmEtlEngine counting = (psm, asm, log, trace, cache, parallel) -> {
            calls.incrementAndGet();
            return real.execute(psm, asm, log, trace, cache, parallel);
        };
        EtlEngineRegistry.register(Psm2AsmEtlEngine.class, counting);
        try {
            AsmModel asmModel = transform("etl");
            assertEquals("ETL engine calls", 1, calls.get());
            assertFalse("ETL produced no ASM content", asmModel.getResource().getContents().isEmpty());
        } finally {
            EtlEngineRegistry.unregister(Psm2AsmEtlEngine.class, counting);
            pid.delete();
        }
        waitFor(() -> TransformationMode.fromSystemProperty() == TransformationMode.ZETA, "PID deleted -> ZETA");
    }

    private AsmModel transform(String name) throws Exception {
        PsmModel psmModel = PsmModel.buildPsmModel().build();
        psmModel.addContent(newModelBuilder().withName("ItestModel_" + name).build());
        TransformationContext context = new TransformationContext("itest-" + name);
        context.put(psmModel);
        new Psm2AsmWork(context).execute();
        return context.getByClass(AsmModel.class).orElseThrow(() -> new AssertionError("no AsmModel in context"));
    }

    private static void waitFor(BooleanSupplier condition, String what) throws InterruptedException {
        long end = System.currentTimeMillis() + TIMEOUT_MS;
        while (!condition.getAsBoolean()) {
            if (System.currentTimeMillis() > end) {
                throw new AssertionError("Timeout waiting for: " + what);
            }
            Thread.sleep(250);
        }
    }
}
