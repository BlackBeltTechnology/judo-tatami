package hu.blackbelt.judo.tatami.asm2jaxrsapi;

/*-
 * #%L
 * Judo :: Tatami :: Asm2JAXRSApi
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import com.google.common.base.Joiner;
import com.google.common.collect.*;
import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.contexts.EglExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext;
import hu.blackbelt.java.embedded.compiler.api.CompilerUtil;
import hu.blackbelt.java.embedded.compiler.api.FullyQualifiedName;
import hu.blackbelt.judo.meta.asm.runtime.AsmModel;
import hu.blackbelt.judo.meta.asm.runtime.AsmUtils;
import hu.blackbelt.judo.tatami.core.CachingInputStream;
import hu.blackbelt.judo.tatami.core.workflow.work.MetricsCollector;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.epsilon.common.util.UriUtil;
import org.eclipse.epsilon.emc.emf.EmfModel;
import org.ops4j.pax.tinybundles.core.TinyBundle;
import org.osgi.framework.Constants;

import javax.tools.JavaFileObject;
import javax.ws.rs.core.Application;
import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import static hu.blackbelt.epsilon.runtime.execution.ExecutionContext.executionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.EglExecutionContext.eglExecutionContextBuilder;
import static hu.blackbelt.epsilon.runtime.execution.contexts.ProgramParameter.programParameterBuilder;
import static hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext.wrappedEmfModelContextBuilder;
import static hu.blackbelt.java.embedded.compiler.api.CompilerContext.compilerContextBuilder;
import static org.ops4j.pax.tinybundles.core.TinyBundles.bundle;

@Slf4j
public class Asm2JAXRSAPI {

    public static final String SCRIPT_ROOT_TATAMI_ASM_2_JAXRSAPI = "tatami/asm2jaxrsapi/templates/";
    public static final String JAXRS_COMPILE = "JAXRS-compile";
    public static final String JAXRS_PACKAGE = "JAXRS-package";

    @Builder(builderMethodName = "asm2JAXRSAPIParameter")
    public static final class Asm2JAXRSAPIParameters {
        @NonNull
        AsmModel asmModel;

        Logger log;

        @Builder.Default
        URI scriptDir = calculateAsm2JaxrsapiTemplateScriptURI();

        @NonNull
        File sourceCodeOutputDir;

        MetricsCollector metricsCollector;

        @Builder.Default
        boolean useCache = false;

    }

    public static InputStream executeAsm2JAXRSAPIGeneration(Asm2JAXRSAPI.Asm2JAXRSAPIParameters.Asm2JAXRSAPIParametersBuilder builder) throws Exception {
        return executeAsm2JAXRSAPIGeneration(builder.build());
    }

    public static InputStream executeAsm2JAXRSAPIGeneration(Asm2JAXRSAPI.Asm2JAXRSAPIParameters parameters) throws Exception {

        final AtomicBoolean loggerToBeClosed = new AtomicBoolean(false);
        Logger log = Objects.requireNonNullElseGet(parameters.log,
                                                () -> {
                                                    loggerToBeClosed.set(true);
                                                    return new BufferedSlf4jLogger(Asm2JAXRSAPI.log);
                                                });

        Set<String> javaFileNames;
        Set<String> scrXmlFileNames;
        try {
            WrappedEmfModelContext asmModelContext = wrappedEmfModelContextBuilder()
                    .log(log)
                    .name("ASM")
                    .resource(parameters.asmModel.getResource())
                    .build();

            // Execution context
            ExecutionContext executionContext = executionContextBuilder()
                    .log(log)
                    .modelContexts(ImmutableList.of(
                                           asmModelContext
                                   )
                    )
                    .injectContexts(ImmutableMap.of("asmUtils", new AsmUtils((parameters.asmModel.getResourceSet()))))
                    .build();

            // run the model / metadata loading
            executionContext.load();

            // Use cache
            if (parameters.useCache) {
                ((EmfModel) executionContext.getProjectModelRepository()
                        .getModelByName(asmModelContext.getName())).setCachingEnabled(true);
            }

            EglExecutionContext eglExecutionContext = eglExecutionContextBuilder()
                    .source(UriUtil.resolve("main.egl", parameters.scriptDir))
                    .outputRoot(parameters.sourceCodeOutputDir.getAbsolutePath())
                    .parameters(ImmutableList.of(
                            programParameterBuilder().name("modelVersion").value(parameters.asmModel.getVersion()).build(),
                            programParameterBuilder().name("extendedMetadataURI")
                                                     .value("http://blackbelt.hu/judo/meta/ExtendedMetadata").build()
                    ))
                    .build();

            // Transformation script
            executionContext.executeProgram(eglExecutionContext);

            javaFileNames = (Set<String>) executionContext.getContext().get("outputJavaClasses");
            scrXmlFileNames = (Set<String>) executionContext.getContext().get("outputScrXmls");

            // compile(outputDir, (Set<String>)executionContext.getContext().get("outputJavaClasses"));
            executionContext.commit();
            executionContext.close();
        } finally {
            if (loggerToBeClosed.get()) {
                try {
                    if (log instanceof Closeable) {
                        ((Closeable) log).close();
                    }
                } catch (Exception e) {
                    //noinspection ThrowFromFinallyBlock
                    throw new RuntimeException(e);
                }
            }
        }

        Iterable<JavaFileObject> compiled;
        final Long compilerStartTs = System.nanoTime();
        boolean compilerFailed = false;
        try {
            if (parameters.metricsCollector != null) {
                parameters.metricsCollector.invokedTransformation(JAXRS_COMPILE);
            }

            compiled = compile(parameters.sourceCodeOutputDir, javaFileNames);
        } catch (Exception ex) {
            compilerFailed = true;
            throw ex;
        } finally {
            if (parameters.metricsCollector != null) {
                parameters.metricsCollector.stoppedTransformation(JAXRS_COMPILE, System.nanoTime() - compilerStartTs, compilerFailed);
            }
        }

        final Long packagingStartTs = System.nanoTime();
        boolean packagingFailed = false;
        try {
            if (parameters.metricsCollector != null) {
                parameters.metricsCollector.invokedTransformation(JAXRS_PACKAGE);
            }

            // Generating bundle
            return generateBundle(
                    parameters.asmModel.getName(),
                    parameters.asmModel.getVersion(),
                    compiled,
                    parameters.sourceCodeOutputDir,
                    javaFileNames,
                    scrXmlFileNames
            );
        } catch (Exception ex) {
            packagingFailed = true;
            throw ex;
        } finally {
            if (parameters.metricsCollector != null) {
                parameters.metricsCollector.stoppedTransformation(JAXRS_PACKAGE, System.nanoTime() - packagingStartTs, packagingFailed);
            }
        }
    }

    private static Iterable<JavaFileObject> compile(File sourceDir, Set<String> sourceCodeFiles) throws Exception {
        if (sourceCodeFiles.isEmpty()) {
            return Collections.emptyList();
        }

        // Force to import
        Application.class.getName();

        Iterable<JavaFileObject> compiled = CompilerUtil.compile(compilerContextBuilder()
                .compilationFiles(fileNamesToFile(sourceDir, sourceCodeFiles))
                .sameClassLoaderAs(Asm2JAXRSAPI.class)
                .preferEclipseCompiler(true)
                .build());
        return compiled;
    }

    private static Iterable<File> fileNamesToFile(File sourceDir, Set<String> sourceCodeFiles) throws Exception {
        return  sourceCodeFiles.stream().map(fn -> new File(sourceDir.getAbsolutePath(), fn)).collect(Collectors.toList());
    }

    private static InputStream generateBundle(String modelName, String version, Iterable<JavaFileObject> compiled, File sourceDir,
                                              Set<String> sourceCodeFiles, Set<String> scrXmlFiles) throws FileNotFoundException {
        TinyBundle bundle = bundle();

        Set<String> exportedPackages = Sets.newHashSet();

        compiled.forEach(c -> {
            FullyQualifiedName fullyQualifiedName = (FullyQualifiedName) c;
            try {
                bundle.add(fullyQualifiedName.getFullyQualifiedName().replace('.', '/') + ".class", c.openInputStream());
                String packageName = fullyQualifiedName.getFullyQualifiedName()
                        .substring(0 , fullyQualifiedName.getFullyQualifiedName().lastIndexOf("."));
                exportedPackages.add(packageName);
            } catch (IOException e) {
                throw new RuntimeException("File not found: "+ c.getName(), e);
            }
        });
        sourceCodeFiles.forEach(s -> {
            try {
                bundle.add(s, new FileInputStream(new File(sourceDir.getAbsolutePath(), s)));
            } catch (FileNotFoundException e) {
                throw new RuntimeException("File not found: " + s, e);
            }
        });

        scrXmlFiles.forEach(s -> {
            try {
                bundle.add(s, new FileInputStream(new File(sourceDir.getAbsolutePath(), s)));
            } catch (FileNotFoundException e) {
                throw new RuntimeException("File not found: " + s, e);
            }
        });

        bundle.set( Constants.BUNDLE_MANIFESTVERSION, "2")
                .set( Constants.BUNDLE_SYMBOLICNAME, modelName + "-asm2jaxrsapi" )
                .set( Constants.BUNDLE_VERSION, version )
                .set( Constants.REQUIRE_CAPABILITY,
                        "osgi.extender;filter:=\"(&(osgi.extender=osgi.component)(version>=1.3.0)(!(version>=2.0.0)))\"")
                .set( Constants.IMPORT_PACKAGE,
                        "org.osgi.framework;version=\"[1.8,2.0)\"," +
                                "javax.ws.rs;version=\"[2.0,3)\"," +
                                "javax.ws.rs.core;version=\"[2.0,3)\"," +
                                "hu.blackbelt.judo.dispatcher.api"

                );

        if (exportedPackages.size() > 0) {
            bundle.set( Constants.EXPORT_PACKAGE, exportedPackages.stream().collect(Collectors.joining(",")));
        }
        if (scrXmlFiles.size() > 0) {
            bundle.set("Service-Component", Joiner.on(",").join(scrXmlFiles));
        }
        return new CachingInputStream(bundle.build());
    }

    @SneakyThrows(URISyntaxException.class)
    public static URI calculateAsm2JaxrsapiTemplateScriptURI() {
        URI psmRoot = Asm2JAXRSAPI.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        if (psmRoot.toString().endsWith(".jar")) {
            psmRoot = new URI("jar:" + psmRoot.toString() + "!/" + SCRIPT_ROOT_TATAMI_ASM_2_JAXRSAPI);
        } else if (psmRoot.toString().startsWith("jar:bundle:")) {
            psmRoot = new URI(psmRoot.toString().substring(4, psmRoot.toString().indexOf("!")) + SCRIPT_ROOT_TATAMI_ASM_2_JAXRSAPI);
        } else {
            psmRoot = new URI(psmRoot.toString() + "/" + SCRIPT_ROOT_TATAMI_ASM_2_JAXRSAPI);
        }
        return psmRoot;
    }
}
