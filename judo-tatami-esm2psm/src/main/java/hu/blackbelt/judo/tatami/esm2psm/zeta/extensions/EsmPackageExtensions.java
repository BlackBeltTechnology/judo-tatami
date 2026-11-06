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

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import org.eclipse.emf.ecore.EObject;

import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.SUFFIX_PACKAGE;
import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.SUFFIX_DEFAULT_TRANSFER_OBJECT_TYPE_PACKAGE;
import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.CREATE_EXTENSION_PACKAGE;

/**
 * Extension methods for ESM Package elements.
 * Equivalent to operations/esm/namespace/namespace.eol Package operations.
 */
@ExtensionMethod(Package.class)
public class EsmPackageExtensions {

    public EsmPackageExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the PSM Package equivalent of the ESM Package.
     * Uses executeParentRule to invoke the Package rule.
     *
     * @param self the ESM Package
     * @param ctx the transformation context
     * @return the PSM Package equivalent
     */
    @Cached
    public static hu.blackbelt.judo.meta.psm.namespace.Package getPSMEquivalent(
            Package self,
            TransformationContext ctx) {
        // Use executeParentRule to ensure we get the result from the Package rule
        // This is more reliable than ctx.equivalent() which may not find the cached result
        return ctx.executeParentRule(SUFFIX_PACKAGE, self);
    }

    /**
     * Get the PSM generated default transfer object package for this Package.
     * Uses executeParentRule to invoke the specific lazy rule by name.
     *
     * @param self the ESM Package
     * @param ctx the transformation context
     * @return the PSM Package for default transfer object types
     */
    @Cached
    public static hu.blackbelt.judo.meta.psm.namespace.Package getPSMGeneratedDefaultTransferObjectNamespaceEquivalent(
            Package self,
            TransformationContext ctx) {
        // Use executeParentRule to invoke the specific lazy rule by name
        return ctx.executeParentRule(SUFFIX_DEFAULT_TRANSFER_OBJECT_TYPE_PACKAGE, self);
    }

    /**
     * Get the PSM extension package for this Package.
     * Uses executeParentRule to invoke the specific lazy rule by name.
     *
     * @param self the ESM Package
     * @param ctx the transformation context
     * @return the PSM Package for extension types
     */
    @Cached
    public static hu.blackbelt.judo.meta.psm.namespace.Package getPSMExtensionNamespaceEquivalent(
            Package self,
            TransformationContext ctx) {
        // Use executeParentRule to invoke the specific lazy rule by name
        return ctx.executeParentRule(CREATE_EXTENSION_PACKAGE, self);
    }

    /**
     * Get the parent container's PSM equivalent namespace.
     * Works for both Model and Package parents.
     *
     * <p>Note: This method is NOT cached because it depends on transformation results
     * which may not be available yet in parallel mode. Caching would cache null
     * results if called before the parent is transformed.</p>
     *
     * @param self the ESM Package
     * @param ctx the transformation context
     * @return the parent's PSM namespace equivalent
     */
    public static hu.blackbelt.judo.meta.psm.namespace.Namespace getParentPSMNamespace(
            Package self,
            TransformationContext ctx) {
        EObject container = self.eContainer();
        if (container instanceof Model) {
            return EsmModelExtensions.getPSMEquivalent((Model) container, ctx);
        } else if (container instanceof Package) {
            return getPSMEquivalent((Package) container, ctx);
        }
        return null;
    }

    /**
     * Get the parent container's PSM generated default transfer object namespace.
     *
     * <p>Note: Not cached - depends on transformation results.</p>
     *
     * @param self the ESM Package
     * @param ctx the transformation context
     * @return the parent's PSM default TO namespace equivalent
     */
    public static hu.blackbelt.judo.meta.psm.namespace.Package getParentPSMGeneratedDefaultTONamespace(
            Package self,
            TransformationContext ctx) {
        EObject container = self.eContainer();
        if (container instanceof Model) {
            return EsmModelExtensions.getPSMGeneratedDefaultTransferObjectNamespaceEquivalent(
                    (Model) container, ctx);
        } else if (container instanceof Package) {
            return getPSMGeneratedDefaultTransferObjectNamespaceEquivalent((Package) container, ctx);
        }
        return null;
    }

    /**
     * Get the parent container's PSM extension namespace.
     *
     * <p>Note: Not cached - depends on transformation results.</p>
     *
     * @param self the ESM Package
     * @param ctx the transformation context
     * @return the parent's PSM extension namespace equivalent
     */
    public static hu.blackbelt.judo.meta.psm.namespace.Package getParentPSMExtensionNamespace(
            Package self,
            TransformationContext ctx) {
        EObject container = self.eContainer();
        if (container instanceof Model) {
            return EsmModelExtensions.getPSMExtensionNamespaceEquivalent((Model) container, ctx);
        } else if (container instanceof Package) {
            return getPSMExtensionNamespaceEquivalent((Package) container, ctx);
        }
        return null;
    }
}
