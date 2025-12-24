package hu.blackbelt.judo.tatami.esm2psm;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Psm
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

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmPostProcessor;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.*;
import hu.blackbelt.judo.tatami.esm2psm.zeta.rules.*;
import hu.blackbelt.judo.zeta.common.ExtensionMethodRegistry;
import hu.blackbelt.judo.zeta.common.ModelProvider;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformationExecutor;
import hu.blackbelt.judo.zeta.transformation.core.TransformationRegistry;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Zeta-based ESM to PSM transformation executor.
 * This class provides a Java-based transformation as an alternative to Epsilon ETL.
 */
@Slf4j
public class Esm2PsmZeta {

    private final TransformationRegistry registry;
    private final ExtensionMethodRegistry extensionRegistry;

    public Esm2PsmZeta() {
        this.registry = new TransformationRegistry();
        this.extensionRegistry = new ExtensionMethodRegistry();
        registerTransformations();
        registerExtensions();
    }

    /**
     * Register all transformation rule classes.
     */
    private void registerTransformations() {
        registry.register(NamespaceRules.class);
        registry.register(TypeRules.class);
        registry.register(DataRules.class);
        registry.register(ServiceRules.class);
        registry.register(MeasureRules.class);
        registry.register(ActorRules.class);
        registry.register(OperationRules.class);

        log.debug("Registered {} transformation classes, {} rules total", 7, registry.getAllRules().size());
    }

    /**
     * Register all extension method classes.
     */
    private void registerExtensions() {
        extensionRegistry.register(EsmModelExtensions.class);
        extensionRegistry.register(EsmPackageExtensions.class);
        extensionRegistry.register(EsmNamespaceElementExtensions.class);
        extensionRegistry.register(EsmEntityTypeExtensions.class);
        extensionRegistry.register(EsmTransferObjectTypeExtensions.class);
        extensionRegistry.register(EsmTypeExtensions.class);

        log.debug("Registered {} extension method classes", 6);
    }

    @Builder(builderMethodName = "esm2PsmZetaParameter")
    @Getter
    public static final class Esm2PsmZetaParameter {
        private EsmModel esmModel;
        private PsmModel psmModel;

        @Builder.Default
        private Integer stringMaxLength = 65536;

        @Builder.Default
        private Boolean createTrace = false;

        @Builder.Default
        private Boolean parallel = true;

        @Builder.Default
        private Boolean useCache = true;

        @Builder.Default
        private boolean generateActors = true;

        @Builder.Default
        private boolean generateOperations = true;

        @Builder.Default
        private boolean generateBehaviours = true;

        @Builder.Default
        private boolean generateTransferObjectTypes = true;

        @Builder.Default
        private boolean generateDefaultTransferObjectTypes = true;

        private Logger log;
    }

    /**
     * Executes the ESM to PSM transformation using Zeta framework.
     *
     * @param parameter the transformation parameters
     * @return the transformation trace
     * @throws Exception if transformation fails
     */
    public Esm2PsmTransformationTrace execute(Esm2PsmZetaParameter parameter) throws Exception {
        Logger logger = parameter.getLog() != null ? parameter.getLog() : log;

        logger.info("Starting Zeta ESM to PSM transformation");
        logger.info("  ESM Model: {}", parameter.getEsmModel().getName());
        logger.info("  String Max Length: {}", parameter.getStringMaxLength());
        logger.info("  Generate Actors: {}", parameter.isGenerateActors());
        logger.info("  Generate Operations: {}", parameter.isGenerateOperations());
        logger.info("  Generate Behaviours: {}", parameter.isGenerateBehaviours());
        logger.info("  Generate Transfer Object Types: {}", parameter.isGenerateTransferObjectTypes());
        logger.info("  Generate Default Transfer Object Types: {}", parameter.isGenerateDefaultTransferObjectTypes());

        // Create model provider
        ModelProvider modelProvider = new ModelProvider() {
            @Override
            public <T extends EObject> Collection<T> getAllContents(
                    org.eclipse.emf.ecore.resource.ResourceSet resourceSet,
                    Class<T> type) {
                java.util.List<T> results = new ArrayList<>();
                resourceSet.getAllContents().forEachRemaining(obj -> {
                    if (type.isInstance(obj)) {
                        results.add(type.cast(obj));
                    }
                });
                return results;
            }
        };

        // Create transformation context
        TransformationContext ctx = new TransformationContext(
                modelProvider,
                parameter.getEsmModel().getResourceSet(),
                parameter.getPsmModel().getResourceSet(),
                extensionRegistry
        );

        // Set the transformation registry
        ctx.setTransformationRegistry(registry);

        // Set context attributes (equivalent to ETL injected variables)
        ctx.setAttribute("stringMaxLength", parameter.getStringMaxLength());
        ctx.setAttribute("generateActors", parameter.isGenerateActors());
        ctx.setAttribute("generateOperations", parameter.isGenerateOperations());
        ctx.setAttribute("generateBehaviours", parameter.isGenerateBehaviours());
        ctx.setAttribute("generateTransferObjectTypes", parameter.isGenerateTransferObjectTypes());
        ctx.setAttribute("generateDefaultTransferObjectTypes", parameter.isGenerateDefaultTransferObjectTypes());

        // Create and execute transformation
        TransformationExecutor executor = TransformationExecutor.builder()
                .registry(registry)
                .context(ctx)
                .parallel(parameter.getParallel())
                .build();

        // Get all source elements from the ESM model
        Collection<EObject> sourceElements =
                modelProvider.getAllContents(parameter.getEsmModel().getResourceSet(), EObject.class);

        logger.info("Transforming {} source elements", sourceElements.size());

        // Execute transformation
        executor.transform(sourceElements);

        logger.info("Zeta ESM to PSM main transformation completed, starting post-processing");

        // Execute post-processing for TO inheritance
        Esm2PsmPostProcessor postProcessor = new Esm2PsmPostProcessor(
                ctx,
                parameter.getEsmModel(),
                parameter.getPsmModel(),
                parameter.isGenerateDefaultTransferObjectTypes(),
                parameter.isGenerateBehaviours()
        );
        postProcessor.execute();

        logger.info("Zeta ESM to PSM transformation completed");

        // Create transformation trace
        Map<EObject, java.util.List<EObject>> traceMap = new HashMap<>();
        // TODO: Populate trace map from transformation context

        return Esm2PsmTransformationTrace.esm2PsmTransformationTraceBuilder()
                .esmModel(parameter.getEsmModel())
                .psmModel(parameter.getPsmModel())
                .trace(traceMap)
                .build();
    }

    /**
     * Static method for executing transformation (for external callers).
     */
    public static Esm2PsmTransformationTrace executeEsm2PsmTransformation(Esm2PsmZetaParameter parameter) throws Exception {
        Esm2PsmZeta zeta = new Esm2PsmZeta();
        return zeta.execute(parameter);
    }
}
