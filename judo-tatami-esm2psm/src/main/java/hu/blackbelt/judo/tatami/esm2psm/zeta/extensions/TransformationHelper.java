package hu.blackbelt.judo.tatami.esm2psm.zeta.extensions;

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

import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMLResource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.*;

/**
 * Helper methods for the ESM to PSM Zeta transformation.
 *
 * <h2>XMI ID Generation - Edge Cases and Requirements</h2>
 *
 * <p>The Zeta framework's auto-ID generation produces <b>containment-based paths</b> rather than
 * ETL-compatible rule-based suffixes. For compatibility with Epsilon ETL transformation traces,
 * explicit {@code setElementId()} calls are required.</p>
 *
 * <h3>When setElementId() is REQUIRED:</h3>
 * <ol>
 *   <li><b>All transformation rule targets</b> - Every element created by a transformation rule
 *       must have its ID explicitly set using {@code setElementId(target, source, SUFFIX_*, ctx)}
 *       to produce ETL-compatible IDs in the format {@code (esm/<source-id>)/<RuleSuffix>}.</li>
 *   <li><b>Lazy rule results</b> - Elements created by {@code @Lazy} rules (e.g., extension packages,
 *       generated navigation packages) need explicit IDs since they're created on-demand.</li>
 *   <li><b>Elements created with ctx.create()</b> - These don't get automatic IDs; they get
 *       derived containment-based IDs like {@code parentId/FeatureName/index} during
 *       {@code applyPendingIdsRecursively()} if not set explicitly.</li>
 * </ol>
 *
 * <h3>When setElementId() is NOT required (fallback derivation applies):</h3>
 * <ol>
 *   <li><b>Deeply nested child elements</b> - Elements like Cardinality, Parameter.input/output,
 *       BoundTransferOperation.faults that are contained within a parent with an explicit ID.
 *       These get IDs derived as: {@code parentId + "/" + CapitalizedFeatureName + "/" + index}.
 *       Example: {@code (esm/_abc)/BoundOperation/Faults/0}</li>
 *   <li><b>Expression and LogicalExpression sub-elements</b> - Contained expressions that don't
 *       need trace compatibility.</li>
 * </ol>
 *
 * <h3>ID Format Comparison:</h3>
 * <table border="1">
 *   <tr><th>Method</th><th>ID Format</th><th>Example</th></tr>
 *   <tr><td>ETL (expected)</td><td>{@code (esm/<source-id>)/<RuleSuffix>}</td><td>{@code (esm/_abc123)/EntityType}</td></tr>
 *   <tr><td>Zeta auto-derivation</td><td>{@code parentId/<FeatureName>/<index>}</td><td>{@code _xyz/Elements/0}</td></tr>
 *   <tr><td>setElementId()</td><td>{@code (esm/<source-id>)/<suffix>}</td><td>{@code (esm/_abc123)/EntityType}</td></tr>
 * </table>
 *
 * <h3>Why ETL-Compatible IDs Matter:</h3>
 * <ul>
 *   <li><b>TransformationTrace</b> - Stores source→target mappings using XMI IDs as lookup keys.
 *       Exact ID matches are required for trace resolution during incremental transformations.</li>
 *   <li><b>Model comparison</b> - ETL and Zeta outputs can be compared for equivalence testing
 *       only if IDs match exactly.</li>
 *   <li><b>Downstream transformations</b> - PSM→ASM and other transformations may rely on
 *       predictable ID formats for element lookups.</li>
 * </ul>
 *
 * @see #setElementId(EObject, EObject, String, TransformationContext)
 * @see #setNestedElementId(EObject, EObject, String, String, TransformationContext)
 */
public final class TransformationHelper {

    private TransformationHelper() {
        // Utility class
    }

    // ==================== Compound ID Normalization ====================

    /**
     * Normalizes a compound OperationBody implementation ID so it is order-independent.
     *
     * <p>When an OperationBody is inherited through multiple subclass levels, the resulting
     * compound ID depends on which parent TO is processed first (e.g. ETL vs Zeta ordering).
     * This method collects all paren-wrapped segments, adds the new subClassId, sorts them
     * alphabetically, and joins them — producing the same ID regardless of traversal order.</p>
     *
     * <p>Example: {@code normalizeCompoundImplId("((A)/D)_((B)/D)", "(C)/D")}
     * → {@code "((A)/D)_((B)/D)_((C)/D)"} (sorted)</p>
     *
     * <p>Called by EOL via {@code Native("hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper")}.</p>
     *
     * @param baseId the current compound ID (may itself be a flat normalized ID from a previous copy)
     * @param subClassId the ID of the subclass being copied to (not yet paren-wrapped)
     * @return the normalized compound ID with all segments sorted
     */
    public static String normalizeCompoundImplId(String baseId, String subClassId) {
        List<String> rawSegments = splitCompoundId(baseId);
        List<String> segments = new ArrayList<>();
        for (String seg : rawSegments) {
            segments.add(seg.startsWith("(") && seg.endsWith(")") ? seg : "(" + seg + ")");
        }
        segments.add("(" + subClassId + ")");
        segments.sort(Comparator.naturalOrder());
        return String.join("_", segments);
    }

    /**
     * Splits a compound ID into its top-level paren-wrapped segments.
     * The delimiter is {@code _(} at depth 0 (underscore immediately before an opening paren at
     * the top level). A simple ID like {@code (esm/_abc)/OperationBody} is a single segment.
     */
    static List<String> splitCompoundId(String id) {
        List<String> segments = new ArrayList<>();
        int start = 0;
        int depth = 0;
        for (int i = 0; i < id.length(); i++) {
            char ch = id.charAt(i);
            if (ch == '(') {
                depth++;
            } else if (ch == ')') {
                depth--;
            } else if (ch == '_' && depth == 0 && i + 1 < id.length() && id.charAt(i + 1) == '(') {
                segments.add(id.substring(start, i));
                start = i + 1;
            }
        }
        segments.add(id.substring(start));
        return segments;
    }

    // ==================== ID Handling ====================

    /**
     * Gets the ESM ID of an EObject.
     * Uses EcoreUtil.getIdentification() which returns the XMI ID or URI fragment.
     *
     * @param obj the source EObject
     * @return the ID string
     */
    public static String getEsmId(EObject obj) {
        if (obj == null) {
            return "null";
        }
        Resource resource = obj.eResource();
        if (resource instanceof XMLResource) {
            String id = ((XMLResource) resource).getID(obj);
            if (id != null && !id.isEmpty()) {
                return id;
            }
        }
        // Fallback to EcoreUtil
        return EcoreUtil.getIdentification(obj);
    }

    /**
     * Sets the XMI ID on a target element using the ETL pattern.
     * Pattern: "(esm/<source-id>)/<suffix>"
     *
     * <p>This version stores the ID in the TransformationContext's pendingXmiIds
     * so it can be applied later even if the element isn't yet in a resource.</p>
     *
     * @param target the target PSM element
     * @param source the source ESM element
     * @param suffix the ID suffix (e.g., "Model", "Package", "EntityType")
     * @param ctx the transformation context (for storing pending IDs)
     */
    public static void setElementId(EObject target, EObject source, String suffix,
                                     hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = "(esm/" + getEsmId(source) + ")/" + suffix;
        if (ctx != null) {
            ctx.setElementId(target, id);
        } else {
            setXmiId(target, id);
        }
    }

    /**
     * Sets the XMI ID on a target element using the ETL pattern.
     * Pattern: "(esm/<source-id>)/<suffix>"
     *
     * <p>Note: This legacy version directly sets on XMLResource and may fail if
     * the element isn't yet in a resource. Prefer the version with TransformationContext.</p>
     *
     * @param target the target PSM element
     * @param source the source ESM element
     * @param suffix the ID suffix (e.g., "Model", "Package", "EntityType")
     */
    public static void setElementId(EObject target, EObject source, String suffix) {
        String id = "(esm/" + getEsmId(source) + ")/" + suffix;
        setXmiId(target, id);
    }

    /**
     * Sets the XMI ID on a target element with a nested path.
     * Pattern: "(esm/<source-id>)/<parent-suffix>/<child-suffix>"
     *
     * @param target the target PSM element
     * @param source the source ESM element
     * @param parentSuffix the parent element suffix
     * @param childSuffix the child element suffix
     * @param ctx the transformation context (for storing pending IDs)
     */
    public static void setNestedElementId(EObject target, EObject source, String parentSuffix, String childSuffix,
                                           hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = "(esm/" + getEsmId(source) + ")/" + parentSuffix + "/" + childSuffix;
        if (ctx != null) {
            ctx.setElementId(target, id);
        } else {
            setXmiId(target, id);
        }
    }

    /**
     * Sets the XMI ID on a target element with a nested path.
     * Pattern: "(esm/<source-id>)/<parent-suffix>/<child-suffix>"
     *
     * <p>Note: This legacy version directly sets on XMLResource and may fail if
     * the element isn't yet in a resource. Prefer the version with TransformationContext.</p>
     *
     * @param target the target PSM element
     * @param source the source ESM element
     * @param parentSuffix the parent element suffix
     * @param childSuffix the child element suffix
     */
    public static void setNestedElementId(EObject target, EObject source, String parentSuffix, String childSuffix) {
        String id = "(esm/" + getEsmId(source) + ")/" + parentSuffix + "/" + childSuffix;
        setXmiId(target, id);
    }

    /**
     * Sets the XMI ID on a target element with a discriminated pattern.
     * Pattern: "(esm/<source-id>)/<rule-name>/(discriminator_<source-id>)"
     *
     * <p>This matches the ETL equivalentDiscriminated() pattern used for
     * parameter transformations where the same rule may be applied multiple
     * times to different source elements.</p>
     *
     * @param target the target PSM element
     * @param source the source ESM element
     * @param ruleName the rule name (e.g., "CreateInstanceTransferOperationParameter")
     * @param ctx the transformation context (for storing pending IDs)
     */
    public static void setDiscriminatedElementId(EObject target, EObject source, String ruleName,
                                                   hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String sourceId = getEsmId(source);
        // ETL pattern uses slash before the ID: (discriminator/_xxx)
        String id = "(esm/" + sourceId + ")/" + ruleName + "/(discriminator/" + sourceId + ")";
        if (ctx != null) {
            ctx.setElementId(target, id);
        } else {
            setXmiId(target, id);
        }
    }

    /**
     * Sets the raw XMI ID on an element using the TransformationContext.
     *
     * <p>This version stores the ID in pendingXmiIds for later application.</p>
     *
     * @param element the element
     * @param id the XMI ID to set
     * @param ctx the transformation context
     */
    public static void setXmiId(EObject element, String id,
                                 hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (element == null || id == null) {
            return;
        }
        if (ctx != null) {
            ctx.setElementId(element, id);
        } else {
            setXmiId(element, id);
        }
    }

    /**
     * Sets the raw XMI ID on an element.
     *
     * <p>Note: This legacy version directly sets on XMLResource and may fail if
     * the element isn't yet in a resource. Prefer the version with TransformationContext.</p>
     *
     * @param element the element
     * @param id the XMI ID to set
     */
    public static void setXmiId(EObject element, String id) {
        if (element == null || id == null) {
            return;
        }
        Resource resource = element.eResource();
        if (resource instanceof XMLResource) {
            ((XMLResource) resource).setID(element, id);
        }
    }

    /**
     * Creates a target element and pre-registers it in the cache for parent rules.
     * This is needed because abstract parent rules (CreateNamedElement, CreateNamespaceElement)
     * cannot create targets themselves (their target types are abstract interfaces).
     *
     * Uses ctx.create() to avoid adding the element directly to the resource root.
     * Elements should only be added to their containment references.
     * Sets structured XMI ID for ETL compatibility: (esm/<source-id>)/<rule-suffix>.
     *
     * <p><b>Note:</b> This method derives the rule name from the target type's simple name.
     * For ETL-compatible IDs, prefer using {@link #createAndRegisterWithRuleName} with explicit rule name.
     *
     * @param source the source element
     * @param ctx the transformation context
     * @param targetType the concrete target type to create
     * @param parentRuleNames the parent rule names to pre-register for
     * @param <T> the target type
     * @return the created target element
     */
    @SuppressWarnings("unchecked")
    public static <T extends EObject> T createAndRegister(
            EObject source,
            TransformationContext ctx,
            Class<T> targetType,
            String... parentRuleNames) {
        // Use target type simple name as the rule name for XMI ID
        String ruleName = targetType.getSimpleName();
        return createAndRegisterWithRuleName(source, ctx, targetType, ruleName, parentRuleNames);
    }

    /**
     * Creates a target element with the specified rule name and pre-registers it in the cache for parent rules.
     * This is needed because abstract parent rules (CreateNamedElement, CreateNamespaceElement)
     * cannot create targets themselves (their target types are abstract interfaces).
     *
     * Uses ctx.create() to avoid adding the element directly to the resource root.
     * Elements should only be added to their containment references.
     * Sets structured XMI ID for ETL compatibility: (esm/<source-id>)/<rule-suffix>.
     *
     * @param source the source element
     * @param ctx the transformation context
     * @param targetType the concrete target type to create
     * @param actualRuleName the actual rule name that creates this element (for XMI ID)
     * @param parentRuleNames the parent rule names to pre-register for
     * @param <T> the target type
     * @return the created target element
     */
    @SuppressWarnings("unchecked")
    public static <T extends EObject> T createAndRegisterWithRuleName(
            EObject source,
            TransformationContext ctx,
            Class<T> targetType,
            String actualRuleName,
            String... parentRuleNames) {

        // Check if already created (fast path for parallel execution)
        EObject existing = ctx.getElementResolutionCache().getByRule(source, actualRuleName);
        if (existing != null && targetType.isInstance(existing)) {
            return targetType.cast(existing);
        }

        // Synchronize on source to prevent parallel duplicates (double-checked locking)
        synchronized (source) {
            // Double-check after acquiring lock
            existing = ctx.getElementResolutionCache().getByRule(source, actualRuleName);
            if (existing != null && targetType.isInstance(existing)) {
                return targetType.cast(existing);
            }

            // Use createTarget() so that @Extends inheritance works correctly.
            // When in inheritance mode, createTarget() returns the pre-created target
            // from the framework's executeWithInheritance(), preventing XMI ID collisions
            // where two different objects get the same ID.
            T target = ctx.createTarget(targetType);

            // Register under the actual rule name immediately (so ctx.equivalent finds it)
            ctx.getElementResolutionCache().addMapping(source, actualRuleName, target, false);

            // Set structured XMI ID for ETL compatibility
            if (source instanceof NamedElement) {
                String sourceId = getEsmId(source);
                String xmiId = "(esm/" + sourceId + ")/" + actualRuleName;
                ctx.setElementId(target, xmiId);
            }

            // Set name and documentation directly
            if (source instanceof NamedElement && target instanceof hu.blackbelt.judo.meta.psm.namespace.NamedElement) {
                NamedElement srcNamed = (NamedElement) source;
                hu.blackbelt.judo.meta.psm.namespace.NamedElement tgtNamed =
                        (hu.blackbelt.judo.meta.psm.namespace.NamedElement) target;
                tgtNamed.setName(srcNamed.getName());
                tgtNamed.setDocumentation(srcNamed.getDocumentation());
            }

            // Pre-register for all parent rules
            for (String ruleName : parentRuleNames) {
                if (!ruleName.equals(actualRuleName)) {
                    ctx.getElementResolutionCache().addMapping(source, ruleName, target, false);
                }
            }

            return target;
        }
    }

    /**
     * Creates a target element with its XMI ID set atomically using the standard suffix pattern.
     * Delegates to {@code ctx.createTarget(type, id)} which sets the ID at creation time,
     * eliminating the race window that exists when using separate {@code createTarget()} +
     * {@code setElementId()} calls.
     *
     * @param ctx the transformation context
     * @param targetType the target type to create
     * @param source the source ESM element (for ID generation)
     * @param suffix the ID suffix (e.g., "EntityType")
     * @param <T> the target type
     * @return the created target element with ID set to {@code (esm/<source-id>)/<suffix>}
     */
    public static <T extends EObject> T createTargetWithId(
            TransformationContext ctx, Class<T> targetType, EObject source, String suffix) {
        String id = "(esm/" + getEsmId(source) + ")/" + suffix;
        return ctx.createTarget(targetType, id);
    }

    /**
     * Creates a target element with its XMI ID set atomically to the given raw string.
     * Delegates to {@code ctx.createTarget(type, rawId)} which sets the ID at creation time,
     * eliminating the race window that exists when using separate {@code createTarget()} +
     * {@code setElementId()} calls.
     *
     * @param ctx the transformation context
     * @param targetType the target type to create
     * @param rawId the complete XMI ID string to assign
     * @param <T> the target type
     * @return the created target element with ID set to {@code rawId}
     */
    public static <T extends EObject> T createTargetWithRawId(
            TransformationContext ctx, Class<T> targetType, String rawId) {
        return ctx.createTarget(targetType, rawId);
    }

    /**
     * Creates a target that extends CreateNamespaceElement (which extends CreateNamedElement).
     * Sets name, documentation and adds to parent namespace.
     *
     * <p>Uses ctx.create() instead of ctx.createTarget() to avoid cache pollution issues
     * where ctx.createTarget() might return an existing cached object based on type hierarchy.</p>
     *
     * @param source the source element (must be a NamespaceElement)
     * @param ctx the transformation context
     * @param targetType the concrete target type to create
     * @param <T> the target type
     * @return the created target element
     */
    @SuppressWarnings("unchecked")
    public static <T extends EObject> T createForNamespaceElement(
            EObject source,
            TransformationContext ctx,
            Class<T> targetType) {
        // Use createTarget() for automatic structured ID generation: (esm/<source-id>)/<rule-suffix>
        T target = ctx.createTarget(targetType);

        // Set name and documentation directly (since executeParentRule doesn't work with caching)
        if (source instanceof NamedElement && target instanceof hu.blackbelt.judo.meta.psm.namespace.NamedElement) {
            NamedElement srcNamed = (NamedElement) source;
            hu.blackbelt.judo.meta.psm.namespace.NamedElement tgtNamed =
                    (hu.blackbelt.judo.meta.psm.namespace.NamedElement) target;
            tgtNamed.setName(srcNamed.getName());
            tgtNamed.setDocumentation(srcNamed.getDocumentation());
        }

        // Add to parent namespace with synchronization to prevent race conditions
        if (source instanceof NamespaceElement && target instanceof hu.blackbelt.judo.meta.psm.namespace.NamespaceElement) {
            hu.blackbelt.judo.meta.psm.namespace.Namespace parentNamespace =
                    EsmNamespaceElementExtensions.getParentPSMNamespace((NamespaceElement) source, ctx);
            addToNamespace(parentNamespace, (hu.blackbelt.judo.meta.psm.namespace.NamespaceElement) target);
        }

        return target;
    }

    /**
     * Creates a target that extends CreateNamedElement.
     * Sets name and documentation directly.
     *
     * <p>Uses ctx.create() instead of ctx.createTarget() to avoid cache pollution issues.</p>
     *
     * @param source the source element (must be a NamedElement)
     * @param ctx the transformation context
     * @param targetType the concrete target type to create
     * @param <T> the target type
     * @return the created target element
     */
    @SuppressWarnings("unchecked")
    public static <T extends EObject> T createForNamedElement(
            EObject source,
            TransformationContext ctx,
            Class<T> targetType) {
        // Use createTarget() for automatic structured ID generation: (esm/<source-id>)/<rule-suffix>
        T target = ctx.createTarget(targetType);

        // Set name and documentation directly (since executeParentRule doesn't work with caching)
        if (source instanceof NamedElement && target instanceof hu.blackbelt.judo.meta.psm.namespace.NamedElement) {
            NamedElement srcNamed = (NamedElement) source;
            hu.blackbelt.judo.meta.psm.namespace.NamedElement tgtNamed =
                    (hu.blackbelt.judo.meta.psm.namespace.NamedElement) target;
            tgtNamed.setName(srcNamed.getName());
            tgtNamed.setDocumentation(srcNamed.getDocumentation());
        }

        return target;
    }

    // ==================== Thread-Safe Collection Operations ====================

    /**
     * Thread-safe add to an EMF EList.
     * EMF ELists are not thread-safe, so concurrent adds from parallel transformation
     * threads can cause ArrayIndexOutOfBoundsException.
     *
     * @param list the target list
     * @param element the element to add
     * @param <T> the element type
     */
    public static <T> void synchronizedAdd(EList<T> list, T element) {
        if (list != null && element != null) {
            synchronized (list) {
                list.add(element);
            }
        }
    }

    /**
     * Thread-safe add of a NamespaceElement to a Package's elements.
     * This is the most common case for extension package operations.
     *
     * @param pkg the target package
     * @param element the element to add
     */
    public static void addToPackage(hu.blackbelt.judo.meta.psm.namespace.Package pkg,
                                     hu.blackbelt.judo.meta.psm.namespace.NamespaceElement element) {
        if (pkg != null && element != null) {
            synchronized (pkg.getElements()) {
                pkg.getElements().add(element);
            }
        }
    }

    /**
     * Thread-safe add of a NamespaceElement to a Namespace's elements.
     *
     * @param namespace the target namespace
     * @param element the element to add
     */
    public static void addToNamespace(hu.blackbelt.judo.meta.psm.namespace.Namespace namespace,
                                       hu.blackbelt.judo.meta.psm.namespace.NamespaceElement element) {
        if (namespace != null && element != null) {
            synchronized (namespace.getElements()) {
                namespace.getElements().add(element);
            }
        }
    }

    /**
     * Thread-safe add of a Package to a Model's packages.
     *
     * @param model the target model
     * @param pkg the package to add
     */
    public static void addPackageToModel(hu.blackbelt.judo.meta.psm.namespace.Model model,
                                          hu.blackbelt.judo.meta.psm.namespace.Package pkg) {
        if (model != null && pkg != null) {
            synchronized (model.getPackages()) {
                model.getPackages().add(pkg);
            }
        }
    }

    /**
     * Thread-safe add of a Package to another Package's sub-packages.
     *
     * @param parent the parent package
     * @param child the child package to add
     */
    public static void addPackageToPackage(hu.blackbelt.judo.meta.psm.namespace.Package parent,
                                            hu.blackbelt.judo.meta.psm.namespace.Package child) {
        if (parent != null && child != null) {
            synchronized (parent.getPackages()) {
                parent.getPackages().add(child);
            }
        }
    }

    /**
     * Thread-safe add of a BoundOperation to an EntityType's operations.
     *
     * @param entity the target entity
     * @param operation the operation to add
     */
    public static void addOperationToEntity(hu.blackbelt.judo.meta.psm.data.EntityType entity,
                                             hu.blackbelt.judo.meta.psm.data.BoundOperation operation) {
        if (entity != null && operation != null) {
            synchronized (entity.getOperations()) {
                entity.getOperations().add(operation);
            }
        }
    }

    /**
     * Thread-safe add of a TransferOperation to a TransferObjectType's operations.
     *
     * @param transferObject the target transfer object type
     * @param operation the operation to add
     */
    public static void addOperationToTransferObject(hu.blackbelt.judo.meta.psm.service.TransferObjectType transferObject,
                                                     hu.blackbelt.judo.meta.psm.service.TransferOperation operation) {
        if (transferObject != null && operation != null) {
            synchronized (transferObject.getOperations()) {
                transferObject.getOperations().add(operation);
            }
        }
    }

    /**
     * Thread-safe add of a TransferOperation to an ActorType's operations.
     *
     * @param actor the target actor type
     * @param operation the operation to add
     */
    public static void addOperationToActor(hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType actor,
                                            hu.blackbelt.judo.meta.psm.service.TransferOperation operation) {
        if (actor != null && operation != null) {
            synchronized (actor.getOperations()) {
                actor.getOperations().add(operation);
            }
        }
    }
}
