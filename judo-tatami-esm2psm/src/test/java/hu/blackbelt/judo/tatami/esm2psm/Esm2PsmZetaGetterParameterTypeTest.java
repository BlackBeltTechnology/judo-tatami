package hu.blackbelt.judo.tatami.esm2psm;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Psm
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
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
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.psm.derived.ExpressionType;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.judo.tatami.core.workflow.work.TransformationContext;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.TreeMap;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newBooleanTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newNumericTypeBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Zeta esm2psm must carry the query input of every parameterized derived getter into the PSM expression's
 * parameterType (ETL: expressionType.etl {@code t.parameterType = s.input.getPSMTransferObjectTypeEquivalent()}).
 * Without it asm2expression fails with "Unknown symbol: input" (judo-runtime-core-esm-itest ParameterizedQueryTest).
 */
class Esm2PsmZetaGetterParameterTypeTest {

    @Test
    void derivedGettersKeepTheirInputParameterType() throws Exception {
        NumericType integerType = newNumericTypeBuilder().withName("Integer").withPrecision(9).withScale(0).build();
        BooleanType booleanType = newBooleanTypeBuilder().withName("Boolean").build();

        TransferObjectType queryParameter = newTransferObjectTypeBuilder().withName("QueryParameter")
                .withAttributes(newDataMemberBuilder().withName("age").withDataType(integerType)
                        .withMemberType(MemberType.TRANSIENT).build())
                .build();
        TransferObjectType queryParameter2 = newTransferObjectTypeBuilder().withName("QueryParameter2")
                .withGeneralizations(newGeneralizationBuilder().withTarget(queryParameter).build())
                .build();

        DataMember overagePlain = newDataMemberBuilder().withIsQuery(true).withName("overagePlain").withDataType(booleanType)
                .withMemberType(MemberType.DERIVED).withGetterExpression("self.age > input.age").withInput(queryParameter).build();
        DataMember overageInherited = newDataMemberBuilder().withIsQuery(true).withName("overageInherited").withDataType(booleanType)
                .withMemberType(MemberType.DERIVED).withGetterExpression("self.age > input.age").withInput(queryParameter2).build();

        EntityType person = newEntityTypeBuilder().withName("Person")
                .withAttributes(newDataMemberBuilder().withName("age").withDataType(integerType)
                        .withMemberType(MemberType.STORED).build())
                .withAttributes(overagePlain, overageInherited)
                .build();
        person.setMapping(newMappingBuilder().withTarget(person).build());
        OneWayRelationMember olderPeople = newOneWayRelationMemberBuilder().withName("olderPeople").withTarget(person)
                .withLower(0).withUpper(-1).withIsQuery(true).withMemberType(MemberType.DERIVED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .withGetterExpression("M::Person!filter(p | p.age > input.age)").withInput(queryParameter2).build();
        person.getRelations().add(olderPeople);

        EsmModel esmModel = EsmModel.buildEsmModel().build();
        esmModel.addContent(newModelBuilder().withName("M")
                .withElements(integerType, booleanType, queryParameter, queryParameter2, person).build());

        TransformationContext context = new TransformationContext("M");
        context.put(esmModel);
        context.put(Esm2PsmWork.Esm2PsmWorkParameter.esm2PsmWorkParameter().transformationMode(TransformationMode.ZETA).build());
        new Esm2PsmWork(context).execute();
        PsmModel psmModel = context.getByClass(PsmModel.class).orElseThrow();

        Map<String, String> parameterTypeByGetter = new TreeMap<>();
        psmModel.getResourceSet().getAllContents().forEachRemaining(o -> {
            if (o instanceof ExpressionType && ((ExpressionType) o).getExpression().contains("input.")) {
                EObject owner = ((EObject) o).eContainer();
                Object ownerName = owner.eGet(owner.eClass().getEStructuralFeature("name"));
                ExpressionType expression = (ExpressionType) o;
                parameterTypeByGetter.put(String.valueOf(ownerName),
                        expression.getParameterType() == null ? null : expression.getParameterType().getName());
            }
        });

        Map<String, String> expected = new TreeMap<>();
        expected.put("overagePlain", "QueryParameter");
        expected.put("overageInherited", "QueryParameter2");
        expected.put("olderPeople", "QueryParameter2");
        assertEquals(expected, parameterTypeByGetter);
    }
}
