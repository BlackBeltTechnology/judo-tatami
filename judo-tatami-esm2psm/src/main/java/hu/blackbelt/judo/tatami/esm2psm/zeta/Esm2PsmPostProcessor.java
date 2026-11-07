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

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.meta.psm.service.*;
import hu.blackbelt.judo.meta.psm.service.TransferOperationBehaviourType;
import hu.blackbelt.judo.meta.psm.type.EnumerationMember;
import hu.blackbelt.judo.meta.psm.type.EnumerationType;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.SUFFIX_ENTITY_TYPE;

/**
 * Post-processor for ESM to PSM transformation.
 * Handles inheritance by copying attributes, relations, and operations from parent TOs to child TOs.
 * This is equivalent to the "post" block in the ETL transformation.
 */
@Slf4j
public class Esm2PsmPostProcessor {

    private final TransformationContext ctx;
    private final EsmModel esmModel;
    private final PsmModel psmModel;
    private final boolean generateDefaultTransferObjectTypes;
    private final boolean generateBehaviours;
    private final EsmUtils esmUtils;

    // Behaviour types that should NOT be cloned to subclasses
    private static final Set<TransferOperationBehaviourType> NON_CLONEABLE_BEHAVIOURS = EnumSet.of(
            TransferOperationBehaviourType.REFRESH,
            TransferOperationBehaviourType.UPDATE_INSTANCE,
            TransferOperationBehaviourType.VALIDATE_UPDATE,
            TransferOperationBehaviourType.DELETE_INSTANCE,
            TransferOperationBehaviourType.GET_PRINCIPAL,
            TransferOperationBehaviourType.GET_METADATA,
            TransferOperationBehaviourType.GET_TEMPLATE
    );

    public Esm2PsmPostProcessor(TransformationContext ctx, EsmModel esmModel, PsmModel psmModel,
                                 boolean generateDefaultTransferObjectTypes, boolean generateBehaviours) {
        this.ctx = ctx;
        this.esmModel = esmModel;
        this.psmModel = psmModel;
        this.generateDefaultTransferObjectTypes = generateDefaultTransferObjectTypes;
        this.generateBehaviours = generateBehaviours;
        this.esmUtils = new EsmUtils();
    }

    /**
     * Get all elements of a specific type from the ESM model.
     */
    private <T extends EObject> Collection<T> getAllOfType(Class<T> type) {
        List<T> results = new ArrayList<>();
        esmModel.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (type.isInstance(obj)) {
                results.add(type.cast(obj));
            }
        });
        return results;
    }

    /**
     * Execute post-processing after the main transformation.
     */
    public void execute() {
        log.debug("Starting post-processing for TO inheritance");

        // Keep document order (getAllContents traversal) to match ETL's allInstances() order.
        List<TransferObjectType> allTOs = new ArrayList<>(getAllOfType(TransferObjectType.class));
        log.debug("Found {} ESM TransferObjectTypes to process", allTOs.size());
        for (TransferObjectType esmTO : allTOs) {
            processTransferObjectType(esmTO, allTOs);
        }

        // Fix operation behaviour owners
        fixOperationBehaviourOwners();

        // Fix enumeration ordinals
        fixEnumerationOrdinals();

        log.debug("Post-processing completed");
    }

    private void processTransferObjectType(TransferObjectType esmTO, List<TransferObjectType> allTOs) {
        // Get PSM equivalents for inheritance copying
        // Note: Always try to get PSM equivalent - the getPSMTransferObjectTypeEquivalent method
        // handles the logic of whether to use default TOs for entities
        hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO = getPSMTransferObjectTypeEquivalent(esmTO);

        UnmappedTransferObjectType psmQueryCustomizer = null;
        EnumerationType psmQueryOrderingEnum = null;
        // Get QueryCustomizer and QueryOrdering for mapped TransferObjectTypes (including EntityTypes)
        // ETL doesn't exclude EntityTypes - they have self-mapping and get QueryCustomizers
        if (generateBehaviours && esmTO.getMapping() != null) {
            psmQueryCustomizer = ctx.executeParentRule("CreateQueryCustomizerType", esmTO);
            // Only get QueryOrderingEnum if TO has sortable attributes (matches ETL guard behavior)
            // In ETL, equivalent() respects guards, but executeParentRule doesn't check guards
            if (hasSortableAttributes(esmTO)) {
                psmQueryOrderingEnum = ctx.executeParentRule("CreateQueryOrderingEnumeration", esmTO);
            }
        }

        // Sort descendants by document order (index in allTOs) to match ETL's allInstances() order.
        // getAllDescendantsOfTransferObjectType returns a Set with non-deterministic order.
        List<TransferObjectType> descendants = new ArrayList<>(esmUtils.getAllDescendantsOfTransferObjectType(esmTO));
        descendants.sort(Comparator.comparingInt(allTOs::indexOf));
        for (TransferObjectType esmSubClass : descendants) {
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmSubClass = getPSMTransferObjectTypeEquivalent(esmSubClass);

            if (psmTO != null && psmSubClass != null) {
                // Copy attributes
                copyAttributes(psmTO, psmSubClass, esmTO, esmSubClass);

                // Copy relations
                copyRelations(psmTO, psmSubClass, esmTO, esmSubClass);

                // Copy operations (excluding certain behaviour types)
                copyOperations(psmTO, psmSubClass);
            }

            // Copy QueryCustomizer relations and QueryOrdering members
            // Include all mapped subclasses (including EntityTypes per ETL)
            if (psmQueryCustomizer != null && generateBehaviours && esmSubClass.getMapping() != null) {
                UnmappedTransferObjectType psmQueryCustomizerSubClass =
                        ctx.executeParentRule("CreateQueryCustomizerType", esmSubClass);

                // Copy QueryCustomizer relations independently of QueryOrderingEnum (matches ETL behavior)
                if (psmQueryCustomizerSubClass != null) {
                    copyQueryCustomizerRelations(psmQueryCustomizer, psmQueryCustomizerSubClass);
                }

                // Copy QueryOrdering members only if both parent and subclass have sortable attributes
                if (psmQueryOrderingEnum != null && hasSortableAttributes(esmSubClass)) {
                    EnumerationType psmQueryOrderingEnumSubClass =
                            ctx.executeParentRule("CreateQueryOrderingEnumeration", esmSubClass);
                    if (psmQueryOrderingEnumSubClass != null) {
                        copyQueryOrderingMembers(psmQueryOrderingEnum, psmQueryOrderingEnumSubClass);
                    }
                }
            }
        }
    }

    private hu.blackbelt.judo.meta.psm.service.TransferObjectType getPSMTransferObjectTypeEquivalent(TransferObjectType esmTO) {
        if (esmTO instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
            return ctx.executeParentRule("CreateDefaultMappedTransferObjectTypeForEntity", esmTO);
        } else if (esmTO.getMapping() != null) {
            return ctx.executeParentRule("CreateMappedTransferObjectType", esmTO);
        } else {
            return ctx.executeParentRule("CreateUnmappedTransferObjectType", esmTO);
        }
    }

    private void copyAttributes(hu.blackbelt.judo.meta.psm.service.TransferObjectType psmParent,
                                 hu.blackbelt.judo.meta.psm.service.TransferObjectType psmSubClass,
                                 TransferObjectType esmParent,
                                 TransferObjectType esmSubClass) {
        Set<String> existingNames = psmSubClass.getAttributes().stream()
                .map(TransferAttribute::getName)
                .collect(Collectors.toSet());

        for (TransferAttribute attr : psmParent.getAttributes()) {
            if (!existingNames.contains(attr.getName())) {
                TransferAttribute copy = EcoreUtil.copy(attr);
                psmSubClass.getAttributes().add(copy);

                // Set compound XMI ID: (ORIGINAL_ID)_(SUBCLASS_ID)
                String attrId = getElementId(attr);
                String subClassId = getElementId(psmSubClass);
                if (attrId != null && subClassId != null) {
                    setElementIdDirectly(copy, "(" + attrId + ")_(" + subClassId + ")");
                }

                log.debug("Added attribute: [{}] to subclass [{}] from [{}]",
                        attr.getName(), psmSubClass.getName(), psmParent.getName());

                // Handle StaticData binding transformation for mapped child TO
                if (attr.getBinding() instanceof hu.blackbelt.judo.meta.psm.derived.StaticData
                        && esmSubClass.getMapping() != null
                        && esmSubClass.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    hu.blackbelt.judo.meta.psm.derived.StaticData staticData =
                            (hu.blackbelt.judo.meta.psm.derived.StaticData) attr.getBinding();
                    String parentFQName = esmUtils.getNamespaceElementFQName(esmParent).replace("::", "_");
                    String bindingName = "_" + attr.getName() + "_" + parentFQName;

                    hu.blackbelt.judo.meta.esm.structure.EntityType esmEntityType =
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) esmSubClass.getMapping().getTarget();
                    hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType =
                            ctx.executeParentRule(SUFFIX_ENTITY_TYPE, esmEntityType);

                    // Find existing DataProperty or create new one
                    hu.blackbelt.judo.meta.psm.derived.DataProperty existingProperty = psmEntityType.getDataProperties()
                            .stream()
                            .filter(p -> bindingName.equals(p.getName()))
                            .findFirst()
                            .orElse(null);

                    if (existingProperty != null) {
                        copy.setBinding(existingProperty);
                    } else {
                        // Create new DataProperty
                        hu.blackbelt.judo.meta.psm.derived.DataProperty newProperty =
                                ctx.create(hu.blackbelt.judo.meta.psm.derived.DataProperty.class);
                        newProperty.setName(bindingName);
                        newProperty.setRequired(staticData.isRequired());
                        newProperty.setDataType(staticData.getDataType());
                        if (staticData.getGetterExpression() != null) {
                            newProperty.setGetterExpression(EcoreUtil.copy(staticData.getGetterExpression()));
                        }
                        psmEntityType.getDataProperties().add(newProperty);
                        // Set compound IDs matching ETL: (transferAttrId)_(subClassId)/Binding
                        String copyAttrId = getElementId(copy); // copy already has compound ID set above
                        if (copyAttrId != null) {
                            setElementIdDirectly(newProperty, "(" + copyAttrId + ")_(" + subClassId + ")/Binding");
                            if (newProperty.getGetterExpression() != null && staticData.getGetterExpression() != null) {
                                String origGetterId = getElementId(staticData.getGetterExpression());
                                if (origGetterId != null) {
                                    setElementIdDirectly(newProperty.getGetterExpression(), "(" + origGetterId + ")_(" + subClassId + ")");
                                }
                            }
                        }
                        copy.setBinding(newProperty);
                        log.debug("Created DataProperty binding: [{}] for inherited attribute in mapped TO", bindingName);
                    }
                }
            }
        }
    }

    private void copyRelations(hu.blackbelt.judo.meta.psm.service.TransferObjectType psmParent,
                                hu.blackbelt.judo.meta.psm.service.TransferObjectType psmSubClass,
                                TransferObjectType esmParent,
                                TransferObjectType esmSubClass) {
        Set<String> existingNames = psmSubClass.getRelations().stream()
                .map(TransferObjectRelation::getName)
                .collect(Collectors.toSet());

        for (TransferObjectRelation rel : psmParent.getRelations()) {
            if (!existingNames.contains(rel.getName())) {
                TransferObjectRelation copy = EcoreUtil.copy(rel);
                psmSubClass.getRelations().add(copy);

                // Set compound XMI IDs: (ORIGINAL_ID)_(SUBCLASS_ID)
                String relId = getElementId(rel);
                String subClassId = getElementId(psmSubClass);
                if (relId != null && subClassId != null) {
                    setElementIdDirectly(copy, "(" + relId + ")_(" + subClassId + ")");
                    // Also set compound ID for cardinality
                    if (rel.getCardinality() != null && copy.getCardinality() != null) {
                        String cardId = getElementId(rel.getCardinality());
                        if (cardId != null) {
                            setElementIdDirectly(copy.getCardinality(), "(" + cardId + ")_(" + subClassId + ")");
                        }
                    }
                }

                log.debug("Added relation: [{}] to subclass [{}] from [{}]",
                        rel.getName(), psmSubClass.getName(), psmParent.getName());

                // Handle StaticNavigation binding transformation for mapped child TO
                if (rel.getBinding() instanceof hu.blackbelt.judo.meta.psm.derived.StaticNavigation
                        && esmSubClass.getMapping() != null
                        && esmSubClass.getMapping().getTarget() instanceof hu.blackbelt.judo.meta.esm.structure.EntityType) {
                    hu.blackbelt.judo.meta.psm.derived.StaticNavigation staticNav =
                            (hu.blackbelt.judo.meta.psm.derived.StaticNavigation) rel.getBinding();
                    String parentFQName = esmUtils.getNamespaceElementFQName(esmParent).replace("::", "_");
                    String bindingName = "_" + rel.getName() + "_" + parentFQName;

                    hu.blackbelt.judo.meta.esm.structure.EntityType esmEntityType =
                            (hu.blackbelt.judo.meta.esm.structure.EntityType) esmSubClass.getMapping().getTarget();
                    hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType =
                            ctx.executeParentRule(SUFFIX_ENTITY_TYPE, esmEntityType);

                    // Find existing NavigationProperty or create new one
                    hu.blackbelt.judo.meta.psm.derived.NavigationProperty existingProperty = psmEntityType.getNavigationProperties()
                            .stream()
                            .filter(p -> bindingName.equals(p.getName()))
                            .findFirst()
                            .orElse(null);

                    if (existingProperty != null) {
                        copy.setBinding(existingProperty);
                    } else {
                        // Create new NavigationProperty
                        hu.blackbelt.judo.meta.psm.derived.NavigationProperty newProperty =
                                ctx.create(hu.blackbelt.judo.meta.psm.derived.NavigationProperty.class);
                        newProperty.setName(bindingName);
                        newProperty.setTarget(staticNav.getTarget());
                        if (staticNav.getGetterExpression() != null) {
                            newProperty.setGetterExpression(EcoreUtil.copy(staticNav.getGetterExpression()));
                        }
                        if (staticNav.getCardinality() != null) {
                            newProperty.setCardinality(EcoreUtil.copy(staticNav.getCardinality()));
                        }
                        psmEntityType.getNavigationProperties().add(newProperty);
                        // Set compound IDs matching ETL: (relBindingId)_(subClassId)
                        String origNavId = getElementId(staticNav);
                        if (origNavId != null) {
                            setElementIdDirectly(newProperty, "(" + origNavId + ")_(" + subClassId + ")");
                            if (newProperty.getGetterExpression() != null && staticNav.getGetterExpression() != null) {
                                String origGetterId = getElementId(staticNav.getGetterExpression());
                                if (origGetterId != null) {
                                    setElementIdDirectly(newProperty.getGetterExpression(), "(" + origGetterId + ")_(" + subClassId + ")");
                                }
                            }
                            if (newProperty.getCardinality() != null && staticNav.getCardinality() != null) {
                                String origCardId = getElementId(staticNav.getCardinality());
                                if (origCardId != null) {
                                    setElementIdDirectly(newProperty.getCardinality(), "(" + origCardId + ")_(" + subClassId + ")");
                                }
                            }
                        }
                        copy.setBinding(newProperty);
                        log.debug("Created NavigationProperty binding: [{}] for inherited relation in mapped TO", bindingName);
                    }
                }
            }
        }
    }

    private void copyOperations(hu.blackbelt.judo.meta.psm.service.TransferObjectType psmParent,
                                 hu.blackbelt.judo.meta.psm.service.TransferObjectType psmSubClass) {
        Set<String> existingNames = psmSubClass.getOperations().stream()
                .map(this::getOperationName)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        String subClassId = getElementId(psmSubClass);
        int copiedCount = 0;

        for (TransferOperation op : psmParent.getOperations()) {
            // Check if this operation should be cloned
            if (op.getBehaviour() != null &&
                    NON_CLONEABLE_BEHAVIOURS.contains(op.getBehaviour().getBehaviourType())) {
                continue;
            }

            String opName = getOperationName(op);
            if (opName != null && !existingNames.contains(opName)) {
                TransferOperation copy = EcoreUtil.copy(op);

                // If it's an UnboundOperation with initializer=true, set to false in copy
                if (copy instanceof UnboundOperation) {
                    UnboundOperation unbound = (UnboundOperation) copy;
                    if (unbound.isInitializer()) {
                        unbound.setInitializer(false);
                    }
                }

                // Add to container FIRST so the copy has a resource
                psmSubClass.getOperations().add(copy);

                // Now set compound XMI IDs for the copied operation and its nested elements
                setCompoundXmiIdsForCopiedOperation(copy, op, subClassId);

                copiedCount++;
                log.debug("Added operation: [{}] to subclass [{}] from [{}]",
                        opName, psmSubClass.getName(), psmParent.getName());
            }
        }
        if (copiedCount > 0) {
            log.debug("Copied {} operations from [{}] to [{}]",
                    copiedCount, psmParent.getName(), psmSubClass.getName());
        }
    }

    /**
     * Sets compound XMI IDs on a copied operation and its nested elements.
     * Uses ETL-compatible compound format: (ORIGINAL_ID)_(SUBCLASS_ID)
     *
     * @param copy the copied operation
     * @param original the original operation (source for ID)
     * @param subClassId the XMI ID of the target subclass
     */
    private void setCompoundXmiIdsForCopiedOperation(TransferOperation copy, TransferOperation original, String subClassId) {
        if (subClassId == null) {
            log.warn("PP: subClassId is null when copying operation, cannot set compound ID");
            return;
        }

        // Get original operation's ID
        String opId = getElementId(original);
        if (opId != null) {
            String compoundId = "(" + opId + ")_(" + subClassId + ")";
            setElementIdDirectly(copy, compoundId);
        } else {
            log.warn("subClassId is null for operation {}, cannot set compound ID", original.getName());
        }

        // Set compound IDs on input/output parameters and their cardinalities
        if (copy instanceof BoundTransferOperation && original instanceof BoundTransferOperation) {
            BoundTransferOperation boundCopy = (BoundTransferOperation) copy;
            BoundTransferOperation boundOrig = (BoundTransferOperation) original;

            // Input parameter
            if (boundCopy.getInput() != null && boundOrig.getInput() != null) {
                String inputId = getElementId(boundOrig.getInput());
                if (inputId != null) {
                    setElementIdDirectly(boundCopy.getInput(), "(" + inputId + ")_(" + subClassId + ")");
                }
                if (boundCopy.getInput().getCardinality() != null && boundOrig.getInput().getCardinality() != null) {
                    String cardId = getElementId(boundOrig.getInput().getCardinality());
                    if (cardId != null) {
                        setElementIdDirectly(boundCopy.getInput().getCardinality(), "(" + cardId + ")_(" + subClassId + ")");
                    }
                }
            }
            // Output parameter
            if (boundCopy.getOutput() != null && boundOrig.getOutput() != null) {
                String outputId = getElementId(boundOrig.getOutput());
                if (outputId != null) {
                    setElementIdDirectly(boundCopy.getOutput(), "(" + outputId + ")_(" + subClassId + ")");
                }
                if (boundCopy.getOutput().getCardinality() != null && boundOrig.getOutput().getCardinality() != null) {
                    String cardId = getElementId(boundOrig.getOutput().getCardinality());
                    if (cardId != null) {
                        setElementIdDirectly(boundCopy.getOutput().getCardinality(), "(" + cardId + ")_(" + subClassId + ")");
                    }
                }
            }
            // Behaviour
            if (boundCopy.getBehaviour() != null && boundOrig.getBehaviour() != null) {
                String behId = getElementId(boundOrig.getBehaviour());
                if (behId != null) {
                    setElementIdDirectly(boundCopy.getBehaviour(), "(" + behId + ")_(" + subClassId + ")");
                }
            }
            // Faults: set compound IDs on each fault parameter and its cardinality
            for (int fi = 0; fi < boundOrig.getFaults().size() && fi < boundCopy.getFaults().size(); fi++) {
                String faultId = getElementId(boundOrig.getFaults().get(fi));
                if (faultId != null) {
                    setElementIdDirectly(boundCopy.getFaults().get(fi), "(" + faultId + ")_(" + subClassId + ")");
                    if (boundCopy.getFaults().get(fi).getCardinality() != null
                            && boundOrig.getFaults().get(fi).getCardinality() != null) {
                        String faultCardId = getElementId(boundOrig.getFaults().get(fi).getCardinality());
                        if (faultCardId != null) {
                            setElementIdDirectly(boundCopy.getFaults().get(fi).getCardinality(),
                                    "(" + faultCardId + ")_(" + subClassId + ")");
                        }
                    }
                }
            }
            // Implementation (OperationBody) - normalize to sort discriminators so the ID
            // is order-independent across multiple inheritance levels
            if (boundCopy.getImplementation() != null && boundOrig.getImplementation() != null) {
                String implId = getElementId(boundOrig.getImplementation());
                if (implId != null) {
                    setElementIdDirectly(boundCopy.getImplementation(),
                            TransformationHelper.normalizeCompoundImplId(implId, subClassId));
                }
            }
        } else if (copy instanceof UnboundOperation && original instanceof UnboundOperation) {
            UnboundOperation unboundCopy = (UnboundOperation) copy;
            UnboundOperation unboundOrig = (UnboundOperation) original;

            // Input parameter
            if (unboundCopy.getInput() != null && unboundOrig.getInput() != null) {
                String inputId = getElementId(unboundOrig.getInput());
                if (inputId != null) {
                    setElementIdDirectly(unboundCopy.getInput(), "(" + inputId + ")_(" + subClassId + ")");
                }
                if (unboundCopy.getInput().getCardinality() != null && unboundOrig.getInput().getCardinality() != null) {
                    String cardId = getElementId(unboundOrig.getInput().getCardinality());
                    if (cardId != null) {
                        setElementIdDirectly(unboundCopy.getInput().getCardinality(), "(" + cardId + ")_(" + subClassId + ")");
                    }
                }
            }
            // Output parameter
            if (unboundCopy.getOutput() != null && unboundOrig.getOutput() != null) {
                String outputId = getElementId(unboundOrig.getOutput());
                if (outputId != null) {
                    setElementIdDirectly(unboundCopy.getOutput(), "(" + outputId + ")_(" + subClassId + ")");
                }
                if (unboundCopy.getOutput().getCardinality() != null && unboundOrig.getOutput().getCardinality() != null) {
                    String cardId = getElementId(unboundOrig.getOutput().getCardinality());
                    if (cardId != null) {
                        setElementIdDirectly(unboundCopy.getOutput().getCardinality(), "(" + cardId + ")_(" + subClassId + ")");
                    }
                }
            }
            // Behaviour
            if (unboundCopy.getBehaviour() != null && unboundOrig.getBehaviour() != null) {
                String behId = getElementId(unboundOrig.getBehaviour());
                if (behId != null) {
                    setElementIdDirectly(unboundCopy.getBehaviour(), "(" + behId + ")_(" + subClassId + ")");
                }
            }
            // Faults: set compound IDs on each fault parameter and its cardinality
            for (int fi = 0; fi < unboundOrig.getFaults().size() && fi < unboundCopy.getFaults().size(); fi++) {
                String faultId = getElementId(unboundOrig.getFaults().get(fi));
                if (faultId != null) {
                    setElementIdDirectly(unboundCopy.getFaults().get(fi), "(" + faultId + ")_(" + subClassId + ")");
                    if (unboundCopy.getFaults().get(fi).getCardinality() != null
                            && unboundOrig.getFaults().get(fi).getCardinality() != null) {
                        String faultCardId = getElementId(unboundOrig.getFaults().get(fi).getCardinality());
                        if (faultCardId != null) {
                            setElementIdDirectly(unboundCopy.getFaults().get(fi).getCardinality(),
                                    "(" + faultCardId + ")_(" + subClassId + ")");
                        }
                    }
                }
            }
            // Implementation (OperationBody) - only UnboundOperation has persistent implementation field
            if (unboundCopy.getImplementation() != null && unboundOrig.getImplementation() != null) {
                String implId = getElementId(unboundOrig.getImplementation());
                if (implId != null) {
                    setElementIdDirectly(unboundCopy.getImplementation(), "(" + implId + ")_(" + subClassId + ")");
                }
            }
        }
    }

    private String getOperationName(TransferOperation op) {
        if (op instanceof BoundTransferOperation) {
            return ((BoundTransferOperation) op).getName();
        } else if (op instanceof UnboundOperation) {
            return ((UnboundOperation) op).getName();
        }
        return null;
    }

    private void copyQueryOrderingMembers(EnumerationType psmParent, EnumerationType psmSubClass) {
        Set<String> existingNames = psmSubClass.getMembers().stream()
                .map(EnumerationMember::getName)
                .collect(Collectors.toSet());

        String subClassId = getElementId(psmSubClass);
        // Add parent members at the END (child's own members come first with lower ordinals)
        for (EnumerationMember member : psmParent.getMembers()) {
            if (!existingNames.contains(member.getName())) {
                EnumerationMember copy = EcoreUtil.copy(member);
                // Add to container first so it has a resource
                psmSubClass.getMembers().add(copy);
                // Set compound XMI ID: (ORIGINAL_ID)_(SUBCLASS_ID)
                String memberId = getElementId(member);
                if (memberId != null && subClassId != null) {
                    setElementIdDirectly(copy, "(" + memberId + ")_(" + subClassId + ")");
                }
            }
        }

        // Renumber all ordinals after copying (child members: 0,1,.., then parent members: n,n+1,..)
        int ordinal = 0;
        for (EnumerationMember member : psmSubClass.getMembers()) {
            member.setOrdinal(ordinal++);
        }
    }

    private void copyQueryCustomizerRelations(UnmappedTransferObjectType psmParent,
                                               UnmappedTransferObjectType psmSubClass) {
        Set<String> existingNames = psmSubClass.getRelations().stream()
                .map(TransferObjectRelation::getName)
                .collect(Collectors.toSet());

        String subClassId = getElementId(psmSubClass);
        for (TransferObjectRelation rel : psmParent.getRelations()) {
            if (!existingNames.contains(rel.getName())) {
                TransferObjectRelation copy = EcoreUtil.copy(rel);
                // Add to container first so it has a resource
                psmSubClass.getRelations().add(copy);
                // Set compound XMI ID: (ORIGINAL_ID)_(SUBCLASS_ID)
                String relId = getElementId(rel);
                if (relId != null && subClassId != null) {
                    setElementIdDirectly(copy, "(" + relId + ")_(" + subClassId + ")");
                    // Also set compound ID for cardinality (ETL pattern)
                    if (rel.getCardinality() != null && copy.getCardinality() != null) {
                        String cardId = getElementId(rel.getCardinality());
                        if (cardId != null) {
                            setElementIdDirectly(copy.getCardinality(), "(" + cardId + ")_(" + subClassId + ")");
                        }
                    }
                }
            }
        }
    }

    /**
     * Fix operation behaviour owners after cloning.
     * Cloned operations may reference relations/operations from parent TO, need to re-point to local ones.
     */
    private void fixOperationBehaviourOwners() {
        // Get all TransferOperations in the PSM model
        psmModel.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (obj instanceof TransferOperation) {
                TransferOperation op = (TransferOperation) obj;
                if (op.getBehaviour() != null && op.getBehaviour().getOwner() != null) {
                    hu.blackbelt.judo.meta.psm.service.TransferObjectType container =
                            (hu.blackbelt.judo.meta.psm.service.TransferObjectType) op.eContainer();

                    if (op.getBehaviour().getOwner() instanceof TransferObjectRelation) {
                        // Find matching relation in container
                        String ownerName = ((TransferObjectRelation) op.getBehaviour().getOwner()).getName();
                        container.getRelations().stream()
                                .filter(r -> r.getName().equals(ownerName))
                                .findFirst()
                                .ifPresent(newOwner -> op.getBehaviour().setOwner(newOwner));
                    } else if (op.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.VALIDATE_OPERATION_INPUT) {
                        // Find matching operation in container
                        if (op.getBehaviour().getOwner() instanceof TransferOperation) {
                            String ownerName = getOperationName((TransferOperation) op.getBehaviour().getOwner());
                            if (ownerName != null) {
                                container.getOperations().stream()
                                        .filter(o -> ownerName.equals(getOperationName(o)))
                                        .findFirst()
                                        .ifPresent(newOwner -> op.getBehaviour().setOwner(newOwner));
                            }
                        }
                    }
                }
            }
        });
    }

    /**
     * Fix enumeration ordinals that are -1 (unset).
     */
    private void fixEnumerationOrdinals() {
        Set<EnumerationType> enumsToFix = new HashSet<>();
        psmModel.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (obj instanceof EnumerationMember) {
                EnumerationMember member = (EnumerationMember) obj;
                if (member.getOrdinal() == -1) {
                    enumsToFix.add((EnumerationType) member.eContainer());
                }
            }
        });

        for (EnumerationType enumType : enumsToFix) {
            log.debug("Set/overwrite ordinals of enumeration: {}", enumType.getName());
            int index = 0;
            for (EnumerationMember member : enumType.getMembers()) {
                member.setOrdinal(index);
                index++;
            }
        }
    }

    /**
     * Check if a TransferObjectType has any sortable attributes, including inherited ones.
     * Equivalent to ETL: s.getAllAttributes().exists(a | a.isSortable())
     */
    private boolean hasSortableAttributes(TransferObjectType tot) {
        for (DataFeature attr : tot.getAllAttributes()) {
            if (attr instanceof DataMember && isSortable((DataMember) attr)) {
                return true;
            }
        }
        return false;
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
            DataFeature binding = dm.getBinding();
            if (binding == null) {
                return false;
            }
            if (binding instanceof DataMember && ((DataMember) binding).getMemberType() == MemberType.TRANSIENT) {
                return false;
            }
        }
        if (dm.getMemberType() == MemberType.DERIVED) {
            if (dm.eContainer() instanceof TransferObjectType) {
                TransferObjectType container = (TransferObjectType) dm.eContainer();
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
     * Gets the XMI ID of an EObject from its resource.
     */
    private String getElementId(EObject obj) {
        if (obj == null || obj.eResource() == null) {
            return null;
        }
        if (obj.eResource() instanceof org.eclipse.emf.ecore.xmi.XMLResource) {
            return ((org.eclipse.emf.ecore.xmi.XMLResource) obj.eResource()).getID(obj);
        }
        return null;
    }

    /**
     * Sets the XMI ID of an EObject directly on its resource.
     * This is needed because applyPendingXmiIds() runs before post-processing,
     * so we cannot use ctx.setElementId() in the post-processor.
     */
    private void setElementIdDirectly(EObject obj, String id) {
        if (obj == null || obj.eResource() == null || id == null) {
            return;
        }
        if (obj.eResource() instanceof org.eclipse.emf.ecore.xmi.XMLResource) {
            ((org.eclipse.emf.ecore.xmi.XMLResource) obj.eResource()).setID(obj, id);
        }
    }
}
