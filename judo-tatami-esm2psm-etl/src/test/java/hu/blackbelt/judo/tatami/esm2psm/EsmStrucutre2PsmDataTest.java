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

import hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.psm.data.Attribute;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.ecore.EObject;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.util.*;
import java.util.stream.*;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.calculatePsmValidationScriptURI;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.validatePsm;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.SaveArguments.psmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.executeEsm2PsmTransformation;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.Class;

@Slf4j
public class EsmStrucutre2PsmDataTest {

    private final String TEST = "test";
    private final String TARGET_TEST_CLASSES = "target/test-classes";

    EsmModel esmModel;

    String testName;
    Map<EObject, List<EObject>> resolvedTrace;
    PsmModel psmModel;
    Esm2PsmTransformationTrace esm2PsmTransformationTrace;

    static Stream<Arguments> transformationModes() {
        return Stream.of(
                Arguments.of(TransformationMode.ETL),
                Arguments.of(TransformationMode.ZETA)
        );
    }

    @BeforeEach
    void setUp() throws Exception {
        // Loading ESM to isolated ResourceSet, because in Tatami
        // there is no new namespace registration made.
        esmModel = buildEsmModel()
                .build();

        // Create empty PSM model
        psmModel = buildPsmModel()
                .build();
    }

    void tearDown(String testName, TransformationMode mode) throws Exception {
        final String traceFileName = testName + "-" + mode.name().toLowerCase() + "-esm2psm.model";

        // Saving trace map
        esm2PsmTransformationTrace.save(new File(TARGET_TEST_CLASSES, traceFileName));

        // Loading trace map
        Esm2PsmTransformationTrace esm2PsmTransformationTraceLoaded = Esm2PsmTransformationTrace.fromModelsAndTrace(
                TEST, esmModel, psmModel, new File(TARGET_TEST_CLASSES, traceFileName));

        // Resolve serialized URI's as EObject map
        resolvedTrace = esm2PsmTransformationTraceLoaded.getTransformationTrace();

        // Printing trace
        for (EObject e : resolvedTrace.keySet()) {
            for (EObject t : resolvedTrace.get(e)) {
                log.trace(e.toString() + " -> " + t.toString());
            }
        }

        psmModel.savePsmModel(psmSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, testName + "-" + mode.name().toLowerCase() + "-psm.model")));
    }

    private void transform(TransformationMode mode) throws Exception {
        assertTrue(esmModel.isValid());
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validateEsm(bufferedLog, esmModel, calculateEsmValidationScriptURI());
        }

        // Make transformation which returns the trace with the serialized URI's
        esm2PsmTransformationTrace = executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(psmModel)
                .transformationMode(mode)
                .createTrace(true));

        assertTrue(psmModel.isValid());
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validatePsm(bufferedLog, psmModel, calculatePsmValidationScriptURI());
        }
    }

    @ParameterizedTest(name = "testCreateEntityType with {0} mode")
    @MethodSource("transformationModes")
    void testCreateEntityType(TransformationMode mode) throws Exception {
        testName = "CreateEntityType";

        EntityType entityType1 = newEntityTypeBuilder().withName("entityType1").build();
        entityType1.setMapping(newMappingBuilder()
                .withTarget(entityType1)
                .build());

        EntityType entityType2 = newEntityTypeBuilder().withName("entityType2").build();
        entityType2.setMapping(newMappingBuilder()
                .withTarget(entityType2)
                .build());
        Generalization generalisation2 = newGeneralizationBuilder().withTarget(entityType2).build();
        EntityType entityType3 = newEntityTypeBuilder().withName("entityType3").withGeneralizations(generalisation2).build();
        entityType3.setMapping(newMappingBuilder()
                .withTarget(entityType3)
                .build());

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType1, entityType2, entityType3))
                .build();

        esmModel.addContent(model);
        transform(mode);

        final Set<hu.blackbelt.judo.meta.psm.data.EntityType> psmEntityTypes = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class).collect(Collectors.toSet());
        assertTrue(psmEntityTypes.size() == 3);
        assertTrue(psmEntityTypes.stream().allMatch(e -> !e.isAbstract()));

        final Set<String> psmEntityTypeNames = psmEntityTypes.stream().map(e -> e.getName()).collect(Collectors.toSet());
        final Set<String> esmEntityTypeNames = ImmutableSet.of(entityType1.getName(), entityType2.getName(), entityType3.getName());
        assertThat(psmEntityTypeNames, IsEqual.equalTo(esmEntityTypeNames));

        final Optional<hu.blackbelt.judo.meta.psm.data.EntityType> psmEntityType3 = psmEntityTypes.stream().filter(e -> e.getName().equals(entityType3.getName())).findAny();
        assertTrue(psmEntityType3.isPresent());

        final Set<String> psmEntityType3SuperTypeNames = psmEntityType3.get().getSuperEntityTypes().stream().map(s -> s.getName()).collect(Collectors.toSet());
        final Set<String> esmEntityType3SuperTypeNames = ImmutableSet.of(entityType2.getName());
        assertThat(psmEntityType3SuperTypeNames, IsEqual.equalTo(esmEntityType3SuperTypeNames));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateAttribute with {0} mode")
    @MethodSource("transformationModes")
    void testCreateAttribute(TransformationMode mode) throws Exception {
        testName = "CreateAttribute";

        StringType string = newStringTypeBuilder().withName("string").withMaxLength(256).build();
        DataMember attribute = newDataMemberBuilder().withName("attribute").withMemberType(MemberType.STORED).withDataType(string)
                .build();
        attribute.setBinding(attribute);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(attribute).build();
        entityType.setMapping(newMappingBuilder()
                .withTarget(entityType)
                .build());

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType, string))
                .build();

        esmModel.addContent(model);
        transform(mode);

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(entityType.getName())).findAny().get();
        assertTrue(psmEntityType.getAttributes().size() == 1);

        final Attribute psmAttribute = psmEntityType.getAttributes().get(0);
        assertTrue(psmAttribute.getName().equals(attribute.getName()));
        assertTrue(psmAttribute.isRequired() == attribute.isRequired());
        assertTrue(psmAttribute.isIdentifier() == attribute.isIdentifier());

        final hu.blackbelt.judo.meta.psm.type.StringType psmStringType = allPsm(hu.blackbelt.judo.meta.psm.type.StringType.class).findAny().get();
        assertTrue(psmAttribute.getDataType().equals(psmStringType));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateContainment with {0} mode")
    @MethodSource("transformationModes")
    void testCreateContainment(TransformationMode mode) throws Exception {
        testName = "CreateContainment";

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder()
                .withTarget(target)
                .build());

        OneWayRelationMember containment = newOneWayRelationMemberBuilder().withName("containment").withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.COMPOSITION)
                .withLower(1).withUpper(3).withTarget(target)
                .build();
        containment.setBinding(containment);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(containment).build();
        entityType.setMapping(newMappingBuilder()
                .withTarget(entityType)
                .build());

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType, target))
                .build();

        esmModel.addContent(model);
        transform(mode);

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(entityType.getName())).findAny().get();
        final hu.blackbelt.judo.meta.psm.data.EntityType psmTarget = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(target.getName())).findAny().get();
        assertTrue(psmEntityType.getRelations().size() == 1);

        final hu.blackbelt.judo.meta.psm.data.Relation psmContainment = psmEntityType.getRelations().get(0);
        assertTrue(psmContainment.getName().equals(containment.getName()));
        assertTrue(psmContainment.getCardinality().getLower() == containment.getLower());
        assertTrue(psmContainment.getCardinality().getUpper() == containment.getUpper());
        assertTrue(psmContainment.getTarget().equals(psmTarget));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateAssociationEndWithoutPartner with {0} mode")
    @MethodSource("transformationModes")
    void testCreateAssociationEndWithoutPartner(TransformationMode mode) throws Exception {
        testName = "CreateAssociationEndWithoutPartner";

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder()
                .withTarget(target)
                .build());

        OneWayRelationMember associationEnd = newOneWayRelationMemberBuilder().withName("associationEnd")
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withReverseCascadeDelete(false)
                .withLower(1).withUpper(3)
                .withTarget(target)
                .build();
        associationEnd.setBinding(associationEnd);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(associationEnd).build();
        entityType.setMapping(newMappingBuilder()
                .withTarget(entityType)
                .build());

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType, target))
                .build();

        esmModel.addContent(model);
        transform(mode);

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(entityType.getName())).findAny().get();
        final hu.blackbelt.judo.meta.psm.data.EntityType psmTarget = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(target.getName())).findAny().get();
        assertTrue(psmEntityType.getRelations().size() == 1);

        final hu.blackbelt.judo.meta.psm.data.Relation psmAssociationEnd = psmEntityType.getRelations().get(0);

        assertTrue(psmAssociationEnd.getName().equals(associationEnd.getName()));
        assertTrue(psmAssociationEnd.getCardinality().getLower() == associationEnd.getLower());
        assertTrue(psmAssociationEnd.getCardinality().getUpper() == associationEnd.getUpper());
        assertTrue(psmAssociationEnd.getTarget().equals(psmTarget));
        assertFalse(((hu.blackbelt.judo.meta.psm.data.AssociationEnd)psmAssociationEnd).isReverseCascadeDelete());

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateAssociationEndWithPartner with {0} mode")
    @MethodSource("transformationModes")
    void testCreateAssociationEndWithPartner(TransformationMode mode) throws Exception {
        testName = "CreateAssociationEndWithPartner";

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder()
                .withTarget(target)
                .build());
        EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
        entityType.setMapping(newMappingBuilder()
                .withTarget(entityType)
                .build());

        TwoWayRelationMember associationEnd1 = newTwoWayRelationMemberBuilder().withName("associationEnd1")
                .withLower(1)
                .withUpper(1)
                .withTarget(target)
                .build();

        TwoWayRelationMember associationEnd2 = newTwoWayRelationMemberBuilder().withName("associationEnd2")
                .withLower(1)
                .withUpper(1)
                .withTarget(entityType)
                .build();

        entityType.getRelations().add(associationEnd1);
        target.getRelations().add(associationEnd2);
        associationEnd1.setPartner(associationEnd2);
        associationEnd2.setPartner(associationEnd1);

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType, target))
                .build();

        esmModel.addContent(model);
        transform(mode);

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(entityType.getName())).findAny().get();
        final hu.blackbelt.judo.meta.psm.data.EntityType psmTarget = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(target.getName())).findAny().get();
        assertTrue(psmEntityType.getRelations().size() == 1);
        assertTrue(psmTarget.getRelations().size() == 1);

        final hu.blackbelt.judo.meta.psm.data.Relation psmAssociationEnd1 = psmEntityType.getRelations().get(0);
        assertTrue(psmAssociationEnd1.getName().equals(associationEnd1.getName()));
        assertTrue(psmAssociationEnd1.getCardinality().getLower() == associationEnd1.getLower());
        assertTrue(psmAssociationEnd1.getCardinality().getUpper() == associationEnd1.getUpper());
        assertTrue(psmAssociationEnd1.getTarget().equals(psmTarget));
        assertFalse(((hu.blackbelt.judo.meta.psm.data.AssociationEnd)psmAssociationEnd1).isReverseCascadeDelete());

        final hu.blackbelt.judo.meta.psm.data.Relation psmAssociationEnd2 = psmTarget.getRelations().get(0);
        assertTrue(psmAssociationEnd2.getName().equals(associationEnd2.getName()));
        assertTrue(psmAssociationEnd2.getCardinality().getLower() == associationEnd2.getLower());
        assertTrue(psmAssociationEnd2.getCardinality().getUpper() == associationEnd2.getUpper());
        assertTrue(psmAssociationEnd2.getTarget().equals(psmEntityType));
        assertFalse(((hu.blackbelt.judo.meta.psm.data.AssociationEnd)psmAssociationEnd2).isReverseCascadeDelete());

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateEntitySequence with {0} mode")
    @MethodSource("transformationModes")
    void testCreateEntitySequence(TransformationMode mode) throws Exception {
        testName = "CreateEntitySequence";

        EntitySequence entitySequence = newEntitySequenceBuilder().withName("eSequence").withInitialValue(1).withIncrement(2).build();

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withSequences(entitySequence).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType))
                .build();

        esmModel.addContent(model);
        transform(mode);

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(entityType.getName())).findAny().get();

        assertTrue(psmEntityType.getSequences().size() == 1);

        final hu.blackbelt.judo.meta.psm.data.EntitySequence psmSequence = psmEntityType.getSequences().get(0);
        assertThat(psmSequence.getName(), IsEqual.equalTo(entitySequence.getName()));
        assertThat(psmSequence.getInitialValue(), IsEqual.equalTo(Long.valueOf(entitySequence.getInitialValue())));
        assertThat(psmSequence.getIncrement(), IsEqual.equalTo(Long.valueOf(entitySequence.getIncrement())));
        assertThat(psmSequence.getIncrement(), IsEqual.equalTo(Long.valueOf(entitySequence.getIncrement())));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateNamespaceSequence with {0} mode")
    @MethodSource("transformationModes")
    void testCreateNamespaceSequence(TransformationMode mode) throws Exception {
        testName = "CreateNamespaceSequence";

        NamespaceSequence namespaceSequence = newNamespaceSequenceBuilder().withName("eSequence").withInitialValue(1).withIncrement(2).build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(namespaceSequence))
                .build();

        esmModel.addContent(model);
        transform(mode);

        final Optional<hu.blackbelt.judo.meta.psm.data.NamespaceSequence> psmNamespaceSequence = allPsm(hu.blackbelt.judo.meta.psm.data.NamespaceSequence.class)
                .filter(s -> s.getName().equals(namespaceSequence.getName())).findAny();

        assertThat(psmNamespaceSequence.get().getName(), IsEqual.equalTo(namespaceSequence.getName()));
        assertThat(psmNamespaceSequence.get().getInitialValue(), IsEqual.equalTo(Long.valueOf(namespaceSequence.getInitialValue())));
        assertThat(psmNamespaceSequence.get().getIncrement(), IsEqual.equalTo(Long.valueOf(namespaceSequence.getIncrement())));
        assertThat(psmNamespaceSequence.get().getIncrement(), IsEqual.equalTo(Long.valueOf(namespaceSequence.getIncrement())));

        tearDown(testName, mode);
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
