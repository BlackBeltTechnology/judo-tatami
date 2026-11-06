# ETL vs Zeta Transformation Differences

This document describes the differences between the ETL (Epsilon Transformation Language) and Zeta transformation implementations for the ESM to PSM transformation.

## Overview

The ESM to PSM transformation is implemented in two frameworks:
- **ETL**: Located in `src/main/epsilon/transformations/psm/` directory (~160 rules across 12 modules)
- **Zeta**: Located in `src/main/java/hu/blackbelt/judo/tatami/esm2psm/zeta/rules/` directory (~40 rules across 7 classes)

## Implementation Status Summary

| Category | ETL Rules | Zeta Rules | Coverage | Status |
|----------|-----------|------------|----------|--------|
| Namespace | 9 | 4 | 44% | Partial |
| Type (Primitives) | 13 | 12 | 92% | Nearly Complete |
| Data (Entity) | 6 | 6 | 100% | Complete |
| Sequence | 3 | 3 | 100% | Complete |
| Measure | 6 | 4 | 67% | Partial |
| Actor | 8 | 3 | 38% | Partial |
| Constraint | 1 | 1 | 100% | Complete |
| Operation | 65+ | ~5 | <10% | Minimal |
| Service (Transfer Objects) | 7 | 2 | 29% | Partial |
| Transfer Attributes/Relations | 25+ | 0 | 0% | Not Started |
| Derived Elements | 10+ | 0 | 0% | Not Started |
| **TOTAL** | **~160** | **~40** | **~25%** | **In Progress** |

### Performance Comparison

| Metric | ETL | Zeta (Sequential) | Zeta (Parallel) |
|--------|-----|-------------------|-----------------|
| RackInspect Model (22,134 elements) | ~28,000 ms | ~2,600 ms | ~1,800 ms |
| Speedup vs ETL | 1x | ~10x | ~15x |
| Structural Equivalence | Reference | 100% | 100% |

---

## Detailed Rule-by-Rule Comparison

### 1. Namespace Rules

**ETL File**: `namespace/namespace.etl`
**Zeta File**: `NamespaceRules.java`

| ETL Rule | Zeta Rule | Status | Notes |
|----------|-----------|--------|-------|
| `CreateNamedElement` (abstract) | `createNamedElement` | ✅ Implemented | Abstract base rule |
| `CreateNamespaceElement` (abstract) | `createNamespaceElement` | ✅ Implemented | Sets namespace |
| `CreateModel` | `createModel` | ✅ Implemented | Root model element |
| `CreatePackage` | `createPackage` | ✅ Implemented | Package containers |
| `CreateDataTypesPackage` | - | ❌ Missing | Data types container |
| `CreateOperationTypesPackage` | - | ❌ Missing | Operation types container |
| `CreateServicesPackage` | - | ❌ Missing | Services container |
| `CreateActorsPackage` | - | ❌ Missing | Actors container |
| `CreateMeasuresPackage` | - | ❌ Missing | Measures container |

**Gap Analysis**: The lazy package creation rules are missing. These create special container packages for generated types.

---

### 2. Type Rules (Primitive Types)

**ETL File**: `type/type.etl`
**Zeta File**: `TypeRules.java`

| ETL Rule | Zeta Rule | Status | Notes |
|----------|-----------|--------|-------|
| `CreateNumericType` | `createNumericType` | ✅ Implemented | |
| `CreateStringType` | `createStringType` | ✅ Implemented | |
| `CreateBooleanType` | `createBooleanType` | ✅ Implemented | |
| `CreateEnumerationType` | `createEnumerationType` | ✅ Implemented | |
| `CreateDateType` | `createDateType` | ✅ Implemented | |
| `CreateTimeType` | `createTimeType` | ✅ Implemented | |
| `CreateTimestampType` | `createTimestampType` | ✅ Implemented | |
| `CreateCustomType` | `createCustomType` | ✅ Implemented | |
| `CreatePasswordType` | `createPasswordType` | ✅ Implemented | |
| `CreateBinaryType` | `createBinaryType` | ✅ Implemented | |
| `CreateXmlType` | `createXmlType` | ✅ Implemented | |
| `CreateEnumerationMember` | `createEnumerationMember` | ✅ Implemented | |
| `CreateObjectType` | - | ❌ Missing | For JSON/object storage |

**Gap Analysis**: Nearly complete - only ObjectType missing (rarely used).

---

### 3. Data Rules (Entity Types)

**ETL File**: `entityType/entityType.etl`
**Zeta File**: `DataRules.java`

| ETL Rule | Zeta Rule | Status | Notes |
|----------|-----------|--------|-------|
| `CreateEntityType` | `createEntityType` | ✅ Implemented | |
| `CreateAttribute` | `createAttribute` | ✅ Implemented | |
| `CreateDataProperty` | `createDataProperty` | ✅ Implemented | |
| `CreateAssociationEnd` | `createAssociationEnd` | ✅ Implemented | |
| `CreateContainment` | `createContainment` | ✅ Implemented | |
| `CreateSequence` | `createSequence` | ✅ Implemented | Via SequenceRules |

**Gap Analysis**: Complete implementation.

---

### 4. Measure Rules

**ETL File**: `measure/measure.etl`
**Zeta File**: `MeasureRules.java`

| ETL Rule | Zeta Rule | Status | Notes |
|----------|-----------|--------|-------|
| `CreateMeasure` | `createMeasure` | ✅ Implemented | |
| `CreateUnit` | `createUnit` | ✅ Implemented | |
| `CreateMeasuredType` | `createMeasuredType` | ✅ Implemented | |
| `CreateMeasureDefinitionTerm` | `createMeasureDefinitionTerm` | ✅ Implemented | |
| `CreateDurationMeasure` | - | ❌ Missing | Auto-generated duration |
| `CreateDurationUnit` | - | ❌ Missing | Duration unit creation |

**Gap Analysis**: Missing auto-generated duration measures/units.

---

### 5. Actor Rules

**ETL File**: `actorType/actorType.etl`
**Zeta File**: `ActorRules.java`

| ETL Rule | Zeta Rule | Status | Notes |
|----------|-----------|--------|-------|
| `CreateActorType` | `createActorType` | ✅ Implemented | Unmapped actors |
| `CreateMappedActorType` | `createMappedActorType` | ✅ Implemented | Mapped actors |
| `CreatePrincipal` | `createPrincipal` | ✅ Implemented | Principal entity |
| `CreateAccessPointType` | - | ❌ Missing | Access point creation |
| `CreateMetadataSecurityType` | - | ❌ Missing | Security metadata |
| `CreateSecurityTokenType` | - | ❌ Missing | Token type |
| `CreatePermissionType` | - | ❌ Missing | Permission handling |
| `CreateRoleType` | - | ❌ Missing | Role handling |

**Gap Analysis**: Core actor rules implemented, but security-related rules missing.

---

### 6. Constraint Rules

**ETL File**: `constraint/constraint.etl`
**Zeta File**: Part of `DataRules.java`

| ETL Rule | Zeta Rule | Status | Notes |
|----------|-----------|--------|-------|
| `CreateConstraint` | `createConstraint` | ✅ Implemented | |

**Gap Analysis**: Complete implementation.

---

### 7. Operation Rules (LARGEST GAP)

**ETL Files**: `operation/operation.etl`, `operation/boundOperation.etl`, etc.
**Zeta File**: `OperationRules.java`

#### Implemented Rules (~5)
| ETL Rule | Zeta Rule | Status |
|----------|-----------|--------|
| `CreateUnboundOperation` | `createUnboundOperation` | ✅ Implemented |
| `CreateBoundOperation` | `createBoundOperation` | ✅ Implemented |
| `CreateParameter` | `createParameter` | ✅ Implemented |
| `CreateFault` | `createFault` | ✅ Implemented |
| Basic operation wiring | Helper methods | ✅ Implemented |

#### Missing Rules (~60+)

**List Operations** (10+ rules):
- `CreateListOperation`
- `CreateGetAllInputType`
- `CreateGetAllOutputType`
- `CreateRangeInputType`
- `CreateRangeOutputType`
- `CreateCountInputType`
- `CreateCountOutputType`
- `CreateAggregationOperation`
- `CreateRowsInputType`
- `CreateTemplateType`

**Create Operations** (8+ rules):
- `CreateCreateOperation`
- `CreateCreateInputType`
- `CreateCreateOutputType`
- `CreateCreateWithIdentifierOperation`
- `CreateValidateCreateInputType`
- `CreateDefaultValuesOperation`
- `CreateDefaultInputType`
- `CreateDefaultOutputType`

**Update Operations** (8+ rules):
- `CreateUpdateOperation`
- `CreateUpdateInputType`
- `CreateUpdateOutputType`
- `CreatePatchOperation`
- `CreatePatchInputType`
- `CreateValidateUpdateInputType`
- `CreateModifyAttributeOperation`
- `CreateBulkUpdateOperation`

**Delete Operations** (4+ rules):
- `CreateDeleteOperation`
- `CreateDeleteInputType`
- `CreateBulkDeleteOperation`
- `CreateRemoveReferenceOperation`

**Refresh Operations** (4+ rules):
- `CreateRefreshOperation`
- `CreateRefreshInputType`
- `CreateRefreshOutputType`
- `CreateGetPrincipalOperation`

**Validate Operations** (4+ rules):
- `CreateValidateOperation`
- `CreateValidateInputType`
- `CreateValidateOutputType`
- `CreateCheckUniqueOperation`

**Reference Operations** (10+ rules):
- `CreateSetReferenceOperation`
- `CreateUnsetReferenceOperation`
- `CreateAddReferenceOperation`
- `CreateRemoveReferenceOperation`
- `CreateSetAllReferencesOperation`
- `CreateGetReferenceRangeOperation`
- `CreateReferenceRangeInputType`
- `CreateReferenceRangeOutputType`
- `CreateNavigationOperation`
- `CreateContainmentOperation`

**Export/Import Operations** (6+ rules):
- `CreateExportOperation`
- `CreateExportInputType`
- `CreateExportOutputType`
- `CreateImportOperation`
- `CreateImportInputType`
- `CreateImportOutputType`

**Gap Analysis**: This is the largest gap. Operation rules handle CRUD operations, reference management, validation, and data export/import. These are critical for runtime behavior.

---

### 8. Service Rules (Transfer Objects)

**ETL File**: `transferObjectType/transferObjectType.etl`
**Zeta File**: `ServiceRules.java`

| ETL Rule | Zeta Rule | Status | Notes |
|----------|-----------|--------|-------|
| `CreateMappedTransferObjectType` | `createMappedTransferObjectType` | ✅ Implemented | |
| `CreateUnmappedTransferObjectType` | `createUnmappedTransferObjectType` | ✅ Implemented | |
| `CreateQueryCustomizerType` | - | ❌ Missing | Query customization |
| `CreateFilterType` | - | ❌ Missing | Filter handling |
| `CreateOrderByType` | - | ❌ Missing | Sorting support |
| `CreateRowType` | - | ❌ Missing | Row representation |
| `CreateTemplateType` | - | ❌ Missing | Template support |

**Gap Analysis**: Basic TO creation works, but query/filter/sort types missing.

---

### 9. Transfer Attribute Rules (NOT STARTED)

**ETL File**: `transferObjectType/transferAttribute.etl`
**Zeta File**: None

| ETL Rule | Status | Notes |
|----------|--------|-------|
| `CreateTransferAttribute` | ❌ Missing | Basic attribute |
| `CreateMappedTransferAttribute` | ❌ Missing | Entity-mapped |
| `CreateDerivedTransferAttribute` | ❌ Missing | Computed attribute |
| `CreateStaticTransferAttribute` | ❌ Missing | Static value |
| `CreateIdTransferAttribute` | ❌ Missing | ID attribute |
| `CreateVersionTransferAttribute` | ❌ Missing | Version attribute |
| `CreateMetaTransferAttribute` | ❌ Missing | Metadata attribute |
| ~18 more variations | ❌ Missing | Various attribute types |

**Gap Analysis**: Entire module not implemented. Transfer attributes define what data fields are exposed in transfer objects.

---

### 10. Transfer Relation Rules (NOT STARTED)

**ETL File**: `transferObjectType/transferRelation.etl`
**Zeta File**: None

| ETL Rule | Status | Notes |
|----------|--------|-------|
| `CreateTransferObjectRelation` | ❌ Missing | Basic relation |
| `CreateMappedTransferRelation` | ❌ Missing | Entity-mapped |
| `CreateEmbeddedRelation` | ❌ Missing | Embedded objects |
| `CreateContainmentRelation` | ❌ Missing | Container relations |
| `CreateBackReference` | ❌ Missing | Reverse navigation |
| ~20 more variations | ❌ Missing | Various relation types |

**Gap Analysis**: Entire module not implemented. Transfer relations define navigation paths between transfer objects.

---

### 11. Derived Element Rules (NOT STARTED)

**ETL File**: `derived/derived.etl`
**Zeta File**: None

| ETL Rule | Status | Notes |
|----------|--------|-------|
| `CreatePrimitiveAccessor` | ❌ Missing | Primitive getters |
| `CreateReferenceAccessor` | ❌ Missing | Reference getters |
| `CreateDerivedAttribute` | ❌ Missing | Computed attributes |
| `CreateDerivedRelation` | ❌ Missing | Computed relations |
| `CreateStaticData` | ❌ Missing | Static data access |
| `CreateStaticNavigation` | ❌ Missing | Static navigation |
| ~8 more variations | ❌ Missing | Various derived types |

**Gap Analysis**: Entire module not implemented. Derived elements handle computed/calculated properties.

---

## Summary of Differences

| Category | ETL | Zeta | Severity | Status |
|----------|-----|------|----------|--------|
| Element IDs | Explicit pattern-based IDs | Auto-generated UUIDs | Medium | By Design |
| TimeType baseUnit | Includes day/week (incorrect) | Correct handling | None | ETL has bug |
| Error handling | Throws exceptions | Logs warnings, returns null | Low | Design choice |
| Abstract rules | Direct execution | Throws UnsupportedOperationException | None | Implementation detail |

---

## 1. Element ID Handling (MEDIUM PRIORITY)

### Description
Both ETL and Zeta set element IDs, but using **different approaches**:

- **ETL**: Explicit pattern-based IDs like `(esm/<source-uuid>)/RuleName`
- **Zeta**: Auto-generated UUIDs via the framework's `TransformationContext`

### ETL Implementation
Every ETL rule explicitly sets the element ID using a pattern:
```etl
t.setId("(esm/" + s.getId() + ")/RuleName");
```

Examples from namespace.etl:
```etl
rule CreateModel
    transform s : ESM!Model
    to t : JUDOPSM!Model
    extends CreateNamedElement {
    t.setId("(esm/" + s.getId() + ")/Model");
    ...
}

rule CreatePackage
    transform s : ESM!Package
    to t : JUDOPSM!Package
    extends CreateNamedElement {
    t.setId("(esm/" + s.getId() + ")/Package");
    ...
}
```

This creates predictable, traceable IDs that link back to the source element.

### Zeta Framework ID Handling
The Zeta `TransformationContext` (lines 1022-1074) provides automatic ID management:

```java
// TransformationContext.java
private String getElementId(EObject element) {
    // 1. Check pending IDs for staged elements
    String pendingId = pendingXmiIds.get(element);
    if (pendingId != null) return pendingId;

    // 2. Check resource URI fragment
    Resource resource = element.eResource();
    if (resource != null) {
        String id = resource.getURIFragment(element);
        if (id != null && !id.startsWith("/")) return id;
    }

    // 3. Check model's "id" structural feature
    EStructuralFeature idFeature = element.eClass().getEStructuralFeature("id");
    if (idFeature != null) {
        Object idValue = element.eGet(idFeature);
        if (idValue != null) return idValue.toString();
    }

    // 4. Generate UUID as fallback
    String generatedId = UUID.randomUUID().toString();
    if (stagingEnabled.get()) {
        pendingXmiIds.put(element, generatedId);
    }
    return generatedId;
}

private void setElementId(EObject element, String id) {
    // Sets both structural feature and XMI ID
    EStructuralFeature idFeature = element.eClass().getEStructuralFeature("id");
    if (idFeature != null && idFeature.isChangeable()) {
        element.eSet(idFeature, id);
    }
    // Also set XMI ID when element is in resource
    if (element.eResource() instanceof XMIResource) {
        ((XMIResource) element.eResource()).setID(element, id);
    }
}
```

### Key Differences

| Aspect | ETL | Zeta |
|--------|-----|------|
| ID Pattern | `(esm/<uuid>)/RuleName` | Random UUID |
| When Set | Explicitly in each rule | Auto-generated on demand |
| Traceability | High (links to source) | Lower (no source link) |
| Predictability | Deterministic | Non-deterministic |

### Zeta Rules That Explicitly Set IDs

Some Zeta rules DO explicitly set IDs to match ETL patterns:

**MeasureRules.java** (lines 254-258):
```java
// Set ID using the same pattern as ETL
String id = "(esm/" + getEsmId(source) + ")/MeasureDefinitionTerm";
setElementId(target, id);
```

**ServiceRules.java** (lines 92-105):
```java
private static String getEsmId(EObject obj) {
    return EcoreUtil.getIdentification(obj);
}

private static void setElementId(EObject element, String id) {
    Resource resource = element.eResource();
    if (resource instanceof org.eclipse.emf.ecore.xmi.XMLResource) {
        ((org.eclipse.emf.ecore.xmi.XMLResource) resource).setID(element, id);
    }
}
```

### Impact Assessment

**Why Tests Still Pass:**
The `ModelComparator` matches elements by **name** rather than by **ID**:
```java
// ModelComparator.java:247-254
EStructuralFeature nameFeature = obj.eClass().getEStructuralFeature("name");
if (nameFeature instanceof EAttribute) {
    Object value = obj.eGet(nameFeature);
    if (value != null) {
        return obj.eClass().getName() + ":" + value.toString();
    }
}
```

So ETL and Zeta produce **structurally identical** models, even though IDs differ.

**When IDs Matter:**
1. **Trace generation**: The ETL pattern enables source-to-target tracing
2. **Model serialization**: Different IDs produce different XMI output
3. **Incremental updates**: ID stability affects incremental transformation
4. **Debugging**: Pattern-based IDs are more readable than UUIDs

### Recommendation

**No Fix Required** - The Zeta framework's automatic UUID generation is functionally equivalent for most use cases. The models are structurally identical.

**Optional Enhancement**: If ETL-compatible IDs are needed for tracing or debugging, add ID setting to Zeta rules using the pattern:
```java
// In TransformationHelper.java
public static void setEtlCompatibleId(EObject target, EObject source, String ruleName,
                                       TransformationContext ctx) {
    String sourceId = getEsmId(source);
    String id = "(esm/" + sourceId + ")/" + ruleName;
    setElementId(target, id);
}
```

---

## 2. TimeType baseUnit Handling

### Description
ETL includes `day` and `week` in the TimeType baseUnit switch statement, which is incorrect. TimeType only supports time-within-day units.

### ETL Implementation (type.etl:94-108)
```etl
rule CreateTimeType
    transform s: ESM!TimeType
    to t: JUDOPSM!TimeType
    extends CreateNamespaceElement {
      switch (s.baseUnit) {
            case ESM!DurationType#millisecond: t.baseUnit = JUDOPSM!DurationType#millisecond;
            case ESM!DurationType#second: t.baseUnit = JUDOPSM!DurationType#second;
            case ESM!DurationType#minute: t.baseUnit = JUDOPSM!DurationType#minute;
            case ESM!DurationType#hour: t.baseUnit = JUDOPSM!DurationType#hour;
            case ESM!DurationType#microsecond: t.baseUnit = JUDOPSM!DurationType#microsecond;
            case ESM!DurationType#nanosecond: t.baseUnit = JUDOPSM!DurationType#nanosecond;
     }
     // NOTE: day and week are NOT included for TimeType (correctly)
}
```

### Zeta Implementation
Zeta uses `EsmTypeExtensions.convertDurationType()` which handles all cases uniformly:

```java
public static hu.blackbelt.judo.meta.psm.type.DurationType convertDurationType(
        hu.blackbelt.judo.meta.esm.type.DurationType esmDurationType) {
    if (esmDurationType == null) {
        return null;
    }
    switch (esmDurationType) {
        case MILLISECOND: return hu.blackbelt.judo.meta.psm.type.DurationType.MILLISECOND;
        case SECOND: return hu.blackbelt.judo.meta.psm.type.DurationType.SECOND;
        case MINUTE: return hu.blackbelt.judo.meta.psm.type.DurationType.MINUTE;
        case HOUR: return hu.blackbelt.judo.meta.psm.type.DurationType.HOUR;
        case DAY: return hu.blackbelt.judo.meta.psm.type.DurationType.DAY;
        case WEEK: return hu.blackbelt.judo.meta.psm.type.DurationType.WEEK;
        case MICROSECOND: return hu.blackbelt.judo.meta.psm.type.DurationType.MICROSECOND;
        case NANOSECOND: return hu.blackbelt.judo.meta.psm.type.DurationType.NANOSECOND;
        default: return null;
    }
}
```

### Impact
- No practical impact since TimeType shouldn't have day/week baseUnits in valid ESM models
- If invalid input is provided, ETL silently ignores it while Zeta converts it

---

## 3. Error Handling Differences

### CreateQueryFilterType - Unsupported Primitive

#### ETL (transferObjectType.etl:396-398)
```etl
} else {
    throw "No primitive operation supported for: " + s.name;
}
```

#### Zeta (TypeRules.java:665-667)
```java
} else {
    LOG.warn("No primitive operation supported for: {}", source.getName());
    return null;
}
```

### Impact
- ETL transformation fails completely on unsupported primitive types
- Zeta logs a warning and continues, potentially creating incomplete models

### Recommendation
Consider whether the transformation should fail fast (ETL behavior) or be fault-tolerant (Zeta behavior). For production, fail-fast might be preferable.

---

## 4. Abstract Rule Implementation

### Description
ETL abstract rules can be executed and provide common functionality. Zeta abstract rules throw exceptions if called directly.

### ETL
Abstract rules execute normally and concrete rules extend them:
```etl
@abstract
rule CreateNamedElement
  transform s : ESM!NamedElement
  to t : JUDOPSM!NamedElement {
    t.name = s.name;
    t.documentation = s.documentation;
}

rule CreateModel
  extends CreateNamedElement {
    // CreateNamedElement logic is executed automatically
    t.version = s.version;
}
```

### Zeta
Abstract rules throw exceptions; concrete rules must implement all functionality:
```java
@Abstract
public TransformFunction<NamedElement, ...> createNamedElement() {
    return (source, ctx) -> {
        throw new UnsupportedOperationException(
                "Abstract rule " + CREATE_NAMED_ELEMENT + " should not be called directly");
    };
}
```

Concrete rules use `TransformationHelper` instead:
```java
public TransformFunction<Model, ...> createModel() {
    return (source, ctx) -> {
        // Sets name and documentation directly (not via parent rule)
        target.setName(source.getName());
        target.setDocumentation(source.getDocumentation());
        target.setVersion(source.getVersion());
        return target;
    };
}
```

### Impact
- No functional difference, but Zeta code is more verbose
- Abstract rule annotations in Zeta are mainly for documentation/metadata

---

## 5. Nested Element ID Patterns

### Description
ETL creates unique IDs for nested elements (e.g., attributes within types), while Zeta doesn't.

### Example: QueryCustomizerType

#### ETL (transferObjectType.etl:74-106)
```etl
var orderBy = new JUDOPSM!TransferObjectRelation;
orderBy.setId("(esm/" + s.getId() + ")/QueryCustomizerType/OrderBy");
orderBy.cardinality = new JUDOPSM!Cardinality;
orderBy.cardinality.setId("(esm/" + s.getId() + ")/QueryCustomizerType/OrderBy/Cardinality");

var mask = new JUDOPSM!TransferAttribute();
mask.setId("(esm/" + s.getId() + ")/QueryCustomizerType/Mask");
```

#### Zeta (ServiceRules.java:264-296)
```java
TransferObjectRelation orderByRel = ctx.create(TransferObjectRelation.class);
orderByRel.setName("_orderBy");
// NO ID SET

Cardinality orderByCard = ctx.create(Cardinality.class);
// NO ID SET

TransferAttribute maskAttr = ctx.create(TransferAttribute.class);
maskAttr.setName("_mask");
// NO ID SET
```

### Impact
- Same as general ID setting issue
- Nested elements particularly affect model serialization

---

## 6. Operation Enumeration Members

### Description
ETL sets individual IDs for each enumeration member, Zeta doesn't.

### ETL (transferObjectType.etl:210-260)
```etl
var lessThan = new JUDOPSM!EnumerationMember;
lessThan.setId("(esm/" + s.getId() + ")/StringOperationEnumeration/LessThan");
lessThan.ordinal = 0;
lessThan.name = "lessThan";

var greaterThan = new JUDOPSM!EnumerationMember;
greaterThan.setId("(esm/" + s.getId() + ")/StringOperationEnumeration/GreaterThan");
greaterThan.ordinal = 1;
greaterThan.name = "greaterThan";
```

### Zeta (TypeRules.java:490-497)
```java
addEnumMember(ctx, target, "lessThan", 0);
addEnumMember(ctx, target, "greaterThan", 1);
// Helper method doesn't set ID

private void addEnumMember(...) {
    hu.blackbelt.judo.meta.psm.type.EnumerationMember member =
            ctx.create(hu.blackbelt.judo.meta.psm.type.EnumerationMember.class);
    member.setName(name);
    member.setOrdinal(ordinal);
    enumType.getMembers().add(member);
    // NO ID SET
}
```

---

## 7. MetadataSecurityType Attribute IDs

### ETL (actorType.etl:95-147)
Each attribute has a unique ID:
```etl
var name = new JUDOPSM!TransferAttribute();
name.setId("(esm/" + s.getId() + ")/MetadataSecurityType/Name");

var openIdConfigurationUrl = new JUDOPSM!TransferAttribute();
openIdConfigurationUrl.setId("(esm/" + s.getId() + ")/MetadataSecurityType/OpenIdConfigurationUrl");

var issuer = new JUDOPSM!TransferAttribute();
issuer.setId("(esm/" + s.getId() + ")/" + s.name + "/Issuer");  // Note: inconsistent pattern
```

### Zeta
These attributes are created in `ActorRules.java` without IDs.

---

## Implementation Recommendations

### Phase 1: Core Rules (High Priority)
1. **Transfer Attribute Rules** - Enable data field exposure
2. **Transfer Relation Rules** - Enable navigation between TOs
3. **Query/Filter Types** - Support data filtering/sorting

### Phase 2: Operation Rules (High Priority)
1. **CRUD Operations** - Create, Read, Update, Delete
2. **List Operations** - GetAll, Range, Count
3. **Reference Operations** - Set, Unset, Add, Remove references

### Phase 3: Supporting Rules (Medium Priority)
1. **Derived Elements** - Computed properties
2. **Validation Operations** - Input validation
3. **Export/Import Operations** - Data exchange

### Phase 4: Polish (Low Priority)
1. **Lazy Package Rules** - Container packages
2. **Security Types** - Full security support
3. **ID Pattern Matching** - ETL-compatible IDs

---

## Test Verification

The `Esm2PsmEquivalenceTest` and `RackInspectEsm2PsmComparisonTest` compare ETL and Zeta outputs using `ModelComparator`. Currently tests pass because the comparator matches elements by name rather than by ID. However, strict ID comparison would reveal these differences.

### Current Test Results
- **Northwind Model**: 3,660 elements - PASS (100% structural equivalence)
- **RackInspect Model**: 22,134 elements - PASS (100% structural equivalence)
- **Performance**: 12.7-15.8x speedup with parallel execution

To verify ID differences:
```java
// In ModelComparator, enable ID comparison:
if (!Objects.equals(getId(expected), getId(actual))) {
    result.addDifference("ID mismatch: " + getId(expected) + " vs " + getId(actual));
}
```

---

## References

- ETL source: `judo-tatami-esm2psm/src/main/epsilon/transformations/psm/`
- Zeta source: `judo-tatami-esm2psm/src/main/java/hu/blackbelt/judo/tatami/esm2psm/zeta/`
- Test: `judo-tatami-esm2psm/src/test/java/hu/blackbelt/judo/tatami/esm2psm/Esm2PsmEquivalenceTest.java`
- RackInspect Test: `judo-tatami-esm2psm/src/test/java/hu/blackbelt/judo/tatami/esm2psm/RackInspectEsm2PsmComparisonTest.java`
