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
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * JNG-6431: the Zeta ESM → PSM output must be byte-identical between runs on the same input.
 *
 * <p>The former run-to-run reordering came from hash-ordered iteration over model objects inside the engine
 * (identity hashes). It reproduces reliably only across JVM processes — repeated runs in one JVM happened to
 * agree — so the main check transforms the same ESM bytes in separate JVMs ({@link #main}) and compares the
 * serialized PSM. Without the canonical order this differed on Northwind (824 lines) and rackinspect (3330).</p>
 */
class Esm2PsmZetaDeterminismTest {

    @Test
    void northwindOutputIsIdenticalAcrossJvms(@TempDir Path dir) throws Exception {
        ByteArrayOutputStream esmBytes = new ByteArrayOutputStream();
        // fullDemo() assigns fresh ids on each call: serialize once so every run sees the same input.
        NorthwindEsmModel.fullDemo().saveEsmModel(esmSaveArgumentsBuilder().validateModel(false).outputStream(esmBytes));
        Path esm = Files.write(dir.resolve("northwind-esm.model"), esmBytes.toByteArray());
        assertIdenticalAcrossJvms(esm, dir);
    }

    /** Large real model (sibling checkout, skipped when absent). */
    @Test
    void rackinspectOutputIsIdenticalAcrossJvms(@TempDir Path dir) throws Exception {
        File model = new File("../../../../rackinspect/model/rackinspect.model");
        Assumptions.assumeTrue(model.isFile(), "rackinspect sibling checkout not present: " + model.getAbsolutePath());
        assertIdenticalAcrossJvms(model.toPath(), dir);
    }

    @Test
    void northwindSequentialAndParallelRequestAgreeWithoutPositionalIds() throws Exception {
        ByteArrayOutputStream esmBytes = new ByteArrayOutputStream();
        NorthwindEsmModel.fullDemo().saveEsmModel(esmSaveArgumentsBuilder().validateModel(false).outputStream(esmBytes));
        byte[] esm = esmBytes.toByteArray();
        assertEquals(transform(esm, false), transform(esm, true), "parallel request differs from the sequential output");
    }

    @Test
    void positionalIdDetection() {
        assertTrue(Esm2PsmZeta.isPositionalId("(esm/_a1)/EntityType/Operations/23"));
        assertTrue(Esm2PsmZeta.isPositionalId("(esm/_a1)/InPlaceUnboundOperation/Faults/0/Cardinality"));
        assertFalse(Esm2PsmZeta.isPositionalId("(esm/_a1)/ExportOperationForRelation/Input/Cardinality"));
        assertFalse(Esm2PsmZeta.isPositionalId("(esm/_a1)/BoundTransferOperationInDefaultTransferObjectType/Fault/f1"));
        // digits inside the source id are not a position
        assertFalse(Esm2PsmZeta.isPositionalId("(esm/_Ab12/34)/EntityType"));
    }

    private static void assertIdenticalAcrossJvms(Path esm, Path dir) throws Exception {
        String first = transformInNewJvm(esm, dir.resolve("psm-1.model"));
        String second = transformInNewJvm(esm, dir.resolve("psm-2.model"));
        assertTrue(first.equals(second), "PSM output differs between two JVM runs on the same ESM input ("
                + first.lines().count() + " lines)");
    }

    private static String transformInNewJvm(Path esm, Path psm) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process process = new ProcessBuilder(java, "-Xmx4g", "-cp", System.getProperty("java.class.path"),
                Esm2PsmZetaDeterminismTest.class.getName(), esm.toString(), psm.toString())
                .redirectErrorStream(true)
                .redirectOutput(psm.resolveSibling(psm.getFileName() + ".log").toFile())
                .start();
        assertTrue(process.waitFor(10, TimeUnit.MINUTES), "transformation JVM timed out");
        assertEquals(0, process.exitValue(), "transformation JVM failed, see " + psm + ".log");
        return Files.readString(psm, StandardCharsets.UTF_8);
    }

    /**
     * Forked-JVM entry point: {@code <esm-file> <psm-file>}. Transforms (sequential request) and saves the PSM;
     * fails when any XMI id was derived from a containment position.
     */
    public static void main(String[] args) throws Exception {
        String psm = transform(Files.readAllBytes(Path.of(args[0])), false);
        Files.writeString(Path.of(args[1]), psm, StandardCharsets.UTF_8);
    }

    /** Serialized PSM model; also asserts that no XMI id was derived from a containment position. */
    private static String transform(byte[] input, boolean parallel) throws Exception {
        EsmModel esm = EsmModel.loadEsmModel(esmLoadArgumentsBuilder().inputStream(new ByteArrayInputStream(input)));
        PsmModel psm = PsmModel.buildPsmModel().build();
        Esm2PsmZeta zeta = new Esm2PsmZeta();
        zeta.execute(Esm2PsmZeta.Esm2PsmZetaParameter.esm2PsmZetaParameter()
                .esmModel(esm).psmModel(psm).parallel(parallel).build());

        List<String> positional = zeta.getLastPositionalIds();
        if (!positional.isEmpty()) {
            throw new AssertionError(positional.size() + " XMI ids derived from containment positions, e.g. "
                    + positional.subList(0, Math.min(5, positional.size())));
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        psm.savePsmModel(PsmModel.SaveArguments.psmSaveArgumentsBuilder().validateModel(false).outputStream(out));
        return out.toString(StandardCharsets.UTF_8);
    }
}
