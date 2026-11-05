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

import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.Generalization;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Extension methods for ESM EntityType elements.
 * Equivalent to operations/esm/data/entityType.eol operations.
 */
@ExtensionMethod(hu.blackbelt.judo.meta.esm.structure.EntityType.class)
public class EsmEntityTypeExtensions {

    public EsmEntityTypeExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the PSM EntityType equivalent of the ESM EntityType.
     *
     * @param self the ESM EntityType
     * @param ctx the transformation context
     * @return the PSM EntityType equivalent
     */
    @Cached
    public static hu.blackbelt.judo.meta.psm.data.EntityType getPSMEquivalent(
            hu.blackbelt.judo.meta.esm.structure.EntityType self,
            TransformationContext ctx) {
        return ctx.equivalent(self, hu.blackbelt.judo.meta.psm.data.EntityType.class);
    }

    /**
     * Get all ancestor types (supertypes) of this entity type.
     * Recursively collects all parent types in the inheritance hierarchy.
     *
     * @param self the ESM EntityType
     * @return a set of all ancestor EntityTypes
     */
    @Cached
    public static Set<hu.blackbelt.judo.meta.esm.structure.EntityType> getAncestorTypes(
            hu.blackbelt.judo.meta.esm.structure.EntityType self) {
        Set<hu.blackbelt.judo.meta.esm.structure.EntityType> ancestors = new HashSet<>();
        collectAncestors(self, ancestors);
        return ancestors;
    }

    private static void collectAncestors(
            hu.blackbelt.judo.meta.esm.structure.EntityType entityType,
            Set<hu.blackbelt.judo.meta.esm.structure.EntityType> ancestors) {
        for (Generalization generalization : entityType.getGeneralizations()) {
            hu.blackbelt.judo.meta.esm.structure.Class targetClass = generalization.getTarget();
            if (targetClass instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                hu.blackbelt.judo.meta.esm.structure.EntityType parent =
                        (hu.blackbelt.judo.meta.esm.structure.EntityType) targetClass;
                if (!ancestors.contains(parent)) {
                    ancestors.add(parent);
                    collectAncestors(parent, ancestors);
                }
            }
        }
    }

    /**
     * Get all attributes including inherited ones.
     *
     * @param self the ESM EntityType
     * @return a collection of all attributes (own + inherited)
     */
    @Cached
    public static Collection<DataFeature> getAllAttributes(
            hu.blackbelt.judo.meta.esm.structure.EntityType self) {
        Set<DataFeature> allAttributes = new HashSet<>();

        // Add own attributes
        allAttributes.addAll(self.getAttributes());

        // Add inherited attributes
        for (hu.blackbelt.judo.meta.esm.structure.EntityType ancestor : getAncestorTypes(self)) {
            allAttributes.addAll(ancestor.getAttributes());
        }

        return allAttributes;
    }

    /**
     * Get all relations including inherited ones.
     *
     * @param self the ESM EntityType
     * @return a collection of all relations (own + inherited)
     */
    @Cached
    public static Collection<RelationFeature> getAllRelations(
            hu.blackbelt.judo.meta.esm.structure.EntityType self) {
        Set<RelationFeature> allRelations = new HashSet<>();

        // Add own relations
        allRelations.addAll(self.getRelations());

        // Add inherited relations
        for (hu.blackbelt.judo.meta.esm.structure.EntityType ancestor : getAncestorTypes(self)) {
            allRelations.addAll(ancestor.getRelations());
        }

        return allRelations;
    }

    /**
     * Check if this entity type is abstract.
     *
     * @param self the ESM EntityType
     * @return true if abstract, false otherwise
     */
    public static boolean isAbstractEntity(hu.blackbelt.judo.meta.esm.structure.EntityType self) {
        return self.isAbstract();
    }

    /**
     * Get direct supertype entities (not recursive).
     *
     * @param self the ESM EntityType
     * @return the direct parent EntityTypes
     */
    @Cached
    public static Set<hu.blackbelt.judo.meta.esm.structure.EntityType> getDirectSupertypes(
            hu.blackbelt.judo.meta.esm.structure.EntityType self) {
        Set<hu.blackbelt.judo.meta.esm.structure.EntityType> supertypes = new HashSet<>();
        for (Generalization generalization : self.getGeneralizations()) {
            hu.blackbelt.judo.meta.esm.structure.Class targetClass = generalization.getTarget();
            if (targetClass instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                supertypes.add((hu.blackbelt.judo.meta.esm.structure.EntityType) targetClass);
            }
        }
        return supertypes;
    }

    /**
     * Get the default transfer object type for an entity type.
     * Uses executeParentRule to invoke the specific lazy rule by name.
     *
     * @param self the ESM EntityType
     * @param ctx the transformation context
     * @return the default MappedTransferObjectType for this entity
     */
    @Cached
    public static hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType getDefaultTransferObjectType(
            hu.blackbelt.judo.meta.esm.structure.EntityType self,
            TransformationContext ctx) {
        return ctx.executeParentRule("CreateDefaultMappedTransferObjectTypeForEntity", self);
    }
}
