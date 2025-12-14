package hu.blackbelt.judo.tatami.common;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EAttribute;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EReference;
import org.eclipse.emf.ecore.EStructuralFeature;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Utility class for comparing EMF models structurally.
 * Used in dual mode to verify that Epsilon and Zeta transformations produce identical output.
 */
public class ModelComparator {
    
    /**
     * Compares two EMF resources for structural equality.
     *
     * @param expected the expected resource (e.g., from Epsilon transformation)
     * @param actual the actual resource (e.g., from Zeta transformation)
     * @return a comparison result containing any differences found
     */
    public ComparisonResult compare(Resource expected, Resource actual) {
        ComparisonResult result = new ComparisonResult();
        
        if (expected == null && actual == null) {
            return result;
        }
        
        if (expected == null) {
            result.addDifference("Expected resource is null but actual is not");
            return result;
        }
        
        if (actual == null) {
            result.addDifference("Actual resource is null but expected is not");
            return result;
        }
        
        compareContents(expected.getContents(), actual.getContents(), "", result);
        
        return result;
    }
    
    /**
     * Compares two lists of EObjects.
     */
    private void compareContents(EList<EObject> expected, EList<EObject> actual, 
                                  String path, ComparisonResult result) {
        if (expected.size() != actual.size()) {
            result.addDifference(String.format(
                "%s: Element count mismatch - expected %d, actual %d",
                path.isEmpty() ? "root" : path, expected.size(), actual.size()));
            return;
        }
        
        // Build index by ID or type for matching
        Map<String, EObject> expectedById = indexByIdOrUri(expected);
        Map<String, EObject> actualById = indexByIdOrUri(actual);
        
        Set<String> allKeys = new HashSet<>();
        allKeys.addAll(expectedById.keySet());
        allKeys.addAll(actualById.keySet());
        
        for (String key : allKeys) {
            EObject expectedObj = expectedById.get(key);
            EObject actualObj = actualById.get(key);
            
            String elementPath = path.isEmpty() ? key : path + "/" + key;
            
            if (expectedObj == null) {
                result.addDifference(String.format(
                    "%s: Extra element in actual (not in expected)", elementPath));
                continue;
            }
            
            if (actualObj == null) {
                result.addDifference(String.format(
                    "%s: Missing element in actual (present in expected)", elementPath));
                continue;
            }
            
            compareObjects(expectedObj, actualObj, elementPath, result);
        }
    }
    
    /**
     * Compares two EObjects for structural equality.
     */
    private void compareObjects(EObject expected, EObject actual, 
                                String path, ComparisonResult result) {
        // Check type equality
        if (!expected.eClass().equals(actual.eClass())) {
            result.addDifference(String.format(
                "%s: Type mismatch - expected %s, actual %s",
                path, expected.eClass().getName(), actual.eClass().getName()));
            return;
        }
        
        // Compare attributes
        for (EAttribute attr : expected.eClass().getEAllAttributes()) {
            if (attr.isDerived() || attr.isTransient()) {
                continue;
            }
            
            Object expectedValue = expected.eGet(attr);
            Object actualValue = actual.eGet(attr);
            
            if (!Objects.equals(expectedValue, actualValue)) {
                result.addDifference(String.format(
                    "%s.%s: Value mismatch - expected '%s', actual '%s'",
                    path, attr.getName(), expectedValue, actualValue));
            }
        }
        
        // Compare containment references (recursively)
        for (EReference ref : expected.eClass().getEAllContainments()) {
            if (ref.isDerived() || ref.isTransient()) {
                continue;
            }
            
            Object expectedValue = expected.eGet(ref);
            Object actualValue = actual.eGet(ref);
            
            String refPath = path + "." + ref.getName();
            
            if (ref.isMany()) {
                @SuppressWarnings("unchecked")
                EList<EObject> expectedList = (EList<EObject>) expectedValue;
                @SuppressWarnings("unchecked")
                EList<EObject> actualList = (EList<EObject>) actualValue;
                
                compareContents(expectedList, actualList, refPath, result);
            } else {
                EObject expectedObj = (EObject) expectedValue;
                EObject actualObj = (EObject) actualValue;
                
                if (expectedObj == null && actualObj == null) {
                    continue;
                }
                
                if (expectedObj == null) {
                    result.addDifference(String.format(
                        "%s: Expected null but got object", refPath));
                    continue;
                }
                
                if (actualObj == null) {
                    result.addDifference(String.format(
                        "%s: Expected object but got null", refPath));
                    continue;
                }
                
                compareObjects(expectedObj, actualObj, refPath, result);
            }
        }
        
        // Compare non-containment references by target ID
        for (EReference ref : expected.eClass().getEAllReferences()) {
            if (ref.isContainment() || ref.isDerived() || ref.isTransient()) {
                continue;
            }
            
            Object expectedValue = expected.eGet(ref);
            Object actualValue = actual.eGet(ref);
            
            String refPath = path + "." + ref.getName();
            
            if (ref.isMany()) {
                @SuppressWarnings("unchecked")
                EList<EObject> expectedList = (EList<EObject>) expectedValue;
                @SuppressWarnings("unchecked")
                EList<EObject> actualList = (EList<EObject>) actualValue;
                
                Set<String> expectedIds = getIds(expectedList);
                Set<String> actualIds = getIds(actualList);
                
                if (!expectedIds.equals(actualIds)) {
                    result.addDifference(String.format(
                        "%s: Reference targets mismatch - expected %s, actual %s",
                        refPath, expectedIds, actualIds));
                }
            } else {
                String expectedId = getId((EObject) expectedValue);
                String actualId = getId((EObject) actualValue);
                
                if (!Objects.equals(expectedId, actualId)) {
                    result.addDifference(String.format(
                        "%s: Reference target mismatch - expected '%s', actual '%s'",
                        refPath, expectedId, actualId));
                }
            }
        }
    }
    
    /**
     * Creates an index of EObjects by their ID or URI fragment.
     */
    private Map<String, EObject> indexByIdOrUri(Collection<EObject> objects) {
        Map<String, EObject> index = new HashMap<>();
        int counter = 0;
        
        for (EObject obj : objects) {
            String key = getId(obj);
            if (key == null || key.isEmpty()) {
                key = obj.eClass().getName() + "_" + counter++;
            }
            index.put(key, obj);
        }
        
        return index;
    }
    
    /**
     * Gets the ID of an EObject using XMI ID or name attribute.
     */
    private String getId(EObject obj) {
        if (obj == null) {
            return null;
        }
        
        // Try to get XMI ID
        String id = EcoreUtil.getID(obj);
        if (id != null && !id.isEmpty()) {
            return id;
        }
        
        // Try to get 'id' attribute
        EStructuralFeature idFeature = obj.eClass().getEStructuralFeature("id");
        if (idFeature instanceof EAttribute) {
            Object value = obj.eGet(idFeature);
            if (value != null) {
                return value.toString();
            }
        }
        
        // Try to get 'name' attribute
        EStructuralFeature nameFeature = obj.eClass().getEStructuralFeature("name");
        if (nameFeature instanceof EAttribute) {
            Object value = obj.eGet(nameFeature);
            if (value != null) {
                return obj.eClass().getName() + ":" + value.toString();
            }
        }
        
        // Fallback to URI fragment
        if (obj.eResource() != null) {
            return obj.eResource().getURIFragment(obj);
        }
        
        return null;
    }
    
    /**
     * Gets the IDs of a collection of EObjects.
     */
    private Set<String> getIds(Collection<EObject> objects) {
        Set<String> ids = new HashSet<>();
        for (EObject obj : objects) {
            String id = getId(obj);
            if (id != null) {
                ids.add(id);
            }
        }
        return ids;
    }
    
    /**
     * Result of a model comparison containing all differences found.
     */
    public static class ComparisonResult {
        private final List<String> differences = new ArrayList<>();
        
        /**
         * Adds a difference to the result.
         */
        public void addDifference(String difference) {
            differences.add(difference);
        }
        
        /**
         * Returns all differences found.
         */
        public List<String> getDifferences() {
            return new ArrayList<>(differences);
        }
        
        /**
         * Returns true if no differences were found.
         */
        public boolean isEqual() {
            return differences.isEmpty();
        }
        
        /**
         * Returns the number of differences found.
         */
        public int getDifferenceCount() {
            return differences.size();
        }
        
        /**
         * Returns a formatted report of all differences.
         */
        public String getReport() {
            if (differences.isEmpty()) {
                return "Models are structurally equal";
            }
            
            StringBuilder sb = new StringBuilder();
            sb.append("Found ").append(differences.size()).append(" difference(s):\n");
            for (int i = 0; i < differences.size(); i++) {
                sb.append("  ").append(i + 1).append(". ").append(differences.get(i)).append("\n");
            }
            return sb.toString();
        }
        
        @Override
        public String toString() {
            return getReport();
        }
    }
}
