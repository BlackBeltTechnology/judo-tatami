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
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.xmi.XMLResource;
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
     */
    @TransformRule(
        name = "CreateMeasure",
        description = "Transform ESM Measure to PSM Measure"
    )
    @Primary
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Transform(type = Measure.class)
    @Guard(method = "isNonDerivedMeasure")
    public TransformFunction<Measure, hu.blackbelt.judo.meta.psm.measure.Measure> createMeasure() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.measure.Measure target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.measure.Measure.class);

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
     */
    @TransformRule(
        name = "CreateDerivedMeasure",
        description = "Transform ESM derived Measure to PSM DerivedMeasure"
    )
    @Primary
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Transform(type = Measure.class)
    @Guard(method = "isDerivedMeasure")
    public TransformFunction<Measure, DerivedMeasure> createDerivedMeasure() {
        return (source, ctx) -> {
            DerivedMeasure target =
                    createForNamespaceElement(source, ctx, DerivedMeasure.class);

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
     */
    @TransformRule(
        name = "CreateUnit",
        description = "Transform ESM Unit to PSM Unit"
    )
    @Primary
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = Unit.class)
    @Guard(method = "isBasicUnit")
    public TransformFunction<Unit, hu.blackbelt.judo.meta.psm.measure.Unit> createUnit() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.measure.Unit target =
                    createForNamedElement(source, ctx, hu.blackbelt.judo.meta.psm.measure.Unit.class);

            target.setSymbol(source.getSymbol());
            target.setRateDividend(source.getRateDividend());
            target.setRateDivisor(source.getRateDivisor());

            // Add to parent measure
            EObject container = source.eContainer();
            if (container instanceof Measure) {
                hu.blackbelt.judo.meta.psm.measure.Measure psmMeasure =
                        ctx.equivalent((Measure) container, hu.blackbelt.judo.meta.psm.measure.Measure.class);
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
     */
    @TransformRule(
        name = "CreateDurationUnit",
        description = "Transform ESM DurationUnit to PSM DurationUnit"
    )
    @Primary
    @Extends(CREATE_NAMED_ELEMENT)
    @Transform(type = DurationUnit.class)
    @Guard(method = "isDurationUnit")
    public TransformFunction<DurationUnit, hu.blackbelt.judo.meta.psm.measure.DurationUnit> createDurationUnit() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.measure.DurationUnit target =
                    createForNamedElement(source, ctx, hu.blackbelt.judo.meta.psm.measure.DurationUnit.class);

            target.setSymbol(source.getSymbol());
            target.setRateDividend(source.getRateDividend());
            target.setRateDivisor(source.getRateDivisor());
            target.setUnitType(EsmTypeExtensions.convertDurationType(source.getUnitType()));

            // Add to parent measure
            EObject container = source.eContainer();
            if (container instanceof Measure) {
                hu.blackbelt.judo.meta.psm.measure.Measure psmMeasure =
                        ctx.equivalent((Measure) container, hu.blackbelt.judo.meta.psm.measure.Measure.class);
                if (psmMeasure != null) {
                    psmMeasure.getUnits().add(target);
                }
            }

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
     */
    @TransformRule(
        name = "CreateMeasureDefinitionTerm",
        description = "Transform ESM MeasureDefinitionTerm to PSM MeasureDefinitionTerm"
    )
    @Primary
    @Transform(type = MeasureDefinitionTerm.class)
    @Guard(method = "isMeasureDefinitionTerm")
    public TransformFunction<MeasureDefinitionTerm, hu.blackbelt.judo.meta.psm.measure.MeasureDefinitionTerm> createMeasureDefinitionTerm() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.measure.MeasureDefinitionTerm target =
                    ctx.create(hu.blackbelt.judo.meta.psm.measure.MeasureDefinitionTerm.class);

            target.setExponent(source.getExponent());

            // Set unit reference
            if (source.getUnit() != null) {
                target.setUnit(ctx.equivalent(source.getUnit(), hu.blackbelt.judo.meta.psm.measure.Unit.class));
            }

            // Add to parent measure (must be done before setting ID)
            EObject container = source.eContainer();
            if (container instanceof Measure) {
                hu.blackbelt.judo.meta.psm.measure.Measure psmMeasure =
                        ctx.equivalent((Measure) container, hu.blackbelt.judo.meta.psm.measure.Measure.class);
                if (psmMeasure instanceof DerivedMeasure) {
                    ((DerivedMeasure) psmMeasure).getTerms().add(target);
                }
            }

            // Set ID using the same pattern as ETL: "(esm/" + s.getId() + ")/MeasureDefinitionTerm"
            // Must be done after adding to containment so element has a resource
            String id = "(esm/" + getEsmId(source) + ")/MeasureDefinitionTerm";
            setElementId(target, id);

            LOG.debug("Created MeasureDefinitionTerm with ID: {}", id);

            return target;
        };
    }

    /**
     * Get ID for an EObject, similar to ESM getId() operation.
     * Returns the XMI ID from the element's resource.
     */
    private static String getEsmId(EObject obj) {
        Resource resource = obj.eResource();
        if (resource instanceof XMLResource) {
            return ((XMLResource) resource).getID(obj);
        }
        // Fallback to URI fragment if resource is not XMLResource
        if (resource != null) {
            return resource.getURIFragment(obj);
        }
        return EcoreUtil.getIdentification(obj);
    }

    /**
     * Set the ID of an EObject in its resource.
     * Equivalent to the ETL setId() operation.
     */
    private static void setElementId(EObject element, String id) {
        Resource resource = element.eResource();
        if (resource instanceof XMLResource) {
            ((XMLResource) resource).setID(element, id);
        }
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
     */
    @TransformRule(
        name = "CreateMeasuredType",
        description = "Transform ESM MeasuredType to PSM MeasuredType"
    )
    @Primary
    @Extends(CREATE_NAMESPACE_ELEMENT)
    @Transform(type = MeasuredType.class)
    @Guard(method = "isMeasuredType")
    public TransformFunction<MeasuredType, hu.blackbelt.judo.meta.psm.measure.MeasuredType> createMeasuredType() {
        return (source, ctx) -> {
            hu.blackbelt.judo.meta.psm.measure.MeasuredType target =
                    createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.measure.MeasuredType.class);

            target.setPrecision(source.getPrecision());
            target.setScale(source.getScale());

            // Set store unit reference
            if (source.getStoreUnit() != null) {
                target.setStoreUnit(ctx.equivalent(source.getStoreUnit(), hu.blackbelt.judo.meta.psm.measure.Unit.class));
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
