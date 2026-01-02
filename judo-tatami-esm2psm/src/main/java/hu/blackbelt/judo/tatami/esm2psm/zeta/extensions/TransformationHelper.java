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

import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.*;

/**
 * Helper methods for the ESM to PSM Zeta transformation.
 */
public final class TransformationHelper {

    private TransformationHelper() {
        // Utility class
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
     * Uses ctx.create() instead of ctx.createTarget() to avoid adding the element
     * directly to the resource root. Elements should only be added to their containment
     * references.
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

        // Use create() instead of createTarget() to avoid cache pollution where the framework
        // might return an existing object based on type hierarchy.
        T target = ctx.create(targetType);

        // Set name and documentation directly (since executeParentRule doesn't work with caching)
        if (source instanceof NamedElement && target instanceof hu.blackbelt.judo.meta.psm.namespace.NamedElement) {
            NamedElement srcNamed = (NamedElement) source;
            hu.blackbelt.judo.meta.psm.namespace.NamedElement tgtNamed =
                    (hu.blackbelt.judo.meta.psm.namespace.NamedElement) target;
            tgtNamed.setName(srcNamed.getName());
            tgtNamed.setDocumentation(srcNamed.getDocumentation());
        }

        // Pre-register for all parent rules
        for (String ruleName : parentRuleNames) {
            ctx.getElementResolutionCache().addMapping(source, ruleName, target, false);
        }

        return target;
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
        // Use create() instead of createTarget() to avoid cache pollution where the framework
        // might return an existing object based on type hierarchy (e.g., MappedActorType for
        // MappedTransferObjectType lookups since MappedActorType extends MappedTransferObjectType).
        T target = ctx.create(targetType);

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
        // Use create() instead of createTarget() to avoid cache pollution
        T target = ctx.create(targetType);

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
