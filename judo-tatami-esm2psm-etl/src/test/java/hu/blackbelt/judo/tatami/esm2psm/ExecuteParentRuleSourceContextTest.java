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
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.meta.psm.service.MappedTransferObjectType;
import hu.blackbelt.judo.meta.psm.service.TransferObjectRelation;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.*;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.executeEsm2PsmTransformation;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test case to reproduce the executeParentRule source context bug.
 *
 * BUG DESCRIPTION:
 * When ctx.executeParentRule(ruleName, newSource) is called from within a transformation rule,
 * the generated XMI ID incorrectly uses the CALLER's source element instead of the newSource
 * parameter for ID generation.
 *
 * EXPECTED:
 * - TransferObjectRelation "items" should have ID based on its source (OneWayRelationMember)
 * - MappedTransferObjectType "OrderItem" should have ID based on ITS OWN source (TransferObjectType)
 *
 * ACTUAL (BUG):
 * - Both elements get the SAME ID (based on the TransferObjectRelation's source)
 * - This causes duplicate XMI IDs in the output model
 *
 * CALL STACK WHERE BUG OCCURS:
 * CreateTransferObjectRelationFromBoundToStoredOneWayRelationMember(source=itemsRelation)
 *   └─> setTransferObjectRelationBaseProperties()
 *         └─> getPSMTransferObjectTypeEquivalent(orderItemTO)
 *               └─> ctx.executeParentRule("CreateMappedTransferObjectType", orderItemTO)
 *                     └─> BUG: ID generated using itemsRelation's source, not orderItemTO's source
 */
@Slf4j
class ExecuteParentRuleSourceContextTest {

    private EsmModel esmModel;

    @BeforeEach
    void setUp() throws Exception {
        esmModel = buildEsmModel().build();
    }

    @Test
    @DisplayName("executeParentRule should use newSource's ID for ID generation, not caller's source ID")
    void testExecuteParentRuleUsesCorrectSourceForIdGeneration() throws Exception {
        // Create EntityType: Order
        EntityType orderEntity = newEntityTypeBuilder().withName("Order").build();
        orderEntity.setMapping(newMappingBuilder().withTarget(orderEntity).build());

        // Create EntityType: OrderDetail
        EntityType orderDetailEntity = newEntityTypeBuilder().withName("OrderDetail").build();
        orderDetailEntity.setMapping(newMappingBuilder().withTarget(orderDetailEntity).build());

        // Add containment relation: Order.orderDetails -> OrderDetail (STORED, COMPOSITION)
        OneWayRelationMember orderDetailsRelation = newOneWayRelationMemberBuilder()
                .withName("orderDetails")
                .withTarget(orderDetailEntity)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.COMPOSITION)  // This is a containment
                .withLower(0)
                .withUpper(-1)
                .build();
        orderDetailsRelation.setBinding(orderDetailsRelation);
        orderEntity.getRelations().add(orderDetailsRelation);

        // Create TransferObjectType: OrderItemTO (mapped to OrderDetail)
        TransferObjectType orderItemTO = newTransferObjectTypeBuilder()
                .withName("OrderItem")
                .withMapping(newMappingBuilder().withTarget(orderDetailEntity).build())
                .build();

        // Create TransferObjectType: OrderTO (mapped to Order)
        // Add MAPPED relation on OrderTO: items -> OrderItemTO, bound to orderDetails
        // This is the key setup that triggers the bug:
        // - The relation is MAPPED (memberType=MAPPED)
        // - It's bound to a STORED containment (orderDetails)
        // - Its target is OrderItemTO (a MappedTransferObjectType)
        OneWayRelationMember itemsRelation = newOneWayRelationMemberBuilder()
                .withName("items")
                .withTarget(orderItemTO)
                .withMemberType(MemberType.MAPPED)
                .withBinding(orderDetailsRelation)  // Bound to stored containment
                .withRelationKind(RelationKind.AGGREGATION)  // embedded
                .withCreateable(true)
                .withUpdateable(true)
                .withDeleteable(true)
                .withLower(0)
                .withUpper(-1)
                .build();

        TransferObjectType orderTO = newTransferObjectTypeBuilder()
                .withName("OrderTO")
                .withMapping(newMappingBuilder().withTarget(orderEntity).build())
                .withRelations(itemsRelation)
                .build();

        // Create model
        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(ImmutableList.of(orderEntity, orderDetailEntity, orderItemTO, orderTO))
                .build();

        esmModel.addContent(model);

        // Run Zeta transformation
        PsmModel psmModel = buildPsmModel().build();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(psmModel)
                .transformationMode(TransformationMode.ZETA));

        // Collect all elements with their XMI IDs
        Map<String, List<EObject>> elementsByXmiId = new LinkedHashMap<>();
        Resource resource = psmModel.getResource();
        if (resource instanceof XMLResource) {
            XMLResource xmlResource = (XMLResource) resource;
            TreeIterator<EObject> iterator = resource.getAllContents();
            while (iterator.hasNext()) {
                EObject element = iterator.next();
                String id = xmlResource.getID(element);
                if (id != null && !id.isEmpty()) {
                    elementsByXmiId.computeIfAbsent(id, k -> new ArrayList<>()).add(element);
                }
            }
        }

        // Find duplicates
        Map<String, List<EObject>> duplicates = new LinkedHashMap<>();
        for (Map.Entry<String, List<EObject>> entry : elementsByXmiId.entrySet()) {
            if (entry.getValue().size() > 1) {
                duplicates.put(entry.getKey(), entry.getValue());
            }
        }

        // Log duplicates for debugging
        if (!duplicates.isEmpty()) {
            log.error("=== DUPLICATE XMI IDs FOUND (BUG REPRODUCED) ===");
            for (Map.Entry<String, List<EObject>> entry : duplicates.entrySet()) {
                log.error("Duplicate ID: {}", entry.getKey());
                for (EObject obj : entry.getValue()) {
                    String name = "";
                    if (obj.eClass().getEStructuralFeature("name") != null) {
                        name = String.valueOf(obj.eGet(obj.eClass().getEStructuralFeature("name")));
                    }
                    log.error("  - {} (name={})", obj.eClass().getName(), name);
                }
            }
            log.error("=================================================");
            log.error("");
            log.error("EXPECTED BEHAVIOR:");
            log.error("  - TransferObjectRelation 'items' should have ID: items/(source/<itemsRelationId>)/CreateTransferObjectRelation...");
            log.error("  - MappedTransferObjectType 'OrderItem' should have ID: OrderItem/(source/<orderItemTOId>)/CreateMappedTransferObjectType");
            log.error("");
            log.error("ACTUAL BEHAVIOR (BUG):");
            log.error("  - Both elements have the SAME ID based on the items relation's source");
            log.error("");
            log.error("ROOT CAUSE:");
            log.error("  ctx.executeParentRule('CreateMappedTransferObjectType', orderItemTO) is called");
            log.error("  from within CreateTransferObjectRelationFromBoundToStoredOneWayRelationMember rule,");
            log.error("  but the ID is generated using the CALLER's source (items relation) instead of");
            log.error("  the newSource parameter (orderItemTO).");
        }

        // Find the specific elements we're testing
        TransferObjectRelation itemsRelationPsm = null;
        MappedTransferObjectType orderItemTypePsm = null;

        TreeIterator<EObject> iter = resource.getAllContents();
        while (iter.hasNext()) {
            EObject obj = iter.next();
            if (obj instanceof TransferObjectRelation) {
                TransferObjectRelation rel = (TransferObjectRelation) obj;
                if ("items".equals(rel.getName())) {
                    itemsRelationPsm = rel;
                }
            } else if (obj instanceof MappedTransferObjectType) {
                MappedTransferObjectType tot = (MappedTransferObjectType) obj;
                if ("OrderItem".equals(tot.getName())) {
                    orderItemTypePsm = tot;
                }
            }
        }

        assertNotNull(itemsRelationPsm, "TransferObjectRelation 'items' should exist");
        assertNotNull(orderItemTypePsm, "MappedTransferObjectType 'OrderItem' should exist");

        // Get their XMI IDs
        XMLResource xmlResource = (XMLResource) resource;
        String itemsRelationId = xmlResource.getID(itemsRelationPsm);
        String orderItemTypeId = xmlResource.getID(orderItemTypePsm);

        log.info("TransferObjectRelation 'items' ID: {}", itemsRelationId);
        log.info("MappedTransferObjectType 'OrderItem' ID: {}", orderItemTypeId);

        // THE KEY ASSERTION: IDs must be different!
        assertNotEquals(itemsRelationId, orderItemTypeId,
                "BUG: TransferObjectRelation and MappedTransferObjectType have the SAME XMI ID!\n" +
                "This happens because ctx.executeParentRule() uses the caller's source context " +
                "instead of the newSource parameter for ID generation.\n" +
                "ID: " + itemsRelationId);

        // Also verify no duplicates exist
        assertTrue(duplicates.isEmpty(),
                "No duplicate XMI IDs should exist. Found " + duplicates.size() + " duplicates: " + duplicates.keySet());
    }
}
