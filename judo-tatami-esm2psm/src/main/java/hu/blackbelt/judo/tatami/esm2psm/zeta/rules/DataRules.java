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

import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.InvariantConstraint;
import hu.blackbelt.judo.meta.psm.derived.LogicalExpressionType;
import hu.blackbelt.judo.meta.esm.structure.EntitySequence;
import hu.blackbelt.judo.meta.esm.structure.Generalization;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.NamespaceSequence;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.PrimitiveTypedElement;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.Sequence;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.psm.data.AssociationEnd;
import hu.blackbelt.judo.meta.psm.data.Attribute;
import hu.blackbelt.judo.meta.psm.data.Containment;
import hu.blackbelt.judo.meta.esm.structure.StaticData;
import hu.blackbelt.judo.meta.esm.structure.StaticNavigation;
import hu.blackbelt.judo.meta.psm.derived.DataExpressionType;
import hu.blackbelt.judo.meta.psm.derived.DataProperty;
import hu.blackbelt.judo.meta.psm.derived.NavigationProperty;
import hu.blackbelt.judo.meta.psm.derived.ReferenceExpressionType;
import hu.blackbelt.judo.meta.psm.type.Cardinality;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmEntityTypeExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmNamespaceElementExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmTransferObjectTypeExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmTypeExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper;
import hu.blackbelt.judo.zeta.annotation.*;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.*;
import static hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper.*;

/**
 * Zeta transformation rules for ESM data elements (entities, attributes, relations, sequences).
 *
 * <p>ETL Sources:
 * <ul>
 *   <li>transformations/psm/modules/data/entityType.etl</li>
 *   <li>transformations/psm/modules/data/primitiveTypedElement.etl</li>
 *   <li>transformations/psm/modules/data/referenceTypedElement.etl</li>
 *   <li>transformations/psm/modules/data/sequence.etl</li>
 * </ul>
 * </p>
 */
@TransformationContext(
    source = hu.blackbelt.judo.meta.esm.structure.EntityType.class,
    target = hu.blackbelt.judo.meta.psm.data.EntityType.class
)
public class DataRules {

    private static final Logger LOG = LoggerFactory.getLogger(DataRules.class);

    public DataRules() {
        // Required by Zeta framework
    }

    // ==================== Entity Type Rules ====================

    /**
     * Transform ESM EntityType to PSM EntityType.
     */
    @TransformRule(
        name = SUFFIX_ENTITY_TYPE,
        description = "Transform ESM EntityType to PSM EntityType"
    )
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Transform(type = hu.blackbelt.judo.meta.esm.structure.EntityType.class)
    @Guard(method = "isEntityType")
    public TransformFunction<hu.blackbelt.judo.meta.esm.structure.EntityType, hu.blackbelt.judo.meta.psm.data.EntityType> createEntityType() {
        return (source, ctx) -> {
            // Check if already created (fast path for parallel execution)
            EObject existing = ctx.getElementResolutionCache().getByRule(source, SUFFIX_ENTITY_TYPE);
            if (existing instanceof hu.blackbelt.judo.meta.psm.data.EntityType) {
                return (hu.blackbelt.judo.meta.psm.data.EntityType) existing;
            }

            // Synchronize on source to prevent parallel duplicates (double-checked locking)
            synchronized (source) {
                existing = ctx.getElementResolutionCache().getByRule(source, SUFFIX_ENTITY_TYPE);
                if (existing instanceof hu.blackbelt.judo.meta.psm.data.EntityType) {
                    return (hu.blackbelt.judo.meta.psm.data.EntityType) existing;
                }

            // Use createTarget() so @Extends inheritance returns the pre-created target
            // instead of creating a second object with the same XMI ID (collision)
            hu.blackbelt.judo.meta.psm.data.EntityType target =
                    TransformationHelper.createTargetWithId(ctx, hu.blackbelt.judo.meta.psm.data.EntityType.class, source, SUFFIX_ENTITY_TYPE);

            // Pre-register in cache for parent rules AND own rule name to find
            ctx.getElementResolutionCache().addMapping(source, SUFFIX_ENTITY_TYPE, target, false);
            ctx.getElementResolutionCache().addMapping(source, CREATE_NAMED_ELEMENT, target, false);
            ctx.getElementResolutionCache().addMapping(source, CREATE_NAMESPACE_ELEMENT, target, false);

            // Set name and documentation (parent rules are no longer called)
            target.setName(source.getName());
            target.setDocumentation(source.getDocumentation());

            // Add to parent namespace
            hu.blackbelt.judo.meta.psm.namespace.Namespace parentNamespace =
                    EsmNamespaceElementExtensions.getParentPSMNamespace(source, ctx);
            if (parentNamespace != null) {
                // Check if already in namespace to avoid duplicates (synchronized to prevent concurrent modification)
                synchronized (parentNamespace.getElements()) {
                    boolean alreadyAdded = parentNamespace.getElements().stream()
                            .anyMatch(e -> e == target);
                    if (!alreadyAdded) {
                        parentNamespace.getElements().add(target);
                        LOG.debug("Added EntityType {} to namespace {}", target.getName(), parentNamespace.getName());
                    } else {
                        LOG.warn("ZETA: EntityType {} already in namespace {}", target.getName(), parentNamespace.getName());
                    }
                }
            } else {
                LOG.warn("ZETA WARNING: EntityType {} has no parent namespace!", source.getName());
            }

            target.setAbstract(source.isAbstract());

            // Handle inheritance - add supertype references
            for (Generalization generalization : source.getGeneralizations()) {
                hu.blackbelt.judo.meta.esm.structure.Class superClass = generalization.getTarget();
                if (superClass instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    hu.blackbelt.judo.meta.esm.structure.EntityType superType =
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) superClass;
                    hu.blackbelt.judo.meta.psm.data.EntityType psmSuperType =
                            EsmEntityTypeExtensions.getPSMEquivalent(superType, ctx);
                    target.getSuperEntityTypes().add(psmSuperType);
                }
            }

            // Set default representation using the explicit rule name
            // Note: ServiceRules uses "CreateDefaultMappedTransferObjectTypeForEntity" as the rule name
            hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType defaultTO =
                    ctx.executeParentRule("CreateDefaultMappedTransferObjectTypeForEntity", source);
            target.setDefaultRepresentation(defaultTO);


            LOG.debug("Created EntityType: {}", target.getName());

            return target;
            } // synchronized
        };
    }

    // ==================== Primitive Typed Element Rules ====================

    /**
     * Abstract rule for PrimitiveTypedElement.
     * Maps required flag and dataType reference.
     *
     * Note: This abstract rule expects the target to be pre-cached by the concrete rule.
     * Concrete rules should create the target and register it in the cache before calling executeParentRule().
     */
    @TransformRule(
        name = CREATE_PRIMITIVE_TYPED_ELEMENT,
        description = "Abstract transformation for PrimitiveTypedElement"
    )
    @Abstract
    @Extends(CREATE_NAMED_ELEMENT)
    @Guard(method = "isPrimitiveTypedElement")
    public TransformFunction<PrimitiveTypedElement, hu.blackbelt.judo.meta.psm.data.PrimitiveTypedElement> createPrimitiveTypedElement() {
        return (source, ctx) -> {
            // Abstract rule - look up target from cache (concrete rules pre-register their targets)
            return ctx.getElementResolutionCache().getByRule(source, CREATE_PRIMITIVE_TYPED_ELEMENT);
        };
    }

    /**
     * Transform ESM DataMember (stored) to PSM Attribute.
     */
    @TransformRule(
        name = SUFFIX_ATTRIBUTE,
        description = "Transform ESM DataMember to PSM Attribute"
    )
    @Extends(CREATE_PRIMITIVE_TYPED_ELEMENT)
    @Transform(type = DataMember.class)
    @Guard(method = "isStoredDataMember")
    public TransformFunction<DataMember, Attribute> createAttribute() {
        return (source, ctx) -> {
            // Create concrete target first and pre-register for parent rules
            Attribute target = createAndRegister(source, ctx, Attribute.class,
                    CREATE_NAMED_ELEMENT, CREATE_PRIMITIVE_TYPED_ELEMENT);

            // Set name and documentation (parent rules are no longer called)
            target.setName(source.getName());
            target.setDocumentation(source.getDocumentation());

            // Set required and dataType (from PrimitiveTypedElement parent)
            target.setRequired(source.isRequired());
            if (source.getDataType() != null) {
                target.setDataType(EsmTypeExtensions.getPSMEquivalent(source.getDataType(), ctx));
            }

            target.setIdentifier(source.isIdentifier());

            // Add to parent entity
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent((hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                psmEntity.getAttributes().add(target);
            }


            LOG.debug("Created Attribute: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for stored DataMember.
     */
    public boolean isStoredDataMember(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataMember)) {
            return false;
        }
        DataMember dataMember = (DataMember) eObject;
        return dataMember.getMemberType() == MemberType.STORED;
    }

    // ==================== Reference Typed Element Rules ====================

    /**
     * Lazy rule to create Cardinality for ReferenceTypedElement.
     */
    @TransformRule(
        name = SUFFIX_CARDINALITY_FOR_REFERENCE_TYPED_ELEMENT,
        description = "Create Cardinality for reference typed elements"
    )
    @Lazy
    @Guard(method = "isReferenceTypedElement")
    public TransformFunction<ReferenceTypedElement, Cardinality> createCardinalityForReferenceTypedElement() {
        return (source, ctx) -> {
            // Use create() to avoid adding to resource root
            Cardinality target = ctx.create(Cardinality.class);
            setElementId(target, source, SUFFIX_CARDINALITY_FOR_REFERENCE_TYPED_ELEMENT, ctx);

            target.setUpper(source.getUpper());
            target.setLower(source.getLower());

            return target;
        };
    }

    /**
     * Transform ESM OneWayRelationMember (containment) to PSM Containment.
     */
    @TransformRule(
        name = SUFFIX_CONTAINMENT,
        description = "Transform ESM containment relation to PSM Containment"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = OneWayRelationMember.class)
    @Guard(method = "isStoredContainment")
    public TransformFunction<OneWayRelationMember, Containment> createContainment() {
        return (source, ctx) -> {
            // Create concrete target first and pre-register for parent rules
            Containment target = createAndRegister(source, ctx, Containment.class, CREATE_NAMED_ELEMENT, SUFFIX_CONTAINMENT);

            // Set cardinality - use explicit rule name
            target.setCardinality(ctx.executeParentRule(SUFFIX_CARDINALITY_FOR_REFERENCE_TYPED_ELEMENT, source));

            // Set target entity type
            if (source.getTarget() != null) {
                hu.blackbelt.judo.meta.esm.structure.Class targetClass = source.getTarget();
                if (targetClass instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) targetClass, ctx));
                }
            }

            // Add to parent entity
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent((hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                psmEntity.getRelations().add(target);
            }


            LOG.debug("Created Containment: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for stored containment relation.
     */
    public boolean isStoredContainment(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OneWayRelationMember) || eObject instanceof TwoWayRelationMember) {
            return false;
        }
        OneWayRelationMember relation = (OneWayRelationMember) eObject;
        return relation.getMemberType() == MemberType.STORED && relation.isComposition();
    }

    /**
     * Transform ESM OneWayRelationMember (association) to PSM AssociationEnd without partner.
     */
    @TransformRule(
        name = SUFFIX_ASSOCIATION_END_WITHOUT_PARTNER,
        description = "Transform ESM one-way association to PSM AssociationEnd"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = OneWayRelationMember.class)
    @Guard(method = "isStoredAssociation")
    public TransformFunction<OneWayRelationMember, AssociationEnd> createAssociationEndWithoutPartner() {
        return (source, ctx) -> {
            // Create concrete target first and pre-register for parent, this rule, and generic suffix
            // Use WithRuleName to set XMI ID suffix to "AssociationEndWithoutPartner" (matches ETL convention)
            AssociationEnd target = createAndRegisterWithRuleName(source, ctx, AssociationEnd.class,
                    SUFFIX_ASSOCIATION_END_WITHOUT_PARTNER, CREATE_NAMED_ELEMENT, SUFFIX_ASSOCIATION_END_WITHOUT_PARTNER, SUFFIX_ASSOCIATION_END);

            // Set cardinality
            target.setCardinality(ctx.executeParentRule(SUFFIX_CARDINALITY_FOR_REFERENCE_TYPED_ELEMENT, source));

            target.setReverseCascadeDelete(source.isReverseCascadeDelete());

            // Set target entity type
            if (source.getTarget() != null) {
                hu.blackbelt.judo.meta.esm.structure.Class targetClass = source.getTarget();
                if (targetClass instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) targetClass, ctx));
                }
            }

            // Add to parent entity
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent((hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                psmEntity.getRelations().add(target);
            }


            LOG.debug("Created AssociationEnd: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for stored association (not containment).
     */
    public boolean isStoredAssociation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OneWayRelationMember) || eObject instanceof TwoWayRelationMember) {
            return false;
        }
        OneWayRelationMember relation = (OneWayRelationMember) eObject;
        return relation.getMemberType() == MemberType.STORED && !relation.isComposition();
    }

    /**
     * Transform ESM TwoWayRelationMember to PSM AssociationEnd with partner.
     */
    @TransformRule(
        name = SUFFIX_ASSOCIATION_END_WITH_PARTNER,
        description = "Transform ESM two-way association to PSM AssociationEnd with partner"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = TwoWayRelationMember.class)
    @Guard(method = "isTwoWayRelationMember")
    public TransformFunction<TwoWayRelationMember, AssociationEnd> createAssociationEndWithPartner() {
        return (source, ctx) -> {
            // Create concrete target first and pre-register for parent, this rule, and generic suffix
            // Use WithRuleName to set XMI ID suffix to "AssociationEndWithPartner" (matches ETL convention)
            AssociationEnd target = createAndRegisterWithRuleName(source, ctx, AssociationEnd.class,
                    SUFFIX_ASSOCIATION_END_WITH_PARTNER, CREATE_NAMED_ELEMENT, SUFFIX_ASSOCIATION_END_WITH_PARTNER, SUFFIX_ASSOCIATION_END);

            // Set cardinality
            target.setCardinality(ctx.executeParentRule(SUFFIX_CARDINALITY_FOR_REFERENCE_TYPED_ELEMENT, source));

            target.setReverseCascadeDelete(source.isReverseCascadeDelete());

            // Try to set partner if it has already been transformed
            // This works for the second relation in a bidirectional pair
            // ZETA: Use named equivalent for explicit rule resolution
            if (source.getPartner() != null) {
                // Try both the specific suffix and the generic suffix for partner lookup
                AssociationEnd partner = ctx.equivalent(source.getPartner(), SUFFIX_ASSOCIATION_END_WITH_PARTNER);
                if (partner == null) {
                    partner = ctx.equivalent(source.getPartner(), SUFFIX_ASSOCIATION_END);
                }
                if (partner != null) {
                    target.setPartner(partner);
                    // Also set the reverse partner
                    if (partner.getPartner() == null) {
                        partner.setPartner(target);
                    }
                    LOG.debug("Set bidirectional partner: {} <-> {}", target.getName(), partner.getName());
                }
            }

            // Set target entity type
            if (source.getTarget() != null) {
                hu.blackbelt.judo.meta.esm.structure.Class targetClass = source.getTarget();
                if (targetClass instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) targetClass, ctx));
                }
            }

            // Add to parent entity
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent((hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                psmEntity.getRelations().add(target);
            }


            LOG.debug("Created AssociationEnd: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for TwoWayRelationMember.
     */
    public boolean isTwoWayRelationMember(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof TwoWayRelationMember;
    }

    // ==================== Sequence Rules ====================

    /**
     * Abstract rule for Sequence.
     *
     * Note: This abstract rule expects the target to be pre-cached by the concrete rule.
     * Concrete rules should create the target and register it in the cache before calling executeParentRule().
     */
    @TransformRule(
        name = CREATE_SEQUENCE,
        description = "Abstract transformation for Sequence"
    )
    @Abstract
    @Guard(method = "isSequence")
    public TransformFunction<Sequence, hu.blackbelt.judo.meta.psm.data.Sequence> createSequence() {
        return (source, ctx) -> {
            // Abstract rule - look up target from cache (concrete rules pre-register their targets)
            return ctx.getElementResolutionCache().getByRule(source, CREATE_SEQUENCE);
        };
    }

    /**
     * Transform ESM EntitySequence to PSM EntitySequence.
     */
    @TransformRule(
        name = SUFFIX_ENTITY_SEQUENCE,
        description = "Transform ESM EntitySequence to PSM EntitySequence"
    )
    @Extends(CREATE_SEQUENCE)
    @Transform(type = EntitySequence.class)
    @Guard(method = "isEntitySequence")
    public TransformFunction<EntitySequence, hu.blackbelt.judo.meta.psm.data.EntitySequence> createEntitySequence() {
        return (source, ctx) -> {
            // Create concrete target first and pre-register for parent rules
            hu.blackbelt.judo.meta.psm.data.EntitySequence target = createAndRegister(source, ctx,
                    hu.blackbelt.judo.meta.psm.data.EntitySequence.class, CREATE_SEQUENCE);

            // Set base properties
            target.setName(source.getName());
            target.setDocumentation(source.getDocumentation());

            // Set sequence-specific properties (from Sequence parent)
            target.setInitialValue((long) source.getInitialValue());
            target.setIncrement((long) source.getIncrement());

            // Add to parent entity
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent((hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                psmEntity.getSequences().add(target);
            }


            LOG.debug("Created entity sequence: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for EntitySequence.
     */
    public boolean isEntitySequence(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof EntitySequence;
    }

    /**
     * Transform ESM NamespaceSequence to PSM NamespaceSequence.
     */
    @TransformRule(
        name = SUFFIX_NAMESPACE_SEQUENCE,
        description = "Transform ESM NamespaceSequence to PSM NamespaceSequence"
    )
    @Extends(CREATE_SEQUENCE)
    @Transform(type = NamespaceSequence.class)
    @Guard(method = "isNamespaceSequence")
    public TransformFunction<NamespaceSequence, hu.blackbelt.judo.meta.psm.data.NamespaceSequence> createNamespaceSequence() {
        return (source, ctx) -> {
            // Create concrete target first and pre-register for parent rules
            hu.blackbelt.judo.meta.psm.data.NamespaceSequence target = createAndRegister(source, ctx,
                    hu.blackbelt.judo.meta.psm.data.NamespaceSequence.class, CREATE_SEQUENCE);

            // Set base properties
            target.setName(source.getName());
            target.setDocumentation(source.getDocumentation());

            // Set sequence-specific properties (from Sequence parent)
            target.setInitialValue((long) source.getInitialValue());
            target.setIncrement((long) source.getIncrement());

            // Add to parent namespace
            hu.blackbelt.judo.meta.psm.namespace.Namespace parentNamespace =
                    EsmNamespaceElementExtensions.getParentPSMNamespace(source, ctx);
            TransformationHelper.addToNamespace(parentNamespace, target);


            LOG.debug("Created namespace sequence: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for NamespaceSequence.
     */
    public boolean isNamespaceSequence(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof NamespaceSequence;
    }

    /**
     * Guard for EntityType.
     */
    public boolean isEntityType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof hu.blackbelt.judo.meta.esm.structure.EntityType;
    }

    /**
     * Guard for ReferenceTypedElement.
     */
    public boolean isReferenceTypedElement(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof ReferenceTypedElement;
    }

    /**
     * Guard for PrimitiveTypedElement.
     */
    public boolean isPrimitiveTypedElement(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof PrimitiveTypedElement;
    }

    /**
     * Guard for Sequence.
     */
    public boolean isSequence(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof Sequence;
    }

    // ==================== Derived Property Rules ====================

    /**
     * Transform ESM DERIVED DataMember on EntityType to PSM DataProperty.
     * ETL equivalent: CreateDataProperty
     */
    @TransformRule(
        name = SUFFIX_DATA_PROPERTY,
        description = "Transform ESM DERIVED DataMember on EntityType to PSM DataProperty"
    )
    @Extends(CREATE_PRIMITIVE_TYPED_ELEMENT)
    @Transform(type = DataMember.class)
    @Guard(method = "isDerivedDataMemberOnEntityType")
    public TransformFunction<DataMember, DataProperty> createDataProperty() {
        return (source, ctx) -> {
            // Check if already created (fast path for parallel execution)
            EObject existing = ctx.getElementResolutionCache().getByRule(source, SUFFIX_DATA_PROPERTY);
            if (existing instanceof DataProperty) {
                return (DataProperty) existing;
            }

            // Synchronize on source to prevent parallel duplicates (double-checked locking)
            synchronized (source) {
                existing = ctx.getElementResolutionCache().getByRule(source, SUFFIX_DATA_PROPERTY);
                if (existing instanceof DataProperty) {
                    return (DataProperty) existing;
                }

            DataProperty target = TransformationHelper.createTargetWithId(ctx, DataProperty.class, source, SUFFIX_DATA_PROPERTY);

            // Pre-register in cache so ctx.equivalent(source, SUFFIX_DATA_PROPERTY) finds it
            ctx.getElementResolutionCache().addMapping(source, SUFFIX_DATA_PROPERTY, target, false);

            // Set name
            target.setName(source.getName());

            // Set required and dataType
            target.setRequired(source.isRequired());
            if (source.getDataType() != null) {
                target.setDataType(EsmTypeExtensions.getPSMEquivalent(source.getDataType(), ctx));
            }

            // Set getter expression - ETL uses GetterExpressionForDataProperty
            if (source.getGetterExpression() != null && !source.getGetterExpression().trim().isEmpty()) {
                DataExpressionType expr = ctx.create(DataExpressionType.class);
                TransformationHelper.setElementId(expr, source, "GetterExpressionForDataProperty", ctx);
                expr.setExpression(source.getGetterExpression());
                // Query input -> parameterType (ETL expressionType.etl: t.parameterType = s.input.getPSMTransferObjectTypeEquivalent()).
                // Without it asm2expression cannot resolve "input". See change: split-etl-artifacts.
                if (source.getInput() != null) {
                    hu.blackbelt.judo.meta.psm.service.TransferObjectType inputTO =
                            EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source.getInput(), ctx);
                    if (inputTO != null) {
                        expr.setParameterType(inputTO);
                    }
                }
                target.setGetterExpression(expr);
            }

            // Add to parent entity's dataProperties
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent((hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                if (psmEntity != null) {
                    psmEntity.getDataProperties().add(target);
                }
            }


            LOG.debug("Created DataProperty: {}", target.getName());
            return target;
            } // synchronized
        };
    }

    /**
     * Guard for DERIVED DataMember on EntityType.
     */
    public boolean isDerivedDataMemberOnEntityType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataMember)) {
            return false;
        }
        DataMember dm = (DataMember) eObject;
        EObject container = dm.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType)) {
            return false;
        }
        return dm.getMemberType() == MemberType.DERIVED;
    }

    /**
     * Transform ESM DERIVED OneWayRelationMember on EntityType to PSM NavigationProperty.
     * ETL equivalent: CreateNavigationProperty
     */
    @TransformRule(
        name = SUFFIX_NAVIGATION_PROPERTY,
        description = "Transform ESM DERIVED OneWayRelationMember on EntityType to PSM NavigationProperty"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = OneWayRelationMember.class)
    @Guard(method = "isDerivedRelationOnEntityType")
    public TransformFunction<OneWayRelationMember, NavigationProperty> createNavigationProperty() {
        return (source, ctx) -> {
            // Check if already created (fast path for parallel execution)
            EObject existing = ctx.getElementResolutionCache().getByRule(source, SUFFIX_NAVIGATION_PROPERTY);
            if (existing instanceof NavigationProperty) {
                return (NavigationProperty) existing;
            }

            // Synchronize on source to prevent parallel duplicates (double-checked locking)
            synchronized (source) {
                existing = ctx.getElementResolutionCache().getByRule(source, SUFFIX_NAVIGATION_PROPERTY);
                if (existing instanceof NavigationProperty) {
                    return (NavigationProperty) existing;
                }

            NavigationProperty target = TransformationHelper.createTargetWithId(ctx, NavigationProperty.class, source, SUFFIX_NAVIGATION_PROPERTY);

            // Pre-register in cache so ctx.equivalent(source, SUFFIX_NAVIGATION_PROPERTY) finds it
            ctx.getElementResolutionCache().addMapping(source, SUFFIX_NAVIGATION_PROPERTY, target, false);

            // Set name
            target.setName(source.getName());

            // Set cardinality
            target.setCardinality(ctx.executeParentRule(SUFFIX_CARDINALITY_FOR_REFERENCE_TYPED_ELEMENT, source));

            // Set target entity type
            if (source.getTarget() != null) {
                hu.blackbelt.judo.meta.esm.structure.Class targetClass = source.getTarget();
                if (targetClass instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) targetClass, ctx));
                }
            }

            // Set getter expression - ETL uses GetterExpressionForNavigationProperty
            if (source.getGetterExpression() != null && !source.getGetterExpression().trim().isEmpty()) {
                ReferenceExpressionType expr = ctx.create(ReferenceExpressionType.class);
                TransformationHelper.setElementId(expr, source, "GetterExpressionForNavigationProperty", ctx);
                expr.setExpression(source.getGetterExpression());
                // Query input -> parameterType (ETL expressionType.etl: t.parameterType = s.input.getPSMTransferObjectTypeEquivalent()).
                // Without it asm2expression cannot resolve "input". See change: split-etl-artifacts.
                if (source.getInput() != null) {
                    hu.blackbelt.judo.meta.psm.service.TransferObjectType inputTO =
                            EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source.getInput(), ctx);
                    if (inputTO != null) {
                        expr.setParameterType(inputTO);
                    }
                }
                target.setGetterExpression(expr);
            }

            // Add to parent entity's navigationProperties
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent((hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                if (psmEntity != null) {
                    psmEntity.getNavigationProperties().add(target);
                }
            }


            LOG.debug("Created NavigationProperty: {}", target.getName());
            return target;
            } // synchronized
        };
    }

    /**
     * Guard for DERIVED OneWayRelationMember on EntityType.
     */
    public boolean isDerivedRelationOnEntityType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OneWayRelationMember) || eObject instanceof TwoWayRelationMember) {
            return false;
        }
        OneWayRelationMember rm = (OneWayRelationMember) eObject;
        EObject container = rm.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType)) {
            return false;
        }
        return rm.getMemberType() == MemberType.DERIVED;
    }

    // ==================== Static Data and Navigation Rules ====================

    /**
     * Transform standalone ESM StaticData to PSM StaticData.
     * ETL equivalent: CreateStaticData (from primitiveAccessor.etl)
     */
    @TransformRule(
        name = SUFFIX_STATIC_DATA,
        description = "Create PSM StaticData from ESM StaticData"
    )
    @Greedy
    @Transform(type = StaticData.class)
    public TransformFunction<StaticData, hu.blackbelt.judo.meta.psm.derived.StaticData> createStaticData() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.derived.StaticData target =
                    ctx.create(hu.blackbelt.judo.meta.psm.derived.StaticData.class);
            target.setName(source.getName());

            // Set data type
            if (source.getDataType() != null) {
                target.setDataType(EsmTypeExtensions.getPSMEquivalent(source.getDataType(), ctx));
            }

            // Set getter expression
            if (source.getGetterExpression() != null && !source.getGetterExpression().isEmpty()) {
                DataExpressionType getterExpr = ctx.create(DataExpressionType.class);
                getterExpr.setExpression(source.getGetterExpression());
                target.setGetterExpression(getterExpr);
            }

            // Add to parent namespace
            hu.blackbelt.judo.meta.psm.namespace.Namespace parentNamespace =
                    EsmNamespaceElementExtensions.getParentPSMNamespace(source, ctx);
            TransformationHelper.addToNamespace(parentNamespace, target);


            LOG.debug("Created StaticData: {}", target.getName());
            return target;
        };
    }

    /**
     * Transform standalone ESM StaticNavigation to PSM StaticNavigation.
     * ETL equivalent: CreateStaticNavigation (from referenceAccessor.etl)
     */
    @TransformRule(
        name = SUFFIX_STATIC_NAVIGATION,
        description = "Create PSM StaticNavigation from ESM StaticNavigation"
    )
    @Greedy
    @Transform(type = StaticNavigation.class)
    public TransformFunction<StaticNavigation, hu.blackbelt.judo.meta.psm.derived.StaticNavigation> createStaticNavigation() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.derived.StaticNavigation target =
                    ctx.create(hu.blackbelt.judo.meta.psm.derived.StaticNavigation.class);
            target.setName(source.getName());

            // Set cardinality
            Cardinality cardinality = ctx.create(Cardinality.class);
            cardinality.setLower(source.getLower());
            cardinality.setUpper(source.getUpper());
            target.setCardinality(cardinality);

            // Set getter expression
            if (source.getGetterExpression() != null && !source.getGetterExpression().isEmpty()) {
                ReferenceExpressionType getterExpr = ctx.create(ReferenceExpressionType.class);
                getterExpr.setExpression(source.getGetterExpression());
                target.setGetterExpression(getterExpr);
            }

            // Set target entity type
            if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                        (hu.blackbelt.judo.meta.esm.structure.EntityType) source.getTarget(), ctx));
            }

            // Add to parent namespace
            hu.blackbelt.judo.meta.psm.namespace.Namespace parentNamespace =
                    EsmNamespaceElementExtensions.getParentPSMNamespace(source, ctx);
            TransformationHelper.addToNamespace(parentNamespace, target);


            LOG.debug("Created StaticNavigation: {}", target.getName());
            return target;
        };
    }

    // ==================== Constraint Rules ====================

    /**
     * Transform ESM InvariantConstraint to PSM InvariantConstraint.
     * ETL equivalent: CreateInvariantConstraint (from invariantConstraint.etl)
     */
    @TransformRule(
        name = SUFFIX_INVARIANT_CONSTRAINT,
        description = "Create PSM InvariantConstraint from ESM InvariantConstraint"
    )
    @Greedy
    @Transform(type = InvariantConstraint.class)
    public TransformFunction<InvariantConstraint, hu.blackbelt.judo.meta.psm.constraint.InvariantConstraint> createInvariantConstraint() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.constraint.InvariantConstraint target =
                    ctx.create(hu.blackbelt.judo.meta.psm.constraint.InvariantConstraint.class);
            target.setName(source.getName());

            // Create LogicalExpressionType for the constraint expression
            if (source.getExpression() != null && !source.getExpression().isEmpty()) {
                LogicalExpressionType expressionType = ctx.create(LogicalExpressionType.class);
                expressionType.setExpression(source.getExpression());
                target.setExpression(expressionType);
            }

            // Add to parent entity type's constraints
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(
                                (hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                if (psmEntity != null) {
                    psmEntity.getConstraints().add(target);
                }
            }


            LOG.debug("Created InvariantConstraint: {}", target.getName());
            return target;
        };
    }
}
