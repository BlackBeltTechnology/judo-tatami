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
    // These are used with setElementId() to create ETL-compatible IDs
    // Pattern: (esm/<source-id>)/<suffix>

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
    public static final String SUFFIX_AUTO_BOOLEAN_TYPE = "_BooleanType";
    public static final String SUFFIX_AUTO_INTEGER_TYPE = "_IntegerType";
    public static final String SUFFIX_AUTO_LONG_TYPE = "_LongType";
    public static final String SUFFIX_AUTO_STRING_TYPE = "_StringType";
    public static final String SUFFIX_STRING_OPERATION_ENUMERATION = "StringOperationEnumeration";
    public static final String SUFFIX_NUMERIC_OPERATION_ENUMERATION = "NumericOperationEnumeration";
    public static final String SUFFIX_BOOLEAN_OPERATION_ENUMERATION = "BooleanOperationEnumeration";
    public static final String SUFFIX_ENUMERATION_OPERATION_ENUMERATION = "EnumerationOperationEnumeration";
    public static final String SUFFIX_TIME_OPERATION_ENUMERATION = "TimeOperationEnumeration";
    public static final String SUFFIX_DATE_OPERATION_ENUMERATION = "DateOperationEnumeration";
    public static final String SUFFIX_TIMESTAMP_OPERATION_ENUMERATION = "TimestampOperationEnumeration";
    public static final String SUFFIX_QUERY_FILTER_TYPE = "QueryFilterType";
    public static final String SUFFIX_UPLOAD_TOKEN_TYPE = "UploadTokenType";

    // Data suffixes
    public static final String SUFFIX_ENTITY_TYPE = "EntityType";
    public static final String SUFFIX_ATTRIBUTE = "Attribute";
    public static final String SUFFIX_CONTAINMENT = "Containment";
    public static final String SUFFIX_ASSOCIATION_END = "AssociationEnd";
    public static final String SUFFIX_ENTITY_SEQUENCE = "EntitySequence";
    public static final String SUFFIX_NAMESPACE_SEQUENCE = "NamespaceSequence";
    public static final String SUFFIX_DATA_PROPERTY = "DataProperty";
    public static final String SUFFIX_NAVIGATION_PROPERTY = "NavigationProperty";
    public static final String SUFFIX_STATIC_DATA = "StaticData";
    public static final String SUFFIX_STATIC_NAVIGATION = "StaticNavigation";
    public static final String SUFFIX_INVARIANT_CONSTRAINT = "InvariantConstraint";

    // Service - Transfer Object suffixes
    public static final String SUFFIX_MAPPED_TRANSFER_OBJECT_TYPE = "MappedTransferObjectType";
    public static final String SUFFIX_UNMAPPED_TRANSFER_OBJECT_TYPE = "UnmappedTransferObjectType";
    public static final String SUFFIX_QUERY_CUSTOMIZER_TYPE = "QueryCustomizerType";
    public static final String SUFFIX_QUERY_CUSTOMIZER_ATTRIBUTE = "QueryCustomizerAttribute";
    public static final String SUFFIX_QUERY_SEEKING_TYPE = "QuerySeekingType";
    public static final String SUFFIX_QUERY_ORDERING_ENUMERATION = "QueryOrderingEnumeration";
    public static final String SUFFIX_QUERY_ORDERING_TYPE = "QueryOrderingType";
    public static final String SUFFIX_DEFAULT_MAPPED_TRANSFER_OBJECT_TYPE = "DefaultMappedTransferObjectType";

    // Service - Transfer Attribute suffixes
    public static final String SUFFIX_TRANSFER_ATTRIBUTE = "TransferAttribute";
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
    public static final String SUFFIX_MAPPED_ACTOR_TYPE = "MappedActorType";
    public static final String SUFFIX_ACCESS_RELATION_WITHOUT_BINDING = "AccessTransferObjectRelationWithoutBinding";
    public static final String SUFFIX_ACCESS_RELATION_WITH_BINDING = "AccessTransferObjectRelationWithBinding";
    public static final String SUFFIX_NAVIGATION_PROPERTY_FOR_ACCESS_BINDING = "NavigationPropertyForAccessTransferObjectRelationWithBinding";
    public static final String SUFFIX_STATIC_NAVIGATION_FOR_ACCESS_BINDING = "StaticNavigationForAccessTransferObjectRelationWithBinding";
    public static final String SUFFIX_ACTOR_TYPE_CLAIM = "ActorTypeClaim";
}
