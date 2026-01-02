package hu.blackbelt.judo.tatami.esm2psm.zeta.rules;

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

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmModelExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmNamespaceElementExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmPackageExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper;
import hu.blackbelt.judo.zeta.annotation.*;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.*;
import static hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper.setElementId;

/**
 * Zeta transformation rules for ESM namespace elements (Model, Package).
 *
 * <p>ETL Source: transformations/psm/modules/namespace/namespace.etl</p>
 */
@TransformationContext(
    source = NamedElement.class,
    target = hu.blackbelt.judo.meta.psm.namespace.NamedElement.class
)
public class NamespaceRules {

    private static final Logger LOG = LoggerFactory.getLogger(NamespaceRules.class);

    public NamespaceRules() {
        // Required by Zeta framework
    }

    /**
     * Abstract rule for NamedElement base properties.
     * Maps name and documentation from ESM to PSM.
     *
     * Note: This abstract rule expects the target to be pre-cached by the concrete rule.
     * Concrete rules should create the target and register it in the cache before calling executeParentRule().
     */
    @TransformRule(
        name = CREATE_NAMED_ELEMENT,
        description = "Abstract base transformation for NamedElement"
    )
    @Abstract
    public TransformFunction<NamedElement, hu.blackbelt.judo.meta.psm.namespace.NamedElement> createNamedElement() {
        return (source, ctx) -> {
            // Abstract rule - look up target from cache (concrete rules pre-register their targets)
            return ctx.getElementResolutionCache().getByRule(source, CREATE_NAMED_ELEMENT);
        };
    }

    /**
     * Abstract rule for NamespaceElement.
     * Extends CreateNamedElement and adds the element to parent namespace.
     *
     * Note: This abstract rule expects the target to be pre-cached by the concrete rule.
     */
    @TransformRule(
        name = CREATE_NAMESPACE_ELEMENT,
        description = "Abstract transformation for NamespaceElement - adds to parent namespace"
    )
    @Abstract
    @Extends(CREATE_NAMED_ELEMENT)
    public TransformFunction<NamespaceElement, hu.blackbelt.judo.meta.psm.namespace.NamespaceElement> createNamespaceElement() {
        return (source, ctx) -> {
            // Abstract rule - look up target from cache (concrete rules pre-register their targets)
            return ctx.getElementResolutionCache().getByRule(source, CREATE_NAMESPACE_ELEMENT);
        };
    }

    /**
     * Transform ESM Model to PSM Model.
     * Sets id and version properties.
     */
    @TransformRule(
        name = CREATE_MODEL,
        description = "Transform ESM Model to PSM Model"
    )
    @Transform(type = Model.class)
    @Primary
    @Extends(CREATE_NAMED_ELEMENT)
    @Guard(method = "isModel")
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.namespace.Model> createModel() {
        return (source, ctx) -> {
            // Create concrete target (createTarget no longer adds to resource automatically)
            hu.blackbelt.judo.meta.psm.namespace.Model target =
                    ctx.createTarget(hu.blackbelt.judo.meta.psm.namespace.Model.class);

            // Add to resource explicitly (Model is a root element)
            ctx.addToResource(target);

            // Pre-register in cache for parent rules to find
            ctx.getElementResolutionCache().addMapping(source, CREATE_MODEL, target, false);
            ctx.getElementResolutionCache().addMapping(source, CREATE_NAMED_ELEMENT, target, false);

            // Set name directly (parent rule pattern doesn't work with Zeta caching)
            target.setName(source.getName());
            target.setDocumentation(source.getDocumentation());
            target.setVersion(source.getVersion());

            // Set ID: (esm/<id>)/Model
            setElementId(target, source, SUFFIX_MODEL, ctx);

            LOG.debug("Created model: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM Package to PSM Package.
     * Adds to parent namespace.
     */
    @TransformRule(
        name = CREATE_PACKAGE,
        description = "Transform ESM Package to PSM Package"
    )
    @Transform(type = Package.class)
    @Primary
    @Extends(CREATE_NAMED_ELEMENT)
    @Guard(method = "isPackage")
    public TransformFunction<Package, hu.blackbelt.judo.meta.psm.namespace.Package> createPackage() {
        return (source, ctx) -> {
            // Synchronize on source to prevent parallel creation of same package
            synchronized (source) {
                // Check if already cached (another thread may have created it)
                hu.blackbelt.judo.meta.psm.namespace.Package existing =
                        ctx.getElementResolutionCache().getByRule(source, CREATE_PACKAGE);
                if (existing != null) {
                    return existing;
                }

                // Use create() instead of createTarget() to avoid adding to resource root
                // Package will be added to its parent namespace's containment reference
                hu.blackbelt.judo.meta.psm.namespace.Package target =
                        ctx.create(hu.blackbelt.judo.meta.psm.namespace.Package.class);

                // Pre-register in cache FIRST to prevent other threads from creating duplicates
                ctx.getElementResolutionCache().addMapping(source, CREATE_PACKAGE, target, false);
                ctx.getElementResolutionCache().addMapping(source, CREATE_NAMED_ELEMENT, target, false);

                // Set name directly (parent rule pattern doesn't work with Zeta caching)
                target.setName(source.getName());
                target.setDocumentation(source.getDocumentation());

                // Add to parent namespace (must be done before setting ID)
                EObject container = source.eContainer();
                if (container instanceof Model) {
                    hu.blackbelt.judo.meta.psm.namespace.Model parentModel =
                            EsmModelExtensions.getPSMEquivalent((Model) container, ctx);
                    TransformationHelper.addPackageToModel(parentModel, target);
                } else if (container instanceof Package) {
                    hu.blackbelt.judo.meta.psm.namespace.Package parentPackage =
                            EsmPackageExtensions.getPSMEquivalent((Package) container, ctx);
                    TransformationHelper.addPackageToPackage(parentPackage, target);
                }

                // Set ID: (esm/<id>)/Package (must be done after adding to containment)
                setElementId(target, source, SUFFIX_PACKAGE, ctx);

                LOG.debug("Created package: {}", target.getName());

                return target;
            }
        };
    }

    /**
     * Lazy rule to create the "_generated_navigations" root package.
     */
    @TransformRule(
        name = CREATE_GENERATED_NAVIGATION_ROOT_PACKAGE,
        description = "Create _generated_navigations root package on demand"
    )
    @Transform(type = Model.class)
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.namespace.Package> createGeneratedNavigationRootPackage() {
        return (source, ctx) -> {
            // Check cache first (fast path)
            hu.blackbelt.judo.meta.psm.namespace.Package existing =
                    ctx.getElementResolutionCache().getByRule(source, CREATE_GENERATED_NAVIGATION_ROOT_PACKAGE);
            if (existing != null) {
                return existing;
            }

            // Synchronize on source to prevent parallel duplicates (double-checked locking)
            synchronized (source) {
                // Double-check after acquiring lock
                existing = ctx.getElementResolutionCache().getByRule(source, CREATE_GENERATED_NAVIGATION_ROOT_PACKAGE);
                if (existing != null) {
                    return existing;
                }

                hu.blackbelt.judo.meta.psm.namespace.Package target =
                        ctx.create(hu.blackbelt.judo.meta.psm.namespace.Package.class);

                // Add to cache immediately
                ctx.getElementResolutionCache().addMapping(source, CREATE_GENERATED_NAVIGATION_ROOT_PACKAGE, target, false);

                target.setName("_generated_navigations");

                // Add to PSM Model
                hu.blackbelt.judo.meta.psm.namespace.Model psmModel =
                        EsmModelExtensions.getPSMEquivalent(source, ctx);
                TransformationHelper.addPackageToModel(psmModel, target);

                // Set ID
                setElementId(target, source, SUFFIX_GENERATED_NAVIGATIONS, ctx);

                LOG.debug("Created GeneratedNavigationPackage: {}", target.getName());

                return target;
            }
        };
    }

    /**
     * Lazy rule to create the "_default_transferobjecttypes" root package.
     */
    @TransformRule(
        name = CREATE_GENERATED_DEFAULT_TRANSFER_OBJECT_TYPE_ROOT_PACKAGE,
        description = "Create _default_transferobjecttypes root package on demand"
    )
    @Transform(type = Model.class)
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.namespace.Package> createGeneratedDefaultTransferObjectTypeRootPackage() {
        return (source, ctx) -> {
            // Check cache first (fast path)
            hu.blackbelt.judo.meta.psm.namespace.Package existing =
                    ctx.getElementResolutionCache().getByRule(source, CREATE_GENERATED_DEFAULT_TRANSFER_OBJECT_TYPE_ROOT_PACKAGE);
            if (existing != null) {
                return existing;
            }

            // Synchronize on source to prevent parallel duplicates (double-checked locking)
            synchronized (source) {
                // Double-check after acquiring lock
                existing = ctx.getElementResolutionCache().getByRule(source, CREATE_GENERATED_DEFAULT_TRANSFER_OBJECT_TYPE_ROOT_PACKAGE);
                if (existing != null) {
                    return existing;
                }

                hu.blackbelt.judo.meta.psm.namespace.Package target =
                        ctx.create(hu.blackbelt.judo.meta.psm.namespace.Package.class);

                // Add to cache immediately
                ctx.getElementResolutionCache().addMapping(source, CREATE_GENERATED_DEFAULT_TRANSFER_OBJECT_TYPE_ROOT_PACKAGE, target, false);

                target.setName("_default_transferobjecttypes");

                // Add to PSM Model
                hu.blackbelt.judo.meta.psm.namespace.Model psmModel =
                        EsmModelExtensions.getPSMEquivalent(source, ctx);
                TransformationHelper.addPackageToModel(psmModel, target);

                // Set ID
                setElementId(target, source, SUFFIX_DEFAULT_TRANSFER_OBJECT_TYPES, ctx);

                LOG.debug("Created DefaultTransferObjectTypePackage: {}", target.getName());

                return target;
            }
        };
    }

    /**
     * Lazy rule to create the "_extension" root package.
     */
    @TransformRule(
        name = CREATE_EXTENSION_ROOT_PACKAGE,
        description = "Create _extension root package on demand"
    )
    @Transform(type = Model.class)
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.namespace.Package> createExtensionRootPackage() {
        return (source, ctx) -> {
            // Check cache first (fast path)
            hu.blackbelt.judo.meta.psm.namespace.Package existing =
                    ctx.getElementResolutionCache().getByRule(source, CREATE_EXTENSION_ROOT_PACKAGE);
            if (existing != null) {
                return existing;
            }

            // Synchronize on source to prevent parallel duplicates (double-checked locking)
            synchronized (source) {
                // Double-check after acquiring lock
                existing = ctx.getElementResolutionCache().getByRule(source, CREATE_EXTENSION_ROOT_PACKAGE);
                if (existing != null) {
                    return existing;
                }

                hu.blackbelt.judo.meta.psm.namespace.Package target =
                        ctx.create(hu.blackbelt.judo.meta.psm.namespace.Package.class);

                // Add to cache immediately
                ctx.getElementResolutionCache().addMapping(source, CREATE_EXTENSION_ROOT_PACKAGE, target, false);

                target.setName("_extension");

                // Add to PSM Model
                hu.blackbelt.judo.meta.psm.namespace.Model psmModel =
                        EsmModelExtensions.getPSMEquivalent(source, ctx);
                TransformationHelper.addPackageToModel(psmModel, target);

                // Set ID
                setElementId(target, source, SUFFIX_EXTENSION_PACKAGE, ctx);

                LOG.debug("Created extension package: {}", target.getName());

                return target;
            }
        };
    }

    /**
     * Lazy rule to create nested default transfer object type package.
     */
    @TransformRule(
        name = CREATE_GENERATED_DEFAULT_TRANSFER_OBJECT_TYPE_PACKAGE,
        description = "Create nested default TO package on demand"
    )
    @Transform(type = Package.class)
    @Lazy
    public TransformFunction<Package, hu.blackbelt.judo.meta.psm.namespace.Package> createGeneratedDefaultTransferObjectTypePackage() {
        return (source, ctx) -> {
            // Check cache first (fast path)
            hu.blackbelt.judo.meta.psm.namespace.Package existing =
                    ctx.getElementResolutionCache().getByRule(source, CREATE_GENERATED_DEFAULT_TRANSFER_OBJECT_TYPE_PACKAGE);
            if (existing != null) {
                return existing;
            }

            // Synchronize on source to prevent parallel duplicates (double-checked locking)
            synchronized (source) {
                // Double-check after acquiring lock
                existing = ctx.getElementResolutionCache().getByRule(source, CREATE_GENERATED_DEFAULT_TRANSFER_OBJECT_TYPE_PACKAGE);
                if (existing != null) {
                    return existing;
                }

                hu.blackbelt.judo.meta.psm.namespace.Package target =
                        ctx.create(hu.blackbelt.judo.meta.psm.namespace.Package.class);

                // Add to cache immediately
                ctx.getElementResolutionCache().addMapping(source, CREATE_GENERATED_DEFAULT_TRANSFER_OBJECT_TYPE_PACKAGE, target, false);

                target.setName(source.getName());

                // Add to parent's default TO namespace
                hu.blackbelt.judo.meta.psm.namespace.Package parentPackage =
                        EsmPackageExtensions.getParentPSMGeneratedDefaultTONamespace(source, ctx);
                TransformationHelper.addPackageToPackage(parentPackage, target);

                // Set ID
                setElementId(target, source, SUFFIX_DEFAULT_TRANSFER_OBJECT_TYPE_PACKAGE, ctx);

                LOG.debug("Created Generated Package for DefaultTransferObjectType: {}", target.getName());

                return target;
            }
        };
    }

    /**
     * Lazy rule to create nested extension package.
     */
    @TransformRule(
        name = CREATE_EXTENSION_PACKAGE,
        description = "Create nested extension package on demand"
    )
    @Transform(type = Package.class)
    @Lazy
    public TransformFunction<Package, hu.blackbelt.judo.meta.psm.namespace.Package> createExtensionPackage() {
        return (source, ctx) -> {
            // Check cache first (fast path)
            hu.blackbelt.judo.meta.psm.namespace.Package existing =
                    ctx.getElementResolutionCache().getByRule(source, CREATE_EXTENSION_PACKAGE);
            if (existing != null) {
                return existing;
            }

            // Synchronize on source to prevent parallel duplicates (double-checked locking)
            synchronized (source) {
                // Double-check after acquiring lock
                existing = ctx.getElementResolutionCache().getByRule(source, CREATE_EXTENSION_PACKAGE);
                if (existing != null) {
                    return existing;
                }

                hu.blackbelt.judo.meta.psm.namespace.Package target =
                        ctx.create(hu.blackbelt.judo.meta.psm.namespace.Package.class);

                // Add to cache immediately
                ctx.getElementResolutionCache().addMapping(source, CREATE_EXTENSION_PACKAGE, target, false);

                target.setName(source.getName());

                // Add to parent's extension namespace
                hu.blackbelt.judo.meta.psm.namespace.Package parentPackage =
                        EsmPackageExtensions.getParentPSMExtensionNamespace(source, ctx);
                TransformationHelper.addPackageToPackage(parentPackage, target);

                // Set ID
                setElementId(target, source, SUFFIX_EXTENSION_PACKAGE, ctx);

                LOG.debug("Created extension package: {}", target.getName());

                return target;
            }
        };
    }

    // ==================== Guard Methods ====================

    public boolean isModel(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof Model;
    }

    public boolean isPackage(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof Package;
    }
}
