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

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.AccessType;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.Claim;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.psm.accesspoint.MappedActorType;
import hu.blackbelt.judo.meta.psm.data.ReferenceTypedElement;
import hu.blackbelt.judo.meta.psm.derived.NavigationProperty;
import hu.blackbelt.judo.meta.psm.derived.ReferenceExpressionType;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.namespace.Package;
import hu.blackbelt.judo.meta.psm.service.TransferAttribute;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType;
import hu.blackbelt.judo.meta.psm.type.Cardinality;
import org.eclipse.emf.ecore.util.EcoreUtil;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmEntityTypeExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmModelExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmNamespaceElementExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmTransferObjectTypeExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmTypeExtensions;
import hu.blackbelt.judo.zeta.annotation.*;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import hu.blackbelt.judo.zeta.transformation.core.deferred.DeferredEObject;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.*;
import static hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper.*;

/**
 * Zeta transformation rules for ESM actor elements (ActorType, Access).
 *
 * <p>ETL Source: transformations/psm/modules/actor/actorType.etl</p>
 */
@TransformationContext(
    source = ActorType.class,
    target = hu.blackbelt.judo.meta.psm.accesspoint.ActorType.class
)
public class ActorRules {

    private static final Logger LOG = LoggerFactory.getLogger(ActorRules.class);

    public ActorRules() {
        // Required by Zeta framework
    }

    // ==================== ActorType Rules ====================

    /**
     * Transform ESM ActorType (without mapping) to PSM ActorType.
     */
    @TransformRule(
        name = "CreateActorType",
        description = "Transform ESM ActorType to PSM ActorType"
    )
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Transform(type = ActorType.class)
    @Guard(method = "isUnmappedActorType")
    public TransformFunction<ActorType, hu.blackbelt.judo.meta.psm.accesspoint.ActorType> createActorType() {
        return (source, ctx) -> {
            LOG.debug("CreateActorType (unmapped): Processing ActorType '{}', principal='{}'",
                    source.getName(),
                    source.getPrincipal() != null ? source.getPrincipal().getName() : "null");

            // First, trigger creation of TransferObjectType for the principal
            // BEFORE creating ActorType to ensure proper cache ordering.
            hu.blackbelt.judo.meta.psm.service.TransferObjectType principalPsmTO = null;
            if (source.getPrincipal() != null) {
                principalPsmTO = EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source.getPrincipal(), ctx);
                LOG.debug("CreateActorType: Got principal PSM equivalent: {} '{}'",
                        principalPsmTO != null ? principalPsmTO.getClass().getSimpleName() : "null",
                        principalPsmTO != null ? principalPsmTO.getName() : "null");
            }

            // Now create the ActorType
            hu.blackbelt.judo.meta.psm.accesspoint.ActorType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.accesspoint.ActorType.class);
            // Override XMI ID: ctx.createTarget() uses rule name "CreateActorType", ETL uses "ActorType"
            TransformationHelper.setElementId(target, source, SUFFIX_ACTOR_TYPE, ctx);
            LOG.debug("CreateActorType: Created ActorType '{}'", target.getName());

            // Set transfer object type reference and back-reference
            if (principalPsmTO != null) {
                target.setTransferObjectType(principalPsmTO);
                principalPsmTO.setActorType(target);
            }

            // Set realm if not anonymous
            if (!isEffectiveAnonymous(source)) {
                target.setRealm(source.getRealm());
            }

            // Trigger metadata creation
            ctx.executeParentRule("CreateMetadataType", source);

            LOG.debug("Created ActorType: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for unmapped actor type.
     */
    public boolean isUnmappedActorType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActorType)) {
            return false;
        }
        Boolean generateActors = ctx.getAttribute("generateActors");
        if (generateActors != null && !generateActors) {
            return false;
        }
        ActorType actor = (ActorType) eObject;
        return actor.getPrincipal() != null && !isMapped(actor.getPrincipal());
    }

    /**
     * Transform ESM ActorType (with mapping) to PSM MappedActorType.
     */
    @TransformRule(
        name = "CreateMappedActorType",
        description = "Transform ESM ActorType to PSM MappedActorType"
    )
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Transform(type = ActorType.class)
    @Guard(method = "isMappedActorType")
    public TransformFunction<ActorType, MappedActorType> createMappedActorType() {
        return (source, ctx) -> {
            LOG.debug("CreateMappedActorType: Processing ActorType '{}', principal='{}'",
                    source.getName(),
                    source.getPrincipal() != null ? source.getPrincipal().getName() : "null");

            // IMPORTANT: First, trigger creation of MappedTransferObjectType for the principal
            // BEFORE creating MappedActorType. This ensures the principal's PSM equivalent is
            // created and cached before the MappedActorType, preventing cache pollution
            // (since MappedActorType extends MappedTransferObjectType in PSM).
            hu.blackbelt.judo.meta.psm.service.TransferObjectType principalPsmTO = null;
            if (source.getPrincipal() != null) {
                principalPsmTO = EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source.getPrincipal(), ctx);
                LOG.debug("CreateMappedActorType: Got principal PSM equivalent: {} '{}'",
                        principalPsmTO != null ? principalPsmTO.getClass().getSimpleName() : "null",
                        principalPsmTO != null ? principalPsmTO.getName() : "null");
            }

            // Now create the MappedActorType
            MappedActorType target =
                    createForNamespaceElement(source, ctx, MappedActorType.class);
            // Override XMI ID: ctx.createTarget() uses rule name "CreateMappedActorType", ETL uses "MappedActorType"
            TransformationHelper.setElementId(target, source, SUFFIX_MAPPED_ACTOR_TYPE, ctx);
            LOG.debug("CreateMappedActorType: Created MappedActorType '{}'", target.getName());

            // Set transfer object type reference and back-reference
            if (principalPsmTO != null) {
                target.setTransferObjectType(principalPsmTO);
                // IMPORTANT: Unwrap target before setting on a real EMF object.
                // When principalPsmTO is a real object (not a proxy), EMF's opposite-setting
                // via eInverseAdd would set delegate.transferObjectType directly, bypassing
                // the deferred queue. By unwrapping first, we ensure consistent behavior.
                principalPsmTO.setActorType(DeferredEObject.unwrap(target));
            }

            // Set realm if not anonymous
            if (!isEffectiveAnonymous(source)) {
                target.setRealm(source.getRealm());
            }

            // Set entity type
            if (source.getPrincipal() != null && source.getPrincipal().getMapping() != null) {
                hu.blackbelt.judo.meta.esm.structure.Class mappingTarget = source.getPrincipal().getMapping().getTarget();
                if (mappingTarget instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setEntityType(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) mappingTarget, ctx));
                }
            }

            target.setManaged(source.isManaged());
            if (source.getKind() != null) {
                target.setKind(source.getKind().getLiteral());
            }

            // Set filter from isActiveExpression
            String isActiveExpression = source.getIsActiveExpression();
            if (isActiveExpression != null && !isActiveExpression.trim().isEmpty()) {
                // Use ctx.create() for nested element - ID will be derived from parent
                hu.blackbelt.judo.meta.psm.derived.LogicalExpressionType filterExpr =
                        ctx.create(hu.blackbelt.judo.meta.psm.derived.LogicalExpressionType.class);
                filterExpr.setExpression(isActiveExpression);
                target.setFilter(filterExpr);
            }

            // Trigger metadata creation
            ctx.executeParentRule("CreateMetadataType", source);

            LOG.debug("Created MappedActorType: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for mapped actor type.
     */
    public boolean isMappedActorType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActorType)) {
            return false;
        }
        Boolean generateActors = ctx.getAttribute("generateActors");
        if (generateActors != null && !generateActors) {
            return false;
        }
        ActorType actor = (ActorType) eObject;
        return actor.getPrincipal() != null && isMapped(actor.getPrincipal());
    }

    /**
     * Transform ESM ActorType (without principal) to PSM ActorType.
     */
    @TransformRule(
        name = "CreateActorTypeWithoutPrincipal",
        description = "Transform ESM ActorType without principal to PSM ActorType"
    )
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Transform(type = ActorType.class)
    @Guard(method = "isActorWithoutPrincipal")
    public TransformFunction<ActorType, hu.blackbelt.judo.meta.psm.accesspoint.ActorType> createActorTypeWithoutPrincipal() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.accesspoint.ActorType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.accesspoint.ActorType.class);
            // Override XMI ID: ctx.createTarget() uses rule name "CreateActorTypeWithoutPrincipal", ETL uses "ActorTypeWithoutPrincipal"
            TransformationHelper.setElementId(target, source, SUFFIX_ACTOR_TYPE_WITHOUT_PRINCIPAL, ctx);

            // Set realm if not anonymous
            if (!isEffectiveAnonymous(source)) {
                target.setRealm(source.getRealm());
            }

            // Trigger metadata creation for actors without principal
            ctx.executeParentRule("CreateMetadataType", source);

            LOG.debug("Created ActorType without principal: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for actor without principal.
     */
    public boolean isActorWithoutPrincipal(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActorType)) {
            return false;
        }
        Boolean generateActors = ctx.getAttribute("generateActors");
        if (generateActors != null && !generateActors) {
            return false;
        }
        ActorType actor = (ActorType) eObject;
        return actor.getPrincipal() == null;
    }

    // ==================== Metadata Rules ====================

    /**
     * Lazy rule to create metadata type for actor.
     */
    @TransformRule(
        name = "CreateMetadataType",
        description = "Create _MetadataFor... type for ActorType"
    )
    @Lazy
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Transform(type = ActorType.class)
    @Guard(method = "isActorForMetadata")
    public TransformFunction<ActorType, UnmappedTransferObjectType> createMetadataType() {
        return (source, ctx) -> {
            UnmappedTransferObjectType target = ctx.createTarget(UnmappedTransferObjectType.class);
            // Set ETL-compatible XMI ID: (esm/<actor_id>)/MetadataType (NOT CreateMetadataType)
            TransformationHelper.setElementId(target, source, SUFFIX_METADATA_TYPE, ctx);

            target.setName("_MetadataFor" + source.getName());

            // Add to parent namespace
            hu.blackbelt.judo.meta.psm.namespace.Namespace parentNamespace =
                    EsmNamespaceElementExtensions.getParentPSMNamespace(source, ctx);
            TransformationHelper.addToNamespace(parentNamespace, target);

            // Create security relation
            TransferObjectRelation security = ctx.create(TransferObjectRelation.class);
            // Set ETL-compatible XMI ID
            setElementId(security, source, SUFFIX_METADATA_TYPE_SECURITY, ctx);
            security.setName("security");
            security.setEmbedded(true);

            Cardinality securityCardinality = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            setElementId(securityCardinality, source, SUFFIX_METADATA_TYPE_SECURITY_CARDINALITY, ctx);
            securityCardinality.setLower(0);
            securityCardinality.setUpper(-1);
            security.setCardinality(securityCardinality);

            // Set security target to MetadataSecurityType
            security.setTarget(ctx.executeParentRule("CreateMetadataSecurityType", source));

            target.getRelations().add(security);

            LOG.debug("Created MetadataType: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for metadata creation.
     */
    public boolean isActorForMetadata(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof ActorType)) {
            return false;
        }
        Boolean generateActors = ctx.getAttribute("generateActors");
        return generateActors == null || generateActors;
    }

    /**
     * Lazy rule to create metadata security type for actor.
     */
    @TransformRule(
        name = "CreateMetadataSecurityType",
        description = "Create _MetadataSecurityFor... type for ActorType"
    )
    @Lazy
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Transform(type = ActorType.class)
    @Guard(method = "isActorForMetadata")
    public TransformFunction<ActorType, UnmappedTransferObjectType> createMetadataSecurityType() {
        return (source, ctx) -> {
            UnmappedTransferObjectType target =
                    createForNamespaceElement(source, ctx, UnmappedTransferObjectType.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/MetadataSecurityType
            setElementId(target, source, "MetadataSecurityType", ctx);

            target.setName("_MetadataSecurityFor" + source.getName());

            // Get the Model for auto-generated string type
            Model esmModel = getContainingModel(source);

            // Create attributes with ETL-compatible XMI IDs
            // Most use (esm/ID)/MetadataSecurityType/<Suffix>, but issuer uses (esm/ID)/<ActorName>/Issuer
            addSecurityAttribute(target, "name", "MetadataSecurityType/Name", source, esmModel, ctx, true);
            addSecurityAttribute(target, "openIdConfigurationUrl", "MetadataSecurityType/OpenIdConfigurationUrl", source, esmModel, ctx, false);
            addSecurityAttribute(target, "issuer", source.getName() + "/Issuer", source, esmModel, ctx, false);
            addSecurityAttribute(target, "authEndpoint", "MetadataSecurityType/AuthEndpoint", source, esmModel, ctx, false);
            addSecurityAttribute(target, "tokenEndpoint", "MetadataSecurityType/TokenEndpoint", source, esmModel, ctx, false);
            addSecurityAttribute(target, "logoutEndpoint", "MetadataSecurityType/LogoutEndpoint", source, esmModel, ctx, false);
            addSecurityAttribute(target, "clientId", "MetadataSecurityType/ClientId", source, esmModel, ctx, true);
            addSecurityAttribute(target, "clientBaseUrl", "MetadataSecurityType/ClientBaseUrl", source, esmModel, ctx, false);
            addSecurityAttribute(target, "defaultScopes", "MetadataSecurityType/DefaultScopes", source, esmModel, ctx, true);

            LOG.debug("Created MetadataSecurityType: {}", target.getName());

            return target;
        };
    }

    private void addSecurityAttribute(UnmappedTransferObjectType target, String name, String idSuffix, ActorType source,
                                       Model esmModel, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx,
                                       boolean required) {
        TransferAttribute attr = ctx.create(TransferAttribute.class);
        // Set ETL-compatible XMI ID: (esm/<source-id>)/<idSuffix>
        ctx.setElementId(attr, "(esm/" + getEsmId(source) + ")/" + idSuffix);
        attr.setName(name);
        attr.setRequired(required);
        attr.setDataType(ctx.executeParentRule("CreateAutoGeneratedStringType", esmModel));
        target.getAttributes().add(attr);
    }

    // ==================== Access Rules ====================

    /**
     * Transform ESM Access (without binding) to PSM TransferObjectRelation.
     * Applies to Access with accessType == ALL.
     */
    @TransformRule(
        name = "CreateAccessTransferObjectRelationWithoutBinding",
        description = "Transform ESM Access to PSM TransferObjectRelation without binding"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = Access.class)
    @Guard(method = "isAccessWithoutBinding")
    public TransformFunction<Access, TransferObjectRelation> createAccessTransferObjectRelationWithoutBinding() {
        return (source, ctx) -> {
            TransferObjectRelation target = createForNamedElement(source, ctx, TransferObjectRelation.class);
            // Override XMI ID: ctx.createTarget() uses "CreateAccessTransferObjectRelationWithoutBinding", ETL uses "AccessTransferObjectRelationWithoutBinding"
            TransformationHelper.setElementId(target, source, SUFFIX_ACCESS_RELATION_WITHOUT_BINDING, ctx);

            // Set cardinality
            Cardinality cardinality = ctx.create(Cardinality.class);
            setElementId(cardinality, source, SUFFIX_CARDINALITY_FOR_REFERENCE_TYPED_ELEMENT, ctx);
            cardinality.setLower(source.getLower());
            cardinality.setUpper(source.getUpper());
            target.setCardinality(cardinality);

            // Set access flag
            target.setAccess(true);

            // Set target transfer object type
            if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                target.setTarget(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget(), ctx));
            }

            // Add to parent actor type
            if (source.eContainer() instanceof ActorType) {
                ActorType actor = (ActorType) source.eContainer();
                hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType psmActor = getPSMActorType(actor, ctx);
                if (psmActor != null) {
                    psmActor.getRelations().add(target);
                }
            }

            // Set embedded CRUD flags
            if (isCreateAllowed(source)) {
                target.setEmbeddedCreate(true);
            }
            if (isUpdateAllowed(source)) {
                target.setEmbeddedUpdate(true);
            }
            if (isDeleteAllowed(source)) {
                target.setEmbeddedDelete(true);
            }


            LOG.debug("Created access relation (without binding): {} for actor type: {}",
                    target.getName(), target.eContainer() != null ? ((hu.blackbelt.judo.meta.psm.namespace.NamedElement) target.eContainer()).getName() : "?");

            return target;
        };
    }

    /**
     * Guard for access without binding.
     */
    public boolean isAccessWithoutBinding(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Access)) {
            return false;
        }
        Boolean generateActors = ctx.getAttribute("generateActors");
        if (generateActors != null && !generateActors) {
            return false;
        }
        Access access = (Access) eObject;
        return access.getAccessType() == AccessType.ALL;
    }

    /**
     * Transform ESM Access (with binding) to PSM TransferObjectRelation.
     * Applies to Access with accessType == DERIVED.
     */
    @TransformRule(
        name = "CreateAccessTransferObjectRelationWithBinding",
        description = "Transform ESM Access to PSM TransferObjectRelation with binding"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = Access.class)
    @Guard(method = "isAccessWithBinding")
    public TransformFunction<Access, TransferObjectRelation> createAccessTransferObjectRelationWithBinding() {
        return (source, ctx) -> {
            TransferObjectRelation target = createForNamedElement(source, ctx, TransferObjectRelation.class);
            // Override XMI ID: ctx.createTarget() uses "CreateAccessTransferObjectRelationWithBinding", ETL uses "AccessTransferObjectRelationWithBinding"
            TransformationHelper.setElementId(target, source, SUFFIX_ACCESS_RELATION_WITH_BINDING, ctx);

            // Set cardinality
            Cardinality cardinality = ctx.create(Cardinality.class);
            setElementId(cardinality, source, SUFFIX_CARDINALITY_FOR_REFERENCE_TYPED_ELEMENT, ctx);
            cardinality.setLower(source.getLower());
            cardinality.setUpper(source.getUpper());
            target.setCardinality(cardinality);

            // Set access flag
            target.setAccess(true);

            // Set target transfer object type
            if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                target.setTarget(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget(), ctx));
            }

            // Add to parent actor type
            if (source.eContainer() instanceof ActorType) {
                ActorType actor = (ActorType) source.eContainer();
                hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType psmActor = getPSMActorType(actor, ctx);
                if (psmActor != null) {
                    psmActor.getRelations().add(target);
                }
            }

            // Set embedded CRUD flags
            if (isCreateAllowed(source)) {
                target.setEmbeddedCreate(true);
            }
            if (isUpdateAllowed(source)) {
                target.setEmbeddedUpdate(true);
            }
            if (isDeleteAllowed(source)) {
                target.setEmbeddedDelete(true);
            }

            // Set binding (navigation property or static navigation)
            target.setBinding(getPSMTransferObjectRelationBindingEquivalent(source, ctx));


            LOG.debug("Created access relation (with binding): {} for actor type: {}",
                    target.getName(), target.eContainer() != null ? ((hu.blackbelt.judo.meta.psm.namespace.NamedElement) target.eContainer()).getName() : "?");

            return target;
        };
    }

    /**
     * Guard for access with binding.
     */
    public boolean isAccessWithBinding(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Access)) {
            return false;
        }
        Boolean generateActors = ctx.getAttribute("generateActors");
        if (generateActors != null && !generateActors) {
            return false;
        }
        Access access = (Access) eObject;
        return access.getAccessType() == AccessType.DERIVED;
    }

    /**
     * Get PSM binding equivalent for Access.
     * If actor has mapped principal -> NavigationProperty, else -> StaticNavigation.
     */
    private ReferenceTypedElement getPSMTransferObjectRelationBindingEquivalent(
            Access access, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        ActorType actor = (ActorType) access.eContainer();
        if (actor.getPrincipal() != null && isMapped(actor.getPrincipal())) {
            // NavigationProperty for mapped principal
            return ctx.executeParentRule("CreateNavigationPropertyForAccessTransferObjectRelationWithBinding", access);
        } else {
            // StaticNavigation for unmapped principal or no principal
            return ctx.executeParentRule("CreateStaticNavigationForAccessTransferObjectRelationWithBinding", access);
        }
    }

    /**
     * Create NavigationProperty for Access with mapped principal and DERIVED access type.
     * ETL equivalent: CreateNavigationPropertyForAccessTransferObjectRelationWithBinding
     * Guard: generateActors and s.eContainer.principal.isDefined() and s.eContainer.principal.isMapped()
     *        and s.accessType == ESM!AccessType#DERIVED
     */
    @TransformRule(
        name = "CreateNavigationPropertyForAccessTransferObjectRelationWithBinding",
        description = "Create NavigationProperty for Access binding (mapped principal)"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = Access.class)
    @Guard(method = "isAccessWithMappedPrincipalAndDerived")
    public TransformFunction<Access, NavigationProperty> createNavigationPropertyForAccessTransferObjectRelationWithBinding() {
        return (source, ctx) -> {
            NavigationProperty target = ctx.createTarget(NavigationProperty.class);

            ActorType actor = (ActorType) source.eContainer();

            // Set name
            target.setName("_" + source.getName() + "_" + getNamespaceElementFQName(actor).replace("::", "_"));

            // Set target (entity type from mapped transfer object)
            if (source.getTarget() != null
                    && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                    && ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget()).getMapping() != null) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                hu.blackbelt.judo.meta.esm.structure.Class mappedTarget = targetTO.getMapping().getTarget();
                if (mappedTarget instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) mappedTarget, ctx));
                }
            }

            // Set cardinality
            Cardinality cardinality = ctx.create(Cardinality.class);
            cardinality.setLower(source.getLower());
            cardinality.setUpper(source.getUpper());
            target.setCardinality(cardinality);

            // Set getter expression
            if (source.getGetterExpression() != null && !source.getGetterExpression().trim().isEmpty()) {
                ReferenceExpressionType expr = ctx.create(ReferenceExpressionType.class);
                expr.setExpression(source.getGetterExpression());
                // Set parameterType if input is defined
                if (source.getInput() != null) {
                    hu.blackbelt.judo.meta.psm.service.TransferObjectType inputTO =
                            EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source.getInput(), ctx);
                    if (inputTO != null) {
                        expr.setParameterType(inputTO);
                    }
                }
                target.setGetterExpression(expr);
            }

            // Add to entity type's navigation properties
            if (actor.getPrincipal() != null && actor.getPrincipal().getMapping() != null) {
                hu.blackbelt.judo.meta.esm.structure.Class mappedClass = actor.getPrincipal().getMapping().getTarget();
                if (mappedClass instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType =
                            EsmEntityTypeExtensions.getPSMEquivalent(
                                    (hu.blackbelt.judo.meta.esm.structure.EntityType) mappedClass, ctx);
                    if (psmEntityType != null) {
                        psmEntityType.getNavigationProperties().add(target);
                    }
                }
            }


            LOG.debug("Created NavigationProperty for access binding: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for Access with mapped principal (without DERIVED check).
     */
    public boolean isAccessWithMappedPrincipal(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Access)) {
            return false;
        }
        Boolean generateActors = ctx.getAttribute("generateActors");
        if (generateActors != null && !generateActors) {
            return false;
        }
        Access access = (Access) eObject;
        if (!(access.eContainer() instanceof ActorType)) {
            return false;
        }
        ActorType actor = (ActorType) access.eContainer();
        return actor.getPrincipal() != null && isMapped(actor.getPrincipal());
    }

    /**
     * Guard for Access with mapped principal AND accessType == DERIVED.
     * ETL guard: generateActors and s.eContainer.principal.isDefined() and s.eContainer.principal.isMapped()
     *            and s.accessType == ESM!AccessType#DERIVED
     */
    public boolean isAccessWithMappedPrincipalAndDerived(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!isAccessWithMappedPrincipal(eObject, ctx)) {
            return false;
        }
        Access access = (Access) eObject;
        return access.getAccessType() == AccessType.DERIVED;
    }

    /**
     * Create StaticNavigation for Access with unmapped principal or no principal, and DERIVED access type.
     * ETL equivalent: CreateStaticNavigationForAccessTransferObjectRelationWithBinding
     * Guard: generateActors and (not s.eContainer.principal.isDefined() or
     *        (s.eContainer.principal.isDefined() and not s.eContainer.principal.isMapped()))
     *        and s.accessType == ESM!AccessType#DERIVED
     * This triggers creation of _generated_navigations package.
     */
    @TransformRule(
        name = "CreateStaticNavigationForAccessTransferObjectRelationWithBinding",
        description = "Create StaticNavigation for Access binding (unmapped principal)"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = Access.class)
    @Guard(method = "isAccessWithUnmappedPrincipalAndDerived")
    public TransformFunction<Access, StaticNavigation> createStaticNavigationForAccessTransferObjectRelationWithBinding() {
        return (source, ctx) -> {
            StaticNavigation target = ctx.createTarget(StaticNavigation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_STATIC_NAVIGATION_FOR_ACCESS_BINDING, ctx);

            ActorType actor = (ActorType) source.eContainer();

            // Set name
            target.setName("_" + source.getName() + "_selector_" + actor.getName());

            // Set target (entity type from mapped transfer object)
            if (source.getTarget() != null
                    && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                    && ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget()).getMapping() != null) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                hu.blackbelt.judo.meta.esm.structure.Class mappedTarget = targetTO.getMapping().getTarget();
                if (mappedTarget instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) mappedTarget, ctx));
                }
            }

            // Set cardinality with ETL-compatible XMI ID
            Cardinality cardinality = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(cardinality, source, SUFFIX_CARDINALITY_FOR_TRANSFER_OBJECT_RELATION_BINDING, ctx);
            cardinality.setLower(source.getLower());
            cardinality.setUpper(source.getUpper());
            target.setCardinality(cardinality);

            // Set getter expression with ETL-compatible XMI ID
            if (source.getGetterExpression() != null && !source.getGetterExpression().trim().isEmpty()) {
                ReferenceExpressionType expr = ctx.create(ReferenceExpressionType.class);
                TransformationHelper.setElementId(expr, source, SUFFIX_GETTER_EXPRESSION_FOR_ACCESS_BINDING, ctx);
                expr.setExpression(source.getGetterExpression());
                // Set parameterType if input is defined
                if (source.getInput() != null) {
                    hu.blackbelt.judo.meta.psm.service.TransferObjectType inputTO =
                            EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source.getInput(), ctx);
                    if (inputTO != null) {
                        expr.setParameterType(inputTO);
                    }
                }
                target.setGetterExpression(expr);
            }

            // Add to _generated_navigations package (triggers lazy package creation)
            Model esmModel = getContainingModel(actor);
            if (esmModel != null) {
                Package generatedNavPkg = EsmModelExtensions.getPSMGeneratedNavigationNamespaceEquivalent(esmModel, ctx);
                if (generatedNavPkg != null) {
                    addToPackage(generatedNavPkg, target);
                }
            }


            LOG.debug("Created StaticNavigation for access binding: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for Access with unmapped principal or no principal.
     */
    public boolean isAccessWithUnmappedPrincipal(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Access)) {
            return false;
        }
        Boolean generateActors = ctx.getAttribute("generateActors");
        if (generateActors != null && !generateActors) {
            return false;
        }
        Access access = (Access) eObject;
        if (!(access.eContainer() instanceof ActorType)) {
            return false;
        }
        ActorType actor = (ActorType) access.eContainer();
        return actor.getPrincipal() == null || !isMapped(actor.getPrincipal());
    }

    /**
     * Guard for Access with unmapped principal or no principal AND accessType == DERIVED.
     * ETL guard: generateActors and (not s.eContainer.principal.isDefined() or
     *            (s.eContainer.principal.isDefined() and not s.eContainer.principal.isMapped()))
     *            and s.accessType == ESM!AccessType#DERIVED
     */
    public boolean isAccessWithUnmappedPrincipalAndDerived(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!isAccessWithUnmappedPrincipal(eObject, ctx)) {
            return false;
        }
        Access access = (Access) eObject;
        return access.getAccessType() == AccessType.DERIVED;
    }

    // ==================== Claim Rules ====================

    /**
     * Transform ESM Claim to PSM TransferAttribute on ActorType.
     * Claims represent security claims (like email, username) that are mapped to attributes.
     */
    @TransformRule(
        name = "CreateActorTypeClaim",
        description = "Transform ESM Claim to PSM TransferAttribute on ActorType"
    )
    @Transform(type = Claim.class)
    @Guard(method = "isActorClaim")
    public TransformFunction<Claim, TransferAttribute> createActorTypeClaim() {
        return (source, ctx) -> {
            TransferAttribute target = ctx.create(TransferAttribute.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/Claim
            setElementId(target, source, "Claim", ctx);

            // Set name from the referenced attribute
            if (source.getAttribute() != null) {
                target.setName(source.getAttribute().getName());

                // Set dataType from the referenced attribute
                if (source.getAttribute().getDataType() != null) {
                    target.setDataType(EsmTypeExtensions.getPSMEquivalent(source.getAttribute().getDataType(), ctx));
                }

                // Set required from the referenced attribute
                target.setRequired(source.getAttribute().isRequired());
            }

            // Set claimType
            if (source.getClaimType() != null) {
                target.setClaimType(source.getClaimType().getLiteral());
            }

            // Set binding based on attribute's memberType and container
            setClaimBinding(source, target, ctx);

            // Add to parent actor's attributes
            if (source.eContainer() instanceof ActorType) {
                ActorType actor = (ActorType) source.eContainer();
                hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType psmActor = getPSMActorType(actor, ctx);
                if (psmActor != null) {
                    psmActor.getAttributes().add(target);
                }
            }


            LOG.debug("Created ActorType Claim: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for actor claims.
     */
    public boolean isActorClaim(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Claim)) {
            return false;
        }
        Boolean generateActors = ctx.getAttribute("generateActors");
        if (generateActors != null && !generateActors) {
            return false;
        }
        Claim claim = (Claim) eObject;
        if (!(claim.eContainer() instanceof ActorType)) {
            return false;
        }
        ActorType actor = (ActorType) claim.eContainer();
        return !isEffectiveAnonymous(actor);
    }

    /**
     * Set binding for claim attribute based on the source attribute's memberType.
     * The binding is resolved through the TransferAttribute that was created for the source attribute.
     */
    private void setClaimBinding(Claim claim, TransferAttribute target,
                                  hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (claim.getAttribute() == null) {
            return;
        }

        hu.blackbelt.judo.meta.esm.structure.DataMember attr = claim.getAttribute();
        MemberType memberType = attr.getMemberType();
        EObject attrContainer = attr.eContainer();

        // Based on ETL logic from actorType.etl:
        // 1. If attribute has binding and memberType == MAPPED -> get TransferAttribute and use its binding
        // 2. If attribute container is EntityType and memberType == STORED -> use CreateAttribute
        // 3. If attribute has binding pointing to EntityType and memberType == STORED -> get TransferAttribute and use its binding
        // 4. If attribute container is EntityType and memberType == DERIVED -> use CreateDataProperty
        // 5. If attribute container is TransferObjectType and memberType == DERIVED -> get TransferAttribute and use its binding

        if (attr.getBinding() != null && memberType == MemberType.MAPPED) {
            // Mapped attribute on TransferObjectType - the binding points to the entity attribute
            // Resolve the binding through the source attribute's binding (which is a DataMember on EntityType)
            hu.blackbelt.judo.meta.esm.structure.DataFeature binding = attr.getBinding();
            if (binding instanceof hu.blackbelt.judo.meta.esm.structure.DataMember) {
                hu.blackbelt.judo.meta.esm.structure.DataMember boundAttr =
                        (hu.blackbelt.judo.meta.esm.structure.DataMember) binding;
                MemberType boundMemberType = boundAttr.getMemberType();
                if (boundMemberType == MemberType.STORED) {
                    // Binding is a stored attribute on EntityType -> get PSM Attribute
                    // ZETA: Use named equivalent for explicit rule resolution
                    hu.blackbelt.judo.meta.psm.data.Attribute psmAttr =
                            ctx.equivalent(boundAttr, SUFFIX_ATTRIBUTE);
                    if (psmAttr != null) {
                        target.setBinding(psmAttr);
                    }
                } else if (boundMemberType == MemberType.DERIVED) {
                    // Binding is a derived attribute -> get PSM DataProperty
                    // ZETA: Use named equivalent for explicit rule resolution
                    hu.blackbelt.judo.meta.psm.derived.DataProperty psmProp =
                            ctx.equivalent(boundAttr, SUFFIX_DATA_PROPERTY);
                    if (psmProp != null) {
                        target.setBinding(psmProp);
                    }
                }
            }
        } else if (attrContainer instanceof hu.blackbelt.judo.meta.esm.structure.EntityType
                && memberType == MemberType.STORED) {
            // Stored attribute on EntityType -> binding is the PSM Attribute
            // ZETA: Use named equivalent for explicit rule resolution
            hu.blackbelt.judo.meta.psm.data.Attribute psmAttr =
                    ctx.equivalent(attr, SUFFIX_ATTRIBUTE);
            if (psmAttr != null) {
                target.setBinding(psmAttr);
            }
        } else if (attr.getBinding() != null
                && attr.getBinding().eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType
                && memberType == MemberType.STORED) {
            // Stored attribute with binding pointing to EntityType
            // Get the TransferAttribute created for default TO and use its binding
            // ZETA: Use type-based equivalent since multiple rules create TransferAttribute
            TransferAttribute psmTransferAttr =
                    ctx.equivalent(attr, TransferAttribute.class);
            if (psmTransferAttr != null && psmTransferAttr.getBinding() != null) {
                target.setBinding(psmTransferAttr.getBinding());
            }
        } else if (attrContainer instanceof hu.blackbelt.judo.meta.esm.structure.EntityType
                && memberType == MemberType.DERIVED) {
            // Derived attribute on EntityType -> binding is DataProperty
            // ZETA: Use named equivalent for explicit rule resolution
            hu.blackbelt.judo.meta.psm.derived.DataProperty psmProp =
                    ctx.equivalent(attr, SUFFIX_DATA_PROPERTY);
            if (psmProp != null) {
                target.setBinding(psmProp);
            }
        } else if (attrContainer instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                && !(attrContainer instanceof hu.blackbelt.judo.meta.esm.structure.EntityType)
                && memberType == MemberType.DERIVED) {
            // Derived attribute on TransferObjectType
            // Get the TransferAttribute and use its binding
            // ZETA: Use type-based equivalent since multiple rules create TransferAttribute
            TransferAttribute psmTransferAttr =
                    ctx.equivalent(attr, TransferAttribute.class);
            if (psmTransferAttr != null && psmTransferAttr.getBinding() != null) {
                target.setBinding(psmTransferAttr.getBinding());
            }
        } else if (memberType != MemberType.TRANSIENT) {
            LOG.warn("Unsupported claim attribute: {}.{}",
                    attrContainer instanceof hu.blackbelt.judo.meta.esm.namespace.NamespaceElement
                            ? ((hu.blackbelt.judo.meta.esm.namespace.NamespaceElement) attrContainer).getName()
                            : "?",
                    attr.getName());
        }
    }

    /**
     * Get the PSM ActorType equivalent for an ESM ActorType.
     */
    private hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType getPSMActorType(
            ActorType actor, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // AbstractActorType is the common interface for ActorType and MappedActorType
        // ZETA: Use named equivalent for explicit rule resolution
        if (actor.getPrincipal() == null) {
            return ctx.equivalent(actor, "CreateActorTypeWithoutPrincipal");
        } else if (!isMapped(actor.getPrincipal())) {
            return ctx.equivalent(actor, CREATE_ACTOR_TYPE);
        } else {
            return ctx.equivalent(actor, CREATE_MAPPED_ACTOR_TYPE);
        }
    }

    /**
     * Get namespace element FQ name.
     * Includes Model name, Package names, and element name.
     */
    private String getNamespaceElementFQName(hu.blackbelt.judo.meta.esm.namespace.NamespaceElement element) {
        return EsmNamespaceElementExtensions.getNamespaceElementFQName(element);
    }

    // ==================== Helper Methods ====================

    private boolean isMapped(hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot) {
        return tot.getMapping() != null;
    }

    private boolean isEffectiveAnonymous(ActorType actor) {
        // Match ESM ActorType.isEffectiveAnonymous() logic:
        // If principal is null -> return isAnonymous()
        // If principal is mapped -> return false (never anonymous)
        // Else -> return isAnonymous()
        return actor.isEffectiveAnonymous();
    }

    private Model getContainingModel(ActorType actor) {
        EObject container = actor.eContainer();
        while (container != null) {
            if (container instanceof Model) {
                return (Model) container;
            }
            container = container.eContainer();
        }
        return null;
    }

    private boolean isCreateAllowed(Access access) {
        return access.isCreateAllowed();
    }

    /**
     * Check if update is allowed for the access.
     * ETL: if (s.isUpdateAllowed()) { t.embeddedUpdate = true; }
     */
    private boolean isUpdateAllowed(Access access) {
        return access.isUpdateAllowed();
    }

    /**
     * Check if delete is allowed for the access.
     * ETL: if (s.isDeleteAllowed()) { t.embeddedDelete = true; }
     */
    private boolean isDeleteAllowed(Access access) {
        return access.isDeleteAllowed();
    }
}
