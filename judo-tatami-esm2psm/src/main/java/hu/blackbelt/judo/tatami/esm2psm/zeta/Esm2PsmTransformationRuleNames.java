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
}
