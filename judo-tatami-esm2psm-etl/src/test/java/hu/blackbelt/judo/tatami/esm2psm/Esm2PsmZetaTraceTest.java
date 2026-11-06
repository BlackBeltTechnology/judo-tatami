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
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.emf.ecore.EObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.executeEsm2PsmTransformation;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for Zeta trace loading/saving in Esm2PsmTransformationTrace.
 * Verifies dual-format (JSON/XMI) trace support.
 */
@Slf4j
public class Esm2PsmZetaTraceTest {

    private static final String TEST = "test";

    private EsmModel esmModel;
    private PsmModel psmModel;

    @BeforeEach
    void setUp() throws Exception {
        esmModel = buildEsmModel().build();
        psmModel = buildPsmModel().build();

        // Create a simple model with a string type
        StringType stringType = newStringTypeBuilder()
                .withName("String")
                .withMaxLength(255)
                .build();

        Model model = newModelBuilder()
                .withName("TestModel")
                .withElements(stringType)
                .build();

        esmModel.addContent(model);
    }

    private Esm2PsmTransformationTrace executeZetaTransformation() throws Exception {
        return executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(psmModel)
                .transformationMode(TransformationMode.ZETA)
                .createTrace(true));
    }

    private Esm2PsmTransformationTrace executeEtlTransformation() throws Exception {
        return executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(psmModel)
                .transformationMode(TransformationMode.ETL)
                .createTrace(true));
    }

    // --- Task 1.1: JSON (Zeta) trace loading ---

    @Test
    void testLoadJsonZetaTrace() throws Exception {
        Esm2PsmTransformationTrace trace = executeZetaTransformation();

        // Save as JSON
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        trace.save(baos);
        byte[] jsonBytes = baos.toByteArray();
        assertTrue(jsonBytes.length > 0, "Saved JSON should not be empty");

        // Load from JSON using the same models (element IDs must match)
        Esm2PsmTransformationTrace loaded = Esm2PsmTransformationTrace.fromModelsAndTrace(
                TEST, esmModel, psmModel, new ByteArrayInputStream(jsonBytes));

        assertTrue(loaded.isZetaTrace(), "Loaded trace should be a Zeta trace");
        assertFalse(loaded.getTransformationTrace().isEmpty(),
                "getTransformationTrace() should return non-empty map for loaded Zeta trace");
    }

    // --- Task 1.2: XMI (ETL) trace loading ---

    @Test
    void testLoadXmiEtlTrace() throws Exception {
        Esm2PsmTransformationTrace trace = executeEtlTransformation();

        // Save as XMI
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        trace.save(baos);
        byte[] xmiBytes = baos.toByteArray();
        assertTrue(xmiBytes.length > 0, "Saved XMI should not be empty");

        // Load from XMI using the same models (XMI IDs must match)
        Esm2PsmTransformationTrace loaded = Esm2PsmTransformationTrace.fromModelsAndTrace(
                TEST, esmModel, psmModel, new ByteArrayInputStream(xmiBytes));

        assertFalse(loaded.isZetaTrace(), "Loaded trace should NOT be a Zeta trace");
        assertFalse(loaded.getTransformationTrace().isEmpty(),
                "getTransformationTrace() should return non-empty map for loaded ETL trace");
    }

    // --- Task 1.3: Empty stream loading ---

    @Test
    void testLoadEmptyStream() throws Exception {
        // Execute transformation to have valid models
        executeZetaTransformation();

        Esm2PsmTransformationTrace loaded = Esm2PsmTransformationTrace.fromModelsAndTrace(
                TEST, esmModel, psmModel, new ByteArrayInputStream(new byte[0]));

        assertFalse(loaded.isZetaTrace(), "Empty stream should not be a Zeta trace");
        assertTrue(loaded.getTransformationTrace().isEmpty(),
                "getTransformationTrace() should return empty map for empty stream");
    }

    // --- Task 1.4: Zeta trace save outputs JSON ---

    @Test
    void testSaveZetaTraceOutputsJson() throws Exception {
        Esm2PsmTransformationTrace trace = executeZetaTransformation();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        trace.save(baos);

        String output = baos.toString("UTF-8");
        assertTrue(output.trim().startsWith("{"), "Zeta trace save should output JSON (starts with '{')");
        assertTrue(output.contains("traceEntries"), "JSON should contain 'traceEntries' field");
        assertTrue(output.contains("ruleName"), "JSON should contain 'ruleName' field");
    }

    // --- Task 1.5: ETL trace save outputs XMI ---

    @Test
    void testSaveEtlTraceOutputsXmi() throws Exception {
        Esm2PsmTransformationTrace trace = executeEtlTransformation();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        trace.save(baos);

        String output = baos.toString("UTF-8");
        assertTrue(output.trim().startsWith("<?xml") || output.trim().startsWith("<"),
                "ETL trace save should output XMI (starts with '<')");
    }

    // --- Task 1.6: JSON save-load round-trip ---

    @Test
    void testJsonSaveLoadRoundTrip() throws Exception {
        Esm2PsmTransformationTrace trace = executeZetaTransformation();

        // Save to JSON
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        trace.save(baos);
        byte[] jsonBytes = baos.toByteArray();

        // Load back
        Esm2PsmTransformationTrace loaded = Esm2PsmTransformationTrace.fromModelsAndTrace(
                TEST, esmModel, psmModel, new ByteArrayInputStream(jsonBytes));

        assertTrue(loaded.isZetaTrace(), "Round-tripped trace should be a Zeta trace");

        // Compare trace sizes
        Map<EObject, List<EObject>> originalMap = trace.getTransformationTrace();
        Map<EObject, List<EObject>> loadedMap = loaded.getTransformationTrace();
        assertEquals(originalMap.size(), loadedMap.size(),
                "Round-tripped trace should have same number of source entries");
    }

    // --- Task 3.3: Zeta transformation with createTrace=true produces non-empty trace ---

    @Test
    void testZetaTransformationProducesTrace() throws Exception {
        Esm2PsmTransformationTrace trace = executeZetaTransformation();

        assertTrue(trace.isZetaTrace(), "Zeta transformation with createTrace=true should produce Zeta trace");
        assertFalse(trace.getTransformationTrace().isEmpty(),
                "Zeta transformation trace should not be empty");
    }

    @Test
    void testZetaTransformationWithTraceDisabled() throws Exception {
        Esm2PsmTransformationTrace trace = executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModel)
                .psmModel(psmModel)
                .transformationMode(TransformationMode.ZETA)
                .createTrace(false));

        assertTrue(trace.getTransformationTrace().isEmpty(),
                "Zeta transformation with createTrace=false should have empty trace");
    }
}
