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

import hu.blackbelt.judo.meta.esm.type.*;
import hu.blackbelt.judo.zeta.annotation.Cached;
import hu.blackbelt.judo.zeta.annotation.ExtensionMethod;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;

import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.*;

/**
 * Extension methods for ESM type elements.
 * Equivalent to operations/esm/type/type.eol operations.
 */
@ExtensionMethod(hu.blackbelt.judo.meta.esm.type.Primitive.class)
public class EsmTypeExtensions {

    public EsmTypeExtensions() {
        // Required by Zeta framework
    }

    /**
     * Get the PSM equivalent for any ESM Primitive type.
     * Uses explicit rule names to avoid cache conflicts with QueryFilterType rules,
     * which also map Primitives but to UnmappedTransferObjectType.
     *
     * @param self the ESM Primitive type
     * @param ctx the transformation context
     * @return the PSM Primitive equivalent
     */
    @Cached
    public static hu.blackbelt.judo.meta.psm.type.Primitive getPSMEquivalent(
            hu.blackbelt.judo.meta.esm.type.Primitive self,
            TransformationContext ctx) {
        // Use explicit rule names to avoid cache conflicts with QueryFilterType
        // (ctx.equivalent() can return filter type instead of primitive)
        // IMPORTANT: Check MeasuredType BEFORE NumericType since MeasuredType extends NumericType
        if (self instanceof StringType) {
            return ctx.executeParentRule(SUFFIX_STRING_TYPE, self);
        } else if (self instanceof hu.blackbelt.judo.meta.esm.measure.MeasuredType) {
            return ctx.executeParentRule(SUFFIX_MEASURED_TYPE, self);
        } else if (self instanceof NumericType) {
            return ctx.executeParentRule(SUFFIX_NUMERIC_TYPE, self);
        } else if (self instanceof BooleanType) {
            return ctx.executeParentRule(SUFFIX_BOOLEAN_TYPE, self);
        } else if (self instanceof DateType) {
            return ctx.executeParentRule(SUFFIX_DATE_TYPE, self);
        } else if (self instanceof TimestampType) {
            return ctx.executeParentRule(SUFFIX_TIMESTAMP_TYPE, self);
        } else if (self instanceof TimeType) {
            return ctx.executeParentRule(SUFFIX_TIME_TYPE, self);
        } else if (self instanceof EnumerationType) {
            return ctx.executeParentRule(SUFFIX_ENUMERATION_TYPE, self);
        } else if (self instanceof CustomType) {
            return ctx.executeParentRule(SUFFIX_CUSTOM_TYPE, self);
        } else if (self instanceof PasswordType) {
            return ctx.executeParentRule(SUFFIX_PASSWORD_TYPE, self);
        } else if (self instanceof BinaryType) {
            return ctx.executeParentRule(SUFFIX_BINARY_TYPE, self);
        } else if (self instanceof XMLType) {
            return ctx.executeParentRule(SUFFIX_XML_TYPE, self);
        }
        // Fallback - should not happen if all types are covered
        return ctx.equivalent(self, hu.blackbelt.judo.meta.psm.type.Primitive.class);
    }

    /**
     * Convert ESM DurationType to PSM DurationType.
     *
     * @param esmDuration the ESM DurationType enum value
     * @return the corresponding PSM DurationType enum value
     */
    public static hu.blackbelt.judo.meta.psm.measure.DurationType convertDurationType(
            hu.blackbelt.judo.meta.esm.measure.DurationType esmDuration) {
        if (esmDuration == null) {
            return null;
        }

        switch (esmDuration) {
            case NANOSECOND:
                return hu.blackbelt.judo.meta.psm.measure.DurationType.NANOSECOND;
            case MICROSECOND:
                return hu.blackbelt.judo.meta.psm.measure.DurationType.MICROSECOND;
            case MILLISECOND:
                return hu.blackbelt.judo.meta.psm.measure.DurationType.MILLISECOND;
            case SECOND:
                return hu.blackbelt.judo.meta.psm.measure.DurationType.SECOND;
            case MINUTE:
                return hu.blackbelt.judo.meta.psm.measure.DurationType.MINUTE;
            case HOUR:
                return hu.blackbelt.judo.meta.psm.measure.DurationType.HOUR;
            case DAY:
                return hu.blackbelt.judo.meta.psm.measure.DurationType.DAY;
            case WEEK:
                return hu.blackbelt.judo.meta.psm.measure.DurationType.WEEK;
            default:
                throw new IllegalArgumentException("Unknown DurationType: " + esmDuration);
        }
    }
}
