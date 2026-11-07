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
import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.psm.derived.NavigationProperty;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.meta.psm.service.*;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.ecore.EObject;
import org.hamcrest.core.IsEqual;
import org.junit.jupiter.api.*;

import java.io.File;
import java.lang.Class;
import java.util.*;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newAccessBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newPackageBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectFormBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectTableBuilder;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.calculatePsmValidationScriptURI;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.validatePsm;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.SaveArguments.psmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.executeEsm2PsmTransformation;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@Slf4j
public class EsmStrucutre2PsmDerivedTest {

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
        esmModel = buildEsmModel()
                .build();

        // Create empty PSM model
        psmModel = buildPsmModel()
                .build();
    }

    @AfterEach
    void tearDown() throws Exception {
        final String traceFileName = testName + "-esm2psm.model";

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
        esmModel.saveEsmModel(EsmModel.SaveArguments.esmSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, testName + "-esm.model")));
        psmModel.savePsmModel(psmSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, testName + "-psm.model")));
    }

    private void transform() throws Exception {

        log.info(esmModel.getDiagnosticsAsString());
        assertTrue(esmModel.isValid());
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validateEsm(bufferedLog, esmModel, calculateEsmValidationScriptURI());
        }
        // Make transformation which returns the trace with the serialized URI's
        esm2PsmTransformationTrace = executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(psmModel)
                .createTrace(true));

        log.info(psmModel.getDiagnosticsAsString());
        assertTrue(psmModel.isValid());
        try (BufferedSlf4jLogger bufferedLog = new BufferedSlf4jLogger(log)) {
            validatePsm(bufferedLog, psmModel, calculatePsmValidationScriptURI());
        }
    }

    @Test
    void testCreateDataProperty() throws Exception {
        testName = "CreateDataProperty";

        StringType string = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember member = newDataMemberBuilder().withName("dataProperty")
                .withDataType(string)
                .withGetterExpression("exp")
                .withMemberType(MemberType.DERIVED)
                .build();
        member.setBinding(member);

        EntityType entityType = newEntityTypeBuilder().withName("entityType")
                .withAttributes(member).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType, string))
                .build();

        esmModel.addContent(model);
        transform();

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class).findAny().get();
        final List<hu.blackbelt.judo.meta.psm.derived.DataProperty> psmDataProperties = psmEntityType.getAllDataProperties();

        assertTrue(psmDataProperties.size() == 1);
        assertThat(psmDataProperties.get(0).getName(), IsEqual.equalTo(member.getName()));

        final hu.blackbelt.judo.meta.psm.type.StringType psmStringType = allPsm(hu.blackbelt.judo.meta.psm.type.StringType.class).findAny().get();
        assertTrue(psmDataProperties.get(0).getDataType().equals(psmStringType));

        assertThat(psmDataProperties.get(0).getGetterExpression().getExpression(), IsEqual.equalTo(member.getGetterExpression()));
        assertNull(psmDataProperties.get(0).getSetterExpression());
    }

    @Test
    void testCreateDataPropertyForTransferAttributeBinding() throws Exception {
        testName = "CreateDataPropertyForTransferAttributeBinding";

        StringType string = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember member = newDataMemberBuilder().withName("member")
                .withDataType(string)
                .withMemberType(MemberType.DERIVED)
                .withGetterExpression("self.member")
                .build();

        EntityType target = newEntityTypeBuilder().withName("entityType")
                .build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        TransferObjectType container = newTransferObjectTypeBuilder().withName("container")
                .withMapping(newMappingBuilder().withTarget(target).build())
                .withAttributes(member).build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(string, container, target))
                .build();

        esmModel.addContent(model);
        transform();

        final hu.blackbelt.judo.meta.psm.data.EntityType psmTarget = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class).findAny().get();
        final List<hu.blackbelt.judo.meta.psm.derived.DataProperty> psmDataProperties = psmTarget.getAllDataProperties();

        assertThat(psmDataProperties.size(), IsEqual.equalTo(1));

        String psmName = "_" + member.getName() + "_TestModel_container";
        assertThat(psmDataProperties.get(0).getName(), IsEqual.equalTo(psmName));
    }

    @Test
    void testCreateStaticData() throws Exception {
        testName = "CreateStaticData";

        StringType string = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        StaticData staticData = newStaticDataBuilder().withName("StaticData")
                .withDataType(string)
                .withGetterExpression("exp")
                .build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(string, staticData))
                .build();

        esmModel.addContent(model);
        transform();

        final Optional<hu.blackbelt.judo.meta.psm.derived.StaticData> psmStaticData = allPsm(hu.blackbelt.judo.meta.psm.derived.StaticData.class).findAny();

        assertTrue(psmStaticData.isPresent());
        assertThat(psmStaticData.get().getName(), IsEqual.equalTo(staticData.getName()));
        assertThat(psmStaticData.get().getGetterExpression().getExpression(), IsEqual.equalTo(staticData.getGetterExpression()));

        final hu.blackbelt.judo.meta.psm.type.StringType psmStringType = allPsm(hu.blackbelt.judo.meta.psm.type.StringType.class).findAny().get();
        assertTrue(psmStaticData.get().getDataType().equals(psmStringType));
    }

    @Test
    void testCreateStaticDataForTransferAttributeDefault() throws Exception {
        testName = "CreateStaticDataForTransferAttributeDefault";

        StringType string = newStringTypeBuilder().withName("str").withMaxLength(256).build();

        DataMember member = newDataMemberBuilder().withName("member").withMemberType(MemberType.TRANSIENT)
                .withDataType(string)
                .withDefaultExpression("self.member")
                .build();

        TransferObjectType container = newTransferObjectTypeBuilder().withName("container")
                .withAttributes(member).build();

        Package pkg = newPackageBuilder().withName("pkg").withElements(ImmutableList.of(container, string)).build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(pkg)
                .build();

        esmModel.addContent(model);
        transform();

        final Optional<hu.blackbelt.judo.meta.psm.namespace.Package> psmPkg = allPsm(hu.blackbelt.judo.meta.psm.namespace.Package.class).findAny();
        assertTrue(psmPkg.isPresent());

        final Optional<hu.blackbelt.judo.meta.psm.derived.StaticData> psmStaticData = allPsm(hu.blackbelt.judo.meta.psm.derived.StaticData.class).findAny();
        assertTrue(psmStaticData.isPresent());

        final Optional<hu.blackbelt.judo.meta.psm.derived.StaticData> psmStaticDataInPsmPkg = psmPkg.get().getElements().stream()
                .filter(e -> e instanceof hu.blackbelt.judo.meta.psm.derived.StaticData).map(e -> (hu.blackbelt.judo.meta.psm.derived.StaticData) e).findAny();
        assertThat(psmStaticDataInPsmPkg.get(), IsEqual.equalTo(psmStaticData.get()));

        String psmName = "_" + member.getName() + "_default_container";
        assertThat(psmStaticData.get().getName(), IsEqual.equalTo(psmName));

        assertThat(psmStaticData.get().getGetterExpression().getExpression(), IsEqual.equalTo(member.getDefaultExpression()));
        assertNull(psmStaticData.get().getSetterExpression());
    }

    @Test
    void testCreateNavigationProperty() throws Exception {
        testName = "CreateNavigationProperty";

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember navigationProperty = newOneWayRelationMemberBuilder().withName("navigationProperty")
                .withRelationKind(RelationKind.ASSOCIATION)
                .withMemberType(MemberType.DERIVED)
                .withGetterExpression("exp")
                .withLower(0)
                .withUpper(-1)
                .withTarget(target)
                .build();
        navigationProperty.setBinding(navigationProperty);

        EntityType entityType = newEntityTypeBuilder().withName("entityType")
                .withRelations(navigationProperty).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType, target))
                .build();

        esmModel.addContent(model);
        transform();

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(entityType.getName())).findAny().get();
        final hu.blackbelt.judo.meta.psm.data.EntityType psmTarget = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(target.getName())).findAny().get();

        assertTrue(psmEntityType.getNavigationProperties().size() == 1);

        final hu.blackbelt.judo.meta.psm.derived.NavigationProperty psmNavigationProperty = psmEntityType.getNavigationProperties().get(0);

        assertTrue(psmNavigationProperty.getName().equals(navigationProperty.getName()));
        assertTrue(psmNavigationProperty.getCardinality().getLower() == navigationProperty.getLower());
        assertTrue(psmNavigationProperty.getCardinality().getUpper() == navigationProperty.getUpper());
        assertTrue(psmNavigationProperty.getTarget().equals(psmTarget));
        assertThat(psmNavigationProperty.getGetterExpression().getExpression(), IsEqual.equalTo(navigationProperty.getGetterExpression()));
    }

    @Test
    void testCreateNavigationPropertyForTransferObjectRelationBinding() throws Exception {
        testName = "CreateNavigationPropertyForTransferObjectRelationBinding";

        EntityType navigationTarget = newEntityTypeBuilder().withName("target").build();
        navigationTarget.setMapping(newMappingBuilder().withTarget(navigationTarget).build());

        OneWayRelationMember navigationProperty = newOneWayRelationMemberBuilder().withName("navigationProperty")
                .withMemberType(MemberType.DERIVED)
                .withGetterExpression("exp").withLower(0).withUpper(-1).withTarget(navigationTarget)
                .build();

        EntityType mappingTarget = newEntityTypeBuilder().withName("entityType").build();
        mappingTarget.setMapping(newMappingBuilder().withTarget(mappingTarget).build());

        TransferObjectType container = newTransferObjectTypeBuilder().withName("container")
                .withMapping(newMappingBuilder().withTarget(mappingTarget).build())
                .withRelations(navigationProperty).build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(navigationTarget, mappingTarget, container))
                .build();

        esmModel.addContent(model);
        transform();

        final hu.blackbelt.judo.meta.psm.data.EntityType psmTarget = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(mappingTarget.getName())).findAny().get();
        final hu.blackbelt.judo.meta.psm.data.EntityType psmNavigationTarget = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(navigationTarget.getName())).findAny().get();

        assertTrue(psmTarget.getNavigationProperties().size() == 1);

        final hu.blackbelt.judo.meta.psm.derived.NavigationProperty psmNavigationProperty = psmTarget.getNavigationProperties().get(0);

        String psmName = "_" + navigationProperty.getName() + "_TestModel_container";
        assertThat(psmNavigationProperty.getName(), IsEqual.equalTo(psmName));
        assertThat(psmNavigationProperty.getTarget(), IsEqual.equalTo(psmNavigationTarget));
    }

    @Test
    void testCreateStaticNavigation() throws Exception {
        testName = "CreateStaticNavigation";

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        StaticNavigation staticNavigation = newStaticNavigationBuilder().withName("staticNavigation")
                .withGetterExpression("exp")
                .withTarget(target)
                .build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(staticNavigation, target))
                .build();

        esmModel.addContent(model);

        transform();

        final Optional<hu.blackbelt.judo.meta.psm.derived.StaticNavigation> psmStaticNavigation = allPsm(hu.blackbelt.judo.meta.psm.derived.StaticNavigation.class).findAny();
        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class).findAny().get();

        assertTrue(psmStaticNavigation.isPresent());
        assertThat(psmStaticNavigation.get().getName(), IsEqual.equalTo(staticNavigation.getName()));
        assertThat(psmStaticNavigation.get().getGetterExpression().getExpression(), IsEqual.equalTo(staticNavigation.getGetterExpression()));
        assertNull(psmStaticNavigation.get().getSetterExpression());
        assertThat(psmStaticNavigation.get().getTarget(), IsEqual.equalTo(psmEntityType));
    }

    @Test
    void testCreateDataPropertyForEntityTypeDefaultTransferObjectTypeTransferAttributeDefaultAttribute() throws Exception {
        testName = "CreateDataPropertyForEntityTypeDefaultTransferObjectTypeTransferAttributeDefault";

        StringType string = newStringTypeBuilder().withName("string").withMaxLength(256).build();
        DataMember attribute = newDataMemberBuilder().withName("attribute").withDataType(string)
                .withMemberType(MemberType.STORED).withDefaultExpression("exp").build();
        attribute.setBinding(attribute);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withAttributes(attribute).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType, string))
                .build();

        esmModel.addContent(model);

        transform();

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(entityType.getName())).findAny().get();
        assertTrue(psmEntityType.getAttributes().size() == 1);

        String psmDataPropertyName = "_" + attribute.getName() + "_default_" + EsmUtils.getNamespaceElementFQName(entityType).replace("::","_");

        final Optional<hu.blackbelt.judo.meta.psm.derived.DataProperty> psmDataProperty = psmEntityType.getDataProperties().stream()
                .filter(e -> psmDataPropertyName.equals(e.getName()))
                .findAny();

        assertTrue(psmDataProperty.isPresent());
        assertTrue(psmDataProperty.get().getName().equals(psmDataPropertyName));
        assertThat(psmDataProperty.get().getGetterExpression().getExpression(), IsEqual.equalTo(attribute.getDefaultExpression()));
        assertNull(psmDataProperty.get().getSetterExpression());
    }

    @Test
    void testCreateNavigationPropertyFromOneWayRelationMemberForEntityTypeDefaultTransferObjectTypeTransferObjectRelationDefaultContainment() throws Exception {
        testName = "CreateNavigationPropertyFromOneWayRelationMemberForEntityTypeDefaultTransferObjectTypeTransferObjectRelationDefault";

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember containment = newOneWayRelationMemberBuilder().withName("containment")
                .withRelationKind(RelationKind.COMPOSITION)
                .withDefaultExpression("defaultExpression")
                .withLower(1)
                .withUpper(-1)
                .withTarget(target)
                .build();
        containment.setBinding(containment);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(containment).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType, target))
                .build();

        esmModel.addContent(model);
        transform();

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(entityType.getName())).findAny().get();

        assertTrue(psmEntityType.getRelations().size() == 1);

        String psmNavigationPropertyName = "_" + containment.getName() + "_default_" + EsmUtils.getNamespaceElementFQName(entityType).replace("::", "_");

        final Optional<hu.blackbelt.judo.meta.psm.derived.NavigationProperty> psmNavigationProperty = psmEntityType.getNavigationProperties().stream()
                .filter(e -> psmNavigationPropertyName.equals(e.getName()))
                .findAny();

        assertTrue(psmNavigationProperty.isPresent());
        assertTrue(psmNavigationProperty.get().getName().equals(psmNavigationPropertyName));
        assertThat(psmNavigationProperty.get().getGetterExpression().getExpression(), IsEqual.equalTo(containment.getDefaultExpression()));
        assertNull(psmNavigationProperty.get().getSetterExpression());
    }

    @Test
    void testCreateNavigationPropertyFromOneWayRelationMemberForEntityTypeDefaultTransferObjectTypeTransferObjectRelationDefaultAssociationEndWithoutPartner() throws Exception {
        testName = "CreateNavigationPropertyFromOneWayRelationMemberForEntityTypeDefaultTransferObjectTypeTransferObjectRelationDefault";

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember associationEnd = newOneWayRelationMemberBuilder().withName("associationEnd")
                .withRelationKind(RelationKind.ASSOCIATION)
                .withDefaultExpression("defaultExpression")
                .withReverseCascadeDelete(false)
                .withLower(1)
                .withUpper(-1)
                .withTarget(target)
                .build();
        associationEnd.setBinding(associationEnd);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(associationEnd).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType, target))
                .build();

        esmModel.addContent(model);
        transform();

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(entityType.getName())).findAny().get();

        assertTrue(psmEntityType.getRelations().size() == 1);

        String psmNavigationPropertyName = "_" + associationEnd.getName() + "_default_" + EsmUtils.getNamespaceElementFQName(entityType).replace("::", "_");

        final Optional<hu.blackbelt.judo.meta.psm.derived.NavigationProperty> psmNavigationProperty = psmEntityType.getNavigationProperties().stream()
                .filter(e -> psmNavigationPropertyName.equals(e.getName()))
                .findAny();

        assertTrue(psmNavigationProperty.isPresent());
        assertTrue(psmNavigationProperty.get().getName().equals(psmNavigationPropertyName));
        assertThat(psmNavigationProperty.get().getGetterExpression().getExpression(), IsEqual.equalTo(associationEnd.getDefaultExpression()));
        assertNull(psmNavigationProperty.get().getSetterExpression());
    }

    @Test
    void testCreateNavigationPropertyFromOneWayRelationMemberForEntityTypeDefaultTransferObjectTypeTransferObjectRelationRangeContainment() throws Exception {
        testName = "CreateNavigationPropertyFromOneWayRelationMemberForEntityTypeDefaultTransferObjectTypeTransferObjectRelationRange";

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember containment = newOneWayRelationMemberBuilder().withName("containment")
                .withRelationKind(RelationKind.COMPOSITION)
                .withRangeType(RangeType.DERIVED)
                .withRangeExpression("rangeExpression")
                .withLower(1)
                .withUpper(-1)
                .withTarget(target)
                .build();
        containment.setBinding(containment);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(containment).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType, target))
                .build();

        esmModel.addContent(model);
        transform();

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(entityType.getName())).findAny().get();

        assertEquals(1, psmEntityType.getRelations().size());
        assertTrue(psmEntityType.getNavigationProperties().isEmpty());
    }

    @Test
    void testCreateRange() throws Exception {
        testName = "CreateRange";

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember relationMember = newOneWayRelationMemberBuilder().withName("relationMember")
                .withRelationKind(RelationKind.AGGREGATION)
                .withMemberType(MemberType.TRANSIENT)
                .withRangeType(RangeType.DERIVED)
                .withRangeExpression("TestModel::target")
                .withLower(0)
                .withUpper(-1)
                .withTarget(target)
                .build();
        relationMember.setBinding(relationMember);

        TransferObjectType transferObjectType = newTransferObjectTypeBuilder()
                .withName("transferObjectType")
                .withRelations(relationMember)
                .withForm(newTransferObjectFormBuilder().withName("form").build())
                .withTable(newTransferObjectTableBuilder().withName("table").build())
                .build();

        EntityType entityWithOperation = newEntityTypeBuilder().withName("entityWithOperation")
                .withOperations(OperationBuilders.newOperationBuilder().withName("operationWithInput")
                        .withBinding("operationWithInput")
                        .withOperationType(OperationType.INSTANCE)
                        .withInput(newParameterBuilder().withLower(1).withUpper(1).withName("input").withTarget(transferObjectType).build())
                        .withBody("//todo")
                        .build())
                .build();
        entityWithOperation.setMappedEntity(entityWithOperation);
        TransferObjectType mapping = newTransferObjectTypeBuilder()
                .withName("mapping")
                .withMappedEntity(entityWithOperation)
                .withOperations(OperationBuilders.newOperationBuilder().withName("operationWithInput")
                        .withBinding("operationWithInput")
                        .withOperationType(OperationType.MAPPED)
                        .withInput(newParameterBuilder().withLower(1).withUpper(1).withName("input").withTarget(transferObjectType).build())
                        .build())
                .build();

        ActorType actor = newActorTypeBuilder().withName("Actor").withAccesses(
                newAccessBuilder().withName("entityTypes").withTarget(entityWithOperation).withUpper(-1).withCreateable(true).build()
        ).build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(transferObjectType, target, entityWithOperation, actor, mapping))
                .build();

        esmModel.addContent(model);
        transform();

        assertTrue(EsmUtils.isGetRangeSupported(relationMember));
        final hu.blackbelt.judo.meta.psm.service.TransferObjectType psmUnmapped = allPsm(hu.blackbelt.judo.meta.psm.service.TransferObjectType.class)
                .filter(e -> e.getName().equals(transferObjectType.getName())).findAny().get();

        assertEquals(2, psmUnmapped.getRelations().size());

        final Optional<hu.blackbelt.judo.meta.psm.derived.StaticNavigation> psmStaticNavigation =
                allPsm(hu.blackbelt.judo.meta.psm.derived.StaticNavigation.class)
                        .filter(e -> e.getName().equals("_" + relationMember.getName() + "_range_" + EsmUtils.getNamespaceElementFQName(transferObjectType).replace("::","_"))).findAny();
        assertTrue(psmStaticNavigation.isPresent());
        assertTrue(psmUnmapped.getRelations().stream()
                .anyMatch(r -> r.getName().equals("_" + relationMember.getName() + "_range_" + EsmUtils.getNamespaceElementFQName(transferObjectType).replace("::","_"))
                        && r.getBinding().equals(psmStaticNavigation.get())));
        assertTrue(psmUnmapped.getRelations().stream()
                .anyMatch(r -> r.getName().equals(relationMember.getName())
                        && r.getRange().equals(psmStaticNavigation.get())));
    }

    @Test
    void testCreateNavigationPropertyFromOneWayRelationMemberForEntityTypeDefaultTransferObjectTypeTransferObjectRelationRangeAssociationEndWithoutPartner() throws Exception {
        testName = "CreateNavigationPropertyFromOneWayRelationMemberForEntityTypeDefaultTransferObjectTypeTransferObjectRelationRange";

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());

        OneWayRelationMember associationEnd = newOneWayRelationMemberBuilder().withName("associationEnd")
                .withRelationKind(RelationKind.ASSOCIATION)
                .withMemberType(MemberType.STORED)
                .withRangeType(RangeType.DERIVED)
                .withRangeExpression("rangeExpression")
                .withReverseCascadeDelete(false)
                .withLower(0)
                .withUpper(-1)
                .withTarget(target)
                .build();
        associationEnd.setBinding(associationEnd);

        EntityType entityType = newEntityTypeBuilder().withName("entityType").withRelations(associationEnd).build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        ActorType actor = newActorTypeBuilder().withName("Actor").withAccesses(
                newAccessBuilder().withName("entityTypes").withTarget(entityType).withUpper(-1).withCreateable(true).build()
        ).build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType, target, actor))
                .build();

        esmModel.addContent(model);
        transform();

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(entityType.getName())).findAny().get();

        assertTrue(psmEntityType.getRelations().size() == 1);
        assertTrue(psmEntityType.getNavigationProperties().size() == 1);

        final NavigationProperty psmNavigationProperty = psmEntityType.getNavigationProperties().get(0);

        String psmNavigationPropertyName = "_" + associationEnd.getName() + "_range_TestModel_entityType";

        assertTrue(psmNavigationProperty.getName().equals(psmNavigationPropertyName));
        assertThat(psmNavigationProperty.getGetterExpression().getExpression(), IsEqual.equalTo(associationEnd.getRangeExpression()));
        assertNull(psmNavigationProperty.getSetterExpression());
    }

    @Test
    void testCreateNavigationPropertyFromTwoWayRelationMemberForEntityTypeDefaultTransferObjectTypeTransferObjectRelationRangeAssociationEndWithPartner() throws Exception {
        testName = "CreateNavigationPropertyFromTwoWayRelationMemberForEntityTypeDefaultTransferObjectTypeTransferObjectRelationRange";

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());
        EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        TwoWayRelationMember associationEnd1 = newTwoWayRelationMemberBuilder().withName("associationEnd1")
                .withLower(1)
                .withUpper(1)
                .withTarget(target)
                .withRangeType(RangeType.DERIVED)
                .withRangeExpression("rangeExpression")
                .build();

        TwoWayRelationMember associationEnd2 = newTwoWayRelationMemberBuilder().withName("associationEnd2")
                .withLower(1)
                .withUpper(1)
                .withTarget(entityType)
                .withRangeType(RangeType.DERIVED)
                .withRangeExpression("rangeExpression")
                .build();

        entityType.getRelations().add(associationEnd1);
        target.getRelations().add(associationEnd2);
        associationEnd1.setPartner(associationEnd2);
        associationEnd2.setPartner(associationEnd1);

        ActorType actor = newActorTypeBuilder().withName("Actor").withAccesses(
                newAccessBuilder().withName("entityTypes").withTarget(entityType).withUpper(-1).withCreateable(true).build(),
                newAccessBuilder().withName("targets").withTarget(target).withUpper(-1).withCreateable(true).build()
        ).build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType, target, actor))
                .build();

        esmModel.addContent(model);
        transform();

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(entityType.getName())).findAny().get();
        final hu.blackbelt.judo.meta.psm.data.EntityType psmTarget = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(target.getName())).findAny().get();
        assertTrue(psmEntityType.getRelations().size() == 1);
        assertTrue(psmTarget.getRelations().size() == 1);
        assertTrue(psmEntityType.getNavigationProperties().size() == 1);
        assertTrue(psmTarget.getNavigationProperties().size() == 1);

        final NavigationProperty psmNavigationProperty1 = psmEntityType.getNavigationProperties().get(0);
        final NavigationProperty psmNavigationProperty2 = psmTarget.getNavigationProperties().get(0);

        String psmNavigationPropertyName1 = "_" + associationEnd1.getName() + "_range_TestModel_entityType";

        assertTrue(psmNavigationProperty1.getName().equals(psmNavigationPropertyName1));
        assertThat(psmNavigationProperty1.getGetterExpression().getExpression(), IsEqual.equalTo(associationEnd1.getRangeExpression()));
        assertNull(psmNavigationProperty1.getSetterExpression());

        String psmNavigationPropertyName2 = "_" + associationEnd2.getName() + "_range_TestModel_target";

        assertTrue(psmNavigationProperty2.getName().equals(psmNavigationPropertyName2));
        assertThat(psmNavigationProperty2.getGetterExpression().getExpression(), IsEqual.equalTo(associationEnd2.getRangeExpression()));
        assertNull(psmNavigationProperty2.getSetterExpression());
    }

    @Test
    void testCreateNavigationPropertyFromTwoWayRelationMemberForEntityTypeDefaultTransferObjectTypeTransferObjectRelationDefaultAssociationEndWithPartner() throws Exception {
        testName = "CreateNavigationPropertyFromTwoWayRelationMemberForEntityTypeDefaultTransferObjectTypeTransferObjectRelationDefault";

        EntityType target = newEntityTypeBuilder().withName("target").build();
        target.setMapping(newMappingBuilder().withTarget(target).build());
        EntityType entityType = newEntityTypeBuilder().withName("entityType").build();
        entityType.setMapping(newMappingBuilder().withTarget(entityType).build());

        TwoWayRelationMember associationEnd1 = newTwoWayRelationMemberBuilder().withName("associationEnd1")
                .withLower(1)
                .withUpper(1)
                .withTarget(target)
                .withDefaultExpression("defaultExpression")
                .withRangeType(RangeType.DERIVED)
                .withRangeExpression("rangeExpression")
                .build();

        TwoWayRelationMember associationEnd2 = newTwoWayRelationMemberBuilder().withName("associationEnd2")
                .withLower(0)
                .withUpper(1)
                .withTarget(entityType)
                .withRangeType(RangeType.DERIVED)
                .withRangeExpression("rangeExpression")
                .withDefaultExpression("defaultExpression")
                .build();

        entityType.getRelations().add(associationEnd1);
        target.getRelations().add(associationEnd2);
        associationEnd1.setPartner(associationEnd2);
        associationEnd2.setPartner(associationEnd1);

        ActorType actor = newActorTypeBuilder().withName("Actor").withAccesses(
                newAccessBuilder().withName("entityTypes").withTarget(entityType).withUpper(-1).withCreateable(true).build(),
                newAccessBuilder().withName("targets").withTarget(target).withUpper(-1).withCreateable(true).build()
        ).build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityType, target, actor))
                .build();

        esmModel.addContent(model);
        transform();

        final hu.blackbelt.judo.meta.psm.data.EntityType psmEntityType = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(entityType.getName())).findAny().get();
        final hu.blackbelt.judo.meta.psm.data.EntityType psmTarget = allPsm(hu.blackbelt.judo.meta.psm.data.EntityType.class)
                .filter(e -> e.getName().equals(target.getName())).findAny().get();
        assertTrue(psmEntityType.getRelations().size() == 1);
        assertTrue(psmTarget.getRelations().size() == 1);
        assertTrue(psmEntityType.getNavigationProperties().size() == 2);
        assertTrue(psmTarget.getNavigationProperties().size() == 2);

        final NavigationProperty psmNavigationProperty1 = psmEntityType.getNavigationProperties().stream().filter(p -> p.getName().contains("default")).findAny().orElseThrow();
        final NavigationProperty psmNavigationProperty2 = psmTarget.getNavigationProperties().stream().filter(p -> p.getName().contains("default")).findAny().orElseThrow();

        String psmNavigationPropertyName1 = "_" + associationEnd1.getName() + "_default_TestModel_entityType";

        assertTrue(psmNavigationProperty1.getName().equals(psmNavigationPropertyName1));
        assertThat(psmNavigationProperty1.getGetterExpression().getExpression(), IsEqual.equalTo(associationEnd1.getDefaultExpression()));
        assertNull(psmNavigationProperty1.getSetterExpression());

        String psmNavigationPropertyName2 = "_" + associationEnd2.getName() + "_default_TestModel_target";

        assertTrue(psmNavigationProperty2.getName().equals(psmNavigationPropertyName2));
        assertThat(psmNavigationProperty2.getGetterExpression().getExpression(), IsEqual.equalTo(associationEnd2.getDefaultExpression()));
        assertNull(psmNavigationProperty2.getSetterExpression());
    }

    @Test
    void testCreateTransferAttributeAndRelationsFromDerived() throws Exception {

        StringType string = newStringTypeBuilder().withName("string").withMaxLength(256).build();

        EntityType entityB = newEntityTypeBuilder().withName("entityB").build();
        entityB.setMapping(newMappingBuilder().withTarget(entityB).build());
        EntityType entityD = newEntityTypeBuilder().withName("entityD").build();
        entityD.setMapping(newMappingBuilder().withTarget(entityD).build());

        TransferObjectType transferA = newTransferObjectTypeBuilder().withName("transferA").build();

        TransferObjectType transferB = newTransferObjectTypeBuilder().withName("transferB").build();
        transferB.setMapping(newMappingBuilder().withTarget(entityB).build());

        transferB.getGeneralizations().add(newGeneralizationBuilder().withTarget(transferA).build());

        TransferObjectType ap = newTransferObjectTypeBuilder()
                .withName("ap").build();

        hu.blackbelt.judo.meta.esm.accesspoint.ActorType actor = newActorTypeBuilder().withName("actor").withPrincipal(ap).withManaged(false).build();
        useTransferObjectType(ap).withActorType(actor).build();

        OneWayRelationMember relation = newOneWayRelationMemberBuilder().withName("relation")
                .withLower(0)
                .withUpper(-1)
                .withTarget(entityD)
                .withMemberType(MemberType.DERIVED)
                .withRelationKind(RelationKind.AGGREGATION)
                .withCreateable(true)
                .withDeleteable(true)
                .withUpdateable(true)
                .withGetterExpression("TestModel::entityD")
                .build();
        transferA.getRelations().add(relation);

        DataMember member = newDataMemberBuilder().withName("member")
                .withDataType(string)
                .withMemberType(MemberType.DERIVED)
                .withGetterExpression("hello")
                .build();
        transferA.getAttributes().add(member);

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entityB,entityD,transferA,transferB,ap,string,actor))
                .build();

        esmModel.addContent(model);
        transform();

        final Optional<hu.blackbelt.judo.meta.psm.service.TransferObjectType> psmTransferA = allPsm(hu.blackbelt.judo.meta.psm.service.TransferObjectType.class)
                .filter(e -> e.getName().equals(transferA.getName())).findAny();
        assertTrue(psmTransferA.isPresent());

        final Optional<TransferObjectRelation> psmTransferObjectRelation = allPsm(TransferObjectRelation.class)
                .filter(r -> relation.getName().equals(r.getName()) && r.eContainer().equals(psmTransferA.get())).findAny();
        assertTrue(psmTransferObjectRelation.isPresent());
        assertNotNull(psmTransferObjectRelation.get().getBinding());
        assertTrue(psmTransferObjectRelation.get().getBinding() instanceof hu.blackbelt.judo.meta.psm.derived.StaticNavigation);
        hu.blackbelt.judo.meta.psm.derived.StaticNavigation staticNavigation = (hu.blackbelt.judo.meta.psm.derived.StaticNavigation)psmTransferObjectRelation.get().getBinding();
        assertTrue(staticNavigation.getGetterExpression().getExpression().equals(relation.getGetterExpression()));

        final Optional<UnboundOperation> psmPrincipal = allPsm(UnboundOperation.class).filter(o -> o.getName().equals("_principal")).findAny();
        assertTrue(psmPrincipal.isPresent());

        final Optional<TransferAttribute> psmAttribute = allPsm(TransferAttribute.class).filter(a -> a.getName().equals(member.getName()) && a.eContainer().equals(psmTransferA.get())).findAny();
        assertTrue(psmAttribute.isPresent());
        assertNotNull(psmAttribute.get().getBinding());
        assertTrue(psmAttribute.get().getBinding() instanceof hu.blackbelt.judo.meta.psm.derived.StaticData);
        hu.blackbelt.judo.meta.psm.derived.StaticData staticData = (hu.blackbelt.judo.meta.psm.derived.StaticData)psmAttribute.get().getBinding();
        assertTrue(staticData.getGetterExpression().getExpression().equals(member.getGetterExpression()));

        final Optional<hu.blackbelt.judo.meta.psm.service.TransferObjectType> psmTransferB = allPsm(hu.blackbelt.judo.meta.psm.service.TransferObjectType.class)
                .filter(e -> e.getName().equals(transferB.getName())).findAny();
        assertTrue(psmTransferB.isPresent());

        assertEquals(1, psmTransferB.get().getAttributes().size());
        assertEquals(1, psmTransferB.get().getRelations().size());

        TransferAttribute psmAttribute2 = psmTransferB.get().getAttributes().get(0);
        assertTrue(psmAttribute2.getBinding() instanceof hu.blackbelt.judo.meta.psm.derived.DataProperty);
        hu.blackbelt.judo.meta.psm.derived.DataProperty dataProperty = (hu.blackbelt.judo.meta.psm.derived.DataProperty)psmAttribute2.getBinding();
        assertTrue(staticData.getGetterExpression().getExpression().equals(dataProperty.getGetterExpression().getExpression()));

        TransferObjectRelation psmTransferObjectRelation2 = psmTransferB.get().getRelations().get(0);
        assertTrue(psmTransferObjectRelation2.getBinding() instanceof hu.blackbelt.judo.meta.psm.derived.NavigationProperty);
        hu.blackbelt.judo.meta.psm.derived.NavigationProperty navigationProperty = (hu.blackbelt.judo.meta.psm.derived.NavigationProperty)psmTransferObjectRelation2.getBinding();
        assertTrue(staticNavigation.getGetterExpression().getExpression().equals(navigationProperty.getGetterExpression().getExpression()));

        assertEquals(psmAttribute.get().getName(), psmAttribute2.getName());
        assertEquals(psmAttribute.get().getClaimType(), psmAttribute2.getClaimType());
        assertEquals(psmAttribute.get().getDataType(), psmAttribute2.getDataType());
        assertEquals(psmAttribute.get().getDefaultValue(), psmAttribute2.getDefaultValue());
        assertEquals(psmAttribute.get().isRequired(), psmAttribute2.isRequired());

        assertEquals(psmTransferObjectRelation.get().getName(), psmTransferObjectRelation2.getName());
        assertEquals(psmTransferObjectRelation.get().getCardinality().getLower(), psmTransferObjectRelation2.getCardinality().getLower());
        assertEquals(psmTransferObjectRelation.get().getCardinality().getUpper(), psmTransferObjectRelation2.getCardinality().getUpper());
        assertEquals(psmTransferObjectRelation.get().getTarget(), psmTransferObjectRelation2.getTarget());
        assertEquals(psmTransferObjectRelation.get().getDefaultValue(), psmTransferObjectRelation2.getDefaultValue());
        assertEquals(psmTransferObjectRelation.get().isRequired(), psmTransferObjectRelation2.isRequired());
    }

    @Test
    void testDerivedAttributesOfUnmappedTransferObjectType() throws Exception {

        testName = "DerivedAttributesOfUnmappedTransferObjectType";

        StringType string = newStringTypeBuilder().withName("string").withMaxLength(256).build();

        DataMember attribute = newDataMemberBuilder()
                .withName("derivedAttribute")
                .withMemberType(MemberType.DERIVED)
                .withDataType(string)
                .withGetterExpression("text")
                .build();

        final TransferObjectType unmapped = newTransferObjectTypeBuilder()
                .withName("U")
                .withAttributes(attribute)
                .build();

        final EntityType entity = newEntityTypeBuilder()
                .withName("E")
                .build();
        entity.setMapping(newMappingBuilder().withTarget(entity).build());

        final TransferObjectType mapped = newTransferObjectTypeBuilder()
                .withName("M")
                .withMapping(newMappingBuilder().withTarget(entity).build())
                .withGeneralizations(newGeneralizationBuilder().withTarget(unmapped).build())
                .build();

        final TransferObjectType accessPoint = newTransferObjectTypeBuilder()
                .withName("AP")
                .withRelations(newOneWayRelationMemberBuilder()
                        .withName("accessToM")
                        .withTarget(mapped)
                        .withLower(0)
                        .withUpper(-1)
                        .withCreateable(true)
                        .withUpdateable(true)
                        .withMemberType(MemberType.DERIVED)
                        .withRelationKind(RelationKind.AGGREGATION)
                        .withGetterExpression(
                                "TestModel::E")
                        .build())
                .build();

        hu.blackbelt.judo.meta.esm.accesspoint.ActorType actor = newActorTypeBuilder().withName("actor").withPrincipal(accessPoint).withManaged(false).build();
        useTransferObjectType(accessPoint).withActorType(actor).build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(entity,unmapped,accessPoint,mapped,string,actor))
                .build();

        esmModel.addContent(model);
        transform();

        final Optional<hu.blackbelt.judo.meta.psm.service.TransferObjectType> psmMapped = allPsm(hu.blackbelt.judo.meta.psm.service.TransferObjectType.class)
                .filter(e -> e.getName().equals(mapped.getName()))
                .findAny();
        assertTrue(psmMapped.isPresent());

        final Optional<hu.blackbelt.judo.meta.psm.service.TransferObjectType> psmUnmapped = allPsm(hu.blackbelt.judo.meta.psm.service.TransferObjectType.class)
                .filter(e -> e.getName().equals(unmapped.getName()))
                .findAny();
        assertTrue(psmUnmapped.isPresent());

        final Optional<TransferAttribute> psmAttribute = allPsm(TransferAttribute.class)
                .filter(o -> o.getName().equals(attribute.getName()) && o.eContainer().equals(psmUnmapped.get()))
                .findAny();
        assertTrue(psmAttribute.isPresent());
        assertNotNull(psmAttribute.get().getBinding());
        assertTrue(psmAttribute.get().getBinding() instanceof hu.blackbelt.judo.meta.psm.derived.StaticData);
        hu.blackbelt.judo.meta.psm.derived.StaticData staticData = (hu.blackbelt.judo.meta.psm.derived.StaticData)psmAttribute.get().getBinding();
        assertTrue(staticData.getGetterExpression().getExpression().equals(attribute.getGetterExpression()));

        assertEquals(1, psmMapped.get().getAttributes().size());

        TransferAttribute psmAttribute2 = psmMapped.get().getAttributes().get(0);
        assertTrue(psmAttribute2.getBinding() instanceof hu.blackbelt.judo.meta.psm.derived.DataProperty);
        hu.blackbelt.judo.meta.psm.derived.DataProperty dataProperty = (hu.blackbelt.judo.meta.psm.derived.DataProperty)psmAttribute2.getBinding();
        assertTrue(staticData.getGetterExpression().getExpression().equals(dataProperty.getGetterExpression().getExpression()));

        assertEquals(psmAttribute.get().getName(), psmAttribute2.getName());
        assertEquals(psmAttribute.get().getClaimType(), psmAttribute2.getClaimType());
        assertEquals(psmAttribute.get().getDataType(), psmAttribute2.getDataType());
        assertEquals(psmAttribute.get().getDefaultValue(), psmAttribute2.getDefaultValue());
        assertEquals(psmAttribute.get().isRequired(), psmAttribute2.isRequired());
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
