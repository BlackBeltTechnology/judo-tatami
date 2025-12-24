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

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import hu.blackbelt.judo.tatami.common.ModelComparator;
import hu.blackbelt.judo.tatami.common.TransformationMode;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;

import static hu.blackbelt.judo.meta.psm.runtime.PsmModel.buildPsmModel;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.Esm2PsmParameter.esm2PsmParameter;
import static hu.blackbelt.judo.tatami.esm2psm.Esm2Psm.executeEsm2PsmTransformation;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.blackbelt.model.northwind.esm.NorthwindEsmModel;

/**
 * Equivalence test that verifies EPSILON and ZETA transformations produce identical output.
 * 
 * This test runs the ESM to PSM transformation with both engines and compares
 * the resulting PSM models to ensure they are structurally equivalent.
 * 
 * NOTE: Currently ZETA transformation falls back to EPSILON, so the models will
 * be identical. Once actual ZETA implementation is available, this test will
 * verify that the new implementation produces correct results.
 */
@Slf4j
public class Esm2PsmEquivalenceTest {

    private final ModelComparator comparator = new ModelComparator();

    @Test
    void testEpsilonAndZetaProduceEquivalentOutput() throws Exception {
        log.info("");
        log.info("================================================================================");
        log.info("ESM to PSM Transformation Equivalence Test");
        log.info("================================================================================");
        log.info("Model: Northwind Demo");
        log.info("Comparing EPSILON (ETL) vs ZETA transformation output");
        log.info("--------------------------------------------------------------------------------");

        // Run EPSILON transformation
        log.info("Running EPSILON (ETL) transformation...");
        EsmModel esmModelForEpsilon = NorthwindEsmModel.fullDemo();
        PsmModel epsilonPsmModel = buildPsmModel().build();
        
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModelForEpsilon)
                .psmModel(epsilonPsmModel)
                .transformationMode(TransformationMode.EPSILON)
                .createTrace(false));
        
        log.info("  EPSILON transformation completed");

        // Run ZETA transformation
        log.info("Running ZETA transformation...");
        EsmModel esmModelForZeta = NorthwindEsmModel.fullDemo();
        PsmModel zetaPsmModel = buildPsmModel().build();
        
        executeEsm2PsmTransformation(esm2PsmParameter()
                .esmModel(esmModelForZeta)
                .psmModel(zetaPsmModel)
                .transformationMode(TransformationMode.ZETA)
                .createTrace(false));
        
        log.info("  ZETA transformation completed");

        // Debug: Print model contents
        log.info("");

        // Debug Product operations
        log.info("EPSILON Product operations:");
        epsilonPsmModel.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (obj instanceof hu.blackbelt.judo.meta.psm.service.TransferObjectType) {
                hu.blackbelt.judo.meta.psm.service.TransferObjectType to = (hu.blackbelt.judo.meta.psm.service.TransferObjectType) obj;
                if ("Product".equals(to.getName())) {
                    log.info("  Operations ({}):", to.getOperations().size());
                    for (hu.blackbelt.judo.meta.psm.service.TransferOperation op : to.getOperations()) {
                        String opName = op instanceof hu.blackbelt.judo.meta.psm.service.BoundTransferOperation
                            ? ((hu.blackbelt.judo.meta.psm.service.BoundTransferOperation) op).getName()
                            : op instanceof hu.blackbelt.judo.meta.psm.service.UnboundOperation
                                ? ((hu.blackbelt.judo.meta.psm.service.UnboundOperation) op).getName()
                                : "?";
                        log.info("    - {} ({})", opName, op.getClass().getSimpleName());
                    }
                }
            }
        });
        log.info("ZETA Product operations:");
        zetaPsmModel.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (obj instanceof hu.blackbelt.judo.meta.psm.service.TransferObjectType) {
                hu.blackbelt.judo.meta.psm.service.TransferObjectType to = (hu.blackbelt.judo.meta.psm.service.TransferObjectType) obj;
                if ("Product".equals(to.getName())) {
                    log.info("  Operations ({}):", to.getOperations().size());
                    for (hu.blackbelt.judo.meta.psm.service.TransferOperation op : to.getOperations()) {
                        String opName = op instanceof hu.blackbelt.judo.meta.psm.service.BoundTransferOperation
                            ? ((hu.blackbelt.judo.meta.psm.service.BoundTransferOperation) op).getName()
                            : op instanceof hu.blackbelt.judo.meta.psm.service.UnboundOperation
                                ? ((hu.blackbelt.judo.meta.psm.service.UnboundOperation) op).getName()
                                : "?";
                        log.info("    - {} ({})", opName, op.getClass().getSimpleName());
                    }
                }
            }
        });

        // Debug: Check ESM TransferObjectTypes in services package
        log.info("ESM TransferObjectTypes in services package:");
        esmModelForEpsilon.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (obj instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                hu.blackbelt.judo.meta.esm.structure.TransferObjectType to =
                    (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) obj;
                if (to.eContainer() instanceof hu.blackbelt.judo.meta.esm.namespace.Package) {
                    hu.blackbelt.judo.meta.esm.namespace.Package pkg =
                        (hu.blackbelt.judo.meta.esm.namespace.Package) to.eContainer();
                    if ("services".equals(pkg.getName())) {
                        log.info("    - {} (mapping={}, entity={}, type={})", to.getName(),
                            to.getMapping() != null,
                            to instanceof hu.blackbelt.judo.meta.esm.structure.EntityType,
                            to.getClass().getSimpleName());
                    }
                }
            }
        });

        // Debug _extension elements
        log.info("EPSILON _extension elements:");
        epsilonPsmModel.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (obj instanceof hu.blackbelt.judo.meta.psm.namespace.Package) {
                hu.blackbelt.judo.meta.psm.namespace.Package pkg = (hu.blackbelt.judo.meta.psm.namespace.Package) obj;
                if ("_extension".equals(pkg.getName()) && pkg.eContainer() instanceof hu.blackbelt.judo.meta.psm.namespace.Model) {
                    for (hu.blackbelt.judo.meta.psm.namespace.NamespaceElement elem : pkg.getElements()) {
                        log.info("    - {} ({})", elem.getName(), elem.getClass().getSimpleName());
                    }
                }
            }
        });
        log.info("ZETA _extension elements:");
        zetaPsmModel.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (obj instanceof hu.blackbelt.judo.meta.psm.namespace.Package) {
                hu.blackbelt.judo.meta.psm.namespace.Package pkg = (hu.blackbelt.judo.meta.psm.namespace.Package) obj;
                if ("_extension".equals(pkg.getName()) && pkg.eContainer() instanceof hu.blackbelt.judo.meta.psm.namespace.Model) {
                    for (hu.blackbelt.judo.meta.psm.namespace.NamespaceElement elem : pkg.getElements()) {
                        log.info("    - {} ({})", elem.getName(), elem.getClass().getSimpleName());
                    }
                }
            }
        });

        // Debug services elements
        log.info("EPSILON services elements:");
        epsilonPsmModel.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (obj instanceof hu.blackbelt.judo.meta.psm.namespace.Package) {
                hu.blackbelt.judo.meta.psm.namespace.Package pkg = (hu.blackbelt.judo.meta.psm.namespace.Package) obj;
                if ("services".equals(pkg.getName()) && pkg.eContainer() instanceof hu.blackbelt.judo.meta.psm.namespace.Model) {
                    for (hu.blackbelt.judo.meta.psm.namespace.NamespaceElement elem : pkg.getElements()) {
                        log.info("    - {} ({})", elem.getName(), elem.getClass().getSimpleName());
                    }
                }
            }
        });
        log.info("ZETA services elements:");
        zetaPsmModel.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (obj instanceof hu.blackbelt.judo.meta.psm.namespace.Package) {
                hu.blackbelt.judo.meta.psm.namespace.Package pkg = (hu.blackbelt.judo.meta.psm.namespace.Package) obj;
                if ("services".equals(pkg.getName()) && pkg.eContainer() instanceof hu.blackbelt.judo.meta.psm.namespace.Model) {
                    for (hu.blackbelt.judo.meta.psm.namespace.NamespaceElement elem : pkg.getElements()) {
                        log.info("    - {} ({})", elem.getName(), elem.getClass().getSimpleName());
                    }
                }
            }
        });

        // Debug _extension/entities elements - use lists to find duplicates
        java.util.List<String> epsilonEntitiesList = new java.util.ArrayList<>();
        java.util.List<String> zetaEntitiesList = new java.util.ArrayList<>();

        epsilonPsmModel.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (obj instanceof hu.blackbelt.judo.meta.psm.namespace.Package) {
                hu.blackbelt.judo.meta.psm.namespace.Package pkg = (hu.blackbelt.judo.meta.psm.namespace.Package) obj;
                if ("entities".equals(pkg.getName()) && pkg.eContainer() instanceof hu.blackbelt.judo.meta.psm.namespace.Package) {
                    hu.blackbelt.judo.meta.psm.namespace.Package parentPkg = (hu.blackbelt.judo.meta.psm.namespace.Package) pkg.eContainer();
                    if ("_extension".equals(parentPkg.getName())) {
                        for (hu.blackbelt.judo.meta.psm.namespace.NamespaceElement elem : pkg.getElements()) {
                            epsilonEntitiesList.add(elem.getName() + " (" + elem.getClass().getSimpleName() + ")");
                        }
                    }
                }
            }
        });

        zetaPsmModel.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (obj instanceof hu.blackbelt.judo.meta.psm.namespace.Package) {
                hu.blackbelt.judo.meta.psm.namespace.Package pkg = (hu.blackbelt.judo.meta.psm.namespace.Package) obj;
                if ("entities".equals(pkg.getName()) && pkg.eContainer() instanceof hu.blackbelt.judo.meta.psm.namespace.Package) {
                    hu.blackbelt.judo.meta.psm.namespace.Package parentPkg = (hu.blackbelt.judo.meta.psm.namespace.Package) pkg.eContainer();
                    if ("_extension".equals(parentPkg.getName())) {
                        for (hu.blackbelt.judo.meta.psm.namespace.NamespaceElement elem : pkg.getElements()) {
                            zetaEntitiesList.add(elem.getName() + " (" + elem.getClass().getSimpleName() + ")");
                        }
                    }
                }
            }
        });

        log.info("_extension/entities elements comparison:");
        log.info("  EPSILON count: {}", epsilonEntitiesList.size());
        log.info("  ZETA count: {}", zetaEntitiesList.size());

        // Find duplicates in ZETA
        java.util.Map<String, Long> zetaCountMap = zetaEntitiesList.stream()
                .collect(java.util.stream.Collectors.groupingBy(s -> s, java.util.stream.Collectors.counting()));
        java.util.Map<String, Long> epsilonCountMap = epsilonEntitiesList.stream()
                .collect(java.util.stream.Collectors.groupingBy(s -> s, java.util.stream.Collectors.counting()));

        log.info("  Duplicates in ZETA (count > 1):");
        zetaCountMap.entrySet().stream()
                .filter(e -> e.getValue() > 1)
                .forEach(e -> log.info("    - {} (count: {})", e.getKey(), e.getValue()));

        log.info("  Count mismatches (EPSILON vs ZETA):");
        java.util.Set<String> allNames = new java.util.TreeSet<>();
        allNames.addAll(zetaCountMap.keySet());
        allNames.addAll(epsilonCountMap.keySet());
        for (String name : allNames) {
            long epsilonCount = epsilonCountMap.getOrDefault(name, 0L);
            long zetaCount = zetaCountMap.getOrDefault(name, 0L);
            if (epsilonCount != zetaCount) {
                log.info("    - {}: EPSILON={}, ZETA={}", name, epsilonCount, zetaCount);
            }
        }

        log.info("EPSILON Model contents:");
        if (!epsilonPsmModel.getResource().getContents().isEmpty()) {
            org.eclipse.emf.ecore.EObject epsilonRoot = epsilonPsmModel.getResource().getContents().get(0);
            if (epsilonRoot instanceof hu.blackbelt.judo.meta.psm.namespace.Model) {
                hu.blackbelt.judo.meta.psm.namespace.Model epsilonModel = (hu.blackbelt.judo.meta.psm.namespace.Model) epsilonRoot;
                log.info("  Model: {}", epsilonModel.getName());
                log.info("  Elements ({}):", epsilonModel.getElements().size());
                for (hu.blackbelt.judo.meta.psm.namespace.NamespaceElement elem : epsilonModel.getElements()) {
                    log.info("    - {} ({})", elem.getName(), elem.getClass().getSimpleName());
                }
                log.info("  Packages ({}):", epsilonModel.getPackages().size());
                for (hu.blackbelt.judo.meta.psm.namespace.Package pkg : epsilonModel.getPackages()) {
                    log.info("    - {} (elements: {})", pkg.getName(), pkg.getElements().size());
                }
            }
        }
        log.info("");
        log.info("ZETA Model contents:");
        if (!zetaPsmModel.getResource().getContents().isEmpty()) {
            org.eclipse.emf.ecore.EObject zetaRoot = zetaPsmModel.getResource().getContents().get(0);
            if (zetaRoot instanceof hu.blackbelt.judo.meta.psm.namespace.Model) {
                hu.blackbelt.judo.meta.psm.namespace.Model zetaModel = (hu.blackbelt.judo.meta.psm.namespace.Model) zetaRoot;
                log.info("  Model: {}", zetaModel.getName());
                log.info("  Elements ({}):", zetaModel.getElements().size());
                for (hu.blackbelt.judo.meta.psm.namespace.NamespaceElement elem : zetaModel.getElements()) {
                    log.info("    - {} ({})", elem.getName(), elem.getClass().getSimpleName());
                }
                log.info("  Packages ({}):", zetaModel.getPackages().size());
                for (hu.blackbelt.judo.meta.psm.namespace.Package pkg : zetaModel.getPackages()) {
                    log.info("    - {} (elements: {})", pkg.getName(), pkg.getElements().size());
                }
            }
        }

        // Debug: Show operations for OrderInfo and InternationalOrderInfo
        log.info("");
        log.info("Operations comparison for OrderInfo and InternationalOrderInfo:");
        java.util.Map<String, java.util.List<String>> epsilonOps = new java.util.TreeMap<>();
        java.util.Map<String, java.util.List<String>> zetaOps = new java.util.TreeMap<>();

        epsilonPsmModel.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (obj instanceof hu.blackbelt.judo.meta.psm.service.TransferObjectType) {
                hu.blackbelt.judo.meta.psm.service.TransferObjectType to = (hu.blackbelt.judo.meta.psm.service.TransferObjectType) obj;
                if ("OrderInfo".equals(to.getName()) || "InternationalOrderInfo".equals(to.getName())) {
                    java.util.List<String> ops = new java.util.ArrayList<>();
                    for (hu.blackbelt.judo.meta.psm.service.TransferOperation op : to.getOperations()) {
                        ops.add(op.getName());
                    }
                    java.util.Collections.sort(ops);
                    epsilonOps.put(to.getName(), ops);
                }
            }
        });

        zetaPsmModel.getResourceSet().getAllContents().forEachRemaining(obj -> {
            if (obj instanceof hu.blackbelt.judo.meta.psm.service.TransferObjectType) {
                hu.blackbelt.judo.meta.psm.service.TransferObjectType to = (hu.blackbelt.judo.meta.psm.service.TransferObjectType) obj;
                if ("OrderInfo".equals(to.getName()) || "InternationalOrderInfo".equals(to.getName())) {
                    java.util.List<String> ops = new java.util.ArrayList<>();
                    for (hu.blackbelt.judo.meta.psm.service.TransferOperation op : to.getOperations()) {
                        ops.add(op.getName());
                    }
                    java.util.Collections.sort(ops);
                    zetaOps.put(to.getName(), ops);
                }
            }
        });

        for (String toName : epsilonOps.keySet()) {
            log.info("  {} EPSILON operations ({}):", toName, epsilonOps.get(toName).size());
            java.util.Set<String> epsilonOpSet = new java.util.HashSet<>(epsilonOps.get(toName));
            java.util.Set<String> zetaOpSet = new java.util.HashSet<>(zetaOps.getOrDefault(toName, java.util.Collections.emptyList()));

            // Find missing in ZETA
            java.util.Set<String> missingInZeta = new java.util.TreeSet<>(epsilonOpSet);
            missingInZeta.removeAll(zetaOpSet);
            if (!missingInZeta.isEmpty()) {
                log.info("    Missing in ZETA: {}", missingInZeta);
            }

            // Find extra in ZETA
            java.util.Set<String> extraInZeta = new java.util.TreeSet<>(zetaOpSet);
            extraInZeta.removeAll(epsilonOpSet);
            if (!extraInZeta.isEmpty()) {
                log.info("    Extra in ZETA: {}", extraInZeta);
            }
        }

        // Compare the results
        log.info("");
        log.info("Comparing transformation outputs...");

        ModelComparator.ComparisonResult result = comparator.compare(
                epsilonPsmModel.getResource(),
                zetaPsmModel.getResource());

        if (result.isEqual()) {
            log.info("  Result: Models are EQUIVALENT");
            log.info("");
            log.info("================================================================================");
            log.info("SUCCESS: EPSILON and ZETA transformations produce identical output");
            log.info("================================================================================");
        } else {
            log.warn("  Result: Models have DIFFERENCES");
            log.warn("");
            log.warn("Differences found:");
            for (String diff : result.getDifferences()) {
                log.warn("  - {}", diff);
            }
            log.warn("");
            log.warn("================================================================================");
            log.warn("WARNING: EPSILON and ZETA transformations produce different output");
            log.warn("================================================================================");
        }

        // Assert equivalence
        assertTrue(result.isEqual(), 
                "EPSILON and ZETA transformations should produce equivalent output.\n" + result.getReport());
    }

}
