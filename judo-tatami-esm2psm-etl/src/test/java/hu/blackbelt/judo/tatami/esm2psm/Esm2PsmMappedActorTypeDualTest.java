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
import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.psm.accesspoint.MappedActorType;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.test.util.ModelComparator;
import hu.blackbelt.judo.tatami.test.util.ModelComparator.ComparisonMode;
import hu.blackbelt.judo.tatami.test.util.ModelComparator.ComparisonResult;
import hu.blackbelt.judo.tatami.test.util.ModelComparator.Difference;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.*;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.SaveArguments.psmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.executeEsm2PsmTransformation;
import static org.junit.jupiter.api.Assertions.*;

/**
 * DUAL test to reproduce MappedActorType cache pollution bug.
 *
 * <p>The bug: When multiple ActorTypes have mapped TransferObjectType principals,
 * Zeta incorrectly returns the MappedActorType where a separate MappedTransferObjectType
 * should exist. The MappedActorType ends up with transferObjectType pointing to itself
 * instead of a separate MappedTransferObjectType.</p>
 *
 * <p>Root cause: Inheritance context leak in executeParentRule() — the preCreatedTarget
 * ThreadLocal from the @Extends chain of CreateMappedActorType leaks into
 * CreateMappedTransferObjectType's createTarget() call. Since MappedActorType extends
 * MappedTransferObjectType in PSM, the isInstance() check passes and the wrong object
 * is returned.</p>
 *
 * <p>This test creates a minimal ESM model with:</p>
 * <ul>
 *   <li>One EntityType (Person)</li>
 *   <li>Three mapped TransferObjectTypes as actor principals (PersonForActor1, PersonForActor2, PersonForActor3)</li>
 *   <li>Three ActorTypes (Actor1, Actor2, Actor3), each with a different mapped principal</li>
 * </ul>
 *
 * <p>Expected: Each actor's principal gets its own MappedTransferObjectType in PSM,
 * separate from the MappedActorType. The MappedActorType.transferObjectType should
 * point to the MappedTransferObjectType, not to itself.</p>
 */
@Slf4j
class Esm2PsmMappedActorTypeDualTest {

    private static final String TARGET_TEST_CLASSES = "target/test-classes";
    private static final String MODEL_NAME = "TestModel";

    /**
     * Build the synthetic ESM model that reproduces the cache pollution bug.
     *
     * <p>The model has 3 ActorTypes, each with a different mapped TransferObjectType
     * as principal. Only models with 2+ mapped actors trigger the bug — the first
     * actor typically works correctly, but subsequent ones get polluted.</p>
     */
    private EsmModel buildTestEsmModel() throws Exception {
        EsmModel esmModel = buildEsmModel().build();

        // Entity type that all transfer objects map to
        final EntityType personEntity = newEntityTypeBuilder()
                .withName("Person")
                .build();
        personEntity.setMapping(newMappingBuilder().withTarget(personEntity).build());

        // Three mapped TransferObjectTypes — each will be a principal for an ActorType
        final TransferObjectType personForActor1 = newTransferObjectTypeBuilder()
                .withName("PersonForActor1")
                .build();
        personForActor1.setMapping(newMappingBuilder().withTarget(personEntity).build());

        final TransferObjectType personForActor2 = newTransferObjectTypeBuilder()
                .withName("PersonForActor2")
                .build();
        personForActor2.setMapping(newMappingBuilder().withTarget(personEntity).build());

        final TransferObjectType personForActor3 = newTransferObjectTypeBuilder()
                .withName("PersonForActor3")
                .build();
        personForActor3.setMapping(newMappingBuilder().withTarget(personEntity).build());

        // Three ActorTypes, each with a different mapped principal
        ActorType actor1 = newActorTypeBuilder()
                .withName("Actor1")
                .withPrincipal(personForActor1)
                .withManaged(true)
                .withRealm("realm1")
                .build();
        useTransferObjectType(personForActor1).withActorType(actor1).build();

        ActorType actor2 = newActorTypeBuilder()
                .withName("Actor2")
                .withPrincipal(personForActor2)
                .withManaged(true)
                .withRealm("realm2")
                .build();
        useTransferObjectType(personForActor2).withActorType(actor2).build();

        ActorType actor3 = newActorTypeBuilder()
                .withName("Actor3")
                .withPrincipal(personForActor3)
                .withManaged(true)
                .withRealm("realm3")
                .build();
        useTransferObjectType(personForActor3).withActorType(actor3).build();

        // CRITICAL: Element ordering matters!
        // In the external models that fail, some TransferObjectTypes appear AFTER their
        // associated ActorTypes. This means when Zeta processes the ActorType, its principal's
        // MappedTransferObjectType hasn't been created yet, forcing on-the-fly creation
        // via executeParentRule which leaks the inheritance context (preCreatedTarget).
        //
        // Ordering: first TO before actors, remaining TOs AFTER actors (matches ApplicationSelectionTest)
        final Model model = newModelBuilder()
                .withName(MODEL_NAME)
                .withElements(Arrays.asList(
                        personEntity,
                        personForActor1,                    // First TO: before actors (will work)
                        actor1, actor2, actor3,             // All actors: before remaining TOs
                        personForActor2, personForActor3    // Remaining TOs: AFTER their actors (triggers bug)
                ))
                .build();

        esmModel.addContent(model);
        return esmModel;
    }

    @Test
    @DisplayName("MappedActorType cache pollution: ETL vs Zeta DUAL comparison")
    void testMappedActorTypeDualComparison() throws Exception {
        log.info("================================================================================");
        log.info("MappedActorType Cache Pollution DUAL Test");
        log.info("================================================================================");

        // Run ETL transformation
        log.info("Running ETL transformation...");
        EsmModel etlEsmModel = buildTestEsmModel();
        PsmModel etlPsmModel = buildPsmModel().build();
        long etlStart = System.currentTimeMillis();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(etlEsmModel)
                .psmModel(etlPsmModel)
                .transformationMode(TransformationMode.ETL));
        long etlTime = System.currentTimeMillis() - etlStart;
        log.info("ETL completed in {} ms", etlTime);

        // Run Zeta transformation (fresh ESM model)
        log.info("Running Zeta transformation...");
        EsmModel zetaEsmModel = buildTestEsmModel();
        PsmModel zetaPsmModel = buildPsmModel().build();
        long zetaStart = System.currentTimeMillis();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(zetaEsmModel)
                .psmModel(zetaPsmModel)
                .transformationMode(TransformationMode.ZETA)
                .parallel(false));
        long zetaTime = System.currentTimeMillis() - zetaStart;
        log.info("Zeta completed in {} ms", zetaTime);

        // Save models for debugging
        etlPsmModel.savePsmModel(psmSaveArgumentsBuilder()
                .file(new File(TARGET_TEST_CLASSES, "MappedActorTypeDual-etl-psm.model")));
        zetaPsmModel.savePsmModel(psmSaveArgumentsBuilder()
                .file(new File(TARGET_TEST_CLASSES, "MappedActorTypeDual-zeta-psm.model")));

        // ---- Diagnostic: Log MappedActorTypes and MappedTransferObjectTypes ----
        log.info("--------------------------------------------------------------------------------");
        log.info("ETL MappedActorTypes:");
        allPsm(etlPsmModel, MappedActorType.class).forEach(mat -> {
            String toRef = mat.getTransferObjectType() != null
                    ? mat.getTransferObjectType().getName() + " (" + mat.getTransferObjectType().eClass().getName() + ")"
                    : "null";
            boolean selfRef = mat.getTransferObjectType() == mat;
            log.info("  {} -> transferObjectType={}{}", mat.getName(), toRef, selfRef ? " [SELF-REFERENCE!]" : "");
        });

        log.info("ETL MappedTransferObjectTypes:");
        allPsm(etlPsmModel, MappedTransferObjectType.class)
                .filter(t -> !(t instanceof MappedActorType))
                .forEach(mto -> {
                    String actorRef = mto.getActorType() != null ? mto.getActorType().getName() : "null";
                    log.info("  {} -> actorType={}", mto.getName(), actorRef);
                });

        log.info("Zeta MappedActorTypes:");
        allPsm(zetaPsmModel, MappedActorType.class).forEach(mat -> {
            String toRef = mat.getTransferObjectType() != null
                    ? mat.getTransferObjectType().getName() + " (" + mat.getTransferObjectType().eClass().getName() + ")"
                    : "null";
            boolean selfRef = mat.getTransferObjectType() == mat;
            log.info("  {} -> transferObjectType={}{}", mat.getName(), toRef, selfRef ? " [SELF-REFERENCE!]" : "");
        });

        log.info("Zeta MappedTransferObjectTypes:");
        allPsm(zetaPsmModel, MappedTransferObjectType.class)
                .filter(t -> !(t instanceof MappedActorType))
                .forEach(mto -> {
                    String actorRef = mto.getActorType() != null ? mto.getActorType().getName() : "null";
                    log.info("  {} -> actorType={}", mto.getName(), actorRef);
                });

        // ---- Assertions: Verify correct structure ----
        log.info("--------------------------------------------------------------------------------");
        log.info("Verifying PSM structure...");

        // ETL should produce 3 MappedActorTypes and 3 separate MappedTransferObjectTypes
        long etlActorCount = allPsm(etlPsmModel, MappedActorType.class).count();
        long etlMtoCount = allPsm(etlPsmModel, MappedTransferObjectType.class)
                .filter(t -> !(t instanceof MappedActorType))
                .count();
        log.info("ETL: {} MappedActorTypes, {} MappedTransferObjectTypes (excluding actors)",
                etlActorCount, etlMtoCount);

        // Zeta should match ETL
        long zetaActorCount = allPsm(zetaPsmModel, MappedActorType.class).count();
        long zetaMtoCount = allPsm(zetaPsmModel, MappedTransferObjectType.class)
                .filter(t -> !(t instanceof MappedActorType))
                .count();
        log.info("Zeta: {} MappedActorTypes, {} MappedTransferObjectTypes (excluding actors)",
                zetaActorCount, zetaMtoCount);

        // Verify ETL baseline is correct (3 actors + 3 TOs + 1 default for entity = 4 MTO)
        assertEquals(3, etlActorCount, "ETL should have 3 MappedActorTypes");
        assertTrue(etlMtoCount >= 3, "ETL should have at least 3 MappedTransferObjectTypes (excluding actors)");

        // Verify no self-referencing in ETL
        allPsm(etlPsmModel, MappedActorType.class).forEach(mat -> {
            assertNotSame(mat, mat.getTransferObjectType(),
                    "ETL: MappedActorType '" + mat.getName() + "' should not self-reference transferObjectType");
        });

        // ---- THE BUG: Zeta produces self-referencing MappedActorTypes ----
        log.info("--------------------------------------------------------------------------------");
        log.info("Checking for cache pollution bug...");

        // Count self-referencing actors in Zeta
        long zetaSelfRefCount = allPsm(zetaPsmModel, MappedActorType.class)
                .filter(mat -> mat.getTransferObjectType() == mat)
                .count();

        if (zetaSelfRefCount > 0) {
            log.warn("BUG DETECTED: {} MappedActorType(s) have self-referencing transferObjectType",
                    zetaSelfRefCount);
            allPsm(zetaPsmModel, MappedActorType.class)
                    .filter(mat -> mat.getTransferObjectType() == mat)
                    .forEach(mat -> log.warn("  {} (self-referencing)", mat.getName()));
        }

        // Verify Zeta MTO count matches ETL (this will fail if MTO objects are missing)
        assertEquals(etlMtoCount, zetaMtoCount,
                "Zeta should have same number of MappedTransferObjectTypes as ETL. " +
                "Missing MTOs indicate cache pollution — MappedActorType absorbed the MappedTransferObjectType.");

        // Verify no self-referencing in Zeta
        allPsm(zetaPsmModel, MappedActorType.class).forEach(mat -> {
            assertNotSame(mat, mat.getTransferObjectType(),
                    "Zeta: MappedActorType '" + mat.getName() + "' should not self-reference transferObjectType");
            assertFalse(mat.getTransferObjectType() instanceof MappedActorType,
                    "Zeta: MappedActorType '" + mat.getName() + "'.transferObjectType should not be a MappedActorType");
        });

        // Verify structural equivalence
        log.info("--------------------------------------------------------------------------------");
        log.info("Performing STRICT structural comparison...");

        ComparisonResult result = ModelComparator.compare(
                etlPsmModel.getResource().getContents().get(0),
                zetaPsmModel.getResource().getContents().get(0),
                ComparisonMode.STRICT
        );

        if (result.isEquivalent()) {
            log.info("Models are structurally equivalent!");
        } else {
            log.warn("{} difference(s) found:", result.getDifferenceCount());
            for (Difference diff : result.getDifferenceList()) {
                log.warn("  {}", diff.describe());
            }
        }

        log.info("Performance: ETL={} ms, Zeta={} ms (speedup: {}x)",
                etlTime, zetaTime, zetaTime > 0 ? String.format("%.1f", (double) etlTime / zetaTime) : "N/A");
        log.info("================================================================================");

        assertTrue(result.isEquivalent(),
                "ETL and Zeta models should be structurally equivalent:\n" + result.getDetailedReport());
    }

    @Test
    @DisplayName("Single mapped actor should work correctly in both ETL and Zeta")
    void testSingleMappedActorWorks() throws Exception {
        log.info("================================================================================");
        log.info("Single Mapped Actor Test (baseline — should pass)");
        log.info("================================================================================");

        // Build minimal model with just ONE mapped actor
        EsmModel etlEsmModel = buildEsmModel().build();
        EsmModel zetaEsmModel = buildEsmModel().build();

        for (EsmModel esm : Arrays.asList(etlEsmModel, zetaEsmModel)) {
            EntityType personEntity = newEntityTypeBuilder().withName("Person").build();
            personEntity.setMapping(newMappingBuilder().withTarget(personEntity).build());

            TransferObjectType personTO = newTransferObjectTypeBuilder().withName("PersonTO").build();
            personTO.setMapping(newMappingBuilder().withTarget(personEntity).build());

            ActorType actor = newActorTypeBuilder()
                    .withName("SingleActor")
                    .withPrincipal(personTO)
                    .withManaged(true)
                    .withRealm("testRealm")
                    .build();
            useTransferObjectType(personTO).withActorType(actor).build();

            Model model = newModelBuilder()
                    .withName(MODEL_NAME)
                    .withElements(Arrays.asList(personEntity, personTO, actor))
                    .build();
            esm.addContent(model);
        }

        // ETL
        PsmModel etlPsm = buildPsmModel().build();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(etlEsmModel)
                .psmModel(etlPsm)
                .transformationMode(TransformationMode.ETL));

        // Zeta
        PsmModel zetaPsm = buildPsmModel().build();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(zetaEsmModel)
                .psmModel(zetaPsm)
                .transformationMode(TransformationMode.ZETA)
                .parallel(false));

        // Save for debugging
        etlPsm.savePsmModel(psmSaveArgumentsBuilder()
                .file(new File(TARGET_TEST_CLASSES, "SingleMappedActor-etl-psm.model")));
        zetaPsm.savePsmModel(psmSaveArgumentsBuilder()
                .file(new File(TARGET_TEST_CLASSES, "SingleMappedActor-zeta-psm.model")));

        // Verify single actor case works
        assertEquals(1, allPsm(etlPsm, MappedActorType.class).count(), "ETL: 1 MappedActorType");
        assertEquals(1, allPsm(zetaPsm, MappedActorType.class).count(), "Zeta: 1 MappedActorType");

        // Verify no self-referencing even in single actor case
        allPsm(zetaPsm, MappedActorType.class).forEach(mat -> {
            assertNotSame(mat, mat.getTransferObjectType(),
                    "Single actor: transferObjectType should not self-reference");
        });

        // Structural comparison
        ComparisonResult result = ModelComparator.compare(
                etlPsm.getResource().getContents().get(0),
                zetaPsm.getResource().getContents().get(0),
                ComparisonMode.STRICT
        );

        log.info("Single actor result: {}", result.getSummary());
        assertTrue(result.isEquivalent(),
                "Single mapped actor should produce equivalent models:\n" + result.getDetailedReport());
        log.info("================================================================================");
    }

    @Test
    @DisplayName("Multiple mapped actors with Access elements (matches external model patterns)")
    void testMappedActorsWithAccess() throws Exception {
        log.info("================================================================================");
        log.info("MappedActorType with Access Elements DUAL Test");
        log.info("================================================================================");

        // This variant adds Access elements to actors, matching the pattern in
        // ApplicationSelectionTest where actors have access declarations to entity types.
        // Access elements trigger additional operation generation which may affect
        // the execution ordering and expose the cache pollution bug.

        for (boolean parallel : new boolean[]{false, true}) {
            log.info("--- Testing with parallel={} ---", parallel);

            EsmModel etlEsm = buildTestEsmModelWithAccess();
            PsmModel etlPsm = buildPsmModel().build();
            executeEsm2PsmTransformation(esm2PsmParameter()
                    .esmModel(etlEsm)
                    .psmModel(etlPsm)
                    .transformationMode(TransformationMode.ETL));

            EsmModel zetaEsm = buildTestEsmModelWithAccess();
            PsmModel zetaPsm = buildPsmModel().build();
            executeEsm2PsmTransformation(esm2PsmParameter()
                    .esmModel(zetaEsm)
                    .psmModel(zetaPsm)
                    .transformationMode(TransformationMode.ZETA)
                    .parallel(parallel));

            // Save for debugging
            String suffix = parallel ? "parallel" : "sequential";
            etlPsm.savePsmModel(psmSaveArgumentsBuilder()
                    .file(new File(TARGET_TEST_CLASSES, "MappedActorAccess-" + suffix + "-etl-psm.model")));
            zetaPsm.savePsmModel(psmSaveArgumentsBuilder()
                    .file(new File(TARGET_TEST_CLASSES, "MappedActorAccess-" + suffix + "-zeta-psm.model")));

            // Diagnostics
            log.info("ETL MappedActorTypes:");
            allPsm(etlPsm, MappedActorType.class).forEach(mat -> {
                boolean selfRef = mat.getTransferObjectType() == mat;
                log.info("  {} -> transferObjectType={} ({}){}", mat.getName(),
                        mat.getTransferObjectType() != null ? mat.getTransferObjectType().getName() : "null",
                        mat.getTransferObjectType() != null ? mat.getTransferObjectType().eClass().getName() : "null",
                        selfRef ? " [SELF-REFERENCE!]" : "");
            });

            log.info("Zeta MappedActorTypes:");
            allPsm(zetaPsm, MappedActorType.class).forEach(mat -> {
                boolean selfRef = mat.getTransferObjectType() == mat;
                log.info("  {} -> transferObjectType={} ({}){}", mat.getName(),
                        mat.getTransferObjectType() != null ? mat.getTransferObjectType().getName() : "null",
                        mat.getTransferObjectType() != null ? mat.getTransferObjectType().eClass().getName() : "null",
                        selfRef ? " [SELF-REFERENCE!]" : "");
            });

            long etlMtoCount = allPsm(etlPsm, MappedTransferObjectType.class)
                    .filter(t -> !(t instanceof MappedActorType)).count();
            long zetaMtoCount = allPsm(zetaPsm, MappedTransferObjectType.class)
                    .filter(t -> !(t instanceof MappedActorType)).count();
            log.info("MappedTransferObjectTypes (excluding actors): ETL={}, Zeta={}", etlMtoCount, zetaMtoCount);

            // Check for self-referencing
            long zetaSelfRefCount = allPsm(zetaPsm, MappedActorType.class)
                    .filter(mat -> mat.getTransferObjectType() == mat)
                    .count();
            if (zetaSelfRefCount > 0) {
                log.warn("BUG DETECTED (parallel={}): {} self-referencing MappedActorType(s)", parallel, zetaSelfRefCount);
            }

            assertEquals(etlMtoCount, zetaMtoCount,
                    "parallel=" + parallel + ": MappedTransferObjectType count mismatch");

            // Structural comparison
            ComparisonResult result = ModelComparator.compare(
                    etlPsm.getResource().getContents().get(0),
                    zetaPsm.getResource().getContents().get(0),
                    ComparisonMode.STRICT
            );

            if (!result.isEquivalent()) {
                log.warn("parallel={}: {} differences", parallel, result.getDifferenceCount());
                result.getDifferenceList().stream().limit(10).forEach(d -> log.warn("  {}", d.describe()));
            }

            assertTrue(result.isEquivalent(),
                    "parallel=" + parallel + ": Models should be equivalent:\n" + result.getDetailedReport());
        }

        log.info("================================================================================");
    }

    /**
     * Build ESM model with actors that have Access elements.
     * This matches the pattern in ApplicationSelectionTest where actors declare
     * access to entity types, triggering additional operation generation.
     */
    private EsmModel buildTestEsmModelWithAccess() throws Exception {
        EsmModel esmModel = buildEsmModel().build();

        final EntityType personEntity = newEntityTypeBuilder()
                .withName("Person")
                .build();
        personEntity.setMapping(newMappingBuilder().withTarget(personEntity).build());

        // Second entity for Access declarations
        final EntityType orderEntity = newEntityTypeBuilder()
                .withName("Order")
                .build();
        orderEntity.setMapping(newMappingBuilder().withTarget(orderEntity).build());

        // Three mapped TransferObjectTypes as actor principals
        final TransferObjectType personForActor1 = newTransferObjectTypeBuilder()
                .withName("PersonForActor1")
                .build();
        personForActor1.setMapping(newMappingBuilder().withTarget(personEntity).build());

        final TransferObjectType personForActor2 = newTransferObjectTypeBuilder()
                .withName("PersonForActor2")
                .build();
        personForActor2.setMapping(newMappingBuilder().withTarget(personEntity).build());

        final TransferObjectType personForActor3 = newTransferObjectTypeBuilder()
                .withName("PersonForActor3")
                .build();
        personForActor3.setMapping(newMappingBuilder().withTarget(personEntity).build());

        // Actors with Access elements (like ApplicationSelectionTest)
        ActorType actor1 = newActorTypeBuilder()
                .withName("Actor1")
                .withPrincipal(personForActor1)
                .withManaged(true)
                .withRealm("realm1")
                .withAccesses(newAccessBuilder()
                        .withName("allOrders")
                        .withTarget(orderEntity)
                        .withLower(0).withUpper(-1)
                        .withCreateable(true).withUpdateable(true).withDeleteable(true)
                        .build())
                .build();
        useTransferObjectType(personForActor1).withActorType(actor1).build();

        ActorType actor2 = newActorTypeBuilder()
                .withName("Actor2")
                .withPrincipal(personForActor2)
                .withManaged(true)
                .withRealm("realm1")  // Same realm as actor1 (like ActorWithSameRealm)
                .withAccesses(newAccessBuilder()
                        .withName("allOrders")
                        .withTarget(orderEntity)
                        .withLower(0).withUpper(-1)
                        .withCreateable(true).withUpdateable(true).withDeleteable(true)
                        .build())
                .build();
        useTransferObjectType(personForActor2).withActorType(actor2).build();

        ActorType actor3 = newActorTypeBuilder()
                .withName("Actor3")
                .withPrincipal(personForActor3)
                .withManaged(true)
                .withRealm("realm3")
                .withAccesses(newAccessBuilder()
                        .withName("allOrders")
                        .withTarget(orderEntity)
                        .withLower(0).withUpper(-1)
                        .withCreateable(true).withUpdateable(true).withDeleteable(true)
                        .build())
                .build();
        useTransferObjectType(personForActor3).withActorType(actor3).build();

        // CRITICAL: Element ordering — TOs for actor2/3 AFTER their actors (matches external model pattern)
        final Model model = newModelBuilder()
                .withName(MODEL_NAME)
                .withElements(Arrays.asList(
                        personEntity, orderEntity,
                        personForActor1,                    // First TO: before actors (will work)
                        actor1, actor2, actor3,             // All actors: before remaining TOs
                        personForActor2, personForActor3    // Remaining TOs: AFTER their actors (triggers bug)
                ))
                .build();

        esmModel.addContent(model);
        return esmModel;
    }

    // ==================== Utility Methods ====================

    private <T> Stream<T> allPsm(PsmModel model, Class<T> clazz) {
        TreeIterator<EObject> iterator = model.getResource().getAllContents();
        Iterable<EObject> iterable = () -> iterator;
        return StreamSupport.stream(iterable.spliterator(), false)
                .filter(clazz::isInstance)
                .map(clazz::cast);
    }
}
