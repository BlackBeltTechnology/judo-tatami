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
import hu.blackbelt.judo.meta.esm.type.*;
import hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmModelExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmNamespaceElementExtensions;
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
 * Zeta transformation rules for ESM type elements (primitives, enumerations).
 *
 * <p>ETL Source: transformations/psm/modules/type/type.etl</p>
 */
@TransformationContext(
    source = Primitive.class,
    target = hu.blackbelt.judo.meta.psm.type.Primitive.class
)
public class TypeRules {

    private static final Logger LOG = LoggerFactory.getLogger(TypeRules.class);

    public TypeRules() {
        // Required by Zeta framework
    }

    /**
     * Transform ESM XMLType to PSM XMLType.
     */
    @TransformRule(
        name = CREATE_XML_TYPE,
        description = "Transform ESM XMLType to PSM XMLType"
    )
    @Primary
    @Transform(type = XMLType.class)
    @Guard(method = "isXMLType")
    public TransformFunction<XMLType, hu.blackbelt.judo.meta.psm.type.XMLType> createXMLType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.type.XMLType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.XMLType.class);

            // createForNamespaceElement already sets name, documentation and adds to parent namespace

            target.setXmlNamespace(source.getXmlNamespace());
            target.setXmlElement(source.getXmlElement());

            // Set ID: (esm/<id>)/XMLType

            LOG.debug("Created XMLType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM CustomType to PSM CustomType.
     */
    @TransformRule(
        name = CREATE_CUSTOM_TYPE,
        description = "Transform ESM CustomType to PSM CustomType"
    )
    @Primary
    @Transform(type = CustomType.class)
    @Guard(method = "isCustomType")
    public TransformFunction<CustomType, hu.blackbelt.judo.meta.psm.type.CustomType> createCustomType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.type.CustomType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.CustomType.class);

            // Set ID: (esm/<id>)/CustomType

            LOG.debug("Created CustomType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM PasswordType to PSM PasswordType.
     */
    @TransformRule(
        name = CREATE_PASSWORD_TYPE,
        description = "Transform ESM PasswordType to PSM PasswordType"
    )
    @Primary
    @Transform(type = PasswordType.class)
    @Guard(method = "isPasswordType")
    public TransformFunction<PasswordType, hu.blackbelt.judo.meta.psm.type.PasswordType> createPasswordType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.type.PasswordType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.PasswordType.class);

            // Set ID: (esm/<id>)/PasswordType

            LOG.debug("Created PasswordType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM BinaryType to PSM BinaryType.
     */
    @TransformRule(
        name = CREATE_BINARY_TYPE,
        description = "Transform ESM BinaryType to PSM BinaryType"
    )
    @Primary
    @Transform(type = BinaryType.class)
    @Guard(method = "isBinaryType")
    public TransformFunction<BinaryType, hu.blackbelt.judo.meta.psm.type.BinaryType> createBinaryType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.type.BinaryType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.BinaryType.class);


            target.setMaxFileSize(source.getMaxFileSize());

            // Convert MIME types
            for (hu.blackbelt.judo.meta.esm.namespace.MimeType mimeType : source.getMimeTypes()) {
                target.getMimeTypes().add(mimeType.getType() + "/" + mimeType.getSubType());
            }

            // Set ID: (esm/<id>)/BinaryType

            LOG.debug("Created BinaryType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM StringType to PSM StringType.
     */
    @TransformRule(
        name = CREATE_STRING_TYPE,
        description = "Transform ESM StringType to PSM StringType"
    )
    @Primary
    @Transform(type = StringType.class)
    @Guard(method = "isStringType")
    public TransformFunction<StringType, hu.blackbelt.judo.meta.psm.type.StringType> createStringType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.type.StringType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.StringType.class);


            target.setMaxLength(source.getMaxLength());
            target.setRegExp(source.getRegExp());

            // Set ID: (esm/<id>)/StringType

            LOG.debug("Created StringType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM NumericType to PSM NumericType.
     */
    @TransformRule(
        name = CREATE_NUMERIC_TYPE,
        description = "Transform ESM NumericType to PSM NumericType"
    )
    @Primary
    @Transform(type = NumericType.class)
    @Guard(method = "isNumericType")
    public TransformFunction<NumericType, hu.blackbelt.judo.meta.psm.type.NumericType> createNumericType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.type.NumericType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.NumericType.class);


            target.setPrecision(source.getPrecision());
            target.setScale(source.getScale());

            // Set ID: (esm/<id>)/NumericType

            LOG.debug("Created NumericType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM BooleanType to PSM BooleanType.
     */
    @TransformRule(
        name = CREATE_BOOLEAN_TYPE,
        description = "Transform ESM BooleanType to PSM BooleanType"
    )
    @Primary
    @Transform(type = BooleanType.class)
    @Guard(method = "isBooleanType")
    public TransformFunction<BooleanType, hu.blackbelt.judo.meta.psm.type.BooleanType> createBooleanType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.type.BooleanType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.BooleanType.class);

            // Set ID: (esm/<id>)/BooleanType

            LOG.debug("Created BooleanType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM DateType to PSM DateType.
     */
    @TransformRule(
        name = CREATE_DATE_TYPE,
        description = "Transform ESM DateType to PSM DateType"
    )
    @Primary
    @Transform(type = DateType.class)
    @Guard(method = "isDateType")
    public TransformFunction<DateType, hu.blackbelt.judo.meta.psm.type.DateType> createDateType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.type.DateType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.DateType.class);

            // Set ID: (esm/<id>)/DateType

            LOG.debug("Created DateType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM TimestampType to PSM TimestampType.
     */
    @TransformRule(
        name = CREATE_TIMESTAMP_TYPE,
        description = "Transform ESM TimestampType to PSM TimestampType"
    )
    @Primary
    @Transform(type = TimestampType.class)
    @Guard(method = "isTimestampType")
    public TransformFunction<TimestampType, hu.blackbelt.judo.meta.psm.type.TimestampType> createTimestampType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.type.TimestampType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.TimestampType.class);

            target.setBaseUnit(EsmTypeExtensions.convertDurationType(source.getBaseUnit()));

            // Set ID: (esm/<id>)/TimestampType

            LOG.debug("Created TimestampType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM TimeType to PSM TimeType.
     */
    @TransformRule(
        name = CREATE_TIME_TYPE,
        description = "Transform ESM TimeType to PSM TimeType"
    )
    @Primary
    @Transform(type = TimeType.class)
    @Guard(method = "isTimeType")
    public TransformFunction<TimeType, hu.blackbelt.judo.meta.psm.type.TimeType> createTimeType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.type.TimeType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.TimeType.class);

            target.setBaseUnit(EsmTypeExtensions.convertDurationType(source.getBaseUnit()));

            // Set ID: (esm/<id>)/TimeType

            LOG.debug("Created TimeType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM EnumerationType to PSM EnumerationType.
     */
    @TransformRule(
        name = CREATE_ENUMERATION_TYPE,
        description = "Transform ESM EnumerationType to PSM EnumerationType"
    )
    @Primary
    @Transform(type = EnumerationType.class)
    @Guard(method = "isEnumerationType")
    public TransformFunction<EnumerationType, hu.blackbelt.judo.meta.psm.type.EnumerationType> createEnumerationType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.type.EnumerationType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.EnumerationType.class);

            // Set ID: (esm/<id>)/EnumerationType

            LOG.debug("Created EnumerationType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM EnumerationMember to PSM EnumerationMember.
     */
    @TransformRule(
        name = CREATE_ENUMERATION_MEMBER,
        description = "Transform ESM EnumerationMember to PSM EnumerationMember"
    )
    @Primary
    @Transform(type = EnumerationMember.class)
    @Guard(method = "isEnumerationMember")
    public TransformFunction<EnumerationMember, hu.blackbelt.judo.meta.psm.type.EnumerationMember> createEnumerationMember() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.type.EnumerationMember target =
                    createForNamedElement(source, ctx, hu.blackbelt.judo.meta.psm.type.EnumerationMember.class);

            target.setOrdinal(source.getOrdinal());

            // Add to parent enumeration type (must be done before setting ID)
            EnumerationType esmEnumType = (EnumerationType) source.eContainer();
            hu.blackbelt.judo.meta.psm.type.EnumerationType psmEnumType =
                    ctx.equivalent(esmEnumType, hu.blackbelt.judo.meta.psm.type.EnumerationType.class);
            psmEnumType.getMembers().add(target);

            // Set ID: (esm/<id>)/EnumerationMember

            LOG.debug("Created EnumerationMember: {}", target.getName());

            return target;
        };
    }

    /**
     * Lazy rule to create auto-generated BooleanType.
     */
    @TransformRule(
        name = "CreateAutoGeneratedBooleanType",
        description = "Create _BooleanType in extension package on demand"
    )
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.type.BooleanType> createAutoGeneratedBooleanType() {
        return (source, ctx) -> {
            // Check cache first (fast path)
            hu.blackbelt.judo.meta.psm.type.BooleanType existing =
                    ctx.getElementResolutionCache().getByRule(source, "CreateAutoGeneratedBooleanType");
            if (existing != null) {
                return existing;
            }

            // Synchronize on source to prevent parallel duplicates (double-checked locking)
            synchronized (source) {
                // Double-check after acquiring lock
                existing = ctx.getElementResolutionCache().getByRule(source, "CreateAutoGeneratedBooleanType");
                if (existing != null) {
                    return existing;
                }

                hu.blackbelt.judo.meta.psm.type.BooleanType target =
                        ctx.createTarget(hu.blackbelt.judo.meta.psm.type.BooleanType.class);

                // Add to cache immediately
                ctx.getElementResolutionCache().addMapping(source, "CreateAutoGeneratedBooleanType", target, false);

                target.setName("_BooleanType");

                // Add to extension package
                hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg =
                        EsmModelExtensions.getPSMExtensionNamespaceEquivalent(source, ctx);
                TransformationHelper.addToPackage(extensionPkg, target);

                return target;
            }
        };
    }

    /**
     * Lazy rule to create auto-generated IntegerType (NumericType with precision=9, scale=0).
     */
    @TransformRule(
        name = "CreateAutoGeneratedIntegerType",
        description = "Create _IntegerType in extension package on demand"
    )
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.type.NumericType> createAutoGeneratedIntegerType() {
        return (source, ctx) -> {
            // Check cache first (fast path)
            hu.blackbelt.judo.meta.psm.type.NumericType existing =
                    ctx.getElementResolutionCache().getByRule(source, "CreateAutoGeneratedIntegerType");
            if (existing != null) {
                return existing;
            }

            // Synchronize on source to prevent parallel duplicates (double-checked locking)
            synchronized (source) {
                // Double-check after acquiring lock
                existing = ctx.getElementResolutionCache().getByRule(source, "CreateAutoGeneratedIntegerType");
                if (existing != null) {
                    return existing;
                }

                hu.blackbelt.judo.meta.psm.type.NumericType target =
                        ctx.createTarget(hu.blackbelt.judo.meta.psm.type.NumericType.class);

                // Add to cache immediately
                ctx.getElementResolutionCache().addMapping(source, "CreateAutoGeneratedIntegerType", target, false);

                target.setName("_IntegerType");
                target.setPrecision(9);
                target.setScale(0);

                // Add to extension package
                hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg =
                        EsmModelExtensions.getPSMExtensionNamespaceEquivalent(source, ctx);
                TransformationHelper.addToPackage(extensionPkg, target);

                return target;
            }
        };
    }

    /**
     * Lazy rule to create auto-generated LongType (NumericType with precision=18, scale=0).
     */
    @TransformRule(
        name = "CreateAutoGeneratedLongType",
        description = "Create _LongType in extension package on demand"
    )
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.type.NumericType> createAutoGeneratedLongType() {
        return (source, ctx) -> {
            // Check cache first (fast path)
            hu.blackbelt.judo.meta.psm.type.NumericType existing =
                    ctx.getElementResolutionCache().getByRule(source, "CreateAutoGeneratedLongType");
            if (existing != null) {
                return existing;
            }

            // Synchronize on source to prevent parallel duplicates (double-checked locking)
            synchronized (source) {
                // Double-check after acquiring lock
                existing = ctx.getElementResolutionCache().getByRule(source, "CreateAutoGeneratedLongType");
                if (existing != null) {
                    return existing;
                }

                hu.blackbelt.judo.meta.psm.type.NumericType target =
                        ctx.createTarget(hu.blackbelt.judo.meta.psm.type.NumericType.class);

                // Add to cache immediately
                ctx.getElementResolutionCache().addMapping(source, "CreateAutoGeneratedLongType", target, false);

                target.setName("_LongType");
                target.setPrecision(18);
                target.setScale(0);

                // Add to extension package
                hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg =
                        EsmModelExtensions.getPSMExtensionNamespaceEquivalent(source, ctx);
                TransformationHelper.addToPackage(extensionPkg, target);

                return target;
            }
        };
    }

    /**
     * Lazy rule to create auto-generated StringType.
     */
    @TransformRule(
        name = "CreateAutoGeneratedStringType",
        description = "Create _StringType in extension package on demand"
    )
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.type.StringType> createAutoGeneratedStringType() {
        return (source, ctx) -> {
            // Check cache first (fast path)
            hu.blackbelt.judo.meta.psm.type.StringType existing =
                    ctx.getElementResolutionCache().getByRule(source, "CreateAutoGeneratedStringType");
            if (existing != null) {
                return existing;
            }

            // Synchronize on source to prevent parallel duplicates (double-checked locking)
            synchronized (source) {
                // Double-check after acquiring lock
                existing = ctx.getElementResolutionCache().getByRule(source, "CreateAutoGeneratedStringType");
                if (existing != null) {
                    return existing;
                }

                hu.blackbelt.judo.meta.psm.type.StringType target =
                        ctx.createTarget(hu.blackbelt.judo.meta.psm.type.StringType.class);

                // Add to cache immediately
                ctx.getElementResolutionCache().addMapping(source, "CreateAutoGeneratedStringType", target, false);

                target.setName("_StringType");

                // Get stringMaxLength from context attribute (set by Esm2PsmZeta)
                Integer stringMaxLength = ctx.getAttribute("stringMaxLength");
                if (stringMaxLength == null) {
                    stringMaxLength = 65536; // default
                }
                target.setMaxLength(stringMaxLength);

                // Add to extension package
                hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg =
                        EsmModelExtensions.getPSMExtensionNamespaceEquivalent(source, ctx);
                TransformationHelper.addToPackage(extensionPkg, target);

                return target;
            }
        };
    }

// ==================== Operation Enumeration Rules ====================

    /**
     * Lazy rule to create _StringOperation enumeration.
     * Used by QueryFilterType for string comparisons.
     */
    @TransformRule(
        name = "CreateStringOperationEnumeration",
        description = "Create _StringOperation enumeration in extension package"
    )
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.type.EnumerationType> createStringOperationEnumeration() {
        return (source, ctx) -> {
            // Check cache first - @Lazy rules need explicit cache management
            hu.blackbelt.judo.meta.psm.type.EnumerationType existing =
                    ctx.getElementResolutionCache().getByRule(source, "CreateStringOperationEnumeration");
            if (existing != null) {
                return existing;
            }

            hu.blackbelt.judo.meta.psm.type.EnumerationType target =
                    ctx.createTarget(hu.blackbelt.judo.meta.psm.type.EnumerationType.class);

            // Add to cache IMMEDIATELY to prevent race conditions during re-entrant calls
            ctx.getElementResolutionCache().addMapping(source, "CreateStringOperationEnumeration", target, false);

            target.setName("_StringOperation");

            // Add members: lessThan, greaterThan, lessOrEqual, greaterOrEqual, equal, notEqual, matches, like
            addEnumMember(ctx, target, "lessThan", 0);
            addEnumMember(ctx, target, "greaterThan", 1);
            addEnumMember(ctx, target, "lessOrEqual", 2);
            addEnumMember(ctx, target, "greaterOrEqual", 3);
            addEnumMember(ctx, target, "equal", 4);
            addEnumMember(ctx, target, "notEqual", 5);
            addEnumMember(ctx, target, "matches", 6);
            addEnumMember(ctx, target, "like", 7);

            // Add to extension package (must be done before setting ID)
            hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg =
                    EsmModelExtensions.getPSMExtensionNamespaceEquivalent(source, ctx);
            TransformationHelper.addToPackage(extensionPkg, target);

            LOG.debug("Created _StringOperation enumeration");

            return target;
        };
    }

    /**
     * Lazy rule to create _NumericOperation enumeration.
     * Used by QueryFilterType for numeric, date, time comparisons.
     */
    @TransformRule(
        name = "CreateNumericOperationEnumeration",
        description = "Create _NumericOperation enumeration in extension package"
    )
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.type.EnumerationType> createNumericOperationEnumeration() {
        return (source, ctx) -> {
            // Check cache first - @Lazy rules need explicit cache management
            hu.blackbelt.judo.meta.psm.type.EnumerationType existing =
                    ctx.getElementResolutionCache().getByRule(source, "CreateNumericOperationEnumeration");
            if (existing != null) {
                return existing;
            }

            hu.blackbelt.judo.meta.psm.type.EnumerationType target =
                    ctx.createTarget(hu.blackbelt.judo.meta.psm.type.EnumerationType.class);

            // Add to cache IMMEDIATELY to prevent race conditions during re-entrant calls
            ctx.getElementResolutionCache().addMapping(source, "CreateNumericOperationEnumeration", target, false);

            target.setName("_NumericOperation");

            // Add members: lessThan, greaterThan, lessOrEqual, greaterOrEqual, equal, notEqual
            addEnumMember(ctx, target, "lessThan", 0);
            addEnumMember(ctx, target, "greaterThan", 1);
            addEnumMember(ctx, target, "lessOrEqual", 2);
            addEnumMember(ctx, target, "greaterOrEqual", 3);
            addEnumMember(ctx, target, "equal", 4);
            addEnumMember(ctx, target, "notEqual", 5);

            // Add to extension package (must be done before setting ID)
            hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg =
                    EsmModelExtensions.getPSMExtensionNamespaceEquivalent(source, ctx);
            TransformationHelper.addToPackage(extensionPkg, target);

            LOG.debug("Created _NumericOperation enumeration");

            return target;
        };
    }

    /**
     * Lazy rule to create _BooleanOperation enumeration.
     * Used by QueryFilterType for boolean comparisons.
     */
    @TransformRule(
        name = "CreateBooleanOperationEnumeration",
        description = "Create _BooleanOperation enumeration in extension package"
    )
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.type.EnumerationType> createBooleanOperationEnumeration() {
        return (source, ctx) -> {
            // Check cache first - @Lazy rules need explicit cache management
            hu.blackbelt.judo.meta.psm.type.EnumerationType existing =
                    ctx.getElementResolutionCache().getByRule(source, "CreateBooleanOperationEnumeration");
            if (existing != null) {
                return existing;
            }

            hu.blackbelt.judo.meta.psm.type.EnumerationType target =
                    ctx.createTarget(hu.blackbelt.judo.meta.psm.type.EnumerationType.class);

            // Add to cache IMMEDIATELY to prevent race conditions during re-entrant calls
            ctx.getElementResolutionCache().addMapping(source, "CreateBooleanOperationEnumeration", target, false);

            target.setName("_BooleanOperation");

            // Add member: equals
            addEnumMember(ctx, target, "equals", 0);

            // Add to extension package (must be done before setting ID)
            hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg =
                    EsmModelExtensions.getPSMExtensionNamespaceEquivalent(source, ctx);
            TransformationHelper.addToPackage(extensionPkg, target);

            LOG.debug("Created _BooleanOperation enumeration");

            return target;
        };
    }

    /**
     * Lazy rule to create _EnumerationOperation enumeration.
     * Used by QueryFilterType for enumeration comparisons.
     */
    @TransformRule(
        name = "CreateEnumerationOperationEnumeration",
        description = "Create _EnumerationOperation enumeration in extension package"
    )
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.type.EnumerationType> createEnumerationOperationEnumeration() {
        return (source, ctx) -> {
            // Check cache first - @Lazy rules need explicit cache management
            hu.blackbelt.judo.meta.psm.type.EnumerationType existing =
                    ctx.getElementResolutionCache().getByRule(source, "CreateEnumerationOperationEnumeration");
            if (existing != null) {
                return existing;
            }

            hu.blackbelt.judo.meta.psm.type.EnumerationType target =
                    ctx.createTarget(hu.blackbelt.judo.meta.psm.type.EnumerationType.class);

            // Add to cache IMMEDIATELY to prevent race conditions during re-entrant calls
            ctx.getElementResolutionCache().addMapping(source, "CreateEnumerationOperationEnumeration", target, false);

            target.setName("_EnumerationOperation");

            // Add members: equals, notEquals
            addEnumMember(ctx, target, "equals", 0);
            addEnumMember(ctx, target, "notEquals", 1);

            // Add to extension package (must be done before setting ID)
            hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg =
                    EsmModelExtensions.getPSMExtensionNamespaceEquivalent(source, ctx);
            TransformationHelper.addToPackage(extensionPkg, target);

            LOG.debug("Created _EnumerationOperation enumeration");

            return target;
        };
    }

    /**
     * Helper method to add enumeration member.
     */
    private void addEnumMember(hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx,
                                hu.blackbelt.judo.meta.psm.type.EnumerationType enumType,
                                String name, int ordinal) {
        hu.blackbelt.judo.meta.psm.type.EnumerationMember member =
                ctx.create(hu.blackbelt.judo.meta.psm.type.EnumerationMember.class);
        member.setName(name);
        member.setOrdinal(ordinal);
        enumType.getMembers().add(member);
    }

    // ==================== Query Filter Type Rules ====================

    /**
     * Lazy rule to create _FilterByXxx type for a Primitive.
     * Creates query customizer types for filtering.
     *
     * This must be @Lazy (not @Primary) because the output is UnmappedTransferObjectType,
     * which should NOT be registered as the "equivalent" of the Primitive.
     * Filter types are triggered by CreateQueryFilterTypesForModel.
     */
    @TransformRule(
        name = CREATE_QUERY_FILTER_TYPE,
        description = "Create _FilterByXxx query filter type for a Primitive"
    )
    @Lazy
    @Greedy
    public TransformFunction<Primitive, hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType> createQueryFilterType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType target =
                    ctx.createTarget(hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType.class);

            target.setName("_FilterBy" + source.getName());
            target.setQueryCustomizer(true);

            // Get model for operation enumeration lookups
            Model model = EsmModelExtensions.getModel(source);

            // Create operator attribute
            hu.blackbelt.judo.meta.psm.service.TransferAttribute operator =
                    ctx.create(hu.blackbelt.judo.meta.psm.service.TransferAttribute.class);
            operator.setName("operator");
            operator.setRequired(true);

            // Set operator data type based on primitive type
            // CustomType is treated as string-like (most custom types are string variants)
            if (source instanceof StringType || source instanceof hu.blackbelt.judo.meta.esm.type.CustomType) {
                operator.setDataType(ctx.executeParentRule("CreateStringOperationEnumeration", model));
            } else if (source instanceof NumericType) {
                operator.setDataType(ctx.executeParentRule("CreateNumericOperationEnumeration", model));
            } else if (source instanceof BooleanType) {
                operator.setDataType(ctx.executeParentRule("CreateBooleanOperationEnumeration", model));
            } else if (source instanceof DateType || source instanceof TimestampType || source instanceof TimeType) {
                operator.setDataType(ctx.executeParentRule("CreateNumericOperationEnumeration", model));
            } else if (source instanceof EnumerationType) {
                operator.setDataType(ctx.executeParentRule("CreateEnumerationOperationEnumeration", model));
            } else {
                LOG.warn("No primitive operation supported for: {}", source.getName());
                return null;
            }
            target.getAttributes().add(operator);

            // Create value attribute
            hu.blackbelt.judo.meta.psm.service.TransferAttribute value =
                    ctx.create(hu.blackbelt.judo.meta.psm.service.TransferAttribute.class);
            value.setName("value");
            value.setRequired(true);

            // Get PSM Primitive using specific rule names to avoid cache conflicts
            // (ctx.equivalent() can return filter type instead of primitive)
            // IMPORTANT: Check MeasuredType BEFORE NumericType since MeasuredType extends NumericType
            hu.blackbelt.judo.meta.psm.type.Primitive psmPrimitive = null;
            if (source instanceof StringType) {
                psmPrimitive = ctx.executeParentRule(CREATE_STRING_TYPE, source);
            } else if (source instanceof hu.blackbelt.judo.meta.esm.measure.MeasuredType) {
                psmPrimitive = ctx.executeParentRule(CREATE_MEASURED_TYPE, source);
            } else if (source instanceof NumericType) {
                psmPrimitive = ctx.executeParentRule(CREATE_NUMERIC_TYPE, source);
            } else if (source instanceof BooleanType) {
                psmPrimitive = ctx.executeParentRule(CREATE_BOOLEAN_TYPE, source);
            } else if (source instanceof DateType) {
                psmPrimitive = ctx.executeParentRule(CREATE_DATE_TYPE, source);
            } else if (source instanceof TimestampType) {
                psmPrimitive = ctx.executeParentRule(CREATE_TIMESTAMP_TYPE, source);
            } else if (source instanceof TimeType) {
                psmPrimitive = ctx.executeParentRule(CREATE_TIME_TYPE, source);
            } else if (source instanceof EnumerationType) {
                psmPrimitive = ctx.executeParentRule(CREATE_ENUMERATION_TYPE, source);
            } else if (source instanceof hu.blackbelt.judo.meta.esm.type.CustomType) {
                psmPrimitive = ctx.executeParentRule(CREATE_CUSTOM_TYPE, source);
            }
            value.setDataType(psmPrimitive);
            target.getAttributes().add(value);

            // Add to extension package (must be done before setting ID)
            hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg =
                    EsmModelExtensions.getPSMExtensionNamespaceEquivalent(model, ctx);
            TransformationHelper.addToPackage(extensionPkg, target);

            // Set ID: (esm/<id>)/QueryFilterType

            LOG.debug("Created QueryFilterType: {}", target.getName());

            return target;
        };
    }

    /**
     * Lazy rule to create _UploadToken type.
     */
    @TransformRule(
        name = "CreateUploadTokenType",
        description = "Create _UploadToken type in extension package"
    )
    @Lazy
    public TransformFunction<Model, hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType> createUploadTokenType() {
        return (source, ctx) -> {
            // Check cache first - @Lazy rules need explicit cache management
            hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType existing =
                    ctx.getElementResolutionCache().getByRule(source, "CreateUploadTokenType");
            if (existing != null) {
                return existing;
            }

            hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType target =
                    ctx.createTarget(hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType.class);

            // Add to cache IMMEDIATELY to prevent race conditions during re-entrant calls
            ctx.getElementResolutionCache().addMapping(source, "CreateUploadTokenType", target, false);

            target.setName("_UploadToken");

            // Create token attribute (use ctx.create() for nested element to get derived ID)
            hu.blackbelt.judo.meta.psm.service.TransferAttribute token =
                    ctx.create(hu.blackbelt.judo.meta.psm.service.TransferAttribute.class);
            token.setName("token");
            token.setRequired(true);
            token.setDataType(ctx.executeParentRule("CreateAutoGeneratedStringType", source));
            target.getAttributes().add(token);

            // Add to extension package (must be done before setting ID)
            hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg =
                    EsmModelExtensions.getPSMExtensionNamespaceEquivalent(source, ctx);
            TransformationHelper.addToPackage(extensionPkg, target);

            LOG.debug("Created UploadTokenType: {}", target.getName());

            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isXMLType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof XMLType;
    }

    public boolean isCustomType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof CustomType;
    }

    public boolean isPasswordType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof PasswordType;
    }

    public boolean isBinaryType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof BinaryType;
    }

    public boolean isStringType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof StringType;
    }

    public boolean isNumericType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Exclude MeasuredType which extends NumericType but has its own rule
        return eObject instanceof NumericType &&
               !(eObject instanceof hu.blackbelt.judo.meta.esm.measure.MeasuredType);
    }

    public boolean isBooleanType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof BooleanType;
    }

    public boolean isDateType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof DateType;
    }

    public boolean isTimestampType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof TimestampType;
    }

    public boolean isTimeType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof TimeType;
    }

    public boolean isEnumerationType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof EnumerationType;
    }

    public boolean isEnumerationMember(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof EnumerationMember;
    }
}
