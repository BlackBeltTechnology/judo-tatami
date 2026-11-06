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
import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.type.*;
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
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.calculateEsmValidationScriptURI;
import static hu.blackbelt.judo.meta.esm.runtime.EsmEpsilonValidator.validateEsm;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.calculatePsmValidationScriptURI;
import static hu.blackbelt.judo.meta.psm.PsmEpsilonValidator.validatePsm;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.SaveArguments.psmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.executeEsm2PsmTransformation;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
public class EsmType2PsmTypeTest {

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

    @ParameterizedTest(name = "testCreateXMLType with {0} mode")
    @MethodSource("transformationModes")
    void testCreateXMLType(TransformationMode mode) throws Exception {
        testName = "CreateXMLType";

        XMLType xmlType = newXMLTypeBuilder().withName("xml").withXmlNamespace("namespace").withXmlElement("element").build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(xmlType)
                .build();

        esmModel.addContent(model);
        transform(mode);

        final Optional<hu.blackbelt.judo.meta.psm.type.XMLType> psmXmlType = allPsm(hu.blackbelt.judo.meta.psm.type.XMLType.class)
                .findAny();
        final Optional<hu.blackbelt.judo.meta.psm.namespace.Model> psmModel = allPsm(hu.blackbelt.judo.meta.psm.namespace.Model.class)
                .findAny();

        assertTrue(psmXmlType.isPresent());
        assertThat(psmModel.get().getName(), IsEqual.equalTo(psmXmlType.get().getNamespace().getName()));
        assertThat(psmXmlType.get().getName(), IsEqual.equalTo(xmlType.getName()));
        assertThat(psmXmlType.get().getXmlNamespace(), IsEqual.equalTo(xmlType.getXmlNamespace()));
        assertThat(psmXmlType.get().getXmlElement(), IsEqual.equalTo(xmlType.getXmlElement()));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateCustomType with {0} mode")
    @MethodSource("transformationModes")
    void testCreateCustomType(TransformationMode mode) throws Exception {
        testName = "CreateCustomType";

        CustomType custom = newCustomTypeBuilder().withName("custom").build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(custom)
                .build();

        esmModel.addContent(model);
        transform(mode);

        final Optional<hu.blackbelt.judo.meta.psm.type.CustomType> psmCustomType = allPsm(hu.blackbelt.judo.meta.psm.type.CustomType.class)
                .findAny();
        final Optional<hu.blackbelt.judo.meta.psm.namespace.Model> psmModel = allPsm(hu.blackbelt.judo.meta.psm.namespace.Model.class)
                .findAny();

        assertTrue(psmCustomType.isPresent());
        assertThat(psmModel.get().getName(), IsEqual.equalTo(psmCustomType.get().getNamespace().getName()));
        assertThat(psmCustomType.get().getName(), IsEqual.equalTo(custom.getName()));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreatePasswordType with {0} mode")
    @MethodSource("transformationModes")
    void testCreatePasswordType(TransformationMode mode) throws Exception {
        testName = "CreatePasswordType";

        PasswordType password = newPasswordTypeBuilder().withName("password").build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(password)
                .build();

        esmModel.addContent(model);
        transform(mode);

        final Optional<hu.blackbelt.judo.meta.psm.type.PasswordType> psmPasswordType = allPsm(hu.blackbelt.judo.meta.psm.type.PasswordType.class)
                .findAny();
        final Optional<hu.blackbelt.judo.meta.psm.namespace.Model> psmModel = allPsm(hu.blackbelt.judo.meta.psm.namespace.Model.class)
                .findAny();

        assertTrue(psmPasswordType.isPresent());
        assertThat(psmModel.get().getName(), IsEqual.equalTo(psmPasswordType.get().getNamespace().getName()));
        assertThat(psmPasswordType.get().getName(), IsEqual.equalTo(password.getName()));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateStringType with {0} mode")
    @MethodSource("transformationModes")
    void testCreateStringType(TransformationMode mode) throws Exception {
        testName = "CreateStringType";

        StringType string = newStringTypeBuilder().withName("string")
                .withMaxLength(256)
                .withRegExp(".*")
                .build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(string)
                .build();

        esmModel.addContent(model);
        transform(mode);

        final Optional<hu.blackbelt.judo.meta.psm.type.StringType> psmStringType = allPsm(hu.blackbelt.judo.meta.psm.type.StringType.class)
                .findAny();
        final Optional<hu.blackbelt.judo.meta.psm.namespace.Model> psmModel = allPsm(hu.blackbelt.judo.meta.psm.namespace.Model.class)
                .findAny();

        assertTrue(psmStringType.isPresent());
        assertThat(psmModel.get().getName(), IsEqual.equalTo(psmStringType.get().getNamespace().getName()));
        assertThat(psmStringType.get().getName(), IsEqual.equalTo(string.getName()));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateNumericType with {0} mode")
    @MethodSource("transformationModes")
    void testCreateNumericType(TransformationMode mode) throws Exception {
        testName = "CreateNumericType";

        NumericType numeric = newNumericTypeBuilder().withName("numeric")
                .withPrecision(2)
                .withScale(1)
                .build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(numeric)
                .build();

        esmModel.addContent(model);
        transform(mode);

        final Optional<hu.blackbelt.judo.meta.psm.type.NumericType> psmNumericType = allPsm(hu.blackbelt.judo.meta.psm.type.NumericType.class)
                .findAny();
        final Optional<hu.blackbelt.judo.meta.psm.namespace.Model> psmModel = allPsm(hu.blackbelt.judo.meta.psm.namespace.Model.class)
                .findAny();

        assertTrue(psmNumericType.isPresent());
        assertThat(psmModel.get().getName(), IsEqual.equalTo(psmNumericType.get().getNamespace().getName()));
        assertThat(psmNumericType.get().getName(), IsEqual.equalTo(numeric.getName()));
        assertThat(psmNumericType.get().getPrecision(), IsEqual.equalTo(numeric.getPrecision()));
        assertThat(psmNumericType.get().getScale(), IsEqual.equalTo(numeric.getScale()));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateBooleanType with {0} mode")
    @MethodSource("transformationModes")
    void testCreateBooleanType(TransformationMode mode) throws Exception {
        testName = "CreateBooleanType";

        BooleanType booleanType = newBooleanTypeBuilder().withName("boolean").build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(booleanType)
                .build();

        esmModel.addContent(model);
        transform(mode);

        final Optional<hu.blackbelt.judo.meta.psm.type.BooleanType> psmBooleanType = allPsm(hu.blackbelt.judo.meta.psm.type.BooleanType.class)
                .findAny();
        final Optional<hu.blackbelt.judo.meta.psm.namespace.Model> psmModel = allPsm(hu.blackbelt.judo.meta.psm.namespace.Model.class)
                .findAny();

        assertTrue(psmBooleanType.isPresent());
        assertThat(psmModel.get().getName(), IsEqual.equalTo(psmBooleanType.get().getNamespace().getName()));
        assertThat(psmBooleanType.get().getName(), IsEqual.equalTo(booleanType.getName()));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateDateType with {0} mode")
    @MethodSource("transformationModes")
    void testCreateDateType(TransformationMode mode) throws Exception {
        testName = "CreateDateType";

        DateType dateType = newDateTypeBuilder().withName("date").build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(dateType)
                .build();

        esmModel.addContent(model);
        transform(mode);

        final Optional<hu.blackbelt.judo.meta.psm.type.DateType> psmDateType = allPsm(hu.blackbelt.judo.meta.psm.type.DateType.class)
                .findAny();
        final Optional<hu.blackbelt.judo.meta.psm.namespace.Model> psmModel = allPsm(hu.blackbelt.judo.meta.psm.namespace.Model.class)
                .findAny();

        assertTrue(psmDateType.isPresent());
        assertThat(psmModel.get().getName(), IsEqual.equalTo(psmDateType.get().getNamespace().getName()));
        assertThat(psmDateType.get().getName(), IsEqual.equalTo(dateType.getName()));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateTimestampType with {0} mode")
    @MethodSource("transformationModes")
    void testCreateTimestampType(TransformationMode mode) throws Exception {
        testName = "CreateTimestampType";

        TimestampType timestamp = newTimestampTypeBuilder().withName("timestamp").withBaseUnit(DurationType.HOUR)
                .build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(timestamp)
                .build();

        esmModel.addContent(model);
        transform(mode);

        final Optional<hu.blackbelt.judo.meta.psm.type.TimestampType> psmTimestampType = allPsm(hu.blackbelt.judo.meta.psm.type.TimestampType.class)
                .findAny();
        final Optional<hu.blackbelt.judo.meta.psm.namespace.Model> psmModel = allPsm(hu.blackbelt.judo.meta.psm.namespace.Model.class)
                .findAny();

        assertTrue(psmTimestampType.isPresent());
        assertThat(psmModel.get().getName(), IsEqual.equalTo(psmTimestampType.get().getNamespace().getName()));
        assertThat(psmTimestampType.get().getName(), IsEqual.equalTo(timestamp.getName()));
        assertThat(psmTimestampType.get().getBaseUnit(), IsEqual.equalTo(hu.blackbelt.judo.meta.psm.measure.DurationType.HOUR));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateTimeType with {0} mode")
    @MethodSource("transformationModes")
    void testCreateTimeType(TransformationMode mode) throws Exception {
        testName = "CreateTimeType";

        TimeType time = newTimeTypeBuilder().withName("time").withBaseUnit(DurationType.SECOND)
                .build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(time)
                .build();

        esmModel.addContent(model);
        transform(mode);

        final Optional<hu.blackbelt.judo.meta.psm.type.TimeType> psmTimeType = allPsm(hu.blackbelt.judo.meta.psm.type.TimeType.class)
                .findAny();
        final Optional<hu.blackbelt.judo.meta.psm.namespace.Model> psmModel = allPsm(hu.blackbelt.judo.meta.psm.namespace.Model.class)
                .findAny();

        assertTrue(psmTimeType.isPresent());
        assertThat(psmModel.get().getName(), IsEqual.equalTo(psmTimeType.get().getNamespace().getName()));
        assertThat(psmTimeType.get().getName(), IsEqual.equalTo(time.getName()));
        assertThat(psmTimeType.get().getBaseUnit(), IsEqual.equalTo(hu.blackbelt.judo.meta.psm.measure.DurationType.SECOND));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateEnumerationType with {0} mode")
    @MethodSource("transformationModes")
    void testCreateEnumerationType(TransformationMode mode) throws Exception {
        testName = "CreateEnumerationType";

        EnumerationType enumeration = newEnumerationTypeBuilder().withName("enum")
                .withMembers(ImmutableList.of(
                        newEnumerationMemberBuilder().withName("m1").withOrdinal(1).build(),
                        newEnumerationMemberBuilder().withName("m2").withOrdinal(2).build()
                        ))
                .build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(enumeration)
                .build();

        esmModel.addContent(model);
        transform(mode);

        final Optional<hu.blackbelt.judo.meta.psm.type.EnumerationType> psmEnumType = allPsm(hu.blackbelt.judo.meta.psm.type.EnumerationType.class)
                .findAny();
        final Optional<hu.blackbelt.judo.meta.psm.namespace.Model> psmModel = allPsm(hu.blackbelt.judo.meta.psm.namespace.Model.class)
                .findAny();

        assertTrue(psmEnumType.isPresent());
        assertThat(psmModel.get().getName(), IsEqual.equalTo(psmEnumType.get().getNamespace().getName()));
        assertThat(psmEnumType.get().getName(), IsEqual.equalTo(enumeration.getName()));

        tearDown(testName, mode);
    }

    @ParameterizedTest(name = "testCreateEnumerationMember with {0} mode")
    @MethodSource("transformationModes")
    void testCreateEnumerationMember(TransformationMode mode) throws Exception {
        testName = "CreateEnumerationMember";

        EnumerationType enumeration = newEnumerationTypeBuilder().withName("enum")
                .withMembers(ImmutableList.of(
                        newEnumerationMemberBuilder().withName("m1").withOrdinal(1).build(),
                        newEnumerationMemberBuilder().withName("m2").withOrdinal(2).build()
                        ))
                .build();

        final Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(enumeration)
                .build();

        esmModel.addContent(model);
        transform(mode);

        final Optional<hu.blackbelt.judo.meta.psm.type.EnumerationType> psmEnumType = allPsm(hu.blackbelt.judo.meta.psm.type.EnumerationType.class)
                .findAny();

        assertTrue(psmEnumType.isPresent());
        assertThat(psmEnumType.get().getMembers().size(), IsEqual.equalTo(enumeration.getMembers().size()));
        assertThat(psmEnumType.get().getMembers().get(0).getName(), IsEqual.equalTo(enumeration.getMembers().get(0).getName()));
        assertThat(psmEnumType.get().getMembers().get(1).getName(), IsEqual.equalTo(enumeration.getMembers().get(1).getName()));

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
