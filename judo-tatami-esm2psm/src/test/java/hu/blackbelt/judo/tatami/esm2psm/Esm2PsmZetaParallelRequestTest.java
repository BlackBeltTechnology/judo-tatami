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
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.resource.Resource;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.LoadArguments.esmLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.SaveArguments.esmSaveArgumentsBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A parallel Zeta esm2psm request must produce the sequential result. The parallel rule path races in the
 * Zeta ElementResolutionCache: on rackinspect it lost containment adds (a QueryCustomizerType referenced 10
 * times but absent from the PSM, so the saved model failed to load). esm2psm therefore runs sequentially,
 * as esm2ui and the judo-tatami-base Zeta stages do. See change: split-etl-artifacts.
 */
class Esm2PsmZetaParallelRequestTest {

    @Test
    void parallelRequestRunsSequentially() {
        assertFalse(Esm2PsmZeta.effectiveParallel(true));
        assertFalse(Esm2PsmZeta.effectiveParallel(false));
    }

    @Test
    void parallelRequestGivesTheSequentialResultOnNorthwind() throws Exception {
        ByteArrayOutputStream esmBytes = new ByteArrayOutputStream();
        // fullDemo() assigns fresh ids on each call: serialize once so every run sees the same input.
        NorthwindEsmModel.fullDemo().saveEsmModel(esmSaveArgumentsBuilder().validateModel(false).outputStream(esmBytes));
        assertParallelRequestMatchesSequential(esmBytes.toByteArray());
    }

    /** The race reproduces on rackinspect (sibling checkout, skipped when absent). */
    @Test
    void parallelRequestGivesTheSequentialResultOnRackinspect() throws Exception {
        File model = new File("../../../../rackinspect/model/rackinspect.model");
        Assumptions.assumeTrue(model.isFile(), "rackinspect sibling checkout not present: " + model.getAbsolutePath());
        assertParallelRequestMatchesSequential(Files.readAllBytes(model.toPath()));
    }

    private static void assertParallelRequestMatchesSequential(byte[] input) throws Exception {
        Map<String, Long> sequential = transform(input, false);
        for (int i = 0; i < 3; i++) {
            assertEquals(sequential, transform(input, true), "parallel request run " + i);
        }
    }

    /** Element multiset (class + XMI id); fails when a cross-reference points outside the PSM resource. */
    private static Map<String, Long> transform(byte[] input, boolean parallel) throws Exception {
        EsmModel esm = EsmModel.loadEsmModel(esmLoadArgumentsBuilder().inputStream(new ByteArrayInputStream(input)));
        PsmModel psm = PsmModel.buildPsmModel().build();
        Esm2PsmZeta.executeEsm2PsmTransformation(Esm2PsmZeta.Esm2PsmZetaParameter.esm2PsmZetaParameter()
                .esmModel(esm).psmModel(psm).parallel(parallel).build());
        Resource resource = psm.getResource();
        Map<String, Long> ids = new TreeMap<>();
        List<String> dangling = new ArrayList<>();
        ids.put("roots=" + resource.getContents().size(), 1L);
        for (var it = resource.getAllContents(); it.hasNext(); ) {
            EObject o = it.next();
            ids.merge(o.eClass().getName() + ":" + resource.getURIFragment(o), 1L, Long::sum);
            for (EReference ref : o.eClass().getEAllReferences()) {
                if (ref.isContainment() || ref.isContainer() || ref.isDerived() || ref.isTransient()) {
                    continue;
                }
                Object value = o.eGet(ref, false);
                for (Object t : value instanceof List<?> list ? list : value == null ? List.of() : List.of(value)) {
                    if (t instanceof EObject target && target.eResource() == null) {
                        dangling.add(resource.getURIFragment(o) + "." + ref.getName());
                    }
                }
            }
        }
        assertTrue(dangling.isEmpty(), (parallel ? "parallel" : "sequential") + " run: references to uncontained elements: "
                + dangling.subList(0, Math.min(10, dangling.size())));
        return ids;
    }
}
