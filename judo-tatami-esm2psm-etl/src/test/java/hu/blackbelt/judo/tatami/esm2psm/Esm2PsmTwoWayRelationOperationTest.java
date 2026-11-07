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
import com.google.common.collect.ImmutableSet;
import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.impl.BufferedSlf4jLogger;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccessBuilder;
import hu.blackbelt.judo.meta.esm.accesspoint.util.builder.ActorTypeBuilder;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.structure.util.builder.*;
import hu.blackbelt.judo.meta.psm.data.BoundOperation;
import hu.blackbelt.judo.meta.psm.namespace.NamedElement;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.*;

import java.io.File;
import java.util.*;
import java.util.stream.*;

import static hu.blackbelt.judo.meta.esm.accesspoint.ActorKind.SYSTEM;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.MemberType.STORED;
import static hu.blackbelt.judo.meta.esm.structure.RelationKind.ASSOCIATION;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.calculatePsmValidationScriptURI;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.validatePsm;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.SaveArguments.psmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.executeEsm2PsmTransformation;
import static java.util.Arrays.asList;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.lang.Class;

@Slf4j
public class Esm2PsmTwoWayRelationOperationTest {
    private final String MODEL_NAME = "M";
    private final String TARGET_TEST_CLASSES = "target/test-classes";

    EsmModel esmModel;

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
        final String traceFileName = MODEL_NAME + "-esm2psm.model";

        // Saving trace map
        esm2PsmTransformationTrace.save(new File(TARGET_TEST_CLASSES, traceFileName));

        // Loading trace map
        Esm2PsmTransformationTrace esm2PsmTransformationTraceLoaded = Esm2PsmTransformationTrace
                .fromModelsAndTrace(MODEL_NAME, esmModel, psmModel, new File(TARGET_TEST_CLASSES, traceFileName));

        // Resolve serialized URI's as EObject map
        resolvedTrace = esm2PsmTransformationTraceLoaded.getTransformationTrace();

        // Printing trace
        for (EObject e: resolvedTrace.keySet()) {
            for (EObject t: resolvedTrace.get(e)) {
                log.trace(e.toString() + " -> " + t.toString());
            }
        }

        psmModel.savePsmModel(psmSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, MODEL_NAME + "-psm.model")));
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

    private void createEsmModelAndTransform(int requiredCardinality) {
        final EntityType entityA = EntityTypeBuilder.create().withName("A").build();
        entityA.setMapping(MappingBuilder.create().withTarget(entityA).build());

        final EntityType entityB = EntityTypeBuilder.create().withName("B").build();
        entityB.setMapping(MappingBuilder.create().withTarget(entityB).build());

        final TwoWayRelationMember entityBRelation = TwoWayRelationMemberBuilder.create()
                .withName("b")
                .withTarget(entityB)
                .withLower(requiredCardinality)
                .withUpper(requiredCardinality)
                .withMemberType(STORED)
                .withRelationKind(ASSOCIATION)
                .build();

        final TwoWayRelationMember entityARelation = TwoWayRelationMemberBuilder.create()
                .withName("a")
                .withTarget(entityA)
                .withLower(0)
                .withUpper(1)
                .withMemberType(STORED)
                .withRelationKind(ASSOCIATION)
                .build();

        entityBRelation.setPartner(entityARelation);
        entityARelation.setPartner(entityBRelation);

        entityA.getRelations().add(entityBRelation);
        entityB.getRelations().add(entityARelation);

        final ActorType actorType = ActorTypeBuilder.create()
                .withName("Actor")
                .withAccesses(asList(
                        AccessBuilder.create()
                                .withTarget(entityA)
                                .withLower(0)
                                .withUpper(-1)
                                .withName("accessToA")
                                .withCreateable(true)
                                .withUpdateable(true)
                                .build(),
                        AccessBuilder.create()
                                .withTarget(entityB)
                                .withLower(0)
                                .withUpper(-1)
                                .withName("accessToB")
                                .withCreateable(true)
                                .withUpdateable(true)
                                .build()))
                .withKind(SYSTEM)
                .build();

        final TransferObjectType accessPoint = TransferObjectTypeBuilder.create()
                .withName("AccessPoint")
                .withActorType(actorType)
                .build();

        final Model model = ModelBuilder.create()
                .withName(MODEL_NAME)
                .withElements(asList(entityA, entityB, actorType, accessPoint))
                .build();

        esmModel.addContent(model);

        try {
            transform();
        } catch (Exception e) {
            fail(e);
        }
    }

    @Test
    public void testTwoWaySingleToSingleRequired() {
        createEsmModelAndTransform(1);
        checkOperations();
    }

    @Test
    public void testTwoWaySingleToCollectionRequired() {
        createEsmModelAndTransform(5);
        checkOperations();
    }

    private void checkOperations() {
        final Set<String> operationNames = allPsm(BoundOperation.class)
                .filter(e -> e.getName().matches("^_((un)?set|add|remove)Reference[AB]ForM_[AB]$"))
                .map(NamedElement::getName)
                .collect(Collectors.toSet());

        assertThat(operationNames, equalTo(ImmutableSet.of("_setReferenceBForM_A")));
    }

    private static <T> Stream<T> asStream(Iterator<T> sourceIterator, boolean parallel) {
        Iterable<T> iterable = () -> sourceIterator;
        return StreamSupport.stream(iterable.spliterator(), parallel);
    }

    private <T> Stream<T> allPsm() {
        return asStream((Iterator<T>) psmModel.getResourceSet().getAllContents(), false);
    }

    private <T> Stream<T> allPsm(final Class<T> clazz) {
        return allPsm().filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }
}
