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
import static hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper.*;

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
     * <p>ETL equivalent:</p>
     * <pre>
     * {@literal @}abstract
     * rule CreateNamedElement
     *   transform s : ESM!NamedElement
     *   to t : JUDOPSM!NamedElement {
     *     t.name = s.name;
     *     t.documentation = s.documentation;
     * }
     * </pre>
     */
    @TransformRule(
        name = CREATE_NAMED_ELEMENT,
        description = "Abstract base transformation for NamedElement"
    )
    @Abstract
    public TransformFunction<NamedElement, hu.blackbelt.judo.meta.psm.namespace.NamedElement> createNamedElement() {
        return (source, ctx) -> {
            // Abstract rule - look up target from cache (concrete rules pre-register their targets)
            // This pattern is required because executeParentRule doesn't pass the target instance
            // to the TransformFunction - we only have access to source and ctx
            return ctx.getElementResolutionCache().getByRule(source, CREATE_NAMED_ELEMENT);
        };
    }

    /**
     * Abstract rule for NamespaceElement.
     * Extends CreateNamedElement and adds the element to parent namespace.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * {@literal @}abstract
     * rule CreateNamespaceElement
     *   transform s : ESM!NamespaceElement
     *   to t : JUDOPSM!NamespaceElement
     *   extends CreateNamedElement {
     *     s.eContainer.getPSMEquivalent().elements.add(t);
     * }
     * </pre>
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
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateModel
     *   transform s : ESM!Model
     *   to t : JUDOPSM!Model
     *   extends CreateNamedElement {
     *     t.setId("(esm/" + s.getId() + ")/Model");
     *     t.version = s.version;
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_MODEL,
        description = "Transform ESM Model to PSM Model"
    )
    @Transform(type = Model.class)
    @Extends(CREATE_NAMED_ELEMENT)
    @Guard(method = "isModel")
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.namespace.Model> createModel() {
        return (source, ctx) -> {
            // Create target, set name/docs (NamedElement properties)
            hu.blackbelt.judo.meta.psm.namespace.Model target =
                    createForNamedElement(source, ctx, hu.blackbelt.judo.meta.psm.namespace.Model.class);

            // Set ETL-compatible XMI ID: (esm/<source-id>)/Model
            ctx.setElementId(target, "(esm/" + getEsmId(source) + ")/Model");

            // Add to resource explicitly (Model is a root element)
            ctx.addToResource(target);

            // Set model-specific properties
            target.setVersion(source.getVersion());

            LOG.debug("Created model: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM Package to PSM Package.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreatePackage
     *   transform s : ESM!Package
     *   to t : JUDOPSM!Package
     *   extends CreateNamedElement {
     *     t.setId("(esm/" + s.getId() + ")/Package");
     *     s.eContainer.getPSMEquivalent().packages.add(t);
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_PACKAGE,
        description = "Transform ESM Package to PSM Package"
    )
    @Transform(type = Package.class)
    @Extends(CREATE_NAMED_ELEMENT)
    @Guard(method = "isPackage")
    public TransformFunction<Package, hu.blackbelt.judo.meta.psm.namespace.Package> createPackage() {
        return (source, ctx) -> {
            // Create target, set name/docs (NamedElement properties)
            hu.blackbelt.judo.meta.psm.namespace.Package target =
                    createForNamedElement(source, ctx, hu.blackbelt.judo.meta.psm.namespace.Package.class);

            // Set ETL-compatible XMI ID: (esm/<source-id>)/Package
            ctx.setElementId(target, "(esm/" + getEsmId(source) + ")/Package");

            // Add to parent namespace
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

            LOG.debug("Created package: {}", target.getName());

            return target;
        };
    }

    /**
     * Lazy rule to create the "_generated_navigations" root package.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * {@literal @}lazy
     * rule CreateGeneratedNavigationRootPackage
     *   transform s : ESM!Model
     *   to t: JUDOPSM!Package {
     *     t.setId("(esm/" + s.getId() + ")/_generated_navigations");
     *     t.name = "_generated_navigations";
     *     s.equivalent("CreateModel").packages.add(t);
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_GENERATED_NAVIGATIONS,
        description = "Create _generated_navigations root package on demand"
    )
    @Transform(type = Model.class)
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.namespace.Package> createGeneratedNavigationRootPackage() {
        return (source, ctx) -> {
            // @Lazy rules are idempotent - framework handles caching
            hu.blackbelt.judo.meta.psm.namespace.Package target =
                    ctx.createTarget(hu.blackbelt.judo.meta.psm.namespace.Package.class);

            // Set ETL-compatible XMI ID: (esm/<source-id>)/_generated_navigations
            ctx.setElementId(target, "(esm/" + getEsmId(source) + ")/_generated_navigations");

            target.setName("_generated_navigations");

            // Add to PSM Model (ETL: s.equivalent("CreateModel").packages.add(t))
            // ZETA: Use named equivalent instead of type-based for explicit rule resolution
            hu.blackbelt.judo.meta.psm.namespace.Model psmModel =
                    ctx.equivalent(source, SUFFIX_MODEL);
            TransformationHelper.addPackageToModel(psmModel, target);

            LOG.debug("Created GeneratedNavigationPackage: {}", target.getName());

            return target;
        };
    }

    /**
     * Lazy rule to create the "_default_transferobjecttypes" root package.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * {@literal @}lazy
     * rule CreateGeneratedDefaultTransferObjectTypeRootPackage
     *   transform s : ESM!Model
     *   to t: JUDOPSM!Package {
     *     t.setId("(esm/" + s.getId() + ")/_default_transferobjecttypes");
     *     t.name = "_default_transferobjecttypes";
     *     s.equivalent("CreateModel").packages.add(t);
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_DEFAULT_TRANSFER_OBJECT_TYPES,
        description = "Create _default_transferobjecttypes root package on demand"
    )
    @Transform(type = Model.class)
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.namespace.Package> createGeneratedDefaultTransferObjectTypeRootPackage() {
        return (source, ctx) -> {
            // @Lazy rules are idempotent - framework handles caching
            hu.blackbelt.judo.meta.psm.namespace.Package target =
                    ctx.createTarget(hu.blackbelt.judo.meta.psm.namespace.Package.class);

            // Set ETL-compatible XMI ID: (esm/<source-id>)/_default_transferobjecttypes
            ctx.setElementId(target, "(esm/" + getEsmId(source) + ")/_default_transferobjecttypes");

            target.setName("_default_transferobjecttypes");

            // Add to PSM Model (ETL: s.equivalent("CreateModel").packages.add(t))
            // ZETA: Use named equivalent instead of type-based for explicit rule resolution
            hu.blackbelt.judo.meta.psm.namespace.Model psmModel =
                    ctx.equivalent(source, SUFFIX_MODEL);
            TransformationHelper.addPackageToModel(psmModel, target);

            LOG.debug("Created DefaultTransferObjectTypePackage: {}", target.getName());

            return target;
        };
    }

    /**
     * Lazy rule to create the "_extension" root package.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * {@literal @}lazy
     * rule CreateExtensionRootPackage
     *   transform s : ESM!Model
     *   to t: JUDOPSM!Package {
     *     t.setId("(esm/" + s.getId() + ")/ExtensionPackage");
     *     t.name = "_extension";
     *     s.equivalent("CreateModel").packages.add(t);
     * }
     * </pre>
     */
    @TransformRule(
        name = CREATE_EXTENSION_ROOT_PACKAGE,
        description = "Create _extension root package on demand"
    )
    @Transform(type = Model.class)
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.namespace.Package> createExtensionRootPackage() {
        return (source, ctx) -> {
            // @Lazy rules are idempotent - framework handles caching
            hu.blackbelt.judo.meta.psm.namespace.Package target =
                    ctx.createTarget(hu.blackbelt.judo.meta.psm.namespace.Package.class);

            // Set ETL-compatible XMI ID: (esm/<source-id>)/ExtensionPackage
            ctx.setElementId(target, "(esm/" + getEsmId(source) + ")/ExtensionPackage");

            target.setName("_extension");

            // Add to PSM Model (ETL: s.equivalent("CreateModel").packages.add(t))
            // ZETA: Use named equivalent instead of type-based for explicit rule resolution
            hu.blackbelt.judo.meta.psm.namespace.Model psmModel =
                    ctx.equivalent(source, SUFFIX_MODEL);
            TransformationHelper.addPackageToModel(psmModel, target);

            LOG.debug("Created extension package: {}", target.getName());

            return target;
        };
    }

    /**
     * Lazy rule to create nested default transfer object type package.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * {@literal @}lazy
     * rule CreateGeneratedDefaultTransferObjectTypePackage
     *   transform s : ESM!Package
     *   to t: JUDOPSM!Package {
     *     t.setId("(esm/" + s.getId() + ")/DefaultTransferObjectTypePackage");
     *     t.name = s.name;
     *     s.eContainer.getPSMGeneratedDefaultTransferObjectNamespaceEquivalent().packages.add(t);
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_DEFAULT_TRANSFER_OBJECT_TYPE_PACKAGE,
        description = "Create nested default TO package on demand"
    )
    @Transform(type = Package.class)
    @Lazy
    public TransformFunction<Package, hu.blackbelt.judo.meta.psm.namespace.Package> createGeneratedDefaultTransferObjectTypePackage() {
        return (source, ctx) -> {
            // @Lazy rules are idempotent - framework handles caching
            hu.blackbelt.judo.meta.psm.namespace.Package target =
                    ctx.createTarget(hu.blackbelt.judo.meta.psm.namespace.Package.class);

            // Set ETL-compatible XMI ID: (esm/<source-id>)/DefaultTransferObjectTypePackage
            ctx.setElementId(target, "(esm/" + getEsmId(source) + ")/DefaultTransferObjectTypePackage");

            target.setName(source.getName());

            // Add to parent's default TO namespace
            hu.blackbelt.judo.meta.psm.namespace.Package parentPackage =
                    EsmPackageExtensions.getParentPSMGeneratedDefaultTONamespace(source, ctx);
            TransformationHelper.addPackageToPackage(parentPackage, target);


            LOG.debug("Created Generated Package for DefaultTransferObjectType: {}", target.getName());

            return target;
        };
    }

    /**
     * Lazy rule to create nested extension package.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * {@literal @}lazy
     * rule CreateExtensionPackage
     *   transform s : ESM!Package
     *   to t: JUDOPSM!Package {
     *     t.setId("(esm/" + s.getId() + ")/ExtensionPackage");
     *     t.name = s.name;
     *     s.eContainer.getPSMExtensionNamespaceEquivalent().packages.add(t);
     * }
     * </pre>
     */
    @TransformRule(
        name = CREATE_EXTENSION_PACKAGE,
        description = "Create nested extension package on demand"
    )
    @Transform(type = Package.class)
    @Lazy
    public TransformFunction<Package, hu.blackbelt.judo.meta.psm.namespace.Package> createExtensionPackage() {
        return (source, ctx) -> {
            // @Lazy rules are idempotent - framework handles caching
            hu.blackbelt.judo.meta.psm.namespace.Package target =
                    ctx.createTarget(hu.blackbelt.judo.meta.psm.namespace.Package.class);

            // Set ETL-compatible XMI ID: (esm/<source-id>)/ExtensionPackage
            ctx.setElementId(target, "(esm/" + getEsmId(source) + ")/ExtensionPackage");

            target.setName(source.getName());

            // Add to parent's extension namespace
            hu.blackbelt.judo.meta.psm.namespace.Package parentPackage =
                    EsmPackageExtensions.getParentPSMExtensionNamespace(source, ctx);
            TransformationHelper.addPackageToPackage(parentPackage, target);


            LOG.debug("Created extension package: {}", target.getName());

            return target;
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
