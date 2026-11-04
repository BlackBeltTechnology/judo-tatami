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

import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Extension methods for ESM TransferObjectType elements.
 * Equivalent to operations/esm/service/transferObjectType.eol operations.
 */
@ExtensionMethod(hu.blackbelt.judo.meta.esm.structure.TransferObjectType.class)
public class EsmTransferObjectTypeExtensions {

    private static final Logger LOG = LoggerFactory.getLogger(EsmTransferObjectTypeExtensions.class);

    public EsmTransferObjectTypeExtensions() {
        // Required by Zeta framework
    }

    /**
     * Check if this transfer object type is mapped to an entity.
     *
     * @param self the ESM TransferObjectType
     * @return true if mapped, false otherwise
     */
    @Cached
    public static boolean isMapped(hu.blackbelt.judo.meta.esm.structure.TransferObjectType self) {
        return self.getMapping() != null;
    }

    /**
     * Get the mapped entity type if this is a mapped transfer object.
     *
     * @param self the ESM TransferObjectType
     * @return the mapped EntityType, or null if unmapped
     */
    @Cached
    public static hu.blackbelt.judo.meta.esm.structure.EntityType getMappedEntity(
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType self) {
        if (self.getMapping() != null) {
            hu.blackbelt.judo.meta.esm.structure.Class targetClass = self.getMapping().getTarget();
            if (targetClass instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                return (hu.blackbelt.judo.meta.esm.structure.EntityType) targetClass;
            }
        }
        return null;
    }

    /**
     * Get the PSM TransferObjectType equivalent of the ESM TransferObjectType.
     * Uses explicit rule lookup like ETL's equivalent("ruleName") to avoid
     * returning MappedActorType which also extends TransferObjectType in PSM.
     *
     * @param self the ESM TransferObjectType
     * @param ctx the transformation context
     * @return the PSM TransferObjectType equivalent
     */
    @Cached
    public static hu.blackbelt.judo.meta.psm.service.TransferObjectType getPSMEquivalent(
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType self,
            TransformationContext ctx) {
        // Use explicit rule lookup like ETL's equivalent("ruleName") to avoid
        // returning MappedActorType which also extends TransferObjectType in PSM.
        // Note: EntityType extends TransferObjectType so we must handle it.
        if (self instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            // For EntityType, get the default mapped transfer object type
            return ctx.executeParentRule("CreateDefaultMappedTransferObjectTypeForEntity", self);
        } else if (self.getMapping() != null) {
            // For mapped TransferObjectType, explicitly get MappedTransferObjectType
            return ctx.executeParentRule("CreateMappedTransferObjectType", self);
        } else {
            // For unmapped TransferObjectType, explicitly get UnmappedTransferObjectType
            return ctx.executeParentRule("CreateUnmappedTransferObjectType", self);
        }
    }

    /**
     * Get the PSM TransferObjectType equivalent, explicitly using only the correct rule.
     * For EntityType, returns the default mapped transfer object type.
     * For mapped TransferObjectType, returns MappedTransferObjectType.
     * For unmapped TransferObjectType, returns UnmappedTransferObjectType.
     *
     * <p>This method does NOT use @Cached to avoid cache pollution from parallel execution
     * where MappedActorType (which extends MappedTransferObjectType) was being incorrectly
     * returned for plain TransferObjectType lookups.</p>
     *
     * @param self the ESM TransferObjectType (or EntityType)
     * @param ctx the transformation context
     * @return the PSM TransferObjectType equivalent
     */
    public static hu.blackbelt.judo.meta.psm.service.TransferObjectType getPSMTransferObjectTypeEquivalent(
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType self,
            TransformationContext ctx) {
        String ruleName;
        if (self instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            ruleName = "CreateDefaultMappedTransferObjectTypeForEntity";
        } else if (self.getMapping() != null) {
            ruleName = "CreateMappedTransferObjectType";
        } else {
            ruleName = "CreateUnmappedTransferObjectType";
        }

        // Try to get cached result first - this avoids polluted cache from type hierarchy
        hu.blackbelt.judo.meta.psm.service.TransferObjectType cached =
                ctx.getElementResolutionCache().getByRule(self, ruleName);
        if (cached != null) {
            // Validate cached result type
            if (self.getMapping() != null && !(self instanceof hu.blackbelt.judo.meta.esm.structure.EntityType)) {
                if (cached instanceof hu.blackbelt.judo.meta.psm.accesspoint.MappedActorType) {
                    LOG.warn("Cache pollution detected for '{}': got MappedActorType '{}' from cache. Ignoring and creating fresh.",
                            self.getName(), cached.getName());
                    // Don't return the polluted cache, fall through to create new
                } else {
                    return cached;
                }
            } else {
                return cached;
            }
        }

        // Execute the rule
        hu.blackbelt.judo.meta.psm.service.TransferObjectType result = ctx.executeParentRule(ruleName, self);

        // Validate result type for mapped TransferObjectTypes (not EntityType)
        if (self.getMapping() != null && !(self instanceof hu.blackbelt.judo.meta.esm.structure.EntityType)) {
            if (result instanceof hu.blackbelt.judo.meta.psm.accesspoint.MappedActorType) {
                LOG.error("BUG: Rule '{}' returned MappedActorType '{}' for TransferObjectType '{}'. " +
                                "This indicates cache pollution in the Zeta framework.",
                        ruleName, result.getName(), self.getName());
                // Try direct rule execution instead
                result = ctx.getElementResolutionCache().getByRule(self, ruleName);
                if (result == null || result instanceof hu.blackbelt.judo.meta.psm.accesspoint.MappedActorType) {
                    LOG.error("Cannot recover from cache pollution for TransferObjectType '{}'", self.getName());
                }
            }
        }

        return result;
    }

    /**
     * Check if refresh operation is supported.
     *
     * @param self the ESM TransferObjectType
     * @return true if refresh is supported
     */
    @Cached
    public static boolean isRefreshSupported(hu.blackbelt.judo.meta.esm.structure.TransferObjectType self) {
        // Refresh is supported if the transfer object is mapped
        return isMapped(self);
    }

    /**
     * Check if update operation is supported.
     *
     * @param self the ESM TransferObjectType
     * @return true if update is supported
     */
    @Cached
    public static boolean isUpdateSupported(hu.blackbelt.judo.meta.esm.structure.TransferObjectType self) {
        // Update is supported if the transfer object is mapped and not read-only
        if (!isMapped(self)) {
            return false;
        }
        // Check if any attribute is updateable
        return self.getAttributes().stream()
                .anyMatch(attr -> !attr.isReadOnly());
    }

    /**
     * Check if delete operation is supported.
     *
     * @param self the ESM TransferObjectType
     * @return true if delete is supported
     */
    @Cached
    public static boolean isDeleteSupported(hu.blackbelt.judo.meta.esm.structure.TransferObjectType self) {
        // Delete is supported if the transfer object is mapped
        return isMapped(self);
    }

    /**
     * Check if get template operation is supported.
     *
     * @param self the ESM TransferObjectType
     * @return true if get template is supported
     */
    @Cached
    public static boolean isGetTemplateSupported(hu.blackbelt.judo.meta.esm.structure.TransferObjectType self) {
        // Get template is supported for mapped transfer objects
        return isMapped(self);
    }
}
