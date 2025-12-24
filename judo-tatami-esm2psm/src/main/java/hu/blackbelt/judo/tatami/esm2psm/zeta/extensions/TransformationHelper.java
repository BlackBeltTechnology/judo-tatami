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
import org.eclipse.emf.ecore.EObject;

import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.*;

/**
 * Helper methods for the ESM to PSM Zeta transformation.
 */
public final class TransformationHelper {

    private TransformationHelper() {
        // Utility class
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

        // Use create() instead of createTarget() to avoid adding to resource root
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
     * Uses ctx.create() instead of ctx.createTarget() to avoid adding the element
     * directly to the resource root. Elements are added to their containment references instead.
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
        // Use create() instead of createTarget() to avoid adding to resource root
        T target = ctx.create(targetType);

        // Set name and documentation directly (since executeParentRule doesn't work with caching)
        if (source instanceof NamedElement && target instanceof hu.blackbelt.judo.meta.psm.namespace.NamedElement) {
            NamedElement srcNamed = (NamedElement) source;
            hu.blackbelt.judo.meta.psm.namespace.NamedElement tgtNamed =
                    (hu.blackbelt.judo.meta.psm.namespace.NamedElement) target;
            tgtNamed.setName(srcNamed.getName());
            tgtNamed.setDocumentation(srcNamed.getDocumentation());
        }

        // Add to parent namespace
        if (source instanceof NamespaceElement && target instanceof hu.blackbelt.judo.meta.psm.namespace.NamespaceElement) {
            hu.blackbelt.judo.meta.psm.namespace.Namespace parentNamespace =
                    EsmNamespaceElementExtensions.getParentPSMNamespace((NamespaceElement) source, ctx);
            if (parentNamespace != null) {
                parentNamespace.getElements().add((hu.blackbelt.judo.meta.psm.namespace.NamespaceElement) target);
            }
        }

        return target;
    }

    /**
     * Creates a target that extends CreateNamedElement.
     * Sets name and documentation directly.
     *
     * Uses ctx.create() instead of ctx.createTarget() to avoid adding the element
     * directly to the resource root. Elements should be added to their containment
     * references by the calling rule.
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
        // Use create() instead of createTarget() to avoid adding to resource root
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
}
