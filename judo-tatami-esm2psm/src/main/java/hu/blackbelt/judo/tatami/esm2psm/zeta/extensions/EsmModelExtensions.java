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
import hu.blackbelt.judo.meta.psm.namespace.Package;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.SUFFIX_MODEL;
import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.SUFFIX_DEFAULT_TRANSFER_OBJECT_TYPES;
import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.CREATE_EXTENSION_ROOT_PACKAGE;
import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.SUFFIX_GENERATED_NAVIGATIONS;

/**
 * Extension methods for ESM Model elements.
 * Equivalent to operations/esm/namespace/namespace.eol Model operations.
 */
@ExtensionMethod(Model.class)
public class EsmModelExtensions {

    private static final Logger LOG = LoggerFactory.getLogger(EsmModelExtensions.class);

    public EsmModelExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the PSM Model equivalent of the ESM Model.
     * Uses executeParentRule to invoke the Model rule.
     *
     * @param self the ESM Model
     * @param ctx the transformation context
     * @return the PSM Model equivalent
     */
    @Cached
    public static hu.blackbelt.judo.meta.psm.namespace.Model getPSMEquivalent(
            Model self,
            TransformationContext ctx) {
        // Use executeParentRule to ensure we get the result from the Model rule
        hu.blackbelt.judo.meta.psm.namespace.Model result = ctx.executeParentRule(SUFFIX_MODEL, self);
        if (result == null) {
            LOG.warn("getPSMEquivalent returned null for Model: {}", self.getName());
        } else {
            LOG.debug("getPSMEquivalent returned: {} for Model: {}", result.getName(), self.getName());
        }
        return result;
    }

    /**
     * Get the PSM generated default transfer object root package for the Model.
     * Uses executeParentRule to invoke the specific lazy rule by name.
     *
     * @param self the ESM Model
     * @param ctx the transformation context
     * @return the PSM Package for default transfer object types
     */
    @Cached
    public static Package getPSMGeneratedDefaultTransferObjectNamespaceEquivalent(
            Model self,
            TransformationContext ctx) {
        // Use executeParentRule to invoke the specific lazy rule by name
        return ctx.executeParentRule(SUFFIX_DEFAULT_TRANSFER_OBJECT_TYPES, self);
    }

    /**
     * Get the PSM extension root package for the Model.
     * Uses executeParentRule to invoke the specific lazy rule by name.
     *
     * @param self the ESM Model
     * @param ctx the transformation context
     * @return the PSM Package for extension types
     */
    @Cached
    public static Package getPSMExtensionNamespaceEquivalent(
            Model self,
            TransformationContext ctx) {
        // Use executeParentRule to invoke the specific lazy rule by name
        return ctx.executeParentRule(CREATE_EXTENSION_ROOT_PACKAGE, self);
    }

    /**
     * Get the PSM generated navigation root package for the Model.
     * Uses executeParentRule to invoke the specific lazy rule by name.
     *
     * @param self the ESM Model
     * @param ctx the transformation context
     * @return the PSM Package for generated navigations
     */
    @Cached
    public static Package getPSMGeneratedNavigationNamespaceEquivalent(
            Model self,
            TransformationContext ctx) {
        // Use executeParentRule to invoke the specific lazy rule by name
        return ctx.executeParentRule(SUFFIX_GENERATED_NAVIGATIONS, self);
    }

    /**
     * Get the ESM Model from any EObject by traversing the containment hierarchy.
     *
     * @param obj any EObject in the ESM model
     * @return the root Model, or null if not found
     */
    public static Model getModel(EObject obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof Model) {
            return (Model) obj;
        }
        return getModel(obj.eContainer());
    }
}
