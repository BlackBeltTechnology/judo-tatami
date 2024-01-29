package hu.blackbelt.judo.tatami.esm2psm;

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

import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.accesspoint.ClaimType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilder;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.util.builder.DataMemberBuilder;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.ui.Column;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.meta.esm.ui.util.builder.DataColumnBuilder;
import hu.blackbelt.judo.meta.esm.ui.util.builder.TransferObjectFormBuilder;
import hu.blackbelt.judo.meta.esm.ui.util.builder.TransferObjectTableBuilder;
import hu.blackbelt.judo.meta.esm.ui.util.builder.TransferObjectViewBuilder;
import hu.blackbelt.judo.meta.psm.PsmUtils;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.meta.psm.service.*;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.junit.jupiter.api.*;

import java.io.File;
import java.lang.Class;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.*;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.calculatePsmValidationScriptURI;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.validatePsm;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.SaveArguments.psmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.executeEsm2PsmTransformation;
import static org.junit.jupiter.api.Assertions.*;

@Slf4j
public class EsmOperation2PsmOperationTest {

    private final String TEST = "test";
    private final String TARGET_TEST_CLASSES = "target/test-classes";

    EsmModel esmModel;

    String testName;
    Map<EObject, List<EObject>> resolvedTrace;
    PsmModel psmModel;
    Esm2PsmTransformationTrace esm2PsmTransformationTrace;

    @BeforeEach
    void setUp() throws Exception {
        // Loading ESM to isolated ResourceSet, because in Tatami
        // there is no new namespace registration made.
        esmModel = buildEsmModel().build();

        // Create empty PSM model
        psmModel = buildPsmModel().build();
    }

    @AfterEach
    void tearDown() throws Exception {
        final String traceFileName = testName + "-esm2psm.model";

        // Saving trace map
        esm2PsmTransformationTrace.save(new File(TARGET_TEST_CLASSES, traceFileName));

        // Loading trace map
        Esm2PsmTransformationTrace esm2PsmTransformationTraceLoaded = Esm2PsmTransformationTrace
                .fromModelsAndTrace(TEST, esmModel, psmModel, new File(TARGET_TEST_CLASSES, traceFileName));

        // Resolve serialized URI's as EObject map
        resolvedTrace = esm2PsmTransformationTraceLoaded.getTransformationTrace();

        // Printing trace
        for (EObject e : resolvedTrace.keySet()) {
            for (EObject t : resolvedTrace.get(e)) {
                log.trace(e.toString() + " -> " + t.toString());
            }
        }

        psmModel.savePsmModel(psmSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, testName + "-psm.model")));
    }

    private void transform() throws Exception {
        assertTrue(esmModel.isValid());
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validateEsm(bufferedLog, esmModel, calculateEsmValidationScriptURI());
        }

        // Make transformation which returns the trace with the serialized URI's
        esm2PsmTransformationTrace = executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(psmModel)
                .createTrace(true));

        assertTrue(psmModel.isValid());
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validatePsm(bufferedLog, psmModel, calculatePsmValidationScriptURI());
        }
    }

    private static final String MODEL_NAME = "Model";
    private static final String ENTITY_TYPE_NAME = "E";
    private static final String ABSTRACT_ENTITY_TYPE_NAME = "A";
    private static final String MAPPED_TRANSFER_OBJECT_TYPE_NAME = "M";
    private static final String UNMAPPED_TRANSFER_OBJECT_TYPE_NAME = "U";

    private static final String BOUND_OPERATION_NAME = "boundOperation";
    private static final String ABSTRACT_OPERATION_NAME_WITH_BODY = "abstractOperation1";
    private static final String ABSTRACT_OPERATION_NAME_WITH_CUSTOMIMPLEMENTATION = "abstractOperation2";
    private static final String STATIC_OPERATION_NAME = "staticOperation";
    private static final String BOUND_OPERATION_NAME_IN_MAPPED_TRANSFER_OBJECT_TYPE = "boundOperation2";
    private static final String STATIC_OPERATION_NAME_IN_MAPPED_TRANSFER_OBJECT_TYPE = "staticOperation2";
    private static final String STATIC_REFERENCING_OPERATION_NAME_IN_UNMAPPED_TRANSFER_OBJECT_TYPE = "staticOperation3";
    private static final String STATIC_OPERATION_NAME_IN_UNMAPPED_TRANSFER_OBJECT_TYPE = "staticOperation4";

    private static final String INPUT_PARAMETER_ENTITY_TYPE_NAME = "InputEntityType";
    private static final String INPUT_PARAMETER_TYPE_NAME = "InputType";
    private static final String INPUT_PARAMETER_NAME = "input";

    private static final String OUTPUT_PARAMETER_TYPE_NAME = "OutputType";
    private static final String OUTPUT_PARAMETER_NAME = "output";

    private static final String FAULT1_TYPE_NAME = "Fault1Type";
    private static final String FAULT1_NAME = "fault1";

    private static final String FAULT2_TYPE_NAME = "Fault2Type";
    private static final String FAULT2_NAME = "fault2";

    private static final int INPUT_PARAMETER_CARDINALITY_LOWER = 0;
    private static final int INPUT_PARAMETER_CARDINALITY_UPPER = 1;

    private static final int OUTPUT_PARAMETER_CARDINALITY_LOWER = 0;
    private static final int OUTPUT_PARAMETER_CARDINALITY_UPPER = 1;

    private static final Predicate<OperationDeclaration> EXPECTED_INPUT_AND_OUTPUT_PARAMETERS = o -> o.getInput() != null && o.getOutput() != null &&
            INPUT_PARAMETER_NAME.equals(o.getInput().getName()) &&
            (MODEL_NAME + PsmUtils.NAMESPACE_SEPARATOR + INPUT_PARAMETER_TYPE_NAME).equals(PsmUtils.namespaceElementToString(o.getInput().getType())) &&
            o.getInput().getCardinality() != null && o.getInput().getCardinality().getLower() == INPUT_PARAMETER_CARDINALITY_LOWER && o.getInput().getCardinality().getUpper() == INPUT_PARAMETER_CARDINALITY_UPPER &&
            OUTPUT_PARAMETER_NAME.equals(o.getOutput().getName()) &&
            (MODEL_NAME + PsmUtils.NAMESPACE_SEPARATOR + OUTPUT_PARAMETER_TYPE_NAME).equals(PsmUtils.namespaceElementToString(o.getOutput().getType())) &&
            o.getOutput().getCardinality() != null && o.getOutput().getCardinality().getLower() == OUTPUT_PARAMETER_CARDINALITY_LOWER && o.getOutput().getCardinality().getUpper() == OUTPUT_PARAMETER_CARDINALITY_UPPER;

    private OperationBuilder parameterDecorator(final OperationBuilder operationBuilder, final TransferObjectType inputParameterType, final TransferObjectType outputParameterType, final TransferObjectType fault1Type, final TransferObjectType fault2Type) {
        return operationBuilder
                .withInput(newParameterBuilder()
                        .withName(INPUT_PARAMETER_NAME)
                        .withTarget(inputParameterType)
                        .withLower(INPUT_PARAMETER_CARDINALITY_LOWER)
                        .withUpper(INPUT_PARAMETER_CARDINALITY_UPPER)
                        .withRangeType(RangeType.DERIVED)
                        .withRangeExpression(MODEL_NAME + EsmUtils.NAMESPACE_SEPARATOR + inputParameterType.getName())
                        .build())
                .withOutput(newParameterBuilder()
                        .withName(OUTPUT_PARAMETER_NAME)
                        .withTarget(outputParameterType)
                        .withLower(OUTPUT_PARAMETER_CARDINALITY_LOWER)
                        .withUpper(OUTPUT_PARAMETER_CARDINALITY_UPPER)
                        .build())
                .withFaults(Arrays.asList(
                        newParameterBuilder()
                                .withName(FAULT1_NAME)
                                .withLower(1).withUpper(1)
                                .withTarget(fault1Type)
                                .build(),
                        newParameterBuilder()
                                .withName(FAULT2_NAME)
                                .withLower(1).withUpper(1)
                                .withTarget(fault2Type)
                                .build()));
    }

    @Test
    void testCreateSimpleOperations() throws Exception {
        testName = "CreateBoundOperations";

        final String body = "return;";

        final EntityType inputMapping = newEntityTypeBuilder()
                .withName(INPUT_PARAMETER_ENTITY_TYPE_NAME)
                .build();
        inputMapping.setMappedEntity(inputMapping);

        final TransferObjectType inputParameterType = newTransferObjectTypeBuilder()
                .withName(INPUT_PARAMETER_TYPE_NAME)
                .build();

        inputParameterType.setMappedEntity(inputMapping);

        final TransferObjectType outputParameterType = newTransferObjectTypeBuilder()
                .withName(OUTPUT_PARAMETER_TYPE_NAME)
                .build();

        final TransferObjectType fault1Type = newTransferObjectTypeBuilder()
                .withName(FAULT1_TYPE_NAME)
                .build();

        final TransferObjectType fault2Type = newTransferObjectTypeBuilder()
                .withName(FAULT2_TYPE_NAME)
                .build();

        final EntityType entityType = newEntityTypeBuilder().withName(ENTITY_TYPE_NAME).withAbstract_(false)
                .withOperations(parameterDecorator(newOperationBuilder()
                                .withName(BOUND_OPERATION_NAME)
                                .withBinding("")
                                .withBody(body),
                        inputParameterType, outputParameterType, fault1Type, fault2Type).build())
                .withOperations(parameterDecorator(newOperationBuilder()
                                .withName(STATIC_OPERATION_NAME)
                                .withOperationType(OperationType.STATIC)
                                .withBinding("")
                                .withBody(body),
                        inputParameterType, outputParameterType, fault1Type, fault2Type).build())
                .build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        final EntityType abstractEntityType = newEntityTypeBuilder().withName(ABSTRACT_ENTITY_TYPE_NAME).withAbstract_(true)
                .withOperations(newOperationBuilder()
                        .withName(ABSTRACT_OPERATION_NAME_WITH_BODY)
                        .withBinding("")
                        .withBody(body)
                        .withOperationType(OperationType.ABSTRACT)
                        .build())
                .withOperations(newOperationBuilder()
                        .withName(ABSTRACT_OPERATION_NAME_WITH_CUSTOMIMPLEMENTATION)
                        .withBinding("")
                        .withCustomImplementation(true)
                        .withOperationType(OperationType.ABSTRACT)
                        .build())
                .build();
        abstractEntityType.setMapping(newMappingBuilder().withTarget(abstractEntityType).build());

        final TransferObjectType mappedTransferObjectType = newTransferObjectTypeBuilder().withName(MAPPED_TRANSFER_OBJECT_TYPE_NAME)
                .withMapping(newMappingBuilder().withTarget(entityType).build())
                .withOperations(parameterDecorator(newOperationBuilder()
                                .withName(BOUND_OPERATION_NAME_IN_MAPPED_TRANSFER_OBJECT_TYPE)
                                .withOperationType(OperationType.MAPPED)
                                .withBinding(BOUND_OPERATION_NAME)
                                .withBody(""),
                        inputParameterType, outputParameterType, fault1Type, fault2Type).build())
                .build();

        final TransferObjectType unmappedTransferObjectType = newTransferObjectTypeBuilder().withName(UNMAPPED_TRANSFER_OBJECT_TYPE_NAME)
                .withOperations(parameterDecorator(newOperationBuilder()
                                .withName(STATIC_OPERATION_NAME_IN_UNMAPPED_TRANSFER_OBJECT_TYPE)
                                .withOperationType(OperationType.STATIC)
                                .withBinding("")
                                .withBody(body),
                        inputParameterType, outputParameterType, fault1Type, fault2Type).build())
                .build();

        final Model model = newModelBuilder()
                .withName(MODEL_NAME)
                .withElements(entityType,
                        abstractEntityType,
                        mappedTransferObjectType,
                        unmappedTransferObjectType,
                        inputMapping,
                        inputParameterType,
                        outputParameterType,
                        fault1Type,
                        fault2Type)
                .build();

        esmModel.addContent(model);

        transform();

        final Optional<hu.blackbelt.judo.meta.psm.namespace.Model> psmModel = allPsm(hu.blackbelt.judo.meta.psm.namespace.Model.class)
                .filter(m -> MODEL_NAME.equals(m.getName())).findAny();
        assertTrue(psmModel.isPresent());

        final Optional<hu.blackbelt.judo.meta.psm.data.EntityType> e = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(et -> ENTITY_TYPE_NAME.equals(et.getName()))
                .findAny();
        assertTrue(e.isPresent());
        assertTrue(e.get().getOperations().stream().anyMatch(o -> BOUND_OPERATION_NAME.equals(o.getName()) && EXPECTED_INPUT_AND_OUTPUT_PARAMETERS.test(o)));

        final Optional<hu.blackbelt.judo.meta.psm.data.EntityType> a = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(et -> ABSTRACT_ENTITY_TYPE_NAME.equals(et.getName()))
                .findAny();
        assertTrue(a.isPresent());
        assertTrue(a.get().getOperations().stream().anyMatch(o -> ABSTRACT_OPERATION_NAME_WITH_BODY.equals(o.getName()) && o.getImplementation() == null));
        assertTrue(a.get().getOperations().stream().anyMatch(o -> ABSTRACT_OPERATION_NAME_WITH_CUSTOMIMPLEMENTATION.equals(o.getName()) && o.getImplementation() == null));

        final Optional<hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType> m = allPsm(hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType.class)
                .filter(t -> MAPPED_TRANSFER_OBJECT_TYPE_NAME.equals(t.getName()))
                .findAny();
        assertTrue(m.isPresent());
        assertTrue(m.get().getOperations().stream().anyMatch(o -> BOUND_OPERATION_NAME_IN_MAPPED_TRANSFER_OBJECT_TYPE.equals(o.getName()) && EXPECTED_INPUT_AND_OUTPUT_PARAMETERS.test(o)));
        Optional<TransferOperation> getInputRangeOperation = m.get().getOperations().stream().filter(o -> o.getBehaviour() != null && TransferOperationBehaviourType.GET_RANGE.equals(o.getBehaviour().getBehaviourType())).findAny();

        assertTrue(getInputRangeOperation.isPresent());
        assertTrue(getInputRangeOperation.get().getBehaviour().getOwner() instanceof BoundTransferOperation);
        assertEquals(getInputRangeOperation.get().eContainer(), getInputRangeOperation.get().getBehaviour().getOwner().eContainer());

        final Optional<hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType> u = allPsm(hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType.class)
                .filter(t -> UNMAPPED_TRANSFER_OBJECT_TYPE_NAME.equals(t.getName()))
                .findAny();
        assertTrue(u.isPresent());
        assertTrue(u.get().getOperations().stream().anyMatch(o -> STATIC_OPERATION_NAME_IN_UNMAPPED_TRANSFER_OBJECT_TYPE.equals(o.getName()) && EXPECTED_INPUT_AND_OUTPUT_PARAMETERS.test(o)));

        final Optional<hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType> detaultE = allPsm(hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType.class)
                .filter(t -> ENTITY_TYPE_NAME.equals(t.getName()) && !t.isOptional())
                .findAny();
        assertTrue(detaultE.isPresent());
        assertTrue(detaultE.get().getOperations().stream().anyMatch(o -> BOUND_OPERATION_NAME.equals(o.getName()) && EXPECTED_INPUT_AND_OUTPUT_PARAMETERS.test(o)));
        assertTrue(detaultE.get().getOperations().stream().anyMatch(o -> STATIC_OPERATION_NAME.equals(o.getName()) && EXPECTED_INPUT_AND_OUTPUT_PARAMETERS.test(o)));
    }

    @Test
    void testUpdateDeleteFlagsOfOperations() throws Exception {
        testName = "UpdateDeleteFlagsOfOperations";

        final String body = "return;";

        final TransferObjectType outputParameterTypeU = newTransferObjectTypeBuilder()
                .withName("OutputType_U")
                .withDeleteable(true)
                .withUpdateable(false)
                .build();
        final TransferObjectType outputParameterTypeD = newTransferObjectTypeBuilder()
                .withName("OutputType_D")
                .withDeleteable(true)
                .withUpdateable(false)
                .build();

        final EntityType entityType = newEntityTypeBuilder().withName(ENTITY_TYPE_NAME).withAbstract_(false)
                .withOperations(newOperationBuilder()
                        .withName("BoundOperation1")
                        .withBinding("")
                        .withBody(body)
                        .withOutput(newParameterBuilder()
                                .withName(OUTPUT_PARAMETER_NAME)
                                .withTarget(outputParameterTypeU)
                                .withLower(OUTPUT_PARAMETER_CARDINALITY_LOWER)
                                .withUpper(OUTPUT_PARAMETER_CARDINALITY_UPPER)
                                .withTargetDefinedCRUD(false)
                                .withDeleteable(true)
                                .withUpdateable(true)
                                .build()).build())
                .withOperations(newOperationBuilder()
                        .withName("BoundOperation2")
                        .withBinding("")
                        .withBody(body)
                        .withOutput(newParameterBuilder()
                                .withName(OUTPUT_PARAMETER_NAME)
                                .withTarget(outputParameterTypeD)
                                .withLower(OUTPUT_PARAMETER_CARDINALITY_LOWER)
                                .withUpper(OUTPUT_PARAMETER_CARDINALITY_UPPER)
                                .withTargetDefinedCRUD(false)
                                .withDeleteable(false)
                                .withUpdateable(false)
                                .build()).build())
                .build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        final TransferObjectType mappedTransferObjectType = newTransferObjectTypeBuilder().withName(MAPPED_TRANSFER_OBJECT_TYPE_NAME)
                .withMapping(newMappingBuilder().withTarget(entityType).build())
                .withOperations(newOperationBuilder()
                                .withName("BoundOperation1")
                                .withOperationType(OperationType.MAPPED)
                                .withBinding("BoundOperation1")
                                .withBody("")
                                .withOutput(newParameterBuilder()
                                        .withName(OUTPUT_PARAMETER_NAME)
                                        .withTarget(outputParameterTypeU)
                                        .withLower(OUTPUT_PARAMETER_CARDINALITY_LOWER)
                                        .withUpper(OUTPUT_PARAMETER_CARDINALITY_UPPER)
                                        .withTargetDefinedCRUD(false)
                                        .withDeleteable(true)
                                        .withUpdateable(false)
                                        .build()).build())
                .withOperations(newOperationBuilder()
                        .withName("BoundOperation2")
                        .withOperationType(OperationType.MAPPED)
                        .withBinding("BoundOperation2")
                        .withBody("")
                        .withOutput(newParameterBuilder()
                                .withName(OUTPUT_PARAMETER_NAME)
                                .withTarget(outputParameterTypeD)
                                .withLower(OUTPUT_PARAMETER_CARDINALITY_LOWER)
                                .withUpper(OUTPUT_PARAMETER_CARDINALITY_UPPER)
                                .withTargetDefinedCRUD(true)
                                .withDeleteable(true)
                                .withUpdateable(true)
                                .build()).build())
                .build();

        final TransferObjectType unmappedTransferObjectType = newTransferObjectTypeBuilder().withName(UNMAPPED_TRANSFER_OBJECT_TYPE_NAME)
                .withOperations(newOperationBuilder()
                                .withName(STATIC_OPERATION_NAME_IN_UNMAPPED_TRANSFER_OBJECT_TYPE)
                                .withOperationType(OperationType.STATIC)
                                .withBinding("")
                                .withBody(body)
                                .withOutput(newParameterBuilder()
                                        .withName(OUTPUT_PARAMETER_NAME)
                                        .withTarget(outputParameterTypeD)
                                        .withLower(OUTPUT_PARAMETER_CARDINALITY_LOWER)
                                        .withUpper(OUTPUT_PARAMETER_CARDINALITY_UPPER)
                                        .withTargetDefinedCRUD(false)
                                        .withDeleteable(true)
                                        .withUpdateable(true)
                                        .build())
                        .build())
                .build();

        final Model model = newModelBuilder().withName(MODEL_NAME).build();

        model.getElements().addAll(Arrays.asList(entityType, mappedTransferObjectType, unmappedTransferObjectType, outputParameterTypeD, outputParameterTypeU));

        esmModel.addContent(model);

        transform();

        final Optional<hu.blackbelt.judo.meta.psm.namespace.Model> psmModel = allPsm(hu.blackbelt.judo.meta.psm.namespace.Model.class)
                .filter(m -> MODEL_NAME.equals(m.getName())).findAny();
        assertTrue(psmModel.isPresent());

        final Optional<hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType> m = allPsm(hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType.class)
                .filter(t -> MAPPED_TRANSFER_OBJECT_TYPE_NAME.equals(t.getName()))
                .findAny();
        assertTrue(m.isPresent());

        final Optional<TransferOperation> psmBoundOperation1 = m.get().getOperations().stream().filter(o -> o.getName().equals("BoundOperation1")).findAny();
        assertTrue(psmBoundOperation1.isPresent());
        assertTrue(psmBoundOperation1.get().isDeleteOnResult());
        assertFalse(psmBoundOperation1.get().isUpdateOnResult());

        final Optional<TransferOperation> psmBoundOperation2 = m.get().getOperations().stream().filter(o -> o.getName().equals("BoundOperation2")).findAny();
        assertTrue(psmBoundOperation2.isPresent());
        assertTrue(psmBoundOperation2.get().isDeleteOnResult());
        assertFalse(psmBoundOperation2.get().isUpdateOnResult());

        final Optional<hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType> u = allPsm(hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType.class)
                .filter(t -> UNMAPPED_TRANSFER_OBJECT_TYPE_NAME.equals(t.getName()))
                .findAny();
        assertTrue(u.isPresent());

        final Optional<TransferOperation> psmUnboundOperation = u.get().getOperations().stream().filter(o -> o.getName().equals(STATIC_OPERATION_NAME_IN_UNMAPPED_TRANSFER_OBJECT_TYPE)).findAny();
        assertTrue(psmUnboundOperation.isPresent());
        assertTrue(psmUnboundOperation.get().isDeleteOnResult());
        assertTrue(psmUnboundOperation.get().isUpdateOnResult());

    }

    @Test
    void testGeneratingBehaviourOfTransferObjectRelations() throws Exception {
        testName = "testGeneratingBehaviourOfTransferObjectRelations";

        final String MODEL_NAME = "Model";
        final String ENTITY_TYPE_D_NAME = "D";
        final String ENTITY_TYPE_E_NAME = "E";
        final String ENTITY_TYPE_F_NAME = "F";
        final String RELATION_NAME_FROM_D_TO_E = "e";
        final String SINGLE_CONTAINMENT_RELATION_NAME = "singleContainment";
        final String MULTIPLE_CONTAINMENT_RELATION_NAME = "multipleContainment";
        final String SINGLE_REFERENCE_RELATION_NAME = "singleReference";
        final String MULTIPLE_REFERENCE_RELATION_NAME = "multipleReference";

        final int LOWER = 2;
        final int UPPER = 5;

        final String NAME_OF_REFRESH_E_OPERATION = "_refreshInstance" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_REFRESH_E_OPERATION_ET = "_refreshInstanceFor" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_UPDATE_INSTANCE_E_OPERATION = "_updateInstance" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_UPDATE_INSTANCE_E_OPERATION_ET = "_updateInstanceFor" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_VALIDATE_UPDATE_E_OPERATION = "_validateUpdateInstance" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_VALIDATE_UPDATE_E_OPERATION_ET = "_validateUpdateInstanceFor" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_DELETE_INSTANCE_E_OPERATION = "_deleteInstance" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_DELETE_INSTANCE_E_OPERATION_ET = "_deleteInstanceFor" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_SET_REFERENCE_SINGLE_REFERENCE_OPERATION = "_setReferenceSingleReference";
        final String NAME_OF_SET_REFERENCE_SINGLE_REFERENCE_OPERATION_ET = "_setReferenceSingleReferenceFor" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_UNSET_REFERENCE_SINGLE_REFERENCE_OPERATION = "_unsetReferenceSingleReference";
        final String NAME_OF_UNSET_REFERENCE_SINGLE_REFERENCE_OPERATION_ET = "_unsetReferenceSingleReferenceFor" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_ADD_REFERENCE_SINGLE_REFERENCE_OPERATION = "_addReferenceSingleReference";
        final String NAME_OF_REMOVE_REFERENCE_SINGLE_REFERENCE_OPERATION = "_removeReferenceSingleReference";
        final String NAME_OF_SET_REFERENCE_MULTIPLE_REFERENCE_OPERATION = "_setReferenceMultipleReference";
        final String NAME_OF_SET_REFERENCE_MULTIPLE_REFERENCE_OPERATION_ET = "_setReferenceMultipleReferenceFor" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_UNSET_REFERENCE_MULTIPLE_REFERENCE_OPERATION = "_unsetReferenceMultipleReference";
        final String NAME_OF_ADD_REFERENCE_MULTIPLE_REFERENCE_OPERATION = "_addReferenceMultipleReference";
        final String NAME_OF_ADD_REFERENCE_MULTIPLE_REFERENCE_OPERATION_ET = "_addReferenceMultipleReferenceFor" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_REMOVE_REFERENCE_MULTIPLE_REFERENCE_OPERATION = "_removeReferenceMultipleReference";
        final String NAME_OF_REMOVE_REFERENCE_MULTIPLE_REFERENCE_OPERATION_ET = "_removeReferenceMultipleReferenceFor" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_SET_REFERENCE_SINGLE_CONTAINMENT_OPERATION = "_setReferenceSingleContainment";
        final String NAME_OF_UNSET_REFERENCE_SINGLE_CONTAINMENT_OPERATION = "_unsetReferenceSingleContainment";
        final String NAME_OF_ADD_REFERENCE_SINGLE_CONTAINMENT_OPERATION = "_addReferenceSingleContainment";
        final String NAME_OF_REMOVE_REFERENCE_SINGLE_CONTAINMENT_OPERATION = "_removeReferenceSingleContainment";
        final String NAME_OF_SET_REFERENCE_MULTIPLE_CONTAINMENT_OPERATION = "_setReferenceMultipleContainment";
        final String NAME_OF_UNSET_REFERENCE_MULTIPLE_CONTAINMENT_OPERATION = "_unsetReferenceMultipleContainment";
        final String NAME_OF_ADD_REFERENCE_MULTIPLE_CONTAINMENT_OPERATION = "_addReferenceMultipleContainment";
        final String NAME_OF_REMOVE_REFERENCE_MULTIPLE_CONTAINMENT_OPERATION = "_removeReferenceMultipleContainment";

        final String NAME_OF_LIST_E_OPERATION = "_listE";
        final String NAME_OF_LIST_E_OPERATION_ET = "_listEFor" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_CREATE_INSTANCE_E_OPERATION = "_createInstanceE";
        final String NAME_OF_CREATE_INSTANCE_E_OPERATION_ET = "_createInstanceEFor" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_VALIDATE_CREATE_E_OPERATION = "_validateCreateInstanceE";
        final String NAME_OF_VALIDATE_CREATE_E_OPERATION_ET = "_validateCreateInstanceEFor" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_REFRESH_D_OPERATION = "_refreshInstance" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_REFRESH_D_OPERATION_ET = "_refreshInstanceFor" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_UPDATE_INSTANCE_D_OPERATION = "_updateInstance" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_UPDATE_INSTANCE_D_OPERATION_ET = "_updateInstanceFor" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_VALIDATE_UPDATE_D_OPERATION = "_validateUpdateInstance" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_VALIDATE_UPDATE_D_OPERATION_ET = "_validateUpdateInstanceFor" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_DELETE_INSTANCE_D_OPERATION = "_deleteInstance" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_DELETE_INSTANCE_D_OPERATION_ET = "_deleteInstanceFor" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_SET_REFERENCE_E_OPERATION = "_setReferenceE";
        final String NAME_OF_SET_REFERENCE_E_OPERATION_ET = "_setReferenceEFor" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_UNSET_REFERENCE_E_OPERATION = "_unsetReferenceE";
        final String NAME_OF_ADD_REFERENCE_E_OPERATION = "_addReferenceE";
        final String NAME_OF_ADD_REFERENCE_E_OPERATION_ET = "_addReferenceEFor" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_REMOVE_REFERENCE_E_OPERATION = "_removeReferenceE";
        final String NAME_OF_REMOVE_REFERENCE_E_OPERATION_ET = "_removeReferenceEFor" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_GET_RANGE_E_OPERATION = "_getRangeReferenceE";
        final String NAME_OF_GET_TEMPLATE_D_OPERATION = "_getTemplateD";

        final String RELATION_NAME_FROM_ACTOR_TO_DLIST = "dList";

        
        final String NAME_OF_EXPORT_E_OPERATION = "_exportE";
        final String NAME_OF_EXPORT_E_OPERATION_ET = "_exportEFor" + MODEL_NAME + "_" + ENTITY_TYPE_D_NAME;
        final String NAME_OF_EXPORT_DLIST_OPERATION = "_exportDList";
        final String NAME_OF_EXPORT_SINGLE_CONTAINMENT_OPERATION = "_exportSingleContainment";
        final String NAME_OF_EXPORT_SINGLE_CONTAINMENT_OPERATION_ET = NAME_OF_EXPORT_SINGLE_CONTAINMENT_OPERATION + "For" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;
        final String NAME_OF_EXPORT_MULTIPLE_CONTAINMENT_OPERATION = "_exportMultipleContainment";
        final String NAME_OF_EXPORT_MULTIPLE_CONTAINMENT_OPERATION_ET = NAME_OF_EXPORT_MULTIPLE_CONTAINMENT_OPERATION + "For" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;;
        final String NAME_OF_EXPORT_SINGLE_REFERENCE_OPERATION = "_exportSingleReference";
        final String NAME_OF_EXPORT_SINGLE_REFERENCE_OPERATION_ET = NAME_OF_EXPORT_SINGLE_REFERENCE_OPERATION + "For" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;;
        final String NAME_OF_EXPORT_MULTIPLE_REFERENCE_OPERATION = "_exportMultipleReference";
        final String NAME_OF_EXPORT_MULTIPLE_REFERENCE_OPERATION_ET = NAME_OF_EXPORT_MULTIPLE_REFERENCE_OPERATION + "For" + MODEL_NAME + "_" + ENTITY_TYPE_E_NAME;;

        
        final String NAME_OF_E_STATIC_OPERATION_WITH_UNMAPPED_INPUT = "staticOperationWithUnmappedInput";
        final String NAME_OF_E_STATIC_OPERATION_WITH_MAPPED_INPUT = "staticOperationWithMappedInput";

        final String NAME_OF_VALIDATE_E_STATIC_OPERATION_INPUT = "_validateOperationInputForStaticOperationWithUnmappedInput";


        final EntityType entityTypeF = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_F_NAME)
                .build();
        entityTypeF.setMapping(newMappingBuilder().withTarget(entityTypeF).build());

        final String body = "return;";

        StringType string = newStringTypeBuilder().withName("string").withMaxLength(256).build();
        
        DataMember attribute = newDataMemberBuilder().withName("attribute").withMemberType(MemberType.STORED).withDataType(string).build();

        final EntityType inputMapping = newEntityTypeBuilder()
                .withName(INPUT_PARAMETER_ENTITY_TYPE_NAME)
                .withAttributes(attribute)
                .build();
        inputMapping.setMappedEntity(inputMapping);

        final TransferObjectType mappedInputParameterType = newTransferObjectTypeBuilder()
                .withName(INPUT_PARAMETER_TYPE_NAME)
                .withAttributes(newDataMemberBuilder()
                		.withName("attribute")
                		.withMemberType(MemberType.MAPPED)
                		.withBinding(attribute)
                		.withDataType(string)
                		.build())
                .build();

        mappedInputParameterType.setMappedEntity(inputMapping);

        final TransferObjectType unmappedInputParameterType = newTransferObjectTypeBuilder()
                .withName(UNMAPPED_TRANSFER_OBJECT_TYPE_NAME)
                .withAttributes(newDataMemberBuilder()
                		.withName("attribute")
                		.withMemberType(MemberType.TRANSIENT)
                		.withDataType(string)
                		.build())
                .build();

        
        final TransferObjectType outputParameterType = newTransferObjectTypeBuilder()
                .withName(OUTPUT_PARAMETER_TYPE_NAME)
                .withAttributes(newDataMemberBuilder()
                		.withName("attribute")
                		.withMemberType(MemberType.TRANSIENT)
                		.withDataType(string)
                		.build())
                .build();

        
        final Operation staticOperationWithMappedInput = newOperationBuilder()
                .withName(NAME_OF_E_STATIC_OPERATION_WITH_MAPPED_INPUT)
                .withBinding("")
                .withOperationType(OperationType.STATIC)
                .withBody(body)
                .withInput(newParameterBuilder()
                        .withName(INPUT_PARAMETER_NAME)
                        .withTarget(mappedInputParameterType)
                        .withLower(INPUT_PARAMETER_CARDINALITY_LOWER)
                        .withUpper(INPUT_PARAMETER_CARDINALITY_UPPER)
                        .build())
                .withOutput(newParameterBuilder()
                        .withName(OUTPUT_PARAMETER_NAME)
                        .withTarget(outputParameterType)
                        .withLower(OUTPUT_PARAMETER_CARDINALITY_LOWER)
                        .withUpper(OUTPUT_PARAMETER_CARDINALITY_UPPER)
                        .build()).build();

        final Operation staticOperationWithUnmappedInput = newOperationBuilder()
                .withName(NAME_OF_E_STATIC_OPERATION_WITH_UNMAPPED_INPUT)
                .withBinding("")
                .withBody(body)
                .withInput(newParameterBuilder()
                        .withName(INPUT_PARAMETER_NAME)
                        .withTarget(unmappedInputParameterType)
                        .withLower(INPUT_PARAMETER_CARDINALITY_LOWER)
                        .withUpper(INPUT_PARAMETER_CARDINALITY_UPPER)
                        .build())
                .withOutput(newParameterBuilder()
                        .withName(OUTPUT_PARAMETER_NAME)
                        .withTarget(outputParameterType)
                        .withLower(OUTPUT_PARAMETER_CARDINALITY_LOWER)
                        .withUpper(OUTPUT_PARAMETER_CARDINALITY_UPPER)
                        .build()).build();

        final EntityType entityTypeE = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_E_NAME)
                .withRelations(newOneWayRelationMemberBuilder()
                        .withName(SINGLE_CONTAINMENT_RELATION_NAME)
                        .withMemberType(MemberType.STORED)
                        .withTarget(entityTypeF)
                        .withRelationKind(RelationKind.COMPOSITION)
                        .withCreateable(true).withUpdateable(true).withDeleteable(true)
                        .withExportable(true)
                        .withLower(0).withUpper(1)
                        .withRangeExpression(MODEL_NAME + EsmUtils.NAMESPACE_SEPARATOR + ENTITY_TYPE_F_NAME)
                        .build())
                .withRelations(newOneWayRelationMemberBuilder()
                        .withName(SINGLE_REFERENCE_RELATION_NAME)
                        .withMemberType(MemberType.STORED)
                        .withTarget(entityTypeF)
                        .withRelationKind(RelationKind.ASSOCIATION)
                        .withLower(0).withUpper(1)
                        .withExportable(true)
                        .withRangeExpression(MODEL_NAME + EsmUtils.NAMESPACE_SEPARATOR + ENTITY_TYPE_F_NAME)
                        .build())
                .withRelations(newOneWayRelationMemberBuilder()
                        .withName(MULTIPLE_CONTAINMENT_RELATION_NAME)
                        .withMemberType(MemberType.STORED)
                        .withTarget(entityTypeF)
                        .withRelationKind(RelationKind.COMPOSITION)
                        .withCreateable(true).withUpdateable(true).withDeleteable(true)
                        .withExportable(true)
                        .withLower(0).withUpper(-1)
                        .withRangeExpression(MODEL_NAME + EsmUtils.NAMESPACE_SEPARATOR + ENTITY_TYPE_F_NAME)
                        .build())
                .withRelations(newOneWayRelationMemberBuilder()
                        .withName(MULTIPLE_REFERENCE_RELATION_NAME)
                        .withMemberType(MemberType.STORED)
                        .withTarget(entityTypeF)
                        .withRelationKind(RelationKind.ASSOCIATION)
                        .withLower(0).withUpper(-1)
                        .withExportable(true)
                        .withRangeExpression(MODEL_NAME + EsmUtils.NAMESPACE_SEPARATOR + ENTITY_TYPE_F_NAME)
                        .build())
                .withOperations(staticOperationWithMappedInput, staticOperationWithUnmappedInput)
                .build();
        entityTypeE.setMapping(newMappingBuilder().withTarget(entityTypeE).build());

        final EntityType entityTypeD = newEntityTypeBuilder()
                .withName(ENTITY_TYPE_D_NAME)
                .withRelations(newOneWayRelationMemberBuilder()
                        .withName(RELATION_NAME_FROM_D_TO_E)
                        .withTarget(entityTypeE)
                        .withLower(LOWER)
                        .withUpper(UPPER)
                        .withRelationKind(RelationKind.AGGREGATION)
                        .withCreateable(true).withUpdateable(true).withDeleteable(true)
                        .withExportable(true)
                        .withRangeExpression(MODEL_NAME + EsmUtils.NAMESPACE_SEPARATOR + ENTITY_TYPE_E_NAME)
                        .build())
                .build();
        entityTypeD.setMapping(newMappingBuilder().withTarget(entityTypeD).build());

        NumericType numeric = newNumericTypeBuilder().withName("numeric").withPrecision(2).withScale(1).build();
        DataMember id = newDataMemberBuilder().withName("id").withDataType(numeric).withMemberType(MemberType.STORED).withRequired(true).withIdentifier(true).build();
        id.setBinding(id);
        entityTypeD.getAttributes().add(id);

        hu.blackbelt.judo.meta.esm.accesspoint.ActorType actor = newActorTypeBuilder().withName("actor")
                .withClaims(newClaimBuilder().withAttribute(id).withClaimType(ClaimType.USERNAME).build())
                .withAnonymous(false)
                .withRealm("sandbox")
                .withPrincipal(entityTypeD)
                .withManaged(false)
                .withAccesses(newAccessBuilder()
                        .withName(RELATION_NAME_FROM_ACTOR_TO_DLIST)
                        .withTarget(entityTypeD)
                        .withLower(0).withUpper(-1)
                        .withCreateable(true)
                        .withUpdateable(true)
                        .withDeleteable(true)
                        .withExportable(true)
                        .withTargetDefinedCRUD(false)
                        .build())
                .build();
        useTransferObjectType(entityTypeD).withActorType(actor).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(Arrays.asList(string, entityTypeD, entityTypeE, entityTypeF, numeric, actor, inputMapping, outputParameterType, mappedInputParameterType, unmappedInputParameterType))
                .build();

        model.eAllContents().forEachRemaining(t -> {
        	if (t instanceof TransferObjectType) {
        		TransferObjectType tr = (TransferObjectType) t;
        		if (tr.getAllAttributes().size() > 0) {
            		((TransferObjectType) t).setView(TransferObjectViewBuilder.create().withName("view").build()); 
            		((TransferObjectType) t).setForm(TransferObjectFormBuilder.create().withName("form").build()); 
            		((TransferObjectType) t).setTable(TransferObjectTableBuilder.create().withName("table")
            				.withColumns(DataColumnBuilder.create().withName("Col").withDataFeature(tr.getAllAttributes().get(0)).build()).build());         			
        		}
        	}
        });
        esmModel.addContent(model);
        
        transform();

        final Optional<hu.blackbelt.judo.meta.psm.accesspoint.MappedActorType> actorType = allPsm(hu.blackbelt.judo.meta.psm.accesspoint.MappedActorType.class)
                .findAny();
        assertTrue(actorType.isPresent());

        
        final Optional<hu.blackbelt.judo.meta.psm.service.TransferObjectType> ap = allPsm(hu.blackbelt.judo.meta.psm.service.TransferObjectType.class)
                .filter(t -> t.isAccessPoint())
                .findAny();
        assertTrue(ap.isPresent());

        final Optional<hu.blackbelt.judo.meta.psm.data.EntityType> d = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(t -> ENTITY_TYPE_D_NAME.equals(t.getName()))
                .findAny();
        assertTrue(d.isPresent());

        final Optional<hu.blackbelt.judo.meta.psm.data.EntityType> e = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(t -> ENTITY_TYPE_E_NAME.equals(t.getName()))
                .findAny();
        assertTrue(e.isPresent());

        final Optional<hu.blackbelt.judo.meta.psm.data.EntityType> f = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(t -> ENTITY_TYPE_F_NAME.equals(t.getName()))
                .findAny();
        assertTrue(f.isPresent());

        final Optional<hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType> defaultD = allPsm(MappedTransferObjectType.class)
                .filter(t -> ENTITY_TYPE_D_NAME.equals(t.getName()) && !t.isOptional())
                .findAny();
        assertTrue(defaultD.isPresent());

        final Optional<hu.blackbelt.judo.meta.psm.service.UnmappedTransferObjectType> unmappedParameterInput = allPsm(UnmappedTransferObjectType.class)
                .filter(t -> UNMAPPED_TRANSFER_OBJECT_TYPE_NAME.equals(t.getName()) && !t.isOptional())
                .findAny();
        assertTrue(unmappedParameterInput.isPresent());

        
        log.debug("List of generated operations (D):{}", defaultD.get().getOperations().stream().map(o -> "\n - " + o.getName() + ": " + (o.getBehaviour() != null ? o.getBehaviour().getBehaviourType() : "-")).sorted().collect(Collectors.joining()));


        final Optional<hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType> optionalD = allPsm(MappedTransferObjectType.class)
                .filter(t -> ENTITY_TYPE_D_NAME.equals(t.getName()) && t.isOptional())
                .findAny();
        assertTrue(defaultD.isPresent());

        final Optional<hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType> defaultE = allPsm(MappedTransferObjectType.class)
                .filter(t -> ENTITY_TYPE_E_NAME.equals(t.getName()) && !t.isOptional())
                .findAny();
        assertTrue(defaultE.isPresent());

        final Optional<hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType> defaultF = allPsm(MappedTransferObjectType.class)
                .filter(t -> ENTITY_TYPE_F_NAME.equals(t.getName()) && !t.isOptional())
                .findAny();
        assertTrue(defaultF.isPresent());

        final Optional<UnmappedTransferObjectType> getRangeInputType = allPsm(UnmappedTransferObjectType.class)
                .filter(t -> t.getName().equals("_GetRangeInputDE"))
                .findAny();
        assertTrue(getRangeInputType.isPresent());

        final Optional<TransferObjectRelation> getRangeInputOwner = getRangeInputType.get().getRelations().stream()
                .filter(r -> r.getTarget().equals(optionalD.get())).findAny();
        assertTrue(getRangeInputOwner.isPresent());

        final Optional<TransferObjectRelation> dToE = defaultD.get().getRelations().stream().filter(r -> RELATION_NAME_FROM_D_TO_E.equals(r.getName())).findAny();
        assertTrue(dToE.isPresent());

        final Optional<TransferObjectRelation> actorToDList = actorType.get().getRelations().stream().filter(r -> RELATION_NAME_FROM_ACTOR_TO_DLIST.equals(r.getName())).findAny();
        assertTrue(dToE.isPresent());

        
        final Optional<TransferObjectRelation> defaultSingleContainment = defaultE.get().getRelations().stream().filter(r -> SINGLE_CONTAINMENT_RELATION_NAME.equals(r.getName())).findAny();
        final Optional<TransferObjectRelation> defaultMultipleContainment = defaultE.get().getRelations().stream().filter(r -> MULTIPLE_CONTAINMENT_RELATION_NAME.equals(r.getName())).findAny();
        final Optional<TransferObjectRelation> defaultSingleReference = defaultE.get().getRelations().stream().filter(r -> SINGLE_REFERENCE_RELATION_NAME.equals(r.getName())).findAny();
        final Optional<TransferObjectRelation> defaultMultipleReference = defaultE.get().getRelations().stream().filter(r -> MULTIPLE_REFERENCE_RELATION_NAME.equals(r.getName())).findAny();

        assertTrue(defaultSingleContainment.isPresent());
        assertTrue(defaultMultipleContainment.isPresent());
        assertTrue(defaultSingleReference.isPresent());
        assertTrue(defaultMultipleReference.isPresent());

        assertTrue(defaultD.get().getOperations().stream().anyMatch(o -> NAME_OF_LIST_E_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), d.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.LIST && EcoreUtil.equals(o.getBehaviour().getOwner(), dToE.get()) &&
                o.getInput() != null && o.getOutput() != null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 0 && o.getInput().getCardinality().getUpper() == 1 &&
                o.getInput().getType() != null && (o.getInput().getType() instanceof UnmappedTransferObjectType) &&
                o.getOutput().getCardinality().getLower() == LOWER && o.getOutput().getCardinality().getUpper() == UPPER &&
                EcoreUtil.equals(o.getOutput().getType(), defaultE.get()) &&
                NAME_OF_LIST_E_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() != null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getOutput().getCardinality().getLower() == LOWER && o.getOutput().getCardinality().getUpper() == UPPER &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getOutput().getType(), defaultE.get())
        ));

        final Optional<TransferOperation> create2 = defaultD.get().getOperations().stream().filter(o -> NAME_OF_CREATE_INSTANCE_E_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), d.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.CREATE_INSTANCE && EcoreUtil.equals(o.getBehaviour().getOwner(), dToE.get()) &&
                o.getInput() != null && o.getOutput() != null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getInput().getType(), defaultE.get()) &&
                o.getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getOutput().getType(), defaultE.get()) &&
                NAME_OF_CREATE_INSTANCE_E_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() != null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultE.get()) &&
                ((BoundTransferOperation) o).getBinding().getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getOutput().getType(), defaultE.get())
        ).findAny();

        assertTrue(create2.isPresent());

        assertTrue(defaultD.get().getOperations().stream().anyMatch(o -> NAME_OF_VALIDATE_CREATE_E_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), d.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.VALIDATE_CREATE && EcoreUtil.equals(o.getBehaviour().getOwner(), dToE.get()) &&
                o.getInput() != null && o.getOutput() != null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getInput().getType(), defaultE.get()) &&
                o.getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getOutput().getType(), defaultE.get()) &&
                NAME_OF_VALIDATE_CREATE_E_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() != null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultE.get()) &&
                ((BoundTransferOperation) o).getBinding().getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getOutput().getType(), defaultE.get())
        ));

        assertTrue(defaultD.get().getOperations().stream().anyMatch(o -> NAME_OF_VALIDATE_CREATE_E_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), d.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.VALIDATE_CREATE && EcoreUtil.equals(o.getBehaviour().getOwner(), dToE.get()) &&
                o.getInput() != null && o.getOutput() != null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getInput().getType(), defaultE.get()) &&
                o.getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getOutput().getType(), defaultE.get()) &&
                NAME_OF_VALIDATE_CREATE_E_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() != null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultE.get()) &&
                ((BoundTransferOperation) o).getBinding().getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getOutput().getType(), defaultE.get())
        ));

        assertTrue(defaultD.get().getOperations().stream().anyMatch(o -> NAME_OF_REFRESH_D_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), d.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.REFRESH && EcoreUtil.equals(o.getBehaviour().getOwner(), defaultD.get()) &&
                o.getInput() != null && o.getOutput() != null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 0 && o.getInput().getCardinality().getUpper() == 1 &&
                o.getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getOutput().getType(), defaultD.get()) &&
                NAME_OF_REFRESH_D_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() != null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 0 && o.getInput().getCardinality().getUpper() == 1 &&
                ((BoundTransferOperation) o).getBinding().getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getOutput().getType(), defaultD.get())
        ));

        assertTrue(defaultD.get().getOperations().stream().anyMatch(o -> NAME_OF_UPDATE_INSTANCE_D_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), d.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.UPDATE_INSTANCE && EcoreUtil.equals(o.getBehaviour().getOwner(), defaultD.get()) &&
                o.getInput() != null && o.getOutput() != null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getInput().getType(), defaultD.get()) &&
                o.getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getOutput().getType(), defaultD.get()) &&
                NAME_OF_UPDATE_INSTANCE_D_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() != null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultD.get()) &&
                ((BoundTransferOperation) o).getBinding().getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getOutput().getType(), defaultD.get())
        ));

        assertTrue(defaultD.get().getOperations().stream().anyMatch(o -> NAME_OF_VALIDATE_UPDATE_D_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), d.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.VALIDATE_UPDATE && EcoreUtil.equals(o.getBehaviour().getOwner(), defaultD.get()) &&
                o.getInput() != null && o.getOutput() != null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getInput().getType(), defaultD.get()) &&
                o.getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getOutput().getType(), defaultD.get()) &&
                NAME_OF_VALIDATE_UPDATE_D_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() != null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultD.get()) &&
                ((BoundTransferOperation) o).getBinding().getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getOutput().getType(), defaultD.get())
        ));

        assertTrue(defaultD.get().getOperations().stream().anyMatch(o -> NAME_OF_SET_REFERENCE_E_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), d.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.SET_REFERENCE && EcoreUtil.equals(o.getBehaviour().getOwner(), dToE.get()) &&
                o.getInput() != null && o.getOutput() == null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == LOWER && o.getInput().getCardinality().getUpper() == UPPER &&
                EcoreUtil.equals(o.getInput().getType(), defaultE.get()) &&
                NAME_OF_SET_REFERENCE_E_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() == null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == LOWER && o.getInput().getCardinality().getUpper() == UPPER &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultE.get())
        ));

        assertFalse(defaultD.get().getOperations().stream().anyMatch(o -> NAME_OF_UNSET_REFERENCE_E_OPERATION.equals(o.getName())));

        assertTrue(defaultD.get().getOperations().stream().anyMatch(o -> NAME_OF_ADD_REFERENCE_E_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), d.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.ADD_REFERENCE && EcoreUtil.equals(o.getBehaviour().getOwner(), dToE.get()) &&
                o.getInput() != null && o.getOutput() == null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == UPPER &&
                EcoreUtil.equals(o.getInput().getType(), defaultE.get()) &&
                NAME_OF_ADD_REFERENCE_E_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() == null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == UPPER &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultE.get())
        ));

        assertTrue(defaultD.get().getOperations().stream().anyMatch(o -> NAME_OF_REMOVE_REFERENCE_E_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), d.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.REMOVE_REFERENCE && EcoreUtil.equals(o.getBehaviour().getOwner(), dToE.get()) &&
                o.getInput() != null && o.getOutput() == null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == -1 &&
                EcoreUtil.equals(o.getInput().getType(), defaultE.get()) &&
                NAME_OF_REMOVE_REFERENCE_E_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() == null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == -1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultE.get())
        ));

        assertTrue(defaultD.get().getOperations().stream().anyMatch(o -> NAME_OF_GET_RANGE_E_OPERATION.equals(o.getName()) && (o instanceof UnboundOperation) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.GET_RANGE && EcoreUtil.equals(o.getBehaviour().getOwner(), dToE.get()) &&
                o.getInput() != null && o.getOutput() != null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 0 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getInput().getType(), getRangeInputType.get()) &&
                o.getOutput().getCardinality().getLower() == 0 && o.getOutput().getCardinality().getUpper() == -1 &&
                EcoreUtil.equals(o.getOutput().getType(), defaultE.get())
        ));

        assertTrue(defaultD.get().getOperations().stream().anyMatch(o -> NAME_OF_GET_TEMPLATE_D_OPERATION.equals(o.getName()) && (o instanceof UnboundOperation) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.GET_TEMPLATE &&
                EcoreUtil.equals(o.getBehaviour().getOwner(), defaultD.get()) &&
                o.getInput() == null && o.getOutput() != null && o.getFaults().isEmpty() &&
                o.getOutput().getCardinality().getLower() == 0 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getOutput().getType(), optionalD.get())
        ));

        assertEquals(11L, defaultD.get().getOperations().stream().filter(o -> o instanceof BoundTransferOperation).count());
        assertEquals(2L, defaultD.get().getOperations().stream().filter(o -> o instanceof UnboundOperation).count());

        assertTrue(defaultD.get().getOperations().stream().anyMatch(o -> NAME_OF_DELETE_INSTANCE_D_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), d.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.DELETE_INSTANCE && EcoreUtil.equals(o.getBehaviour().getOwner(), defaultD.get()) &&
                o.getInput() == null && o.getOutput() == null && o.getFaults().isEmpty() &&
                NAME_OF_DELETE_INSTANCE_D_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() == null && ((BoundTransferOperation) o).getBinding().getOutput() == null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty()
        ));

        assertTrue(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_REFRESH_E_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), e.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.REFRESH && EcoreUtil.equals(o.getBehaviour().getOwner(), defaultE.get()) &&
                o.getInput() != null && o.getOutput() != null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 0 && o.getInput().getCardinality().getUpper() == 1 &&
                o.getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getOutput().getType(), defaultE.get()) &&
                NAME_OF_REFRESH_E_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() != null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 0 && o.getInput().getCardinality().getUpper() == 1 &&
                ((BoundTransferOperation) o).getBinding().getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getOutput().getType(), defaultE.get())
        ));

        assertTrue(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_UPDATE_INSTANCE_E_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), e.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.UPDATE_INSTANCE && EcoreUtil.equals(o.getBehaviour().getOwner(), defaultE.get()) &&
                o.getInput() != null && o.getOutput() != null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getInput().getType(), defaultE.get()) &&
                o.getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getOutput().getType(), defaultE.get()) &&
                NAME_OF_UPDATE_INSTANCE_E_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() != null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultE.get()) &&
                ((BoundTransferOperation) o).getBinding().getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getOutput().getType(), defaultE.get())
        ));

        assertTrue(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_VALIDATE_UPDATE_E_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), e.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.VALIDATE_UPDATE && EcoreUtil.equals(o.getBehaviour().getOwner(), defaultE.get()) &&
                o.getInput() != null && o.getOutput() != null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getInput().getType(), defaultE.get()) &&
                o.getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getOutput().getType(), defaultE.get()) &&
                NAME_OF_VALIDATE_UPDATE_E_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() != null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultE.get()) &&
                ((BoundTransferOperation) o).getBinding().getOutput().getCardinality().getLower() == 1 && o.getOutput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getOutput().getType(), defaultE.get())
        ));

        assertTrue(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_DELETE_INSTANCE_E_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), e.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.DELETE_INSTANCE && EcoreUtil.equals(o.getBehaviour().getOwner(), defaultE.get()) &&
                o.getInput() == null && o.getOutput() == null && o.getFaults().isEmpty() &&
                NAME_OF_DELETE_INSTANCE_E_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() == null && ((BoundTransferOperation) o).getBinding().getOutput() == null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty()
        ));

        assertTrue(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_SET_REFERENCE_SINGLE_REFERENCE_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), e.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.SET_REFERENCE && EcoreUtil.equals(o.getBehaviour().getOwner(), defaultSingleReference.get()) &&
                o.getInput() != null && o.getOutput() == null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(o.getInput().getType(), defaultF.get()) &&
                NAME_OF_SET_REFERENCE_SINGLE_REFERENCE_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() == null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == 1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultF.get())
        ));

        assertTrue(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_UNSET_REFERENCE_SINGLE_REFERENCE_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), e.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.UNSET_REFERENCE && EcoreUtil.equals(o.getBehaviour().getOwner(), defaultSingleReference.get()) &&
                o.getInput() == null && o.getOutput() == null && o.getFaults().isEmpty() &&
                NAME_OF_UNSET_REFERENCE_SINGLE_REFERENCE_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() == null && ((BoundTransferOperation) o).getBinding().getOutput() == null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty()
        ));

        assertFalse(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_ADD_REFERENCE_SINGLE_REFERENCE_OPERATION.equals(o.getName())));
        assertFalse(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_REMOVE_REFERENCE_SINGLE_REFERENCE_OPERATION.equals(o.getName())));

        assertTrue(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_SET_REFERENCE_MULTIPLE_REFERENCE_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), e.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.SET_REFERENCE && EcoreUtil.equals(o.getBehaviour().getOwner(), defaultMultipleReference.get()) &&
                o.getInput() != null && o.getOutput() == null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 0 && o.getInput().getCardinality().getUpper() == -1 &&
                EcoreUtil.equals(o.getInput().getType(), defaultF.get()) &&
                NAME_OF_SET_REFERENCE_MULTIPLE_REFERENCE_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() == null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 0 && o.getInput().getCardinality().getUpper() == -1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultF.get())
        ));

        assertFalse(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_UNSET_REFERENCE_MULTIPLE_REFERENCE_OPERATION.equals(o.getName())));

        assertTrue(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_ADD_REFERENCE_MULTIPLE_REFERENCE_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), e.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.ADD_REFERENCE && EcoreUtil.equals(o.getBehaviour().getOwner(), defaultMultipleReference.get()) &&
                o.getInput() != null && o.getOutput() == null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == -1 &&
                EcoreUtil.equals(o.getInput().getType(), defaultF.get()) &&
                NAME_OF_ADD_REFERENCE_MULTIPLE_REFERENCE_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() == null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == -1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultF.get())
        ));

        assertTrue(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_REMOVE_REFERENCE_MULTIPLE_REFERENCE_OPERATION.equals(o.getName()) && (o instanceof BoundTransferOperation) &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInstanceRepresentation().getEntityType(), e.get()) &&
                o.getBehaviour() != null && o.getBehaviour().getBehaviourType() == TransferOperationBehaviourType.REMOVE_REFERENCE && EcoreUtil.equals(o.getBehaviour().getOwner(), defaultMultipleReference.get()) &&
                o.getInput() != null && o.getOutput() == null && o.getFaults().isEmpty() &&
                o.getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == -1 &&
                EcoreUtil.equals(o.getInput().getType(), defaultF.get()) &&
                NAME_OF_REMOVE_REFERENCE_MULTIPLE_REFERENCE_OPERATION_ET.equals(((BoundTransferOperation) o).getBinding().getName()) &&
                ((BoundTransferOperation) o).getBinding().getInput() != null && ((BoundTransferOperation) o).getBinding().getOutput() == null && ((BoundTransferOperation) o).getBinding().getFaults().isEmpty() &&
                ((BoundTransferOperation) o).getBinding().getInput().getCardinality().getLower() == 1 && o.getInput().getCardinality().getUpper() == -1 &&
                EcoreUtil.equals(((BoundTransferOperation) o).getBinding().getInput().getType(), defaultF.get())
        ));

        assertFalse(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_SET_REFERENCE_SINGLE_CONTAINMENT_OPERATION.equals(o.getName())));
        assertFalse(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_UNSET_REFERENCE_SINGLE_CONTAINMENT_OPERATION.equals(o.getName())));
        assertFalse(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_ADD_REFERENCE_SINGLE_CONTAINMENT_OPERATION.equals(o.getName())));
        assertFalse(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_REMOVE_REFERENCE_SINGLE_CONTAINMENT_OPERATION.equals(o.getName())));

        assertFalse(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_SET_REFERENCE_MULTIPLE_CONTAINMENT_OPERATION.equals(o.getName())));
        assertFalse(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_UNSET_REFERENCE_MULTIPLE_CONTAINMENT_OPERATION.equals(o.getName())));
        assertFalse(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_ADD_REFERENCE_MULTIPLE_CONTAINMENT_OPERATION.equals(o.getName())));
        assertFalse(defaultE.get().getOperations().stream().anyMatch(o -> NAME_OF_REMOVE_REFERENCE_MULTIPLE_CONTAINMENT_OPERATION.equals(o.getName())));
        
        
        
        BoundTransferOperation exportEOperation = defaultD.get().getOperations().stream()
        		.filter(o -> NAME_OF_EXPORT_E_OPERATION.equals(o.getName()))
        		.map(o -> (BoundTransferOperation) o).findFirst().orElseThrow();
        
        assertTrue(EcoreUtil.equals(exportEOperation.getBinding().getInstanceRepresentation().getEntityType(), d.get()));
        assertNotNull(exportEOperation.getBehaviour());
        assertEquals(TransferOperationBehaviourType.EXPORT, exportEOperation.getBehaviour().getBehaviourType());
        assertTrue(EcoreUtil.equals(exportEOperation.getBehaviour().getOwner(), dToE.get()));
        assertNotNull(exportEOperation.getInput());
        assertNotNull(exportEOperation.getOutput());
        assertTrue(exportEOperation.getFaults().isEmpty());
        assertEquals(0, exportEOperation.getInput().getCardinality().getLower());
        assertEquals(1, exportEOperation.getInput().getCardinality().getUpper());
        assertEquals(LOWER, exportEOperation.getOutput().getCardinality().getLower());
        assertEquals(UPPER, exportEOperation.getOutput().getCardinality().getUpper());
        assertTrue(EcoreUtil.equals(exportEOperation.getOutput().getType(), defaultE.get()));
        assertEquals(NAME_OF_EXPORT_E_OPERATION_ET, exportEOperation.getBinding().getName());
        assertNotNull(exportEOperation.getBinding().getInput());
        assertNotNull(exportEOperation.getBinding().getOutput());
        assertTrue(exportEOperation.getBinding().getFaults().isEmpty());
        assertEquals(LOWER, exportEOperation.getBinding().getOutput().getCardinality().getLower());
        assertEquals(UPPER, exportEOperation.getBinding().getOutput().getCardinality().getUpper());
        assertTrue(EcoreUtil.equals(((BoundTransferOperation) exportEOperation).getBinding().getOutput().getType(), defaultE.get()));

        UnboundOperation exportDListOperation = actorType.get().getOperations().stream()
        		.filter(o -> NAME_OF_EXPORT_DLIST_OPERATION.equals(o.getName()))
        		.map(o -> (UnboundOperation) o)
        		.findFirst().orElseThrow();
        
        assertNotNull(exportDListOperation.getBehaviour());
        assertEquals(TransferOperationBehaviourType.EXPORT, exportDListOperation.getBehaviour().getBehaviourType());
        assertTrue(EcoreUtil.equals(exportDListOperation.getBehaviour().getOwner(), actorToDList.get()));
        assertNotNull(exportDListOperation.getInput());
        assertNotNull(exportDListOperation.getOutput());
        assertTrue(exportDListOperation.getFaults().isEmpty());
        assertEquals(0, exportDListOperation.getInput().getCardinality().getLower());
        assertEquals(1, exportDListOperation.getInput().getCardinality().getUpper());
        assertEquals(0, exportDListOperation.getOutput().getCardinality().getLower());
        assertEquals(-1, exportDListOperation.getOutput().getCardinality().getUpper());
        assertTrue(EcoreUtil.equals(exportDListOperation.getOutput().getType(), defaultD.get()));

        
        BoundTransferOperation exporSingleContainment = defaultE.get().getOperations().stream()
        		.filter(o -> NAME_OF_EXPORT_SINGLE_CONTAINMENT_OPERATION.equals(o.getName()))
        		.map(o -> (BoundTransferOperation) o).findFirst().orElseThrow();
        
        assertTrue(EcoreUtil.equals(exporSingleContainment.getBinding().getInstanceRepresentation().getEntityType(), e.get()));
        assertNotNull(exporSingleContainment.getBehaviour());
        assertEquals(TransferOperationBehaviourType.EXPORT, exporSingleContainment.getBehaviour().getBehaviourType());
        assertTrue(EcoreUtil.equals(exporSingleContainment.getBehaviour().getOwner(), defaultSingleContainment.get()));
        assertNotNull(exporSingleContainment.getInput());
        assertNotNull(exporSingleContainment.getOutput());
        assertTrue(exporSingleContainment.getFaults().isEmpty());
        assertEquals(0, exporSingleContainment.getInput().getCardinality().getLower());
        assertEquals(1, exporSingleContainment.getInput().getCardinality().getUpper());
        assertEquals(0, exporSingleContainment.getOutput().getCardinality().getLower());
        assertEquals(1, exporSingleContainment.getOutput().getCardinality().getUpper());
        assertTrue(EcoreUtil.equals(exporSingleContainment.getOutput().getType(), defaultF.get()));
        assertEquals(NAME_OF_EXPORT_SINGLE_CONTAINMENT_OPERATION_ET, exporSingleContainment.getBinding().getName());
        assertNotNull(exporSingleContainment.getBinding().getInput());
        assertNotNull(exporSingleContainment.getBinding().getOutput());
        assertTrue(exporSingleContainment.getBinding().getFaults().isEmpty());
        assertEquals(0, exporSingleContainment.getBinding().getOutput().getCardinality().getLower());
        assertEquals(1, exporSingleContainment.getBinding().getOutput().getCardinality().getUpper());
        assertTrue(EcoreUtil.equals(((BoundTransferOperation) exporSingleContainment).getBinding().getOutput().getType(), defaultF.get()));
        
        BoundTransferOperation exporMultipleContainment = defaultE.get().getOperations().stream()
        		.filter(o -> NAME_OF_EXPORT_MULTIPLE_CONTAINMENT_OPERATION.equals(o.getName()))
        		.map(o -> (BoundTransferOperation) o).findFirst().orElseThrow();
        
        assertTrue(EcoreUtil.equals(exporMultipleContainment.getBinding().getInstanceRepresentation().getEntityType(), e.get()));
        assertNotNull(exporMultipleContainment.getBehaviour());
        assertEquals(TransferOperationBehaviourType.EXPORT, exporMultipleContainment.getBehaviour().getBehaviourType());
        assertTrue(EcoreUtil.equals(exporMultipleContainment.getBehaviour().getOwner(), defaultMultipleContainment.get()));
        assertNotNull(exporMultipleContainment.getInput());
        assertNotNull(exporMultipleContainment.getOutput());
        assertTrue(exporMultipleContainment.getFaults().isEmpty());
        assertEquals(0, exporMultipleContainment.getInput().getCardinality().getLower());
        assertEquals(1, exporMultipleContainment.getInput().getCardinality().getUpper());
        assertEquals(0, exporMultipleContainment.getOutput().getCardinality().getLower());
        assertEquals(-1, exporMultipleContainment.getOutput().getCardinality().getUpper());
        assertTrue(EcoreUtil.equals(exporMultipleContainment.getOutput().getType(), defaultF.get()));
        assertEquals(NAME_OF_EXPORT_MULTIPLE_CONTAINMENT_OPERATION_ET, exporMultipleContainment.getBinding().getName());
        assertNotNull(exporMultipleContainment.getBinding().getInput());
        assertNotNull(exporMultipleContainment.getBinding().getOutput());
        assertTrue(exporMultipleContainment.getBinding().getFaults().isEmpty());
        assertEquals(0, exporMultipleContainment.getBinding().getOutput().getCardinality().getLower());
        assertEquals(-1, exporMultipleContainment.getBinding().getOutput().getCardinality().getUpper());
        assertTrue(EcoreUtil.equals(((BoundTransferOperation) exporMultipleContainment).getBinding().getOutput().getType(), defaultF.get()));
        
        BoundTransferOperation exporSingleReference = defaultE.get().getOperations().stream()
        		.filter(o -> NAME_OF_EXPORT_SINGLE_REFERENCE_OPERATION.equals(o.getName()))
        		.map(o -> (BoundTransferOperation) o).findFirst().orElseThrow();
        
        assertTrue(EcoreUtil.equals(exporSingleReference.getBinding().getInstanceRepresentation().getEntityType(), e.get()));
        assertNotNull(exporSingleReference.getBehaviour());
        assertEquals(TransferOperationBehaviourType.EXPORT, exporSingleReference.getBehaviour().getBehaviourType());
        assertTrue(EcoreUtil.equals(exporSingleReference.getBehaviour().getOwner(), defaultSingleReference.get()));
        assertNotNull(exporSingleReference.getInput());
        assertNotNull(exporSingleReference.getOutput());
        assertTrue(exporSingleReference.getFaults().isEmpty());
        assertEquals(0, exporSingleReference.getInput().getCardinality().getLower());
        assertEquals(1, exporSingleReference.getInput().getCardinality().getUpper());
        assertEquals(0, exporSingleReference.getOutput().getCardinality().getLower());
        assertEquals(1, exporSingleReference.getOutput().getCardinality().getUpper());
        assertTrue(EcoreUtil.equals(exporSingleReference.getOutput().getType(), defaultF.get()));
        assertEquals(NAME_OF_EXPORT_SINGLE_REFERENCE_OPERATION_ET, exporSingleReference.getBinding().getName());
        assertNotNull(exporSingleReference.getBinding().getInput());
        assertNotNull(exporSingleReference.getBinding().getOutput());
        assertTrue(exporSingleReference.getBinding().getFaults().isEmpty());
        assertEquals(0, exporSingleReference.getBinding().getOutput().getCardinality().getLower());
        assertEquals(1, exporSingleReference.getBinding().getOutput().getCardinality().getUpper());
        assertTrue(EcoreUtil.equals(((BoundTransferOperation) exporSingleReference).getBinding().getOutput().getType(), defaultF.get()));
        
        BoundTransferOperation exporMultipleReference = defaultE.get().getOperations().stream()
        		.filter(o -> NAME_OF_EXPORT_MULTIPLE_REFERENCE_OPERATION.equals(o.getName()))
        		.map(o -> (BoundTransferOperation) o).findFirst().orElseThrow();
        
        assertTrue(EcoreUtil.equals(exporMultipleReference.getBinding().getInstanceRepresentation().getEntityType(), e.get()));
        assertNotNull(exporMultipleReference.getBehaviour());
        assertEquals(TransferOperationBehaviourType.EXPORT, exporMultipleReference.getBehaviour().getBehaviourType());
        assertTrue(EcoreUtil.equals(exporMultipleReference.getBehaviour().getOwner(), defaultMultipleReference.get()));
        assertNotNull(exporMultipleReference.getInput());
        assertNotNull(exporMultipleReference.getOutput());
        assertTrue(exporMultipleReference.getFaults().isEmpty());
        assertEquals(0, exporMultipleReference.getInput().getCardinality().getLower());
        assertEquals(1, exporMultipleReference.getInput().getCardinality().getUpper());
        assertEquals(0, exporMultipleReference.getOutput().getCardinality().getLower());
        assertEquals(-1, exporMultipleReference.getOutput().getCardinality().getUpper());
        assertTrue(EcoreUtil.equals(exporMultipleReference.getOutput().getType(), defaultF.get()));
        assertEquals(NAME_OF_EXPORT_MULTIPLE_REFERENCE_OPERATION_ET, exporMultipleReference.getBinding().getName());
        assertNotNull(exporMultipleReference.getBinding().getInput());
        assertNotNull(exporMultipleReference.getBinding().getOutput());
        assertTrue(exporMultipleReference.getBinding().getFaults().isEmpty());
        assertEquals(0, exporMultipleReference.getBinding().getOutput().getCardinality().getLower());
        assertEquals(-1, exporMultipleReference.getBinding().getOutput().getCardinality().getUpper());
        assertTrue(EcoreUtil.equals(((BoundTransferOperation) exporMultipleReference).getBinding().getOutput().getType(), defaultF.get()));


        BoundTransferOperation eStaticOperationWithUnmappedInputParameter = defaultE.get().getOperations().stream()
        		.filter(o -> (NAME_OF_E_STATIC_OPERATION_WITH_UNMAPPED_INPUT).equals(o.getName()))
        		.map(o -> (BoundTransferOperation) o)
        		.findFirst().orElseThrow();

        UnboundOperation validateEStaticOperationWithUnmappedInputParameter = defaultE.get().getOperations().stream()
        		.filter(o -> NAME_OF_VALIDATE_E_STATIC_OPERATION_INPUT.equals(o.getName()))
        		.map(o -> (UnboundOperation) o)
        		.findFirst().orElseThrow();

        assertNotNull(validateEStaticOperationWithUnmappedInputParameter.getBehaviour());
        assertEquals(TransferOperationBehaviourType.VALIDATE_OPERATION_INPUT, validateEStaticOperationWithUnmappedInputParameter.getBehaviour().getBehaviourType());
        assertTrue(EcoreUtil.equals(validateEStaticOperationWithUnmappedInputParameter.getBehaviour().getOwner(), eStaticOperationWithUnmappedInputParameter));
        assertNotNull(validateEStaticOperationWithUnmappedInputParameter.getInput());
        assertNotNull(validateEStaticOperationWithUnmappedInputParameter.getOutput());
        assertTrue(validateEStaticOperationWithUnmappedInputParameter.getFaults().isEmpty());
        assertEquals(1, validateEStaticOperationWithUnmappedInputParameter.getInput().getCardinality().getLower());
        assertEquals(1, validateEStaticOperationWithUnmappedInputParameter.getInput().getCardinality().getUpper());
        assertEquals(1, validateEStaticOperationWithUnmappedInputParameter.getOutput().getCardinality().getLower());
        assertEquals(1, validateEStaticOperationWithUnmappedInputParameter.getOutput().getCardinality().getUpper());
        assertTrue(EcoreUtil.equals(validateEStaticOperationWithUnmappedInputParameter.getInput().getType(), unmappedParameterInput.get()));
        assertTrue(EcoreUtil.equals(validateEStaticOperationWithUnmappedInputParameter.getOutput().getType(), unmappedParameterInput.get()));

    }

    @Test
    void testInitializerFlag() throws Exception {
        testName = "TestInitializerFlag";

        // FIXME - replace test case (using ESM initializer flag instead of type and operation names)
        final TransferObjectType initializer1 = newTransferObjectTypeBuilder()
                .withName("Initializer1")
                .withOperations(newOperationBuilder()
                        .withName("run")
                        .withOperationType(OperationType.STATIC)
                        .withBody("// TODO")
                        .withBinding("")
                        .withInitializer(true)
                        .build())
                .build();

        final TransferObjectType initializer2 = newTransferObjectTypeBuilder()
                .withName("Initializer2")
                .withOperations(newOperationBuilder()
                        .withName("run")
                        .withOperationType(OperationType.STATIC)
                        .withBody("// TODO")
                        .withBinding("")
                        .withInitializer(true)
                        .build())
                .build();

        final TransferObjectType nonInitializer1 = newTransferObjectTypeBuilder()
                .withName("NonInitializer1")
                .withOperations(newOperationBuilder()
                        .withName("run")
                        .withOperationType(OperationType.STATIC)
                        .withBody("// TODO")
                        .withBinding("")
                        .build())
                .build();

        final TransferObjectType nonInitializer2 = newTransferObjectTypeBuilder()
                .withName("NonInitializer2")
                .withOperations(newOperationBuilder()
                        .withName("run")
                        .withOperationType(OperationType.STATIC)
                        .withBody("// TODO")
                        .withBinding("")
                        .build())
                .build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(Arrays.asList(initializer1, initializer2, nonInitializer1, nonInitializer2))
                .build();

        esmModel.addContent(model);

        transform();

        final List<UnboundOperation> initializers = allPsm(UnboundOperation.class).filter(o -> o.isInitializer()).collect(Collectors.toList());

        assertEquals(2, initializers.size());
    }

    @Test
    void testInitializerFlagInheritance() throws Exception {
        testName = "TestInitializerFlagInheritance";

        final TransferObjectType parent = newTransferObjectTypeBuilder()
                .withName("parent")
                .withOperations(newOperationBuilder()
                        .withName("init")
                        .withOperationType(OperationType.STATIC)
                        .withBody("// TODO")
                        .withBinding("")
                        .withInitializer(true)
                        .build())
                .build();

        final TransferObjectType child = newTransferObjectTypeBuilder()
                .withName("child")
                .withGeneralizations(newGeneralizationBuilder().withTarget(parent).build())
                .build();
        final TransferObjectType grandChild = newTransferObjectTypeBuilder()
                .withName("grandChild")
                .withGeneralizations(newGeneralizationBuilder().withTarget(child).build())
                .build();

        final EntityType entityParent = newEntityTypeBuilder()
                .withName("entityParent")
                .withOperations(newOperationBuilder()
                        .withName("init")
                        .withOperationType(OperationType.STATIC)
                        .withBody("// TODO")
                        .withBinding("")
                        .withInitializer(true)
                        .build())
                .build();
        entityParent.setMappedEntity(entityParent);

        final EntityType entityChild = newEntityTypeBuilder()
                .withName("entityChild")
                .withGeneralizations(newGeneralizationBuilder().withTarget(entityParent).build())
                .build();
        entityChild.setMappedEntity(entityChild);
        final EntityType entityGrandChild = newEntityTypeBuilder()
                .withName("entityGrandChild")
                .withGeneralizations(newGeneralizationBuilder().withTarget(entityChild).build())
                .build();
        entityGrandChild.setMappedEntity(entityGrandChild);

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(Arrays.asList(parent, child, grandChild, entityParent, entityChild, entityGrandChild))
                .build();

        esmModel.addContent(model);

        transform();

        Optional<MappedTransferObjectType> psmParent1 = allPsm(MappedTransferObjectType.class).filter(o -> o.getName().equals(entityParent.getName())).findAny();
        assertTrue(psmParent1.isPresent());
        Optional<TransferOperation> bound1 = psmParent1.get().getOperations().stream().filter(o -> o.getName().equals("init")).findAny();
        assertTrue(bound1.isPresent());
        assertTrue(bound1.get() instanceof UnboundOperation);
        assertTrue(((UnboundOperation) bound1.get()).isInitializer());

        Optional<MappedTransferObjectType> mapped1 = allPsm(MappedTransferObjectType.class).filter(o -> o.getName().equals(entityChild.getName())).findAny();
        assertTrue(mapped1.isPresent());
        Optional<TransferOperation> unbound1 = mapped1.get().getOperations().stream().filter(o -> o.getName().equals("init")).findAny();
        assertTrue(unbound1.isPresent());
        assertTrue(unbound1.get() instanceof UnboundOperation);
        assertFalse(((UnboundOperation) unbound1.get()).isInitializer());

        Optional<MappedTransferObjectType> mapped2 = allPsm(MappedTransferObjectType.class).filter(o -> o.getName().equals(entityGrandChild.getName())).findAny();
        assertTrue(mapped2.isPresent());
        Optional<TransferOperation> unbound2 = mapped2.get().getOperations().stream().filter(o -> o.getName().equals("init")).findAny();
        assertTrue(unbound2.isPresent());
        assertTrue(unbound2.get() instanceof UnboundOperation);
        assertFalse(((UnboundOperation) unbound2.get()).isInitializer());

        Optional<UnmappedTransferObjectType> psmParent2 = allPsm(UnmappedTransferObjectType.class).filter(o -> o.getName().equals(parent.getName())).findAny();
        assertTrue(psmParent2.isPresent());
        Optional<TransferOperation> bound2 = psmParent2.get().getOperations().stream().filter(o -> o.getName().equals("init")).findAny();
        assertTrue(bound2.isPresent());
        assertTrue(bound2.get() instanceof UnboundOperation);
        assertTrue(((UnboundOperation) bound2.get()).isInitializer());

        Optional<UnmappedTransferObjectType> unmapped1 = allPsm(UnmappedTransferObjectType.class).filter(o -> o.getName().equals(child.getName())).findAny();
        assertTrue(unmapped1.isPresent());
        Optional<TransferOperation> unbound3 = unmapped1.get().getOperations().stream().filter(o -> o.getName().equals("init")).findAny();
        assertTrue(unbound3.isPresent());
        assertTrue(unbound3.get() instanceof UnboundOperation);
        assertFalse(((UnboundOperation) unbound3.get()).isInitializer());

        Optional<UnmappedTransferObjectType> unmapped2 = allPsm(UnmappedTransferObjectType.class).filter(o -> o.getName().equals(grandChild.getName())).findAny();
        assertTrue(unmapped2.isPresent());
        Optional<TransferOperation> unbound4 = unmapped2.get().getOperations().stream().filter(o -> o.getName().equals("init")).findAny();
        assertTrue(unbound4.isPresent());
        assertTrue(unbound4.get() instanceof UnboundOperation);
        assertFalse(((UnboundOperation) unbound4.get()).isInitializer());
    }

    static <T> Stream<T> asStream(Iterator<T> sourceIterator, boolean parallel) {
        Iterable<T> iterable = () -> sourceIterator;
        return StreamSupport.stream(iterable.spliterator(), parallel);
    }

    <T> Stream<T> allPsm() {
        return asStream((Iterator<T>) psmModel.getResourceSet().getAllContents(), false);
    }

    private <T> Stream<T> allPsm(final Class<T> clazz) {
        return allPsm().filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }
}
