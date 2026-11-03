package hu.blackbelt.judo.tatami.esm2psm.performance;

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

import com.google.common.collect.ImmutableList;
import hu.blackbelt.judo.meta.esm.measure.DurationType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;

import java.util.*;

import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.*;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.*;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;

/**
 * Generates realistic ESM test models with characteristics similar to production models.
 * Based on analysis of production-scale models (RackInspect characteristics).
 *
 * <p>This generator creates models programmatically without referencing any external
 * model files, ensuring reproducibility and self-containment of tests.
 *
 * <p>Default model statistics (production-like):
 * <ul>
 *   <li>72 entities</li>
 *   <li>~1,063 attributes (~15 per entity)</li>
 *   <li>~398 relations (~5-6 per entity)</li>
 *   <li>150 transfer objects</li>
 *   <li>950 bound operations</li>
 *   <li>~290 unbound operations</li>
 *   <li>17 enumerations</li>
 *   <li>18 packages</li>
 * </ul>
 */
public class RealisticModelGenerator {

    // RackInspect-derived constants (production model characteristics)
    private static final int DEFAULT_ENTITY_COUNT = 72;
    private static final int DEFAULT_ATTRIBUTES_PER_ENTITY = 15;
    private static final int DEFAULT_RELATIONS_PER_ENTITY = 5;
    private static final int DEFAULT_TRANSFER_OBJECT_COUNT = 150;
    private static final int DEFAULT_BOUND_OPERATIONS = 950;
    private static final int DEFAULT_UNBOUND_OPERATIONS = 290;
    private static final int DEFAULT_ENUMERATION_COUNT = 17;
    private static final int DEFAULT_PACKAGE_COUNT = 18;
    private static final int DEFAULT_MEMBERS_PER_ENUM = 5;

    // Total elements in default model (~4000)
    private static final int DEFAULT_TOTAL_ELEMENTS = DEFAULT_ENTITY_COUNT +
            (DEFAULT_ENTITY_COUNT * DEFAULT_ATTRIBUTES_PER_ENTITY) +
            (DEFAULT_ENTITY_COUNT * DEFAULT_RELATIONS_PER_ENTITY) +
            DEFAULT_TRANSFER_OBJECT_COUNT +
            DEFAULT_BOUND_OPERATIONS +
            DEFAULT_UNBOUND_OPERATIONS +
            DEFAULT_ENUMERATION_COUNT +
            DEFAULT_PACKAGE_COUNT;

    private final Random random;
    private final int entityCount;
    private final int attributesPerEntity;
    private final int relationsPerEntity;
    private final int transferObjectCount;
    private final int boundOperationCount;
    private final int unboundOperationCount;
    private final int enumerationCount;
    private final int packageCount;

    // Shared types for the model
    private StringType stringType;
    private NumericType numericType;
    private BooleanType booleanType;
    private DateType dateType;
    private TimestampType timestampType;
    private List<EnumerationType> enumerationTypes;

    // Generated entities and transfer objects (for relation targets)
    private List<EntityType> entities;
    private List<TransferObjectType> transferObjects;
    private List<Package> packages;

    /**
     * Creates a generator with default production-like characteristics and random seed.
     */
    public RealisticModelGenerator() {
        this(System.currentTimeMillis());
    }

    /**
     * Creates a generator with default production-like characteristics and specified seed.
     *
     * @param seed the random seed for reproducible generation
     */
    public RealisticModelGenerator(long seed) {
        this(seed, DEFAULT_ENTITY_COUNT, DEFAULT_ATTRIBUTES_PER_ENTITY, DEFAULT_RELATIONS_PER_ENTITY,
                DEFAULT_TRANSFER_OBJECT_COUNT, DEFAULT_BOUND_OPERATIONS, DEFAULT_UNBOUND_OPERATIONS,
                DEFAULT_ENUMERATION_COUNT, DEFAULT_PACKAGE_COUNT);
    }

    /**
     * Creates a generator with fully customized parameters.
     */
    public RealisticModelGenerator(long seed, int entityCount, int attributesPerEntity,
            int relationsPerEntity, int transferObjectCount, int boundOperationCount,
            int unboundOperationCount, int enumerationCount, int packageCount) {
        this.random = new Random(seed);
        this.entityCount = entityCount;
        this.attributesPerEntity = attributesPerEntity;
        this.relationsPerEntity = relationsPerEntity;
        this.transferObjectCount = transferObjectCount;
        this.boundOperationCount = boundOperationCount;
        this.unboundOperationCount = unboundOperationCount;
        this.enumerationCount = enumerationCount;
        this.packageCount = packageCount;
        this.entities = new ArrayList<>();
        this.transferObjects = new ArrayList<>();
        this.packages = new ArrayList<>();
        this.enumerationTypes = new ArrayList<>();
    }

    /**
     * Creates a generator scaled to produce approximately the target element count
     * while maintaining realistic proportions.
     *
     * @param targetElementCount the target total number of model elements
     * @return a generator configured for the scaled model
     */
    public static RealisticModelGenerator scaled(int targetElementCount) {
        return scaled(targetElementCount, System.currentTimeMillis());
    }

    /**
     * Creates a generator scaled to produce approximately the target element count
     * with a specific seed for reproducibility.
     *
     * @param targetElementCount the target total number of model elements
     * @param seed the random seed for reproducible generation
     * @return a generator configured for the scaled model
     */
    public static RealisticModelGenerator scaled(int targetElementCount, long seed) {
        double scale = (double) targetElementCount / DEFAULT_TOTAL_ELEMENTS;

        int entityCount = Math.max(1, (int) (DEFAULT_ENTITY_COUNT * scale));
        int transferObjectCount = Math.max(1, (int) (DEFAULT_TRANSFER_OBJECT_COUNT * scale));
        int boundOperationCount = Math.max(1, (int) (DEFAULT_BOUND_OPERATIONS * scale));
        int unboundOperationCount = Math.max(1, (int) (DEFAULT_UNBOUND_OPERATIONS * scale));
        int enumerationCount = Math.max(1, (int) (DEFAULT_ENUMERATION_COUNT * scale));
        int packageCount = Math.max(1, (int) (DEFAULT_PACKAGE_COUNT * scale));

        return new RealisticModelGenerator(seed, entityCount, DEFAULT_ATTRIBUTES_PER_ENTITY,
                DEFAULT_RELATIONS_PER_ENTITY, transferObjectCount, boundOperationCount,
                unboundOperationCount, enumerationCount, packageCount);
    }

    /**
     * Generates an ESM model with production-like characteristics.
     *
     * @return a valid ESM model
     * @throws Exception if model creation fails
     */
    public EsmModel generate() throws Exception {
        EsmModel esmModel = buildEsmModel().build();

        // Create shared types
        createSharedTypes();

        // Create packages
        createPackages();

        // Create enumerations
        createEnumerations();

        // Create entity types with attributes
        createEntities();

        // Create relations between entities
        createRelations();

        // Create transfer objects
        createTransferObjects();

        // Create operations
        createOperations();

        // Build the model structure
        Model model = buildModel();
        esmModel.addContent(model);

        return esmModel;
    }

    /**
     * Returns statistics about the generated model.
     *
     * @return a map of element types to counts
     */
    public Map<String, Integer> getModelStatistics() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("packages", packageCount);
        stats.put("entities", entityCount);
        stats.put("attributes", entityCount * attributesPerEntity);
        stats.put("relations", entityCount * relationsPerEntity);
        stats.put("transferObjects", transferObjectCount);
        stats.put("boundOperations", boundOperationCount);
        stats.put("unboundOperations", unboundOperationCount);
        stats.put("enumerations", enumerationCount);
        stats.put("totalElements", calculateTotalElements());
        return stats;
    }

    private int calculateTotalElements() {
        return packageCount + entityCount +
                (entityCount * attributesPerEntity) +
                (entityCount * relationsPerEntity) +
                transferObjectCount + boundOperationCount +
                unboundOperationCount + enumerationCount;
    }

    private void createSharedTypes() {
        stringType = newStringTypeBuilder()
                .withName("String")
                .withMaxLength(256)
                .build();

        numericType = newNumericTypeBuilder()
                .withName("Numeric")
                .withPrecision(18)
                .withScale(4)
                .build();

        booleanType = newBooleanTypeBuilder()
                .withName("Boolean")
                .build();

        dateType = newDateTypeBuilder()
                .withName("Date")
                .build();

        timestampType = newTimestampTypeBuilder()
                .withName("Timestamp")
                .withBaseUnit(DurationType.MILLISECOND)
                .build();
    }

    private void createPackages() {
        for (int i = 0; i < packageCount; i++) {
            Package pkg = newPackageBuilder()
                    .withName("package" + i)
                    .build();
            packages.add(pkg);
        }
    }

    private void createEnumerations() {
        for (int i = 0; i < enumerationCount; i++) {
            List<EnumerationMember> members = new ArrayList<>();
            for (int j = 0; j < DEFAULT_MEMBERS_PER_ENUM; j++) {
                EnumerationMember member = newEnumerationMemberBuilder()
                        .withName("MEMBER_" + j)
                        .withOrdinal(j)
                        .build();
                members.add(member);
            }

            EnumerationType enumType = newEnumerationTypeBuilder()
                    .withName("Enum" + i)
                    .withMembers(members)
                    .build();
            enumerationTypes.add(enumType);
        }
    }

    private void createEntities() {
        // First pass: create all entities
        for (int i = 0; i < entityCount; i++) {
            EntityType entity = newEntityTypeBuilder()
                    .withName("Entity" + i)
                    .withAbstract_(i < entityCount / 10) // ~10% abstract
                    .build();

            // Self-mapping for stored entities
            entity.setMapping(newMappingBuilder()
                    .withTarget(entity)
                    .build());

            entities.add(entity);
        }

        // Second pass: add inheritance (some entities extend others)
        for (int i = entityCount / 2; i < entityCount; i++) {
            EntityType entity = entities.get(i);
            // Pick a random parent from first half
            int parentIndex = random.nextInt(entityCount / 2);
            EntityType parent = entities.get(parentIndex);

            Generalization generalization = newGeneralizationBuilder()
                    .withTarget(parent)
                    .build();
            entity.getGeneralizations().add(generalization);
        }

        // Third pass: add attributes
        for (EntityType entity : entities) {
            createAttributesForEntity(entity);
        }
    }

    private void createAttributesForEntity(EntityType entity) {
        for (int i = 0; i < attributesPerEntity; i++) {
            Primitive primitiveType = selectRandomPrimitiveType();

            DataMember attribute = newDataMemberBuilder()
                    .withName("attr" + i)
                    .withMemberType(MemberType.STORED)
                    .withRequired(random.nextBoolean())
                    .withIdentifier(i == 0) // First attribute is identifier
                    .withDataType(primitiveType)
                    .build();
            attribute.setBinding(attribute);

            entity.getAttributes().add(attribute);
        }
    }

    private Primitive selectRandomPrimitiveType() {
        int choice = random.nextInt(10);
        switch (choice) {
            case 0:
            case 1:
            case 2:
            case 3:
                return stringType;  // 40% string
            case 4:
            case 5:
                return numericType; // 20% numeric
            case 6:
            case 7:
                return booleanType; // 20% boolean
            case 8:
                return dateType;    // 10% date
            case 9:
                return timestampType; // 10% timestamp
            default:
                return stringType;
        }
    }

    private void createRelations() {
        for (EntityType entity : entities) {
            for (int i = 0; i < relationsPerEntity; i++) {
                // Pick a random target entity
                EntityType target = entities.get(random.nextInt(entities.size()));

                RelationKind kind = random.nextBoolean() ?
                        RelationKind.ASSOCIATION : RelationKind.AGGREGATION;

                int upper = random.nextBoolean() ? 1 : -1; // 1 or unbounded

                OneWayRelationMember relation = newOneWayRelationMemberBuilder()
                        .withName("rel" + i + "To" + target.getName())
                        .withMemberType(MemberType.STORED)
                        .withRelationKind(kind)
                        .withTarget(target)
                        .withLower(0)
                        .withUpper(upper)
                        .build();
                relation.setBinding(relation);

                entity.getRelations().add(relation);
            }
        }
    }

    private void createTransferObjects() {
        int mappedCount = transferObjectCount * 2 / 3; // ~67% mapped

        for (int i = 0; i < transferObjectCount; i++) {
            TransferObjectType to;

            if (i < mappedCount && !entities.isEmpty()) {
                // Mapped transfer object
                EntityType mappedEntity = entities.get(i % entities.size());
                to = newTransferObjectTypeBuilder()
                        .withName("Transfer" + i)
                        .withMapping(newMappingBuilder()
                                .withTarget(mappedEntity)
                                .build())
                        .build();

                // Add some transfer attributes
                for (int j = 0; j < 5; j++) {
                    DataMember attr = newDataMemberBuilder()
                            .withName("toAttr" + j)
                            .withMemberType(MemberType.TRANSIENT)
                            .withDataType(stringType)
                            .build();
                    to.getAttributes().add(attr);
                }
            } else {
                // Unmapped transfer object
                to = newTransferObjectTypeBuilder()
                        .withName("UnmappedTransfer" + i)
                        .build();

                // Add attributes
                for (int j = 0; j < 3; j++) {
                    DataMember attr = newDataMemberBuilder()
                            .withName("unmappedAttr" + j)
                            .withMemberType(MemberType.TRANSIENT)
                            .withDataType(stringType)
                            .build();
                    to.getAttributes().add(attr);
                }
            }

            transferObjects.add(to);
        }

        // Add some transfer object relations
        for (TransferObjectType to : transferObjects) {
            if (random.nextBoolean() && !transferObjects.isEmpty()) {
                TransferObjectType target = transferObjects.get(random.nextInt(transferObjects.size()));
                OneWayRelationMember relation = newOneWayRelationMemberBuilder()
                        .withName("toRel" + target.getName())
                        .withMemberType(MemberType.TRANSIENT)
                        .withTarget(target)
                        .withLower(0)
                        .withUpper(1)
                        .build();
                to.getRelations().add(relation);
            }
        }
    }

    private void createOperations() {
        // Distribute bound operations across mapped transfer objects only
        // (INSTANCE operations require the container TransferObjectType to have a mapping)
        List<TransferObjectType> mappedTOs = transferObjects.stream()
                .filter(to -> to.getMapping() != null && to.getMapping().getTarget() != null)
                .collect(java.util.stream.Collectors.toList());

        if (mappedTOs.isEmpty()) {
            return; // No mapped transfer objects to add operations to
        }

        int opsPerTransferObject = boundOperationCount / mappedTOs.size();
        int remainingBoundOps = boundOperationCount;

        for (TransferObjectType to : mappedTOs) {
            int opsForThis = Math.min(opsPerTransferObject +
                    (random.nextInt(3) - 1), remainingBoundOps);

            for (int i = 0; i < opsForThis && remainingBoundOps > 0; i++) {
                // Create a simple instance operation (bound to transfer object)
                // Use mapped TOs for input/output parameters as well
                TransferObjectType inputType = mappedTOs.get(
                        random.nextInt(mappedTOs.size()));
                TransferObjectType outputType = mappedTOs.get(
                        random.nextInt(mappedTOs.size()));

                Operation op = newOperationBuilder()
                        .withName("boundOp" + i)
                        .withOperationType(OperationType.INSTANCE)
                        .withBinding("")
                        .withInput(newParameterBuilder()
                                .withName("input")
                                .withTarget(inputType)
                                .withLower(0)
                                .withUpper(1)
                                .build())
                        .withOutput(newParameterBuilder()
                                .withName("output")
                                .withTarget(outputType)
                                .withLower(0)
                                .withUpper(1)
                                .build())
                        .build();
                to.getOperations().add(op);
                remainingBoundOps--;
            }
        }
    }

    private Model buildModel() {
        List<Object> modelElements = new ArrayList<>();

        // Add types
        modelElements.add(stringType);
        modelElements.add(numericType);
        modelElements.add(booleanType);
        modelElements.add(dateType);
        modelElements.add(timestampType);
        modelElements.addAll(enumerationTypes);

        // Distribute entities and transfer objects across packages
        int elementsPerPackage = (entities.size() + transferObjects.size()) /
                Math.max(1, packages.size());

        int entityIndex = 0;
        int toIndex = 0;

        for (int pkgIndex = 0; pkgIndex < packages.size(); pkgIndex++) {
            Package pkg = packages.get(pkgIndex);
            List<Object> packageElements = new ArrayList<>();

            // Add entities to package
            for (int i = 0; i < elementsPerPackage / 2 && entityIndex < entities.size(); i++) {
                packageElements.add(entities.get(entityIndex++));
            }

            // Add transfer objects to package
            for (int i = 0; i < elementsPerPackage / 2 && toIndex < transferObjects.size(); i++) {
                packageElements.add(transferObjects.get(toIndex++));
            }

            // Build package with elements
            if (!packageElements.isEmpty()) {
                pkg.getElements().addAll(packageElements.stream()
                        .filter(e -> e instanceof hu.blackbelt.judo.meta.esm.namespace.NamespaceElement)
                        .map(e -> (hu.blackbelt.judo.meta.esm.namespace.NamespaceElement) e)
                        .collect(java.util.stream.Collectors.toList()));
            }

            modelElements.add(pkg);
        }

        // Add remaining entities and TOs directly to model
        while (entityIndex < entities.size()) {
            modelElements.add(entities.get(entityIndex++));
        }
        while (toIndex < transferObjects.size()) {
            modelElements.add(transferObjects.get(toIndex++));
        }

        return newModelBuilder()
                .withName("RealisticTestModel")
                .withElements(modelElements.stream()
                        .filter(e -> e instanceof hu.blackbelt.judo.meta.esm.namespace.NamespaceElement)
                        .map(e -> (hu.blackbelt.judo.meta.esm.namespace.NamespaceElement) e)
                        .collect(java.util.stream.Collectors.toList()))
                .build();
    }

    /**
     * Gets the expected element counts for the default production-like model.
     */
    public static Map<String, Integer> getDefaultStatistics() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("packages", DEFAULT_PACKAGE_COUNT);
        stats.put("entities", DEFAULT_ENTITY_COUNT);
        stats.put("attributesTotal", DEFAULT_ENTITY_COUNT * DEFAULT_ATTRIBUTES_PER_ENTITY);
        stats.put("relationsTotal", DEFAULT_ENTITY_COUNT * DEFAULT_RELATIONS_PER_ENTITY);
        stats.put("transferObjects", DEFAULT_TRANSFER_OBJECT_COUNT);
        stats.put("boundOperations", DEFAULT_BOUND_OPERATIONS);
        stats.put("unboundOperations", DEFAULT_UNBOUND_OPERATIONS);
        stats.put("enumerations", DEFAULT_ENUMERATION_COUNT);
        stats.put("totalElements", DEFAULT_TOTAL_ELEMENTS);
        return stats;
    }
}
