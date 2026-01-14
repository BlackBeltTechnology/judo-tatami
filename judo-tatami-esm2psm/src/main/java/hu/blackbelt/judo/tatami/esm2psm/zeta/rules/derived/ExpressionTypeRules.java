package hu.blackbelt.judo.tatami.esm2psm.zeta.rules.derived;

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
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.operation.Parameter;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.InvariantConstraint;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.StaticData;
import hu.blackbelt.judo.meta.esm.structure.StaticNavigation;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.psm.derived.DataExpressionType;
import hu.blackbelt.judo.meta.psm.derived.LogicalExpressionType;
import hu.blackbelt.judo.meta.psm.derived.ReferenceExpressionType;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmNamespaceElementExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmTransferObjectTypeExtensions;
import hu.blackbelt.judo.zeta.annotation.*;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Zeta transformation rules for expression type elements (DataExpressionType, ReferenceExpressionType, LogicalExpressionType).
 *
 * <p>These rules are @Lazy and invoked by other rules via ctx.equivalent() or ctx.executeParentRule().
 * They create the expression types that are referenced by DataProperty, NavigationProperty,
 * TransferAttribute, TransferObjectRelation, StaticData, StaticNavigation, etc.</p>
 *
 * <p>ETL Source: transformations/psm/modules/derived/expressionType.etl</p>
 */
@TransformationContext(
    source = hu.blackbelt.judo.meta.esm.structure.DataMember.class,
    target = hu.blackbelt.judo.meta.psm.derived.DataExpressionType.class
)
public class ExpressionTypeRules {

    private static final Logger LOG = LoggerFactory.getLogger(ExpressionTypeRules.class);

    // Rule names
    public static final String CREATE_LOGICAL_EXPRESSION_TYPE_FOR_INVARIANT_CONSTRAINT = "CreateLogicalExpressionTypeForInvariantConstraint";
    public static final String CREATE_GETTER_EXPRESSION_FOR_DATA_PROPERTY = "CreateGetterExpressionForDataProperty";
    public static final String CREATE_GETTER_EXPRESSION_FOR_STATIC_DATA = "CreateGetterExpressionForStaticData";
    public static final String CREATE_GETTER_EXPRESSION_FOR_TRANSFER_ATTRIBUTE_DEFAULT_VALUE = "CreateGetterExpressionForTransferAttributeDefaultValue";
    public static final String CREATE_GETTER_EXPRESSION_FOR_NAVIGATION_PROPERTY = "CreateGetterExpressionForNavigationProperty";
    public static final String CREATE_GETTER_EXPRESSION_FOR_STATIC_NAVIGATION = "CreateGetterExpressionForStaticNavigation";
    public static final String CREATE_GETTER_EXPRESSION_FOR_TO_RELATION_DEFAULT = "CreateGetterExpressionForTransferObjectRelationDefault";
    public static final String CREATE_GETTER_EXPRESSION_FOR_TO_RELATION_DERIVED_RANGE = "CreateGetterExpressionForTransferObjectRelationDerivedRange";
    public static final String CREATE_GETTER_EXPRESSION_FOR_TO_RELATION_ANY_RANGE = "CreateGetterExpressionForTransferObjectRelationAnyRange";
    public static final String CREATE_GETTER_EXPRESSION_FOR_INPUT_PARAM_DERIVED_RANGE = "CreateGetterExpressionForInputParameterDerivedRange";
    public static final String CREATE_GETTER_EXPRESSION_FOR_INPUT_PARAM_ANY_RANGE = "CreateGetterExpressionForInputParameterAnyRange";
    public static final String CREATE_GETTER_EXPRESSION_FOR_TO_RELATION_BINDING = "CreateGetterExpressionForTransferObjectRelationBinding";
    public static final String CREATE_GETTER_EXPRESSION_FOR_ACCESS_TO_RELATION_WITH_BINDING = "CreateGetterExpressionForAccessTransferObjectRelationWithBinding";
    public static final String CREATE_GETTER_EXPRESSION_FOR_EXPOSED_GRAPH_SELECTOR = "CreateGetterExpressionForExposedGraphSelector";
    public static final String CREATE_GETTER_EXPRESSION_FOR_STATIC_DATA_AS_TRANSFER_ATTRIBUTE_BINDING = "CreateGetterExpressionForStaticDataAsTransferAttributeBinding";
    public static final String CREATE_FILTER_EXPRESSION_FOR_MAPPED_ACTOR_TYPE = "CreateFilterExpressionForMappedActorType";

    // ID suffixes
    public static final String SUFFIX_LOGICAL_EXPRESSION_FOR_INVARIANT = "LogicalExpressionTypeForInvariantConstraint";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_DATA_PROPERTY = "GetterExpressionForDataProperty";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_STATIC_DATA = "GetterExpressionForStaticData";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_TRANSFER_ATTRIBUTE_DEFAULT = "GetterExpressionForTransferAttributeDefaultValue";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_NAVIGATION_PROPERTY = "GetterExpressionForNavigationProperty";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_STATIC_NAVIGATION = "GetterExpressionForStaticNavigation";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_TO_RELATION_DEFAULT = "GetterExpressionForTransferObjectRelationDefault";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_TO_RELATION_DERIVED_RANGE = "GetterExpressionForTransferObjectRelationDerivedRange";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_TO_RELATION_ANY_RANGE = "GetterExpressionForTransferObjectRelationAnyRange";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_INPUT_PARAM_DERIVED_RANGE = "GetterExpressionForInputParameterDerivedRange";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_INPUT_PARAM_ANY_RANGE = "GetterExpressionForInputParameterAnyRange";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_TO_RELATION_BINDING = "GetterExpressionForTransferObjectRelationBinding";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_ACCESS_BINDING = "GetterExpressionForAccessTransferObjectRelationWithBinding";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_EXPOSED_GRAPH = "GetterExpressionForExposedGraphSelector";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_STATIC_DATA_BINDING = "GetterExpressionForStaticDataAsTransferAttributeBinding";
    public static final String SUFFIX_FILTER_EXPRESSION_FOR_MAPPED_ACTOR = "FilterExpressionForMappedActorType";

    public ExpressionTypeRules() {
        // Required by Zeta framework
    }

    // ==================== Helper Methods ====================

    /**
     * Create a DataExpressionType with the given expression and optional parameterType.
     * Sets ETL-compatible XMI ID using the idSuffix parameter.
     */
    private DataExpressionType createDataExpression(
            EObject source, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx, String expression,
            TransferObjectType inputType, String idSuffix) {
        DataExpressionType target = ctx.createTarget(DataExpressionType.class);
        // Set ETL-compatible XMI ID
        TransformationHelper.setElementId(target, source, idSuffix, ctx);
        target.setExpression(expression);

        if (inputType != null) {
            target.setParameterType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(inputType, ctx));
        }

        LOG.debug("Created DataExpressionType: {}", idSuffix);
        return target;
    }

    /**
     * Create a ReferenceExpressionType with the given expression and optional parameterType.
     * Sets ETL-compatible XMI ID using the idSuffix parameter.
     */
    private ReferenceExpressionType createReferenceExpression(
            EObject source, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx, String expression,
            TransferObjectType inputType, String idSuffix) {
        ReferenceExpressionType target = ctx.createTarget(ReferenceExpressionType.class);
        // Set ETL-compatible XMI ID
        TransformationHelper.setElementId(target, source, idSuffix, ctx);
        target.setExpression(expression);

        if (inputType != null) {
            target.setParameterType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(inputType, ctx));
        }

        LOG.debug("Created ReferenceExpressionType: {}", idSuffix);
        return target;
    }

    /**
     * Create a LogicalExpressionType with the given expression.
     * Sets ETL-compatible XMI ID using the idSuffix parameter.
     */
    private LogicalExpressionType createLogicalExpression(
            EObject source, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx, String expression, String idSuffix) {
        LogicalExpressionType target = ctx.createTarget(LogicalExpressionType.class);
        // Set ETL-compatible XMI ID
        TransformationHelper.setElementId(target, source, idSuffix, ctx);
        target.setExpression(expression);

        LOG.debug("Created LogicalExpressionType: {}", idSuffix);
        return target;
    }

    // ==================== Logical Expression Type Rules ====================

    /**
     * Create LogicalExpressionType for InvariantConstraint.
     * ETL equivalent: CreateLogicalExpressionTypeForInvariantConstraint
     */
    @TransformRule(
        name = CREATE_LOGICAL_EXPRESSION_TYPE_FOR_INVARIANT_CONSTRAINT,
        description = "Create LogicalExpressionType for InvariantConstraint"
    )
    @Lazy
    @Transform(type = InvariantConstraint.class)
    public TransformFunction<InvariantConstraint, LogicalExpressionType> createLogicalExpressionTypeForInvariantConstraint() {
        return (source, ctx) -> createLogicalExpression(
                source, ctx, source.getExpression(), SUFFIX_LOGICAL_EXPRESSION_FOR_INVARIANT);
    }

    // ==================== Data Expression Type Rules ====================

    /**
     * Create DataExpressionType for DataProperty getter expression.
     * ETL equivalent: CreateGetterExpressionForDataProperty
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_DATA_PROPERTY,
        description = "Create getter expression for DataProperty"
    )
    @Lazy
    @Transform(type = DataMember.class)
    @Guard(method = "hasGetterExpression")
    public TransformFunction<DataMember, DataExpressionType> createGetterExpressionForDataProperty() {
        return (source, ctx) -> createDataExpression(
                source, ctx, source.getGetterExpression(), source.getInput(),
                SUFFIX_GETTER_EXPRESSION_FOR_DATA_PROPERTY);
    }

    /**
     * Guard: DataMember has non-empty getter expression.
     */
    public boolean hasGetterExpression(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataMember)) {
            return false;
        }
        DataMember dm = (DataMember) eObject;
        String expr = dm.getGetterExpression();
        return expr != null && !expr.trim().isEmpty();
    }

    /**
     * Create DataExpressionType for StaticData getter expression.
     * ETL equivalent: CreateGetterExpressionForStaticData
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_STATIC_DATA,
        description = "Create getter expression for StaticData"
    )
    @Lazy
    @Transform(type = StaticData.class)
    @Guard(method = "staticDataHasGetterExpression")
    public TransformFunction<StaticData, DataExpressionType> createGetterExpressionForStaticData() {
        return (source, ctx) -> createDataExpression(
                source, ctx, source.getGetterExpression(), source.getInput(),
                SUFFIX_GETTER_EXPRESSION_FOR_STATIC_DATA);
    }

    /**
     * Guard: StaticData has non-empty getter expression.
     */
    public boolean staticDataHasGetterExpression(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof StaticData)) {
            return false;
        }
        StaticData sd = (StaticData) eObject;
        String expr = sd.getGetterExpression();
        return expr != null && !expr.trim().isEmpty();
    }

    /**
     * Create DataExpressionType for TransferAttribute default value expression.
     * ETL equivalent: CreateGetterExpressionForTransferAttributeDefaultValue
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_TRANSFER_ATTRIBUTE_DEFAULT_VALUE,
        description = "Create getter expression for TransferAttribute default value"
    )
    @Lazy
    @Transform(type = DataMember.class)
    public TransformFunction<DataMember, DataExpressionType> createGetterExpressionForTransferAttributeDefaultValue() {
        return (source, ctx) -> createDataExpression(
                source, ctx, source.getDefaultExpression(), null,
                SUFFIX_GETTER_EXPRESSION_FOR_TRANSFER_ATTRIBUTE_DEFAULT);
    }

    /**
     * Create DataExpressionType for StaticData as TransferAttribute binding.
     * ETL equivalent: CreateGetterExpressionForStaticDataAsTransferAttributeBinding
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_STATIC_DATA_AS_TRANSFER_ATTRIBUTE_BINDING,
        description = "Create getter expression for StaticData as TransferAttribute binding"
    )
    @Lazy
    @Transform(type = DataMember.class)
    public TransformFunction<DataMember, DataExpressionType> createGetterExpressionForStaticDataAsTransferAttributeBinding() {
        return (source, ctx) -> createDataExpression(
                source, ctx, source.getGetterExpression(), source.getInput(),
                SUFFIX_GETTER_EXPRESSION_FOR_STATIC_DATA_BINDING);
    }

    // ==================== Reference Expression Type Rules ====================

    /**
     * Create ReferenceExpressionType for NavigationProperty getter expression.
     * ETL equivalent: CreateGetterExpressionForNavigationProperty
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_NAVIGATION_PROPERTY,
        description = "Create getter expression for NavigationProperty"
    )
    @Lazy
    @Transform(type = OneWayRelationMember.class)
    public TransformFunction<OneWayRelationMember, ReferenceExpressionType> createGetterExpressionForNavigationProperty() {
        return (source, ctx) -> createReferenceExpression(
                source, ctx, source.getGetterExpression(), source.getInput(),
                SUFFIX_GETTER_EXPRESSION_FOR_NAVIGATION_PROPERTY);
    }

    /**
     * Create ReferenceExpressionType for StaticNavigation getter expression.
     * ETL equivalent: CreateGetterExpressionForStaticNavigation
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_STATIC_NAVIGATION,
        description = "Create getter expression for StaticNavigation"
    )
    @Lazy
    @Transform(type = StaticNavigation.class)
    public TransformFunction<StaticNavigation, ReferenceExpressionType> createGetterExpressionForStaticNavigation() {
        return (source, ctx) -> createReferenceExpression(
                source, ctx, source.getGetterExpression(), source.getInput(),
                SUFFIX_GETTER_EXPRESSION_FOR_STATIC_NAVIGATION);
    }

    /**
     * Create ReferenceExpressionType for TransferObjectRelation default expression.
     * ETL equivalent: CreateGetterExpressionForTransferObjectRelationDefault
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_TO_RELATION_DEFAULT,
        description = "Create getter expression for TransferObjectRelation default"
    )
    @Lazy
    @Greedy
    @Transform(type = RelationFeature.class)
    public TransformFunction<RelationFeature, ReferenceExpressionType> createGetterExpressionForTransferObjectRelationDefault() {
        return (source, ctx) -> createReferenceExpression(
                source, ctx, source.getDefaultExpression(), null,
                SUFFIX_GETTER_EXPRESSION_FOR_TO_RELATION_DEFAULT);
    }

    /**
     * Create ReferenceExpressionType for TransferObjectRelation derived range expression.
     * ETL equivalent: CreateGetterExpressionForTransferObjectRelationDerivedRange
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_TO_RELATION_DERIVED_RANGE,
        description = "Create getter expression for TransferObjectRelation derived range"
    )
    @Lazy
    @Greedy
    @Transform(type = RelationFeature.class)
    public TransformFunction<RelationFeature, ReferenceExpressionType> createGetterExpressionForTransferObjectRelationDerivedRange() {
        return (source, ctx) -> createReferenceExpression(
                source, ctx, source.getRangeExpression(), null,
                SUFFIX_GETTER_EXPRESSION_FOR_TO_RELATION_DERIVED_RANGE);
    }

    /**
     * Create ReferenceExpressionType for TransferObjectRelation any range expression.
     * Uses the fully qualified name of the target entity type.
     * ETL equivalent: CreateGetterExpressionForTransferObjectRelationAnyRange
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_TO_RELATION_ANY_RANGE,
        description = "Create getter expression for TransferObjectRelation any range"
    )
    @Lazy
    @Greedy
    @Transform(type = RelationFeature.class)
    public TransformFunction<RelationFeature, ReferenceExpressionType> createGetterExpressionForTransferObjectRelationAnyRange() {
        return (source, ctx) -> {
            // Get the FQN of the target entity: s.target.mapping.target.getNamespaceElementFQName()
            // The target is a TransferObjectType (or subclass) which has a mapping property
            String expression = "";
            if (source.getTarget() != null && source.getTarget() instanceof TransferObjectType) {
                TransferObjectType targetTO = (TransferObjectType) source.getTarget();
                if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null) {
                    expression = EsmNamespaceElementExtensions.getNamespaceElementFQName(
                            targetTO.getMapping().getTarget());
                }
            }
            return createReferenceExpression(source, ctx, expression, null,
                    SUFFIX_GETTER_EXPRESSION_FOR_TO_RELATION_ANY_RANGE);
        };
    }

    /**
     * Create ReferenceExpressionType for InputParameter derived range expression.
     * ETL equivalent: CreateGetterExpressionForInputParameterDerivedRange
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_INPUT_PARAM_DERIVED_RANGE,
        description = "Create getter expression for InputParameter derived range"
    )
    @Lazy
    @Greedy
    @Transform(type = Parameter.class)
    public TransformFunction<Parameter, ReferenceExpressionType> createGetterExpressionForInputParameterDerivedRange() {
        return (source, ctx) -> createReferenceExpression(
                source, ctx, source.getRangeExpression(), null,
                SUFFIX_GETTER_EXPRESSION_FOR_INPUT_PARAM_DERIVED_RANGE);
    }

    /**
     * Create ReferenceExpressionType for InputParameter any range expression.
     * Uses the fully qualified name of the target entity type.
     * ETL equivalent: CreateGetterExpressionForInputParameterAnyRange
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_INPUT_PARAM_ANY_RANGE,
        description = "Create getter expression for InputParameter any range"
    )
    @Lazy
    @Greedy
    @Transform(type = Parameter.class)
    public TransformFunction<Parameter, ReferenceExpressionType> createGetterExpressionForInputParameterAnyRange() {
        return (source, ctx) -> {
            // Get the FQN of the target entity: s.target.mapping.target.getNamespaceElementFQName()
            // The target is a TransferObjectType which has a mapping property
            String expression = "";
            if (source.getTarget() != null && source.getTarget() instanceof TransferObjectType) {
                TransferObjectType targetTO = (TransferObjectType) source.getTarget();
                if (targetTO.getMapping() != null && targetTO.getMapping().getTarget() != null) {
                    expression = EsmNamespaceElementExtensions.getNamespaceElementFQName(
                            targetTO.getMapping().getTarget());
                }
            }
            return createReferenceExpression(source, ctx, expression, null,
                    SUFFIX_GETTER_EXPRESSION_FOR_INPUT_PARAM_ANY_RANGE);
        };
    }

    /**
     * Create ReferenceExpressionType for TransferObjectRelation binding.
     * ETL equivalent: CreateGetterExpressionForTransferObjectRelationBinding
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_TO_RELATION_BINDING,
        description = "Create getter expression for TransferObjectRelation binding"
    )
    @Lazy
    @Transform(type = OneWayRelationMember.class)
    public TransformFunction<OneWayRelationMember, ReferenceExpressionType> createGetterExpressionForTransferObjectRelationBinding() {
        return (source, ctx) -> createReferenceExpression(
                source, ctx, source.getGetterExpression(), source.getInput(),
                SUFFIX_GETTER_EXPRESSION_FOR_TO_RELATION_BINDING);
    }

    /**
     * Create ReferenceExpressionType for Access TransferObjectRelation with binding.
     * ETL equivalent: CreateGetterExpressionForAccessTransferObjectRelationWithBinding
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_ACCESS_TO_RELATION_WITH_BINDING,
        description = "Create getter expression for Access TransferObjectRelation with binding"
    )
    @Lazy
    @Transform(type = Access.class)
    public TransformFunction<Access, ReferenceExpressionType> createGetterExpressionForAccessTransferObjectRelationWithBinding() {
        return (source, ctx) -> createReferenceExpression(
                source, ctx, source.getGetterExpression(), source.getInput(),
                SUFFIX_GETTER_EXPRESSION_FOR_ACCESS_BINDING);
    }

    /**
     * Create ReferenceExpressionType for ExposedGraph selector.
     * ETL equivalent: CreateGetterExpressionForExposedGraphSelector
     */
    @TransformRule(
        name = CREATE_GETTER_EXPRESSION_FOR_EXPOSED_GRAPH_SELECTOR,
        description = "Create getter expression for ExposedGraph selector"
    )
    @Lazy
    @Greedy
    @Transform(type = OneWayRelationMember.class)
    public TransformFunction<OneWayRelationMember, ReferenceExpressionType> createGetterExpressionForExposedGraphSelector() {
        return (source, ctx) -> createReferenceExpression(
                source, ctx, source.getGetterExpression(), source.getInput(),
                SUFFIX_GETTER_EXPRESSION_FOR_EXPOSED_GRAPH);
    }

    // ==================== Actor Type Filter Expression Rules ====================

    /**
     * Create LogicalExpressionType for MappedActorType filter expression.
     * ETL equivalent: CreateFilterExpressionForMappedActorType
     */
    @TransformRule(
        name = CREATE_FILTER_EXPRESSION_FOR_MAPPED_ACTOR_TYPE,
        description = "Create filter expression for MappedActorType"
    )
    @Lazy
    @Transform(type = ActorType.class)
    public TransformFunction<ActorType, LogicalExpressionType> createFilterExpressionForMappedActorType() {
        return (source, ctx) -> createLogicalExpression(
                source, ctx, source.getIsActiveExpression(), SUFFIX_FILTER_EXPRESSION_FOR_MAPPED_ACTOR);
    }
}
