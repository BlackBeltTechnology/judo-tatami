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
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateXMLType
     *     transform s: ESM!XMLType
     *     to t: JUDOPSM!XMLType
     *     extends CreateNamespaceElement {
     *       t.setId("(esm/" + s.getId() + ")/XMLType");
     *       t.xmlNameSpace = s.xmlNameSpace;
     *       t.xmlElement = s.xmlElement;
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_XML_TYPE,
        description = "Transform ESM XMLType to PSM XMLType"
    )
    @Transform(type = XMLType.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isXMLType")
    public TransformFunction<XMLType, hu.blackbelt.judo.meta.psm.type.XMLType> createXMLType() {
        return (source, ctx) -> {
            // Create target with automatic ID generation: (esm/<source-id>)/XMLType
            hu.blackbelt.judo.meta.psm.type.XMLType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.XMLType.class);

            // Set type-specific properties
            target.setXmlNamespace(source.getXmlNamespace());
            target.setXmlElement(source.getXmlElement());

            LOG.debug("Created XMLType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM CustomType to PSM CustomType.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateCustomType
     *     transform s: ESM!CustomType
     *     to t: JUDOPSM!CustomType
     *     extends CreateNamespaceElement {
     *       t.setId("(esm/" + s.getId() + ")/CustomType");
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_CUSTOM_TYPE,
        description = "Transform ESM CustomType to PSM CustomType"
    )
    @Transform(type = CustomType.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isCustomType")
    public TransformFunction<CustomType, hu.blackbelt.judo.meta.psm.type.CustomType> createCustomType() {
        return (source, ctx) -> {
            // Create target with automatic ID generation: (esm/<source-id>)/CustomType
            hu.blackbelt.judo.meta.psm.type.CustomType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.CustomType.class);

            LOG.debug("Created CustomType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM PasswordType to PSM PasswordType.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreatePasswordType
     *     transform s: ESM!PasswordType
     *     to t: JUDOPSM!PasswordType
     *     extends CreateNamespaceElement {
     *       t.setId("(esm/" + s.getId() + ")/PasswordType");
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_PASSWORD_TYPE,
        description = "Transform ESM PasswordType to PSM PasswordType"
    )
    @Transform(type = PasswordType.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isPasswordType")
    public TransformFunction<PasswordType, hu.blackbelt.judo.meta.psm.type.PasswordType> createPasswordType() {
        return (source, ctx) -> {
            // Create target with automatic ID generation: (esm/<source-id>)/PasswordType
            hu.blackbelt.judo.meta.psm.type.PasswordType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.PasswordType.class);

            LOG.debug("Created PasswordType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM BinaryType to PSM BinaryType.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateBinaryType
     *     transform s: ESM!BinaryType
     *     to t: JUDOPSM!BinaryType
     *     extends CreateNamespaceElement {
     *       t.setId("(esm/" + s.getId() + ")/BinaryType");
     *       t.maxFileSize = s.maxFileSize;
     *       t.mimeTypes = s.mimeTypes.collect(m | m.type + "/" + m.subType);
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_BINARY_TYPE,
        description = "Transform ESM BinaryType to PSM BinaryType"
    )
    @Transform(type = BinaryType.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isBinaryType")
    public TransformFunction<BinaryType, hu.blackbelt.judo.meta.psm.type.BinaryType> createBinaryType() {
        return (source, ctx) -> {
            // Create target with automatic ID generation: (esm/<source-id>)/BinaryType
            hu.blackbelt.judo.meta.psm.type.BinaryType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.BinaryType.class);

            // Set type-specific properties
            target.setMaxFileSize(source.getMaxFileSize());

            // Convert MIME types
            for (hu.blackbelt.judo.meta.esm.namespace.MimeType mimeType : source.getMimeTypes()) {
                target.getMimeTypes().add(mimeType.getType() + "/" + mimeType.getSubType());
            }

            LOG.debug("Created BinaryType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM StringType to PSM StringType.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateStringType
     *     transform s: ESM!StringType
     *     to t: JUDOPSM!StringType
     *     extends CreateNamespaceElement {
     *       t.setId("(esm/" + s.getId() + ")/StringType");
     *       t.maxLength = s.maxLength;
     *       t.regExp = s.regExp;
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_STRING_TYPE,
        description = "Transform ESM StringType to PSM StringType"
    )
    @Transform(type = StringType.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isStringType")
    public TransformFunction<StringType, hu.blackbelt.judo.meta.psm.type.StringType> createStringType() {
        return (source, ctx) -> {
            // Create target with automatic ID generation: (esm/<source-id>)/StringType
            hu.blackbelt.judo.meta.psm.type.StringType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.StringType.class);

            // Set type-specific properties
            target.setMaxLength(source.getMaxLength());
            target.setRegExp(source.getRegExp());

            LOG.debug("Created StringType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM NumericType to PSM NumericType.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateNumericType
     *     transform s: ESM!NumericType
     *     to t: JUDOPSM!NumericType
     *     extends CreateNamespaceElement {
     *       t.setId("(esm/" + s.getId() + ")/NumericType");
     *       t.precision = s.precision;
     *       t.scale = s.scale;
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_NUMERIC_TYPE,
        description = "Transform ESM NumericType to PSM NumericType"
    )
    @Transform(type = NumericType.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isNumericType")
    public TransformFunction<NumericType, hu.blackbelt.judo.meta.psm.type.NumericType> createNumericType() {
        return (source, ctx) -> {
            // Create target with automatic ID generation: (esm/<source-id>)/NumericType
            hu.blackbelt.judo.meta.psm.type.NumericType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.NumericType.class);

            // Set type-specific properties
            target.setPrecision(source.getPrecision());
            target.setScale(source.getScale());

            LOG.debug("Created NumericType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM BooleanType to PSM BooleanType.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateBooleanType
     *     transform s: ESM!BooleanType
     *     to t: JUDOPSM!BooleanType
     *     extends CreateNamespaceElement {
     *       t.setId("(esm/" + s.getId() + ")/BooleanType");
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_BOOLEAN_TYPE,
        description = "Transform ESM BooleanType to PSM BooleanType"
    )
    @Transform(type = BooleanType.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isBooleanType")
    public TransformFunction<BooleanType, hu.blackbelt.judo.meta.psm.type.BooleanType> createBooleanType() {
        return (source, ctx) -> {
            // Create target with automatic ID generation: (esm/<source-id>)/BooleanType
            hu.blackbelt.judo.meta.psm.type.BooleanType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.BooleanType.class);

            LOG.debug("Created BooleanType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM DateType to PSM DateType.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateDateType
     *     transform s: ESM!DateType
     *     to t: JUDOPSM!DateType
     *     extends CreateNamespaceElement {
     *       t.setId("(esm/" + s.getId() + ")/DateType");
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_DATE_TYPE,
        description = "Transform ESM DateType to PSM DateType"
    )
    @Transform(type = DateType.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isDateType")
    public TransformFunction<DateType, hu.blackbelt.judo.meta.psm.type.DateType> createDateType() {
        return (source, ctx) -> {
            // Create target with automatic ID generation: (esm/<source-id>)/DateType
            hu.blackbelt.judo.meta.psm.type.DateType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.DateType.class);

            LOG.debug("Created DateType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM TimestampType to PSM TimestampType.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateTimestampType
     *     transform s: ESM!TimestampType
     *     to t: JUDOPSM!TimestampType
     *     extends CreateNamespaceElement {
     *       t.setId("(esm/" + s.getId() + ")/TimestampType");
     *       // baseUnit conversion via switch
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_TIMESTAMP_TYPE,
        description = "Transform ESM TimestampType to PSM TimestampType"
    )
    @Transform(type = TimestampType.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isTimestampType")
    public TransformFunction<TimestampType, hu.blackbelt.judo.meta.psm.type.TimestampType> createTimestampType() {
        return (source, ctx) -> {
            // Create target with automatic ID generation: (esm/<source-id>)/TimestampType
            hu.blackbelt.judo.meta.psm.type.TimestampType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.TimestampType.class);

            // Set type-specific properties
            target.setBaseUnit(EsmTypeExtensions.convertDurationType(source.getBaseUnit()));

            LOG.debug("Created TimestampType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM TimeType to PSM TimeType.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateTimeType
     *     transform s: ESM!TimeType
     *     to t: JUDOPSM!TimeType
     *     extends CreateNamespaceElement {
     *       t.setId("(esm/" + s.getId() + ")/TimeType");
     *       // baseUnit conversion via switch
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_TIME_TYPE,
        description = "Transform ESM TimeType to PSM TimeType"
    )
    @Transform(type = TimeType.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isTimeType")
    public TransformFunction<TimeType, hu.blackbelt.judo.meta.psm.type.TimeType> createTimeType() {
        return (source, ctx) -> {
            // Create target with automatic ID generation: (esm/<source-id>)/TimeType
            hu.blackbelt.judo.meta.psm.type.TimeType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.TimeType.class);

            // Set type-specific properties
            target.setBaseUnit(EsmTypeExtensions.convertDurationType(source.getBaseUnit()));

            LOG.debug("Created TimeType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM EnumerationType to PSM EnumerationType.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateEnumerationType
     *     transform s: ESM!EnumerationType
     *     to t: JUDOPSM!EnumerationType
     *     extends CreateNamespaceElement {
     *       t.setId("(esm/" + s.getId() + ")/EnumerationType");
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_ENUMERATION_TYPE,
        description = "Transform ESM EnumerationType to PSM EnumerationType"
    )
    @Transform(type = EnumerationType.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isEnumerationType")
    public TransformFunction<EnumerationType, hu.blackbelt.judo.meta.psm.type.EnumerationType> createEnumerationType() {
        return (source, ctx) -> {
            // Create target with automatic ID generation: (esm/<source-id>)/EnumerationType
            hu.blackbelt.judo.meta.psm.type.EnumerationType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.EnumerationType.class);

            LOG.debug("Created EnumerationType: {}", target.getName());

            return target;
        };
    }

    /**
     * Transform ESM EnumerationMember to PSM EnumerationMember.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateEnumerationMember
     *     transform s: ESM!EnumerationMember
     *     to t: JUDOPSM!EnumerationMember
     *     extends CreateNamedElement {
     *       t.setId("(esm/" + s.getId() + ")/EnumerationMember");
     *       s.eContainer.equivalent("CreateEnumerationType").members.add(t);
     *       t.ordinal = s.ordinal;
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_ENUMERATION_MEMBER,
        description = "Transform ESM EnumerationMember to PSM EnumerationMember"
    )
    @Transform(type = EnumerationMember.class)
    @Extends(CREATE_NAMED_ELEMENT)
    @Guard(method = "isEnumerationMember")
    public TransformFunction<EnumerationMember, hu.blackbelt.judo.meta.psm.type.EnumerationMember> createEnumerationMember() {
        return (source, ctx) -> {
            // Create target with automatic ID generation: (esm/<source-id>)/EnumerationMember
            hu.blackbelt.judo.meta.psm.type.EnumerationMember target =
                    createForNamedElement(source, ctx, hu.blackbelt.judo.meta.psm.type.EnumerationMember.class);

            // Set type-specific properties
            target.setOrdinal(source.getOrdinal());

            // Add to parent enumeration type (ETL: s.eContainer.equivalent("CreateEnumerationType").members.add(t))
            // ZETA: Use named equivalent instead of type-based for explicit rule resolution
            EnumerationType esmEnumType = (EnumerationType) source.eContainer();
            hu.blackbelt.judo.meta.psm.type.EnumerationType psmEnumType =
                    ctx.equivalent(esmEnumType, SUFFIX_ENUMERATION_TYPE);
            psmEnumType.getMembers().add(target);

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
                // Override XMI ID: ctx.createTarget() uses "CreateAutoGeneratedBooleanType", ETL uses "AutoGeneratedBooleanType"
                TransformationHelper.setElementId(target, source, SUFFIX_AUTO_BOOLEAN_TYPE, ctx);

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
                // Override XMI ID: ctx.createTarget() uses "CreateAutoGeneratedIntegerType", ETL uses "AutoGeneratedIntegerType"
                TransformationHelper.setElementId(target, source, SUFFIX_AUTO_INTEGER_TYPE, ctx);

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
                // Override XMI ID: ctx.createTarget() uses "CreateAutoGeneratedLongType", ETL uses "AutoGeneratedLongType"
                TransformationHelper.setElementId(target, source, SUFFIX_AUTO_LONG_TYPE, ctx);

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
                // Override XMI ID: ctx.createTarget() uses "CreateAutoGeneratedStringType", ETL uses "AutoGeneratedStringType"
                TransformationHelper.setElementId(target, source, SUFFIX_AUTO_STRING_TYPE, ctx);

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
                    ctx.create(hu.blackbelt.judo.meta.psm.type.EnumerationType.class);
            // Set ETL-compatible XMI ID: (esm/<model_id>)/StringOperationEnumeration (NOT CreateStringOperationEnumeration)
            TransformationHelper.setElementId(target, source, SUFFIX_STRING_OPERATION_ENUMERATION, ctx);

            // Add to cache IMMEDIATELY to prevent race conditions during re-entrant calls
            ctx.getElementResolutionCache().addMapping(source, "CreateStringOperationEnumeration", target, false);

            target.setName("_StringOperation");

            // Add members with ETL-compatible XMI IDs
            addEnumMember(ctx, source, target, "lessThan", 0, SUFFIX_STRING_OPERATION_ENUMERATION);
            addEnumMember(ctx, source, target, "greaterThan", 1, SUFFIX_STRING_OPERATION_ENUMERATION);
            addEnumMember(ctx, source, target, "lessOrEqual", 2, SUFFIX_STRING_OPERATION_ENUMERATION);
            addEnumMember(ctx, source, target, "greaterOrEqual", 3, SUFFIX_STRING_OPERATION_ENUMERATION);
            addEnumMember(ctx, source, target, "equal", 4, SUFFIX_STRING_OPERATION_ENUMERATION);
            addEnumMember(ctx, source, target, "notEqual", 5, SUFFIX_STRING_OPERATION_ENUMERATION);
            addEnumMember(ctx, source, target, "matches", 6, SUFFIX_STRING_OPERATION_ENUMERATION);
            addEnumMember(ctx, source, target, "like", 7, SUFFIX_STRING_OPERATION_ENUMERATION);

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
                    ctx.create(hu.blackbelt.judo.meta.psm.type.EnumerationType.class);
            // Set ETL-compatible XMI ID: (esm/<model_id>)/NumericOperationEnumeration (NOT CreateNumericOperationEnumeration)
            TransformationHelper.setElementId(target, source, SUFFIX_NUMERIC_OPERATION_ENUMERATION, ctx);

            // Add to cache IMMEDIATELY to prevent race conditions during re-entrant calls
            ctx.getElementResolutionCache().addMapping(source, "CreateNumericOperationEnumeration", target, false);

            target.setName("_NumericOperation");

            // Add members with ETL-compatible XMI IDs
            addEnumMember(ctx, source, target, "lessThan", 0, SUFFIX_NUMERIC_OPERATION_ENUMERATION);
            addEnumMember(ctx, source, target, "greaterThan", 1, SUFFIX_NUMERIC_OPERATION_ENUMERATION);
            addEnumMember(ctx, source, target, "lessOrEqual", 2, SUFFIX_NUMERIC_OPERATION_ENUMERATION);
            addEnumMember(ctx, source, target, "greaterOrEqual", 3, SUFFIX_NUMERIC_OPERATION_ENUMERATION);
            addEnumMember(ctx, source, target, "equal", 4, SUFFIX_NUMERIC_OPERATION_ENUMERATION);
            addEnumMember(ctx, source, target, "notEqual", 5, SUFFIX_NUMERIC_OPERATION_ENUMERATION);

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
                    ctx.create(hu.blackbelt.judo.meta.psm.type.EnumerationType.class);
            // Set ETL-compatible XMI ID: (esm/<model_id>)/BooleanOperationEnumeration (NOT CreateBooleanOperationEnumeration)
            TransformationHelper.setElementId(target, source, SUFFIX_BOOLEAN_OPERATION_ENUMERATION, ctx);

            // Add to cache IMMEDIATELY to prevent race conditions during re-entrant calls
            ctx.getElementResolutionCache().addMapping(source, "CreateBooleanOperationEnumeration", target, false);

            target.setName("_BooleanOperation");

            // Add member with ETL-compatible XMI ID
            addEnumMember(ctx, source, target, "equals", 0, SUFFIX_BOOLEAN_OPERATION_ENUMERATION);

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
                    ctx.create(hu.blackbelt.judo.meta.psm.type.EnumerationType.class);
            // Set ETL-compatible XMI ID: (esm/<model_id>)/EnumerationOperationEnumeration (NOT CreateEnumerationOperationEnumeration)
            TransformationHelper.setElementId(target, source, SUFFIX_ENUMERATION_OPERATION_ENUMERATION, ctx);

            // Add to cache IMMEDIATELY to prevent race conditions during re-entrant calls
            ctx.getElementResolutionCache().addMapping(source, "CreateEnumerationOperationEnumeration", target, false);

            target.setName("_EnumerationOperation");

            // Add members with ETL-compatible XMI IDs
            addEnumMember(ctx, source, target, "equals", 0, SUFFIX_ENUMERATION_OPERATION_ENUMERATION);
            addEnumMember(ctx, source, target, "notEquals", 1, SUFFIX_ENUMERATION_OPERATION_ENUMERATION);

            // Add to extension package (must be done before setting ID)
            hu.blackbelt.judo.meta.psm.namespace.Package extensionPkg =
                    EsmModelExtensions.getPSMExtensionNamespaceEquivalent(source, ctx);
            TransformationHelper.addToPackage(extensionPkg, target);

            LOG.debug("Created _EnumerationOperation enumeration");

            return target;
        };
    }

    /**
     * Helper method to add enumeration member with ETL-compatible XMI ID.
     * @param ctx transformation context
     * @param source the source ESM Model for ID generation
     * @param enumType the target enumeration type
     * @param name the member name (e.g., "lessThan")
     * @param ordinal the ordinal value
     * @param enumSuffix the enumeration rule suffix (e.g., "StringOperationEnumeration")
     */
    private void addEnumMember(hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx,
                                EObject source,
                                hu.blackbelt.judo.meta.psm.type.EnumerationType enumType,
                                String name, int ordinal, String enumSuffix) {
        hu.blackbelt.judo.meta.psm.type.EnumerationMember member =
                ctx.create(hu.blackbelt.judo.meta.psm.type.EnumerationMember.class);
        // Set ETL-compatible XMI ID: (esm/<model_id>)/<EnumSuffix>/<MemberName>
        // Member name should be PascalCase (e.g., LessThan, GreaterOrEqual)
        String pascalName = name.substring(0, 1).toUpperCase() + name.substring(1);
        String memberId = "(esm/" + TransformationHelper.getEsmId(source) + ")/" + enumSuffix + "/" + pascalName;
        ctx.setElementId(member, memberId);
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
                    ctx.create(hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType.class);
            // Set ETL-compatible XMI ID: (esm/<primitive_id>)/QueryFilterType (NOT CreateQueryFilterType)
            String sourceId = TransformationHelper.getEsmId(source);
            ctx.setElementId(target, "(esm/" + sourceId + ")/QueryFilterType");

            target.setName("_FilterBy" + source.getName());
            target.setQueryCustomizer(true);

            // Get model for operation enumeration lookups
            Model model = EsmModelExtensions.getModel(source);

            // Create operator attribute with ETL-compatible XMI ID
            hu.blackbelt.judo.meta.psm.service.TransferAttribute operator =
                    ctx.create(hu.blackbelt.judo.meta.psm.service.TransferAttribute.class);
            // Set XMI ID: (esm/<primitive_id>)/QueryFilterType/Operator
            ctx.setElementId(operator, "(esm/" + sourceId + ")/QueryFilterType/Operator");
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

            // Create value attribute with ETL-compatible XMI ID
            hu.blackbelt.judo.meta.psm.service.TransferAttribute value =
                    ctx.create(hu.blackbelt.judo.meta.psm.service.TransferAttribute.class);
            // Set XMI ID: (esm/<primitive_id>)/QueryFilterType/Value
            ctx.setElementId(value, "(esm/" + sourceId + ")/QueryFilterType/Value");
            value.setName("value");
            value.setRequired(true);

            // Get PSM Primitive using specific rule names to avoid cache conflicts
            // (ctx.equivalent() can return filter type instead of primitive)
            // IMPORTANT: Check MeasuredType BEFORE NumericType since MeasuredType extends NumericType
            hu.blackbelt.judo.meta.psm.type.Primitive psmPrimitive = null;
            if (source instanceof StringType) {
                psmPrimitive = ctx.executeParentRule(SUFFIX_STRING_TYPE, source);
            } else if (source instanceof hu.blackbelt.judo.meta.esm.measure.MeasuredType) {
                psmPrimitive = ctx.executeParentRule(SUFFIX_MEASURED_TYPE, source);
            } else if (source instanceof NumericType) {
                psmPrimitive = ctx.executeParentRule(SUFFIX_NUMERIC_TYPE, source);
            } else if (source instanceof BooleanType) {
                psmPrimitive = ctx.executeParentRule(SUFFIX_BOOLEAN_TYPE, source);
            } else if (source instanceof DateType) {
                psmPrimitive = ctx.executeParentRule(SUFFIX_DATE_TYPE, source);
            } else if (source instanceof TimestampType) {
                psmPrimitive = ctx.executeParentRule(SUFFIX_TIMESTAMP_TYPE, source);
            } else if (source instanceof TimeType) {
                psmPrimitive = ctx.executeParentRule(SUFFIX_TIME_TYPE, source);
            } else if (source instanceof EnumerationType) {
                psmPrimitive = ctx.executeParentRule(SUFFIX_ENUMERATION_TYPE, source);
            } else if (source instanceof hu.blackbelt.judo.meta.esm.type.CustomType) {
                psmPrimitive = ctx.executeParentRule(SUFFIX_CUSTOM_TYPE, source);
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
                    ctx.create(hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType.class);
            // Set ETL-compatible XMI ID: (esm/<model_id>)/UploadTokenType (NOT CreateUploadTokenType)
            String sourceId = TransformationHelper.getEsmId(source);
            ctx.setElementId(target, "(esm/" + sourceId + ")/UploadTokenType");

            // Add to cache IMMEDIATELY to prevent race conditions during re-entrant calls
            ctx.getElementResolutionCache().addMapping(source, "CreateUploadTokenType", target, false);

            target.setName("_UploadToken");

            // Create token attribute with ETL-compatible XMI ID
            hu.blackbelt.judo.meta.psm.service.TransferAttribute token =
                    ctx.create(hu.blackbelt.judo.meta.psm.service.TransferAttribute.class);
            // Set XMI ID: (esm/<model_id>)/UploadTokenType/token
            ctx.setElementId(token, "(esm/" + sourceId + ")/UploadTokenType/token");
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
