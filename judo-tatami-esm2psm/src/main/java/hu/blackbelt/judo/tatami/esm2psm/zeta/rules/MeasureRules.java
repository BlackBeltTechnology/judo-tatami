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

import hu.blackbelt.judo.meta.esm.measure.DurationUnit;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.measure.MeasureDefinitionTerm;
import hu.blackbelt.judo.meta.esm.measure.MeasuredType;
import hu.blackbelt.judo.meta.esm.measure.Unit;
import hu.blackbelt.judo.meta.psm.measure.DerivedMeasure;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmTypeExtensions;
import hu.blackbelt.judo.zeta.annotation.*;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.*;
import static hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper.*;

/**
 * Zeta transformation rules for ESM measure elements (Measure, Unit, MeasuredType).
 *
 * <p>ETL Source: transformations/psm/modules/measure/measure.etl</p>
 */
@TransformationContext(
    source = Measure.class,
    target = hu.blackbelt.judo.meta.psm.measure.Measure.class
)
public class MeasureRules {

    private static final Logger LOG = LoggerFactory.getLogger(MeasureRules.class);

    public MeasureRules() {
        // Required by Zeta framework
    }

    // ==================== Measure Rules ====================

    /**
     * Transform ESM Measure (non-derived) to PSM Measure.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateMeasure
     *     transform s: ESM!Measure
     *     to t: JUDOPSM!Measure
     *     extends CreateNamespaceElement {
     *         guard: s.terms.isEmpty()
     *         t.setId("(esm/" + s.getId() + ")/Measure");
     *         t.symbol = s.symbol;
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_MEASURE,
        description = "Transform ESM Measure to PSM Measure"
    )
    @Transform(type = Measure.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isNonDerivedMeasure")
    public TransformFunction<Measure, hu.blackbelt.judo.meta.psm.measure.Measure> createMeasure() {
        return (source, ctx) -> {
            // Create target, set name/docs, add to parent namespace
            hu.blackbelt.judo.meta.psm.measure.Measure target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.measure.Measure.class);

            // Set measure-specific properties
            target.setSymbol(source.getSymbol());

            LOG.debug("Created Measure: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for non-derived measure.
     */
    public boolean isNonDerivedMeasure(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Measure)) {
            return false;
        }
        Measure measure = (Measure) eObject;
        return measure.getTerms().isEmpty();
    }

    /**
     * Transform ESM Measure (derived) to PSM DerivedMeasure.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateDerivedMeasure
     *     transform s: ESM!Measure
     *     to t: JUDOPSM!DerivedMeasure
     *     extends CreateNamespaceElement {
     *         guard: not s.terms.isEmpty()
     *         t.setId("(esm/" + s.getId() + ")/DerivedMeasure");
     *         t.symbol = s.symbol;
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_DERIVED_MEASURE,
        description = "Transform ESM derived Measure to PSM DerivedMeasure"
    )
    @Transform(type = Measure.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isDerivedMeasure")
    public TransformFunction<Measure, DerivedMeasure> createDerivedMeasure() {
        return (source, ctx) -> {
            // Create target, set name/docs, add to parent namespace
            DerivedMeasure target =
                    createForNamespaceElement(source, ctx, DerivedMeasure.class);

            // Set measure-specific properties
            target.setSymbol(source.getSymbol());

            LOG.debug("Created DerivedMeasure: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for derived measure.
     */
    public boolean isDerivedMeasure(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Measure)) {
            return false;
        }
        Measure measure = (Measure) eObject;
        return !measure.getTerms().isEmpty();
    }

    // ==================== Unit Rules ====================

    /**
     * Transform ESM Unit to PSM Unit.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateUnit
     *     transform s: ESM!Unit
     *     to t: JUDOPSM!Unit
     *     extends CreateNamedElement {
     *       t.setId("(esm/" + s.getId() + ")/Unit");
     *       t.symbol = s.symbol;
     *       t.rateDividend = s.rateDividend;
     *       t.rateDivisor = s.rateDivisor;
     *       s.eContainer.getPSMEquivalent().units.add(t);
     * }
     * </pre>
     */
    @TransformRule(
        name = SUFFIX_UNIT,
        description = "Transform ESM Unit to PSM Unit"
    )
    @Transform(type = Unit.class)
    @Extends(CREATE_NAMED_ELEMENT)
    @Guard(method = "isBasicUnit")
    public TransformFunction<Unit, hu.blackbelt.judo.meta.psm.measure.Unit> createUnit() {
        return (source, ctx) -> {
            // Create target, set name/docs (NamedElement)
            hu.blackbelt.judo.meta.psm.measure.Unit target =
                    createForNamedElement(source, ctx, hu.blackbelt.judo.meta.psm.measure.Unit.class);

            // Set unit-specific properties
            target.setSymbol(source.getSymbol());
            target.setRateDividend(source.getRateDividend());
            target.setRateDivisor(source.getRateDivisor());

            // Add to parent measure (ETL: s.eContainer.getPSMEquivalent().units.add(t))
            // ZETA: Use named equivalent based on whether parent is derived or non-derived measure
            EObject container = source.eContainer();
            if (container instanceof Measure) {
                Measure esmMeasure = (Measure) container;
                hu.blackbelt.judo.meta.psm.measure.Measure psmMeasure = esmMeasure.getTerms().isEmpty()
                        ? ctx.equivalent(esmMeasure, SUFFIX_MEASURE)
                        : ctx.equivalent(esmMeasure, SUFFIX_DERIVED_MEASURE);
                if (psmMeasure != null) {
                    psmMeasure.getUnits().add(target);
                }
            }

            LOG.debug("Created Unit: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for basic (non-duration) unit.
     */
    public boolean isBasicUnit(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof Unit && !(eObject instanceof DurationUnit);
    }

    /**
     * Transform ESM DurationUnit to PSM DurationUnit.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateDurationUnit
     *     transform s: ESM!DurationUnit
     *     to t: JUDOPSM!DurationUnit
     *     extends CreateUnit {
     *         t.setId("(esm/" + s.getId() + ")/DurationUnit");
     *         // unitType conversion via switch
     * }
     * </pre>
     *
     * <p>Note: Logic inlined from CreateUnit - sets name, documentation, symbol,
     * rateDividend, rateDivisor, and adds to parent measure.</p>
     */
    @TransformRule(
        name = SUFFIX_DURATION_UNIT,
        description = "Transform ESM DurationUnit to PSM DurationUnit"
    )
    @Transform(type = DurationUnit.class)
    @Extends(CREATE_NAMED_ELEMENT)
    @Guard(method = "isDurationUnit")
    public TransformFunction<DurationUnit, hu.blackbelt.judo.meta.psm.measure.DurationUnit> createDurationUnit() {
        return (source, ctx) -> {
            // Create target, set name/docs (NamedElement)
            hu.blackbelt.judo.meta.psm.measure.DurationUnit target =
                    createForNamedElement(source, ctx, hu.blackbelt.judo.meta.psm.measure.DurationUnit.class);

            // Inline CreateUnit logic: set unit properties
            target.setSymbol(source.getSymbol());
            target.setRateDividend(source.getRateDividend());
            target.setRateDivisor(source.getRateDivisor());

            // Inline CreateUnit logic: add to parent measure
            // ZETA: Use named equivalent based on whether parent is derived or non-derived measure
            EObject container = source.eContainer();
            if (container instanceof Measure) {
                Measure esmMeasure = (Measure) container;
                hu.blackbelt.judo.meta.psm.measure.Measure psmMeasure = esmMeasure.getTerms().isEmpty()
                        ? ctx.equivalent(esmMeasure, SUFFIX_MEASURE)
                        : ctx.equivalent(esmMeasure, SUFFIX_DERIVED_MEASURE);
                if (psmMeasure != null) {
                    psmMeasure.getUnits().add(target);
                }
            }

            // Set DurationUnit-specific property
            target.setUnitType(EsmTypeExtensions.convertDurationType(source.getUnitType()));

            LOG.debug("Created DurationUnit: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for duration unit.
     */
    public boolean isDurationUnit(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof DurationUnit;
    }

    // ==================== MeasureDefinitionTerm Rules ====================

    /**
     * Transform ESM MeasureDefinitionTerm to PSM MeasureDefinitionTerm.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateMeasureDefinitionTerm
     *     transform s: ESM!MeasureDefinitionTerm
     *     to t: JUDOPSM!MeasureDefinitionTerm {
     *       t.setId("(esm/" + s.getId() + ")/MeasureDefinitionTerm");
     *       t.exponent = s.exponent;
     *       t.unit = s.unit.getPSMEquivalent();
     *       s.eContainer.getPSMEquivalent().terms.add(t);
     * }
     * </pre>
     *
     * <p>Note: Does not extend any parent rule.</p>
     */
    @TransformRule(
        name = SUFFIX_MEASURE_DEFINITION_TERM,
        description = "Transform ESM MeasureDefinitionTerm to PSM MeasureDefinitionTerm"
    )
    @Transform(type = MeasureDefinitionTerm.class)
    @Guard(method = "isMeasureDefinitionTerm")
    public TransformFunction<MeasureDefinitionTerm, hu.blackbelt.judo.meta.psm.measure.MeasureDefinitionTerm> createMeasureDefinitionTerm() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.measure.MeasureDefinitionTerm target =
                    ctx.createTarget(hu.blackbelt.judo.meta.psm.measure.MeasureDefinitionTerm.class);

            target.setExponent(source.getExponent());

            // Set unit reference (ETL: t.unit = s.unit.getPSMEquivalent())
            // ZETA: Use named equivalent for explicit rule resolution
            if (source.getUnit() != null) {
                // Note: Unit could be DurationUnit - need to check type
                hu.blackbelt.judo.meta.psm.measure.Unit psmUnit = source.getUnit() instanceof DurationUnit
                        ? ctx.equivalent(source.getUnit(), SUFFIX_DURATION_UNIT)
                        : ctx.equivalent(source.getUnit(), SUFFIX_UNIT);
                target.setUnit(psmUnit);
            }

            // Add to parent measure (ETL: s.eContainer.getPSMEquivalent().terms.add(t))
            // ZETA: MeasureDefinitionTerm only exists on DerivedMeasure, so use SUFFIX_DERIVED_MEASURE
            EObject container = source.eContainer();
            if (container instanceof Measure) {
                Measure esmMeasure = (Measure) container;
                hu.blackbelt.judo.meta.psm.measure.Measure psmMeasure =
                        ctx.equivalent(esmMeasure, SUFFIX_DERIVED_MEASURE);
                if (psmMeasure instanceof DerivedMeasure) {
                    ((DerivedMeasure) psmMeasure).getTerms().add(target);
                }
            }

            LOG.debug("Created MeasureDefinitionTerm: {}", target);

            return target;
        };
    }

    /**
     * Guard for MeasureDefinitionTerm.
     */
    public boolean isMeasureDefinitionTerm(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof MeasureDefinitionTerm;
    }

    // ==================== MeasuredType Rules ====================

    /**
     * Transform ESM MeasuredType to PSM MeasuredType.
     *
     * <p>ETL equivalent:</p>
     * <pre>
     * rule CreateMeasuredType
     *     transform s: ESM!MeasuredType
     *     to t: JUDOPSM!MeasuredType
     *     extends CreateNumericType {
     *       t.setId("(esm/" + s.getId() + ")/MeasuredType");
     *       t.storeUnit = s.storeUnit.getPSMEquivalent();
     * }
     * </pre>
     *
     * <p>Note: Logic inlined from CreateNumericType - sets name, documentation,
     * adds to parent namespace, and sets precision and scale.</p>
     */
    @TransformRule(
        name = SUFFIX_MEASURED_TYPE,
        description = "Transform ESM MeasuredType to PSM MeasuredType"
    )
    @Transform(type = MeasuredType.class)
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Guard(method = "isMeasuredType")
    public TransformFunction<MeasuredType, hu.blackbelt.judo.meta.psm.measure.MeasuredType> createMeasuredType() {
        return (source, ctx) -> {
            // Create target, set name/docs, add to parent namespace (NamespaceElement)
            hu.blackbelt.judo.meta.psm.measure.MeasuredType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.measure.MeasuredType.class);

            // Inline CreateNumericType logic: set precision and scale
            target.setPrecision(source.getPrecision());
            target.setScale(source.getScale());

            // Set MeasuredType-specific property
            // ZETA: Use named equivalent for explicit rule resolution
            if (source.getStoreUnit() != null) {
                // Note: storeUnit could be DurationUnit - need to check type
                hu.blackbelt.judo.meta.psm.measure.Unit psmUnit = source.getStoreUnit() instanceof DurationUnit
                        ? ctx.equivalent(source.getStoreUnit(), SUFFIX_DURATION_UNIT)
                        : ctx.equivalent(source.getStoreUnit(), SUFFIX_UNIT);
                target.setStoreUnit(psmUnit);
            }

            LOG.debug("Created MeasuredType: {}", target.getName());

            return target;
        };
    }

    /**
     * Guard for MeasuredType.
     */
    public boolean isMeasuredType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return eObject instanceof MeasuredType;
    }
}
