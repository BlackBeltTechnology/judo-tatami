package hu.blackbelt.judo.tatami.esm2psm;

import hu.blackbelt.judo.meta.psm.runtime.PsmModel;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.xmi.XMLResource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;

import java.io.File;
import java.util.*;

@EnabledIf("modelsExist")
class XmiIdAnalysisTest {

    static boolean modelsExist() {
        return new File("target/test-classes/rackinspect-etl-psm.model").exists() &&
               new File("target/test-classes/rackinspect-zeta-psm.model").exists();
    }

    @Test
    void analyzeXmiIds() throws Exception {
        PsmModel etlModel = PsmModel.loadPsmModel(
            PsmModel.LoadArguments.psmLoadArgumentsBuilder()
                .file(new File("target/test-classes/rackinspect-etl-psm.model"))
                .build());

        PsmModel zetaModel = PsmModel.loadPsmModel(
            PsmModel.LoadArguments.psmLoadArgumentsBuilder()
                .file(new File("target/test-classes/rackinspect-zeta-psm.model"))
                .build());

        Map<String, String> etlIds = getXmiIds(etlModel.getResource());
        Map<String, String> zetaIds = getXmiIds(zetaModel.getResource());

        System.out.println("=== XMI ID Analysis ===");
        System.out.println("ETL XMI IDs: " + etlIds.size());
        System.out.println("Zeta XMI IDs: " + zetaIds.size());

        long etlNulls = etlIds.keySet().stream().filter(k -> k == null).count();
        long zetaNulls = zetaIds.keySet().stream().filter(k -> k == null).count();
        System.out.println("ETL null IDs: " + etlNulls);
        System.out.println("Zeta null IDs: " + zetaNulls);

        // Find missing IDs (in ETL but not Zeta)
        Set<String> missing = new HashSet<>(etlIds.keySet());
        missing.removeAll(zetaIds.keySet());
        missing.remove(null);

        // Find extra IDs (in Zeta but not ETL)
        Set<String> extra = new HashSet<>(zetaIds.keySet());
        extra.removeAll(etlIds.keySet());
        extra.remove(null);

        System.out.println("\n=== Missing in Zeta: " + missing.size() + " ===");
        missing.stream().sorted().limit(30).forEach(id ->
            System.out.println("  " + id + " -> " + etlIds.get(id)));
        if (missing.size() > 30) {
            System.out.println("  ... and " + (missing.size() - 30) + " more");
        }

        System.out.println("\n=== Extra in Zeta: " + extra.size() + " ===");
        extra.stream().sorted().limit(30).forEach(id ->
            System.out.println("  " + id + " -> " + zetaIds.get(id)));
        if (extra.size() > 30) {
            System.out.println("  ... and " + (extra.size() - 30) + " more");
        }

        // Check for type mismatches on matching IDs
        System.out.println("\n=== Type Mismatches ===");
        int mismatches = 0;
        for (String id : etlIds.keySet()) {
            if (id != null && zetaIds.containsKey(id)) {
                String etlType = etlIds.get(id);
                String zetaType = zetaIds.get(id);
                if (!etlType.equals(zetaType)) {
                    if (mismatches < 20) {
                        System.out.println("  " + id + ": ETL=" + etlType + " Zeta=" + zetaType);
                    }
                    mismatches++;
                }
            }
        }
        System.out.println("Total type mismatches: " + mismatches);
    }

    private Map<String, String> getXmiIds(Resource resource) {
        Map<String, String> ids = new LinkedHashMap<>();
        if (resource instanceof XMLResource) {
            XMLResource xmi = (XMLResource) resource;
            Iterator<EObject> iter = resource.getAllContents();
            while (iter.hasNext()) {
                EObject obj = iter.next();
                String id = xmi.getID(obj);
                ids.put(id, obj.eClass().getName());
            }
        }
        return ids;
    }
}
