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

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmModelExtensions;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.meta.psm.accesspoint.MappedActorType;
import hu.blackbelt.judo.meta.psm.data.BoundOperation;
import hu.blackbelt.judo.meta.psm.data.OperationBody;
import hu.blackbelt.judo.meta.psm.service.BoundTransferOperation;
import hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType;
import hu.blackbelt.judo.meta.psm.service.Parameter;
import hu.blackbelt.judo.meta.psm.service.TransferOperationBehaviour;
import hu.blackbelt.judo.meta.psm.service.TransferOperationBehaviourType;
import hu.blackbelt.judo.meta.psm.service.UnboundOperation;
import hu.blackbelt.judo.meta.psm.type.Cardinality;
import hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmEntityTypeExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmNamespaceElementExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.EsmTransferObjectTypeExtensions;
import hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper;
import hu.blackbelt.judo.zeta.annotation.*;

import static hu.blackbelt.judo.tatami.esm2psm.zeta.Esm2PsmTransformationRuleNames.*;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Zeta transformation rules for ESM operations.
 *
 * <p>ETL Source: transformations/psm/modules/service/operation.etl</p>
 */
@TransformationContext(
    source = Operation.class,
    target = hu.blackbelt.judo.meta.psm.data.BoundOperation.class
)
public class OperationRules {

    private static final Logger LOG = LoggerFactory.getLogger(OperationRules.class);

    public OperationRules() {
        // Required by Zeta framework
    }

    // ==================== Actor Operations ====================

    /**
     * Create _metadata operation for ActorType.
     * ETL equivalent: CreateGetMetadataOperationForActorType
     */
    @TransformRule(
        name = "CreateGetMetadataOperationForActorType",
        description = "Create _metadata operation for ActorType"
    )
    @Greedy
    @Transform(type = ActorType.class)
    @Guard(method = "shouldGenerateBehaviours")
    public TransformFunction<ActorType, UnboundOperation> createGetMetadataOperationForActorType() {
        return (source, ctx) -> {
            UnboundOperation target = ctx.create(UnboundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_GET_METADATA_OPERATION_FOR_ACTOR_TYPE, ctx);
            target.setName("_metadata");

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(behaviour, source, SUFFIX_GET_METADATA_OPERATION_FOR_ACTOR_TYPE_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.GET_METADATA);

            // Get PSM actor and set owner
            hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType psmActor = getPSMActorType(source, ctx);
            if (psmActor != null) {
                behaviour.setOwner(psmActor);
                target.setBehaviour(behaviour);

                // Add output parameter
                Parameter output = ctx.create(Parameter.class);
                // Set ETL-compatible XMI ID
                TransformationHelper.setElementId(output, source, SUFFIX_GET_METADATA_OPERATION_OUTPUT_PARAMETER_FOR_ACTOR_TYPE, ctx);
                output.setName("output");
                output.setType(ctx.executeParentRule("CreateMetadataType", source));
                output.setWrapAsOptional(false);

                Cardinality cardinality = ctx.create(Cardinality.class);
                // Set ETL-compatible XMI ID
                TransformationHelper.setElementId(cardinality, source, SUFFIX_GET_METADATA_OPERATION_OUTPUT_PARAMETER_FOR_ACTOR_TYPE_CARDINALITY, ctx);
                cardinality.setLower(0);
                cardinality.setUpper(1);
                output.setCardinality(cardinality);

                target.setOutput(output);

                // Add to actor's operations
                TransformationHelper.addOperationToActor(psmActor, target);
            }

            LOG.debug("Created GetMetadataOperation for ActorType: {}", source.getName());
            return target;
        };
    }

    /**
     * Create _principal operation for ActorType.
     * ETL equivalent: CreateGetPrincipalOperationForActorType
     */
    @TransformRule(
        name = "CreateGetPrincipalOperationForActorType",
        description = "Create _principal operation for ActorType"
    )
    @Greedy
    @Transform(type = ActorType.class)
    @Guard(method = "shouldGeneratePrincipalOperation")
    public TransformFunction<ActorType, UnboundOperation> createGetPrincipalOperationForActorType() {
        return (source, ctx) -> {
            UnboundOperation target = ctx.create(UnboundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_GET_PRINCIPAL_OPERATION_FOR_ACTOR_TYPE, ctx);
            target.setName("_principal");

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(behaviour, source, SUFFIX_GET_PRINCIPAL_OPERATION_FOR_ACTOR_TYPE_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.GET_PRINCIPAL);

            // Get PSM actor and set owner
            hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType psmActor = getPSMActorType(source, ctx);
            if (psmActor != null) {
                behaviour.setOwner(psmActor);
                target.setBehaviour(behaviour);

                // Add output parameter
                Parameter output = ctx.create(Parameter.class);
                // Set ETL-compatible XMI ID
                TransformationHelper.setElementId(output, source, SUFFIX_GET_PRINCIPAL_OPERATION_OUTPUT_PARAMETER_FOR_ACTOR_TYPE, ctx);
                output.setName("output");
                output.setWrapAsOptional(false);

                // Get principal's PSM TO type
                if (source.getPrincipal() != null) {
                    output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            source.getPrincipal(), ctx));
                }

                Cardinality cardinality = ctx.create(Cardinality.class);
                // Set ETL-compatible XMI ID
                TransformationHelper.setElementId(cardinality, source, SUFFIX_GET_PRINCIPAL_OPERATION_OUTPUT_PARAMETER_FOR_ACTOR_TYPE_CARDINALITY, ctx);
                cardinality.setLower(0);
                cardinality.setUpper(1);
                output.setCardinality(cardinality);

                target.setOutput(output);

                // Add to actor's operations
                TransformationHelper.addOperationToActor(psmActor, target);
            }

            LOG.debug("Created GetPrincipalOperation for ActorType: {}", source.getName());
            return target;
        };
    }

    // ==================== Entity/TO Operations ====================

    /**
     * Create BoundOperation for Operation on EntityType.
     * ETL equivalent: CreateBoundOperation
     */
    @TransformRule(
        name = "CreateBoundOperation",
        description = "Transform ESM Operation on EntityType to PSM BoundOperation"
    )
    @Transform(type = Operation.class)
    @Guard(method = "isBoundOperationOnEntity")
    public TransformFunction<Operation, BoundOperation> createBoundOperation() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_BOUND_OPERATION, ctx);
            target.setName(source.getName());
            target.setAbstract(source.getOperationType() == OperationType.ABSTRACT);

            // Set implementation if not abstract
            if (source.getOperationType() != OperationType.ABSTRACT) {
                OperationBody body = ctx.executeParentRule("CreateOperationBody", source);
                if (body != null) {
                    target.setImplementation(body);
                }
            }

            // Set instance representation
            EntityType entityType = (EntityType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType defaultTO =
                    ctx.executeParentRule("CreateDefaultMappedTransferObjectTypeForEntity", entityType);
            if (defaultTO != null) {
                target.setInstanceRepresentation(defaultTO);
            }

            // NOTE: Parameters are NOT created inline here (unlike earlier Zeta implementation).
            // ETL's CreateBoundOperation does not create parameters inline either.
            // Parameters are created by the standalone CreateParameter greedy rule,
            // which assigns them to the BoundOperation's input/output/faults.

            // Add to entity's operations
            hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                    EsmEntityTypeExtensions.getPSMEquivalent(entityType, ctx);
            if (psmEntity != null) {
                TransformationHelper.addOperationToEntity(psmEntity, target);
            }

            LOG.debug("Created BoundOperation: {}", target.getName());
            return target;
        };
    }

    /**
     * Create OperationBody for Operation.
     * ETL equivalent: CreateOperationBody
     */
    @TransformRule(
        name = "CreateOperationBody",
        description = "Create OperationBody for Operation"
    )
    @Lazy
    @Transform(type = Operation.class)
    public TransformFunction<Operation, OperationBody> createOperationBody() {
        return (source, ctx) -> {
            OperationBody target = ctx.create(OperationBody.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_OPERATION_BODY, ctx);
            target.setBody(source.getBody());
            target.setStateful(source.isStateful());
            target.setCustomImplementation(source.isCustomImplementation()
                    && source.getOperationType() != OperationType.ABSTRACT);

            LOG.debug("Created OperationBody for: {}", source.getName());
            return target;
        };
    }

    /**
     * Create BoundTransferOperation in default TO for entity operations.
     * ETL equivalent: CreateBoundTransferOperationInDefaultTransferObjectType
     */
    @TransformRule(
        name = "CreateBoundTransferOperationInDefaultTransferObjectType",
        description = "Create BoundTransferOperation in default TO"
    )
    @Transform(type = Operation.class)
    @Guard(method = "isBoundOperationOnEntity")
    public TransformFunction<Operation, BoundTransferOperation> createBoundTransferOperationInDefaultTransferObjectType() {
        return (source, ctx) -> {
            BoundTransferOperation target = ctx.create(BoundTransferOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_BOUND_TRANSFER_OPERATION_IN_DEFAULT_TO, ctx);
            target.setName(source.getName());

            // Set binding to the BoundOperation (use executeParentRule to get specific rule result)
            BoundOperation boundOp = ctx.executeParentRule("CreateBoundOperation", source);
            if (boundOp != null) {
                target.setBinding(boundOp);
            }

            // Handle input parameter
            if (source.getInput() != null) {
                Parameter input = ctx.create(Parameter.class);
                // Set ETL-compatible XMI ID
                TransformationHelper.setElementId(input, source, SUFFIX_BOUND_TRANSFER_OPERATION_IN_DEFAULT_TO_INPUT, ctx);
                // Get name directly from ESM parameter
                input.setName(source.getInput().getName());
                // Get type from target's PSM equivalent
                if (source.getInput().getTarget() instanceof TransferObjectType) {
                    input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) source.getInput().getTarget(), ctx));
                }
                Cardinality inputCard = ctx.create(Cardinality.class);
                // Set ETL-compatible XMI ID
                TransformationHelper.setElementId(inputCard, source, SUFFIX_BOUND_TRANSFER_OPERATION_IN_DEFAULT_TO_INPUT_CARDINALITY, ctx);
                inputCard.setLower(source.getInput().getLower());
                inputCard.setUpper(source.getInput().getUpper());
                input.setCardinality(inputCard);
                // wrapAsOptional depends on whether target is mapped
                boolean isUnmappedTarget = false;
                if (source.getInput().getTarget() instanceof TransferObjectType) {
                    TransferObjectType targetTO = (TransferObjectType) source.getInput().getTarget();
                    isUnmappedTarget = targetTO.getMapping() == null;
                }
                if (isUnmappedTarget) {
                    input.setWrapAsOptional(source.getInput().isWrapAsOptional());
                } else {
                    input.setWrapAsOptional(false);
                }
                target.setInput(input);
            }

            // Handle output parameter
            if (source.getOutput() != null) {
                Parameter output = ctx.create(Parameter.class);
                // Set ETL-compatible XMI ID
                TransformationHelper.setElementId(output, source, SUFFIX_BOUND_TRANSFER_OPERATION_IN_DEFAULT_TO_OUTPUT, ctx);
                // Get name directly from ESM parameter
                output.setName(source.getOutput().getName());
                // Get type from target's PSM equivalent
                if (source.getOutput().getTarget() instanceof TransferObjectType) {
                    output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) source.getOutput().getTarget(), ctx));
                }
                Cardinality outputCard = ctx.create(Cardinality.class);
                // Set ETL-compatible XMI ID
                TransformationHelper.setElementId(outputCard, source, SUFFIX_BOUND_TRANSFER_OPERATION_IN_DEFAULT_TO_OUTPUT_CARDINALITY, ctx);
                outputCard.setLower(source.getOutput().getLower());
                outputCard.setUpper(source.getOutput().getUpper());
                output.setCardinality(outputCard);
                output.setWrapAsOptional(false);
                target.setOutput(output);
            }

            // Handle faults - set XMI IDs matching ETL pattern: BoundTransferOperationInDefaultTransferObjectType/Fault/{faultName}
            String sourceId = TransformationHelper.getEsmId(source);
            for (hu.blackbelt.judo.meta.esm.operation.Parameter fault : source.getFaults()) {
                Parameter psmFault = ctx.create(Parameter.class);
                // Set XMI ID for fault parameter
                String faultXmiId = "(esm/" + sourceId + ")/BoundTransferOperationInDefaultTransferObjectType/Fault/" + fault.getName();
                ctx.setElementId(psmFault, faultXmiId);
                // Get name directly from ESM parameter
                psmFault.setName(fault.getName());
                // Get type from target's PSM equivalent
                if (fault.getTarget() instanceof TransferObjectType) {
                    psmFault.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) fault.getTarget(), ctx));
                }
                Cardinality faultCard = ctx.create(Cardinality.class);
                // Set XMI ID for fault cardinality
                ctx.setElementId(faultCard, faultXmiId + "/Cardinality");
                faultCard.setLower(1);
                faultCard.setUpper(1);
                psmFault.setCardinality(faultCard);
                psmFault.setWrapAsOptional(false);
                target.getFaults().add(psmFault);
            }

            target.setUpdateOnResult(isUpdateAllowed(source));
            target.setDeleteOnResult(isDeleteAllowed(source));

            // Add to default TO's operations
            EntityType entityType = (EntityType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType defaultTO =
                    ctx.executeParentRule("CreateDefaultMappedTransferObjectTypeForEntity", entityType);
            if (defaultTO != null) {
                TransformationHelper.addOperationToTransferObject(defaultTO, target);
            }

            LOG.debug("Created BoundTransferOperationInDefaultTO: {}", target.getName());
            return target;
        };
    }

    /**
     * Create BoundTransferOperation for MAPPED operations on TransferObjectType.
     * ETL equivalent: CreateBoundTransferOperation
     */
    @TransformRule(
        name = "CreateBoundTransferOperation",
        description = "Create BoundTransferOperation for MAPPED operation on TO"
    )
    @Greedy
    @Transform(type = Operation.class)
    @Guard(method = "isMappedOperation")
    public TransformFunction<Operation, BoundTransferOperation> createBoundTransferOperation() {
        return (source, ctx) -> {
            BoundTransferOperation target = ctx.create(BoundTransferOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, "BoundTransferOperation", ctx);
            target.setName(source.getName());

            // Resolve the binding operation
            TransferObjectType container = (TransferObjectType) source.eContainer();
            java.util.Optional<Operation> resolvedBinding = EsmUtils.resolveBindingOfOperation(container, source);
            if (resolvedBinding.isPresent()) {
                // ZETA: Use named equivalent for explicit rule resolution
                BoundOperation boundOp = ctx.equivalent(resolvedBinding.get(), CREATE_BOUND_OPERATION);
                if (boundOp != null) {
                    target.setBinding(boundOp);
                }
            }

            // NOTE: Parameters are NOT created inline here.
            // ETL's CreateBoundTransferOperation does not create parameters either.
            // Parameters are assigned to BoundOperation by the standalone CreateParameter rule.

            // Set update and delete on result flags
            target.setUpdateOnResult(isUpdateAllowed(source));
            target.setDeleteOnResult(isDeleteAllowed(source));

            // Add to parent TO's operations
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created BoundTransferOperation: {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for CreateBoundTransferOperation.
     * ETL guard: generateOperations and s.operationType == ESM!OperationType#MAPPED
     */
    public boolean isMappedOperation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Boolean generateOperations = ctx.getAttribute("generateOperations");
        if (generateOperations == null || !generateOperations) {
            return false;
        }
        if (!(eObject instanceof Operation)) {
            return false;
        }
        Operation op = (Operation) eObject;
        return op.getOperationType() == OperationType.MAPPED;
    }

    /**
     * Guard for CreateOperationBody - excludes operations that don't get OperationBodies in ETL.
     * In ETL, CreateOperationBody is @lazy @greedy but only certain rules call
     * s.equivalent("CreateOperationBody"):
     *   - CreateBoundOperation (non-STATIC, non-ABSTRACT on EntityType)
     *   - CreateInstanceOperation (INSTANCE on non-EntityType)
     *   - CreateUnboundTransferOperationInDefaultTransferObjectType (STATIC on EntityType)
     *   - CreateInPlaceUnboundOperation (STATIC on non-EntityType)
     * MAPPED and ABSTRACT operations never get OperationBodies in ETL.
     * Since Zeta's @Greedy may auto-trigger despite @Lazy, we explicitly exclude them.
     */
    public boolean isNonMappedOperation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof Operation)) {
            return false;
        }
        Operation op = (Operation) eObject;
        return op.getOperationType() != OperationType.MAPPED
                && op.getOperationType() != OperationType.ABSTRACT;
    }

    /**
     * Create BoundOperation for instance operation on TransferObjectType (not EntityType).
     * ETL equivalent: CreateInstanceOperation
     */
    @TransformRule(
        name = "CreateInstanceOperation",
        description = "Create BoundOperation for instance operation on TO"
    )
    @Greedy
    @Transform(type = Operation.class)
    @Guard(method = "isInstanceOperationOnTO")
    public TransformFunction<Operation, BoundOperation> createInstanceOperation() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, "InstanceOperation", ctx);

            TransferObjectType container = (TransferObjectType) source.eContainer();
            String fqName = getNamespaceElementFQName(container).replace("::", "_");
            target.setName("_instanceOperation" + capitalize(source.getName()) + "For" + capitalize(fqName));
            target.setDocumentation(source.getDocumentation());

            target.setAbstract(false);

            // Set implementation
            OperationBody body = ctx.executeParentRule("CreateOperationBody", source);
            if (body != null) {
                target.setImplementation(body);
            }

            // Set instance representation
            target.setInstanceRepresentation((MappedTransferObjectType)
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx));

            // Handle input parameter - must match CreateInstanceTransferOperation's parameters
            // ETL's CreateInstanceTransferOperationParameter sets wrapAsOptional = false
            if (source.getInput() != null) {
                hu.blackbelt.judo.meta.esm.operation.Parameter esmInput = source.getInput();
                Parameter input = ctx.create(Parameter.class);
                // ETL uses discriminated pattern for parameters
                TransformationHelper.setDiscriminatedElementId(input, esmInput, SUFFIX_CREATE_INSTANCE_TRANSFER_OPERATION_PARAMETER, ctx);
                input.setName(esmInput.getName());
                if (esmInput.getTarget() instanceof TransferObjectType) {
                    input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) esmInput.getTarget(), ctx));
                }
                Cardinality inputCard = ctx.create(Cardinality.class);
                TransformationHelper.setElementId(inputCard, esmInput, SUFFIX_INSTANCE_TRANSFER_OPERATION_CARDINALITY, ctx);
                inputCard.setLower(esmInput.getLower());
                inputCard.setUpper(esmInput.getUpper());
                input.setCardinality(inputCard);
                input.setWrapAsOptional(false);
                target.setInput(input);
            }

            // Handle output parameter
            if (source.getOutput() != null) {
                hu.blackbelt.judo.meta.esm.operation.Parameter esmOutput = source.getOutput();
                Parameter output = ctx.create(Parameter.class);
                // ETL uses discriminated pattern for parameters
                TransformationHelper.setDiscriminatedElementId(output, esmOutput, SUFFIX_CREATE_INSTANCE_TRANSFER_OPERATION_PARAMETER, ctx);
                output.setName(esmOutput.getName());
                if (esmOutput.getTarget() instanceof TransferObjectType) {
                    output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) esmOutput.getTarget(), ctx));
                }
                Cardinality outputCard = ctx.create(Cardinality.class);
                TransformationHelper.setElementId(outputCard, esmOutput, SUFFIX_INSTANCE_TRANSFER_OPERATION_CARDINALITY, ctx);
                outputCard.setLower(esmOutput.getLower());
                outputCard.setUpper(esmOutput.getUpper());
                output.setCardinality(outputCard);
                output.setWrapAsOptional(false);
                target.setOutput(output);
            }

            // Handle faults
            for (hu.blackbelt.judo.meta.esm.operation.Parameter fault : source.getFaults()) {
                Parameter psmFault = ctx.create(Parameter.class);
                // ETL uses discriminated pattern for parameters
                TransformationHelper.setDiscriminatedElementId(psmFault, fault, SUFFIX_CREATE_INSTANCE_TRANSFER_OPERATION_PARAMETER, ctx);
                psmFault.setName(fault.getName());
                if (fault.getTarget() instanceof TransferObjectType) {
                    psmFault.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) fault.getTarget(), ctx));
                }
                Cardinality faultCard = ctx.create(Cardinality.class);
                TransformationHelper.setElementId(faultCard, fault, SUFFIX_INSTANCE_TRANSFER_OPERATION_CARDINALITY, ctx);
                faultCard.setLower(1);
                faultCard.setUpper(1);
                psmFault.setCardinality(faultCard);
                psmFault.setWrapAsOptional(false);
                target.getFaults().add(psmFault);
            }

            // Add to entity's operations
            if (container.getMapping() != null && container.getMapping().getTarget() instanceof EntityType) {
                EntityType mappedEntity = (EntityType) container.getMapping().getTarget();
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(mappedEntity, ctx);
                if (psmEntity != null) {
                    TransformationHelper.addOperationToEntity(psmEntity, target);
                }
            }

            LOG.debug("Created InstanceOperation: {}", target.getName());
            return target;
        };
    }

    /**
     * Create BoundTransferOperation for instance operation on TransferObjectType (not EntityType).
     * ETL equivalent: CreateInstanceTransferOperation
     */
    @TransformRule(
        name = "CreateInstanceTransferOperation",
        description = "Create BoundTransferOperation for instance operation on TO"
    )
    @Greedy
    @Transform(type = Operation.class)
    @Guard(method = "isInstanceOperationOnTO")
    public TransformFunction<Operation, BoundTransferOperation> createInstanceTransferOperation() {
        return (source, ctx) -> {
            BoundTransferOperation target = ctx.create(BoundTransferOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_INSTANCE_TRANSFER_OPERATION, ctx);
            target.setName(source.getName());
            target.setDocumentation(source.getDocumentation());

            // Set binding to the BoundOperation from CreateInstanceOperation
            BoundOperation boundOp = ctx.executeParentRule("CreateInstanceOperation", source);
            if (boundOp != null) {
                target.setBinding(boundOp);
            }

            // Handle input parameter
            if (source.getInput() != null) {
                Parameter input = ctx.create(Parameter.class);
                // Set ETL-compatible XMI ID
                TransformationHelper.setElementId(input, source, SUFFIX_INSTANCE_TRANSFER_OPERATION_INPUT, ctx);
                input.setName(source.getInput().getName());
                if (source.getInput().getTarget() instanceof TransferObjectType) {
                    input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) source.getInput().getTarget(), ctx));
                }
                Cardinality inputCard = ctx.create(Cardinality.class);
                // Set ETL-compatible XMI ID
                TransformationHelper.setElementId(inputCard, source, SUFFIX_INSTANCE_TRANSFER_OPERATION_CARDINALITY, ctx);
                inputCard.setLower(source.getInput().getLower());
                inputCard.setUpper(source.getInput().getUpper());
                input.setCardinality(inputCard);
                // wrapAsOptional depends on whether target is mapped
                boolean isUnmappedTarget = false;
                if (source.getInput().getTarget() instanceof TransferObjectType) {
                    TransferObjectType targetTO = (TransferObjectType) source.getInput().getTarget();
                    isUnmappedTarget = targetTO.getMapping() == null;
                }
                if (isUnmappedTarget) {
                    input.setWrapAsOptional(source.getInput().isWrapAsOptional());
                } else {
                    input.setWrapAsOptional(false);
                }
                target.setInput(input);
            }

            // Handle output parameter
            if (source.getOutput() != null) {
                hu.blackbelt.judo.meta.esm.operation.Parameter esmOutput = source.getOutput();
                Parameter output = ctx.create(Parameter.class);
                // ETL uses discriminated pattern for parameters
                TransformationHelper.setDiscriminatedElementId(output, esmOutput, SUFFIX_CREATE_INSTANCE_TRANSFER_OPERATION_PARAMETER, ctx);
                output.setName(esmOutput.getName());
                if (esmOutput.getTarget() instanceof TransferObjectType) {
                    output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) esmOutput.getTarget(), ctx));
                }
                Cardinality outputCard = ctx.create(Cardinality.class);
                TransformationHelper.setElementId(outputCard, esmOutput, SUFFIX_INSTANCE_TRANSFER_OPERATION_CARDINALITY, ctx);
                outputCard.setLower(esmOutput.getLower());
                outputCard.setUpper(esmOutput.getUpper());
                output.setCardinality(outputCard);
                output.setWrapAsOptional(false);
                target.setOutput(output);
            }

            // Handle faults
            for (hu.blackbelt.judo.meta.esm.operation.Parameter fault : source.getFaults()) {
                Parameter psmFault = ctx.create(Parameter.class);
                // ETL uses discriminated pattern for parameters
                TransformationHelper.setDiscriminatedElementId(psmFault, fault, SUFFIX_CREATE_INSTANCE_TRANSFER_OPERATION_PARAMETER, ctx);
                psmFault.setName(fault.getName());
                if (fault.getTarget() instanceof TransferObjectType) {
                    psmFault.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) fault.getTarget(), ctx));
                }
                Cardinality faultCard = ctx.create(Cardinality.class);
                TransformationHelper.setElementId(faultCard, fault, SUFFIX_INSTANCE_TRANSFER_OPERATION_CARDINALITY, ctx);
                faultCard.setLower(1);
                faultCard.setUpper(1);
                psmFault.setCardinality(faultCard);
                psmFault.setWrapAsOptional(false);
                target.getFaults().add(psmFault);
            }

            target.setUpdateOnResult(isUpdateAllowed(source));
            target.setDeleteOnResult(isDeleteAllowed(source));

            // Add to parent TO's operations
            TransferObjectType container = (TransferObjectType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created InstanceTransferOperation: {}", target.getName());
            return target;
        };
    }

    /**
     * Create UnboundOperation for static operation in default TO.
     * ETL equivalent: CreateUnboundTransferOperationInDefaultTransferObjectType
     */
    @TransformRule(
        name = "CreateUnboundTransferOperationInDefaultTransferObjectType",
        description = "Create UnboundOperation for static operation in default TO"
    )
    @Transform(type = Operation.class)
    @Guard(method = "isStaticOperationOnEntity")
    public TransformFunction<Operation, UnboundOperation> createUnboundTransferOperationInDefaultTransferObjectType() {
        return (source, ctx) -> {
            UnboundOperation target = ctx.create(UnboundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_UNBOUND_TRANSFER_OPERATION_IN_DEFAULT_TO, ctx);
            target.setName(source.getName());

            // Set implementation
            OperationBody body = ctx.executeParentRule("CreateOperationBody", source);
            if (body != null) {
                target.setImplementation(body);
            }

            // Handle input parameter
            if (source.getInput() != null) {
                hu.blackbelt.judo.meta.esm.operation.Parameter esmInput = source.getInput();
                Parameter input = ctx.create(Parameter.class);
                // ETL uses discriminated pattern for parameters
                TransformationHelper.setDiscriminatedElementId(input, esmInput, SUFFIX_CREATE_INSTANCE_TRANSFER_OPERATION_PARAMETER, ctx);
                input.setName(esmInput.getName());
                if (esmInput.getTarget() instanceof TransferObjectType) {
                    input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) esmInput.getTarget(), ctx));
                }
                Cardinality inputCard = ctx.create(Cardinality.class);
                TransformationHelper.setElementId(inputCard, esmInput, SUFFIX_INSTANCE_TRANSFER_OPERATION_CARDINALITY, ctx);
                inputCard.setLower(esmInput.getLower());
                inputCard.setUpper(esmInput.getUpper());
                input.setCardinality(inputCard);
                input.setWrapAsOptional(false);
                target.setInput(input);
            }

            // Handle output parameter
            if (source.getOutput() != null) {
                hu.blackbelt.judo.meta.esm.operation.Parameter esmOutput = source.getOutput();
                Parameter output = ctx.create(Parameter.class);
                // ETL uses discriminated pattern for parameters
                TransformationHelper.setDiscriminatedElementId(output, esmOutput, SUFFIX_CREATE_INSTANCE_TRANSFER_OPERATION_PARAMETER, ctx);
                output.setName(esmOutput.getName());
                if (esmOutput.getTarget() instanceof TransferObjectType) {
                    output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) esmOutput.getTarget(), ctx));
                }
                Cardinality outputCard = ctx.create(Cardinality.class);
                TransformationHelper.setElementId(outputCard, esmOutput, SUFFIX_INSTANCE_TRANSFER_OPERATION_CARDINALITY, ctx);
                outputCard.setLower(esmOutput.getLower());
                outputCard.setUpper(esmOutput.getUpper());
                output.setCardinality(outputCard);
                output.setWrapAsOptional(false);
                target.setOutput(output);
            }

            // Handle faults
            for (hu.blackbelt.judo.meta.esm.operation.Parameter fault : source.getFaults()) {
                Parameter psmFault = ctx.create(Parameter.class);
                // ETL uses discriminated pattern for parameters
                TransformationHelper.setDiscriminatedElementId(psmFault, fault, SUFFIX_CREATE_INSTANCE_TRANSFER_OPERATION_PARAMETER, ctx);
                psmFault.setName(fault.getName());
                if (fault.getTarget() instanceof TransferObjectType) {
                    psmFault.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) fault.getTarget(), ctx));
                }
                Cardinality faultCard = ctx.create(Cardinality.class);
                TransformationHelper.setElementId(faultCard, fault, SUFFIX_INSTANCE_TRANSFER_OPERATION_CARDINALITY, ctx);
                faultCard.setLower(1);
                faultCard.setUpper(1);
                psmFault.setCardinality(faultCard);
                psmFault.setWrapAsOptional(false);
                target.getFaults().add(psmFault);
            }

            target.setInitializer(source.isInitializer());
            target.setUpdateOnResult(isUpdateAllowed(source));
            target.setDeleteOnResult(isDeleteAllowed(source));

            // Add to default TO's operations
            EntityType entityType = (EntityType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType defaultTO =
                    ctx.executeParentRule("CreateDefaultMappedTransferObjectTypeForEntity", entityType);
            if (defaultTO != null) {
                TransformationHelper.addOperationToTransferObject(defaultTO, target);
            }

            LOG.debug("Created UnboundTransferOperationInDefaultTO: {}", target.getName());
            return target;
        };
    }

    /**
     * Create validation operation for operation input.
     * ETL equivalent: CreateValidateUnboundOperationForOperation
     * Creates a validation operation for operations with unmapped input types.
     */
    @TransformRule(
        name = "CreateValidateUnboundOperationForOperation",
        description = "Create validation operation for operation input"
    )
    @Greedy
    @Transform(type = Operation.class)
    @Guard(method = "isValidateOperationInputSupported")
    public TransformFunction<Operation, UnboundOperation> createValidateUnboundOperationForOperation() {
        return (source, ctx) -> {
            UnboundOperation target = ctx.create(UnboundOperation.class);
            // Set ETL-compatible XMI ID (ETL uses CreateValidateUnboundOperationForOperation)
            TransformationHelper.setElementId(target, source, SUFFIX_CREATE_VALIDATE_UNBOUND_OPERATION_FOR_OP, ctx);
            target.setName("_validateOperationInputFor" + capitalize(source.getName()));

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            TransformationHelper.setElementId(behaviour, source, SUFFIX_CREATE_VALIDATE_UNBOUND_OPERATION_FOR_OP_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.VALIDATE_OPERATION_INPUT);
            // Owner is the PSM transfer operation equivalent based on operation type and container
            EObject owner = getPSMTransferOperationEquivalent(source, ctx);
            if (owner instanceof hu.blackbelt.judo.meta.psm.namespace.NamedElement) {
                behaviour.setOwner((hu.blackbelt.judo.meta.psm.namespace.NamedElement) owner);
            }
            target.setBehaviour(behaviour);

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            TransformationHelper.setElementId(input, source, SUFFIX_CREATE_VALIDATE_UNBOUND_OPERATION_FOR_OP_INPUT, ctx);
            input.setName("input");
            if (source.getInput().getTarget() instanceof TransferObjectType) {
                input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getInput().getTarget(), ctx));
            }
            input.setWrapAsOptional(false);
            Cardinality inputCard = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(inputCard, source, SUFFIX_CREATE_VALIDATE_UNBOUND_OPERATION_FOR_OP_INPUT_CARDINALITY, ctx);
            inputCard.setLower(1);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            TransformationHelper.setElementId(output, source, SUFFIX_CREATE_VALIDATE_UNBOUND_OPERATION_FOR_OP_OUTPUT, ctx);
            output.setName("output");
            if (source.getInput().getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getInput().getTarget(), ctx));
            }
            output.setWrapAsOptional(false);
            Cardinality outputCard = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(outputCard, source, SUFFIX_CREATE_VALIDATE_UNBOUND_OPERATION_FOR_OP_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to container's operations
            if (source.eContainer() instanceof EntityType) {
                hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType defaultTO =
                        ctx.executeParentRule("CreateDefaultMappedTransferObjectTypeForEntity",
                                (EntityType) source.eContainer());
                if (defaultTO != null) {
                    TransformationHelper.addOperationToTransferObject(defaultTO, target);
                }
            } else if (source.eContainer() instanceof TransferObjectType) {
                hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                        EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                                (TransferObjectType) source.eContainer(), ctx);
                if (psmTO != null) {
                    TransformationHelper.addOperationToTransferObject(psmTO, target);
                }
            }

            LOG.debug("Created ValidateUnboundOperationForOperation: {}", target.getName());
            return target;
        };
    }

    /**
     * Create UnboundOperation for static operation on TO.
     * ETL equivalent: CreateInPlaceUnboundOperation
     */
    @TransformRule(
        name = "CreateInPlaceUnboundOperation",
        description = "Create UnboundOperation for static operation on TO"
    )
    @Transform(type = Operation.class)
    @Guard(method = "isStaticOperationOnTO")
    public TransformFunction<Operation, UnboundOperation> createInPlaceUnboundOperation() {
        return (source, ctx) -> {
            UnboundOperation target = ctx.create(UnboundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_IN_PLACE_UNBOUND_OPERATION, ctx);
            target.setName(source.getName());

            // Set implementation
            OperationBody body = ctx.executeParentRule("CreateOperationBody", source);
            if (body != null) {
                target.setImplementation(body);
            }

            // Handle input parameter
            if (source.getInput() != null) {
                Parameter input = ctx.create(Parameter.class);
                input.setName(source.getInput().getName());
                if (source.getInput().getTarget() instanceof TransferObjectType) {
                    input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) source.getInput().getTarget(), ctx));
                }
                Cardinality inputCard = ctx.create(Cardinality.class);
                inputCard.setLower(source.getInput().getLower());
                inputCard.setUpper(source.getInput().getUpper());
                input.setCardinality(inputCard);
                input.setWrapAsOptional(false);
                target.setInput(input);
            }

            // Handle output parameter
            if (source.getOutput() != null) {
                Parameter output = ctx.create(Parameter.class);
                output.setName(source.getOutput().getName());
                if (source.getOutput().getTarget() instanceof TransferObjectType) {
                    output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) source.getOutput().getTarget(), ctx));
                }
                Cardinality outputCard = ctx.create(Cardinality.class);
                outputCard.setLower(source.getOutput().getLower());
                outputCard.setUpper(source.getOutput().getUpper());
                output.setCardinality(outputCard);
                output.setWrapAsOptional(false);
                target.setOutput(output);
            }

            // Handle faults
            for (hu.blackbelt.judo.meta.esm.operation.Parameter fault : source.getFaults()) {
                Parameter psmFault = ctx.create(Parameter.class);
                psmFault.setName(fault.getName());
                if (fault.getTarget() instanceof TransferObjectType) {
                    psmFault.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                            (TransferObjectType) fault.getTarget(), ctx));
                }
                Cardinality faultCard = ctx.create(Cardinality.class);
                faultCard.setLower(1);
                faultCard.setUpper(1);
                psmFault.setCardinality(faultCard);
                psmFault.setWrapAsOptional(false);
                target.getFaults().add(psmFault);
            }

            target.setInitializer(source.isInitializer());
            target.setUpdateOnResult(isUpdateAllowed(source));
            target.setDeleteOnResult(isDeleteAllowed(source));

            // Add to TO's operations
            TransferObjectType tot = (TransferObjectType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMEquivalent(tot, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created InPlaceUnboundOperation: {}", target.getName());
            return target;
        };
    }

    // ==================== Access Operations ====================

    /**
     * Create list operation for Access.
     * ETL equivalent: CreateListUnboundOperation
     */
    @TransformRule(
        name = "CreateListUnboundOperation",
        description = "Create list operation for Access"
    )
    @Greedy
    @Transform(type = Access.class)
    @Guard(method = "isListSupportedAccess")
    public TransformFunction<Access, UnboundOperation> createListUnboundOperation() {
        return (source, ctx) -> {
            UnboundOperation target = ctx.create(UnboundOperation.class);
            ctx.setElementId(target, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_LIST_UNBOUND_OPERATION);
            target.setName("_list" + capitalize(source.getName()));

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            ctx.setElementId(behaviour, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_LIST_UNBOUND_OPERATION_BEHAVIOUR);
            behaviour.setBehaviourType(TransferOperationBehaviourType.LIST);

            // Get PSM relation for the access
            hu.blackbelt.judo.meta.psm.service.TransferObjectRelation psmRelation =
                    ctx.equivalent(source, hu.blackbelt.judo.meta.psm.service.TransferObjectRelation.class);
            if (psmRelation != null) {
                behaviour.setOwner(psmRelation);
                target.setUpdateOnResult(psmRelation.isEmbeddedUpdate());
                target.setDeleteOnResult(psmRelation.isEmbeddedDelete());
            }
            target.setBehaviour(behaviour);

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            ctx.setElementId(input, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_LIST_UNBOUND_OPERATION_INPUT);
            input.setName("input");
            input.setWrapAsOptional(false);
            // Set input type to QueryCustomizer for the target TransferObjectType
            if (source.getTarget() != null && source.getTarget() instanceof TransferObjectType) {
                UnmappedTransferObjectType qcType = ctx.executeParentRule(
                        CREATE_QUERY_CUSTOMIZER_TYPE, (TransferObjectType) source.getTarget());
                input.setType(qcType);
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            ctx.setElementId(inputCard, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_LIST_UNBOUND_OPERATION_INPUT_CARDINALITY);
            inputCard.setLower(0);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            ctx.setElementId(output, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_LIST_UNBOUND_OPERATION_OUTPUT);
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() != null && source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            ctx.setElementId(outputCard, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_LIST_UNBOUND_OPERATION_OUTPUT_CARDINALITY);
            outputCard.setLower(source.getLower());
            outputCard.setUpper(source.getUpper());
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to actor's operations
            if (source.eContainer() instanceof ActorType) {
                hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType psmActor =
                        getPSMActorType((ActorType) source.eContainer(), ctx);
                if (psmActor != null) {
                    TransformationHelper.addOperationToActor(psmActor, target);
                }
            }

            LOG.debug("Created ListUnboundOperation: {}", target.getName());
            return target;
        };
    }

    /**
     * Create create operation for Access.
     * ETL equivalent: CreateCreateUnboundOperationForAccess
     */
    @TransformRule(
        name = "CreateCreateUnboundOperationForAccess",
        description = "Create create operation for Access"
    )
    @Greedy
    @Transform(type = Access.class)
    @Guard(method = "isCreateSupportedAccess")
    public TransformFunction<Access, UnboundOperation> createCreateUnboundOperationForAccess() {
        return (source, ctx) -> {
            UnboundOperation target = ctx.create(UnboundOperation.class);
            ctx.setElementId(target, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_CREATE_UNBOUND_OPERATION_FOR_ACCESS);
            target.setName("_createInstance" + capitalize(source.getName()));

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            ctx.setElementId(behaviour, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_CREATE_UNBOUND_OPERATION_FOR_ACCESS_BEHAVIOUR);
            behaviour.setBehaviourType(TransferOperationBehaviourType.CREATE_INSTANCE);

            // Get PSM relation for the access
            hu.blackbelt.judo.meta.psm.service.TransferObjectRelation psmRelation =
                    ctx.equivalent(source, hu.blackbelt.judo.meta.psm.service.TransferObjectRelation.class);
            if (psmRelation != null) {
                behaviour.setOwner(psmRelation);
                target.setUpdateOnResult(psmRelation.isEmbeddedUpdate());
                target.setDeleteOnResult(psmRelation.isEmbeddedDelete());
            }
            target.setBehaviour(behaviour);

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            ctx.setElementId(input, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_CREATE_UNBOUND_OPERATION_FOR_ACCESS_INPUT);
            input.setName("input");
            input.setWrapAsOptional(false);
            if (source.getTarget() != null && source.getTarget() instanceof TransferObjectType) {
                input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            ctx.setElementId(inputCard, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_CREATE_UNBOUND_OPERATION_FOR_ACCESS_INPUT_CARDINALITY);
            inputCard.setLower(1);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            ctx.setElementId(output, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_CREATE_UNBOUND_OPERATION_FOR_ACCESS_OUTPUT);
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() != null && source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            ctx.setElementId(outputCard, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_CREATE_UNBOUND_OPERATION_FOR_ACCESS_OUTPUT_CARDINALITY);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to actor's operations
            if (source.eContainer() instanceof ActorType) {
                hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType psmActor =
                        getPSMActorType((ActorType) source.eContainer(), ctx);
                if (psmActor != null) {
                    TransformationHelper.addOperationToActor(psmActor, target);
                }
            }

            LOG.debug("Created CreateUnboundOperationForAccess: {}", target.getName());
            return target;
        };
    }

    /**
     * Create validate create operation for Access.
     * ETL equivalent: CreateValidateCreateUnboundOperationForAccess
     */
    @TransformRule(
        name = "CreateValidateCreateUnboundOperationForAccess",
        description = "Create validate create operation for Access"
    )
    @Greedy
    @Transform(type = Access.class)
    @Guard(method = "isValidateCreateSupportedAccess")
    public TransformFunction<Access, UnboundOperation> createValidateCreateUnboundOperationForAccess() {
        return (source, ctx) -> {
            UnboundOperation target = ctx.create(UnboundOperation.class);
            ctx.setElementId(target, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_VALIDATE_CREATE_UNBOUND_OPERATION_FOR_ACCESS);
            target.setName("_validateCreateInstance" + capitalize(source.getName()));

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            ctx.setElementId(behaviour, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_VALIDATE_CREATE_UNBOUND_OPERATION_FOR_ACCESS_BEHAVIOUR);
            behaviour.setBehaviourType(TransferOperationBehaviourType.VALIDATE_CREATE);

            // Get PSM relation for the access
            hu.blackbelt.judo.meta.psm.service.TransferObjectRelation psmRelation =
                    ctx.equivalent(source, hu.blackbelt.judo.meta.psm.service.TransferObjectRelation.class);
            if (psmRelation != null) {
                behaviour.setOwner(psmRelation);
            }
            target.setBehaviour(behaviour);

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            ctx.setElementId(input, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_VALIDATE_CREATE_UNBOUND_OPERATION_FOR_ACCESS_INPUT);
            input.setName("input");
            input.setWrapAsOptional(false);
            if (source.getTarget() != null && source.getTarget() instanceof TransferObjectType) {
                input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            ctx.setElementId(inputCard, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_VALIDATE_CREATE_UNBOUND_OPERATION_FOR_ACCESS_INPUT_CARDINALITY);
            inputCard.setLower(1);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            ctx.setElementId(output, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_VALIDATE_CREATE_UNBOUND_OPERATION_FOR_ACCESS_OUTPUT);
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() != null && source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            ctx.setElementId(outputCard, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_VALIDATE_CREATE_UNBOUND_OPERATION_FOR_ACCESS_OUTPUT_CARDINALITY);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to actor's operations
            if (source.eContainer() instanceof ActorType) {
                hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType psmActor =
                        getPSMActorType((ActorType) source.eContainer(), ctx);
                if (psmActor != null) {
                    TransformationHelper.addOperationToActor(psmActor, target);
                }
            }

            LOG.debug("Created ValidateCreateUnboundOperationForAccess: {}", target.getName());
            return target;
        };
    }

    /**
     * Create export operation for Access.
     * ETL equivalent: CreateExportUnboundOperation
     */
    @TransformRule(
        name = "CreateExportUnboundOperation",
        description = "Create export operation for Access"
    )
    @Greedy
    @Transform(type = Access.class)
    @Guard(method = "isExportSupportedAccess")
    public TransformFunction<Access, UnboundOperation> createExportUnboundOperation() {
        return (source, ctx) -> {
            UnboundOperation target = ctx.create(UnboundOperation.class);
            ctx.setElementId(target, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_EXPORT_UNBOUND_OPERATION);
            target.setName("_export" + capitalize(source.getName()));

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            ctx.setElementId(behaviour, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_EXPORT_UNBOUND_OPERATION_BEHAVIOUR);
            behaviour.setBehaviourType(TransferOperationBehaviourType.EXPORT);

            // Get PSM relation for the access
            hu.blackbelt.judo.meta.psm.service.TransferObjectRelation psmRelation =
                    ctx.equivalent(source, hu.blackbelt.judo.meta.psm.service.TransferObjectRelation.class);
            if (psmRelation != null) {
                behaviour.setOwner(psmRelation);
            }
            target.setBehaviour(behaviour);
            target.setUpdateOnResult(false);
            target.setDeleteOnResult(false);

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            ctx.setElementId(input, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_EXPORT_UNBOUND_OPERATION_INPUT);
            input.setName("input");
            input.setWrapAsOptional(false);
            // Set input type to QueryCustomizer for the target TransferObjectType
            if (source.getTarget() != null && source.getTarget() instanceof TransferObjectType) {
                UnmappedTransferObjectType qcType = ctx.executeParentRule(
                        CREATE_QUERY_CUSTOMIZER_TYPE, (TransferObjectType) source.getTarget());
                input.setType(qcType);
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            ctx.setElementId(inputCard, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_EXPORT_UNBOUND_OPERATION_INPUT_CARDINALITY);
            inputCard.setLower(0);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            ctx.setElementId(output, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_EXPORT_UNBOUND_OPERATION_OUTPUT);
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() != null && source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            ctx.setElementId(outputCard, "(esm/" + TransformationHelper.getEsmId(source) + ")/" + SUFFIX_EXPORT_UNBOUND_OPERATION_OUTPUT_CARDINALITY);
            outputCard.setLower(source.getLower());
            outputCard.setUpper(source.getUpper());
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to actor's operations
            if (source.eContainer() instanceof ActorType) {
                hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType psmActor =
                        getPSMActorType((ActorType) source.eContainer(), ctx);
                if (psmActor != null) {
                    TransformationHelper.addOperationToActor(psmActor, target);
                }
            }

            LOG.debug("Created ExportUnboundOperation: {}", target.getName());
            return target;
        };
    }

    // ==================== RelationFeature Operations ====================

    /**
     * Create list operation for RelationFeature.
     * ETL equivalent: CreateListOperationForRelation
     */
    @TransformRule(
        name = SUFFIX_LIST_OPERATION_FOR_RELATION,
        description = "Create list operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isListSupportedRelation")
    public TransformFunction<RelationFeature, BoundOperation> createListOperationForRelation() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_LIST_OPERATION_FOR_RELATION, ctx);

            TransferObjectType container = (TransferObjectType) source.eContainer();
            String fqName = getNamespaceElementFQName(container).replace("::", "_");
            target.setName("_list" + capitalize(source.getName()) + "For" + capitalize(fqName));

            // Set instance representation
            target.setInstanceRepresentation((MappedTransferObjectType)
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx));

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(input, source, SUFFIX_LIST_OPERATION_FOR_RELATION_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            // Set input type to QueryCustomizer for the target TransferObjectType
            if (source.getTarget() instanceof TransferObjectType) {
                UnmappedTransferObjectType qcType = ctx.executeParentRule(
                        CREATE_QUERY_CUSTOMIZER_TYPE, (TransferObjectType) source.getTarget());
                input.setType(qcType);
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(inputCard, source, SUFFIX_LIST_OPERATION_FOR_RELATION_INPUT_CARDINALITY, ctx);
            inputCard.setLower(0);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(output, source, SUFFIX_LIST_OPERATION_FOR_RELATION_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(outputCard, source, SUFFIX_LIST_OPERATION_FOR_RELATION_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(source.getLower());
            outputCard.setUpper(source.getUpper());
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to entity's operations
            if (container.getMapping() != null && container.getMapping().getTarget() instanceof EntityType) {
                EntityType mappedEntity = (EntityType) container.getMapping().getTarget();
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(mappedEntity, ctx);
                if (psmEntity != null) {
                    TransformationHelper.addOperationToEntity(psmEntity, target);
                }
            }

            LOG.debug("Created ListOperationForRelation: {}", target.getName());
            return target;
        };
    }

    /**
     * Create create operation for RelationFeature.
     * ETL equivalent: CreateCreateOperationForRelationFeature
     */
    @TransformRule(
        name = "CreateCreateOperationForRelationFeature",
        description = "Create create operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isCreateSupportedRelation")
    public TransformFunction<RelationFeature, BoundOperation> createCreateOperationForRelationFeature() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_CREATE_OPERATION_FOR_RELATION, ctx);

            TransferObjectType container = (TransferObjectType) source.eContainer();
            String fqName = getNamespaceElementFQName(container).replace("::", "_");
            target.setName("_createInstance" + capitalize(source.getName()) + "For" + capitalize(fqName));

            // Set instance representation
            target.setInstanceRepresentation((MappedTransferObjectType)
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx));

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(input, source, SUFFIX_CREATE_OPERATION_FOR_RELATION_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(inputCard, source, SUFFIX_CREATE_OPERATION_FOR_RELATION_INPUT_CARDINALITY, ctx);
            inputCard.setLower(1);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(output, source, SUFFIX_CREATE_OPERATION_FOR_RELATION_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(outputCard, source, SUFFIX_CREATE_OPERATION_FOR_RELATION_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to entity's operations
            if (container.getMapping() != null && container.getMapping().getTarget() instanceof EntityType) {
                EntityType mappedEntity = (EntityType) container.getMapping().getTarget();
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(mappedEntity, ctx);
                if (psmEntity != null) {
                    TransformationHelper.addOperationToEntity(psmEntity, target);
                }
            }

            LOG.debug("Created CreateOperationForRelationFeature: {}", target.getName());
            return target;
        };
    }

    /**
     * Create validate create operation for RelationFeature.
     * ETL equivalent: CreateValidateCreateOperationForRelationFeature
     */
    @TransformRule(
        name = "CreateValidateCreateOperationForRelationFeature",
        description = "Create validate create operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isValidateCreateSupportedRelation")
    public TransformFunction<RelationFeature, BoundOperation> createValidateCreateOperationForRelationFeature() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_VALIDATE_CREATE_OPERATION_FOR_RELATION, ctx);

            TransferObjectType container = (TransferObjectType) source.eContainer();
            String fqName = getNamespaceElementFQName(container).replace("::", "_");
            target.setName("_validateCreateInstance" + capitalize(source.getName()) + "For" + capitalize(fqName));

            // Set instance representation
            target.setInstanceRepresentation((MappedTransferObjectType)
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx));

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(input, source, SUFFIX_VALIDATE_CREATE_OPERATION_FOR_RELATION_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(inputCard, source, SUFFIX_VALIDATE_CREATE_OPERATION_FOR_RELATION_INPUT_CARDINALITY, ctx);
            inputCard.setLower(1);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(output, source, SUFFIX_VALIDATE_CREATE_OPERATION_FOR_RELATION_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(outputCard, source, SUFFIX_VALIDATE_CREATE_OPERATION_FOR_RELATION_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to entity's operations
            if (container.getMapping() != null && container.getMapping().getTarget() instanceof EntityType) {
                EntityType mappedEntity = (EntityType) container.getMapping().getTarget();
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(mappedEntity, ctx);
                if (psmEntity != null) {
                    TransformationHelper.addOperationToEntity(psmEntity, target);
                }
            }

            LOG.debug("Created ValidateCreateOperationForRelationFeature: {}", target.getName());
            return target;
        };
    }

    /**
     * Create set reference operation for RelationFeature.
     * ETL equivalent: CreateSetReferenceOperationForRelationFeature
     */
    @TransformRule(
        name = "CreateSetReferenceOperationForRelationFeature",
        description = "Create set reference operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isSetReferenceSupportedRelation")
    public TransformFunction<RelationFeature, BoundOperation> createSetReferenceOperationForRelationFeature() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_SET_REFERENCE_OPERATION_FOR_RELATION, ctx);

            TransferObjectType container = (TransferObjectType) source.eContainer();
            String fqName = getNamespaceElementFQName(container).replace("::", "_");
            target.setName("_setReference" + capitalize(source.getName()) + "For" + capitalize(fqName));

            // Set instance representation
            target.setInstanceRepresentation((MappedTransferObjectType)
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx));

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(input, source, SUFFIX_SET_REFERENCE_OPERATION_FOR_RELATION_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            // NOTE: ETL has a bug where it uses ValidateUpdateTransferOperationForTransferObjectType/Input/Cardinality
            // instead of SetReferenceOperationForRelationFeature/Input/Cardinality. We replicate this for compatibility.
            TransformationHelper.setElementId(inputCard, source, SUFFIX_VALIDATE_UPDATE_TRANSFER_OPERATION_FOR_TO_INPUT_CARDINALITY, ctx);
            if (source.getUpper() != 1) {
                inputCard.setLower(source.getLower());
                inputCard.setUpper(source.getUpper());
            } else {
                inputCard.setLower(1);
                inputCard.setUpper(1);
            }
            input.setCardinality(inputCard);
            target.setInput(input);

            // Add to entity's operations
            if (container.getMapping() != null && container.getMapping().getTarget() instanceof EntityType) {
                EntityType mappedEntity = (EntityType) container.getMapping().getTarget();
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(mappedEntity, ctx);
                if (psmEntity != null) {
                    TransformationHelper.addOperationToEntity(psmEntity, target);
                }
            }

            LOG.debug("Created SetReferenceOperationForRelationFeature: {}", target.getName());
            return target;
        };
    }

    /**
     * Create unset reference operation for RelationFeature.
     * ETL equivalent: CreateUnsetReferenceOperationForRelationFeature
     */
    @TransformRule(
        name = "CreateUnsetReferenceOperationForRelationFeature",
        description = "Create unset reference operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isUnsetReferenceSupportedRelation")
    public TransformFunction<RelationFeature, BoundOperation> createUnsetReferenceOperationForRelationFeature() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_UNSET_REFERENCE_OPERATION_FOR_RELATION, ctx);

            TransferObjectType container = (TransferObjectType) source.eContainer();
            String fqName = getNamespaceElementFQName(container).replace("::", "_");
            target.setName("_unsetReference" + capitalize(source.getName()) + "For" + capitalize(fqName));

            // Set instance representation
            target.setInstanceRepresentation((MappedTransferObjectType)
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx));

            // Add to entity's operations
            if (container.getMapping() != null && container.getMapping().getTarget() instanceof EntityType) {
                EntityType mappedEntity = (EntityType) container.getMapping().getTarget();
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(mappedEntity, ctx);
                if (psmEntity != null) {
                    TransformationHelper.addOperationToEntity(psmEntity, target);
                }
            }

            LOG.debug("Created UnsetReferenceOperationForRelationFeature: {}", target.getName());
            return target;
        };
    }

    /**
     * Create add reference operation for RelationFeature.
     * ETL equivalent: CreateAddReferenceOperationForRelationFeature
     */
    @TransformRule(
        name = "CreateAddReferenceOperationForRelationFeature",
        description = "Create add reference operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isAddReferenceSupportedRelation")
    public TransformFunction<RelationFeature, BoundOperation> createAddReferenceOperationForRelationFeature() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_ADD_REFERENCE_OPERATION_FOR_RELATION, ctx);

            TransferObjectType container = (TransferObjectType) source.eContainer();
            String fqName = getNamespaceElementFQName(container).replace("::", "_");
            target.setName("_addReference" + capitalize(source.getName()) + "For" + capitalize(fqName));

            // Set instance representation
            target.setInstanceRepresentation((MappedTransferObjectType)
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx));

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(input, source, SUFFIX_ADD_REFERENCE_OPERATION_FOR_RELATION_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(inputCard, source, SUFFIX_ADD_REFERENCE_OPERATION_FOR_RELATION_INPUT_CARDINALITY, ctx);
            inputCard.setLower(1);
            inputCard.setUpper(source.getUpper());
            input.setCardinality(inputCard);
            target.setInput(input);

            // Add to entity's operations
            if (container.getMapping() != null && container.getMapping().getTarget() instanceof EntityType) {
                EntityType mappedEntity = (EntityType) container.getMapping().getTarget();
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(mappedEntity, ctx);
                if (psmEntity != null) {
                    TransformationHelper.addOperationToEntity(psmEntity, target);
                }
            }

            LOG.debug("Created AddReferenceOperationForRelationFeature: {}", target.getName());
            return target;
        };
    }

    /**
     * Create remove reference operation for RelationFeature.
     * ETL equivalent: CreateRemoveReferenceOperationForRelationFeature
     */
    @TransformRule(
        name = "CreateRemoveReferenceOperationForRelationFeature",
        description = "Create remove reference operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isRemoveReferenceSupportedRelation")
    public TransformFunction<RelationFeature, BoundOperation> createRemoveReferenceOperationForRelationFeature() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_REMOVE_REFERENCE_OPERATION_FOR_RELATION, ctx);

            TransferObjectType container = (TransferObjectType) source.eContainer();
            String fqName = getNamespaceElementFQName(container).replace("::", "_");
            target.setName("_removeReference" + capitalize(source.getName()) + "For" + capitalize(fqName));

            // Set instance representation
            target.setInstanceRepresentation((MappedTransferObjectType)
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx));

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(input, source, SUFFIX_REMOVE_REFERENCE_OPERATION_FOR_RELATION_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(inputCard, source, SUFFIX_REMOVE_REFERENCE_OPERATION_FOR_RELATION_INPUT_CARDINALITY, ctx);
            inputCard.setLower(1);
            inputCard.setUpper(-1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Add to entity's operations
            if (container.getMapping() != null && container.getMapping().getTarget() instanceof EntityType) {
                EntityType mappedEntity = (EntityType) container.getMapping().getTarget();
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(mappedEntity, ctx);
                if (psmEntity != null) {
                    TransformationHelper.addOperationToEntity(psmEntity, target);
                }
            }

            LOG.debug("Created RemoveReferenceOperationForRelationFeature: {}", target.getName());
            return target;
        };
    }

    /**
     * Create export operation for RelationFeature.
     * ETL equivalent: CreateExportOperationForRelation
     */
    @TransformRule(
        name = "CreateExportOperationForRelation",
        description = "Create export operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isExportSupportedRelation")
    public TransformFunction<RelationFeature, BoundOperation> createExportOperationForRelation() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);

            TransferObjectType container = (TransferObjectType) source.eContainer();
            String fqName = getNamespaceElementFQName(container).replace("::", "_");
            target.setName("_export" + capitalize(source.getName()) + "For" + capitalize(fqName));

            // Set instance representation
            target.setInstanceRepresentation((MappedTransferObjectType)
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx));

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            input.setName("input");
            input.setWrapAsOptional(false);
            // Set input type to QueryCustomizer for the target TransferObjectType
            if (source.getTarget() instanceof TransferObjectType) {
                UnmappedTransferObjectType qcType = ctx.executeParentRule(
                        CREATE_QUERY_CUSTOMIZER_TYPE, (TransferObjectType) source.getTarget());
                input.setType(qcType);
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            inputCard.setLower(0);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            outputCard.setLower(source.getLower());
            outputCard.setUpper(source.getUpper());
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to entity's operations
            if (container.getMapping() != null && container.getMapping().getTarget() instanceof EntityType) {
                EntityType mappedEntity = (EntityType) container.getMapping().getTarget();
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(mappedEntity, ctx);
                if (psmEntity != null) {
                    TransformationHelper.addOperationToEntity(psmEntity, target);
                }
            }

            LOG.debug("Created ExportOperationForRelation: {}", target.getName());
            return target;
        };
    }

    // ==================== RelationFeature Transfer Operations (add to TransferObjectType) ====================

    /**
     * Create list transfer operation for RelationFeature.
     * ETL equivalent: CreateListTransferOperationForRelation
     */
    @TransformRule(
        name = "CreateListTransferOperationForRelation",
        description = "Create list transfer operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isListSupportedRelation")
    public TransformFunction<RelationFeature, BoundTransferOperation> createListTransferOperationForRelation() {
        return (source, ctx) -> {
            BoundTransferOperation target = TransformationHelper.createAndRegisterWithRuleName(
                    source, ctx, BoundTransferOperation.class, "ListTransferOperationForRelation", "ListTransferOperationForRelation");

            target.setName("_list" + capitalize(source.getName()));

            // Create behaviour with structured ID
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            ctx.setElementId(behaviour, "(esm/" + TransformationHelper.getEsmId(source) + ")/ListTransferOperationForRelation/Behaviour");
            behaviour.setBehaviourType(TransferOperationBehaviourType.LIST);
            TransferObjectRelation psmRelation = getPSMTransferObjectRelationEquivalent(source, ctx);
            behaviour.setOwner(psmRelation);
            target.setBehaviour(behaviour);
            if (psmRelation != null) {
                target.setUpdateOnResult(psmRelation.isEmbeddedUpdate());
                target.setDeleteOnResult(psmRelation.isEmbeddedDelete());
            }

            // Create input parameter with structured ID
            Parameter input = ctx.create(Parameter.class);
            ctx.setElementId(input, "(esm/" + TransformationHelper.getEsmId(source) + ")/ListTransferOperationForRelation/Input");
            input.setName("input");
            input.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                UnmappedTransferObjectType qcType = ctx.executeParentRule(
                        CREATE_QUERY_CUSTOMIZER_TYPE, (TransferObjectType) source.getTarget());
                input.setType(qcType);
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            ctx.setElementId(inputCard, "(esm/" + TransformationHelper.getEsmId(source) + ")/ListTransferOperationForRelation/Input/Cardinality");
            inputCard.setLower(0);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter with structured ID
            Parameter output = ctx.create(Parameter.class);
            ctx.setElementId(output, "(esm/" + TransformationHelper.getEsmId(source) + ")/ListTransferOperationForRelation/Output");
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            ctx.setElementId(outputCard, "(esm/" + TransformationHelper.getEsmId(source) + ")/ListTransferOperationForRelation/Output/Cardinality");
            outputCard.setLower(source.getLower());
            outputCard.setUpper(source.getUpper());
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Set binding
            target.setBinding(ctx.executeParentRule(SUFFIX_LIST_OPERATION_FOR_RELATION, source));

            // Add to container's TransferObjectType operations
            TransferObjectType container = (TransferObjectType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created ListTransferOperationForRelation: {}", target.getName());
            return target;
        };
    }

    /**
     * Create create transfer operation for RelationFeature.
     * ETL equivalent: CreateCreateTransferOperationForRelationFeature
     */
    @TransformRule(
        name = "CreateCreateTransferOperationForRelationFeature",
        description = "Create create transfer operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isCreateSupportedRelation")
    public TransformFunction<RelationFeature, BoundTransferOperation> createCreateTransferOperationForRelationFeature() {
        return (source, ctx) -> {
            BoundTransferOperation target = TransformationHelper.createAndRegisterWithRuleName(
                    source, ctx, BoundTransferOperation.class, SUFFIX_CREATE_TRANSFER_OPERATION_FOR_RELATION, SUFFIX_CREATE_TRANSFER_OPERATION_FOR_RELATION);

            target.setName("_createInstance" + capitalize(source.getName()));

            // Create behaviour with structured ID - ETL uses CreateTransferOperationForRelationFeature (not CreateCreate)
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            TransformationHelper.setElementId(behaviour, source, SUFFIX_CREATE_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.CREATE_INSTANCE);
            TransferObjectRelation psmRelation = getPSMTransferObjectRelationEquivalent(source, ctx);
            behaviour.setOwner(psmRelation);
            target.setBehaviour(behaviour);
            if (psmRelation != null) {
                target.setUpdateOnResult(psmRelation.isEmbeddedUpdate());
                target.setDeleteOnResult(psmRelation.isEmbeddedDelete());
            }

            // Create input parameter with structured ID
            Parameter input = ctx.create(Parameter.class);
            TransformationHelper.setElementId(input, source, SUFFIX_CREATE_TRANSFER_OPERATION_FOR_RELATION_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(inputCard, source, SUFFIX_CREATE_TRANSFER_OPERATION_FOR_RELATION_INPUT_CARDINALITY, ctx);
            inputCard.setLower(1);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter with structured ID
            Parameter output = ctx.create(Parameter.class);
            TransformationHelper.setElementId(output, source, SUFFIX_CREATE_TRANSFER_OPERATION_FOR_RELATION_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(outputCard, source, SUFFIX_CREATE_TRANSFER_OPERATION_FOR_RELATION_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Set binding
            target.setBinding(ctx.executeParentRule("CreateCreateOperationForRelationFeature", source));

            // Add to container's TransferObjectType operations
            TransferObjectType container = (TransferObjectType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created CreateTransferOperationForRelationFeature: {}", target.getName());
            return target;
        };
    }

    /**
     * Create validate create transfer operation for RelationFeature.
     * ETL equivalent: CreateValidateCreateTransferOperationForRelationFeature
     */
    @TransformRule(
        name = "CreateValidateCreateTransferOperationForRelationFeature",
        description = "Create validate create transfer operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isValidateCreateSupportedRelation")
    public TransformFunction<RelationFeature, BoundTransferOperation> createValidateCreateTransferOperationForRelationFeature() {
        return (source, ctx) -> {
            BoundTransferOperation target = TransformationHelper.createAndRegisterWithRuleName(
                    source, ctx, BoundTransferOperation.class, SUFFIX_VALIDATE_CREATE_TRANSFER_OPERATION_FOR_RELATION, SUFFIX_VALIDATE_CREATE_TRANSFER_OPERATION_FOR_RELATION);

            target.setName("_validateCreateInstance" + capitalize(source.getName()));

            // Create behaviour with structured ID - ETL uses ValidateCreateTransferOperationForRelationFeature (not CreateValidateCreate)
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            TransformationHelper.setElementId(behaviour, source, SUFFIX_VALIDATE_CREATE_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.VALIDATE_CREATE);
            TransferObjectRelation psmRelation = getPSMTransferObjectRelationEquivalent(source, ctx);
            behaviour.setOwner(psmRelation);
            target.setBehaviour(behaviour);

            // Create input parameter with structured ID
            // Note: ETL does NOT set wrapAsOptional for input, so default is true
            Parameter input = ctx.create(Parameter.class);
            TransformationHelper.setElementId(input, source, SUFFIX_VALIDATE_CREATE_TRANSFER_OPERATION_FOR_RELATION_INPUT, ctx);
            input.setName("input");
            // wrapAsOptional defaults to true in PSM, matching ETL behavior
            if (source.getTarget() instanceof TransferObjectType) {
                input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(inputCard, source, SUFFIX_VALIDATE_CREATE_TRANSFER_OPERATION_FOR_RELATION_INPUT_CARDINALITY, ctx);
            inputCard.setLower(1);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter with structured ID
            Parameter output = ctx.create(Parameter.class);
            TransformationHelper.setElementId(output, source, SUFFIX_VALIDATE_CREATE_TRANSFER_OPERATION_FOR_RELATION_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(outputCard, source, SUFFIX_VALIDATE_CREATE_TRANSFER_OPERATION_FOR_RELATION_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Set binding
            target.setBinding(ctx.executeParentRule("CreateValidateCreateOperationForRelationFeature", source));

            // Add to container's TransferObjectType operations
            TransferObjectType container = (TransferObjectType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created ValidateCreateTransferOperationForRelationFeature: {}", target.getName());
            return target;
        };
    }

    /**
     * Create set reference transfer operation for RelationFeature.
     * ETL equivalent: CreateSetReferenceTransferOperationForRelationFeature
     */
    @TransformRule(
        name = "CreateSetReferenceTransferOperationForRelationFeature",
        description = "Create set reference transfer operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isSetReferenceSupportedRelation")
    public TransformFunction<RelationFeature, BoundTransferOperation> createSetReferenceTransferOperationForRelationFeature() {
        return (source, ctx) -> {
            BoundTransferOperation target = TransformationHelper.createAndRegisterWithRuleName(
                    source, ctx, BoundTransferOperation.class, SUFFIX_SET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION, SUFFIX_SET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION);

            target.setName("_setReference" + capitalize(source.getName()));

            // Create behaviour with structured ID - ETL uses SetReferenceTransferOperationForRelationFeature (no Create prefix)
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            TransformationHelper.setElementId(behaviour, source, SUFFIX_SET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.SET_REFERENCE);
            TransferObjectRelation psmRelation = getPSMTransferObjectRelationEquivalent(source, ctx);
            behaviour.setOwner(psmRelation);
            target.setBehaviour(behaviour);

            // Create input parameter with structured ID
            Parameter input = ctx.create(Parameter.class);
            TransformationHelper.setElementId(input, source, SUFFIX_SET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(inputCard, source, SUFFIX_SET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_INPUT_CARDINALITY, ctx);
            if (source.getUpper() != 1) {
                inputCard.setLower(source.getLower());
                inputCard.setUpper(source.getUpper());
            } else {
                inputCard.setLower(1);
                inputCard.setUpper(1);
            }
            input.setCardinality(inputCard);
            target.setInput(input);

            // Set binding
            target.setBinding(ctx.executeParentRule("CreateSetReferenceOperationForRelationFeature", source));

            // Add to container's TransferObjectType operations
            TransferObjectType container = (TransferObjectType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created SetReferenceTransferOperationForRelationFeature: {}", target.getName());
            return target;
        };
    }

    /**
     * Create unset reference transfer operation for RelationFeature.
     * ETL equivalent: CreateUnsetReferenceTransferOperationForRelationFeature
     */
    @TransformRule(
        name = "CreateUnsetReferenceTransferOperationForRelationFeature",
        description = "Create unset reference transfer operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isUnsetReferenceSupportedRelation")
    public TransformFunction<RelationFeature, BoundTransferOperation> createUnsetReferenceTransferOperationForRelationFeature() {
        return (source, ctx) -> {
            BoundTransferOperation target = TransformationHelper.createAndRegisterWithRuleName(
                    source, ctx, BoundTransferOperation.class, SUFFIX_UNSET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION, SUFFIX_UNSET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION);

            target.setName("_unsetReference" + capitalize(source.getName()));

            // Create behaviour with structured ID - ETL uses UnsetReferenceTransferOperationForRelationFeature (no Create prefix)
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            TransformationHelper.setElementId(behaviour, source, SUFFIX_UNSET_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.UNSET_REFERENCE);
            TransferObjectRelation psmRelation = getPSMTransferObjectRelationEquivalent(source, ctx);
            behaviour.setOwner(psmRelation);
            target.setBehaviour(behaviour);

            // Set binding
            target.setBinding(ctx.executeParentRule("CreateUnsetReferenceOperationForRelationFeature", source));

            // Add to container's TransferObjectType operations
            TransferObjectType container = (TransferObjectType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created UnsetReferenceTransferOperationForRelationFeature: {}", target.getName());
            return target;
        };
    }

    /**
     * Create add reference transfer operation for RelationFeature.
     * ETL equivalent: CreateAddReferenceTransferOperationForRelationFeature
     */
    @TransformRule(
        name = "CreateAddReferenceTransferOperationForRelationFeature",
        description = "Create add reference transfer operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isAddReferenceSupportedRelation")
    public TransformFunction<RelationFeature, BoundTransferOperation> createAddReferenceTransferOperationForRelationFeature() {
        return (source, ctx) -> {
            BoundTransferOperation target = TransformationHelper.createAndRegisterWithRuleName(
                    source, ctx, BoundTransferOperation.class, SUFFIX_ADD_REFERENCE_TRANSFER_OPERATION_FOR_RELATION, SUFFIX_ADD_REFERENCE_TRANSFER_OPERATION_FOR_RELATION);

            target.setName("_addReference" + capitalize(source.getName()));

            // Create behaviour with structured ID - ETL uses AddReferenceTransferOperationForRelationFeature (no Create prefix)
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            TransformationHelper.setElementId(behaviour, source, SUFFIX_ADD_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.ADD_REFERENCE);
            TransferObjectRelation psmRelation = getPSMTransferObjectRelationEquivalent(source, ctx);
            behaviour.setOwner(psmRelation);
            target.setBehaviour(behaviour);

            // Create input parameter with structured ID
            Parameter input = ctx.create(Parameter.class);
            TransformationHelper.setElementId(input, source, SUFFIX_ADD_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(inputCard, source, SUFFIX_ADD_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_INPUT_CARDINALITY, ctx);
            inputCard.setLower(1);
            inputCard.setUpper(source.getUpper());
            input.setCardinality(inputCard);
            target.setInput(input);

            // Set binding
            target.setBinding(ctx.executeParentRule("CreateAddReferenceOperationForRelationFeature", source));

            // Add to container's TransferObjectType operations
            TransferObjectType container = (TransferObjectType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created AddReferenceTransferOperationForRelationFeature: {}", target.getName());
            return target;
        };
    }

    /**
     * Create remove reference transfer operation for RelationFeature.
     * ETL equivalent: CreateRemoveReferenceTransferOperationForRelationFeature
     */
    @TransformRule(
        name = "CreateRemoveReferenceTransferOperationForRelationFeature",
        description = "Create remove reference transfer operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isRemoveReferenceSupportedRelation")
    public TransformFunction<RelationFeature, BoundTransferOperation> createRemoveReferenceTransferOperationForRelationFeature() {
        return (source, ctx) -> {
            BoundTransferOperation target = TransformationHelper.createAndRegisterWithRuleName(
                    source, ctx, BoundTransferOperation.class, SUFFIX_REMOVE_REFERENCE_TRANSFER_OPERATION_FOR_RELATION, SUFFIX_REMOVE_REFERENCE_TRANSFER_OPERATION_FOR_RELATION);

            target.setName("_removeReference" + capitalize(source.getName()));

            // Create behaviour with structured ID - ETL uses RemoveReferenceTransferOperationForRelationFeature (no Create prefix)
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            TransformationHelper.setElementId(behaviour, source, SUFFIX_REMOVE_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.REMOVE_REFERENCE);
            TransferObjectRelation psmRelation = getPSMTransferObjectRelationEquivalent(source, ctx);
            behaviour.setOwner(psmRelation);
            target.setBehaviour(behaviour);

            // Create input parameter with structured ID
            Parameter input = ctx.create(Parameter.class);
            TransformationHelper.setElementId(input, source, SUFFIX_REMOVE_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(inputCard, source, SUFFIX_REMOVE_REFERENCE_TRANSFER_OPERATION_FOR_RELATION_INPUT_CARDINALITY, ctx);
            inputCard.setLower(1);
            inputCard.setUpper(-1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Set binding
            target.setBinding(ctx.executeParentRule("CreateRemoveReferenceOperationForRelationFeature", source));

            // Add to container's TransferObjectType operations
            TransferObjectType container = (TransferObjectType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created RemoveReferenceTransferOperationForRelationFeature: {}", target.getName());
            return target;
        };
    }

    /**
     * Create export transfer operation for RelationFeature.
     * ETL equivalent: CreateExportTransferOperationForRelation
     */
    @TransformRule(
        name = "CreateExportTransferOperationForRelation",
        description = "Create export transfer operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isExportSupportedRelation")
    public TransformFunction<RelationFeature, BoundTransferOperation> createExportTransferOperationForRelation() {
        return (source, ctx) -> {
            BoundTransferOperation target = TransformationHelper.createAndRegisterWithRuleName(
                    source, ctx, BoundTransferOperation.class, "CreateExportTransferOperationForRelation", "CreateExportTransferOperationForRelation");

            target.setName("_export" + capitalize(source.getName()));

            // Create behaviour with structured ID
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            ctx.setElementId(behaviour, "(esm/" + TransformationHelper.getEsmId(source) + ")/CreateExportTransferOperationForRelation/Behaviour");
            behaviour.setBehaviourType(TransferOperationBehaviourType.EXPORT);
            TransferObjectRelation psmRelation = getPSMTransferObjectRelationEquivalent(source, ctx);
            behaviour.setOwner(psmRelation);
            target.setBehaviour(behaviour);
            target.setUpdateOnResult(false);
            target.setDeleteOnResult(false);

            // Create input parameter with structured ID
            Parameter input = ctx.create(Parameter.class);
            ctx.setElementId(input, "(esm/" + TransformationHelper.getEsmId(source) + ")/CreateExportTransferOperationForRelation/Input");
            input.setName("input");
            input.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                UnmappedTransferObjectType qcType = ctx.executeParentRule(
                        CREATE_QUERY_CUSTOMIZER_TYPE, (TransferObjectType) source.getTarget());
                input.setType(qcType);
            }
            Cardinality inputCard = ctx.create(Cardinality.class);
            ctx.setElementId(inputCard, "(esm/" + TransformationHelper.getEsmId(source) + ")/CreateExportTransferOperationForRelation/Input/Cardinality");
            inputCard.setLower(0);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter with structured ID
            Parameter output = ctx.create(Parameter.class);
            ctx.setElementId(output, "(esm/" + TransformationHelper.getEsmId(source) + ")/CreateExportTransferOperationForRelation/Output");
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            ctx.setElementId(outputCard, "(esm/" + TransformationHelper.getEsmId(source) + ")/CreateExportTransferOperationForRelation/Output/Cardinality");
            outputCard.setLower(source.getLower());
            outputCard.setUpper(source.getUpper());
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Set binding
            target.setBinding(ctx.executeParentRule("CreateExportOperationForRelation", source));

            // Add to container's TransferObjectType operations
            TransferObjectType container = (TransferObjectType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created ExportTransferOperationForRelation: {}", target.getName());
            return target;
        };
    }

    /**
     * Create get range reference transfer operation for RelationFeature.
     * ETL equivalent: CreateGetRangeReferenceTransferOperationForRelationFeature
     */
    @TransformRule(
        name = "CreateGetRangeReferenceTransferOperationForRelationFeature",
        description = "Create get range reference transfer operation for RelationFeature"
    )
    @Greedy
    @Transform(type = RelationFeature.class)
    @Guard(method = "isGetRangeSupportedRelation")
    public TransformFunction<RelationFeature, UnboundOperation> createGetRangeReferenceTransferOperationForRelationFeature() {
        return (source, ctx) -> {
            UnboundOperation target = TransformationHelper.createAndRegisterWithRuleName(
                    source, ctx, UnboundOperation.class, SUFFIX_GET_RANGE_REFERENCE_FOR_RELATION, SUFFIX_GET_RANGE_REFERENCE_FOR_RELATION);

            target.setName("_getRangeReference" + capitalize(source.getName()));
            target.setImmutable(true);

            // Create behaviour with structured ID - ETL uses GetRangeReferenceTransferOperationForRelationFeature (no Create prefix)
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            TransformationHelper.setElementId(behaviour, source, SUFFIX_GET_RANGE_REFERENCE_FOR_RELATION_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.GET_RANGE);
            TransferObjectRelation psmRelation = getPSMTransferObjectRelationEquivalent(source, ctx);
            behaviour.setOwner(psmRelation);
            target.setBehaviour(behaviour);

            // Create input parameter with structured ID
            Parameter input = ctx.create(Parameter.class);
            TransformationHelper.setElementId(input, source, SUFFIX_GET_RANGE_REFERENCE_FOR_RELATION_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            // Get GetRangeInputType from lazy rule
            UnmappedTransferObjectType inputType = ctx.executeParentRule("CreateGetRangeInputType", source);
            input.setType(inputType);
            Cardinality inputCard = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(inputCard, source, SUFFIX_GET_RANGE_REFERENCE_FOR_RELATION_INPUT_CARDINALITY, ctx);
            inputCard.setLower(0);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter with structured ID
            Parameter output = ctx.create(Parameter.class);
            TransformationHelper.setElementId(output, source, SUFFIX_GET_RANGE_REFERENCE_FOR_RELATION_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(outputCard, source, SUFFIX_GET_RANGE_REFERENCE_FOR_RELATION_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(0);
            outputCard.setUpper(-1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to container's TransferObjectType operations
            TransferObjectType container = (TransferObjectType) source.eContainer();
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(container, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created GetRangeReferenceTransferOperationForRelationFeature: {}", target.getName());
            return target;
        };
    }

    /**
     * Helper method to get PSM TransferObjectRelation equivalent for an ESM RelationFeature.
     */
    private TransferObjectRelation getPSMTransferObjectRelationEquivalent(RelationFeature source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Try to get from regular TransferObjectRelation rule first
        TransferObjectRelation tor = ctx.equivalent(source, TransferObjectRelation.class);
        if (tor != null) {
            return tor;
        }
        // For EntityType relations, try the default TO relation rules
        if (source.eContainer() instanceof EntityType) {
            if (source instanceof OneWayRelationMember) {
                OneWayRelationMember orm = (OneWayRelationMember) source;
                if (orm.getMemberType() == MemberType.STORED) {
                    if (orm.isComposition()) {
                        return ctx.executeParentRule("CreateTransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberContainment", source);
                    } else {
                        return ctx.executeParentRule("CreateTransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberNotContainment", source);
                    }
                } else if (orm.getMemberType() == MemberType.DERIVED) {
                    return ctx.executeParentRule("CreateTransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberProperty", source);
                }
            } else if (source instanceof TwoWayRelationMember) {
                return ctx.executeParentRule("CreateTransferObjectRelationForDefaultTransferObjectTypeFromTwoWayRelationMember", source);
            }
        }
        // For TransferObjectType relations (not EntityType), try the TO-specific relation rules
        // ETL equivalent: transferObjectRelation.eol - getPSMTransferObjectRelationEquivalent()
        if (source.eContainer() instanceof TransferObjectType
                && !(source.eContainer() instanceof EntityType)
                && source instanceof OneWayRelationMember) {
            OneWayRelationMember orm = (OneWayRelationMember) source;
            if (orm.getMemberType() != MemberType.MAPPED) {
                return ctx.executeParentRule("CreateTransferObjectRelationFromRelationOrProperty", source);
            } else if (orm.getBinding() instanceof OneWayRelationMember
                    && ((OneWayRelationMember) orm.getBinding()).getMemberType() == MemberType.STORED) {
                return ctx.executeParentRule("CreateTransferObjectRelationFromBoundToStoredOneWayRelationMember", source);
            } else if (orm.getBinding() instanceof OneWayRelationMember
                    && ((OneWayRelationMember) orm.getBinding()).getMemberType() == MemberType.DERIVED) {
                return ctx.executeParentRule("CreateTransferObjectRelationFromBoundToDerivedOneWayRelationMember", source);
            } else if (orm.getBinding() instanceof TwoWayRelationMember) {
                return ctx.executeParentRule("CreateTransferObjectRelationFromBoundToTwoWayRelationMember", source);
            }
        }
        return null;
    }

    /**
     * Create get range reference transfer operation for input parameters.
     * ETL equivalent: CreateGetRangeReferenceTransferOperationForInputParameter
     */
    @TransformRule(
        name = "CreateGetRangeReferenceTransferOperationForInputParameter",
        description = "Create get range reference transfer operation for input parameter"
    )
    @Greedy
    @Transform(type = hu.blackbelt.judo.meta.esm.operation.Parameter.class)
    @Guard(method = "isGetRangeSupportedInputParameter")
    public TransformFunction<hu.blackbelt.judo.meta.esm.operation.Parameter, UnboundOperation> createGetRangeReferenceTransferOperationForInputParameter() {
        return (source, ctx) -> {
            UnboundOperation target = ctx.create(UnboundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_GET_RANGE_REFERENCE_FOR_INPUT_PARAM, ctx);

            // Get operation name from parent operation
            Operation esmOperation = (Operation) source.eContainer();
            target.setName("_getRangeReference" + capitalize(esmOperation.getName()));
            target.setImmutable(true);

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(behaviour, source, SUFFIX_GET_RANGE_REFERENCE_FOR_INPUT_PARAM_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.GET_RANGE);
            // Owner is the PSM transfer operation equivalent based on operation type and container
            EObject psmOperation = getPSMTransferOperationEquivalent(esmOperation, ctx);
            if (psmOperation instanceof hu.blackbelt.judo.meta.psm.namespace.NamedElement) {
                behaviour.setOwner((hu.blackbelt.judo.meta.psm.namespace.NamedElement) psmOperation);
            } else {
                LOG.warn("Could not find PSM transfer operation equivalent for: {} (type: {}, container: {})",
                        esmOperation.getName(), esmOperation.getOperationType(),
                        esmOperation.eContainer().getClass().getSimpleName());
            }
            target.setBehaviour(behaviour);

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(input, source, SUFFIX_GET_RANGE_REFERENCE_FOR_INPUT_PARAM_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            // Get GetRangeInputType from lazy rule for input parameter
            UnmappedTransferObjectType inputType = ctx.executeParentRule("CreateGetRangeInputTypeForInputParameter", source);
            input.setType(inputType);
            Cardinality inputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(inputCard, source, SUFFIX_GET_RANGE_REFERENCE_FOR_INPUT_PARAM_INPUT_CARDINALITY, ctx);
            inputCard.setLower(0);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(output, source, SUFFIX_GET_RANGE_REFERENCE_FOR_INPUT_PARAM_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            if (source.getTarget() instanceof TransferObjectType) {
                output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }
            Cardinality outputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(outputCard, source, SUFFIX_GET_RANGE_REFERENCE_FOR_INPUT_PARAM_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(0);
            outputCard.setUpper(-1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to parent's parent TransferObjectType operations (s.eContainer.eContainer)
            EObject tot = esmOperation.eContainer();
            if (tot instanceof TransferObjectType) {
                hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                        EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent((TransferObjectType) tot, ctx);
                if (psmTO != null) {
                    TransformationHelper.addOperationToTransferObject(psmTO, target);
                }
            }

            LOG.debug("Created GetRangeReferenceTransferOperationForInputParameter: {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for CreateGetRangeReferenceTransferOperationForInputParameter.
     * ETL guard: generateBehaviours and s.isGetRangeSupported()
     */
    public boolean isGetRangeSupportedInputParameter(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Boolean generateBehaviours = ctx.getAttribute("generateBehaviours");
        if (generateBehaviours == null || !generateBehaviours) {
            return false;
        }
        if (!(eObject instanceof hu.blackbelt.judo.meta.esm.operation.Parameter)) {
            return false;
        }
        hu.blackbelt.judo.meta.esm.operation.Parameter param = (hu.blackbelt.judo.meta.esm.operation.Parameter) eObject;

        // Check hierarchy: Parameter -> Operation -> TransferObjectType
        EObject operation = param.eContainer();
        if (!(operation instanceof Operation)) {
            return false;
        }
        EObject tot = operation.eContainer();
        if (!(tot instanceof TransferObjectType)) {
            return false;
        }

        return EsmUtils.isGetRangeSupported(param);
    }

    // ==================== TransferObjectType Operations ====================

    /**
     * Create refresh operation for TransferObjectType.
     * ETL equivalent: CreateRefreshOperationForTransferObjectType
     */
    @TransformRule(
        name = "CreateRefreshOperationForTransferObjectType",
        description = "Create refresh operation for TransferObjectType"
    )
    @Greedy
    @Transform(type = TransferObjectType.class)
    @Guard(method = "isRefreshSupportedTO")
    public TransformFunction<TransferObjectType, BoundOperation> createRefreshOperationForTransferObjectType() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_REFRESH_OPERATION_FOR_TO, ctx);

            String fqName = getNamespaceElementFQName(source).replace("::", "_");
            target.setName("_refreshInstance" + "For" + capitalize(fqName));

            // Set instance representation
            target.setInstanceRepresentation((MappedTransferObjectType)
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(input, source, SUFFIX_REFRESH_OPERATION_FOR_TO_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            // Set input type to QueryCustomizer for this TransferObjectType
            UnmappedTransferObjectType qcType = ctx.executeParentRule(CREATE_QUERY_CUSTOMIZER_TYPE, source);
            input.setType(qcType);
            Cardinality inputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(inputCard, source, SUFFIX_REFRESH_OPERATION_FOR_TO_INPUT_CARDINALITY, ctx);
            inputCard.setLower(0);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(output, source, SUFFIX_REFRESH_OPERATION_FOR_TO_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            Cardinality outputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(outputCard, source, SUFFIX_REFRESH_OPERATION_FOR_TO_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to entity's operations
            if (source.getMapping() != null && source.getMapping().getTarget() instanceof EntityType) {
                EntityType mappedEntity = (EntityType) source.getMapping().getTarget();
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(mappedEntity, ctx);
                if (psmEntity != null) {
                    TransformationHelper.addOperationToEntity(psmEntity, target);
                }
            }

            LOG.debug("Created RefreshOperationForTransferObjectType: {}", target.getName());
            return target;
        };
    }

    /**
     * Create update operation for TransferObjectType.
     * ETL equivalent: CreateUpdateOperationForTransferObjectType
     */
    @TransformRule(
        name = "CreateUpdateOperationForTransferObjectType",
        description = "Create update operation for TransferObjectType"
    )
    @Greedy
    @Transform(type = TransferObjectType.class)
    @Guard(method = "isUpdateSupportedTO")
    public TransformFunction<TransferObjectType, BoundOperation> createUpdateOperationForTransferObjectType() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_UPDATE_OPERATION_FOR_TO, ctx);

            String fqName = getNamespaceElementFQName(source).replace("::", "_");
            target.setName("_updateInstance" + "For" + capitalize(fqName));

            // Set instance representation
            target.setInstanceRepresentation((MappedTransferObjectType)
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(input, source, SUFFIX_UPDATE_OPERATION_FOR_TO_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            Cardinality inputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(inputCard, source, SUFFIX_UPDATE_OPERATION_FOR_TO_INPUT_CARDINALITY, ctx);
            inputCard.setLower(1);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(output, source, SUFFIX_UPDATE_OPERATION_FOR_TO_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            Cardinality outputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(outputCard, source, SUFFIX_UPDATE_OPERATION_FOR_TO_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to entity's operations
            if (source.getMapping() != null && source.getMapping().getTarget() instanceof EntityType) {
                EntityType mappedEntity = (EntityType) source.getMapping().getTarget();
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(mappedEntity, ctx);
                if (psmEntity != null) {
                    TransformationHelper.addOperationToEntity(psmEntity, target);
                }
            }

            LOG.debug("Created UpdateOperationForTransferObjectType: {}", target.getName());
            return target;
        };
    }

    /**
     * Create validate update operation for TransferObjectType.
     * ETL equivalent: CreateValidateUpdateOperationForTransferObjectType
     */
    @TransformRule(
        name = "CreateValidateUpdateOperationForTransferObjectType",
        description = "Create validate update operation for TransferObjectType"
    )
    @Greedy
    @Transform(type = TransferObjectType.class)
    @Guard(method = "isUpdateSupportedTO")
    public TransformFunction<TransferObjectType, BoundOperation> createValidateUpdateOperationForTransferObjectType() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_VALIDATE_UPDATE_OPERATION_FOR_TO, ctx);

            String fqName = getNamespaceElementFQName(source).replace("::", "_");
            target.setName("_validateUpdateInstance" + "For" + capitalize(fqName));

            // Set instance representation
            target.setInstanceRepresentation((MappedTransferObjectType)
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(input, source, SUFFIX_VALIDATE_UPDATE_OPERATION_FOR_TO_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            Cardinality inputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(inputCard, source, SUFFIX_VALIDATE_UPDATE_OPERATION_FOR_TO_INPUT_CARDINALITY, ctx);
            inputCard.setLower(1);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(output, source, SUFFIX_VALIDATE_UPDATE_OPERATION_FOR_TO_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            Cardinality outputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(outputCard, source, SUFFIX_VALIDATE_UPDATE_OPERATION_FOR_TO_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to entity's operations
            if (source.getMapping() != null && source.getMapping().getTarget() instanceof EntityType) {
                EntityType mappedEntity = (EntityType) source.getMapping().getTarget();
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(mappedEntity, ctx);
                if (psmEntity != null) {
                    TransformationHelper.addOperationToEntity(psmEntity, target);
                }
            }

            LOG.debug("Created ValidateUpdateOperationForTransferObjectType: {}", target.getName());
            return target;
        };
    }

    /**
     * Create delete operation for TransferObjectType.
     * ETL equivalent: CreateDeleteOperationForTransferObjectType
     */
    @TransformRule(
        name = "CreateDeleteOperationForTransferObjectType",
        description = "Create delete operation for TransferObjectType"
    )
    @Greedy
    @Transform(type = TransferObjectType.class)
    @Guard(method = "isDeleteSupportedTO")
    public TransformFunction<TransferObjectType, BoundOperation> createDeleteOperationForTransferObjectType() {
        return (source, ctx) -> {
            BoundOperation target = ctx.create(BoundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_DELETE_OPERATION_FOR_TO, ctx);

            String fqName = getNamespaceElementFQName(source).replace("::", "_");
            target.setName("_deleteInstance" + "For" + capitalize(fqName));

            // Set instance representation
            target.setInstanceRepresentation((MappedTransferObjectType)
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));

            // Add to entity's operations
            if (source.getMapping() != null && source.getMapping().getTarget() instanceof EntityType) {
                EntityType mappedEntity = (EntityType) source.getMapping().getTarget();
                hu.blackbelt.judo.meta.psm.data.EntityType psmEntity =
                        EsmEntityTypeExtensions.getPSMEquivalent(mappedEntity, ctx);
                if (psmEntity != null) {
                    TransformationHelper.addOperationToEntity(psmEntity, target);
                }
            }

            LOG.debug("Created DeleteOperationForTransferObjectType: {}", target.getName());
            return target;
        };
    }

    // ==================== GetTemplate Operations ====================

    /**
     * Create get template transfer operation for TransferObjectType.
     * ETL equivalent: CreateGetTemplateTransferOperation
     * Note: ETL only has this one rule that creates UnboundOperation, not a pair of BoundOperation + BoundTransferOperation.
     */
    @TransformRule(
        name = "CreateGetTemplateTransferOperation",
        description = "Create get template transfer operation for TransferObjectType"
    )
    @Greedy
    @Transform(type = TransferObjectType.class)
    @Guard(method = "isGetTemplateSupportedTO")
    public TransformFunction<TransferObjectType, UnboundOperation> createGetTemplateTransferOperation() {
        return (source, ctx) -> {
            UnboundOperation target = ctx.create(UnboundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_GET_TEMPLATE_TRANSFER_OPERATION, ctx);

            // Use simple name, not FQ name
            target.setName("_getTemplate" + capitalize(source.getName()));
            target.setImmutable(true);

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(behaviour, source, SUFFIX_GET_TEMPLATE_TRANSFER_OPERATION_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.GET_TEMPLATE);
            behaviour.setOwner(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            target.setBehaviour(behaviour);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(output, source, SUFFIX_GET_TEMPLATE_TRANSFER_OPERATION_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            Cardinality outputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(outputCard, source, SUFFIX_GET_TEMPLATE_TRANSFER_OPERATION_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(0);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to TransferObjectType's operations
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created GetTemplateTransferOperation: {}", target.getName());
            return target;
        };
    }

    // ==================== TransferObjectType Transfer Operations ====================

    /**
     * Create refresh transfer operation for TransferObjectType.
     * ETL equivalent: CreateRefreshTransferOperationForTransferObjectType
     */
    @TransformRule(
        name = "CreateRefreshTransferOperationForTransferObjectType",
        description = "Create refresh transfer operation for TransferObjectType"
    )
    @Greedy
    @Transform(type = TransferObjectType.class)
    @Guard(method = "isRefreshSupportedTO")
    public TransformFunction<TransferObjectType, BoundTransferOperation> createRefreshTransferOperationForTransferObjectType() {
        return (source, ctx) -> {
            BoundTransferOperation target = ctx.create(BoundTransferOperation.class);
            // Set ETL-compatible XMI ID: (esm/<source-id>)/RefreshTransferOperationForTransferObjectType
            TransformationHelper.setElementId(target, source, SUFFIX_REFRESH_TRANSFER_OPERATION_FOR_TO, ctx);

            String fqName = getNamespaceElementFQName(source).replace("::", "_");
            target.setName("_refreshInstance" + capitalize(fqName));

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(behaviour, source, SUFFIX_REFRESH_TRANSFER_OPERATION_FOR_TO_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.REFRESH);
            behaviour.setOwner(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            target.setBehaviour(behaviour);

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(input, source, SUFFIX_REFRESH_TRANSFER_OPERATION_FOR_TO_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            // Set input type to QueryCustomizer for this TransferObjectType
            UnmappedTransferObjectType qcType = ctx.executeParentRule(CREATE_QUERY_CUSTOMIZER_TYPE, source);
            input.setType(qcType);
            Cardinality inputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(inputCard, source, SUFFIX_REFRESH_TRANSFER_OPERATION_FOR_TO_INPUT_CARDINALITY, ctx);
            inputCard.setLower(0);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(output, source, SUFFIX_REFRESH_TRANSFER_OPERATION_FOR_TO_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            Cardinality outputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(outputCard, source, SUFFIX_REFRESH_TRANSFER_OPERATION_FOR_TO_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Set binding
            target.setBinding(ctx.executeParentRule("CreateRefreshOperationForTransferObjectType", source));

            // Add to TransferObjectType's operations
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created RefreshTransferOperationForTransferObjectType: {}", target.getName());
            return target;
        };
    }

    /**
     * Create update transfer operation for TransferObjectType.
     * ETL equivalent: CreateUpdateTransferOperationForTransferObjectType
     */
    @TransformRule(
        name = "CreateUpdateTransferOperationForTransferObjectType",
        description = "Create update transfer operation for TransferObjectType"
    )
    @Greedy
    @Transform(type = TransferObjectType.class)
    @Guard(method = "isUpdateSupportedTO")
    public TransformFunction<TransferObjectType, BoundTransferOperation> createUpdateTransferOperationForTransferObjectType() {
        return (source, ctx) -> {
            BoundTransferOperation target = ctx.create(BoundTransferOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_UPDATE_TRANSFER_OPERATION_FOR_TO, ctx);

            String fqName = getNamespaceElementFQName(source).replace("::", "_");
            target.setName("_updateInstance" + capitalize(fqName));

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(behaviour, source, SUFFIX_UPDATE_TRANSFER_OPERATION_FOR_TO_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.UPDATE_INSTANCE);
            behaviour.setOwner(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            target.setBehaviour(behaviour);

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(input, source, SUFFIX_UPDATE_TRANSFER_OPERATION_FOR_TO_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            Cardinality inputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(inputCard, source, SUFFIX_UPDATE_TRANSFER_OPERATION_FOR_TO_INPUT_CARDINALITY, ctx);
            inputCard.setLower(1);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(output, source, SUFFIX_UPDATE_TRANSFER_OPERATION_FOR_TO_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            Cardinality outputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(outputCard, source, SUFFIX_UPDATE_TRANSFER_OPERATION_FOR_TO_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Set binding
            target.setBinding(ctx.executeParentRule("CreateUpdateOperationForTransferObjectType", source));

            // Add to TransferObjectType's operations
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created UpdateTransferOperationForTransferObjectType: {}", target.getName());
            return target;
        };
    }

    /**
     * Create validate update transfer operation for TransferObjectType.
     * ETL equivalent: CreateValidateUpdateTransferOperationForTransferObjectType
     */
    @TransformRule(
        name = "CreateValidateUpdateTransferOperationForTransferObjectType",
        description = "Create validate update transfer operation for TransferObjectType"
    )
    @Greedy
    @Transform(type = TransferObjectType.class)
    @Guard(method = "isUpdateSupportedTO")
    public TransformFunction<TransferObjectType, BoundTransferOperation> createValidateUpdateTransferOperationForTransferObjectType() {
        return (source, ctx) -> {
            BoundTransferOperation target = ctx.create(BoundTransferOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_VALIDATE_UPDATE_TRANSFER_OPERATION_FOR_TO, ctx);

            String fqName = getNamespaceElementFQName(source).replace("::", "_");
            target.setName("_validateUpdateInstance" + capitalize(fqName));

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(behaviour, source, SUFFIX_VALIDATE_UPDATE_TRANSFER_OPERATION_FOR_TO_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.VALIDATE_UPDATE);
            behaviour.setOwner(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            target.setBehaviour(behaviour);

            // Create input parameter
            Parameter input = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(input, source, SUFFIX_VALIDATE_UPDATE_TRANSFER_OPERATION_FOR_TO_INPUT, ctx);
            input.setName("input");
            input.setWrapAsOptional(false);
            input.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            Cardinality inputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(inputCard, source, SUFFIX_VALIDATE_UPDATE_TRANSFER_OPERATION_FOR_TO_INPUT_CARDINALITY, ctx);
            inputCard.setLower(1);
            inputCard.setUpper(1);
            input.setCardinality(inputCard);
            target.setInput(input);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(output, source, SUFFIX_VALIDATE_UPDATE_TRANSFER_OPERATION_FOR_TO_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);
            output.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            Cardinality outputCard = ctx.create(Cardinality.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(outputCard, source, SUFFIX_VALIDATE_UPDATE_TRANSFER_OPERATION_FOR_TO_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Set binding
            target.setBinding(ctx.executeParentRule("CreateValidateUpdateOperationForTransferObjectType", source));

            // Add to TransferObjectType's operations
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created ValidateUpdateTransferOperationForTransferObjectType: {}", target.getName());
            return target;
        };
    }

    /**
     * Create delete transfer operation for TransferObjectType.
     * ETL equivalent: CreateDeleteTransferOperationForTransferObjectType
     */
    @TransformRule(
        name = "CreateDeleteTransferOperationForTransferObjectType",
        description = "Create delete transfer operation for TransferObjectType"
    )
    @Greedy
    @Transform(type = TransferObjectType.class)
    @Guard(method = "isDeleteSupportedTO")
    public TransformFunction<TransferObjectType, BoundTransferOperation> createDeleteTransferOperationForTransferObjectType() {
        return (source, ctx) -> {
            BoundTransferOperation target = ctx.create(BoundTransferOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_DELETE_TRANSFER_OPERATION_FOR_TO, ctx);

            String fqName = getNamespaceElementFQName(source).replace("::", "_");
            target.setName("_deleteInstance" + capitalize(fqName));

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(behaviour, source, SUFFIX_DELETE_TRANSFER_OPERATION_FOR_TO_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.DELETE_INSTANCE);
            behaviour.setOwner(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx));
            target.setBehaviour(behaviour);

            // Set binding
            target.setBinding(ctx.executeParentRule("CreateDeleteOperationForTransferObjectType", source));

            // Add to TransferObjectType's operations
            hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                    EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(source, ctx);
            if (psmTO != null) {
                TransformationHelper.addOperationToTransferObject(psmTO, target);
            }

            LOG.debug("Created DeleteTransferOperationForTransferObjectType: {}", target.getName());
            return target;
        };
    }

    // ==================== Helper Methods ====================

    /**
     * Get the PSM TransferOperation equivalent for an ESM Operation.
     * Equivalent to EPL operation ESM!Operation getPSMTransferOperationEquivalent().
     * Returns EObject since both BoundTransferOperation and UnboundOperation extend it.
     */
    private EObject getPSMTransferOperationEquivalent(Operation source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        OperationType opType = source.getOperationType();
        boolean isOnEntityType = source.eContainer() instanceof EntityType;

        if (opType != OperationType.STATIC && isOnEntityType) {
            return ctx.executeParentRule("CreateBoundTransferOperationInDefaultTransferObjectType", source);
        } else if (opType == OperationType.INSTANCE && !isOnEntityType) {
            return ctx.executeParentRule("CreateInstanceTransferOperation", source);
        } else if (opType == OperationType.MAPPED) {
            return ctx.executeParentRule("CreateBoundTransferOperation", source);
        } else if (opType == OperationType.STATIC && isOnEntityType) {
            return ctx.executeParentRule("CreateUnboundTransferOperationInDefaultTransferObjectType", source);
        } else if (opType == OperationType.STATIC && !isOnEntityType) {
            return ctx.executeParentRule("CreateInPlaceUnboundOperation", source);
        }
        return null;
    }

    private hu.blackbelt.judo.meta.psm.accesspoint.AbstractActorType getPSMActorType(
            ActorType actor, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        // Check if actor has a principal and if it's mapped
        if (actor.getPrincipal() == null) {
            // ZETA: Use named equivalent for explicit rule resolution
            return ctx.equivalent(actor, "CreateActorTypeWithoutPrincipal");
        } else if (actor.getPrincipal().getMapping() != null) {
            // ZETA: Use named equivalent for explicit rule resolution
            return ctx.equivalent(actor, CREATE_MAPPED_ACTOR_TYPE);
        } else {
            // ZETA: Use named equivalent for explicit rule resolution
            return ctx.equivalent(actor, CREATE_ACTOR_TYPE);
        }
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }

    private String getNamespaceElementFQName(hu.blackbelt.judo.meta.esm.namespace.NamespaceElement element) {
        return EsmNamespaceElementExtensions.getNamespaceElementFQName(element);
    }

    private boolean isUpdateAllowed(Operation op) {
        // ETL logic: if output is defined, delegate to output.isUpdateAllowed()
        if (op.getOutput() != null) {
            return op.getOutput().isUpdateAllowed();
        }
        return false;
    }

    private boolean isDeleteAllowed(Operation op) {
        // ETL logic: if output is defined, delegate to output.isDeleteAllowed()
        if (op.getOutput() != null) {
            return op.getOutput().isDeleteAllowed();
        }
        return false;
    }

    // ==================== Guard Methods ====================

    public boolean shouldGenerateBehaviours(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Boolean generateBehaviours = ctx.getAttribute("generateBehaviours");
        return generateBehaviours == null || generateBehaviours;
    }

    public boolean shouldGeneratePrincipalOperation(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof ActorType)) {
            return false;
        }
        ActorType actor = (ActorType) eObject;
        return actor.getPrincipal() != null;
    }

    public boolean shouldGenerateOperations(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        Boolean generateOperations = ctx.getAttribute("generateOperations");
        return generateOperations == null || generateOperations;
    }

    public boolean isBoundOperationOnEntity(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateOperations(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof Operation)) {
            return false;
        }
        Operation op = (Operation) eObject;
        return op.getOperationType() != OperationType.STATIC
                && op.eContainer() instanceof EntityType;
    }

    public boolean isStaticOperationOnEntity(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateOperations(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof Operation)) {
            return false;
        }
        Operation op = (Operation) eObject;
        return op.getOperationType() == OperationType.STATIC
                && op.eContainer() instanceof EntityType;
    }

    public boolean isStaticOperationOnTO(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateOperations(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof Operation)) {
            return false;
        }
        Operation op = (Operation) eObject;
        return op.getOperationType() == OperationType.STATIC
                && op.eContainer() instanceof TransferObjectType
                && !(op.eContainer() instanceof EntityType);
    }

    /**
     * Guard for CreateValidateUnboundOperationForOperation.
     * ETL guard: generateBehaviours and s.input.isDefined() and not s.input.target.isMapped()
     */
    public boolean isValidateOperationInputSupported(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof Operation)) {
            return false;
        }
        Operation op = (Operation) eObject;
        // Check if operation has input
        if (op.getInput() == null) {
            return false;
        }
        // Check if input target is not mapped (unmapped TransferObjectType)
        hu.blackbelt.judo.meta.esm.structure.Class target = op.getInput().getTarget();
        if (target instanceof TransferObjectType) {
            TransferObjectType tot = (TransferObjectType) target;
            // Not mapped means no mapping or not an EntityType
            return tot.getMapping() == null;
        }
        return false;
    }

    public boolean isInstanceOperationOnTO(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateOperations(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof Operation)) {
            return false;
        }
        Operation op = (Operation) eObject;
        return op.getOperationType() == OperationType.INSTANCE
                && op.eContainer() instanceof TransferObjectType
                && !(op.eContainer() instanceof EntityType);
    }

    public boolean isListSupportedAccess(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof Access)) {
            return false;
        }
        Access access = (Access) eObject;
        return EsmUtils.isListSupported(access);
    }

    public boolean isCreateSupportedAccess(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof Access)) {
            return false;
        }
        Access access = (Access) eObject;
        return EsmUtils.isCreateSupported(access);
    }

    public boolean isValidateCreateSupportedAccess(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof Access)) {
            return false;
        }
        Access access = (Access) eObject;
        return EsmUtils.isValidateCreateSupported(access);
    }

    public boolean isExportSupportedAccess(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof Access)) {
            return false;
        }
        Access access = (Access) eObject;
        return EsmUtils.isExportSupported(access);
    }

    // ==================== RelationFeature Guard Methods ====================

    public boolean isListSupportedRelation(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature rel = (RelationFeature) eObject;
        return EsmUtils.isListSupported(rel);
    }

    public boolean isCreateSupportedRelation(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature rel = (RelationFeature) eObject;
        return EsmUtils.isCreateSupported(rel);
    }

    public boolean isValidateCreateSupportedRelation(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature rel = (RelationFeature) eObject;
        return EsmUtils.isValidateCreateSupported(rel);
    }

    public boolean isSetReferenceSupportedRelation(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature rel = (RelationFeature) eObject;
        return EsmUtils.isSetReferenceSupported(rel);
    }

    public boolean isUnsetReferenceSupportedRelation(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature rel = (RelationFeature) eObject;
        return EsmUtils.isUnsetReferenceSupported(rel);
    }

    public boolean isAddReferenceSupportedRelation(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature rel = (RelationFeature) eObject;
        return EsmUtils.isAddReferenceSupported(rel);
    }

    public boolean isRemoveReferenceSupportedRelation(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature rel = (RelationFeature) eObject;
        return EsmUtils.isRemoveReferenceSupported(rel);
    }

    public boolean isExportSupportedRelation(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature rel = (RelationFeature) eObject;
        return EsmUtils.isExportSupported(rel);
    }

    public boolean isGetRangeSupportedRelation(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof RelationFeature)) {
            return false;
        }
        RelationFeature rel = (RelationFeature) eObject;
        return EsmUtils.isGetRangeSupported(rel);
    }

    // ==================== TransferObjectType Guard Methods ====================

    public boolean isRefreshSupportedTO(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof TransferObjectType)) {
            return false;
        }
        // Note: Don't skip EntityType - ETL processes all TransferObjectType including EntityType
        // The EsmUtils methods naturally filter based on mapping != null
        TransferObjectType tot = (TransferObjectType) eObject;
        return EsmUtils.isRefreshSupported(tot);
    }

    public boolean isUpdateSupportedTO(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof TransferObjectType)) {
            return false;
        }
        TransferObjectType tot = (TransferObjectType) eObject;
        return EsmUtils.isUpdateSupported(tot);
    }

    public boolean isDeleteSupportedTO(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof TransferObjectType)) {
            return false;
        }
        TransferObjectType tot = (TransferObjectType) eObject;
        return EsmUtils.isDeleteSupported(tot);
    }

    public boolean isGetTemplateSupportedTO(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof TransferObjectType)) {
            return false;
        }
        TransferObjectType tot = (TransferObjectType) eObject;
        // Note: No mapping check needed - EsmUtils.isGetTemplateSupported checks for create-supported relations
        // For EntityType, the operation is added to the default MappedTransferObjectType via getPSMTransferObjectTypeEquivalent()
        return EsmUtils.isGetTemplateSupported(tot);
    }

    // ==================== DataMember Operations ====================

    /**
     * Create GetUploadToken operation for binary DataMember.
     * ETL equivalent: CreateGetUploadTokenOperation
     */
    @TransformRule(
        name = "CreateGetUploadTokenOperation",
        description = "Create GetUploadToken operation for binary DataMember"
    )
    @Greedy
    @Transform(type = DataMember.class)
    @Guard(method = "isGetUploadTokenSupportedDataMember")
    public TransformFunction<DataMember, UnboundOperation> createGetUploadTokenOperation() {
        return (source, ctx) -> {
            UnboundOperation target = ctx.create(UnboundOperation.class);
            // Set ETL-compatible XMI ID
            TransformationHelper.setElementId(target, source, SUFFIX_GET_UPLOAD_TOKEN_TRANSFER_OPERATION, ctx);
            target.setName("_getUploadTokenFor" + capitalize(source.getName()));

            // Create behaviour
            TransferOperationBehaviour behaviour = ctx.create(TransferOperationBehaviour.class);
            TransformationHelper.setElementId(behaviour, source, SUFFIX_GET_UPLOAD_TOKEN_TRANSFER_OPERATION_BEHAVIOUR, ctx);
            behaviour.setBehaviourType(TransferOperationBehaviourType.GET_UPLOAD_TOKEN);

            // Get PSM TransferAttribute for this DataMember
            hu.blackbelt.judo.meta.psm.service.TransferAttribute psmAttr =
                    ctx.equivalent(source, hu.blackbelt.judo.meta.psm.service.TransferAttribute.class);
            if (psmAttr != null) {
                behaviour.setOwner(psmAttr);
            }
            target.setBehaviour(behaviour);

            // Create output parameter
            Parameter output = ctx.create(Parameter.class);
            TransformationHelper.setElementId(output, source, SUFFIX_GET_UPLOAD_TOKEN_TRANSFER_OPERATION_OUTPUT, ctx);
            output.setName("output");
            output.setWrapAsOptional(false);

            // Set output type to UploadTokenType
            Model esmModel = EsmModelExtensions.getModel(source);
            if (esmModel != null) {
                hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType uploadTokenType =
                        ctx.executeParentRule("CreateUploadTokenType", esmModel);
                output.setType(uploadTokenType);
            }

            Cardinality outputCard = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(outputCard, source, SUFFIX_GET_UPLOAD_TOKEN_TRANSFER_OPERATION_OUTPUT_CARDINALITY, ctx);
            outputCard.setLower(1);
            outputCard.setUpper(1);
            output.setCardinality(outputCard);
            target.setOutput(output);

            // Add to parent TransferObjectType's operations
            if (source.eContainer() instanceof TransferObjectType) {
                TransferObjectType containerTO = (TransferObjectType) source.eContainer();
                hu.blackbelt.judo.meta.psm.service.TransferObjectType psmTO =
                        EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(containerTO, ctx);
                if (psmTO != null) {
                    TransformationHelper.addOperationToTransferObject(psmTO, target);
                }
            }

            LOG.debug("Created GetUploadTokenOperation: {}", target.getName());
            return target;
        };
    }

    public boolean isGetUploadTokenSupportedDataMember(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!shouldGenerateBehaviours(eObject, ctx)) {
            return false;
        }
        if (!(eObject instanceof DataMember)) {
            return false;
        }
        DataMember dm = (DataMember) eObject;
        return EsmUtils.isGetUploadTokenSupported(dm);
    }

    // ==================== Parameter Rules (ETL equivalents) ====================

    /**
     * Guard for parameter rules - checks generateOperations flag.
     */
    public boolean isParameterWithGenerateOperations(EObject eObject,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        return shouldGenerateOperations(eObject, ctx)
                && eObject instanceof hu.blackbelt.judo.meta.esm.operation.Parameter;
    }

    /**
     * Create Cardinality for Parameter.
     * ETL equivalent: CreateCardinalityForParameter
     *
     * <p>This standalone rule ensures every ESM Parameter gets a Cardinality with
     * the ID (esm/&lt;param-id&gt;)/CardinalityForParameter, matching ETL output.</p>
     */
    @TransformRule(
        name = "CreateCardinalityForParameter",
        description = "Create Cardinality for Parameter"
    )
    @Greedy
    @Transform(type = hu.blackbelt.judo.meta.esm.operation.Parameter.class)
    @Guard(method = "isParameterWithGenerateOperations")
    public TransformFunction<hu.blackbelt.judo.meta.esm.operation.Parameter, Cardinality> createCardinalityForParameter() {
        return (source, ctx) -> {
            Cardinality target = ctx.create(Cardinality.class);
            TransformationHelper.setElementId(target, source, SUFFIX_INSTANCE_TRANSFER_OPERATION_CARDINALITY, ctx);
            target.setUpper(source.getUpper());
            target.setLower(source.getLower());

            LOG.debug("Created CardinalityForParameter for: {}", source.getName());
            return target;
        };
    }

    /**
     * Create Parameter (PSM) from ESM Parameter.
     * ETL equivalent: CreateParameter
     *
     * <p>This standalone rule ensures every ESM Parameter gets a PSM Parameter with
     * the ID (esm/&lt;param-id&gt;)/Parameter, matching ETL output. The parameter is also
     * added to its parent operation's input/output/faults.</p>
     */
    @TransformRule(
        name = "CreateParameter",
        description = "Create PSM Parameter from ESM Parameter"
    )
    @Extends(CREATE_NAMED_ELEMENT)
    @Greedy
    @Transform(type = hu.blackbelt.judo.meta.esm.operation.Parameter.class)
    @Guard(method = "isParameterWithGenerateOperations")
    public TransformFunction<hu.blackbelt.judo.meta.esm.operation.Parameter, Parameter> createParameter() {
        return (source, ctx) -> {
            Parameter target = ctx.createTarget(Parameter.class);
            // Set ETL-compatible XMI ID: (esm/<param-id>)/Parameter
            TransformationHelper.setElementId(target, source, SUFFIX_CREATE_INSTANCE_TRANSFER_OPERATION_PARAMETER, ctx);

            target.setName(source.getName());

            // Set cardinality from the CardinalityForParameter rule
            Cardinality cardinality = ctx.executeParentRule("CreateCardinalityForParameter", source);
            target.setCardinality(cardinality);

            // Set type from target's PSM equivalent
            if (source.getTarget() instanceof TransferObjectType) {
                target.setType(EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(
                        (TransferObjectType) source.getTarget(), ctx));
            }

            target.setWrapAsOptional(false);

            // Assign parameter to parent operation's PSM equivalent.
            // ETL uses s.eContainer.getPSMEquivalent() which dispatches based on operation type:
            //   - non-STATIC on EntityType → CreateBoundOperation (BoundOperation)
            //   - MAPPED → CreateBoundTransferOperation (BoundTransferOperation)
            //   - INSTANCE on non-EntityType → CreateInstanceOperation (BoundOperation)
            if (source.eContainer() instanceof Operation) {
                Operation parentOp = (Operation) source.eContainer();
                assignParameterToParentOperation(target, source, parentOp, ctx);
            }

            LOG.debug("Created Parameter: {}", target.getName());
            return target;
        };
    }

    /**
     * Assign a PSM Parameter to its parent operation's PSM equivalent.
     * Mirrors ETL's getPSMEquivalent() dispatch logic from operation.eol:
     *   - non-STATIC on EntityType → CreateBoundOperation
     *   - MAPPED → CreateBoundTransferOperation
     *   - INSTANCE on non-EntityType → CreateInstanceOperation
     */
    private void assignParameterToParentOperation(
            Parameter psmParam,
            hu.blackbelt.judo.meta.esm.operation.Parameter esmParam,
            Operation parentOp,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {

        if (parentOp.getOperationType() != OperationType.STATIC
                && parentOp.eContainer() instanceof EntityType) {
            // non-STATIC on EntityType → BoundOperation
            BoundOperation psmOp = ctx.executeParentRule("CreateBoundOperation", parentOp);
            if (psmOp != null) {
                assignParamToOperation(psmParam, esmParam, parentOp, psmOp);
            }
        } else if (parentOp.getOperationType() == OperationType.MAPPED) {
            // MAPPED → BoundTransferOperation
            BoundTransferOperation psmOp = ctx.executeParentRule("CreateBoundTransferOperation", parentOp);
            if (psmOp != null) {
                assignParamToBoundTransferOperation(psmParam, esmParam, parentOp, psmOp);
            }
        }
        // NOTE: INSTANCE on non-EntityType is NOT handled here because
        // CreateInstanceOperation already creates parameters inline.
    }

    private void assignParamToOperation(
            Parameter psmParam,
            hu.blackbelt.judo.meta.esm.operation.Parameter esmParam,
            Operation parentOp,
            BoundOperation psmOp) {
        if (parentOp.getInput() == esmParam) {
            psmOp.setInput(psmParam);
        } else if (parentOp.getOutput() == esmParam) {
            psmOp.setOutput(psmParam);
        } else if (parentOp.getFaults().contains(esmParam)) {
            psmOp.getFaults().add(psmParam);
        }
    }

    private void assignParamToBoundTransferOperation(
            Parameter psmParam,
            hu.blackbelt.judo.meta.esm.operation.Parameter esmParam,
            Operation parentOp,
            BoundTransferOperation psmOp) {
        if (parentOp.getInput() == esmParam) {
            psmOp.setInput(psmParam);
        } else if (parentOp.getOutput() == esmParam) {
            psmOp.setOutput(psmParam);
        } else if (parentOp.getFaults().contains(esmParam)) {
            psmOp.getFaults().add(psmParam);
        }
    }
}
