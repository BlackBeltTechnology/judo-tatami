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
import hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmCanonicalOrder;
import hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmPostProcessor;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.*;
import hu.blackbelt.judo.tatami.esm2psm.zeta.rules.*;
import hu.blackbelt.judo.tatami.esm2psm.zeta.rules.derived.ExpressionTypeRules;
import hu.blackbelt.judo.zeta.common.ExtensionMethodRegistry;
import hu.blackbelt.judo.zeta.common.ModelProvider;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformationExecutor;
import hu.blackbelt.judo.zeta.transformation.core.TransformationRegistry;
import lombok.Builder;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.XMIResource;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Zeta-based ESM to PSM transformation executor.
 * This class provides a Java-based transformation as an alternative to Epsilon ETL.
 *
 * <p>Each call to {@link #execute(Esm2PsmZetaParameter)} creates fresh transformation
 * registries and context to ensure isolation between runs. This prevents state leakage
 * that can occur when the same registries are reused across multiple transformation executions.</p>
 *
 * <h2>Thread Safety</h2>
 *
 * <p>This class is thread-safe for concurrent use when:
 * <ul>
 *   <li>Each thread creates its own {@link Esm2PsmZeta} instance via the static
 *       {@link #execute(Esm2PsmZetaParameter)} method</li>
 *   <li>Rules always run sequentially: {@link Esm2PsmZetaParameter#parallel} is ignored
 *       ({@link #effectiveParallel(boolean)})</li>
 * </ul>
 *
 * <p><b>Why:</b> with parallel rule execution the Zeta
 * framework's {@code ElementResolutionCache} has race conditions on models with enumerations.
 * The {@code EnumerationMember} rule calls {@code ctx.equivalent()} on the parent enumeration,
 * and concurrent access to the cache can cause {@link ClassCastException} errors where
 * {@code EnumerationTypeImpl} is incorrectly returned as {@code Model}.
 *
 * <p><b>Recommendation:</b> Always use {@code parallel=false} for production workloads.
 * This provides reliable 19-81x speedup over ETL while avoiding race conditions.</p>
 */
@Slf4j
public class Esm2PsmZeta {

    /**
     * Zeta esm2psm always runs its rules sequentially. The parallel rule path races in the Zeta
     * {@code ElementResolutionCache} (see class Javadoc): on rackinspect it lost containment adds, leaving
     * references to elements that are not in the PSM. A {@code parallel=true} request is honoured as sequential
     * until the framework is thread-safe; {@code Esm2PsmZetaParallelRequestTest} guards it.
     *
     * @param requested the caller's parallel flag
     * @return whether rules execute in parallel (always {@code false})
     */
    static boolean effectiveParallel(boolean requested) {
        if (requested) {
            log.debug("Zeta esm2psm: parallel rule execution requested; running sequentially (parallel path is not thread-safe)");
        }
        return false;
    }

    public Esm2PsmZeta() {
        // No-op: instance fields are not used; all state is created fresh per execute() call
    }

    /**
     * Register all transformation rule classes.
     *
     * @param registry the transformation registry to register with
     */
    private static void registerTransformations(TransformationRegistry registry) {
        registry.register(NamespaceRules.class);
        registry.register(TypeRules.class);
        registry.register(DataRules.class);
        registry.register(ServiceRules.class);
        registry.register(MeasureRules.class);
        registry.register(ActorRules.class);
        registry.register(OperationRules.class);
        // Derived package rules
        registry.register(ExpressionTypeRules.class);

        log.debug("Registered {} transformation classes, {} rules total", 8, registry.getAllRules().size());
    }

    /**
     * Register all extension method classes.
     *
     * @param extensionRegistry the extension method registry to register with
     */
    private static void registerExtensions(ExtensionMethodRegistry extensionRegistry) {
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
     * <p>This method creates fresh transformation registries and context for each invocation,
     * ensuring complete isolation between transformation runs. This prevents state leakage
     * that can occur when element resolution caches retain stale data from previous runs.</p>
     *
     * @param parameter the transformation parameters
     * @return the transformation trace
     * @throws Exception if transformation fails
     */
    public Esm2PsmTransformationTrace execute(Esm2PsmZetaParameter parameter) throws Exception {
        Logger logger = parameter.getLog() != null ? parameter.getLog() : log;

        logger.info("Starting Zeta ESM to PSM transformation");
        logger.debug("  ESM Model: {}", parameter.getEsmModel().getName());
        logger.debug("  String Max Length: {}", parameter.getStringMaxLength());
        logger.debug("  Generate Actors: {}", parameter.isGenerateActors());
        logger.debug("  Generate Operations: {}", parameter.isGenerateOperations());
        logger.debug("  Generate Behaviours: {}", parameter.isGenerateBehaviours());
        logger.debug("  Generate Transfer Object Types: {}", parameter.isGenerateTransferObjectTypes());
        logger.debug("  Generate Default Transfer Object Types: {}", parameter.isGenerateDefaultTransferObjectTypes());

        // Create fresh transformation registry for this run (prevents state leakage)
        TransformationRegistry registry = new TransformationRegistry();
        registerTransformations(registry);

        // Create fresh extension method registry for this run
        ExtensionMethodRegistry extensionRegistry = new ExtensionMethodRegistry();
        registerExtensions(extensionRegistry);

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

        // Create transformation context with fresh registries
        TransformationContext ctx = new TransformationContext(
                modelProvider,
                parameter.getEsmModel().getResourceSet(),
                parameter.getPsmModel().getResourceSet(),
                extensionRegistry
        );

        // Set the transformation registry
        ctx.setTransformationRegistry(registry);

        // Enable structured IDs (pattern: "(esm/<source-id>)/<rule-suffix>")
        ctx.setUseStructuredIds(true);

        // Configure source alias for ETL-compatible IDs
        ctx.registerResource("esm", parameter.getEsmModel().getResourceSet());
        ctx.setPreferredSourceAlias("esm");
        // Disable element name prefix in structured IDs for ETL compatibility
        ctx.setIncludeElementNameInStructuredIds(false);

        // Set context attributes (equivalent to ETL injected variables)
        ctx.setAttribute("stringMaxLength", parameter.getStringMaxLength());
        ctx.setAttribute("generateActors", parameter.isGenerateActors());
        ctx.setAttribute("generateOperations", parameter.isGenerateOperations());
        ctx.setAttribute("generateBehaviours", parameter.isGenerateBehaviours());
        ctx.setAttribute("generateTransferObjectTypes", parameter.isGenerateTransferObjectTypes());
        ctx.setAttribute("generateDefaultTransferObjectTypes", parameter.isGenerateDefaultTransferObjectTypes());

        // Create and execute transformation
        // Enable ETL compatibility mode: @Greedy @Lazy rules become activity-based,
        // only processing elements that are "activated" via equivalent() calls.
        // This matches Epsilon ETL's implicit filtering behavior.
        TransformationExecutor executor = TransformationExecutor.builder()
                .registry(registry)
                .context(ctx)
                .parallel(effectiveParallel(Boolean.TRUE.equals(parameter.getParallel())))
                .etlCompatibilityMode(true)
                .build();

        // Get all source elements from the ESM model
        Collection<EObject> sourceElements =
                modelProvider.getAllContents(parameter.getEsmModel().getResourceSet(), EObject.class);

        logger.debug("Transforming {} source elements{}", sourceElements.size(),
                parameter.getParallel() ? " (parallel)" : "");

        // Execute transformation
        executor.transform(sourceElements);

        // Parallel rules append to shared containment lists in completion order: put every list into a canonical,
        // run-independent order BEFORE ids are applied (pass 2 derives ids from containment positions).
        int reordered = Esm2PsmCanonicalOrder.apply(ctx, sourceElements, parameter.getPsmModel().getResource());
        logger.debug("Canonical order applied, {} containment lists reordered", reordered);

        // Apply all pending XMI IDs (needed especially for sequential mode)
        applyPendingXmiIds(ctx, parameter.getPsmModel().getResource());

        logger.debug("Zeta ESM to PSM main transformation completed, starting post-processing");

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
        if (parameter.getCreateTrace()) {
            hu.blackbelt.judo.zeta.transformation.core.TransformationTrace zetaTrace =
                    new hu.blackbelt.judo.zeta.transformation.core.TransformationTrace(ctx.getElementResolutionCache());
            return Esm2PsmTransformationTrace.esm2PsmTransformationTraceBuilder()
                    .esmModel(parameter.getEsmModel())
                    .psmModel(parameter.getPsmModel())
                    .zetaTrace(zetaTrace)
                    .build();
        }

        return Esm2PsmTransformationTrace.esm2PsmTransformationTraceBuilder()
                .esmModel(parameter.getEsmModel())
                .psmModel(parameter.getPsmModel())
                .build();
    }

    /**
     * Static method for executing transformation (for external callers).
     */
    public static Esm2PsmTransformationTrace executeEsm2PsmTransformation(Esm2PsmZetaParameter parameter) throws Exception {
        Esm2PsmZeta zeta = new Esm2PsmZeta();
        return zeta.execute(parameter);
    }

    /**
     * Apply all pending XMI IDs to elements in the target resource.
     *
     * <p>This method iterates through all elements in the target resource and
     * applies any pending XMI IDs that were set during transformation. This is
     * needed to ensure structured IDs are persisted when saving the model.</p>
     *
     * @param ctx the transformation context
     * @param resource the target resource
     */
    private void applyPendingXmiIds(TransformationContext ctx, Resource resource) {
        if (resource == null || !(resource instanceof XMIResource)) {
            log.warn("Cannot apply pending XMI IDs: resource is null or not an XMIResource");
            return;
        }

        XMIResource xmiResource = (XMIResource) resource;

        // Two-pass approach:
        // Pass 1: Apply pending IDs to all elements that have them
        // Pass 2: Derive IDs for elements without IDs from nearest ancestor

        int pendingCount = 0;
        int derivedCount = 0;

        // Pass 1: Apply all pending IDs
        log.debug("PASS 1: Applying pending XMI IDs...");
        int sampleCount = 0;
        org.eclipse.emf.common.util.TreeIterator<EObject> allContents = resource.getAllContents();
        while (allContents.hasNext()) {
            EObject element = allContents.next();
            String pendingId = ctx.getPendingXmiId(element);
            if (pendingId != null) {
                xmiResource.setID(element, pendingId);
                pendingCount++;
                if (sampleCount < 5) {
                    log.debug("  SAMPLE: {} -> {} (parent: {})", element.eClass().getName(), pendingId,
                            element.eContainer() != null ? element.eContainer().getClass().getSimpleName() : "root");
                    sampleCount++;
                }
            }
        }
        log.debug("PASS 1: Applied {} pending IDs", pendingCount);

        // Pass 2: Replace auto-generated IDs with structured IDs
        log.debug("PASS 2: Deriving XMI IDs for elements without structured IDs...");
        allContents = resource.getAllContents();
        int derivedSamples = 0;
        int needsReplacement = 0;
        int cannotDerive = 0;
        List<String> positionalIds = new ArrayList<>();
        while (allContents.hasNext()) {
            EObject element = allContents.next();
            String currentId = xmiResource.getID(element);
            if (currentId == null || !currentId.startsWith("(esm/")) {
                needsReplacement++;
                String derivedId = deriveStructuredIdFromAncestor(element, xmiResource);
                if (derivedId != null) {
                    xmiResource.setID(element, derivedId);
                    derivedCount++;
                    if (isPositionalId(derivedId)) {
                        positionalIds.add(derivedId);
                    }
                } else {
                    cannotDerive++;
                    if (cannotDerive <= 5) {
                        log.debug("  CANNOT DERIVE for: {} (container chain: {})",
                                element.eClass().getName(), getContainerChain(element));
                    }
                }
            }
        }
        log.debug("PASS 2: {} elements needed ID, derived {}, cannot derive {}", needsReplacement, derivedCount, cannotDerive);

        log.info("Applied XMI IDs: {} from pending, {} derived from parent", pendingCount, derivedCount);
        if (!positionalIds.isEmpty()) {
            // A rule target without an explicit setElementId(...) falls back to "<ancestor id>/<Feature>/<index>":
            // the id then depends on list order instead of the source element (ETL parity / trace / diff breakage).
            log.warn("{} XMI ids derived from containment positions (missing setElementId in a Zeta rule?), e.g. {}",
                    positionalIds.size(), positionalIds.subList(0, Math.min(5, positionalIds.size())));
        }
        lastPositionalIds = List.copyOf(positionalIds);
    }

    /**
     * Get the containment chain for debugging purposes.
     */
    private String getContainerChain(EObject element) {
        StringBuilder chain = new StringBuilder();
        EObject current = element;
        while (current != null) {
            if (chain.length() > 0) {
                chain.insert(0, " -> ");
            }
            chain.insert(0, current.eClass().getName());
            current = current.eContainer();
        }
        return chain.toString();
    }

    /**
     * Derive a structured XMI ID for an element by finding the nearest ancestor with a structured
     * ID and appending the containment path.
     *
     * <p>The derived ID follows the ETL pattern:
     * {@code (esm/<source-id>)/<RuleName>/<FeatureName>/<index>}
     *
     * @param element the element to derive ID for
     * @param xmiResource the XMI resource
     * @return the derived ID, or null if no ancestor with structured ID exists
     */
    /** Matches a containment-index path segment ({@code /<Feature>/<index>}) of a derived XMI id. */
    private static final java.util.regex.Pattern POSITIONAL_SEGMENT =
            java.util.regex.Pattern.compile("/[A-Z][A-Za-z]*/\\d+(/|$)");

    /**
     * XMI ids derived from containment positions by the last {@link #execute} call (for tests and diagnostics).
     * Should be empty: every list member must get a rule-based id.
     */
    @Getter
    private volatile List<String> lastPositionalIds = List.of();

    static boolean isPositionalId(String id) {
        int ruleIdEnd = id.indexOf(')');
        return POSITIONAL_SEGMENT.matcher(ruleIdEnd < 0 ? id : id.substring(ruleIdEnd)).find();
    }

    private String deriveStructuredIdFromAncestor(EObject element, XMIResource xmiResource) {
        // Find nearest ancestor with a structured ID (starts with "(esm/")
        EObject ancestor = element;
        java.util.List<String> pathSegments = new java.util.ArrayList<>();
        int checkedCount = 0;
        String elementName = element.eClass().getName();

        while (ancestor != null) {
            String ancestorId = xmiResource.getID(ancestor);
            checkedCount++;
            if (ancestorId != null && ancestorId.startsWith("(esm/")) {
                // Found the ancestor with structured ID
                String baseId = ancestorId;

                // Build containment path from ancestor to element
                EObject current = element;
                while (current != null && current != ancestor) {
                    EObject parent = current.eContainer();
                    if (parent != null) {
                        String featureName = getContainmentName(parent, current);
                        pathSegments.add(0, featureName);
                    }
                    current = parent;
                }

                // If we have path segments, append them to base ID
                if (!pathSegments.isEmpty()) {
                    String result = baseId + "/" + String.join("/", pathSegments);
                    log.debug("Derived ID for {}: {} (ancestor: {}, path: {})",
                            elementName, result, ancestor.eClass().getName(), pathSegments);
                    return result;
                }
                log.debug("Element {} has ancestor with ID but no path segments", elementName);
                return baseId;
            }
            ancestor = ancestor.eContainer();
        }

        log.debug("No ancestor with (esm/ ID found for {} (checked {} ancestors)", elementName, checkedCount);
        return null;
    }

    /**
     * Get the containment reference name for a child element.
     * Returns the capitalized feature name (e.g., "input" -> "Input").
     */
    private String getContainmentName(EObject parent, EObject child) {
        for (org.eclipse.emf.ecore.EStructuralFeature feature : parent.eClass().getEAllContainments()) {
            Object value = parent.eGet(feature);
            if (value == child) {
                return capitalize(feature.getName());
            }
            if (value instanceof java.util.Collection) {
                java.util.Collection<?> collection = (java.util.Collection<?>) value;
                if (collection.contains(child)) {
                    // For collections, include index or type to disambiguate
                    int index = 0;
                    for (Object item : collection) {
                        if (item == child) {
                            // Use feature name + index for lists (e.g., "Faults/0")
                            return capitalize(feature.getName()) + "/" + index;
                        }
                        index++;
                    }
                }
            }
        }
        // Fallback to type name
        return child.eClass().getName();
    }

    /**
     * Capitalize the first letter of a string.
     */
    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }
}
