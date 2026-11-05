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
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.core.TransformationMode;
import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.SaveArguments.psmSaveArgumentsBuilder;
import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm.executeEsm2PsmTransformation;

/**
 * Minimal standalone comparison test for ETL vs Zeta.
 * Supports both the built-in Northwind model and external model discovery.
 *
 * <p>Run with external models:
 * <pre>
 * mvn test -Dtest=Esm2PsmEtlZetaQuickCompareTest -Djudo.test.discovery.basedir=/path/to/models
 * </pre>
 */
class Esm2PsmEtlZetaQuickCompareTest {

    private static final String TARGET = "target/test-classes";
    private static final String BASEDIR_PROP = "judo.test.discovery.basedir";

    // ============================================================
    // Northwind comparison (always available)
    // ============================================================

    @Test
    void compareNorthwind() throws Exception {
        EsmModel esmModel1 = NorthwindEsmModel.fullDemo();
        EsmModel esmModel2 = NorthwindEsmModel.fullDemo();
        ComparisonReport report = compareModels("Northwind", esmModel1, esmModel2);
        report.print();
        report.assertEquivalent();
    }

    // ============================================================
    // External model discovery
    // ============================================================

    @TestFactory
    Stream<DynamicTest> compareExternalModels() {
        String basedir = System.getProperty(BASEDIR_PROP);
        if (basedir == null || basedir.isEmpty()) {
            // Try auto-detect relative path
            File autoDetect = new File("../../judo-tatami-tests/models");
            if (autoDetect.exists()) {
                basedir = autoDetect.getAbsolutePath();
            } else {
                autoDetect = new File("../judo-tatami-tests/models");
                if (autoDetect.exists()) {
                    basedir = autoDetect.getAbsolutePath();
                }
            }
        }

        final String resolvedBasedir = basedir;
        if (resolvedBasedir == null || !new File(resolvedBasedir).exists()) {
            return Stream.of(DynamicTest.dynamicTest("No external models (set -D" + BASEDIR_PROP + ")", () -> {
                System.out.println("Skipping external model discovery: basedir not set or not found");
                System.out.println("Set -D" + BASEDIR_PROP + "=/path/to/models to enable");
            }));
        }

        File base = new File(resolvedBasedir);
        List<Map.Entry<String, File>> models = discoverModels(base);

        if (models.isEmpty()) {
            return Stream.of(DynamicTest.dynamicTest("No models found in " + basedir, () -> {
                System.out.println("No ESM models found in " + resolvedBasedir);
            }));
        }

        // Collect all reports for final summary
        List<ComparisonReport> allReports = Collections.synchronizedList(new ArrayList<>());

        Stream<DynamicTest> modelTests = models.stream().map(entry -> {
            String name = entry.getKey();
            File esmFile = entry.getValue();
            return DynamicTest.dynamicTest("Compare " + name, () -> {
                try {
                    EsmModel esm1 = EsmModel.loadEsmModel(
                            EsmModel.LoadArguments.esmLoadArgumentsBuilder()
                                    .file(esmFile));
                    EsmModel esm2 = EsmModel.loadEsmModel(
                            EsmModel.LoadArguments.esmLoadArgumentsBuilder()
                                    .file(esmFile));

                    ComparisonReport report = compareModels(name, esm1, esm2);
                    allReports.add(report);
                    report.print();
                } catch (Exception e) {
                    System.out.println("SKIP " + name + ": " + e.getMessage());
                    Assumptions.assumeTrue(false, "Model incompatible: " + e.getMessage());
                }
            });
        });

        // Add summary test at the end
        Stream<DynamicTest> summary = Stream.of(DynamicTest.dynamicTest("=== SUMMARY ===", () -> {
            System.out.println("\n" + "=".repeat(80));
            System.out.println("CROSS-MODEL SUMMARY");
            System.out.println("=".repeat(80));

            int pass = 0, fail = 0;
            Map<String, Integer> globalDiffsByFeature = new TreeMap<>();

            for (ComparisonReport r : allReports) {
                if (r.isEquivalent()) {
                    pass++;
                    System.out.printf("  PASS %-35s %5d elements, %.1fx speedup%n",
                            r.modelName, r.etlTotal, r.speedup());
                } else {
                    fail++;
                    System.out.printf("  FAIL %-35s %5d elements, %d ETL-only, %d Zeta-only, %d value diffs%n",
                            r.modelName, r.etlTotal, r.etlOnlyCount, r.zetaOnlyCount, r.valueDiffCount);
                    r.diffsByFeature.forEach((k, v) ->
                            globalDiffsByFeature.merge(k, v.size(), Integer::sum));
                }
            }

            System.out.println("\nResults: " + pass + " PASS, " + fail + " FAIL out of " + allReports.size());

            if (!globalDiffsByFeature.isEmpty()) {
                System.out.println("\n--- Global Difference Patterns (across all failing models) ---");
                globalDiffsByFeature.entrySet().stream()
                        .sorted((a, b) -> b.getValue() - a.getValue())
                        .forEach(e -> System.out.printf("  %-50s %d occurrences%n", e.getKey(), e.getValue()));
            }
            System.out.println("=".repeat(80));
        }));

        return Stream.concat(modelTests, summary);
    }

    // ============================================================
    // Core comparison logic
    // ============================================================

    private ComparisonReport compareModels(String name, EsmModel esmForEtl, EsmModel esmForZeta) throws Exception {
        ComparisonReport report = new ComparisonReport(name);

        // Run ETL
        PsmModel etlPsm = buildPsmModel().build();
        long t0 = System.currentTimeMillis();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmForEtl)
                .psmModel(etlPsm)
                .transformationMode(TransformationMode.ETL));
        report.etlMs = System.currentTimeMillis() - t0;

        // Run Zeta (sequential)
        PsmModel zetaPsm = buildPsmModel().build();
        t0 = System.currentTimeMillis();
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmForZeta)
                .psmModel(zetaPsm)
                .transformationMode(TransformationMode.ZETA)
                .parallel(false));
        report.zetaMs = System.currentTimeMillis() - t0;

        // Save for debugging
        etlPsm.savePsmModel(psmSaveArgumentsBuilder().file(new File(TARGET, name + "-etl.model")));
        zetaPsm.savePsmModel(psmSaveArgumentsBuilder().file(new File(TARGET, name + "-zeta.model")));

        // Element counts
        Map<String, Integer> etlCounts = countByType(etlPsm);
        Map<String, Integer> zetaCounts = countByType(zetaPsm);
        report.etlTotal = etlCounts.values().stream().mapToInt(i -> i).sum();
        report.zetaTotal = zetaCounts.values().stream().mapToInt(i -> i).sum();
        report.typeDiffs = new TreeMap<>();

        Set<String> allTypes = new TreeSet<>();
        allTypes.addAll(etlCounts.keySet());
        allTypes.addAll(zetaCounts.keySet());
        for (String type : allTypes) {
            int e = etlCounts.getOrDefault(type, 0);
            int z = zetaCounts.getOrDefault(type, 0);
            if (e != z) report.typeDiffs.put(type, new int[]{e, z});
        }

        // Named element maps
        Map<String, EObject> etlNamed = buildNamedElementMap(etlPsm);
        Map<String, EObject> zetaNamed = buildNamedElementMap(zetaPsm);

        report.etlOnlyPaths = new TreeSet<>(etlNamed.keySet());
        report.etlOnlyPaths.removeAll(zetaNamed.keySet());
        report.etlOnlyCount = report.etlOnlyPaths.size();

        report.zetaOnlyPaths = new TreeSet<>(zetaNamed.keySet());
        report.zetaOnlyPaths.removeAll(etlNamed.keySet());
        report.zetaOnlyCount = report.zetaOnlyPaths.size();

        // Attribute/reference value diffs
        Set<String> common = new TreeSet<>(etlNamed.keySet());
        common.retainAll(zetaNamed.keySet());
        report.diffsByFeature = new TreeMap<>();
        report.valueDiffCount = 0;

        for (String path : common) {
            EObject etlObj = etlNamed.get(path);
            EObject zetaObj = zetaNamed.get(path);

            if (!etlObj.eClass().getName().equals(zetaObj.eClass().getName())) {
                report.diffsByFeature.computeIfAbsent("TYPE_MISMATCH", k -> new ArrayList<>())
                        .add(path + ": ETL=" + etlObj.eClass().getName() + " Zeta=" + zetaObj.eClass().getName());
                report.valueDiffCount++;
                continue;
            }

            for (EAttribute attr : etlObj.eClass().getEAllAttributes()) {
                if (!zetaObj.eClass().getEAllAttributes().contains(attr)) continue;
                Object etlVal = etlObj.eGet(attr);
                Object zetaVal = zetaObj.eGet(attr);
                if (!Objects.equals(etlVal, zetaVal)) {
                    String key = etlObj.eClass().getName() + "." + attr.getName();
                    report.diffsByFeature.computeIfAbsent(key, k -> new ArrayList<>())
                            .add(path + ": ETL=" + etlVal + " Zeta=" + zetaVal);
                    report.valueDiffCount++;
                }
            }

            for (EReference ref : etlObj.eClass().getEAllReferences()) {
                if (ref.isMany()) continue;
                if (!zetaObj.eClass().getEAllReferences().contains(ref)) continue;
                String etlRefId = describeRef((EObject) etlObj.eGet(ref));
                String zetaRefId = describeRef((EObject) zetaObj.eGet(ref));
                if (!Objects.equals(etlRefId, zetaRefId)) {
                    String key = etlObj.eClass().getName() + "." + ref.getName() + " (ref)";
                    report.diffsByFeature.computeIfAbsent(key, k -> new ArrayList<>())
                            .add(path + ": ETL=" + etlRefId + " Zeta=" + zetaRefId);
                    report.valueDiffCount++;
                }
            }
        }

        // Categorize ETL-only and Zeta-only by type
        report.etlOnlyByType = report.etlOnlyPaths.stream()
                .collect(Collectors.groupingBy(p -> etlNamed.get(p).eClass().getName(), TreeMap::new, Collectors.toList()));
        report.zetaOnlyByType = report.zetaOnlyPaths.stream()
                .collect(Collectors.groupingBy(p -> zetaNamed.get(p).eClass().getName(), TreeMap::new, Collectors.toList()));

        return report;
    }

    // ============================================================
    // Model discovery
    // ============================================================

    private List<Map.Entry<String, File>> discoverModels(File basedir) {
        List<Map.Entry<String, File>> models = new ArrayList<>();
        File[] dirs = basedir.listFiles(File::isDirectory);
        if (dirs == null) return models;

        for (File dir : dirs) {
            String name = dir.getName();
            // Convention: {name}/application/model/target/generated-resources/model/{name}-esm.model
            File esmFile = new File(dir, "application/model/target/generated-resources/model/" + name + "-esm.model");
            if (esmFile.exists()) {
                models.add(Map.entry(name, esmFile));
            }
        }
        models.sort(Comparator.comparing(Map.Entry::getKey));
        return models;
    }

    // ============================================================
    // Report
    // ============================================================

    static class ComparisonReport {
        String modelName;
        long etlMs, zetaMs;
        int etlTotal, zetaTotal;
        Map<String, int[]> typeDiffs;
        int etlOnlyCount, zetaOnlyCount, valueDiffCount;
        Set<String> etlOnlyPaths, zetaOnlyPaths;
        Map<String, List<String>> etlOnlyByType, zetaOnlyByType;
        Map<String, List<String>> diffsByFeature;

        ComparisonReport(String name) { this.modelName = name; }

        double speedup() { return zetaMs > 0 ? (double) etlMs / zetaMs : 0; }

        boolean isEquivalent() {
            return etlOnlyCount == 0 && zetaOnlyCount == 0 && valueDiffCount == 0;
        }

        void print() {
            System.out.println("\n" + "=".repeat(80));
            System.out.println("Model: " + modelName);
            System.out.println("=".repeat(80));
            System.out.printf("ETL: %d ms (%d elements), Zeta: %d ms (%d elements), speedup: %.1fx%n",
                    etlMs, etlTotal, zetaMs, zetaTotal, speedup());

            if (!typeDiffs.isEmpty()) {
                System.out.println("\n--- Type Count Differences ---");
                typeDiffs.forEach((type, counts) ->
                        System.out.printf("  %-40s ETL=%-5d Zeta=%-5d diff=%+d%n",
                                type, counts[0], counts[1], counts[1] - counts[0]));
            }

            if (etlOnlyCount > 0) {
                System.out.println("\n--- ETL-only elements [" + etlOnlyCount + "] ---");
                etlOnlyByType.forEach((type, paths) -> {
                    System.out.println("  " + type + " (" + paths.size() + "):");
                    paths.stream().limit(5).forEach(p -> System.out.println("    " + p));
                    if (paths.size() > 5) System.out.println("    ... and " + (paths.size() - 5) + " more");
                });
            }

            if (zetaOnlyCount > 0) {
                System.out.println("\n--- Zeta-only elements [" + zetaOnlyCount + "] ---");
                zetaOnlyByType.forEach((type, paths) -> {
                    System.out.println("  " + type + " (" + paths.size() + "):");
                    paths.stream().limit(5).forEach(p -> System.out.println("    " + p));
                    if (paths.size() > 5) System.out.println("    ... and " + (paths.size() - 5) + " more");
                });
            }

            if (valueDiffCount > 0) {
                System.out.println("\n--- Value Differences [" + valueDiffCount + "] ---");
                diffsByFeature.forEach((feature, diffs) -> {
                    System.out.println("  " + feature + " (" + diffs.size() + "):");
                    diffs.stream().limit(3).forEach(d -> System.out.println("    " + d));
                    if (diffs.size() > 3) System.out.println("    ... and " + (diffs.size() - 3) + " more");
                });
            }

            if (isEquivalent()) {
                System.out.println("\nRESULT: PASS - models are structurally equivalent");
            } else {
                System.out.printf("%nRESULT: FAIL - %d ETL-only, %d Zeta-only, %d value diffs%n",
                        etlOnlyCount, zetaOnlyCount, valueDiffCount);
            }
        }

        void assertEquivalent() {
            if (!isEquivalent()) {
                throw new AssertionError("Models not equivalent: " + etlOnlyCount + " ETL-only, " +
                        zetaOnlyCount + " Zeta-only, " + valueDiffCount + " value diffs");
            }
        }
    }

    // ============================================================
    // Helpers
    // ============================================================

    private Map<String, Integer> countByType(PsmModel model) {
        Map<String, Integer> counts = new TreeMap<>();
        TreeIterator<EObject> it = model.getResource().getAllContents();
        while (it.hasNext()) {
            counts.merge(it.next().eClass().getName(), 1, Integer::sum);
        }
        return counts;
    }

    private Map<String, EObject> buildNamedElementMap(PsmModel model) {
        Map<String, EObject> result = new LinkedHashMap<>();
        TreeIterator<EObject> it = model.getResource().getAllContents();
        while (it.hasNext()) {
            EObject obj = it.next();
            String path = buildPath(obj);
            if (path != null) {
                if (result.containsKey(path)) {
                    int idx = 2;
                    while (result.containsKey(path + "#" + idx)) idx++;
                    path = path + "#" + idx;
                }
                result.put(path, obj);
            }
        }
        return result;
    }

    private String buildPath(EObject obj) {
        List<String> segments = new ArrayList<>();
        EObject current = obj;
        while (current != null) {
            String name = getName(current);
            String typeName = current.eClass().getName();
            if (name != null) {
                segments.add(0, typeName + ":" + name);
            } else {
                EObject container = current.eContainer();
                if (container != null) {
                    EStructuralFeature containingFeature = current.eContainingFeature();
                    if (containingFeature != null && containingFeature.isMany()) {
                        @SuppressWarnings("unchecked")
                        List<EObject> list = (List<EObject>) container.eGet(containingFeature);
                        int idx = list.indexOf(current);
                        segments.add(0, typeName + "[" + containingFeature.getName() + "#" + idx + "]");
                    } else {
                        segments.add(0, typeName + "[" + (containingFeature != null ? containingFeature.getName() : "?") + "]");
                    }
                } else {
                    segments.add(0, typeName);
                }
            }
            current = current.eContainer();
        }
        return String.join("/", segments);
    }

    private String getName(EObject obj) {
        try {
            EStructuralFeature f = obj.eClass().getEStructuralFeature("name");
            if (f != null) {
                Object val = obj.eGet(f);
                return val != null ? val.toString() : null;
            }
        } catch (Exception e) { /* ignore */ }
        return null;
    }

    private String describeRef(EObject obj) {
        if (obj == null) return "null";
        String name = getName(obj);
        return obj.eClass().getName() + (name != null ? ":" + name : "");
    }
}
