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
        log.info("Starting post-processing for TO inheritance");

        // Process all TransferObjectTypes
        Collection<TransferObjectType> allTOs = getAllOfType(TransferObjectType.class);
        log.info("Found {} ESM TransferObjectTypes to process", allTOs.size());
        for (TransferObjectType esmTO : allTOs) {
            processTransferObjectType(esmTO);
        }

        // Fix operation behaviour owners
        fixOperationBehaviourOwners();

        // Fix enumeration ordinals
        fixEnumerationOrdinals();

        log.info("Post-processing completed");
    }

    private void processTransferObjectType(TransferObjectType esmTO) {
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

        // Process each descendant
        Collection<TransferObjectType> descendants = esmUtils.getAllDescendantsOfTransferObjectType(esmTO);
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
                // Only get QueryOrderingEnum if subclass has sortable attributes (matches ETL guard behavior)
                EnumerationType psmQueryOrderingEnumSubClass = null;
                if (hasSortableAttributes(esmSubClass)) {
                    psmQueryOrderingEnumSubClass =
                            ctx.executeParentRule("CreateQueryOrderingEnumeration", esmSubClass);
                }

                if (psmQueryCustomizerSubClass != null && psmQueryOrderingEnumSubClass != null &&
                        psmQueryOrderingEnum != null) {
                    copyQueryOrderingMembers(psmQueryOrderingEnum, psmQueryOrderingEnumSubClass);
                    copyQueryCustomizerRelations(psmQueryCustomizer, psmQueryCustomizerSubClass);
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

        for (TransferOperation op : psmParent.getOperations()) {
            // Check if this operation should be cloned
            if (op.getBehaviour() != null &&
                    NON_CLONEABLE_BEHAVIOURS.contains(op.getBehaviour().getBehaviourType())) {
                continue;
            }

            String opName = getOperationName(op);
            if (opName != null && !existingNames.contains(opName)) {
                TransferOperation copy = EcoreUtil.copy(op);

                // Set structured XMI IDs for the copied operation and its nested elements
                setXmiIdsForCopiedOperation(copy, op);

                // If it's an UnboundOperation with initializer=true, set to false in copy
                if (copy instanceof UnboundOperation) {
                    UnboundOperation unbound = (UnboundOperation) copy;
                    if (unbound.isInitializer()) {
                        unbound.setInitializer(false);
                    }
                }

                psmSubClass.getOperations().add(copy);
                log.debug("Added operation: [{}] to subclass [{}] from [{}]",
                        opName, psmSubClass.getName(), psmParent.getName());
            }
        }
    }

    /**
     * Sets structured XMI IDs on a copied operation and its nested elements.
     * This ensures ETL-compatible IDs like:
     * - Operation: (esm/<id>)/<OperationRuleName>
     * - Parameter: (esm/<id>)/<OperationRuleName>/Input or /Output
     * - Cardinality: (esm/<id>)/<OperationRuleName>/Input/Cardinality or /Output/Cardinality
     * - Behaviour: (esm/<id>)/<OperationRuleName>/Behaviour
     *
     * @param copy the copied operation
     * @param original the original operation (source for ESM ID)
     */
    private void setXmiIdsForCopiedOperation(TransferOperation copy, TransferOperation original) {
        // Get the ESM ID from the original operation's source element
        // We need to find the ESM element that corresponds to this operation
        String esmId = getEsmIdFromOperation(original);
        if (esmId == null) {
            log.debug("Cannot set XMI ID for copied operation: no ESM ID found");
            return;
        }

        // Determine the rule name based on operation type and behavior
        String ruleName = getOperationRuleName(copy);
        if (ruleName == null) {
            return;
        }

        String baseId = "(esm/" + esmId + ")/" + ruleName;

        // Set ID on the operation itself
        ctx.setElementId(copy, baseId);

        // Set IDs on input/output parameters and their cardinalities
        if (copy instanceof BoundTransferOperation) {
            BoundTransferOperation boundOp = (BoundTransferOperation) copy;
            // Input parameter
            if (boundOp.getInput() != null) {
                Parameter input = boundOp.getInput();
                ctx.setElementId(input, baseId + "/Input");
                if (input.getCardinality() != null) {
                    ctx.setElementId(input.getCardinality(), baseId + "/Input/Cardinality");
                }
            }
            // Output parameter
            if (boundOp.getOutput() != null) {
                Parameter output = boundOp.getOutput();
                ctx.setElementId(output, baseId + "/Output");
                if (output.getCardinality() != null) {
                    ctx.setElementId(output.getCardinality(), baseId + "/Output/Cardinality");
                }
            }
            // Behaviour
            if (boundOp.getBehaviour() != null) {
                ctx.setElementId(boundOp.getBehaviour(), baseId + "/Behaviour");
            }
        } else if (copy instanceof UnboundOperation) {
            UnboundOperation unboundOp = (UnboundOperation) copy;
            // Input parameter
            if (unboundOp.getInput() != null) {
                Parameter input = unboundOp.getInput();
                ctx.setElementId(input, baseId + "/Input");
                if (input.getCardinality() != null) {
                    ctx.setElementId(input.getCardinality(), baseId + "/Input/Cardinality");
                }
            }
            // Output parameter
            if (unboundOp.getOutput() != null) {
                Parameter output = unboundOp.getOutput();
                ctx.setElementId(output, baseId + "/Output");
                if (output.getCardinality() != null) {
                    ctx.setElementId(output.getCardinality(), baseId + "/Output/Cardinality");
                }
            }
            // Behaviour
            if (unboundOp.getBehaviour() != null) {
                ctx.setElementId(unboundOp.getBehaviour(), baseId + "/Behaviour");
            }
        }
    }

    /**
     * Gets the ESM ID from an operation by tracing to its source element.
     */
    private String getEsmIdFromOperation(TransferOperation op) {
        // Try to get ID from the operation's behaviour owner (which should be the relation or operation)
        if (op.getBehaviour() != null && op.getBehaviour().getOwner() != null) {
            EObject owner = op.getBehaviour().getOwner();
            if (owner instanceof TransferObjectRelation) {
                // Get the ESM relation this TO relation was created from
                TransferObjectRelation toRel = (TransferObjectRelation) owner;
                if (toRel.getBinding() != null) {
                    return getEsmIdFromBinding(toRel.getBinding());
                }
            } else if (owner instanceof TransferOperation) {
                // Owner is another operation (for VALIDATE_OPERATION_INPUT)
                TransferOperation ownerOp = (TransferOperation) owner;
                String opName = getOperationName(ownerOp);
                if (opName != null) {
                    // Look up the ESM element for this operation
                    return findEsmIdForOperationName(opName);
                }
            }
        }

        // Fallback: try to get ID from the operation's container (TransferObjectType)
        EObject container = op.eContainer();
        if (container instanceof hu.blackbelt.judo.meta.psm.service.TransferObjectType) {
            hu.blackbelt.judo.meta.psm.service.TransferObjectType to =
                    (hu.blackbelt.judo.meta.psm.service.TransferObjectType) container;
            // Get the ESM TO this was created from
            // This is a simplified approach - ideally we should track the source
        }

        log.debug("Could not determine ESM ID for operation");
        return null;
    }

    /**
     * Gets ESM ID from a binding element.
     */
    private String getEsmIdFromBinding(EObject binding) {
        if (binding == null) {
            return null;
        }

        // Try to get ID directly from the binding if it's in the ESM resource
        if (binding.eResource() != null && binding.eResource().getURI() != null) {
            String uri = binding.eResource().getURI().toString();
            if (uri.contains("esm")) {
                // Get the XMI ID if available
                if (binding.eResource() instanceof org.eclipse.emf.ecore.xmi.XMLResource) {
                    String id = ((org.eclipse.emf.ecore.xmi.XMLResource) binding.eResource()).getID(binding);
                    if (id != null) {
                        return id;
                    }
                }
            }
        }

        return null;
    }

    /**
     * Finds ESM ID for an operation by its name.
     */
    private String findEsmIdForOperationName(String opName) {
        // Search for the operation in ESM model by name
        // This is a simplified approach
        return null;
    }

    /**
     * Gets the operation rule name based on operation type and behavior.
     */
    private String getOperationRuleName(TransferOperation op) {
        if (op instanceof BoundTransferOperation) {
            BoundTransferOperation bound = (BoundTransferOperation) op;
            if (bound.getBehaviour() != null) {
                TransferOperationBehaviourType behaviorType = bound.getBehaviour().getBehaviourType();
                switch (behaviorType) {
                    case CREATE_INSTANCE:
                        return "CreateTransferOperationForRelationFeature";
                    case UPDATE_INSTANCE:
                        return "UpdateTransferOperationForRelationFeature";
                    case DELETE_INSTANCE:
                        return "DeleteTransferOperationForRelationFeature";
                    case VALIDATE_CREATE:
                        return "ValidateCreateTransferOperationForRelationFeature";
                    case VALIDATE_UPDATE:
                        return "ValidateUpdateTransferOperationForTransferObjectType";
                    case LIST:
                        return "ListTransferOperationForRelation";
                    case EXPORT:
                        return "ExportTransferOperationForRelation";
                    case REFRESH:
                        return "RefreshTransferOperationForTransferObjectType";
                    case SET_REFERENCE:
                        return "SetReferenceTransferOperationForRelationFeature";
                    case ADD_REFERENCE:
                        return "AddReferenceTransferOperationForRelationFeature";
                    case REMOVE_REFERENCE:
                        return "RemoveReferenceTransferOperationForRelationFeature";
                    case UNSET_REFERENCE:
                        return "UnsetReferenceTransferOperationForRelationFeature";
                    case GET_RANGE:
                        return "GetRangeReferenceTransferOperationForRelationFeature";
                    default:
                        return "BoundTransferOperation";
                }
            }
        } else if (op instanceof UnboundOperation) {
            UnboundOperation unbound = (UnboundOperation) op;
            if (unbound.getBehaviour() != null) {
                TransferOperationBehaviourType behaviorType = unbound.getBehaviour().getBehaviourType();
                switch (behaviorType) {
                    case CREATE_INSTANCE:
                        return "CreateUnboundOperationForAccess";
                    case UPDATE_INSTANCE:
                        return "UpdateUnboundOperation";
                    case DELETE_INSTANCE:
                        return "DeleteUnboundOperation";
                    case LIST:
                        return "ListUnboundOperation";
                    case EXPORT:
                        return "ExportUnboundOperation";
                    case VALIDATE_CREATE:
                        return "ValidateCreateUnboundOperationForAccess";
                    case VALIDATE_UPDATE:
                        return "ValidateUnboundOperationForOperation";
                    case GET_PRINCIPAL:
                        return "GetPrincipalOperationForActorType";
                    case GET_METADATA:
                        return "GetMetadataOperationForActorType";
                    case GET_TEMPLATE:
                        return "GetTemplateTransferOperation";
                    default:
                        return "UnboundOperation";
                }
            }
        }
        return null;
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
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

        // Add parent members at the END (child's own members come first with lower ordinals)
        for (EnumerationMember member : psmParent.getMembers()) {
            if (!existingNames.contains(member.getName())) {
                EnumerationMember copy = EcoreUtil.copy(member);
                psmSubClass.getMembers().add(copy);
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

        for (TransferObjectRelation rel : psmParent.getRelations()) {
            if (!existingNames.contains(rel.getName())) {
                TransferObjectRelation copy = EcoreUtil.copy(rel);
                psmSubClass.getRelations().add(copy);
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
}
