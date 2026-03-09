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
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RangeType;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.psm.data.AssociationEnd;
import hu.blackbelt.judo.meta.psm.data.Attribute;
import hu.blackbelt.judo.meta.psm.data.Containment;
import hu.blackbelt.judo.meta.psm.derived.DataProperty;
import hu.blackbelt.judo.meta.psm.derived.NavigationProperty;
import hu.blackbelt.judo.meta.psm.derived.ReferenceExpressionType;
import hu.blackbelt.judo.meta.psm.derived.StaticNavigation;
import hu.blackbelt.judo.meta.psm.service.BoundTransferOperation;
import hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType;
import hu.blackbelt.judo.meta.psm.service.TransferAttribute;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType;
import hu.blackbelt.judo.meta.psm.type.Cardinality;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmEntityTypeExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmModelExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmNamespaceElementExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmPackageExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmTransferObjectTypeExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmTypeExtensions;
import hu.blackbelt.judo.zeta.annotation.*;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper;

import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.*;
import static hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper.createAndRegister;
import static hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper.createAndRegisterWithRuleName;
import static hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper.setXmiId;
import static hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper.getEsmId;

/**
 * Zeta transformation rules for ESM service elements (transfer objects, operations).
 *
 * <p>ETL Sources:
 * <ul>
 *   <li>transformations/psm/modules/service/transferObjectType.etl</li>
 *   <li>transformations/psm/modules/service/transferAttribute.etl</li>
 *   <li>transformations/psm/modules/service/transferObjectRelation.etl</li>
 *   <li>transformations/psm/modules/service/operation.etl</li>
 * </ul>
 * </p>
 */
@TransformationContext(
    source = hu.blackbelt.judo.meta.esm.structure.TransferObjectType.class,
    target = hu.blackbelt.judo.meta.psm.service.TransferObjectType.class
)
public class ServiceRules {

    private static final Logger LOG = LoggerFactory.getLogger(ServiceRules.class);

    public ServiceRules() {
        // Required by Zeta framework
    }

    // ==================== Transfer Object Type Rules ====================

    /**
     * Transform ESM TransferObjectType with mapping to PSM MappedTransferObjectType.
     */
    @TransformRule(
        name = CREATE_MAPPED_TRANSFER_OBJECT_TYPE,
        description = "Transform ESM mapped TransferObjectType to PSM MappedTransferObjectType"
    )
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Transform(type = hu.blackbelt.judo.meta.esm.structure.TransferObjectType.class)
    @Guard(method = "isMappedTransferObject")
    public TransformFunction<hu.blackbelt.judo.meta.esm.structure.TransferObjectType, MappedTransferObjectType> createMappedTransferObjectType() {
        return (source, ctx) -> {
            LOG.debug("CreateMappedTransferObjectType: Processing TransferObjectType '{}'", source.getName());

            // Create concrete target first and pre-register for parent rules
            MappedTransferObjectType target = createAndRegister(source, ctx, MappedTransferObjectType.class,
                    CREATE_NAMED_ELEMENT, CREATE_NAMESPACE_ELEMENT);
            LOG.debug("CreateMappedTransferObjectType: Created MappedTransferObjectType '{}'", target.getName());

            // Set name and documentation (parent rules are no longer called)
            target.setName(source.getName());
            target.setDocumentation(source.getDocumentation());

            // Add to parent namespace
            hu.blackbelt.judo.meta.psm.namespace.Namespace parentNamespace =
                    EsmNamespaceElementExtensions.getParentPSMNamespace(source, ctx);
            TransformationHelper.addToNamespace(parentNamespace, target);

            // Set entity type mapping
            if (source.getMapping() != null && source.getMapping().getTarget() != null) {
                hu.blackbelt.judo.meta.esm.structure.Class targetClass = source.getMapping().getTarget();
                if (targetClass instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setEntityType(
                            EsmEntityTypeExtensions.getPSMEquivalent(
                                    (hu.blackbelt.judo.meta.esm.structure.EntityType) targetClass, ctx));
                }

                // Set filter if defined
                String filter = source.getMapping().getFilter();
                if (filter != null && !filter.trim().isEmpty()) {
                    // Use create() to avoid adding to resource root
                    hu.blackbelt.judo.meta.psm.derived.LogicalExpressionType filterExpr =
                            ctx.create(hu.blackbelt.judo.meta.psm.derived.LogicalExpressionType.class);
                    filterExpr.setExpression(filter);
                    target.setFilter(filterExpr);
                }
            }


            LOG.debug("Created Mapped TransferObject Type: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for mapped transfer objects.
     */
    public boolean isMappedTransferObject(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)
                || eObject instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) eObject;
        Boolean generateTransferObjectTypes = ctx.getAttribute("generateTransferObjectTypes");
        if (generateTransferObjectTypes != null && !generateTransferObjectTypes) {
            return false;
        }
        return tot.getMapping() != null;
    }

    /**
     * Transform ESM TransferObjectType without mapping to PSM UnmappedTransferObjectType.
     */
    @TransformRule(
        name = CREATE_UNMAPPED_TRANSFER_OBJECT_TYPE,
        description = "Transform ESM unmapped TransferObjectType to PSM UnmappedTransferObjectType"
    )
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Transform(type = hu.blackbelt.judo.meta.esm.structure.TransferObjectType.class)
    @Guard(method = "isUnmappedTransferObject")
    public TransformFunction<hu.blackbelt.judo.meta.esm.structure.TransferObjectType, UnmappedTransferObjectType> createUnmappedTransferObjectType() {
        return (source, ctx) -> {
            // Create concrete target first and pre-register for parent rules
            UnmappedTransferObjectType target = createAndRegister(source, ctx, UnmappedTransferObjectType.class,
                    CREATE_NAMED_ELEMENT, CREATE_NAMESPACE_ELEMENT);

            // Set name and documentation (parent rules are no longer called)
            target.setName(source.getName());
            target.setDocumentation(source.getDocumentation());

            // Add to parent namespace (must be done before setting ID)
            hu.blackbelt.judo.meta.psm.namespace.Namespace parentNamespace =
                    EsmNamespaceElementExtensions.getParentPSMNamespace(source, ctx);
            TransformationHelper.addToNamespace(parentNamespace, target);


            LOG.debug("Created UnmappedTransferObjectType: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for unmapped transfer objects.
     */
    public boolean isUnmappedTransferObject(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)
                || eObject instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) eObject;
        Boolean generateTransferObjectTypes = ctx.getAttribute("generateTransferObjectTypes");
        if (generateTransferObjectTypes != null && !generateTransferObjectTypes) {
            return false;
        }
        return tot.getMapping() == null;
    }

    /**
     * Create QueryCustomizer type for mapped TransferObjectType.
     * ETL equivalent: CreateQueryCustomizerType
     */
    @TransformRule(
        name = CREATE_QUERY_CUSTOMIZER_TYPE,
        description = "Create QueryCustomizer type for mapped TransferObjectType"
    )
    @Greedy
    @Transform(type = hu.blackbelt.judo.meta.esm.structure.TransferObjectType.class)
    @Guard(method = "shouldCreateQueryCustomizer")
    public TransformFunction<hu.blackbelt.judo.meta.esm.structure.TransferObjectType, UnmappedTransferObjectType> createQueryCustomizerType() {
        return (source, ctx) -> {
            UnmappedTransferObjectType target = ctx.create(UnmappedTransferObjectType.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/QueryCustomizerType
            TransformationHelper.setElementId(target, source, SUFFIX_QUERY_CUSTOMIZER_TYPE, ctx);

            target.setName("_QueryCustomizer" + source.getName());
            target.setQueryCustomizer(true);

            // Get ESM Model for auto-generated types
            Model esmModel = null;
            EObject current = source;
            while (current != null && !(current instanceof Model)) {
                current = current.eContainer();
            }
            if (current instanceof Model) {
                esmModel = (Model) current;
            }

            // Add _orderBy relation (only if TO has sortable attributes)
            if (hasSortableAttributes(source)) {
                UnmappedTransferObjectType orderingType = ctx.executeParentRule("CreateQueryOrderingType", source);
                if (orderingType != null) {
                    TransferObjectRelation orderByRel = ctx.create(TransferObjectRelation.class);
                    // Set ETL-compatible XMI ID: (esm/<source-id>)/QueryCustomizerType/OrderBy
                    TransformationHelper.setElementId(orderByRel, source, SUFFIX_QUERY_CUSTOMIZER_TYPE + "/OrderBy", ctx);
                    orderByRel.setName("_orderBy");
                    orderByRel.setTarget(orderingType);
                    orderByRel.setEmbedded(true);
                    Cardinality orderByCard = ctx.create(Cardinality.class);
                    // Set ETL-compatible XMI ID: (esm/<source-id>)/QueryCustomizerType/OrderBy/Cardinality
                    TransformationHelper.setElementId(orderByCard, source, SUFFIX_QUERY_CUSTOMIZER_TYPE + "/OrderBy/Cardinality", ctx);
                    orderByCard.setLower(0);
                    orderByCard.setUpper(-1);
                    orderByRel.setCardinality(orderByCard);
                    target.getRelations().add(orderByRel);
                }
            }

            // Add _seek relation
            UnmappedTransferObjectType seekType = ctx.executeParentRule(CREATE_QUERY_SEEKING_TYPE, source);
            if (seekType != null) {
                TransferObjectRelation seekRel = ctx.create(TransferObjectRelation.class);
                // Set ETL-compatible XMI ID: (esm/<source-id>)/QueryCustomizerType/Seek
                TransformationHelper.setElementId(seekRel, source, SUFFIX_QUERY_CUSTOMIZER_TYPE + "/Seek", ctx);
                seekRel.setName("_seek");
                seekRel.setTarget(seekType);
                seekRel.setEmbedded(true);
                Cardinality seekCard = ctx.create(Cardinality.class);
                // Set ETL-compatible XMI ID: (esm/<source-id>)/QueryCustomizerType/Seek/Cardinality
                TransformationHelper.setElementId(seekCard, source, SUFFIX_QUERY_CUSTOMIZER_TYPE + "/Seek/Cardinality", ctx);
                seekCard.setLower(0);
                seekCard.setUpper(1);
                seekRel.setCardinality(seekCard);
                target.getRelations().add(seekRel);
            }

            // Add _mask attribute
            if (esmModel != null) {
                TransferAttribute maskAttr = ctx.create(TransferAttribute.class);
                // Set ETL-compatible XMI ID: (esm/<source-id>)/QueryCustomizerType/Mask
                TransformationHelper.setElementId(maskAttr, source, SUFFIX_QUERY_CUSTOMIZER_TYPE + "/Mask", ctx);
                maskAttr.setName("_mask");
                maskAttr.setRequired(false);
                maskAttr.setDataType(ctx.executeParentRule("CreateAutoGeneratedStringType", esmModel));
                target.getAttributes().add(maskAttr);

                // Add _identifier attribute
                TransferAttribute identifierAttr = ctx.create(TransferAttribute.class);
                // Set ETL-compatible XMI ID: (esm/<source-id>)/QueryCustomizerType/InstanceId
                TransformationHelper.setElementId(identifierAttr, source, SUFFIX_QUERY_CUSTOMIZER_TYPE + "/InstanceId", ctx);
                identifierAttr.setName("_identifier");
                identifierAttr.setRequired(false);
                identifierAttr.setDataType(ctx.executeParentRule("CreateAutoGeneratedStringType", esmModel));
                target.getAttributes().add(identifierAttr);
            }

            // Add to extension namespace - handle both Package and Model containers
            EObject container = source.eContainer();
            hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg = null;
            if (container instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
                extensionPkg = EsmPackageExtensions.getPSMExtensionNamespaceEquivalent(
                        (hu.blackbelt.judo.meta.esm.namespace.Package) container, ctx);
            } else if (container instanceof Model) {
                extensionPkg = EsmModelExtensions.getPSMExtensionNamespaceEquivalent(
                        (Model) container, ctx);
            }
            if (extensionPkg != null) {
                TransformationHelper.addToPackage(extensionPkg, target);
            }


            LOG.debug("Created QueryCustomizerType: {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for QueryCustomizer creation.
     * ETL guard: generateBehaviours and s.mapping.isDefined()
     * Note: EntityTypes are INCLUDED per ETL - they have self-mapping and need QueryCustomizers.
     */
    public boolean shouldCreateQueryCustomizer(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)) {
            return false;
        }
        Boolean generateBehaviours = ctx.getAttribute("generateBehaviours");
        if (generateBehaviours == null || !generateBehaviours) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) eObject;
        return tot.getMapping() != null;
    }

    /**
     * Create QueryCustomizerAttribute (filter relation) for DataMember.
     * ETL equivalent: CreateQueryCustomizerAttribute
     * Creates relations on QueryCustomizer types that reference QueryFilterType for the attribute's data type.
     */
    @TransformRule(
        name = "CreateQueryCustomizerAttribute",
        description = "Create filter relation for DataMember on QueryCustomizer"
    )
    @Greedy
    @Transform(type = DataMember.class)
    @Guard(method = "shouldCreateQueryCustomizerAttribute")
    public TransformFunction<DataMember, TransferObjectRelation> createQueryCustomizerAttribute() {
        return (source, ctx) -> {
            TransferObjectRelation target = ctx.create(TransferObjectRelation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/QueryCustomizerAttribute
            TransformationHelper.setElementId(target, source, SUFFIX_QUERY_CUSTOMIZER_ATTRIBUTE, ctx);

            target.setName(source.getName());
            target.setEmbedded(true);

            // Create cardinality
            Cardinality cardinality = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/QueryCustomizerAttribute/Cardinality
            TransformationHelper.setElementId(cardinality, source, SUFFIX_QUERY_CUSTOMIZER_ATTRIBUTE + "/Cardinality", ctx);
            cardinality.setLower(0);
            cardinality.setUpper(-1);
            target.setCardinality(cardinality);

            // Get the data type and call CreateQueryFilterType
            hu.blackbelt.judo.meta.esm.type.Primitive dataType =
                    (hu.blackbelt.judo.meta.esm.type.Primitive) source.getDataType();
            UnmappedTransferObjectType filterType = ctx.executeParentRule(CREATE_QUERY_FILTER_TYPE, dataType);
            target.setTarget(filterType);

            // Add to parent QueryCustomizer
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType containerTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.eContainer();
            UnmappedTransferObjectType queryCustomizer = ctx.executeParentRule(CREATE_QUERY_CUSTOMIZER_TYPE, containerTO);
            if (queryCustomizer != null) {
                queryCustomizer.getRelations().add(target);
            }


            LOG.debug("Created QueryCustomizerAttribute: {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for QueryCustomizerAttribute creation.
     * ETL guard: generateBehaviours and s.eContainer.isKindOf(ESM!TransferObjectType) and s.eContainer.mapping.isDefined() and
     *           s.memberType <> TRANSIENT and (s.memberType == MAPPED implies (s.binding.isDefined() and s.binding.memberType <> TRANSIENT)) and
     *           (s.dataType is String/Numeric/Boolean/Date/Timestamp/Time/EnumerationType)
     */
    public boolean shouldCreateQueryCustomizerAttribute(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataMember)) {
            return false;
        }
        DataMember dm = (DataMember) eObject;

        // Check generateBehaviours
        Boolean generateBehaviours = ctx.getAttribute("generateBehaviours");
        if (generateBehaviours == null || !generateBehaviours) {
            return false;
        }

        // Check container is TransferObjectType with mapping
        // Note: EntityType extends TransferObjectType and can have mapping, so don't exclude it
        EObject container = dm.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
        if (tot.getMapping() == null) {
            return false;
        }

        // Check memberType is not TRANSIENT
        if (dm.getMemberType() == MemberType.TRANSIENT) {
            return false;
        }

        // If MAPPED, check that binding is defined and not TRANSIENT
        if (dm.getMemberType() == MemberType.MAPPED) {
            if (dm.getBinding() == null) {
                return false;
            }
            if (dm.getBinding() instanceof DataMember) {
                DataMember binding = (DataMember) dm.getBinding();
                if (binding.getMemberType() == MemberType.TRANSIENT) {
                    return false;
                }
            }
        }

        // Check dataType is a filterable primitive (including CustomType for custom string-like types)
        hu.blackbelt.judo.meta.esm.type.Type dataType = dm.getDataType();
        return dataType instanceof hu.blackbelt.judo.meta.esm.type.StringType ||
               dataType instanceof hu.blackbelt.judo.meta.esm.type.NumericType ||
               dataType instanceof hu.blackbelt.judo.meta.esm.type.BooleanType ||
               dataType instanceof hu.blackbelt.judo.meta.esm.type.DateType ||
               dataType instanceof hu.blackbelt.judo.meta.esm.type.TimestampType ||
               dataType instanceof hu.blackbelt.judo.meta.esm.type.TimeType ||
               dataType instanceof hu.blackbelt.judo.meta.esm.type.EnumerationType ||
               dataType instanceof hu.blackbelt.judo.meta.esm.type.CustomType;
    }

    /**
     * Create QuerySeekingType for mapped TransferObjectType.
     * ETL equivalent: CreateQuerySeekingType
     */
    @TransformRule(
        name = CREATE_QUERY_SEEKING_TYPE,
        description = "Create QuerySeeking type for mapped TransferObjectType"
    )
    @Greedy
    @Lazy
    @Transform(type = hu.blackbelt.judo.meta.esm.structure.TransferObjectType.class)
    @Guard(method = "shouldCreateQueryCustomizer")
    public TransformFunction<hu.blackbelt.judo.meta.esm.structure.TransferObjectType, UnmappedTransferObjectType> createQuerySeekingType() {
        return (source, ctx) -> {
            UnmappedTransferObjectType target = ctx.create(UnmappedTransferObjectType.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/QuerySeekingType
            TransformationHelper.setElementId(target, source, SUFFIX_QUERY_SEEKING_TYPE, ctx);

            target.setName("_Seek" + source.getName());
            target.setQueryCustomizer(true);

            // Get ESM Model for auto-generated types
            Model esmModel = null;
            EObject current = source;
            while (current != null && !(current instanceof Model)) {
                current = current.eContainer();
            }
            if (current instanceof Model) {
                esmModel = (Model) current;
            }

            if (esmModel != null) {
                // Add limit attribute
                TransferAttribute limitAttr = ctx.create(TransferAttribute.class);
                // Set ETL-compatible XMI ID: (esm/<source-id>)/QuerySeekingType/Limit
                TransformationHelper.setElementId(limitAttr, source, SUFFIX_QUERY_SEEKING_TYPE + "/Limit", ctx);
                limitAttr.setName("limit");
                limitAttr.setRequired(true);
                limitAttr.setDataType(ctx.executeParentRule("CreateAutoGeneratedIntegerType", esmModel));
                target.getAttributes().add(limitAttr);

                // Add offset attribute
                TransferAttribute offsetAttr = ctx.create(TransferAttribute.class);
                // Set ETL-compatible XMI ID: (esm/<source-id>)/QuerySeekingType/Offset
                TransformationHelper.setElementId(offsetAttr, source, SUFFIX_QUERY_SEEKING_TYPE + "/Offset", ctx);
                offsetAttr.setName("offset");
                offsetAttr.setRequired(false);
                offsetAttr.setDataType(ctx.executeParentRule("CreateAutoGeneratedIntegerType", esmModel));
                target.getAttributes().add(offsetAttr);

                // Add reverse attribute
                TransferAttribute reverseAttr = ctx.create(TransferAttribute.class);
                // Set ETL-compatible XMI ID: (esm/<source-id>)/QuerySeekingType/Reverse
                TransformationHelper.setElementId(reverseAttr, source, SUFFIX_QUERY_SEEKING_TYPE + "/Reverse", ctx);
                reverseAttr.setName("reverse");
                reverseAttr.setRequired(false);
                reverseAttr.setDataType(ctx.executeParentRule("CreateAutoGeneratedBooleanType", esmModel));
                target.getAttributes().add(reverseAttr);
            }

            // Add lastItem relation
            hu.blackbelt.judo.meta.psm.service.TransferObjectType lastItemTarget =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx);
            if (lastItemTarget != null) {
                TransferObjectRelation lastItemRel = ctx.create(TransferObjectRelation.class);
                // Set ETL-compatible XMI ID: (esm/<source-id>)/QuerySeekingType/LastItem
                TransformationHelper.setElementId(lastItemRel, source, SUFFIX_QUERY_SEEKING_TYPE + "/LastItem", ctx);
                lastItemRel.setName("lastItem");
                lastItemRel.setTarget(lastItemTarget);
                lastItemRel.setEmbedded(true);
                Cardinality lastItemCard = ctx.create(Cardinality.class);
                // Set ETL-compatible XMI ID: (esm/<source-id>)/QuerySeekingType/LastItem/Cardinality
                TransformationHelper.setElementId(lastItemCard, source, SUFFIX_QUERY_SEEKING_TYPE + "/LastItem/Cardinality", ctx);
                lastItemCard.setLower(0);
                lastItemCard.setUpper(1);
                lastItemRel.setCardinality(lastItemCard);
                target.getRelations().add(lastItemRel);
            }

            // Add to extension namespace
            EObject container = source.eContainer();
            hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg = null;
            if (container instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
                extensionPkg = EsmPackageExtensions.getPSMExtensionNamespaceEquivalent(
                        (hu.blackbelt.judo.meta.esm.namespace.Package) container, ctx);
            } else if (container instanceof Model) {
                extensionPkg = EsmModelExtensions.getPSMExtensionNamespaceEquivalent(
                        (Model) container, ctx);
            }
            if (extensionPkg != null) {
                TransformationHelper.addToPackage(extensionPkg, target);
            }


            LOG.debug("Created QuerySeekingType: {}", target.getName());
            return target;
        };
    }

    /**
     * Create QueryOrderingEnumeration for mapped TransferObjectType with sortable attributes.
     * ETL equivalent: CreateQueryOrderingEnumeration
     */
    @TransformRule(
        name = CREATE_QUERY_ORDERING_ENUMERATION,
        description = "Create QueryOrderingEnumeration for mapped TransferObjectType"
    )
    @Greedy
    @Transform(type = hu.blackbelt.judo.meta.esm.structure.TransferObjectType.class)
    @Guard(method = "shouldCreateQueryOrderingEnumeration")
    public TransformFunction<hu.blackbelt.judo.meta.esm.structure.TransferObjectType, hu.blackbelt.judo.meta.psm.type.EnumerationType> createQueryOrderingEnumeration() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.type.EnumerationType target = ctx.create(hu.blackbelt.judo.meta.psm.type.EnumerationType.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/QueryOrderingEnumeration
            TransformationHelper.setElementId(target, source, SUFFIX_QUERY_ORDERING_ENUMERATION, ctx);

            target.setName("_OrderingAttribute" + source.getName());

            // Add members for each sortable OWN attribute only (not inherited)
            // Inherited members will be added by post-processing from parent TOs
            // This matches ETL: CreateQueryOrderingEnumerationMember only transforms DataMembers
            // where s.eContainer.isKindOf(ESM!TransferObjectType) - i.e., direct children only
            int ordinal = 0;
            for (hu.blackbelt.judo.meta.esm.structure.DataFeature attr : source.getAttributes()) {
                if (attr instanceof DataMember && isSortable((DataMember) attr)) {
                    hu.blackbelt.judo.meta.psm.type.EnumerationMember member = ctx.create(hu.blackbelt.judo.meta.psm.type.EnumerationMember.class);
                    // Set ETL-compatible XMI ID: (esm/<attr-id>)/QueryOrderingEnumerationMember
                    TransformationHelper.setElementId(member, attr, SUFFIX_QUERY_ORDERING_ENUMERATION_MEMBER, ctx);
                    member.setName(attr.getName());
                    member.setOrdinal(ordinal++);
                    target.getMembers().add(member);
                }
            }

            // Add to extension namespace
            EObject container = source.eContainer();
            hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg = null;
            if (container instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
                extensionPkg = EsmPackageExtensions.getPSMExtensionNamespaceEquivalent(
                        (hu.blackbelt.judo.meta.esm.namespace.Package) container, ctx);
            } else if (container instanceof Model) {
                extensionPkg = EsmModelExtensions.getPSMExtensionNamespaceEquivalent(
                        (Model) container, ctx);
            }
            if (extensionPkg != null) {
                TransformationHelper.addToPackage(extensionPkg, target);
            }


            LOG.debug("Created QueryOrderingEnumeration: {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for QueryOrderingEnumeration creation.
     * ETL guard: generateBehaviours and s.mapping.isDefined() and s.getAllAttributes().exists(a | a.isSortable())
     */
    public boolean shouldCreateQueryOrderingEnumeration(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldCreateQueryCustomizer(eObject, ctx)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) eObject;
        return hasSortableAttributes(tot);
    }

    /**
     * Check if a TransferObjectType has any sortable attributes, including inherited ones.
     * Equivalent to ETL: s.getAllAttributes().exists(a | a.isSortable())
     * Uses ESM's built-in getAllAttributes() operation which properly handles inheritance via generalizations.
     */
    private boolean hasSortableAttributes(hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot) {
        // Use ESM's built-in getAllAttributes() which includes inherited attributes via generalizations
        for (hu.blackbelt.judo.meta.esm.structure.DataFeature attr : tot.getAllAttributes()) {
            if (attr instanceof DataMember && isSortable((DataMember) attr)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get all ancestor TransferObjectTypes (follows generalizations).
     */
    private java.util.Set<hu.blackbelt.judo.meta.esm.structure.TransferObjectType> getAncestorTransferObjectTypes(
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot) {
        java.util.Set<hu.blackbelt.judo.meta.esm.structure.TransferObjectType> ancestors = new java.util.HashSet<>();
        collectAncestorTransferObjectTypes(tot, ancestors);
        return ancestors;
    }

    /**
     * Get all attributes including inherited ones.
     * Own attributes come first, then inherited from parent types.
     * Equivalent to ETL: s.getAllAttributes()
     */
    private java.util.List<hu.blackbelt.judo.meta.esm.structure.DataFeature> getAllAttributes(
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot) {
        java.util.List<hu.blackbelt.judo.meta.esm.structure.DataFeature> allAttributes = new java.util.ArrayList<>();
        java.util.Set<String> addedNames = new java.util.HashSet<>();

        // Add own attributes first
        for (hu.blackbelt.judo.meta.esm.structure.DataFeature attr : tot.getAttributes()) {
            if (!addedNames.contains(attr.getName())) {
                allAttributes.add(attr);
                addedNames.add(attr.getName());
            }
        }

        // Add inherited attributes from ancestors
        for (hu.blackbelt.judo.meta.esm.structure.TransferObjectType ancestor : getAncestorTransferObjectTypes(tot)) {
            for (hu.blackbelt.judo.meta.esm.structure.DataFeature attr : ancestor.getAttributes()) {
                if (!addedNames.contains(attr.getName())) {
                    allAttributes.add(attr);
                    addedNames.add(attr.getName());
                }
            }
        }

        return allAttributes;
    }

    private void collectAncestorTransferObjectTypes(
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot,
            java.util.Set<hu.blackbelt.judo.meta.esm.structure.TransferObjectType> ancestors) {
        for (hu.blackbelt.judo.meta.esm.structure.Generalization generalization : tot.getGeneralizations()) {
            hu.blackbelt.judo.meta.esm.structure.Class targetClass = generalization.getTarget();
            if (targetClass instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType parent =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) targetClass;
                if (!ancestors.contains(parent)) {
                    ancestors.add(parent);
                    collectAncestorTransferObjectTypes(parent, ancestors);
                }
            }
        }
    }

    /**
     * Check if a DataMember is sortable.
     * Implements the same logic as the ETL isSortable() operation.
     */
    private boolean isSortable(DataMember dm) {
        if (dm.getMemberType() == MemberType.TRANSIENT) {
            return false;
        }
        if (dm.getMemberType() == MemberType.MAPPED) {
            hu.blackbelt.judo.meta.esm.structure.DataFeature binding = dm.getBinding();
            if (binding == null) {
                return false;
            }
            if (binding instanceof DataMember && ((DataMember) binding).getMemberType() == MemberType.TRANSIENT) {
                return false;
            }
        }
        if (dm.getMemberType() == MemberType.DERIVED) {
            if (dm.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType container =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) dm.eContainer();
                if (container.getMapping() == null) {
                    return false;
                }
            }
        }
        // Check data type
        hu.blackbelt.judo.meta.esm.type.Primitive dataType = dm.getDataType();
        return dataType instanceof hu.blackbelt.judo.meta.esm.type.StringType ||
               dataType instanceof hu.blackbelt.judo.meta.esm.type.NumericType ||
               dataType instanceof hu.blackbelt.judo.meta.esm.type.DateType ||
               dataType instanceof hu.blackbelt.judo.meta.esm.type.TimestampType ||
               dataType instanceof hu.blackbelt.judo.meta.esm.type.TimeType ||
               dataType instanceof hu.blackbelt.judo.meta.esm.type.BooleanType ||
               dataType instanceof hu.blackbelt.judo.meta.esm.type.EnumerationType;
    }

    /**
     * Create QueryOrderingType for mapped TransferObjectType with sortable attributes.
     * ETL equivalent: CreateQueryOrderingType
     */
    @TransformRule(
        name = "CreateQueryOrderingType",
        description = "Create QueryOrderingType for mapped TransferObjectType"
    )
    @Greedy
    @Lazy
    @Transform(type = hu.blackbelt.judo.meta.esm.structure.TransferObjectType.class)
    @Guard(method = "shouldCreateQueryOrderingEnumeration")
    public TransformFunction<hu.blackbelt.judo.meta.esm.structure.TransferObjectType, UnmappedTransferObjectType> createQueryOrderingType() {
        return (source, ctx) -> {
            UnmappedTransferObjectType target = ctx.create(UnmappedTransferObjectType.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/QueryOrderingType
            TransformationHelper.setElementId(target, source, SUFFIX_QUERY_ORDERING_TYPE, ctx);

            target.setName("_OrderingType" + source.getName());
            target.setQueryCustomizer(true);

            // Get ESM Model for auto-generated types
            Model esmModel = null;
            EObject current = source;
            while (current != null && !(current instanceof Model)) {
                current = current.eContainer();
            }
            if (current instanceof Model) {
                esmModel = (Model) current;
            }

            // Add attribute attribute (references the ordering enumeration)
            hu.blackbelt.judo.meta.psm.type.EnumerationType orderingEnum =
                    ctx.executeParentRule(CREATE_QUERY_ORDERING_ENUMERATION, source);
            if (orderingEnum != null) {
                TransferAttribute attrAttr = ctx.create(TransferAttribute.class);
                // Set ETL-compatible XMI ID: (esm/<source-id>)/QueryOrderingType/Attribute
                TransformationHelper.setElementId(attrAttr, source, SUFFIX_QUERY_ORDERING_TYPE + "/Attribute", ctx);
                attrAttr.setName("attribute");
                attrAttr.setRequired(true);
                attrAttr.setDataType(orderingEnum);
                target.getAttributes().add(attrAttr);
            }

            // Add descending attribute
            if (esmModel != null) {
                TransferAttribute descendingAttr = ctx.create(TransferAttribute.class);
                // Set ETL-compatible XMI ID: (esm/<source-id>)/QueryOrderingType/Descending
                TransformationHelper.setElementId(descendingAttr, source, SUFFIX_QUERY_ORDERING_TYPE + "/Descending", ctx);
                descendingAttr.setName("descending");
                descendingAttr.setRequired(false);
                descendingAttr.setDataType(ctx.executeParentRule("CreateAutoGeneratedBooleanType", esmModel));
                target.getAttributes().add(descendingAttr);
            }

            // Add to extension namespace
            EObject container = source.eContainer();
            hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg = null;
            if (container instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
                extensionPkg = EsmPackageExtensions.getPSMExtensionNamespaceEquivalent(
                        (hu.blackbelt.judo.meta.esm.namespace.Package) container, ctx);
            } else if (container instanceof Model) {
                extensionPkg = EsmModelExtensions.getPSMExtensionNamespaceEquivalent(
                        (Model) container, ctx);
            }
            if (extensionPkg != null) {
                TransformationHelper.addToPackage(extensionPkg, target);
            }


            LOG.debug("Created QueryOrderingType: {}", target.getName());
            return target;
        };
    }

    /**
     * Create default MappedTransferObjectType for EntityType.
     * This is @Lazy (not @Primary) to ensure proper caching when called
     * from multiple places (CreateEntityType rule and PostProcessor).
     */
    @TransformRule(
        name = "CreateDefaultMappedTransferObjectTypeForEntity",
        description = "Create default mapped transfer object for entity"
    )
    @Lazy
    @Transform(type = hu.blackbelt.judo.meta.esm.structure.EntityType.class)
    @Guard(method = "shouldGenerateDefaultTO")
    public TransformFunction<hu.blackbelt.judo.meta.esm.structure.EntityType, MappedTransferObjectType> createDefaultMappedTransferObjectTypeForEntity() {
        return (source, ctx) -> {
            // Check if already created (explicit caching to prevent duplicates)
            MappedTransferObjectType existing = ctx.getElementResolutionCache().getByRule(source, "CreateDefaultMappedTransferObjectTypeForEntity");
            if (existing != null) {
                LOG.debug("Returning cached Default MappedTransferObjectType for EntityType: {}", source.getName());
                return existing;
            }

            // Use create() to avoid adding to resource root
            MappedTransferObjectType target =
                    ctx.create(MappedTransferObjectType.class);

            // Set ETL-compatible XMI ID: (esm/<source-id>)/DefaultMappedTransferObjectTypeForEntity
            TransformationHelper.setElementId(target, source, "DefaultMappedTransferObjectTypeForEntity", ctx);

            // Cache immediately to prevent duplicate creation
            ctx.getElementResolutionCache().addMapping(source, "CreateDefaultMappedTransferObjectTypeForEntity", target, false);

            target.setName(source.getName());

            // Add to generated default TO package for the containing namespace
            EObject container = source.eContainer();
            hu.blackbelt.judo.meta.psm.namespace.Package defaultTOPkg = null;
            if (container instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
                // Use getPSMGeneratedDefaultTransferObjectNamespaceEquivalent to get/create
                // the default TO sub-package for THIS package (e.g., _default_transferobjecttypes/entities)
                defaultTOPkg = EsmPackageExtensions.getPSMGeneratedDefaultTransferObjectNamespaceEquivalent(
                                (hu.blackbelt.judo.meta.esm.namespace.Package) container, ctx);
            } else if (container instanceof Model) {
                // EntityType is directly in Model - use Model's default TO root package
                defaultTOPkg = EsmModelExtensions.getPSMGeneratedDefaultTransferObjectNamespaceEquivalent(
                                (Model) container, ctx);
            }
            TransformationHelper.addToPackage(defaultTOPkg, target);

            // Set entity type
            target.setEntityType(EsmEntityTypeExtensions.getPSMEquivalent(source, ctx));


            LOG.debug("Created Default MappedTransferObjectType for EntityType: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for generating default transfer objects.
     */
    public boolean shouldGenerateDefaultTO(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof hu.blackbelt.judo.meta.esm.structure.EntityType)) {
            return false;
        }
        Boolean generateDefaultTransferObjectTypes = ctx.getAttribute("generateDefaultTransferObjectTypes");
        return generateDefaultTransferObjectTypes == null || generateDefaultTransferObjectTypes;
    }

    // ==================== Transfer Attribute Rules ====================

    /**
     * Transform ESM DataMember (TRANSIENT) to PSM TransferAttribute.
     * ETL equivalent: CreateTransferAttributeFromAttribute
     */
    @TransformRule(
        name = "CreateTransferAttributeFromAttribute",
        description = "Transform ESM TRANSIENT DataMember to PSM TransferAttribute"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = DataMember.class)
    @Guard(method = "isTransientTransferAttribute")
    public TransformFunction<DataMember, TransferAttribute> createTransferAttributeFromAttribute() {
        return (source, ctx) -> {
            TransferAttribute target = createAndRegisterWithRuleName(source, ctx, TransferAttribute.class,
                    SUFFIX_TRANSFER_ATTRIBUTE_FROM_ATTRIBUTE_PLAIN, CREATE_NAMED_ELEMENT);
            setTransferAttributeBaseProperties(source, target, ctx);

            // No binding for TRANSIENT attributes

            // Set default value if supported
            Object defaultEquivalent = getDataMemberPSMDefaultEquivalent(source, ctx);
            if (defaultEquivalent instanceof DataProperty) {
                target.setDefaultValue((DataProperty) defaultEquivalent);
            } else if (defaultEquivalent instanceof hu.blackbelt.judo.meta.psm.derived.StaticData) {
                target.setDefaultValue((hu.blackbelt.judo.meta.psm.derived.StaticData) defaultEquivalent);
            }

            addToParentTransferObject(source, target, ctx);


            LOG.debug("Created TransferAttribute (TRANSIENT): {}", target.getName());
            return target;
        };
    }

    /**
     * Transform ESM DataMember (MAPPED) to PSM TransferAttribute.
     * ETL equivalent: CreateTransferAttributeFromBound
     */
    @TransformRule(
        name = "CreateTransferAttributeFromBound",
        description = "Transform ESM MAPPED DataMember to PSM TransferAttribute"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = DataMember.class)
    @Guard(method = "isMappedTransferAttribute")
    public TransformFunction<DataMember, TransferAttribute> createTransferAttributeFromBound() {
        return (source, ctx) -> {
            TransferAttribute target = createAndRegisterWithRuleName(source, ctx, TransferAttribute.class,
                    SUFFIX_TRANSFER_ATTRIBUTE_FROM_BOUND, CREATE_NAMED_ELEMENT);
            setTransferAttributeBaseProperties(source, target, ctx);

            // Set binding based on binding's memberType
            if (source.getBinding() != null) {
                DataMember boundMember = (DataMember) source.getBinding();
                MemberType boundMemberType = boundMember.getMemberType();

                if (boundMemberType == MemberType.STORED) {
                    // Set default value if binding is STORED (per ETL)
                    Object defaultEquivalent = getDataMemberPSMDefaultEquivalent(source, ctx);
                    if (defaultEquivalent instanceof DataProperty) {
                        target.setDefaultValue((DataProperty) defaultEquivalent);
                    } else if (defaultEquivalent instanceof hu.blackbelt.judo.meta.psm.derived.StaticData) {
                        target.setDefaultValue((hu.blackbelt.judo.meta.psm.derived.StaticData) defaultEquivalent);
                    }
                    // Binding to a stored attribute
                    // ZETA: Use named equivalent for explicit rule resolution
                    Attribute psmAttr = ctx.equivalent(boundMember, SUFFIX_ATTRIBUTE);
                    if (psmAttr != null) {
                        target.setBinding(psmAttr);
                    }
                } else if (boundMemberType == MemberType.DERIVED) {
                    // Binding to a derived property
                    // ZETA: Use named equivalent for explicit rule resolution
                    DataProperty psmProp = ctx.equivalent(boundMember, SUFFIX_DATA_PROPERTY);
                    if (psmProp != null) {
                        target.setBinding(psmProp);
                    }
                }
            }

            addToParentTransferObject(source, target, ctx);


            LOG.debug("Created TransferAttribute (MAPPED): {}", target.getName());
            return target;
        };
    }

    /**
     * Transform ESM DataMember (DERIVED) to PSM TransferAttribute.
     * ETL equivalent: CreateTransferAttributeFromProperty
     */
    @TransformRule(
        name = "CreateTransferAttributeFromProperty",
        description = "Transform ESM DERIVED DataMember to PSM TransferAttribute"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = DataMember.class)
    @Guard(method = "isDerivedTransferAttribute")
    public TransformFunction<DataMember, TransferAttribute> createTransferAttributeFromProperty() {
        return (source, ctx) -> {
            TransferAttribute target = createAndRegisterWithRuleName(source, ctx, TransferAttribute.class,
                    SUFFIX_TRANSFER_ATTRIBUTE_FROM_PROPERTY_PLAIN, CREATE_NAMED_ELEMENT);
            setTransferAttributeBaseProperties(source, target, ctx);

            // Set binding based on whether parent is mapped
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
                if (tot.getMapping() != null) {
                    // Mapped TO - create DataProperty for binding
                    DataProperty psmProp = ctx.executeParentRule(
                            "CreateDataPropertyForTransferAttributeBinding", source);
                    if (psmProp != null) {
                        target.setBinding(psmProp);
                    }
                } else {
                    // Unmapped TO - create StaticData for binding
                    hu.blackbelt.judo.meta.psm.derived.StaticData staticData = ctx.executeParentRule(
                            "CreateStaticDataForTransferAttributeBinding", source);
                    if (staticData != null) {
                        target.setBinding(staticData);
                    }
                }
            }

            addToParentTransferObject(source, target, ctx);


            LOG.debug("Created TransferAttribute (DERIVED): {}", target.getName());
            return target;
        };
    }

    /**
     * Create additional TransferAttribute for DataMembers with default expression.
     * ETL equivalent: CreateTransferAttributeForDefaultValue
     * This creates a SEPARATE attribute for the default value binding.
     */
    @TransformRule(
        name = "CreateTransferAttributeForDefaultValue",
        description = "Create additional TransferAttribute for DataMember default value"
    )
    @Greedy
    @Transform(type = DataMember.class)
    @Guard(method = "shouldCreateTransferAttributeForDefaultValue")
    public TransformFunction<DataMember, TransferAttribute> createTransferAttributeForDefaultValue() {
        return (source, ctx) -> {
            TransferAttribute target = ctx.create(TransferAttribute.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/TransferAttributeForDefaultValue
            TransformationHelper.setElementId(target, source, SUFFIX_TRANSFER_ATTRIBUTE_FOR_DEFAULT_VALUE, ctx);

            // Get the default equivalent (DataProperty or StaticData)
            Object defaultEquivalent = getDataMemberPSMDefaultEquivalent(source, ctx);
            if (defaultEquivalent == null) {
                LOG.warn("No default equivalent for DataMember: {}", source.getName());
                return null;
            }

            // Set name from the default equivalent
            String name;
            if (defaultEquivalent instanceof DataProperty) {
                name = ((DataProperty) defaultEquivalent).getName();
                target.setBinding((DataProperty) defaultEquivalent);
            } else if (defaultEquivalent instanceof hu.blackbelt.judo.meta.psm.derived.StaticData) {
                name = ((hu.blackbelt.judo.meta.psm.derived.StaticData) defaultEquivalent).getName();
                target.setBinding((hu.blackbelt.judo.meta.psm.derived.StaticData) defaultEquivalent);
            } else {
                LOG.warn("Unexpected default equivalent type: {}", defaultEquivalent.getClass());
                return null;
            }
            target.setName(name);

            // Set required = false (per ETL)
            target.setRequired(false);

            // Set dataType
            if (source.getDataType() != null) {
                target.setDataType(EsmTypeExtensions.getPSMEquivalent(source.getDataType(), ctx));
            }

            // Add to parent TO - use getPSMTransferObjectTypeEquivalent which handles both:
            // - TransferObjectTypes: returns direct PSM equivalent
            // - EntityTypes: returns the default mapped TO created for the entity
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                        EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container, ctx);
                if (psmTO != null) {
                    psmTO.getAttributes().add(target);
                }
            }


            LOG.debug("Created Default TransferAttribute: {} in {}", target.getName(),
                    target.eContainer() != null ? ((hu.blackbelt.judo.meta.psm.service.TransferObjectType)target.eContainer()).getName() : "null");

            return target;
        };
    }

    /**
     * Guard for CreateTransferAttributeForDefaultValue.
     * ETL guard: generateTransferObjectTypes and s.isDefaultExpressionSupported()
     * Note: ETL does NOT filter by container type - works for all DataMembers with default expressions.
     */
    public boolean shouldCreateTransferAttributeForDefaultValue(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Boolean generateTOs = ctx.getAttribute("generateTransferObjectTypes");
        if (generateTOs == null || !generateTOs) {
            return false;
        }
        if (!(eObject instanceof DataMember)) {
            return false;
        }
        DataMember dm = (DataMember) eObject;
        // ETL: No container check - matches all DataMembers with default expressions
        return isDataMemberDefaultExpressionSupported(dm);
    }

    /**
     * Helper method to set base properties on TransferAttribute.
     */
    private void setTransferAttributeBaseProperties(DataMember source, TransferAttribute target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        target.setName(source.getName());
        target.setRequired(source.isRequired());
        if (source.getDataType() != null) {
            target.setDataType(EsmTypeExtensions.getPSMEquivalent(source.getDataType(), ctx));
        }
    }

    /**
     * Helper method to add TransferAttribute to parent TransferObjectType.
     */
    private void addToParentTransferObject(DataMember source, TransferAttribute target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        EObject container = source.eContainer();
        if (container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                && !(container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType)) {
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container, ctx);
            if (psmTO != null) {
                psmTO.getAttributes().add(target);
            }
        }
    }

    /**
     * Guard for TRANSIENT transfer object attributes.
     */
    public boolean isTransientTransferAttribute(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!isTransferObjectAttribute(eObject, ctx)) {
            return false;
        }
        Boolean generateTOs = ctx.getAttribute("generateTransferObjectTypes");
        if (generateTOs != null && !generateTOs) {
            return false;
        }
        DataMember dm = (DataMember) eObject;
        return dm.getMemberType() == MemberType.TRANSIENT;
    }

    /**
     * Guard for MAPPED transfer object attributes.
     */
    public boolean isMappedTransferAttribute(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!isTransferObjectAttribute(eObject, ctx)) {
            return false;
        }
        Boolean generateTOs = ctx.getAttribute("generateTransferObjectTypes");
        if (generateTOs != null && !generateTOs) {
            return false;
        }
        DataMember dm = (DataMember) eObject;
        return dm.getMemberType() == MemberType.MAPPED;
    }

    /**
     * Guard for DERIVED transfer object attributes.
     */
    public boolean isDerivedTransferAttribute(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!isTransferObjectAttribute(eObject, ctx)) {
            return false;
        }
        Boolean generateTOs = ctx.getAttribute("generateTransferObjectTypes");
        if (generateTOs != null && !generateTOs) {
            return false;
        }
        DataMember dm = (DataMember) eObject;
        return dm.getMemberType() == MemberType.DERIVED;
    }

    /**
     * Guard for transfer object attributes.
     */
    public boolean isTransferObjectAttribute(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataMember)) {
            return false;
        }
        DataMember dm = (DataMember) eObject;
        EObject container = dm.eContainer();
        return container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                && !(container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType);
    }

    // ==================== Transfer Relation Rules ====================

    /**
     * Transform ESM OneWayRelationMember (not MAPPED) to PSM TransferObjectRelation.
     * ETL equivalent: CreateTransferObjectRelationFromRelationOrProperty
     */
    @TransformRule(
        name = "CreateTransferObjectRelationFromRelationOrProperty",
        description = "Transform ESM relation/property on TransferObjectType to PSM TransferObjectRelation"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = OneWayRelationMember.class)
    @Guard(method = "isNonMappedTransferRelation")
    public TransformFunction<OneWayRelationMember, TransferObjectRelation> createTransferObjectRelationFromRelationOrProperty() {
        return (source, ctx) -> {
            TransferObjectRelation target = createAndRegisterWithRuleName(source, ctx, TransferObjectRelation.class,
                    SUFFIX_TRANSFER_OBJECT_RELATION_FROM_RELATION_OR_PROPERTY, CREATE_NAMED_ELEMENT);
            setTransferObjectRelationBaseProperties(source, target, ctx);

            // Set binding based on whether parent is mapped
            // Only create binding if there's a getter expression and target is mapped (ETL guard equivalent)
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
                // Check if getter expression is defined (required for binding)
                boolean hasGetterExpression = source.getGetterExpression() != null
                        && !source.getGetterExpression().trim().isEmpty();
                // Check if target has mapping (required for NavigationProperty binding)
                boolean targetHasMapping = source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                        && ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget()).getMapping() != null;
                if (tot.getMapping() != null && hasGetterExpression && targetHasMapping) {
                    // Mapped TO with getter expression and mapped target - create NavigationProperty for binding
                    NavigationProperty navProp = ctx.executeParentRule(
                            "CreateNavigationPropertyForTransferObjectRelationBinding", source);
                    if (navProp != null) {
                        target.setBinding(navProp);
                    }
                } else if (tot.getMapping() == null && hasGetterExpression) {
                    // Unmapped TO with getter expression - create StaticNavigation for binding
                    StaticNavigation staticNav = ctx.executeParentRule(
                            "CreateStaticNavigationForExposedGraph", source);
                    if (staticNav != null) {
                        target.setBinding(staticNav);
                    }
                }
                // If no getter expression or target not mapped, binding is not set (no navigation property created)
            }

            addToParentTransferObject(source, target, ctx);


            LOG.debug("Created TransferObjectRelation (relation/property): {}", target.getName());
            return target;
        };
    }

    /**
     * Transform ESM OneWayRelationMember (MAPPED to STORED OneWayRelationMember) to PSM TransferObjectRelation.
     * ETL equivalent: CreateTransferObjectRelationFromBoundToStoredOneWayRelationMember
     */
    @TransformRule(
        name = "CreateTransferObjectRelationFromBoundToStoredOneWayRelationMember",
        description = "Transform ESM mapped relation bound to stored OneWayRelationMember"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = OneWayRelationMember.class)
    @Guard(method = "isMappedToStoredOneWayRelation")
    public TransformFunction<OneWayRelationMember, TransferObjectRelation> createTransferObjectRelationFromBoundToStoredOneWayRelationMember() {
        return (source, ctx) -> {
            TransferObjectRelation target = createAndRegisterWithRuleName(source, ctx, TransferObjectRelation.class,
                    SUFFIX_TRANSFER_OBJECT_RELATION_FROM_STORED_ONE_WAY, CREATE_NAMED_ELEMENT);
            setTransferObjectRelationBaseProperties(source, target, ctx);

            // Set binding based on whether the bound relation is a composition
            // ETL: s.binding.equivalent("CreateContainment") or s.binding.equivalent("CreateAssociationEndWithoutPartner")
            if (source.getBinding() != null && source.getBinding() instanceof OneWayRelationMember) {
                OneWayRelationMember boundRel = (OneWayRelationMember) source.getBinding();
                if (boundRel.isComposition()) {
                    Containment containment = ctx.equivalent(boundRel, SUFFIX_CONTAINMENT);
                    if (containment != null) {
                        target.setBinding(containment);
                    }
                } else {
                    AssociationEnd assocEnd = ctx.equivalent(boundRel, SUFFIX_ASSOCIATION_END_WITHOUT_PARTNER);
                    if (assocEnd != null) {
                        target.setBinding(assocEnd);
                    }
                }
            }

            addToParentTransferObject(source, target, ctx);

            LOG.debug("Created TransferObjectRelation (mapped to stored): {}", target.getName());
            return target;
        };
    }

    /**
     * Transform ESM OneWayRelationMember (MAPPED to DERIVED OneWayRelationMember) to PSM TransferObjectRelation.
     * ETL equivalent: CreateTransferObjectRelationFromBoundToDerivedOneWayRelationMember
     */
    @TransformRule(
        name = "CreateTransferObjectRelationFromBoundToDerivedOneWayRelationMember",
        description = "Transform ESM mapped relation bound to derived OneWayRelationMember"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = OneWayRelationMember.class)
    @Guard(method = "isMappedToDerivedOneWayRelation")
    public TransformFunction<OneWayRelationMember, TransferObjectRelation> createTransferObjectRelationFromBoundToDerivedOneWayRelationMember() {
        return (source, ctx) -> {
            TransferObjectRelation target = createAndRegisterWithRuleName(source, ctx, TransferObjectRelation.class,
                    SUFFIX_TRANSFER_OBJECT_RELATION_FROM_DERIVED_ONE_WAY, CREATE_NAMED_ELEMENT);
            setTransferObjectRelationBaseProperties(source, target, ctx);

            // Set binding to NavigationProperty
            // ZETA: Use named equivalent for explicit rule resolution
            if (source.getBinding() != null && source.getBinding() instanceof OneWayRelationMember) {
                OneWayRelationMember boundRel = (OneWayRelationMember) source.getBinding();
                NavigationProperty navProp = ctx.equivalent(boundRel, SUFFIX_NAVIGATION_PROPERTY);
                if (navProp != null) {
                    target.setBinding(navProp);
                }
            }

            addToParentTransferObject(source, target, ctx);

            LOG.debug("Created TransferObjectRelation (mapped to derived): {}", target.getName());
            return target;
        };
    }

    /**
     * Transform ESM OneWayRelationMember (MAPPED to TwoWayRelationMember) to PSM TransferObjectRelation.
     * ETL equivalent: CreateTransferObjectRelationFromBoundToTwoWayRelationMember
     */
    @TransformRule(
        name = "CreateTransferObjectRelationFromBoundToTwoWayRelationMember",
        description = "Transform ESM mapped relation bound to TwoWayRelationMember"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = OneWayRelationMember.class)
    @Guard(method = "isMappedToTwoWayRelation")
    public TransformFunction<OneWayRelationMember, TransferObjectRelation> createTransferObjectRelationFromBoundToTwoWayRelationMember() {
        return (source, ctx) -> {
            TransferObjectRelation target = createAndRegisterWithRuleName(source, ctx, TransferObjectRelation.class,
                    SUFFIX_TRANSFER_OBJECT_RELATION_FROM_TWO_WAY, CREATE_NAMED_ELEMENT);
            setTransferObjectRelationBaseProperties(source, target, ctx);

            // Set binding to AssociationEnd
            // ETL: s.binding.equivalent("CreateAssociationEndWithPartner")
            if (source.getBinding() != null && source.getBinding() instanceof TwoWayRelationMember) {
                TwoWayRelationMember boundRel = (TwoWayRelationMember) source.getBinding();
                AssociationEnd assocEnd = ctx.equivalent(boundRel, SUFFIX_ASSOCIATION_END_WITH_PARTNER);
                if (assocEnd != null) {
                    target.setBinding(assocEnd);
                }
            }

            addToParentTransferObject(source, target, ctx);

            LOG.debug("Created TransferObjectRelation (mapped to two-way): {}", target.getName());
            return target;
        };
    }

    /**
     * Helper method to set base properties on TransferObjectRelation.
     */
    private void setTransferObjectRelationBaseProperties(OneWayRelationMember source, TransferObjectRelation target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        target.setName(source.getName());

        // Set cardinality with ETL-compatible XMI ID
        Cardinality cardinality = ctx.create(Cardinality.class);
        TransformationHelper.setElementId(cardinality, source, SUFFIX_CARDINALITY_FOR_REFERENCE_TYPED_ELEMENT, ctx);
        cardinality.setLower(source.getLower());
        cardinality.setUpper(source.getUpper());
        target.setCardinality(cardinality);

        // Set target transfer object type
        if (source.getTarget() != null) {
            hu.blackbelt.judo.meta.esm.structure.Class targetClass = source.getTarget();
            if (targetClass instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                target.setTarget(
                        EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) targetClass, ctx));
            }
        }

        // Set embedded flags
        target.setEmbedded(source.isAggregation());
        if (isCreateAllowed(source)) {
            target.setEmbeddedCreate(true);
        }
        if (isUpdateAllowed(source)) {
            target.setEmbeddedUpdate(true);
        }
        if (isDeleteAllowed(source)) {
            target.setEmbeddedDelete(true);
        }

        // Set range binding if getRange is supported
        if (source instanceof RelationFeature && EsmUtils.isGetRangeSupported((RelationFeature) source)) {
            Object rangeEquivalent = getPSMRangeEquivalent((RelationFeature) source, ctx);
            if (rangeEquivalent instanceof NavigationProperty) {
                target.setRange((NavigationProperty) rangeEquivalent);
            } else if (rangeEquivalent instanceof StaticNavigation) {
                target.setRange((StaticNavigation) rangeEquivalent);
            }
        }

        // Set default value binding if default expression is supported
        if (source instanceof RelationFeature && isDefaultExpressionSupported((RelationFeature) source)) {
            Object defaultEquivalent = getPSMDefaultEquivalent((RelationFeature) source, ctx);
            if (defaultEquivalent instanceof NavigationProperty) {
                target.setDefaultValue((NavigationProperty) defaultEquivalent);
            } else if (defaultEquivalent instanceof StaticNavigation) {
                target.setDefaultValue((StaticNavigation) defaultEquivalent);
            }
        }
    }

    /**
     * Helper method to add TransferObjectRelation to parent TransferObjectType.
     */
    private void addToParentTransferObject(OneWayRelationMember source, TransferObjectRelation target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        EObject container = source.eContainer();
        if (container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                && !(container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType)) {
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container, ctx);
            if (psmTO != null) {
                psmTO.getRelations().add(target);
            }
        }
    }

    /**
     * Check if create is allowed for the relation.
     * ETL: if (s.isCreateAllowed()) { t.embeddedCreate = true; }
     */
    private boolean isCreateAllowed(OneWayRelationMember rel) {
        return rel.isCreateAllowed();
    }

    /**
     * Check if update is allowed for the relation.
     * ETL: if (s.isUpdateAllowed()) { t.embeddedUpdate = true; }
     */
    private boolean isUpdateAllowed(OneWayRelationMember rel) {
        return rel.isUpdateAllowed();
    }

    /**
     * Check if delete is allowed for the relation.
     * ETL: if (s.isDeleteAllowed()) { t.embeddedDelete = true; }
     */
    private boolean isDeleteAllowed(OneWayRelationMember rel) {
        return rel.isDeleteAllowed();
    }

    /**
     * Guard for non-MAPPED transfer object relations.
     */
    public boolean isNonMappedTransferRelation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!isTransferObjectRelation(eObject, ctx)) {
            return false;
        }
        Boolean generateBehaviours = ctx.getAttribute("generateBehaviours");
        if (generateBehaviours != null && !generateBehaviours) {
            return false;
        }
        OneWayRelationMember rm = (OneWayRelationMember) eObject;
        return rm.getMemberType() != MemberType.MAPPED;
    }

    // ==================== Range/Default Transfer Object Relation Rules ====================

    /**
     * Create a separate TransferObjectRelation for range binding.
     * This is an additional relation added to the TO when a relation supports range selection.
     * ETL equivalent: CreateRangeTransferObjectRelation
     */
    @TransformRule(
        name = "CreateRangeTransferObjectRelation",
        description = "Create separate TransferObjectRelation for range binding"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "shouldCreateRangeTransferObjectRelation")
    public TransformFunction<RelationFeature, TransferObjectRelation> createRangeTransferObjectRelation() {
        return (source, ctx) -> {
            TransferObjectRelation target = ctx.create(TransferObjectRelation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/RangeTransferObjectRelation
            TransformationHelper.setElementId(target, source, SUFFIX_RANGE_TRANSFER_OBJECT_RELATION, ctx);

            // Get the range binding to use its name
            Object rangeBinding = getPSMRangeEquivalent(source, ctx);
            if (rangeBinding instanceof NavigationProperty) {
                target.setName(((NavigationProperty) rangeBinding).getName());
                target.setBinding((NavigationProperty) rangeBinding);
            } else if (rangeBinding instanceof StaticNavigation) {
                target.setName(((StaticNavigation) rangeBinding).getName());
                target.setBinding((StaticNavigation) rangeBinding);
            }

            // Set cardinality to 0..*
            Cardinality cardinality = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/RangeTransferObjectRelation/Cardinality
            TransformationHelper.setElementId(cardinality, source, SUFFIX_RANGE_TRANSFER_OBJECT_RELATION + "/Cardinality", ctx);
            cardinality.setLower(0);
            cardinality.setUpper(-1);
            target.setCardinality(cardinality);

            // Set target
            if (source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                target.setTarget(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget(), ctx));
            }

            // Add to parent TO
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                        EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container, ctx);
                if (psmTO != null) {
                    psmTO.getRelations().add(target);
                }
            }

            LOG.debug("Created RangeTransferObjectRelation: {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for CreateRangeTransferObjectRelation.
     * ETL guard: generateBehaviours and s.eContainer.isKindOf(ESM!TransferObjectType) and s.isGetRangeSupported()
     */
    public boolean shouldCreateRangeTransferObjectRelation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        Boolean generateBehaviours = ctx.getAttribute("generateBehaviours");
        if (generateBehaviours == null || !generateBehaviours) {
            return false;
        }
        RelationFeature rf = (RelationFeature) eObject;
        EObject container = rf.eContainer();
        // ETL guard: s.eContainer.isKindOf(ESM!TransferObjectType) - includes EntityType
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)) {
            return false;
        }
        return EsmUtils.isGetRangeSupported(rf);
    }

    /**
     * Create a separate TransferObjectRelation for operation input parameters with range.
     * This is an additional relation added to the parent TO when an input parameter supports range lookup.
     * ETL equivalent: CreateRangeTransferObjectRelationForInputParameter
     */
    @TransformRule(
        name = "CreateRangeTransferObjectRelationForInputParameter",
        description = "Create TransferObjectRelation for operation input parameter range"
    )
    @Greedy
    @Transform(type = hu.blackbelt.judo.meta.esm.operation.Parameter.class)
    @Guard(method = "shouldCreateRangeTransferObjectRelationForInputParameter")
    public TransformFunction<hu.blackbelt.judo.meta.esm.operation.Parameter, TransferObjectRelation> createRangeTransferObjectRelationForInputParameter() {
        return (source, ctx) -> {
            LOG.debug("Creating RangeTransferObjectRelation for parameter: {} (operation: {}, container: {})",
                    source.getName(),
                    ((Operation) source.eContainer()).getName(),
                    source.eContainer().eContainer().getClass().getSimpleName());
            TransferObjectRelation target = ctx.create(TransferObjectRelation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/RangeTransferObjectRelationForInput
            TransformationHelper.setElementId(target, source, SUFFIX_RANGE_TRANSFER_OBJECT_RELATION_FOR_INPUT, ctx);

            // Get the range binding to use its name
            Object rangeBinding = getParameterPSMRangeEquivalent(source, ctx);
            if (rangeBinding instanceof NavigationProperty) {
                target.setName(((NavigationProperty) rangeBinding).getName());
                target.setBinding((NavigationProperty) rangeBinding);
                target.setRange((NavigationProperty) rangeBinding);
            } else if (rangeBinding instanceof StaticNavigation) {
                target.setName(((StaticNavigation) rangeBinding).getName());
                target.setBinding((StaticNavigation) rangeBinding);
                target.setRange((StaticNavigation) rangeBinding);
            }

            // Set cardinality to 0..*
            Cardinality cardinality = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/RangeTransferObjectRelationForInput/Cardinality
            TransformationHelper.setElementId(cardinality, source, SUFFIX_RANGE_TRANSFER_OBJECT_RELATION_FOR_INPUT + "/Cardinality", ctx);
            cardinality.setLower(0);
            cardinality.setUpper(-1);
            target.setCardinality(cardinality);

            // Set target (the target TransferObjectType of the parameter)
            if (source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                target.setTarget(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget(), ctx));
            }

            // Add to parent TO (parameter's operation's parent TO: s.eContainer.eContainer)
            EObject operation = source.eContainer();
            if (operation instanceof Operation) {
                EObject tot = ((Operation) operation).eContainer();
                if (tot instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                    hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                            EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) tot, ctx);
                    if (psmTO != null) {
                        psmTO.getRelations().add(target);
                    }
                }

                // Set inputRange on the transfer operation
                // ETL: s.eContainer.getPSMTransferOperationEquivalent().inputRange = s.equivalent(...)
                EObject psmOp = getPSMTransferOperationEquivalent((Operation) operation, ctx);
                if (psmOp instanceof hu.blackbelt.judo.meta.psm.service.TransferOperation) {
                    ((hu.blackbelt.judo.meta.psm.service.TransferOperation) psmOp).setInputRange(target);
                    LOG.debug("Set inputRange on transfer operation: {}", ((hu.blackbelt.judo.meta.psm.service.TransferOperation) psmOp).getName());
                } else {
                    LOG.warn("getPSMTransferOperationEquivalent returned null or non-TransferOperation for: {} (type: {}, container: {})",
                            ((Operation) operation).getName(),
                            ((Operation) operation).getOperationType(),
                            operation.eContainer().getClass().getSimpleName());
                }
            }

            LOG.debug("Created RangeTransferObjectRelationForInputParameter: {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for CreateRangeTransferObjectRelationForInputParameter.
     * ETL guard: generateBehaviours and s.eContainer.isKindOf(ESM!Operation)
     *            and s.eContainer.eContainer.isKindOf(ESM!TransferObjectType) and s.isGetRangeSupported()
     */
    public boolean shouldCreateRangeTransferObjectRelationForInputParameter(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof hu.blackbelt.judo.meta.esm.operation.Parameter)) {
            return false;
        }
        Boolean generateBehaviours = ctx.getAttribute("generateBehaviours");
        if (generateBehaviours == null || !generateBehaviours) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.operation.Parameter param = (hu.blackbelt.judo.meta.esm.operation.Parameter) eObject;

        // Check hierarchy: Parameter -> Operation -> TransferObjectType
        EObject operation = param.eContainer();
        if (!(operation instanceof Operation)) {
            return false;
        }
        EObject tot = operation.eContainer();
        if (!(tot instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)) {
            return false;
        }

        return EsmUtils.isGetRangeSupported(param);
    }

    /**
     * Get PSM range equivalent for a Parameter (input parameter with range).
     * ETL equivalent: Parameter.getPSMRangeEquivalent()
     */
    private Object getParameterPSMRangeEquivalent(hu.blackbelt.judo.meta.esm.operation.Parameter param,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Check if parent TO is mapped or not
        EObject operation = param.eContainer();
        if (operation instanceof Operation) {
            EObject tot = ((Operation) operation).eContainer();
            if (tot instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType esmTO =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) tot;
                if (esmTO.getMapping() != null) {
                    return ctx.executeParentRule("CreateNavigationPropertyForInputParameterRange", param);
                } else {
                    return ctx.executeParentRule("CreateStaticNavigationForInputParameterRange", param);
                }
            }
        }
        return null;
    }

    /**
     * Create a separate TransferObjectRelation for default value binding.
     * This is an additional relation added to the TO when a relation supports default expression.
     * ETL equivalent: CreateDefaultTransferObjectRelation
     */
    @TransformRule(
        name = "CreateDefaultTransferObjectRelation",
        description = "Create separate TransferObjectRelation for default value binding"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "shouldCreateDefaultTransferObjectRelation")
    public TransformFunction<RelationFeature, TransferObjectRelation> createDefaultTransferObjectRelation() {
        return (source, ctx) -> {
            TransferObjectRelation target = ctx.create(TransferObjectRelation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/DefaultTransferObjectRelation
            TransformationHelper.setElementId(target, source, SUFFIX_DEFAULT_TRANSFER_OBJECT_RELATION, ctx);

            // Get the default binding to use its name
            Object defaultBinding = getPSMDefaultEquivalent(source, ctx);
            if (defaultBinding instanceof NavigationProperty) {
                target.setName(((NavigationProperty) defaultBinding).getName());
                target.setBinding((NavigationProperty) defaultBinding);
            } else if (defaultBinding instanceof StaticNavigation) {
                target.setName(((StaticNavigation) defaultBinding).getName());
                target.setBinding((StaticNavigation) defaultBinding);
            }

            // Set cardinality to 0..upper
            Cardinality cardinality = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/DefaultTransferObjectRelation/Cardinality
            TransformationHelper.setElementId(cardinality, source, SUFFIX_DEFAULT_TRANSFER_OBJECT_RELATION + "/Cardinality", ctx);
            cardinality.setLower(0);
            cardinality.setUpper(source.getUpper());
            target.setCardinality(cardinality);

            // Set target
            if (source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                target.setTarget(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget(), ctx));
            }

            // Add to parent TO
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                        EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container, ctx);
                if (psmTO != null) {
                    psmTO.getRelations().add(target);
                }
            }

            LOG.debug("Created DefaultTransferObjectRelation: {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for CreateDefaultTransferObjectRelation.
     * ETL guard: generateBehaviours and s.isDefaultExpressionSupported()
     * Note: ETL does NOT filter by container type - matches all RelationFeatures with default expressions.
     */
    public boolean shouldCreateDefaultTransferObjectRelation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        Boolean generateBehaviours = ctx.getAttribute("generateBehaviours");
        if (generateBehaviours == null || !generateBehaviours) {
            return false;
        }
        RelationFeature rf = (RelationFeature) eObject;
        // ETL: No container check - matches all RelationFeatures with default expressions
        return isDefaultExpressionSupported(rf);
    }

    /**
     * Guard for MAPPED transfer relation bound to stored OneWayRelationMember.
     */
    public boolean isMappedToStoredOneWayRelation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!isTransferObjectRelation(eObject, ctx)) {
            return false;
        }
        Boolean generateTOs = ctx.getAttribute("generateTransferObjectTypes");
        if (generateTOs != null && !generateTOs) {
            return false;
        }
        OneWayRelationMember rm = (OneWayRelationMember) eObject;
        if (rm.getMemberType() != MemberType.MAPPED || rm.getBinding() == null) {
            return false;
        }
        if (!(rm.getBinding() instanceof OneWayRelationMember)) {
            return false;
        }
        OneWayRelationMember boundRel = (OneWayRelationMember) rm.getBinding();
        return boundRel.getMemberType() == MemberType.STORED;
    }

    /**
     * Guard for MAPPED transfer relation bound to derived OneWayRelationMember.
     */
    public boolean isMappedToDerivedOneWayRelation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!isTransferObjectRelation(eObject, ctx)) {
            return false;
        }
        Boolean generateTOs = ctx.getAttribute("generateTransferObjectTypes");
        if (generateTOs != null && !generateTOs) {
            return false;
        }
        OneWayRelationMember rm = (OneWayRelationMember) eObject;
        if (rm.getMemberType() != MemberType.MAPPED || rm.getBinding() == null) {
            return false;
        }
        if (!(rm.getBinding() instanceof OneWayRelationMember)) {
            return false;
        }
        OneWayRelationMember boundRel = (OneWayRelationMember) rm.getBinding();
        return boundRel.getMemberType() == MemberType.DERIVED;
    }

    /**
     * Guard for MAPPED transfer relation bound to TwoWayRelationMember.
     */
    public boolean isMappedToTwoWayRelation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!isTransferObjectRelation(eObject, ctx)) {
            return false;
        }
        Boolean generateTOs = ctx.getAttribute("generateTransferObjectTypes");
        if (generateTOs != null && !generateTOs) {
            return false;
        }
        OneWayRelationMember rm = (OneWayRelationMember) eObject;
        if (rm.getMemberType() != MemberType.MAPPED || rm.getBinding() == null) {
            return false;
        }
        return rm.getBinding() instanceof TwoWayRelationMember;
    }

    /**
     * Guard for transfer object relations.
     */
    public boolean isTransferObjectRelation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OneWayRelationMember)) {
            return false;
        }
        OneWayRelationMember rm = (OneWayRelationMember) eObject;
        EObject container = rm.eContainer();
        return container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType
                && !(container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType);
    }

    // ==================== Lazy Rules for Binding Elements ====================

    /**
     * Lazy rule to create DataProperty for DERIVED TransferAttribute binding on mapped TO.
     * ETL equivalent: CreateDataPropertyForTransferAttributeBinding
     */
    @TransformRule(
        name = "CreateDataPropertyForTransferAttributeBinding",
        description = "Create DataProperty for DERIVED TransferAttribute binding"
    )
    @Lazy
    @Transform(type = DataMember.class)
    @Guard(method = "isDerivedTransferAttributeOnMappedTO")
    public TransformFunction<DataMember, DataProperty> createDataPropertyForTransferAttributeBinding() {
        return (source, ctx) -> {
            DataProperty target = ctx.create(DataProperty.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/DataPropertyForTransferAttributeBinding
            TransformationHelper.setElementId(target, source, SUFFIX_DATA_PROPERTY_FOR_TRANSFER_ATTRIBUTE_BINDING, ctx);

            // Set name in the pattern: "_" + name + "_" + fqName
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType parentTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.eContainer();
            target.setName("_" + source.getName() + "_" + getNamespaceElementFQName(parentTO).replace("::", "_"));
            target.setRequired(source.isRequired());

            if (source.getDataType() != null) {
                target.setDataType(EsmTypeExtensions.getPSMEquivalent(source.getDataType(), ctx));
            }

            // Set getter expression from source's getterExpression - ETL uses GetterExpressionForDataProperty
            if (source.getGetterExpression() != null && !source.getGetterExpression().trim().isEmpty()) {
                hu.blackbelt.judo.meta.psm.derived.DataExpressionType expr =
                        ctx.create(hu.blackbelt.judo.meta.psm.derived.DataExpressionType.class);
                TransformationHelper.setElementId(expr, source, "GetterExpressionForDataProperty", ctx);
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

            // Add to mapped entity
            if (parentTO.getMapping() != null && parentTO.getMapping().getTarget() != null) {
                hu.blackbelt.judo.meta.esm.structure.Class mappedClass = parentTO.getMapping().getTarget();
                if (mappedClass instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                            EsmEntityTypeExtensions.getPSMEquivalent(
                                    (hu.blackbelt.judo.meta.esm.structure.EntityType) mappedClass, ctx);
                    if (psmEntity != null) {
                        psmEntity.getDataProperties().add(target);
                    }
                }
            }


            LOG.debug("Created DataProperty for TransferAttribute binding: {}", target.getName());
            return target;
        };
    }

    /**
     * Lazy rule to create StaticData for DERIVED TransferAttribute binding on unmapped TO.
     * ETL equivalent: CreateStaticDataForTransferAttributeBinding
     */
    @TransformRule(
        name = "CreateStaticDataForTransferAttributeBinding",
        description = "Create StaticData for DERIVED TransferAttribute binding"
    )
    @Lazy
    @Transform(type = DataMember.class)
    @Guard(method = "isDerivedTransferAttributeOnUnmappedTO")
    public TransformFunction<DataMember, hu.blackbelt.judo.meta.psm.derived.StaticData> createStaticDataForTransferAttributeBinding() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.derived.StaticData target = ctx.create(hu.blackbelt.judo.meta.psm.derived.StaticData.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/StaticDataForTransferAttributeBinding
            TransformationHelper.setElementId(target, source, SUFFIX_STATIC_DATA_FOR_TRANSFER_ATTRIBUTE_BINDING, ctx);

            // Set name in the pattern: "_" + name + "_binding_" + containerName
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType parentTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.eContainer();
            target.setName("_" + source.getName() + "_binding_" + parentTO.getName());
            target.setRequired(source.isRequired());

            if (source.getDataType() != null) {
                target.setDataType(EsmTypeExtensions.getPSMEquivalent(source.getDataType(), ctx));
            }

            // Set getter expression - ETL uses GetterExpressionForStaticDataAsTransferAttributeBinding
            if (source.getGetterExpression() != null && !source.getGetterExpression().trim().isEmpty()) {
                hu.blackbelt.judo.meta.psm.derived.DataExpressionType expr =
                        ctx.create(hu.blackbelt.judo.meta.psm.derived.DataExpressionType.class);
                TransformationHelper.setElementId(expr, source, "GetterExpressionForStaticDataAsTransferAttributeBinding", ctx);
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

            // Add to parent namespace
            EObject grandParent = parentTO.eContainer();
            hu.blackbelt.judo.meta.psm.namespace.Namespace parentNamespace =
                    EsmNamespaceElementExtensions.getParentPSMNamespace(parentTO, ctx);
            TransformationHelper.addToNamespace(parentNamespace, target);


            LOG.debug("Created StaticData for TransferAttribute binding: {}", target.getName());
            return target;
        };
    }

    /**
     * Lazy rule to create NavigationProperty for TransferObjectRelation binding on mapped TO.
     * ETL equivalent: CreateNavigationPropertyForTransferObjectRelationBinding
     */
    @TransformRule(
        name = "CreateNavigationPropertyForTransferObjectRelationBinding",
        description = "Create NavigationProperty for TransferObjectRelation binding"
    )
    @Lazy
    @Transform(type = OneWayRelationMember.class)
    @Guard(method = "isDerivedRelationOnMappedTO")
    public TransformFunction<OneWayRelationMember, NavigationProperty> createNavigationPropertyForTransferObjectRelationBinding() {
        return (source, ctx) -> {
            NavigationProperty target = ctx.create(NavigationProperty.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/NavigationPropertyForTransferObjectRelationBinding
            TransformationHelper.setElementId(target, source, SUFFIX_NAVIGATION_PROPERTY_FOR_TRANSFER_OBJECT_RELATION_BINDING, ctx);

            hu.blackbelt.judo.meta.esm.structure.TransferObjectType parentTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.eContainer();
            target.setName("_" + source.getName() + "_" + getNamespaceElementFQName(parentTO).replace("::", "_"));

            // Set cardinality - ETL uses separate rule with CardinalityForTransferObjectRelationBinding suffix
            Cardinality cardinality = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(cardinality, source, "CardinalityForTransferObjectRelationBinding", ctx);
            cardinality.setLower(source.getLower());
            cardinality.setUpper(source.getUpper());
            target.setCardinality(cardinality);

            // Set target entity type (from target TO's mapping)
            if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null
                        && targetTO.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) targetTO.getMapping().getTarget(), ctx));
                }
            }

            // Set getter expression - ETL uses GetterExpressionForTransferObjectRelationBinding suffix
            if (source.getGetterExpression() != null && !source.getGetterExpression().trim().isEmpty()) {
                ReferenceExpressionType expr = ctx.create(ReferenceExpressionType.class);
                TransformationHelper.setElementId(expr, source, "GetterExpressionForTransferObjectRelationBinding", ctx);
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

            // Add to mapped entity's navigation properties
            if (parentTO.getMapping() != null && parentTO.getMapping().getTarget() != null
                    && parentTO.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(
                                (hu.blackbelt.judo.meta.esm.structure.EntityType) parentTO.getMapping().getTarget(), ctx);
                if (psmEntity != null) {
                    psmEntity.getNavigationProperties().add(target);
                }
            }


            LOG.debug("Created NavigationProperty for TransferObjectRelation binding: {}", target.getName());
            return target;
        };
    }

    /**
     * Lazy rule to create StaticNavigation for TransferObjectRelation on unmapped TO.
     * ETL equivalent: CreateStaticNavigationForExposedGraph
     */
    @TransformRule(
        name = "CreateStaticNavigationForExposedGraph",
        description = "Create StaticNavigation for TransferObjectRelation binding on unmapped TO"
    )
    @Lazy
    @Transform(type = OneWayRelationMember.class)
    @Guard(method = "isDerivedRelationOnUnmappedTO")
    public TransformFunction<OneWayRelationMember, StaticNavigation> createStaticNavigationForExposedGraph() {
        return (source, ctx) -> {
            StaticNavigation target = ctx.create(StaticNavigation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/StaticNavigationForExposedGraph
            TransformationHelper.setElementId(target, source, SUFFIX_STATIC_NAVIGATION_FOR_EXPOSED_GRAPH, ctx);

            hu.blackbelt.judo.meta.esm.structure.TransferObjectType parentTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.eContainer();
            target.setName("_" + source.getName() + "_selector_" + parentTO.getName());

            // Set cardinality with ETL-compatible XMI ID
            Cardinality cardinality = ctx.create(Cardinality.class);
            // ETL uses separate CreateCardinalityForExposedGraphSelector rule
            TransformationHelper.setElementId(cardinality, source, SUFFIX_CARDINALITY_FOR_EXPOSED_GRAPH_SELECTOR, ctx);
            cardinality.setLower(source.getLower());
            cardinality.setUpper(source.getUpper());
            target.setCardinality(cardinality);

            // Set target entity type
            if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null
                        && targetTO.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) targetTO.getMapping().getTarget(), ctx));
                }
            }

            // Set getter expression with ETL-compatible XMI ID
            if (source.getGetterExpression() != null && !source.getGetterExpression().trim().isEmpty()) {
                ReferenceExpressionType expr = ctx.create(ReferenceExpressionType.class);
                // ETL uses separate CreateGetterExpressionForExposedGraphSelector rule
                TransformationHelper.setElementId(expr, source, SUFFIX_GETTER_EXPRESSION_FOR_EXPOSED_GRAPH, ctx);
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

            // Add to _generated_navigations package
            Model esmModel = getEsmModel(parentTO);
            if (esmModel != null) {
                hu.blackbelt.judo.meta.psm.namespace.Package generatedNavPkg =
                        EsmModelExtensions.getPSMGeneratedNavigationNamespaceEquivalent(esmModel, ctx);
                TransformationHelper.addToPackage(generatedNavPkg, target);
            }


            LOG.debug("Created StaticNavigation for exposed graph: {}", target.getName());
            return target;
        };
    }

    // ==================== Range Navigation Property Rules ====================

    /**
     * Lazy rule to create NavigationProperty for TransferObjectRelation range on mapped TO.
     * ETL equivalent: CreateNavigationPropertyForTransferObjectRelationRange
     * Guard: s.isGetRangeSupported() and s.eContainer.isMapped()
     */
    @TransformRule(
        name = "CreateNavigationPropertyForTransferObjectRelationRange",
        description = "Create NavigationProperty for TransferObjectRelation range binding on mapped TO"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isRangeNavigationPropertySupported")
    public TransformFunction<RelationFeature, NavigationProperty> createNavigationPropertyForTransferObjectRelationRange() {
        return (source, ctx) -> {
            NavigationProperty target = ctx.create(NavigationProperty.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/NavigationPropertyForTransferObjectRelationRange
            TransformationHelper.setElementId(target, source, SUFFIX_NAVIGATION_PROPERTY_FOR_TRANSFER_OBJECT_RELATION_RANGE, ctx);

            hu.blackbelt.judo.meta.esm.structure.TransferObjectType parentTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.eContainer();
            target.setName("_" + source.getName() + "_range_" + getNamespaceElementFQName(parentTO).replace("::", "_"));

            // Set cardinality - range is always 0..* - ETL uses CardinalityForTransferObjectRelationRange
            Cardinality cardinality = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(cardinality, source, "CardinalityForTransferObjectRelationRange", ctx);
            cardinality.setLower(0);
            cardinality.setUpper(-1);
            target.setCardinality(cardinality);

            // Set target entity type (from target TO's mapping)
            if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null
                        && targetTO.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) targetTO.getMapping().getTarget(), ctx));
                }
            }

            // Set getter expression based on rangeType - ETL uses different suffixes per range type
            ReferenceExpressionType expr = ctx.create(ReferenceExpressionType.class);
            if (source.getRangeType() == RangeType.ANY) {
                // ETL uses GetterExpressionForTransferObjectRelationAnyRange for ANY range type
                TransformationHelper.setElementId(expr, source, "GetterExpressionForTransferObjectRelationAnyRange", ctx);
                // For ANY range type, use the target entity's FQName
                if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                    hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                            (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                    if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null) {
                        expr.setExpression(getNamespaceElementFQName(targetTO.getMapping().getTarget()));
                    }
                }
            } else {
                // ETL uses GetterExpressionForTransferObjectRelationDerivedRange for DERIVED range type
                TransformationHelper.setElementId(expr, source, "GetterExpressionForTransferObjectRelationDerivedRange", ctx);
                // For DERIVED range type, use the rangeExpression
                expr.setExpression(source.getRangeExpression());
            }
            target.setGetterExpression(expr);

            // Add to mapped entity's navigation properties
            if (parentTO.getMapping() != null && parentTO.getMapping().getTarget() != null
                    && parentTO.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(
                                (hu.blackbelt.judo.meta.esm.structure.EntityType) parentTO.getMapping().getTarget(), ctx);
                if (psmEntity != null) {
                    psmEntity.getNavigationProperties().add(target);
                }
            }


            LOG.debug("Created NavigationProperty for TransferObjectRelation range: {}", target.getName());
            return target;
        };
    }

    /**
     * Lazy rule to create StaticNavigation for TransferObjectRelation range on unmapped TO.
     * ETL equivalent: CreateStaticNavigationForTransferObjectRelationRange
     * Guard: s.isGetRangeSupported() and not s.eContainer.isMapped()
     */
    @TransformRule(
        name = "CreateStaticNavigationForTransferObjectRelationRange",
        description = "Create StaticNavigation for TransferObjectRelation range on unmapped TO"
    )
    @Lazy
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isRangeStaticNavigationSupported")
    public TransformFunction<RelationFeature, StaticNavigation> createStaticNavigationForTransferObjectRelationRange() {
        return (source, ctx) -> {
            StaticNavigation target = ctx.create(StaticNavigation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/StaticNavigationForTransferObjectRelationRange
            TransformationHelper.setElementId(target, source, SUFFIX_STATIC_NAVIGATION_FOR_TRANSFER_OBJECT_RELATION_RANGE, ctx);

            hu.blackbelt.judo.meta.esm.structure.TransferObjectType parentTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.eContainer();
            target.setName("_" + source.getName() + "_range_" + getNamespaceElementFQName(parentTO).replace("::", "_"));

            // Set cardinality - range is always 0..* - ETL uses CardinalityForTransferObjectRelationRange
            Cardinality cardinality = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(cardinality, source, "CardinalityForTransferObjectRelationRange", ctx);
            cardinality.setLower(0);
            cardinality.setUpper(-1);
            target.setCardinality(cardinality);

            // Set target entity type (from target TO's mapping)
            if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null
                        && targetTO.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) targetTO.getMapping().getTarget(), ctx));
                }
            }

            // Set getter expression based on rangeType - ETL uses different suffixes per range type
            ReferenceExpressionType expr = ctx.create(ReferenceExpressionType.class);
            if (source.getRangeType() == RangeType.ANY) {
                // ETL uses GetterExpressionForTransferObjectRelationAnyRange for ANY range type
                TransformationHelper.setElementId(expr, source, "GetterExpressionForTransferObjectRelationAnyRange", ctx);
                // For ANY range type, use the target entity's FQName
                if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                    hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                            (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                    if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null) {
                        expr.setExpression(getNamespaceElementFQName(targetTO.getMapping().getTarget()));
                    }
                }
            } else {
                // ETL uses GetterExpressionForTransferObjectRelationDerivedRange for DERIVED range type
                TransformationHelper.setElementId(expr, source, "GetterExpressionForTransferObjectRelationDerivedRange", ctx);
                // For DERIVED range type, use the rangeExpression
                expr.setExpression(source.getRangeExpression());
            }
            target.setGetterExpression(expr);

            // Add to _generated_navigations package
            Model esmModel = getEsmModel(parentTO);
            if (esmModel != null) {
                hu.blackbelt.judo.meta.psm.namespace.Package generatedNavPkg =
                        EsmModelExtensions.getPSMGeneratedNavigationNamespaceEquivalent(esmModel, ctx);
                TransformationHelper.addToPackage(generatedNavPkg, target);
            }


            LOG.debug("Created StaticNavigation for TransferObjectRelation range: {}", target.getName());
            return target;
        };
    }

    /**
     * Get the PSM range equivalent for a RelationFeature.
     * Called from TransferObjectRelation creation to get the range binding.
     */
    public Object getPSMRangeEquivalent(RelationFeature source, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        EObject container = source.eContainer();
        if (container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
            if (tot.getMapping() != null) {
                return ctx.executeParentRule("CreateNavigationPropertyForTransferObjectRelationRange", source);
            } else {
                return ctx.executeParentRule("CreateStaticNavigationForTransferObjectRelationRange", source);
            }
        }
        return null;
    }

    // ==================== Input Parameter Range Rules ====================

    /**
     * Lazy rule to create NavigationProperty for input parameter range on mapped TO.
     * ETL equivalent: CreateNavigationPropertyForInputParameterRange
     */
    @TransformRule(
        name = "CreateNavigationPropertyForInputParameterRange",
        description = "Create NavigationProperty for input parameter range on mapped TO"
    )
    @Lazy
    @Greedy
    @Transform(type = hu.blackbelt.judo.meta.esm.operation.Parameter.class)
    @Guard(method = "isInputParameterRangeOnMappedTO")
    public TransformFunction<hu.blackbelt.judo.meta.esm.operation.Parameter, NavigationProperty> createNavigationPropertyForInputParameterRange() {
        return (source, ctx) -> {
            NavigationProperty target = ctx.create(NavigationProperty.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/NavigationPropertyForInputParameterRange
            TransformationHelper.setElementId(target, source, SUFFIX_NAVIGATION_PROPERTY_FOR_INPUT_PARAMETER_RANGE, ctx);

            // Get parent hierarchy: Parameter -> Operation -> TransferObjectType
            Operation esmOperation = (Operation) source.eContainer();
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType parentTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) esmOperation.eContainer();

            // Set name: "_" + operationName + "_range_" + parentTO FQName
            target.setName("_" + esmOperation.getName() + "_range_" + getNamespaceElementFQName(parentTO).replace("::", "_"));

            // Set cardinality - range is always 0..*
            Cardinality cardinality = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/NavigationPropertyForInputParameterRange/Cardinality
            TransformationHelper.setElementId(cardinality, source, SUFFIX_NAVIGATION_PROPERTY_FOR_INPUT_PARAMETER_RANGE + "/Cardinality", ctx);
            cardinality.setLower(0);
            cardinality.setUpper(-1);
            target.setCardinality(cardinality);

            // Set target entity type (from target TO's mapping)
            if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null
                        && targetTO.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) targetTO.getMapping().getTarget(), ctx));
                }
            }

            // Set getter expression based on rangeType
            ReferenceExpressionType expr = ctx.create(ReferenceExpressionType.class);
            if (source.getRangeType() == RangeType.ANY) {
                // For ANY range type, use the target entity's FQName
                if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                    hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                            (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                    if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null) {
                        expr.setExpression(getNamespaceElementFQName(targetTO.getMapping().getTarget()));
                    }
                }
            } else {
                // For DERIVED range type, use the rangeExpression
                expr.setExpression(source.getRangeExpression());
            }
            target.setGetterExpression(expr);

            // Add to parent TO's mapped entity's navigation properties
            if (parentTO.getMapping() != null && parentTO.getMapping().getTarget() != null
                    && parentTO.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(
                                (hu.blackbelt.judo.meta.esm.structure.EntityType) parentTO.getMapping().getTarget(), ctx);
                if (psmEntity != null) {
                    psmEntity.getNavigationProperties().add(target);
                }
            }


            LOG.debug("Created NavigationProperty for input parameter range: {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for input parameter range on mapped TO.
     */
    public boolean isInputParameterRangeOnMappedTO(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof hu.blackbelt.judo.meta.esm.operation.Parameter)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.operation.Parameter param = (hu.blackbelt.judo.meta.esm.operation.Parameter) eObject;
        if (!EsmUtils.isGetRangeSupported(param)) {
            return false;
        }
        // Check: Parameter -> Operation -> TransferObjectType (mapped)
        EObject operation = param.eContainer();
        if (!(operation instanceof Operation)) {
            return false;
        }
        EObject tot = operation.eContainer();
        if (!(tot instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)) {
            return false;
        }
        return ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) tot).getMapping() != null;
    }

    /**
     * Lazy rule to create StaticNavigation for input parameter range on unmapped TO.
     * ETL equivalent: CreateStaticNavigationForInputParameterRange
     */
    @TransformRule(
        name = "CreateStaticNavigationForInputParameterRange",
        description = "Create StaticNavigation for input parameter range on unmapped TO"
    )
    @Lazy
    @Greedy
    @Transform(type = hu.blackbelt.judo.meta.esm.operation.Parameter.class)
    @Guard(method = "isInputParameterRangeOnUnmappedTO")
    public TransformFunction<hu.blackbelt.judo.meta.esm.operation.Parameter, StaticNavigation> createStaticNavigationForInputParameterRange() {
        return (source, ctx) -> {
            StaticNavigation target = ctx.create(StaticNavigation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/StaticNavigationForInputParameterRange
            TransformationHelper.setElementId(target, source, SUFFIX_STATIC_NAVIGATION_FOR_INPUT_PARAMETER_RANGE, ctx);

            // Get parent hierarchy: Parameter -> Operation -> TransferObjectType
            Operation esmOperation = (Operation) source.eContainer();
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType parentTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) esmOperation.eContainer();

            // Set name: "_" + operationName + "_range_" + parentTO FQName
            target.setName("_" + esmOperation.getName() + "_range_" + getNamespaceElementFQName(parentTO).replace("::", "_"));

            // Set cardinality - range is always 0..*
            Cardinality cardinality = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/StaticNavigationForInputParameterRange/Cardinality
            TransformationHelper.setElementId(cardinality, source, SUFFIX_STATIC_NAVIGATION_FOR_INPUT_PARAMETER_RANGE + "/Cardinality", ctx);
            cardinality.setLower(0);
            cardinality.setUpper(-1);
            target.setCardinality(cardinality);

            // Set target entity type (from target TO's mapping)
            if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null
                        && targetTO.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) targetTO.getMapping().getTarget(), ctx));
                }
            }

            // Set getter expression based on rangeType
            ReferenceExpressionType expr = ctx.create(ReferenceExpressionType.class);
            if (source.getRangeType() == RangeType.ANY) {
                // For ANY range type, use the target entity's FQName
                if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                    hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                            (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                    if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null) {
                        expr.setExpression(getNamespaceElementFQName(targetTO.getMapping().getTarget()));
                    }
                }
            } else {
                // For DERIVED range type, use the rangeExpression
                expr.setExpression(source.getRangeExpression());
            }
            target.setGetterExpression(expr);

            // Add to generated navigation root package
            EObject rootContainer = EcoreUtil.getRootContainer(source);
            if (rootContainer instanceof Model) {
                Model esmModel = (Model) rootContainer;
                hu.blackbelt.judo.meta.psm.namespace.Package psmPackage = ctx.executeParentRule(
                        SUFFIX_GENERATED_NAVIGATIONS, esmModel);
                TransformationHelper.addToPackage(psmPackage, target);
            }


            LOG.debug("Created StaticNavigation for input parameter range: {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for input parameter range on unmapped TO.
     */
    public boolean isInputParameterRangeOnUnmappedTO(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof hu.blackbelt.judo.meta.esm.operation.Parameter)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.operation.Parameter param = (hu.blackbelt.judo.meta.esm.operation.Parameter) eObject;
        if (!EsmUtils.isGetRangeSupported(param)) {
            return false;
        }
        // Check: Parameter -> Operation -> TransferObjectType (unmapped)
        EObject operation = param.eContainer();
        if (!(operation instanceof Operation)) {
            return false;
        }
        EObject tot = operation.eContainer();
        if (!(tot instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)) {
            return false;
        }
        return ((hu.blackbelt.judo.meta.esm.structure.TransferObjectType) tot).getMapping() == null;
    }

    // ==================== Default Navigation Property Rules ====================

    /**
     * Lazy rule to create NavigationProperty for TransferObjectRelation default on mapped TO.
     * ETL equivalent: CreateNavigationPropertyForTransferObjectRelationDefaultValue
     * Guard: s.isDefaultExpressionSupported() and s.eContainer.isMapped()
     */
    @TransformRule(
        name = "CreateNavigationPropertyForTransferObjectRelationDefaultValue",
        description = "Create NavigationProperty for TransferObjectRelation default value on mapped TO"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isDefaultNavigationPropertySupported")
    public TransformFunction<RelationFeature, NavigationProperty> createNavigationPropertyForTransferObjectRelationDefaultValue() {
        return (source, ctx) -> {
            NavigationProperty target = ctx.create(NavigationProperty.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/NavigationPropertyForTransferObjectRelationDefaultValue
            TransformationHelper.setElementId(target, source, SUFFIX_NAVIGATION_PROPERTY_FOR_DEFAULT_VALUE, ctx);

            hu.blackbelt.judo.meta.esm.structure.TransferObjectType parentTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.eContainer();
            target.setName("_" + source.getName() + "_default_" + getNamespaceElementFQName(parentTO).replace("::", "_"));

            // Set cardinality - default is 0..upper - ETL uses CardinalityForTransferObjectRelationDefault
            Cardinality cardinality = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(cardinality, source, "CardinalityForTransferObjectRelationDefault", ctx);
            cardinality.setLower(0);
            cardinality.setUpper(source.getUpper());
            target.setCardinality(cardinality);

            // Set target entity type (from target TO's mapping)
            if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null
                        && targetTO.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) targetTO.getMapping().getTarget(), ctx));
                }
            }

            // Set getter expression using defaultExpression - ETL uses GetterExpressionForTransferObjectRelationDefault
            ReferenceExpressionType expr = ctx.create(ReferenceExpressionType.class);
            TransformationHelper.setElementId(expr, source, "GetterExpressionForTransferObjectRelationDefault", ctx);
            expr.setExpression(source.getDefaultExpression());
            target.setGetterExpression(expr);

            // Add to mapped entity's navigation properties
            if (parentTO.getMapping() != null && parentTO.getMapping().getTarget() != null
                    && parentTO.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(
                                (hu.blackbelt.judo.meta.esm.structure.EntityType) parentTO.getMapping().getTarget(), ctx);
                if (psmEntity != null) {
                    psmEntity.getNavigationProperties().add(target);
                }
            }


            LOG.debug("Created NavigationProperty for TransferObjectRelation default value: {}", target.getName());
            return target;
        };
    }

    /**
     * Lazy rule to create StaticNavigation for TransferObjectRelation default on unmapped TO.
     * ETL equivalent: CreateStaticNavigationForTransferObjectRelationDefaultValue
     * Guard: s.isDefaultExpressionSupported() and not s.eContainer.isMapped()
     */
    @TransformRule(
        name = "CreateStaticNavigationForTransferObjectRelationDefaultValue",
        description = "Create StaticNavigation for TransferObjectRelation default value on unmapped TO"
    )
    @Lazy
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isDefaultStaticNavigationSupported")
    public TransformFunction<RelationFeature, StaticNavigation> createStaticNavigationForTransferObjectRelationDefaultValue() {
        return (source, ctx) -> {
            StaticNavigation target = ctx.create(StaticNavigation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/StaticNavigationForTransferObjectRelationDefaultValue
            TransformationHelper.setElementId(target, source, SUFFIX_STATIC_NAVIGATION_FOR_DEFAULT_VALUE, ctx);

            hu.blackbelt.judo.meta.esm.structure.TransferObjectType parentTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.eContainer();
            target.setName("_" + source.getName() + "_default_" + parentTO.getName());

            // Set cardinality - default is 0..upper - ETL uses CardinalityForTransferObjectRelationDefault
            Cardinality cardinality = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(cardinality, source, "CardinalityForTransferObjectRelationDefault", ctx);
            cardinality.setLower(0);
            cardinality.setUpper(source.getUpper());
            target.setCardinality(cardinality);

            // Set target entity type (from target TO's mapping)
            if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null
                        && targetTO.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    target.setTarget(EsmEntityTypeExtensions.getPSMEquivalent(
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) targetTO.getMapping().getTarget(), ctx));
                }
            }

            // Set getter expression using defaultExpression - ETL uses GetterExpressionForTransferObjectRelationDefault
            ReferenceExpressionType expr = ctx.create(ReferenceExpressionType.class);
            TransformationHelper.setElementId(expr, source, "GetterExpressionForTransferObjectRelationDefault", ctx);
            expr.setExpression(source.getDefaultExpression());
            target.setGetterExpression(expr);

            // Add to parent namespace (grandparent of the TO)
            EObject grandParent = parentTO.eContainer();
            if (grandParent instanceof hu.blackbelt.judo.meta.esm.namespace.Namespace) {
                hu.blackbelt.judo.meta.psm.namespace.Namespace psmGrandParent =
                        EsmNamespaceElementExtensions.getParentPSMNamespace(parentTO, ctx);
                TransformationHelper.addToNamespace(psmGrandParent, target);
            }


            LOG.debug("Created StaticNavigation for TransferObjectRelation default value: {}", target.getName());
            return target;
        };
    }

    /**
     * Get the PSM default equivalent for a RelationFeature.
     * Called from TransferObjectRelation creation to get the default binding.
     */
    public Object getPSMDefaultEquivalent(RelationFeature source, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        EObject container = source.eContainer();
        if (container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
            if (tot.getMapping() != null) {
                return ctx.executeParentRule("CreateNavigationPropertyForTransferObjectRelationDefaultValue", source);
            } else {
                return ctx.executeParentRule("CreateStaticNavigationForTransferObjectRelationDefaultValue", source);
            }
        }
        return null;
    }

    /**
     * Guard for default NavigationProperty on mapped TO.
     * ETL equivalent: s.isDefaultExpressionSupported() and s.eContainer.isMapped()
     */
    public boolean isDefaultNavigationPropertySupported(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature rf = (RelationFeature) eObject;
        EObject container = rf.eContainer();
        // Include both TransferObjectType and EntityType (EntityType extends TransferObjectType)
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
        return tot.getMapping() != null && isDefaultExpressionSupported(rf);
    }

    /**
     * Guard for default StaticNavigation on unmapped TO.
     * ETL equivalent: s.isDefaultExpressionSupported() and not s.eContainer.isMapped()
     */
    public boolean isDefaultStaticNavigationSupported(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature rf = (RelationFeature) eObject;
        EObject container = rf.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)
                || container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
        return tot.getMapping() == null && isDefaultExpressionSupported(rf);
    }

    /**
     * Get PSM default equivalent for Default TO relation (on EntityType container).
     * For EntityType containers, always returns NavigationProperty (EntityType is always "mapped").
     * ETL equivalent: getPSMDefaultEquivalent() operation on RelationFeature
     */
    private Object getDefaultTOPSMDefaultEquivalent(RelationFeature source, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        EObject container = source.eContainer();
        // For EntityType containers, always use NavigationProperty (EntityType is always "mapped")
        if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            return ctx.executeParentRule("CreateNavigationPropertyForTransferObjectRelationDefaultValue", source);
        }
        // For TransferObjectType containers, check if mapped
        if (container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
            if (tot.getMapping() != null) {
                return ctx.executeParentRule("CreateNavigationPropertyForTransferObjectRelationDefaultValue", source);
            } else {
                return ctx.executeParentRule("CreateStaticNavigationForTransferObjectRelationDefaultValue", source);
            }
        }
        return null;
    }

    /**
     * Get PSM range equivalent for Default TO relation.
     * For EntityType containers, always returns NavigationProperty (EntityType is always "mapped").
     * ETL equivalent: getPSMRangeEquivalent() operation on RelationFeature
     */
    private Object getDefaultTOPSMRangeEquivalent(RelationFeature source, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        EObject container = source.eContainer();
        // For EntityType containers, always use NavigationProperty (EntityType is always "mapped")
        if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            return ctx.executeParentRule("CreateNavigationPropertyForTransferObjectRelationRange", source);
        }
        // For TransferObjectType containers, check if mapped
        if (container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
            if (tot.getMapping() != null) {
                return ctx.executeParentRule("CreateNavigationPropertyForTransferObjectRelationRange", source);
            } else {
                return ctx.executeParentRule("CreateStaticNavigationForTransferObjectRelationRange", source);
            }
        }
        return null;
    }

    /**
     * Check if a RelationFeature supports default expression.
     * ETL equivalent: isNotDerived() and self.target.isMapped() and self.defaultExpression.isDefined() and self.defaultExpression.trim().length() > 0
     */
    private boolean isDefaultExpressionSupported(RelationFeature rf) {
        // isNotDerived: memberType != DERIVED and not (memberType == MAPPED and binding.memberType == DERIVED)
        if (!isNotDerived(rf)) {
            return false;
        }
        // target must be mapped (EntityType is always "mapped", TransferObjectType must have mapping)
        // ETL: self.target.isMapped()
        if (rf.getTarget() == null) {
            return false;
        }
        if (rf.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            // EntityType targets are always considered "mapped"
        } else if (rf.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) rf.getTarget();
            if (targetTO.getMapping() == null) {
                return false;
            }
        } else {
            // Not EntityType nor TransferObjectType - not supported
            return false;
        }
        // defaultExpression must be defined and non-empty
        return rf.getDefaultExpression() != null && !rf.getDefaultExpression().trim().isEmpty();
    }

    /**
     * Check if a RelationFeature is not derived.
     * ETL: self.memberType <> ESM!MemberType#DERIVED and not (self.memberType == ESM!MemberType#MAPPED and self.binding.memberType == ESM!MemberType#DERIVED)
     */
    private boolean isNotDerived(RelationFeature rf) {
        if (rf.getMemberType() == MemberType.DERIVED) {
            return false;
        }
        if (rf.getMemberType() == MemberType.MAPPED) {
            // Check if binding is derived
            if (rf instanceof OneWayRelationMember) {
                OneWayRelationMember owrm = (OneWayRelationMember) rf;
                if (owrm.getBinding() != null && owrm.getBinding().getMemberType() == MemberType.DERIVED) {
                    return false;
                }
            } else if (rf instanceof TwoWayRelationMember) {
                TwoWayRelationMember twrm = (TwoWayRelationMember) rf;
                if (twrm.getBinding() != null && twrm.getBinding().getMemberType() == MemberType.DERIVED) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Get the fully qualified name for a namespace element.
     */
    private String getNamespaceElementFQName(hu.blackbelt.judo.meta.esm.namespace.NamespaceElement element) {
        return EsmNamespaceElementExtensions.getNamespaceElementFQName(element);
    }

    /**
     * Get the ESM Model by traversing up the containment hierarchy.
     */
    private Model getEsmModel(EObject element) {
        EObject root = EcoreUtil.getRootContainer(element);
        if (root instanceof Model) {
            return (Model) root;
        }
        return null;
    }

    /**
     * Guard for DERIVED TransferAttribute on mapped TO.
     */
    public boolean isDerivedTransferAttributeOnMappedTO(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataMember)) {
            return false;
        }
        DataMember dm = (DataMember) eObject;
        EObject container = dm.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)
                || container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
        return dm.getMemberType() == MemberType.DERIVED
                && tot.getMapping() != null
                && dm.getGetterExpression() != null
                && !dm.getGetterExpression().trim().isEmpty();
    }

    /**
     * Guard for DERIVED TransferAttribute on unmapped TO.
     */
    public boolean isDerivedTransferAttributeOnUnmappedTO(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataMember)) {
            return false;
        }
        DataMember dm = (DataMember) eObject;
        EObject container = dm.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)
                || container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
        return dm.getMemberType() == MemberType.DERIVED
                && tot.getMapping() == null
                && dm.getGetterExpression() != null
                && !dm.getGetterExpression().trim().isEmpty();
    }

    /**
     * Guard for derived relation on mapped TO (for creating NavigationProperty).
     */
    public boolean isDerivedRelationOnMappedTO(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OneWayRelationMember)) {
            return false;
        }
        OneWayRelationMember rm = (OneWayRelationMember) eObject;
        EObject container = rm.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)
                || container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
        // Need mapping and target mapping
        if (tot.getMapping() == null) {
            return false;
        }
        if (rm.getTarget() == null || !(rm.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) rm.getTarget();
        return targetTO.getMapping() != null
                && rm.getGetterExpression() != null
                && !rm.getGetterExpression().trim().isEmpty();
    }

    /**
     * Guard for derived relation on unmapped TO (for creating StaticNavigation).
     */
    public boolean isDerivedRelationOnUnmappedTO(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Boolean generateActors = ctx.getAttribute("generateActors");
        if (generateActors != null && !generateActors) {
            return false;
        }
        if (!(eObject instanceof OneWayRelationMember)) {
            return false;
        }
        OneWayRelationMember rm = (OneWayRelationMember) eObject;
        EObject container = rm.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)
                || container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
        // Unmapped TO with target having mapping
        if (tot.getMapping() != null) {
            return false;
        }
        if (rm.getTarget() == null || !(rm.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) rm.getTarget();
        return targetTO.getMapping() != null
                && rm.getGetterExpression() != null
                && !rm.getGetterExpression().trim().isEmpty();
    }

    /**
     * Guard for range NavigationProperty on mapped TO.
     * ETL guard: s.isGetRangeSupported() and s.eContainer.isMapped()
     */
    public boolean isRangeNavigationPropertySupported(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature rf = (RelationFeature) eObject;
        EObject container = rf.eContainer();
        // Include both TransferObjectType and EntityType (EntityType extends TransferObjectType)
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
        // Must be mapped TO with getRange supported
        return tot.getMapping() != null && EsmUtils.isGetRangeSupported(rf);
    }

    /**
     * Guard for range StaticNavigation on unmapped TO.
     * ETL guard: s.isGetRangeSupported() and not s.eContainer.isMapped()
     */
    public boolean isRangeStaticNavigationSupported(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature rf = (RelationFeature) eObject;
        EObject container = rf.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)
                || container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
        // Must be unmapped TO with getRange supported
        return tot.getMapping() == null && EsmUtils.isGetRangeSupported(rf);
    }

    // ==================== Default Transfer Object Type Attribute Rules ====================

    /**
     * Create TransferAttribute for STORED DataMember on EntityType for default TO.
     * ETL equivalent: CreateTransferAttributeFromAttributeForDefaultTransferObjectType
     */
    @TransformRule(
        name = "CreateTransferAttributeFromAttributeForDefaultTransferObjectType",
        description = "Create TransferAttribute for STORED DataMember on EntityType"
    )
    @Transform(type = DataMember.class)
    @Guard(method = "isStoredEntityAttribute")
    public TransformFunction<DataMember, TransferAttribute> createTransferAttributeFromAttributeForDefaultTransferObjectType() {
        return (source, ctx) -> {
            TransferAttribute target = ctx.create(TransferAttribute.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/TransferAttributeFromAttributeForDefaultTransferObjectType
            TransformationHelper.setElementId(target, source, SUFFIX_TRANSFER_ATTRIBUTE_FROM_ATTRIBUTE, ctx);

            target.setName(source.getName());
            target.setRequired(source.isRequired());
            if (source.getDataType() != null) {
                target.setDataType(EsmTypeExtensions.getPSMEquivalent(source.getDataType(), ctx));
            }

            // Set default value if supported
            Object defaultEquivalent = getDataMemberPSMDefaultEquivalent(source, ctx);
            if (defaultEquivalent instanceof DataProperty) {
                target.setDefaultValue((DataProperty) defaultEquivalent);
            } else if (defaultEquivalent instanceof hu.blackbelt.judo.meta.psm.derived.StaticData) {
                target.setDefaultValue((hu.blackbelt.judo.meta.psm.derived.StaticData) defaultEquivalent);
            }

            // Set binding to the PSM Attribute
            // ZETA: Use named equivalent for explicit rule resolution
            Attribute psmAttr = ctx.equivalent(source, SUFFIX_ATTRIBUTE);
            if (psmAttr != null) {
                target.setBinding(psmAttr);
            }

            // Add to entity's default transfer object type
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                MappedTransferObjectType defaultTO = EsmEntityTypeExtensions.getDefaultTransferObjectType(
                        (hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                if (defaultTO != null) {
                    defaultTO.getAttributes().add(target);
                }
            }

            LOG.debug("Created TransferAttribute for DefaultTransferObjectType (STORED): {}", target.getName());
            return target;
        };
    }

    /**
     * Create TransferAttribute for DERIVED DataMember on EntityType for default TO.
     * ETL equivalent: CreateTransferAttributeFromPropertyForDefaultTransferObjectType
     */
    @TransformRule(
        name = "CreateTransferAttributeFromPropertyForDefaultTransferObjectType",
        description = "Create TransferAttribute for DERIVED DataMember on EntityType"
    )
    @Transform(type = DataMember.class)
    @Guard(method = "isDerivedEntityAttribute")
    public TransformFunction<DataMember, TransferAttribute> createTransferAttributeFromPropertyForDefaultTransferObjectType() {
        return (source, ctx) -> {
            TransferAttribute target = ctx.create(TransferAttribute.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/TransferAttributeFromPropertyForDefaultTransferObjectType
            TransformationHelper.setElementId(target, source, SUFFIX_TRANSFER_ATTRIBUTE_FROM_PROPERTY, ctx);

            target.setName(source.getName());
            target.setRequired(source.isRequired());
            if (source.getDataType() != null) {
                target.setDataType(EsmTypeExtensions.getPSMEquivalent(source.getDataType(), ctx));
            }

            // Set binding to the PSM DataProperty
            // ZETA: Use named equivalent for explicit rule resolution
            DataProperty psmProp = ctx.equivalent(source, SUFFIX_DATA_PROPERTY);
            if (psmProp != null) {
                target.setBinding(psmProp);
            }

            // Add to entity's default transfer object type
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                MappedTransferObjectType defaultTO = EsmEntityTypeExtensions.getDefaultTransferObjectType(
                        (hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                if (defaultTO != null) {
                    defaultTO.getAttributes().add(target);
                }
            }

            LOG.debug("Created TransferAttribute for DefaultTransferObjectType (DERIVED): {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for STORED DataMember on EntityType for default TO.
     */
    public boolean isStoredEntityAttribute(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Boolean generateDefaultTOs = ctx.getAttribute("generateDefaultTransferObjectTypes");
        if (generateDefaultTOs != null && !generateDefaultTOs) {
            return false;
        }
        if (!(eObject instanceof DataMember)) {
            return false;
        }
        DataMember dm = (DataMember) eObject;
        EObject container = dm.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType)) {
            return false;
        }
        return dm.getMemberType() == MemberType.STORED;
    }

    /**
     * Guard for DERIVED DataMember on EntityType for default TO.
     */
    public boolean isDerivedEntityAttribute(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Boolean generateDefaultTOs = ctx.getAttribute("generateDefaultTransferObjectTypes");
        if (generateDefaultTOs != null && !generateDefaultTOs) {
            return false;
        }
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

    // ==================== Default Transfer Object Type Relation Rules ====================

    /**
     * Lazy rule to create Cardinality for TransferObjectRelation on default TO.
     * ETL equivalent: CreateCardinalityOfTransferObjectRelationForDefaultTransferObjectType
     */
    @TransformRule(
        name = "CreateCardinalityOfTransferObjectRelationForDefaultTransferObjectType",
        description = "Create Cardinality for TransferObjectRelation on default TO"
    )
    @Lazy
    @Greedy
    @Transform(type = RelationFeature.class)
    public TransformFunction<RelationFeature, Cardinality> createCardinalityOfTransferObjectRelationForDefaultTransferObjectType() {
        return (source, ctx) -> {
            Cardinality target = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/CardinalityOfTransferObjectRelationForDefaultTransferObjectType
            TransformationHelper.setElementId(target, source, SUFFIX_CARDINALITY_FOR_DEFAULT_TO, ctx);
            target.setLower(source.getLower());
            target.setUpper(source.getUpper());

            return target;
        };
    }

    /**
     * Helper method to set base properties on TransferObjectRelation for default TO.
     */
    private void setDefaultTORelationBaseProperties(RelationFeature source, TransferObjectRelation target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        target.setName(source.getName());

        // Set cardinality
        Cardinality cardinality = ctx.executeParentRule(
                "CreateCardinalityOfTransferObjectRelationForDefaultTransferObjectType", source);
        target.setCardinality(cardinality);

        // Set target to target entity's default TO
        if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            MappedTransferObjectType targetDefaultTO = EsmEntityTypeExtensions.getDefaultTransferObjectType(
                    (hu.blackbelt.judo.meta.esm.structure.EntityType) source.getTarget(), ctx);
            target.setTarget(targetDefaultTO);
        }

        // Set embedded flags - these methods are on ReferenceTypedElement which RelationFeature extends
        target.setEmbedded(source.isAggregation());
        if (source.isCreateAllowed()) {
            target.setEmbeddedCreate(true);
        }
        if (source.isUpdateAllowed()) {
            target.setEmbeddedUpdate(true);
        }
        if (source.isDeleteAllowed()) {
            target.setEmbeddedDelete(true);
        }

        // Set range if getRange is supported
        // ETL equivalent: if (s.isGetRangeSupported()) { t.range = s.getPSMRangeEquivalent(); }
        if (EsmUtils.isGetRangeSupported(source)) {
            Object rangeEquivalent = getDefaultTOPSMRangeEquivalent(source, ctx);
            if (rangeEquivalent instanceof NavigationProperty) {
                target.setRange((NavigationProperty) rangeEquivalent);
            } else if (rangeEquivalent instanceof StaticNavigation) {
                target.setRange((StaticNavigation) rangeEquivalent);
            }
        }

        // Set default value if default expression is supported
        // ETL equivalent: if (s.isDefaultExpressionSupported()) { t.defaultValue = s.getPSMDefaultEquivalent(); }
        if (isDefaultExpressionSupported(source)) {
            Object defaultEquivalent = getDefaultTOPSMDefaultEquivalent(source, ctx);
            if (defaultEquivalent instanceof NavigationProperty) {
                target.setDefaultValue((NavigationProperty) defaultEquivalent);
            } else if (defaultEquivalent instanceof StaticNavigation) {
                target.setDefaultValue((StaticNavigation) defaultEquivalent);
            }
        }
    }

    /**
     * Create TransferObjectRelation for STORED composition OneWayRelationMember on EntityType.
     * ETL equivalent: CreateTransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberContainment
     */
    @TransformRule(
        name = "CreateTransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberContainment",
        description = "Create TransferObjectRelation for STORED containment OneWayRelationMember"
    )
    @Transform(type = OneWayRelationMember.class)
    @Guard(method = "isStoredContainmentEntityRelation")
    public TransformFunction<OneWayRelationMember, TransferObjectRelation> createTransferObjectRelationForDefaultTOFromContainment() {
        return (source, ctx) -> {
            TransferObjectRelation target = ctx.create(TransferObjectRelation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/TransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberContainment
            TransformationHelper.setElementId(target, source, SUFFIX_RELATION_FOR_DEFAULT_TO_CONTAINMENT, ctx);
            setDefaultTORelationBaseProperties(source, target, ctx);

            target.setEmbedded(source.isComposition());

            // Set binding to Containment
            // ZETA: Use named equivalent for explicit rule resolution
            Containment containment = ctx.equivalent(source, SUFFIX_CONTAINMENT);
            if (containment != null) {
                target.setBinding(containment);
            }

            // Add to entity's default transfer object type
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                MappedTransferObjectType defaultTO = EsmEntityTypeExtensions.getDefaultTransferObjectType(
                        (hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                if (defaultTO != null) {
                    defaultTO.getRelations().add(target);
                }
            }

            LOG.debug("Created TransferObjectRelation for DefaultTransferObjectType (containment): {}", target.getName());
            return target;
        };
    }

    /**
     * Create TransferObjectRelation for STORED non-containment OneWayRelationMember on EntityType.
     * ETL equivalent: CreateTransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberNotContainment
     */
    @TransformRule(
        name = "CreateTransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberNotContainment",
        description = "Create TransferObjectRelation for STORED non-containment OneWayRelationMember"
    )
    @Transform(type = OneWayRelationMember.class)
    @Guard(method = "isStoredNonContainmentEntityRelation")
    public TransformFunction<OneWayRelationMember, TransferObjectRelation> createTransferObjectRelationForDefaultTOFromAssociation() {
        return (source, ctx) -> {
            TransferObjectRelation target = ctx.create(TransferObjectRelation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/TransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberNotContainment
            TransformationHelper.setElementId(target, source, SUFFIX_RELATION_FOR_DEFAULT_TO_NOT_CONTAINMENT, ctx);
            setDefaultTORelationBaseProperties(source, target, ctx);

            // Set binding to AssociationEnd
            // ZETA: Use named equivalent for explicit rule resolution
            AssociationEnd assocEnd = ctx.equivalent(source, SUFFIX_ASSOCIATION_END_WITHOUT_PARTNER);
            if (assocEnd != null) {
                target.setBinding(assocEnd);
            }

            // Add to entity's default transfer object type
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                MappedTransferObjectType defaultTO = EsmEntityTypeExtensions.getDefaultTransferObjectType(
                        (hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                if (defaultTO != null) {
                    defaultTO.getRelations().add(target);
                }
            }

            LOG.debug("Created TransferObjectRelation for DefaultTransferObjectType (association): {}", target.getName());
            return target;
        };
    }

    /**
     * Create TransferObjectRelation for DERIVED OneWayRelationMember on EntityType.
     * ETL equivalent: CreateTransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberProperty
     */
    @TransformRule(
        name = "CreateTransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberProperty",
        description = "Create TransferObjectRelation for DERIVED OneWayRelationMember on EntityType"
    )
    @Transform(type = OneWayRelationMember.class)
    @Guard(method = "isDerivedEntityRelation")
    public TransformFunction<OneWayRelationMember, TransferObjectRelation> createTransferObjectRelationForDefaultTOFromProperty() {
        return (source, ctx) -> {
            TransferObjectRelation target = ctx.create(TransferObjectRelation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/TransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberProperty
            TransformationHelper.setElementId(target, source, SUFFIX_RELATION_FOR_DEFAULT_TO_PROPERTY, ctx);
            setDefaultTORelationBaseProperties(source, target, ctx);

            // Set binding to NavigationProperty
            // ZETA: Use named equivalent for explicit rule resolution
            NavigationProperty navProp = ctx.equivalent(source, SUFFIX_NAVIGATION_PROPERTY);
            if (navProp != null) {
                target.setBinding(navProp);
            }

            // Add to entity's default transfer object type
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                MappedTransferObjectType defaultTO = EsmEntityTypeExtensions.getDefaultTransferObjectType(
                        (hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                if (defaultTO != null) {
                    defaultTO.getRelations().add(target);
                }
            }

            LOG.debug("Created TransferObjectRelation for DefaultTransferObjectType (property): {}", target.getName());
            return target;
        };
    }

    /**
     * Create TransferObjectRelation for TwoWayRelationMember on EntityType.
     * ETL equivalent: CreateTransferObjectRelationForDefaultTransferObjectTypeFromTwoWayRelationMember
     */
    @TransformRule(
        name = "CreateTransferObjectRelationForDefaultTransferObjectTypeFromTwoWayRelationMember",
        description = "Create TransferObjectRelation for TwoWayRelationMember on EntityType"
    )
    @Transform(type = TwoWayRelationMember.class)
    @Guard(method = "isTwoWayEntityRelation")
    public TransformFunction<TwoWayRelationMember, TransferObjectRelation> createTransferObjectRelationForDefaultTOFromTwoWay() {
        return (source, ctx) -> {
            TransferObjectRelation target = ctx.create(TransferObjectRelation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/TransferObjectRelationForDefaultTransferObjectTypeFromTwoWayRelationMember
            TransformationHelper.setElementId(target, source, SUFFIX_RELATION_FOR_DEFAULT_TO_TWO_WAY, ctx);

            // Use helper to set common properties including embedded flags
            setDefaultTORelationBasePropertiesForTwoWay(source, target, ctx);

            // Set binding to AssociationEnd
            // ZETA: Use named equivalent for explicit rule resolution
            AssociationEnd assocEnd = ctx.equivalent(source, SUFFIX_ASSOCIATION_END_WITH_PARTNER);
            if (assocEnd != null) {
                target.setBinding(assocEnd);
            }

            // Add to entity's default transfer object type
            EObject container = source.eContainer();
            if (container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                MappedTransferObjectType defaultTO = EsmEntityTypeExtensions.getDefaultTransferObjectType(
                        (hu.blackbelt.judo.meta.esm.structure.EntityType) container, ctx);
                if (defaultTO != null) {
                    defaultTO.getRelations().add(target);
                }
            }

            LOG.debug("Created TransferObjectRelation for DefaultTransferObjectType (two-way): {}", target.getName());
            return target;
        };
    }

    /**
     * Helper method to set base properties on TransferObjectRelation for TwoWayRelationMember.
     */
    private void setDefaultTORelationBasePropertiesForTwoWay(TwoWayRelationMember source, TransferObjectRelation target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        target.setName(source.getName());

        // Set cardinality - ETL extends CreateTransferObjectRelationForDefaultTransferObjectType which uses
        // CardinalityOfTransferObjectRelationForDefaultTransferObjectType suffix for all relation types
        Cardinality cardinality = ctx.create(Cardinality.class);
        TransformationHelper.setElementId(cardinality, source, SUFFIX_CARDINALITY_FOR_DEFAULT_TO, ctx);
        cardinality.setLower(source.getLower());
        cardinality.setUpper(source.getUpper());
        target.setCardinality(cardinality);

        // Set target to target entity's default TO
        if (source.getTarget() != null && source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            MappedTransferObjectType targetDefaultTO = EsmEntityTypeExtensions.getDefaultTransferObjectType(
                    (hu.blackbelt.judo.meta.esm.structure.EntityType) source.getTarget(), ctx);
            target.setTarget(targetDefaultTO);
        }

        // Set embedded flags
        target.setEmbedded(source.isAggregation());
        if (source.isCreateAllowed()) {
            target.setEmbeddedCreate(true);
        }
        if (source.isUpdateAllowed()) {
            target.setEmbeddedUpdate(true);
        }
        if (source.isDeleteAllowed()) {
            target.setEmbeddedDelete(true);
        }

        // Set range if getRange is supported
        // ETL equivalent: if (s.isGetRangeSupported()) { t.range = s.getPSMRangeEquivalent(); }
        if (EsmUtils.isGetRangeSupported(source)) {
            Object rangeEquivalent = getDefaultTOPSMRangeEquivalent(source, ctx);
            if (rangeEquivalent instanceof NavigationProperty) {
                target.setRange((NavigationProperty) rangeEquivalent);
            } else if (rangeEquivalent instanceof StaticNavigation) {
                target.setRange((StaticNavigation) rangeEquivalent);
            }
        }

        // Set default value if default expression is supported
        // ETL equivalent: if (s.isDefaultExpressionSupported()) { t.defaultValue = s.getPSMDefaultEquivalent(); }
        if (isDefaultExpressionSupported(source)) {
            Object defaultEquivalent = getDefaultTOPSMDefaultEquivalent(source, ctx);
            if (defaultEquivalent instanceof NavigationProperty) {
                target.setDefaultValue((NavigationProperty) defaultEquivalent);
            } else if (defaultEquivalent instanceof StaticNavigation) {
                target.setDefaultValue((StaticNavigation) defaultEquivalent);
            }
        }
    }

    // ==================== Default TO Relation Guard Methods ====================

    /**
     * Guard for STORED containment OneWayRelationMember on EntityType.
     */
    public boolean isStoredContainmentEntityRelation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Boolean generateDefaultTOs = ctx.getAttribute("generateDefaultTransferObjectTypes");
        if (generateDefaultTOs != null && !generateDefaultTOs) {
            return false;
        }
        if (!(eObject instanceof OneWayRelationMember) || eObject instanceof TwoWayRelationMember) {
            return false;
        }
        OneWayRelationMember rm = (OneWayRelationMember) eObject;
        EObject container = rm.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType)) {
            return false;
        }
        return rm.getMemberType() == MemberType.STORED && rm.isComposition();
    }

    /**
     * Guard for STORED non-containment OneWayRelationMember on EntityType.
     */
    public boolean isStoredNonContainmentEntityRelation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Boolean generateDefaultTOs = ctx.getAttribute("generateDefaultTransferObjectTypes");
        if (generateDefaultTOs != null && !generateDefaultTOs) {
            return false;
        }
        if (!(eObject instanceof OneWayRelationMember) || eObject instanceof TwoWayRelationMember) {
            return false;
        }
        OneWayRelationMember rm = (OneWayRelationMember) eObject;
        EObject container = rm.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType)) {
            return false;
        }
        return rm.getMemberType() == MemberType.STORED && !rm.isComposition();
    }

    /**
     * Guard for DERIVED OneWayRelationMember on EntityType.
     */
    public boolean isDerivedEntityRelation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Boolean generateDefaultTOs = ctx.getAttribute("generateDefaultTransferObjectTypes");
        if (generateDefaultTOs != null && !generateDefaultTOs) {
            return false;
        }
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

    /**
     * Guard for TwoWayRelationMember on EntityType.
     */
    public boolean isTwoWayEntityRelation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Boolean generateDefaultTOs = ctx.getAttribute("generateDefaultTransferObjectTypes");
        if (generateDefaultTOs != null && !generateDefaultTOs) {
            return false;
        }
        if (!(eObject instanceof TwoWayRelationMember)) {
            return false;
        }
        TwoWayRelationMember rm = (TwoWayRelationMember) eObject;
        EObject container = rm.eContainer();
        return container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType;
    }

    // ==================== GetRange Input Type Rules ====================

    /**
     * Create GetRange input type for RelationFeature.
     * ETL equivalent: CreateGetRangeInputType
     */
    @TransformRule(
        name = "CreateGetRangeInputType",
        description = "Create GetRange input type for RelationFeature"
    )
    @Lazy
    @Greedy
    @Transform(type = RelationFeature.class)
    public TransformFunction<RelationFeature, UnmappedTransferObjectType> createGetRangeInputType() {
        return (source, ctx) -> {
            UnmappedTransferObjectType target = ctx.create(UnmappedTransferObjectType.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/GetRangeInputType
            TransformationHelper.setElementId(target, source, SUFFIX_GET_RANGE_INPUT_TYPE, ctx);

            hu.blackbelt.judo.meta.esm.structure.TransferObjectType container =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.eContainer();
            target.setName("_GetRangeInput" + capitalize(container.getName()) + capitalize(source.getName()));

            // Create owner relation
            TransferObjectRelation owner = ctx.create(TransferObjectRelation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/GetRangeInputType/Owner
            TransformationHelper.setElementId(owner, source, SUFFIX_GET_RANGE_INPUT_TYPE + "/Owner", ctx);
            owner.setName("owner");
            owner.setTarget(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx));
            owner.setEmbedded(true);
            Cardinality ownerCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/GetRangeInputType/Owner/Cardinality
            TransformationHelper.setElementId(ownerCard, source, SUFFIX_GET_RANGE_INPUT_TYPE + "/Owner/Cardinality", ctx);
            ownerCard.setLower(0);
            ownerCard.setUpper(1);
            owner.setCardinality(ownerCard);
            target.getRelations().add(owner);

            // Create queryCustomizer relation if target is mapped
            if (source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                if (targetTO.getMapping() != null) {
                    TransferObjectRelation queryCustomizer = ctx.create(TransferObjectRelation.class);
                    // Set ETL-compatible XMI ID: (esm/<source-id>)/GetRangeInputType/QueryCustomizer
                    TransformationHelper.setElementId(queryCustomizer, source, SUFFIX_GET_RANGE_INPUT_TYPE + "/QueryCustomizer", ctx);
                    queryCustomizer.setName("queryCustomizer");
                    UnmappedTransferObjectType qcType = ctx.executeParentRule(CREATE_QUERY_CUSTOMIZER_TYPE, targetTO);
                    queryCustomizer.setTarget(qcType);
                    queryCustomizer.setEmbedded(true);
                    Cardinality qcCard = ctx.create(Cardinality.class);
                    // Set ETL-compatible XMI ID: (esm/<source-id>)/GetRangeInputType/QueryCustomizer/Cardinality
                    TransformationHelper.setElementId(qcCard, source, SUFFIX_GET_RANGE_INPUT_TYPE + "/QueryCustomizer/Cardinality", ctx);
                    qcCard.setLower(0);
                    qcCard.setUpper(1);
                    queryCustomizer.setCardinality(qcCard);
                    target.getRelations().add(queryCustomizer);
                }
            }

            // Add to extension namespace
            // ETL: s.eContainer.eContainer.getPSMExtensionNamespaceEquivalent().elements.add(t)
            // For RelationFeature in TransferObjectType: s.eContainer.eContainer = Package
            // Get the extension namespace FOR the containing package (not the parent's extension)
            EObject containerPkg = container.eContainer();
            hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg = null;
            if (containerPkg instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
                extensionPkg = EsmPackageExtensions.getPSMExtensionNamespaceEquivalent(
                        (hu.blackbelt.judo.meta.esm.namespace.Package) containerPkg, ctx);
            } else if (containerPkg instanceof Model) {
                extensionPkg = EsmModelExtensions.getPSMExtensionNamespaceEquivalent(
                        (Model) containerPkg, ctx);
            }
            if (extensionPkg != null) {
                TransformationHelper.addToPackage(extensionPkg, target);
            }


            LOG.debug("Created GetRangeInputType: {}", target.getName());
            return target;
        };
    }

    /**
     * Lazy rule to create GetRange input type for input parameters.
     * ETL equivalent: CreateGetRangeInputTypeForInputParameter
     */
    @TransformRule(
        name = "CreateGetRangeInputTypeForInputParameter",
        description = "Create GetRange input type for input Parameter"
    )
    @Lazy
    @Greedy
    @Transform(type = hu.blackbelt.judo.meta.esm.operation.Parameter.class)
    public TransformFunction<hu.blackbelt.judo.meta.esm.operation.Parameter, UnmappedTransferObjectType> createGetRangeInputTypeForInputParameter() {
        return (source, ctx) -> {
            UnmappedTransferObjectType target = ctx.create(UnmappedTransferObjectType.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/GetRangeInputTypeForInputParameter
            TransformationHelper.setElementId(target, source, SUFFIX_GET_RANGE_INPUT_TYPE_FOR_INPUT_PARAMETER, ctx);

            // Get parent hierarchy: Parameter -> Operation -> TransferObjectType
            Operation esmOperation = (Operation) source.eContainer();
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType parentTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) esmOperation.eContainer();

            // Set name: "_GetRangeInput" + parentTO.name + operation.name
            target.setName("_GetRangeInput" + capitalize(parentTO.getName()) + capitalize(esmOperation.getName()));

            // Create owner relation
            TransferObjectRelation owner = ctx.create(TransferObjectRelation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/GetRangeInputTypeForInputParameter/Owner
            TransformationHelper.setElementId(owner, source, SUFFIX_GET_RANGE_INPUT_TYPE_FOR_INPUT_PARAMETER + "/Owner", ctx);
            owner.setName("owner");
            owner.setTarget(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(parentTO, ctx));
            owner.setEmbedded(true);
            Cardinality ownerCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/GetRangeInputTypeForInputParameter/Owner/Cardinality
            TransformationHelper.setElementId(ownerCard, source, SUFFIX_GET_RANGE_INPUT_TYPE_FOR_INPUT_PARAMETER + "/Owner/Cardinality", ctx);
            ownerCard.setLower(0);
            ownerCard.setUpper(1);
            owner.setCardinality(ownerCard);
            target.getRelations().add(owner);

            // Create queryCustomizer relation if target is mapped
            if (source.getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType targetTO =
                        (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.getTarget();
                if (targetTO.getMapping() != null) {
                    TransferObjectRelation queryCustomizer = ctx.create(TransferObjectRelation.class);
                    // Set ETL-compatible XMI ID: (esm/<source-id>)/GetRangeInputTypeForInputParameter/QueryCustomizer
                    TransformationHelper.setElementId(queryCustomizer, source, SUFFIX_GET_RANGE_INPUT_TYPE_FOR_INPUT_PARAMETER + "/QueryCustomizer", ctx);
                    queryCustomizer.setName("queryCustomizer");
                    UnmappedTransferObjectType qcType = ctx.executeParentRule(CREATE_QUERY_CUSTOMIZER_TYPE, targetTO);
                    queryCustomizer.setTarget(qcType);
                    queryCustomizer.setEmbedded(true);
                    Cardinality qcCard = ctx.create(Cardinality.class);
                    // Set ETL-compatible XMI ID: (esm/<source-id>)/GetRangeInputTypeForInputParameter/QueryCustomizer/Cardinality
                    TransformationHelper.setElementId(qcCard, source, SUFFIX_GET_RANGE_INPUT_TYPE_FOR_INPUT_PARAMETER + "/QueryCustomizer/Cardinality", ctx);
                    qcCard.setLower(0);
                    qcCard.setUpper(1);
                    queryCustomizer.setCardinality(qcCard);
                    target.getRelations().add(queryCustomizer);
                }
            }

            // Add to extension namespace of the parent package
            // ETL: s.eContainer.eContainer.eContainer.getPSMExtensionNamespaceEquivalent().elements.add(t)
            EObject containerPkg = parentTO.eContainer();
            hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg = null;
            if (containerPkg instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
                extensionPkg = EsmPackageExtensions.getPSMExtensionNamespaceEquivalent(
                        (hu.blackbelt.judo.meta.esm.namespace.Package) containerPkg, ctx);
            } else if (containerPkg instanceof Model) {
                extensionPkg = EsmModelExtensions.getPSMExtensionNamespaceEquivalent(
                        (Model) containerPkg, ctx);
            }
            if (extensionPkg != null) {
                TransformationHelper.addToPackage(extensionPkg, target);
            }


            LOG.debug("Created GetRangeInputTypeForInputParameter: {}", target.getName());
            return target;
        };
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ==================== DataProperty/StaticData for TransferAttribute Default Value ====================

    /**
     * Lazy rule to create DataProperty for TransferAttribute default value on mapped TO.
     * ETL equivalent: CreateDataPropertyForTransferAttributeDefaultValue
     */
    @TransformRule(
        name = "CreateDataPropertyForTransferAttributeDefaultValue",
        description = "Create DataProperty for TransferAttribute default value on mapped TO"
    )
    @Lazy
    @Transform(type = DataMember.class)
    @Guard(method = "isDataMemberDefaultOnMappedTO")
    public TransformFunction<DataMember, DataProperty> createDataPropertyForTransferAttributeDefaultValue() {
        return (source, ctx) -> {
            DataProperty target = ctx.create(DataProperty.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/DataPropertyForTransferAttributeDefaultValue
            TransformationHelper.setElementId(target, source, SUFFIX_DATA_PROPERTY_FOR_DEFAULT_VALUE, ctx);

            // Set name in the pattern: "_" + name + "_default_" + fqName
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType parentTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.eContainer();
            target.setName("_" + source.getName() + "_default_" + getNamespaceElementFQName(parentTO).replace("::", "_"));
            target.setRequired(false);

            if (source.getDataType() != null) {
                target.setDataType(EsmTypeExtensions.getPSMEquivalent(source.getDataType(), ctx));
            }

            // Set getter expression from source's defaultExpression - ETL uses GetterExpressionForTransferAttributeDefaultValue
            if (source.getDefaultExpression() != null && !source.getDefaultExpression().trim().isEmpty()) {
                hu.blackbelt.judo.meta.psm.derived.DataExpressionType expr =
                        ctx.create(hu.blackbelt.judo.meta.psm.derived.DataExpressionType.class);
                TransformationHelper.setElementId(expr, source, "GetterExpressionForTransferAttributeDefaultValue", ctx);
                expr.setExpression(source.getDefaultExpression());
                target.setGetterExpression(expr);
            }

            // Add to mapped entity's dataProperties
            if (parentTO.getMapping() != null && parentTO.getMapping().getTarget() != null) {
                hu.blackbelt.judo.meta.esm.structure.Class mappedClass = parentTO.getMapping().getTarget();
                if (mappedClass instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                            EsmEntityTypeExtensions.getPSMEquivalent(
                                    (hu.blackbelt.judo.meta.esm.structure.EntityType) mappedClass, ctx);
                    if (psmEntity != null) {
                        psmEntity.getDataProperties().add(target);
                    }
                }
            }


            LOG.debug("Created DataProperty for TransferAttribute default value: {}", target.getName());
            return target;
        };
    }

    /**
     * Lazy rule to create StaticData for TransferAttribute default value on unmapped TO.
     * ETL equivalent: CreateStaticDataForTransferAttributeDefaultValue
     */
    @TransformRule(
        name = "CreateStaticDataForTransferAttributeDefaultValue",
        description = "Create StaticData for TransferAttribute default value on unmapped TO"
    )
    @Lazy
    @Transform(type = DataMember.class)
    @Guard(method = "isDataMemberDefaultOnUnmappedTO")
    public TransformFunction<DataMember, hu.blackbelt.judo.meta.psm.derived.StaticData> createStaticDataForTransferAttributeDefaultValue() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.derived.StaticData target = ctx.create(hu.blackbelt.judo.meta.psm.derived.StaticData.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/StaticDataForTransferAttributeDefaultValue
            TransformationHelper.setElementId(target, source, SUFFIX_STATIC_DATA_FOR_DEFAULT_VALUE, ctx);

            // Set name in the pattern: "_" + name + "_default_" + containerName
            hu.blackbelt.judo.meta.esm.structure.TransferObjectType parentTO =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) source.eContainer();
            target.setName("_" + source.getName() + "_default_" + parentTO.getName());
            target.setRequired(false);

            if (source.getDataType() != null) {
                target.setDataType(EsmTypeExtensions.getPSMEquivalent(source.getDataType(), ctx));
            }

            // Set getter expression from source's defaultExpression - ETL uses GetterExpressionForTransferAttributeDefaultValue
            if (source.getDefaultExpression() != null && !source.getDefaultExpression().trim().isEmpty()) {
                hu.blackbelt.judo.meta.psm.derived.DataExpressionType expr =
                        ctx.create(hu.blackbelt.judo.meta.psm.derived.DataExpressionType.class);
                TransformationHelper.setElementId(expr, source, "GetterExpressionForTransferAttributeDefaultValue", ctx);
                expr.setExpression(source.getDefaultExpression());
                target.setGetterExpression(expr);
            }

            // Add to parent namespace (grandparent of the DataMember)
            hu.blackbelt.judo.meta.psm.namespace.Namespace parentNamespace =
                    EsmNamespaceElementExtensions.getParentPSMNamespace(parentTO, ctx);
            TransformationHelper.addToNamespace(parentNamespace, target);


            LOG.debug("Created StaticData for TransferAttribute default value: {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for DataMember default value on mapped TO.
     * ETL equivalent: s.isDefaultExpressionSupported() and s.eContainer().isMapped()
     * Note: EntityType extends TransferObjectType and also has isMapped() = true,
     * so we do NOT exclude EntityType containers here - ETL doesn't either.
     */
    public boolean isDataMemberDefaultOnMappedTO(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataMember)) {
            return false;
        }
        DataMember dm = (DataMember) eObject;
        EObject container = dm.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
        return tot.getMapping() != null && isDataMemberDefaultExpressionSupported(dm);
    }

    /**
     * Guard for DataMember default value on unmapped TO.
     * ETL equivalent: s.isDefaultExpressionSupported() and not s.eContainer().isMapped()
     */
    public boolean isDataMemberDefaultOnUnmappedTO(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataMember)) {
            return false;
        }
        DataMember dm = (DataMember) eObject;
        EObject container = dm.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)
                || container instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
        return tot.getMapping() == null && isDataMemberDefaultExpressionSupported(dm);
    }

    /**
     * Check if a DataMember supports default expression.
     * ETL equivalent: isNotDerived() and self.defaultExpression.isDefined() and self.defaultExpression.trim().length() > 0
     */
    private boolean isDataMemberDefaultExpressionSupported(DataMember dm) {
        // isNotDerived: memberType != DERIVED and not (memberType == MAPPED and binding.memberType == DERIVED)
        if (!isDataMemberNotDerived(dm)) {
            return false;
        }
        // defaultExpression must be defined and non-empty
        return dm.getDefaultExpression() != null && !dm.getDefaultExpression().trim().isEmpty();
    }

    /**
     * Check if a DataMember is not derived.
     * ETL: self.memberType <> ESM!MemberType#DERIVED and not (self.memberType == ESM!MemberType#MAPPED and self.binding.memberType == ESM!MemberType#DERIVED)
     */
    private boolean isDataMemberNotDerived(DataMember dm) {
        if (dm.getMemberType() == MemberType.DERIVED) {
            return false;
        }
        if (dm.getMemberType() == MemberType.MAPPED) {
            // Check if binding is derived - binding is also a DataMember
            if (dm.getBinding() != null && dm.getBinding() instanceof DataMember) {
                DataMember boundMember = (DataMember) dm.getBinding();
                if (boundMember.getMemberType() == MemberType.DERIVED) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Get the PSM equivalent for DataMember default value (DataProperty or StaticData).
     * ETL equivalent: getPSMDefaultEquivalent()
     */
    private Object getDataMemberPSMDefaultEquivalent(DataMember dm, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!isDataMemberDefaultExpressionSupported(dm)) {
            return null;
        }
        EObject container = dm.eContainer();
        if (!(container instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType)) {
            return null;
        }
        hu.blackbelt.judo.meta.esm.structure.TransferObjectType tot =
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) container;
        if (tot.getMapping() != null) {
            return ctx.executeParentRule("CreateDataPropertyForTransferAttributeDefaultValue", dm);
        } else {
            return ctx.executeParentRule("CreateStaticDataForTransferAttributeDefaultValue", dm);
        }
    }

    /**
     * Get the PSM TransferOperation equivalent for an ESM Operation.
     * Equivalent to EPL operation ESM!Operation getPSMTransferOperationEquivalent().
     * Returns EObject since both BoundTransferOperation and UnboundOperation extend it.
     */
    private EObject getPSMTransferOperationEquivalent(Operation source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        OperationType opType = source.getOperationType();
        boolean isOnEntityType = source.eContainer() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType;

        if (opType != OperationType.STATIC && isOnEntityType) {
            return ctx.executeParentRule("CreateBoundTransferOperationInDefaultTransferObjectType", source);
        } else if (opType == OperationType.INSTANCE && !isOnEntityType) {
            return ctx.executeParentRule("CreateInstanceTransferOperation", source);
        } else if (opType == OperationType.MAPPED) {
            return ctx.executeParentRule("CreateBoundTransferOperation", source);
        } else if (opType == OperationType.STATIC && isOnEntityType) {
            return ctx.executeParentRule("CreateUnboundTransferOperationInDefaultTransferObjectType", source);
        } else if (opType == OperationType.STATIC && !isOnEntityType) {
            return ctx.executeParentRule("CreateInPlaceUnboundOperation", source);
        }
        return null;
    }
}
