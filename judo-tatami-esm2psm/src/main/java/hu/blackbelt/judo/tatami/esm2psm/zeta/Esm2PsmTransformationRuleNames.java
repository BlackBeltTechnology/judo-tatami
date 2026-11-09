package hu.blackbelt.judo.tatami.esm2psm.zeta;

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

/**
 * Constants for ESM to PSM transformation rule names.
 * These correspond to the rule names in the Epsilon ETL transformation.
 */
public final class Esm2PsmTransformationRuleNames {

    private Esm2PsmTransformationRuleNames() {
        // Utility class
    }

    // Namespace rules
    public static final String CREATE_NAMED_ELEMENT = "CreateNamedElement";
    public static final String CREATE_NAMESPACE_ELEMENT = "CreateNamespaceElement";
    public static final String CREATE_MODEL = "CreateModel";
    public static final String CREATE_PACKAGE = "CreatePackage";
    public static final String CREATE_GENERATED_NAVIGATION_ROOT_PACKAGE = "CreateGeneratedNavigationRootPackage";
    public static final String CREATE_GENERATED_DEFAULT_TRANSFER_OBJECT_TYPE_ROOT_PACKAGE = "CreateGeneratedDefaultTransferObjectTypeRootPackage";
    public static final String CREATE_EXTENSION_ROOT_PACKAGE = "CreateExtensionRootPackage";
    public static final String CREATE_GENERATED_DEFAULT_TRANSFER_OBJECT_TYPE_PACKAGE = "CreateGeneratedDefaultTransferObjectTypePackage";
    public static final String CREATE_EXTENSION_PACKAGE = "CreateExtensionPackage";

    // Type rules
    public static final String CREATE_XML_TYPE = "CreateXMLType";
    public static final String CREATE_CUSTOM_TYPE = "CreateCustomType";
    public static final String CREATE_PASSWORD_TYPE = "CreatePasswordType";
    public static final String CREATE_BINARY_TYPE = "CreateBinaryType";
    public static final String CREATE_STRING_TYPE = "CreateStringType";
    public static final String CREATE_NUMERIC_TYPE = "CreateNumericType";
    public static final String CREATE_BOOLEAN_TYPE = "CreateBooleanType";
    public static final String CREATE_DATE_TYPE = "CreateDateType";
    public static final String CREATE_TIMESTAMP_TYPE = "CreateTimestampType";
    public static final String CREATE_TIME_TYPE = "CreateTimeType";
    public static final String CREATE_ENUMERATION_TYPE = "CreateEnumerationType";
    public static final String CREATE_ENUMERATION_MEMBER = "CreateEnumerationMember";
    public static final String CREATE_MEASURED_TYPE = "CreateMeasuredType";

    // Data rules - Entity
    public static final String CREATE_ENTITY_TYPE = "CreateEntityType";

    // Data rules - Primitive
    public static final String CREATE_PRIMITIVE_TYPED_ELEMENT = "CreatePrimitiveTypedElement";
    public static final String CREATE_ATTRIBUTE = "CreateAttribute";

    // Data rules - Reference
    public static final String CREATE_CONTAINMENT = "CreateContainment";
    public static final String CREATE_ASSOCIATION_END = "CreateAssociationEnd";

    // Data rules - Sequence
    public static final String CREATE_SEQUENCE = "CreateSequence";

    // Service rules - Transfer Object
    public static final String CREATE_MAPPED_TRANSFER_OBJECT_TYPE = "CreateMappedTransferObjectType";
    public static final String CREATE_UNMAPPED_TRANSFER_OBJECT_TYPE = "CreateUnmappedTransferObjectType";
    public static final String CREATE_QUERY_CUSTOMIZER_TYPE = "CreateQueryCustomizerType";
    public static final String CREATE_QUERY_SEEKING_TYPE = "CreateQuerySeekingType";
    public static final String CREATE_QUERY_ORDERING_ENUMERATION = "CreateQueryOrderingEnumeration";
    public static final String CREATE_QUERY_FILTER_TYPE = "CreateQueryFilterType";

    // Service rules - Transfer Attribute
    public static final String CREATE_TRANSFER_ATTRIBUTE = "CreateTransferAttribute";

    // Service rules - Transfer Relation
    public static final String CREATE_TRANSFER_OBJECT_RELATION = "CreateTransferObjectRelation";

    // Service rules - Operation
    public static final String CREATE_BOUND_OPERATION = "CreateBoundOperation";
    public static final String CREATE_BOUND_TRANSFER_OPERATION = "CreateBoundTransferOperation";
    public static final String CREATE_INSTANCE_OPERATION = "CreateInstanceOperation";
    public static final String CREATE_INSTANCE_TRANSFER_OPERATION = "CreateInstanceTransferOperation";
    public static final String CREATE_UNBOUND_TRANSFER_OPERATION = "CreateUnboundTransferOperation";
    public static final String CREATE_PARAMETER = "CreateParameter";

    // Measure rules
    public static final String CREATE_MEASURE = "CreateMeasure";
    public static final String CREATE_UNIT = "CreateUnit";
    public static final String CREATE_DERIVED_MEASURE = "CreateDerivedMeasure";

    // Derived rules
    public static final String CREATE_PRIMITIVE_ACCESSOR = "CreatePrimitiveAccessor";
    public static final String CREATE_REFERENCE_ACCESSOR = "CreateReferenceAccessor";
    public static final String CREATE_STATIC_DATA = "CreateStaticData";
    public static final String CREATE_STATIC_NAVIGATION = "CreateStaticNavigation";

    // Actor rules
    public static final String CREATE_ACTOR_TYPE = "CreateActorType";
    public static final String CREATE_MAPPED_ACTOR_TYPE = "CreateMappedActorType";

    // Constraint rules
    public static final String CREATE_INVARIANT_CONSTRAINT = "CreateInvariantConstraint";

    // ==================== ID Suffix Constants ====================
    // Note: These constants are kept for reference but Zeta handles IDs automatically
    // through createTarget, equivalent, and equivalentDiscriminated

    // Namespace suffixes
    public static final String SUFFIX_MODEL = "Model";
    public static final String SUFFIX_PACKAGE = "Package";
    public static final String SUFFIX_GENERATED_NAVIGATIONS = "_generated_navigations";
    public static final String SUFFIX_DEFAULT_TRANSFER_OBJECT_TYPES = "_default_transferobjecttypes";
    public static final String SUFFIX_EXTENSION_PACKAGE = "ExtensionPackage";
    public static final String SUFFIX_DEFAULT_TRANSFER_OBJECT_TYPE_PACKAGE = "DefaultTransferObjectTypePackage";

    // Type suffixes
    public static final String SUFFIX_XML_TYPE = "XMLType";
    public static final String SUFFIX_CUSTOM_TYPE = "CustomType";
    public static final String SUFFIX_PASSWORD_TYPE = "PasswordType";
    public static final String SUFFIX_BINARY_TYPE = "BinaryType";
    public static final String SUFFIX_STRING_TYPE = "StringType";
    public static final String SUFFIX_NUMERIC_TYPE = "NumericType";
    public static final String SUFFIX_BOOLEAN_TYPE = "BooleanType";
    public static final String SUFFIX_DATE_TYPE = "DateType";
    public static final String SUFFIX_TIMESTAMP_TYPE = "TimestampType";
    public static final String SUFFIX_TIME_TYPE = "TimeType";
    public static final String SUFFIX_ENUMERATION_TYPE = "EnumerationType";
    public static final String SUFFIX_ENUMERATION_MEMBER = "EnumerationMember";
    public static final String SUFFIX_MEASURED_TYPE = "MeasuredType";
    public static final String SUFFIX_AUTO_BOOLEAN_TYPE = "AutoGeneratedBooleanType";
    public static final String SUFFIX_AUTO_INTEGER_TYPE = "AutoGeneratedIntegerType";
    public static final String SUFFIX_AUTO_LONG_TYPE = "AutoGeneratedLongType";
    public static final String SUFFIX_AUTO_STRING_TYPE = "AutoGeneratedStringType";
    public static final String SUFFIX_STRING_OPERATION_ENUMERATION = "StringOperationEnumeration";
    public static final String SUFFIX_NUMERIC_OPERATION_ENUMERATION = "NumericOperationEnumeration";
    public static final String SUFFIX_BOOLEAN_OPERATION_ENUMERATION = "BooleanOperationEnumeration";
    public static final String SUFFIX_ENUMERATION_OPERATION_ENUMERATION = "EnumerationOperationEnumeration";
    public static final String SUFFIX_TIME_OPERATION_ENUMERATION = "TimeOperationEnumeration";
    public static final String SUFFIX_DATE_OPERATION_ENUMERATION = "DateOperationEnumeration";
    public static final String SUFFIX_TIMESTAMP_OPERATION_ENUMERATION = "TimestampOperationEnumeration";
    public static final String SUFFIX_QUERY_FILTER_TYPE = "QueryFilterType";
    public static final String SUFFIX_UPLOAD_TOKEN_TYPE = "UploadTokenType";

    // GetUploadTokenTransferOperation suffixes
    public static final String SUFFIX_GET_UPLOAD_TOKEN_TRANSFER_OPERATION = "GetUploadTokenTransferOperation";
    public static final String SUFFIX_GET_UPLOAD_TOKEN_TRANSFER_OPERATION_BEHAVIOUR = "GetUploadTokenTransferOperation/Behaviour";
    public static final String SUFFIX_GET_UPLOAD_TOKEN_TRANSFER_OPERATION_OUTPUT = "GetUploadTokenTransferOperation/Output";
    public static final String SUFFIX_GET_UPLOAD_TOKEN_TRANSFER_OPERATION_OUTPUT_CARDINALITY = "GetUploadTokenTransferOperation/Output/Cardinality";

    // Data suffixes
    public static final String SUFFIX_ENTITY_TYPE = "EntityType";
    public static final String SUFFIX_ATTRIBUTE = "Attribute";
    public static final String SUFFIX_CONTAINMENT = "Containment";
    public static final String SUFFIX_ASSOCIATION_END = "AssociationEnd";
    public static final String SUFFIX_ASSOCIATION_END_WITHOUT_PARTNER = "AssociationEndWithoutPartner";
    public static final String SUFFIX_ASSOCIATION_END_WITH_PARTNER = "AssociationEndWithPartner";
    public static final String SUFFIX_ENTITY_SEQUENCE = "EntitySequence";
    public static final String SUFFIX_NAMESPACE_SEQUENCE = "NamespaceSequence";
    public static final String SUFFIX_DATA_PROPERTY = "DataProperty";
    public static final String SUFFIX_NAVIGATION_PROPERTY = "NavigationProperty";
    public static final String SUFFIX_STATIC_DATA = "StaticData";
    public static final String SUFFIX_STATIC_NAVIGATION = "StaticNavigation";
    public static final String SUFFIX_INVARIANT_CONSTRAINT = "InvariantConstraint";
    public static final String SUFFIX_CARDINALITY_FOR_REFERENCE_TYPED_ELEMENT = "CardinalityForReferenceTypedElement";
    public static final String SUFFIX_CARDINALITY = "Cardinality";
    public static final String SUFFIX_INSTANCE_TRANSFER_OPERATION_CARDINALITY = "InstanceTransferOperationCardinality";
    public static final String SUFFIX_CREATE_INSTANCE_TRANSFER_OPERATION_PARAMETER = "CreateInstanceTransferOperationInput";

    // Service - Transfer Object suffixes
    public static final String SUFFIX_MAPPED_TRANSFER_OBJECT_TYPE = "MappedTransferObjectType";
    public static final String SUFFIX_UNMAPPED_TRANSFER_OBJECT_TYPE = "UnmappedTransferObjectType";
    public static final String SUFFIX_QUERY_CUSTOMIZER_TYPE = "QueryCustomizerType";
    public static final String SUFFIX_QUERY_CUSTOMIZER_ATTRIBUTE = "QueryCustomizerAttribute";
    public static final String SUFFIX_QUERY_SEEKING_TYPE = "QuerySeekingType";
    public static final String SUFFIX_QUERY_ORDERING_ENUMERATION = "QueryOrderingEnumeration";
    public static final String SUFFIX_QUERY_ORDERING_ENUMERATION_MEMBER = "QueryOrderingEnumerationMember";
    public static final String SUFFIX_QUERY_ORDERING_TYPE = "QueryOrderingType";
    public static final String SUFFIX_DEFAULT_MAPPED_TRANSFER_OBJECT_TYPE = "DefaultMappedTransferObjectTypeForEntity";

    // Service - Transfer Attribute suffixes
    public static final String SUFFIX_TRANSFER_ATTRIBUTE = "TransferAttribute";
    public static final String SUFFIX_TRANSFER_ATTRIBUTE_FROM_BOUND = "TransferAttributeFromBound";
    public static final String SUFFIX_TRANSFER_ATTRIBUTE_FOR_DEFAULT_VALUE = "TransferAttributeForDefaultValue";
    public static final String SUFFIX_TRANSFER_ATTRIBUTE_STORED = "TransferAttributeStored";
    public static final String SUFFIX_TRANSFER_ATTRIBUTE_DERIVED = "TransferAttributeDerived";
    public static final String SUFFIX_TRANSFER_ATTRIBUTE_STATIC = "TransferAttributeStatic";
    public static final String SUFFIX_TRANSFER_ATTRIBUTE_FROM_ATTRIBUTE = "TransferAttributeFromAttributeForDefaultTransferObjectType";
    public static final String SUFFIX_TRANSFER_ATTRIBUTE_FROM_PROPERTY = "TransferAttributeFromPropertyForDefaultTransferObjectType";

    // Service - Transfer Relation suffixes
    public static final String SUFFIX_TRANSFER_OBJECT_RELATION_FROM_RELATION_OR_PROPERTY = "TransferObjectRelationFromRelationOrProperty";
    public static final String SUFFIX_TRANSFER_OBJECT_RELATION_FROM_STORED_ONE_WAY = "TransferObjectRelationFromBoundToStoredOneWayRelationMember";
    public static final String SUFFIX_TRANSFER_OBJECT_RELATION_FROM_DERIVED_ONE_WAY = "TransferObjectRelationFromBoundToDerivedOneWayRelationMember";
    public static final String SUFFIX_TRANSFER_OBJECT_RELATION_FROM_TWO_WAY = "TransferObjectRelationFromBoundToTwoWayRelationMember";
    public static final String SUFFIX_RANGE_TRANSFER_OBJECT_RELATION = "RangeTransferObjectRelation";
    public static final String SUFFIX_RANGE_TRANSFER_OBJECT_RELATION_FOR_INPUT = "RangeTransferObjectRelationForInput";
    public static final String SUFFIX_DEFAULT_TRANSFER_OBJECT_RELATION = "DefaultTransferObjectRelation";

    // Service - Binding suffixes
    public static final String SUFFIX_DATA_PROPERTY_FOR_TRANSFER_ATTRIBUTE_BINDING = "DataPropertyForTransferAttributeBinding";
    public static final String SUFFIX_STATIC_DATA_FOR_TRANSFER_ATTRIBUTE_BINDING = "StaticDataForTransferAttributeBinding";
    public static final String SUFFIX_NAVIGATION_PROPERTY_FOR_TRANSFER_OBJECT_RELATION_BINDING = "NavigationPropertyForTransferObjectRelationBinding";
    public static final String SUFFIX_STATIC_NAVIGATION_FOR_EXPOSED_GRAPH = "StaticNavigationForExposedGraph";

    // Service - Range navigation suffixes
    public static final String SUFFIX_NAVIGATION_PROPERTY_FOR_TRANSFER_OBJECT_RELATION_RANGE = "NavigationPropertyForTransferObjectRelationRange";
    public static final String SUFFIX_STATIC_NAVIGATION_FOR_TRANSFER_OBJECT_RELATION_RANGE = "StaticNavigationForTransferObjectRelationRange";
    public static final String SUFFIX_NAVIGATION_PROPERTY_FOR_INPUT_PARAMETER_RANGE = "NavigationPropertyForInputParameterRange";
    public static final String SUFFIX_STATIC_NAVIGATION_FOR_INPUT_PARAMETER_RANGE = "StaticNavigationForInputParameterRange";

    // Service - Default value suffixes
    public static final String SUFFIX_NAVIGATION_PROPERTY_FOR_DEFAULT_VALUE = "NavigationPropertyForTransferObjectRelationDefaultValue";
    public static final String SUFFIX_STATIC_NAVIGATION_FOR_DEFAULT_VALUE = "StaticNavigationForTransferObjectRelationDefaultValue";
    public static final String SUFFIX_DATA_PROPERTY_FOR_DEFAULT_VALUE = "DataPropertyForTransferAttributeDefaultValue";
    public static final String SUFFIX_STATIC_DATA_FOR_DEFAULT_VALUE = "StaticDataForTransferAttributeDefaultValue";

    // Service - Default TO relation suffixes
    public static final String SUFFIX_CARDINALITY_FOR_DEFAULT_TO = "CardinalityOfTransferObjectRelationForDefaultTransferObjectType";
    public static final String SUFFIX_RELATION_FOR_DEFAULT_TO_CONTAINMENT = "TransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberContainment";
    public static final String SUFFIX_RELATION_FOR_DEFAULT_TO_NOT_CONTAINMENT = "TransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberNotContainment";
    public static final String SUFFIX_RELATION_FOR_DEFAULT_TO_PROPERTY = "TransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberProperty";
    public static final String SUFFIX_RELATION_FOR_DEFAULT_TO_TWO_WAY = "TransferObjectRelationForDefaultTransferObjectTypeFromTwoWayRelationMember";

    // Service - GetRange suffixes
    public static final String SUFFIX_GET_RANGE_INPUT_TYPE = "GetRangeInputType";
    public static final String SUFFIX_GET_RANGE_INPUT_TYPE_FOR_INPUT_PARAMETER = "GetRangeInputTypeForInputParameter";

    // Measure suffixes
    public static final String SUFFIX_MEASURE = "Measure";
    public static final String SUFFIX_DERIVED_MEASURE = "DerivedMeasure";
    public static final String SUFFIX_UNIT = "Unit";
    public static final String SUFFIX_DURATION_UNIT = "DurationUnit";
    public static final String SUFFIX_MEASURE_DEFINITION_TERM = "MeasureDefinitionTerm";

    // Actor suffixes
    public static final String SUFFIX_ACTOR_TYPE = "ActorType";
    public static final String SUFFIX_ACTOR_TYPE_WITHOUT_PRINCIPAL = "ActorTypeWithoutPrincipal";
    public static final String SUFFIX_MAPPED_ACTOR_TYPE = "MappedActorType";
    public static final String SUFFIX_ACCESS_RELATION_WITHOUT_BINDING = "AccessTransferObjectRelationWithoutBinding";
    public static final String SUFFIX_ACCESS_RELATION_WITH_BINDING = "AccessTransferObjectRelationWithBinding";
    public static final String SUFFIX_NAVIGATION_PROPERTY_FOR_ACCESS_BINDING = "NavigationPropertyForAccessTransferObjectRelationWithBinding";
    public static final String SUFFIX_STATIC_NAVIGATION_FOR_ACCESS_BINDING = "StaticNavigationForAccessTransferObjectRelationWithBinding";
    public static final String SUFFIX_ACTOR_TYPE_CLAIM = "Claim";
    public static final String SUFFIX_GET_METADATA_OPERATION_FOR_ACTOR_TYPE = "GetMetadataOperationForActorType";
    public static final String SUFFIX_GET_METADATA_OPERATION_FOR_ACTOR_TYPE_BEHAVIOUR = "GetMetadataOperationForActorType/Behaviour";
    public static final String SUFFIX_GET_METADATA_OPERATION_OUTPUT_PARAMETER_FOR_ACTOR_TYPE = "GetMetadataOperationOutputParameterForActorType";
    public static final String SUFFIX_GET_METADATA_OPERATION_OUTPUT_PARAMETER_FOR_ACTOR_TYPE_CARDINALITY = "GetMetadataOperationOutputParameterForActorType/Cardinality";
    public static final String SUFFIX_GET_PRINCIPAL_OPERATION_FOR_ACTOR_TYPE = "GetPrincipalOperationForActorType";
    public static final String SUFFIX_GET_PRINCIPAL_OPERATION_FOR_ACTOR_TYPE_BEHAVIOUR = "GetPrincipalOperationForActorType/Behaviour";
    public static final String SUFFIX_GET_PRINCIPAL_OPERATION_OUTPUT_PARAMETER_FOR_ACTOR_TYPE = "GetPrincipalOperationOutputParameterForActorType";
    public static final String SUFFIX_GET_PRINCIPAL_OPERATION_OUTPUT_PARAMETER_FOR_ACTOR_TYPE_CARDINALITY = "GetPrincipalOperationOutputParameterForActorType/Cardinality";

    // Operation suffixes (ETL uses "Operation", not "TransferOperation" in some cases)
    public static final String SUFFIX_LIST_OPERATION_FOR_RELATION = "ListOperationForRelation";
    public static final String SUFFIX_LIST_OPERATION_FOR_RELATION_INPUT = "ListOperationForRelation/Input";
    public static final String SUFFIX_LIST_OPERATION_FOR_RELATION_INPUT_CARDINALITY = "ListOperationForRelation/Input/Cardinality";
    public static final String SUFFIX_LIST_OPERATION_FOR_RELATION_OUTPUT = "ListOperationForRelation/Output";
    public static final String SUFFIX_LIST_OPERATION_FOR_RELATION_OUTPUT_CARDINALITY = "ListOperationForRelation/Output/Cardinality";

    public static final String SUFFIX_REFRESH_OPERATION_FOR_TO = "RefreshOperationForTransferObjectType";
    public static final String SUFFIX_REFRESH_OPERATION_FOR_TO_INPUT = "RefreshOperationForTransferObjectType/Input";
    public static final String SUFFIX_REFRESH_OPERATION_FOR_TO_INPUT_CARDINALITY = "RefreshOperationForTransferObjectType/Input/Cardinality";
    public static final String SUFFIX_REFRESH_OPERATION_FOR_TO_OUTPUT = "RefreshOperationForTransferObjectType/Output";
    public static final String SUFFIX_REFRESH_OPERATION_FOR_TO_OUTPUT_CARDINALITY = "RefreshOperationForTransferObjectType/Output/Cardinality";

    // CreateOperation (ETL doesn't use "Transfer" in name)
    public static final String SUFFIX_CREATE_OPERATION_FOR_RELATION = "CreateOperationForRelationFeature";
    public static final String SUFFIX_CREATE_OPERATION_FOR_RELATION_INPUT = "CreateOperationForRelationFeature/Input";
    public static final String SUFFIX_CREATE_OPERATION_FOR_RELATION_INPUT_CARDINALITY = "CreateOperationForRelationFeature/Input/Cardinality";
    public static final String SUFFIX_CREATE_OPERATION_FOR_RELATION_OUTPUT = "CreateOperationForRelationFeature/Output";
    public static final String SUFFIX_CREATE_OPERATION_FOR_RELATION_OUTPUT_CARDINALITY = "CreateOperationForRelationFeature/Output/Cardinality";

    // ValidateCreateOperation (ETL doesn't use "Transfer" in name)
    public static final String SUFFIX_VALIDATE_CREATE_OPERATION_FOR_RELATION = "ValidateCreateOperationForRelationFeature";
    public static final String SUFFIX_VALIDATE_CREATE_OPERATION_FOR_RELATION_INPUT = "ValidateCreateOperationForRelationFeature/Input";
    public static final String SUFFIX_VALIDATE_CREATE_OPERATION_FOR_RELATION_INPUT_CARDINALITY = "ValidateCreateOperationForRelationFeature/Input/Cardinality";
    public static final String SUFFIX_VALIDATE_CREATE_OPERATION_FOR_RELATION_OUTPUT = "ValidateCreateOperationForRelationFeature/Output";
    public static final String SUFFIX_VALIDATE_CREATE_OPERATION_FOR_RELATION_OUTPUT_CARDINALITY = "ValidateCreateOperationForRelationFeature/Output/Cardinality";

    // Getter expressions
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_DATA_PROPERTY = "GetterExpressionForDataProperty";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_NAVIGATION_PROPERTY = "GetterExpressionForNavigationProperty";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_TO_RELATION_ANY_RANGE = "GetterExpressionForTransferObjectRelationAnyRange";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_TO_RELATION_BINDING = "GetterExpressionForTransferObjectRelationBinding";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_TRANSFER_ATTRIBUTE_DEFAULT_VALUE = "GetterExpressionForTransferAttributeDefaultValue";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_TO_RELATION_DEFAULT = "GetterExpressionForTransferObjectRelationDefault";

    // Cardinality for Default Value relation
    public static final String SUFFIX_CARDINALITY_FOR_TO_RELATION_DEFAULT = "CardinalityForTransferObjectRelationDefault";

    // BoundOperation and OperationBody
    public static final String SUFFIX_BOUND_OPERATION = "BoundOperation";
    public static final String SUFFIX_OPERATION_BODY = "OperationBody";

    // Parameter
    public static final String SUFFIX_PARAMETER = "Parameter";

    // UpdateOperation (ETL doesn't use "Transfer" in name)
    public static final String SUFFIX_UPDATE_OPERATION_FOR_TO = "UpdateOperationForTransferObjectType";
    public static final String SUFFIX_UPDATE_OPERATION_FOR_TO_INPUT = "UpdateOperationForTransferObjectType/Input";
    public static final String SUFFIX_UPDATE_OPERATION_FOR_TO_INPUT_CARDINALITY = "UpdateOperationForTransferObjectType/Input/Cardinality";
    public static final String SUFFIX_UPDATE_OPERATION_FOR_TO_OUTPUT = "UpdateOperationForTransferObjectType/Output";
    public static final String SUFFIX_UPDATE_OPERATION_FOR_TO_OUTPUT_CARDINALITY = "UpdateOperationForTransferObjectType/Output/Cardinality";

    // ValidateUpdateOperation
    public static final String SUFFIX_VALIDATE_UPDATE_OPERATION_FOR_TO = "ValidateUpdateOperationForTransferObjectType";
    public static final String SUFFIX_VALIDATE_UPDATE_OPERATION_FOR_TO_INPUT = "ValidateUpdateOperationForTransferObjectType/Input";
    public static final String SUFFIX_VALIDATE_UPDATE_OPERATION_FOR_TO_INPUT_CARDINALITY = "ValidateUpdateOperationForTransferObjectType/Input/Cardinality";
    public static final String SUFFIX_VALIDATE_UPDATE_OPERATION_FOR_TO_OUTPUT = "ValidateUpdateOperationForTransferObjectType/Output";
    public static final String SUFFIX_VALIDATE_UPDATE_OPERATION_FOR_TO_OUTPUT_CARDINALITY = "ValidateUpdateOperationForTransferObjectType/Output/Cardinality";

    // DeleteOperation
    public static final String SUFFIX_DELETE_OPERATION_FOR_TO = "DeleteOperationForTransferObjectType";

    // DeleteTransferOperation
    public static final String SUFFIX_DELETE_TRANSFER_OPERATION_FOR_TO = "DeleteTransferOperationForTransferObjectType";
    public static final String SUFFIX_DELETE_TRANSFER_OPERATION_FOR_TO_BEHAVIOUR = "DeleteTransferOperationForTransferObjectType/Behaviour";

    public static final String SUFFIX_LIST_TRANSFER_OPERATION_FOR_RELATION = "ListTransferOperationForRelation";
    public static final String SUFFIX_LIST_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR = "ListTransferOperationForRelation/Behaviour";
    public static final String SUFFIX_LIST_TRANSFER_OPERATION_FOR_RELATION_INPUT = "ListTransferOperationForRelation/Input";
    public static final String SUFFIX_LIST_TRANSFER_OPERATION_FOR_RELATION_INPUT_CARDINALITY = "ListTransferOperationForRelation/Input/Cardinality";
    public static final String SUFFIX_LIST_TRANSFER_OPERATION_FOR_RELATION_OUTPUT = "ListTransferOperationForRelation/Output";
    public static final String SUFFIX_LIST_TRANSFER_OPERATION_FOR_RELATION_OUTPUT_CARDINALITY = "ListTransferOperationForRelation/Output/Cardinality";

    public static final String SUFFIX_REFRESH_TRANSFER_OPERATION_FOR_TO = "RefreshTransferOperationForTransferObjectType";
    public static final String SUFFIX_REFRESH_TRANSFER_OPERATION_FOR_TO_BEHAVIOUR = "RefreshTransferOperationForTransferObjectType/Behaviour";
    public static final String SUFFIX_REFRESH_TRANSFER_OPERATION_FOR_TO_INPUT = "RefreshTransferOperationForTransferObjectType/Input";
    public static final String SUFFIX_REFRESH_TRANSFER_OPERATION_FOR_TO_INPUT_CARDINALITY = "RefreshTransferOperationForTransferObjectType/Input/Cardinality";
    public static final String SUFFIX_REFRESH_TRANSFER_OPERATION_FOR_TO_OUTPUT = "RefreshTransferOperationForTransferObjectType/Output";
    public static final String SUFFIX_REFRESH_TRANSFER_OPERATION_FOR_TO_OUTPUT_CARDINALITY = "RefreshTransferOperationForTransferObjectType/Output/Cardinality";

    public static final String SUFFIX_LIST_UNBOUND_OPERATION = "ListUnboundOperation";
    public static final String SUFFIX_LIST_UNBOUND_OPERATION_BEHAVIOUR = "ListUnboundOperation/Behaviour";
    public static final String SUFFIX_LIST_UNBOUND_OPERATION_INPUT = "ListUnboundOperation/Input";
    public static final String SUFFIX_LIST_UNBOUND_OPERATION_INPUT_CARDINALITY = "ListUnboundOperation/Input/Cardinality";
    public static final String SUFFIX_LIST_UNBOUND_OPERATION_OUTPUT = "ListUnboundOperation/Output";
    public static final String SUFFIX_LIST_UNBOUND_OPERATION_OUTPUT_CARDINALITY = "ListUnboundOperation/Output/Cardinality";

    public static final String SUFFIX_CREATE_TRANSFER_OPERATION_FOR_RELATION = "CreateTransferOperationForRelationFeature";
    public static final String SUFFIX_CREATE_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR = "CreateTransferOperationForRelationFeature/Behaviour";
    public static final String SUFFIX_CREATE_TRANSFER_OPERATION_FOR_RELATION_INPUT = "CreateTransferOperationForRelationFeature/Input";
    public static final String SUFFIX_CREATE_TRANSFER_OPERATION_FOR_RELATION_INPUT_CARDINALITY = "CreateTransferOperationForRelationFeature/Input/Cardinality";
    public static final String SUFFIX_CREATE_TRANSFER_OPERATION_FOR_RELATION_OUTPUT = "CreateTransferOperationForRelationFeature/Output";
    public static final String SUFFIX_CREATE_TRANSFER_OPERATION_FOR_RELATION_OUTPUT_CARDINALITY = "CreateTransferOperationForRelationFeature/Output/Cardinality";

    public static final String SUFFIX_VALIDATE_CREATE_TRANSFER_OPERATION_FOR_RELATION = "ValidateCreateTransferOperationForRelationFeature";
    public static final String SUFFIX_VALIDATE_CREATE_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR = "ValidateCreateTransferOperationForRelationFeature/Behaviour";
    public static final String SUFFIX_VALIDATE_CREATE_TRANSFER_OPERATION_FOR_RELATION_INPUT = "ValidateCreateTransferOperationForRelationFeature/Input";
    public static final String SUFFIX_VALIDATE_CREATE_TRANSFER_OPERATION_FOR_RELATION_INPUT_CARDINALITY = "ValidateCreateTransferOperationForRelationFeature/Input/Cardinality";
    public static final String SUFFIX_VALIDATE_CREATE_TRANSFER_OPERATION_FOR_RELATION_OUTPUT = "ValidateCreateTransferOperationForRelationFeature/Output";
    public static final String SUFFIX_VALIDATE_CREATE_TRANSFER_OPERATION_FOR_RELATION_OUTPUT_CARDINALITY = "ValidateCreateTransferOperationForRelationFeature/Output/Cardinality";

    public static final String SUFFIX_SET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION = "SetReferenceTransferOperationForRelationFeature";
    public static final String SUFFIX_SET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR = "SetReferenceTransferOperationForRelationFeature/Behaviour";
    public static final String SUFFIX_SET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_INPUT = "SetReferenceTransferOperationForRelationFeature/Input";
    public static final String SUFFIX_SET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_INPUT_CARDINALITY = "SetReferenceTransferOperationForRelationFeature/Input/Cardinality";
    public static final String SUFFIX_UNSET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION = "UnsetReferenceTransferOperationForRelationFeature";
    public static final String SUFFIX_UNSET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR = "UnsetReferenceTransferOperationForRelationFeature/Behaviour";
    public static final String SUFFIX_ADD_REFERENCE_TRANSFER_OPERATION_FOR_RELATION = "AddReferenceTransferOperationForRelationFeature";
    public static final String SUFFIX_ADD_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR = "AddReferenceTransferOperationForRelationFeature/Behaviour";
    public static final String SUFFIX_ADD_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_INPUT = "AddReferenceTransferOperationForRelationFeature/Input";
    public static final String SUFFIX_ADD_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_INPUT_CARDINALITY = "AddReferenceTransferOperationForRelationFeature/Input/Cardinality";
    public static final String SUFFIX_REMOVE_REFERENCE_TRANSFER_OPERATION_FOR_RELATION = "RemoveReferenceTransferOperationForRelationFeature";
    public static final String SUFFIX_REMOVE_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR = "RemoveReferenceTransferOperationForRelationFeature/Behaviour";
    public static final String SUFFIX_REMOVE_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_INPUT = "RemoveReferenceTransferOperationForRelationFeature/Input";
    public static final String SUFFIX_REMOVE_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_INPUT_CARDINALITY = "RemoveReferenceTransferOperationForRelationFeature/Input/Cardinality";

    // ExportOperationForRelation (BoundOperation on the entity)
    public static final String SUFFIX_EXPORT_OPERATION_FOR_RELATION = "ExportOperationForRelation";
    public static final String SUFFIX_EXPORT_OPERATION_FOR_RELATION_INPUT = "ExportOperationForRelation/Input";
    public static final String SUFFIX_EXPORT_OPERATION_FOR_RELATION_INPUT_CARDINALITY = "ExportOperationForRelation/Input/Cardinality";
    public static final String SUFFIX_EXPORT_OPERATION_FOR_RELATION_OUTPUT = "ExportOperationForRelation/Output";
    public static final String SUFFIX_EXPORT_OPERATION_FOR_RELATION_OUTPUT_CARDINALITY = "ExportOperationForRelation/Output/Cardinality";

    // ExportTransferOperation
    public static final String SUFFIX_EXPORT_TRANSFER_OPERATION_FOR_RELATION = "ExportTransferOperationForRelation";
    public static final String SUFFIX_EXPORT_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR = "ExportTransferOperationForRelation/Behaviour";
    public static final String SUFFIX_EXPORT_TRANSFER_OPERATION_FOR_RELATION_INPUT = "ExportTransferOperationForRelation/Input";
    public static final String SUFFIX_EXPORT_TRANSFER_OPERATION_FOR_RELATION_INPUT_CARDINALITY = "ExportTransferOperationForRelation/Input/Cardinality";
    public static final String SUFFIX_EXPORT_TRANSFER_OPERATION_FOR_RELATION_OUTPUT = "ExportTransferOperationForRelation/Output";
    public static final String SUFFIX_EXPORT_TRANSFER_OPERATION_FOR_RELATION_OUTPUT_CARDINALITY = "ExportTransferOperationForRelation/Output/Cardinality";

    // GetTemplateTransferOperation
    public static final String SUFFIX_GET_TEMPLATE_TRANSFER_OPERATION = "GetTemplateTransferOperation";
    public static final String SUFFIX_GET_TEMPLATE_TRANSFER_OPERATION_BEHAVIOUR = "GetTemplateTransferOperation/Behaviour";
    public static final String SUFFIX_GET_TEMPLATE_TRANSFER_OPERATION_OUTPUT = "GetTemplateTransferOperation/Output";
    public static final String SUFFIX_GET_TEMPLATE_TRANSFER_OPERATION_OUTPUT_CARDINALITY = "GetTemplateTransferOperation/Output/Cardinality";

    // Reference Operations (non-Transfer - ETL expects these)
    public static final String SUFFIX_SET_REFERENCE_OPERATION_FOR_RELATION = "SetReferenceOperationForRelationFeature";
    public static final String SUFFIX_SET_REFERENCE_OPERATION_FOR_RELATION_INPUT = "SetReferenceOperationForRelationFeature/Input";
    public static final String SUFFIX_UNSET_REFERENCE_OPERATION_FOR_RELATION = "UnsetReferenceOperationForRelationFeature";
    public static final String SUFFIX_ADD_REFERENCE_OPERATION_FOR_RELATION = "AddReferenceOperationForRelationFeature";
    public static final String SUFFIX_ADD_REFERENCE_OPERATION_FOR_RELATION_INPUT = "AddReferenceOperationForRelationFeature/Input";
    public static final String SUFFIX_ADD_REFERENCE_OPERATION_FOR_RELATION_INPUT_CARDINALITY = "AddReferenceOperationForRelationFeature/Input/Cardinality";
    public static final String SUFFIX_REMOVE_REFERENCE_OPERATION_FOR_RELATION = "RemoveReferenceOperationForRelationFeature";
    public static final String SUFFIX_REMOVE_REFERENCE_OPERATION_FOR_RELATION_INPUT = "RemoveReferenceOperationForRelationFeature/Input";
    public static final String SUFFIX_REMOVE_REFERENCE_OPERATION_FOR_RELATION_INPUT_CARDINALITY = "RemoveReferenceOperationForRelationFeature/Input/Cardinality";

    // UpdateTransferOperation (with Transfer - for the transfer operation)
    public static final String SUFFIX_UPDATE_TRANSFER_OPERATION_FOR_TO = "UpdateTransferOperationForTransferObjectType";
    public static final String SUFFIX_UPDATE_TRANSFER_OPERATION_FOR_TO_BEHAVIOUR = "UpdateTransferOperationForTransferObjectType/Behaviour";
    public static final String SUFFIX_UPDATE_TRANSFER_OPERATION_FOR_TO_INPUT = "UpdateTransferOperationForTransferObjectType/Input";
    public static final String SUFFIX_UPDATE_TRANSFER_OPERATION_FOR_TO_INPUT_CARDINALITY = "UpdateTransferOperationForTransferObjectType/Input/Cardinality";
    public static final String SUFFIX_UPDATE_TRANSFER_OPERATION_FOR_TO_OUTPUT = "UpdateTransferOperationForTransferObjectType/Output";
    public static final String SUFFIX_UPDATE_TRANSFER_OPERATION_FOR_TO_OUTPUT_CARDINALITY = "UpdateTransferOperationForTransferObjectType/Output/Cardinality";

    // ValidateUpdateTransferOperation (with Transfer - for the transfer operation)
    public static final String SUFFIX_VALIDATE_UPDATE_TRANSFER_OPERATION_FOR_TO = "ValidateUpdateTransferOperationForTransferObjectType";
    public static final String SUFFIX_VALIDATE_UPDATE_TRANSFER_OPERATION_FOR_TO_BEHAVIOUR = "ValidateUpdateTransferOperationForTransferObjectType/Behaviour";
    public static final String SUFFIX_VALIDATE_UPDATE_TRANSFER_OPERATION_FOR_TO_INPUT = "ValidateUpdateTransferOperationForTransferObjectType/Input";
    public static final String SUFFIX_VALIDATE_UPDATE_TRANSFER_OPERATION_FOR_TO_INPUT_CARDINALITY = "ValidateUpdateTransferOperationForTransferObjectType/Input/Cardinality";
    public static final String SUFFIX_VALIDATE_UPDATE_TRANSFER_OPERATION_FOR_TO_OUTPUT = "ValidateUpdateTransferOperationForTransferObjectType/Output";
    public static final String SUFFIX_VALIDATE_UPDATE_TRANSFER_OPERATION_FOR_TO_OUTPUT_CARDINALITY = "ValidateUpdateTransferOperationForTransferObjectType/Output/Cardinality";

    // Transfer attribute suffixes - for plain (non-default TO) case
    public static final String SUFFIX_TRANSFER_ATTRIBUTE_FROM_ATTRIBUTE_PLAIN = "TransferAttributeFromAttribute";
    public static final String SUFFIX_TRANSFER_ATTRIBUTE_FROM_PROPERTY_PLAIN = "TransferAttributeFromProperty";

    // Cardinality suffixes - additional
    public static final String SUFFIX_CARDINALITY_FOR_TRANSFER_OBJECT_RELATION_BINDING = "CardinalityForTransferObjectRelationBinding";
    public static final String SUFFIX_CARDINALITY_FOR_TRANSFER_OBJECT_RELATION_DEFAULT = "CardinalityForTransferObjectRelationDefault";
    public static final String SUFFIX_CARDINALITY_FOR_TRANSFER_OBJECT_RELATION_RANGE = "CardinalityForTransferObjectRelationRange";
    public static final String SUFFIX_CARDINALITY_FOR_PARAMETER = "CardinalityForParameter";

    // CreateUnboundOperationForAccess suffixes
    public static final String SUFFIX_CREATE_UNBOUND_OPERATION_FOR_ACCESS = "CreateUnboundOperationForAccess";
    public static final String SUFFIX_CREATE_UNBOUND_OPERATION_FOR_ACCESS_BEHAVIOUR = "CreateUnboundOperationForAccess/Behaviour";
    public static final String SUFFIX_CREATE_UNBOUND_OPERATION_FOR_ACCESS_INPUT = "CreateUnboundOperationForAccess/Input";
    public static final String SUFFIX_CREATE_UNBOUND_OPERATION_FOR_ACCESS_INPUT_CARDINALITY = "CreateUnboundOperationForAccess/Input/Cardinality";
    public static final String SUFFIX_CREATE_UNBOUND_OPERATION_FOR_ACCESS_OUTPUT = "CreateUnboundOperationForAccess/Output";
    public static final String SUFFIX_CREATE_UNBOUND_OPERATION_FOR_ACCESS_OUTPUT_CARDINALITY = "CreateUnboundOperationForAccess/Output/Cardinality";

    // ValidateCreateUnboundOperationForAccess suffixes
    public static final String SUFFIX_VALIDATE_CREATE_UNBOUND_OPERATION_FOR_ACCESS = "ValidateCreateUnboundOperationForAccess";
    public static final String SUFFIX_VALIDATE_CREATE_UNBOUND_OPERATION_FOR_ACCESS_BEHAVIOUR = "ValidateCreateUnboundOperationForAccess/Behaviour";
    public static final String SUFFIX_VALIDATE_CREATE_UNBOUND_OPERATION_FOR_ACCESS_INPUT = "ValidateCreateUnboundOperationForAccess/Input";
    public static final String SUFFIX_VALIDATE_CREATE_UNBOUND_OPERATION_FOR_ACCESS_INPUT_CARDINALITY = "ValidateCreateUnboundOperationForAccess/Input/Cardinality";
    public static final String SUFFIX_VALIDATE_CREATE_UNBOUND_OPERATION_FOR_ACCESS_OUTPUT = "ValidateCreateUnboundOperationForAccess/Output";
    public static final String SUFFIX_VALIDATE_CREATE_UNBOUND_OPERATION_FOR_ACCESS_OUTPUT_CARDINALITY = "ValidateCreateUnboundOperationForAccess/Output/Cardinality";

    // CreateValidateUnboundOperationForOperation suffixes (ETL uses Create prefix in XMI ID)
    public static final String SUFFIX_CREATE_VALIDATE_UNBOUND_OPERATION_FOR_OP = "CreateValidateUnboundOperationForOperation";
    public static final String SUFFIX_CREATE_VALIDATE_UNBOUND_OPERATION_FOR_OP_BEHAVIOUR = "CreateValidateUnboundOperationForOperation/Behaviour";
    public static final String SUFFIX_CREATE_VALIDATE_UNBOUND_OPERATION_FOR_OP_INPUT = "CreateValidateUnboundOperationForOperation/Input";
    public static final String SUFFIX_CREATE_VALIDATE_UNBOUND_OPERATION_FOR_OP_INPUT_CARDINALITY = "CreateValidateUnboundOperationForOperation/Input/Cardinality";
    public static final String SUFFIX_CREATE_VALIDATE_UNBOUND_OPERATION_FOR_OP_OUTPUT = "CreateValidateUnboundOperationForOperation/Output";
    public static final String SUFFIX_CREATE_VALIDATE_UNBOUND_OPERATION_FOR_OP_OUTPUT_CARDINALITY = "CreateValidateUnboundOperationForOperation/Output/Cardinality";

    // ExportUnboundOperation suffixes
    public static final String SUFFIX_EXPORT_UNBOUND_OPERATION = "ExportUnboundOperation";
    public static final String SUFFIX_EXPORT_UNBOUND_OPERATION_BEHAVIOUR = "ExportUnboundOperation/Behaviour";
    public static final String SUFFIX_EXPORT_UNBOUND_OPERATION_INPUT = "ExportUnboundOperation/Input";
    public static final String SUFFIX_EXPORT_UNBOUND_OPERATION_INPUT_CARDINALITY = "ExportUnboundOperation/Input/Cardinality";
    public static final String SUFFIX_EXPORT_UNBOUND_OPERATION_OUTPUT = "ExportUnboundOperation/Output";
    public static final String SUFFIX_EXPORT_UNBOUND_OPERATION_OUTPUT_CARDINALITY = "ExportUnboundOperation/Output/Cardinality";

    // InstanceTransferOperation suffixes
    public static final String SUFFIX_INSTANCE_TRANSFER_OPERATION = "InstanceTransferOperation";
    public static final String SUFFIX_INSTANCE_TRANSFER_OPERATION_INPUT = "CreateInstanceTransferOperationInput";

    // BoundTransferOperationInDefaultTransferObjectType suffixes
    public static final String SUFFIX_BOUND_TRANSFER_OPERATION_IN_DEFAULT_TO = "BoundTransferOperationInDefaultTransferObjectType";
    public static final String SUFFIX_BOUND_TRANSFER_OPERATION_IN_DEFAULT_TO_INPUT = "BoundTransferOperationInDefaultTransferObjectType/Input";
    public static final String SUFFIX_BOUND_TRANSFER_OPERATION_IN_DEFAULT_TO_INPUT_CARDINALITY = "BoundTransferOperationInDefaultTransferObjectType/Input/Cardinality";
    public static final String SUFFIX_BOUND_TRANSFER_OPERATION_IN_DEFAULT_TO_OUTPUT = "BoundTransferOperationInDefaultTransferObjectType/Output";
    public static final String SUFFIX_BOUND_TRANSFER_OPERATION_IN_DEFAULT_TO_OUTPUT_CARDINALITY = "BoundTransferOperationInDefaultTransferObjectType/Output/Cardinality";
    // Note: Faults use dynamic suffix with fault name: "BoundTransferOperationInDefaultTransferObjectType/Fault/<name>"

    // BoundTransferOperation suffixes (for mapped operations)
    public static final String SUFFIX_BOUND_TRANSFER_OPERATION = "BoundTransferOperation";

    // UnboundTransferOperationInDefaultTransferObjectType suffixes
    public static final String SUFFIX_UNBOUND_TRANSFER_OPERATION_IN_DEFAULT_TO = "UnboundTransferOperationInDefaultTransferObjectType";

    // InPlaceUnboundOperation suffixes
    public static final String SUFFIX_IN_PLACE_UNBOUND_OPERATION = "InPlaceUnboundOperation";

    // InstanceOperation (not InstanceTransferOperation - this is the BoundOperation on entity)
    public static final String SUFFIX_INSTANCE_OPERATION = "InstanceOperation";

    // GetRangeReferenceTransferOperationForRelationFeature suffixes
    public static final String SUFFIX_GET_RANGE_REFERENCE_FOR_RELATION = "GetRangeReferenceTransferOperationForRelationFeature";
    public static final String SUFFIX_GET_RANGE_REFERENCE_FOR_RELATION_BEHAVIOUR = "GetRangeReferenceTransferOperationForRelationFeature/Behaviour";
    public static final String SUFFIX_GET_RANGE_REFERENCE_FOR_RELATION_INPUT = "GetRangeReferenceTransferOperationForRelationFeature/Input";
    public static final String SUFFIX_GET_RANGE_REFERENCE_FOR_RELATION_INPUT_CARDINALITY = "GetRangeReferenceTransferOperationForRelationFeature/Input/Cardinality";
    public static final String SUFFIX_GET_RANGE_REFERENCE_FOR_RELATION_OUTPUT = "GetRangeReferenceTransferOperationForRelationFeature/Output";
    public static final String SUFFIX_GET_RANGE_REFERENCE_FOR_RELATION_OUTPUT_CARDINALITY = "GetRangeReferenceTransferOperationForRelationFeature/Output/Cardinality";

    // GetRangeReferenceTransferOperationForInputParameter suffixes
    public static final String SUFFIX_GET_RANGE_REFERENCE_FOR_INPUT_PARAM = "GetRangeReferenceTransferOperationForInputParameter";
    public static final String SUFFIX_GET_RANGE_REFERENCE_FOR_INPUT_PARAM_BEHAVIOUR = "GetRangeReferenceTransferOperationForInputParameter/Behaviour";
    public static final String SUFFIX_GET_RANGE_REFERENCE_FOR_INPUT_PARAM_INPUT = "GetRangeReferenceTransferOperationForInputParameter/Input";
    public static final String SUFFIX_GET_RANGE_REFERENCE_FOR_INPUT_PARAM_INPUT_CARDINALITY = "GetRangeReferenceTransferOperationForInputParameter/Input/Cardinality";
    public static final String SUFFIX_GET_RANGE_REFERENCE_FOR_INPUT_PARAM_OUTPUT = "GetRangeReferenceTransferOperationForInputParameter/Output";
    public static final String SUFFIX_GET_RANGE_REFERENCE_FOR_INPUT_PARAM_OUTPUT_CARDINALITY = "GetRangeReferenceTransferOperationForInputParameter/Output/Cardinality";

    // Metadata suffixes
    public static final String SUFFIX_METADATA_TYPE = "MetadataType";
    public static final String SUFFIX_METADATA_TYPE_SECURITY = "MetadataType/Security";
    public static final String SUFFIX_METADATA_TYPE_SECURITY_CARDINALITY = "MetadataType/Security/Cardinality";
    public static final String SUFFIX_METADATA_SECURITY_TYPE = "MetadataSecurityType";
    public static final String SUFFIX_METADATA_SECURITY_TYPE_NAME = "MetadataSecurityType/Name";
    public static final String SUFFIX_METADATA_SECURITY_TYPE_OPENID_URL = "MetadataSecurityType/OpenIdConfigurationUrl";
    public static final String SUFFIX_METADATA_SECURITY_TYPE_ISSUER = "MetadataSecurityType/Issuer";
    public static final String SUFFIX_METADATA_SECURITY_TYPE_AUTH_ENDPOINT = "MetadataSecurityType/AuthEndpoint";
    public static final String SUFFIX_METADATA_SECURITY_TYPE_TOKEN_ENDPOINT = "MetadataSecurityType/TokenEndpoint";
    public static final String SUFFIX_METADATA_SECURITY_TYPE_LOGOUT_ENDPOINT = "MetadataSecurityType/LogoutEndpoint";
    public static final String SUFFIX_METADATA_SECURITY_TYPE_CLIENT_ID = "MetadataSecurityType/ClientId";
    public static final String SUFFIX_METADATA_SECURITY_TYPE_CLIENT_BASE_URL = "MetadataSecurityType/ClientBaseUrl";
    public static final String SUFFIX_METADATA_SECURITY_TYPE_DEFAULT_SCOPES = "MetadataSecurityType/DefaultScopes";

    // ==================== Expression Type Rules (from expressionType.etl) ====================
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

    // Expression type suffixes
    public static final String SUFFIX_LOGICAL_EXPRESSION_FOR_INVARIANT = "LogicalExpressionTypeForInvariantConstraint";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_STATIC_DATA = "GetterExpressionForStaticData";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_TRANSFER_ATTRIBUTE_DEFAULT = "GetterExpressionForTransferAttributeDefaultValue";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_STATIC_NAVIGATION = "GetterExpressionForStaticNavigation";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_TO_RELATION_DERIVED_RANGE = "GetterExpressionForTransferObjectRelationDerivedRange";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_INPUT_PARAM_DERIVED_RANGE = "GetterExpressionForInputParameterDerivedRange";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_INPUT_PARAM_ANY_RANGE = "GetterExpressionForInputParameterAnyRange";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_ACCESS_BINDING = "GetterExpressionForAccessTransferObjectRelationWithBinding";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_EXPOSED_GRAPH = "GetterExpressionForExposedGraphSelector";
    public static final String SUFFIX_CARDINALITY_FOR_EXPOSED_GRAPH_SELECTOR = "CardinalityForExposedGraphSelector";
    public static final String SUFFIX_GETTER_EXPRESSION_FOR_STATIC_DATA_BINDING = "GetterExpressionForStaticDataAsTransferAttributeBinding";
    public static final String SUFFIX_FILTER_EXPRESSION_FOR_MAPPED_ACTOR = "FilterExpressionForMappedActorType";
}
