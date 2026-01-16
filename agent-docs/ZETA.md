# Zeta Transformation Implementation

The project includes a high-performance Zeta-based transformation engine alongside the original ETL engine. Zeta transformations are implemented in Java and provide significant performance improvements (30-45x faster than ETL).

> **Important**: For detailed problem tracking, failed approaches, and regression risks, see [TRANSFORMATION_PATTERNS.md](../TRANSFORMATION_PATTERNS.md).

## Architecture

Each transformation module that supports Zeta has this structure:
```
judo-tatami-<source>2<target>/
├── src/main/java/hu/blackbelt/judo/tatami/<source>2<target>/
│   ├── <Source>2<Target>Work.java           # Main work class (supports both engines)
│   └── zeta/
│       ├── <Source>2<Target>ZetaTransformation.java  # Main Zeta transformation
│       ├── <Source>2<Target>RuleNames.java           # Rule name constants
│       ├── <Source>2<Target>Helper.java              # Helper utilities
│       └── rules/                                     # Rule implementations
│           ├── NamespaceRules.java
│           ├── DataRules.java
│           ├── TransferObjectRules.java
│           ├── OperationRules.java
│           ├── DerivedRules.java
│           └── StaticRules.java
```

---

## Critical Framework Differences: ETL vs ZETA

**These differences are the root cause of most ZETA transformation issues.**

### @lazy vs @Lazy @Greedy

| ETL Framework | ZETA Framework |
|---------------|----------------|
| `@lazy` = Rule is registered AND only executes when called via `equivalent()` | `@Lazy` = Rule uses cached/lazy evaluation, but may NOT be registered for all sources |
| Rules are automatically registered during transformation initialization | `@Greedy` = Rule is registered for all matching sources |
| `equivalent()` can always find @lazy rules | `@Lazy @Greedy` = Rule is registered AND uses lazy evaluation (equivalent to ETL @lazy) |

**Implication:**
- ETL `@lazy` rules → ZETA needs `@Lazy @Greedy` to ensure `equivalent()` can find them
- ETL `@lazy @greedy` rules → ZETA can use `@Lazy @Greedy` or just `@Lazy` depending on orphan concerns

### ctx.createTarget() Behavior

| ETL Behavior | ZETA Behavior |
|--------------|---------------|
| Rule creates element → element exists only when referenced/contained | `ctx.createTarget()` → element added to `Resource.contents` immediately |
| No orphan cleanup needed | Containment later moves element, but it was already added to contents |
| | Requires post-processing to remove orphans |

**Solution**: ZETA transformations often need `cleanupOrphanedRootElements()` post-process function.

### @Detached Annotation (ZETA-only)

`@Detached` prevents element from being added to `Resource.contents` when created.

**When to use:**
- Elements that are ONLY accessed via containment relationships
- Elements that will be added to a container by the caller

**Example:**
```java
@TransformRule(name = "TableRowCallAction")
@Lazy
@Detached  // Safe because Actions are only used via containment
public TransformFunction<OperationForm, Action> tableRowCallAction() {
    return (source, ctx) -> {
        Action target = ctx.createTarget(Action.class);
        // ...
        return target;  // Caller adds to PageDefinition.actions (containment)
    };
}
```

**When NOT to use:**
- Elements accessed via reference (non-containment) relationships
- Referenced objects must exist in `Resource.contents`

---

## Annotation Mappings (Updated)

| ETL Annotation | ZETA Annotation | Notes |
|----------------|-----------------|-------|
| `@abstract` | `@Abstract` | Abstract rule (not directly executed) |
| `@lazy` | `@Lazy @Greedy` | **Changed**: Need both to match ETL behavior |
| `@lazy @greedy` | `@Lazy` or `@Lazy @Greedy` | Depends on orphan concerns (see below) |
| `@primary` | `@Primary` | Primary transformation rule |
| `@greedy` | `@Greedy` | Greedy rule (transforms all matching elements) |
| `extends RuleName` | `@Extends("RuleName")` | Inherit from parent rule |
| `guard: condition` | `@Guard(method = "guardMethod")` | Guard condition |
| N/A | `@Transform(type = X.class)` | Source type specification |
| N/A | `@To(type = Y.class)` | Target type specification (optional) |
| N/A | `@Detached` | **ZETA-only**: Element not added to Resource.contents |

### When to Remove @Greedy (Orphan Prevention)

Remove `@Greedy` from `@Lazy @Greedy` rules when:
1. The rule creates elements that should only exist via containment
2. The rule triggers other rules that create orphans
3. Buttons that SET `actionDefinition` internally (triggers ActionDefinition cascade)

Keep `@Greedy` on `@Lazy` rules when:
1. The rule must be findable via `equivalent()` calls
2. Buttons that do NOT set `actionDefinition` internally (set by caller)
3. Icon rules that need auto-creation

### When to Remove @Lazy (Eager Creation)

Remove `@Lazy` (keep only `@Greedy`) when:
1. Rule MUST exist before other `@Greedy` rules need it via `equivalent()`
2. Race condition: dependent rule runs before this rule is triggered

**Key insight:**
- `@Greedy` without `@Lazy` = **eager execution** (create immediately)
- `@Lazy @Greedy` = **deferred execution** (create when first requested via equivalent())

---

## Rule Implementation Pattern

```java
@TransformRule(name = "CreateMappedTransferObject", description = "Transform MappedTransferObjectType to EClass")
@Transform(type = MappedTransferObjectType.class)
@To(type = EClass.class)
@Greedy
public TransformFunction<MappedTransferObjectType, EClass> createMappedTransferObject() {
    return (s, ctx) -> {
        // Guard condition - return null to skip
        if (!guardCondition(s)) {
            return null;
        }

        // Create target element
        EClass t = ctx.createTarget(EClass.class);
        setId(t, "(psm/" + getId(s) + ")/MappedTransferObject");
        t.setName(s.getName());

        // Add to container
        EPackage pkg = ctx.equivalent(s.eContainer(), EPackage.class);
        pkg.getEClassifiers().add(t);

        return t;
    };
}
```

## Key Patterns

1. **Guards**: Return `null` from the transform function to skip elements that don't match the guard condition
2. **Inline consolidation**: Combine multiple related ETL rules into a single Zeta rule for efficiency
3. **ID convention**: Use `(psm/{sourceId})/{RuleName}` pattern for traceability
4. **Helper methods**: Use static imports from `*Helper.java` for common operations
5. **@Extends with @Primary rules**: Never use `@Extends` to reference another `@Primary` rule - this causes duplicate element creation. Instead, extend an `@Abstract` rule and inline the parent's logic.
6. **Orphan detection**: Check `element.eResource() == null && element.eContainer() == null` for orphans

---

## Common Issues and Solutions

### Orphan Elements in Resource.contents

**Symptom**: Extra root elements beyond the expected Application/Model.

**Root Causes**:
1. `@Lazy` rules triggered via `ctx.equivalent()` call `ctx.createTarget()`, adding to `Resource.contents`
2. If caller doesn't set as containment, element stays at root
3. `@Greedy` Button rules creating orphan Buttons with ActionDefinitions inside
4. Multiple code paths creating same logical element with different discriminators

**Solutions**:
1. Remove `@Greedy` from rules that create contained elements
2. Use `@Detached` for elements only accessed via containment
3. Add post-process cleanup: `cleanupOrphanedRootElements()`
4. Use explicit discriminators with `equivalentDiscriminated()`

### Null ActionDefinition on Buttons

**Symptom**: `Button.actionDefinition` is null (violates metamodel constraint).

**Cause**: `ctx.equivalent()` may return null if guard fails or rule not triggered.

**Solution**: Post-process creates placeholder ActionDefinitions for null cases, or add null checks in calling code.

### Wrong Operation References (Inheritance)

**Symptom**: `CallOperationActionDefinition.operation` references original OperationType, not cloned one.

**Cause**: ZETA's `mapOperationType()` doesn't follow inheritance chain like ETL.

**Solution**: Search ownerClass first for operations:
```java
for (OperationType existingOp : ownerClass.getOperations()) {
    if (op.getName().equals(existingOp.getName())) {
        return existingOp;  // Return cloned operation for inheritance
    }
}
```

### Clone Rules and Container Management

**Symptom**: Cloned elements (AttributeType, etc.) become orphans.

**Cause**: Clone rules with `@Lazy @Greedy` create detached elements; caller must add to container.

**Solution**: Caller (mapAttributeType helper) MUST add cloned element to container:
```java
AttributeType cloned = ctx.equivalentDiscriminated(attribute, AttributeType.class, CLONE_ATTRIBUTE_TYPE, discriminator);
if (cloned != null) {
    cloned.setOriginalAttributeType(original);
    // Add to targetClassType (matches ETL: targetClassType.attributes.add(attribute))
    if (!targetClassType.getAttributes().contains(cloned)) {
        targetClassType.getAttributes().add(cloned);
    }
    return cloned;
}
```

### Discriminator Best Practices

**Always use explicit discriminators with `equivalentDiscriminated()`:**

```java
// GOOD: Explicit discriminator enables proper caching
String discriminatorId = actorType.getName() + "/(esm/" + getId(source) + ")/MyElement";
ActionDef def = ctx.equivalentDiscriminated(source, ActionDef.class, RULE_NAME, discriminatorId);

// AVOID: null discriminator uses non-discriminated cache, triggers @Lazy rules unexpectedly
ActionDef def = ctx.equivalentDiscriminated(source, ActionDef.class, RULE_NAME, null);
```

---

## Testing Workflow

### Phase 1: Simple JUnit Tests (Quick Feedback)

```bash
# Run specific test - fast iteration
mvn -f judo-tatami-esm2ui/pom.xml test -Dtest=Esm2UiOperationsTest#testCallOperationActions

# Run full test suite
mvn -f judo-tatami-esm2ui/pom.xml test

# Check orphan details
mvn -f judo-tatami-esm2ui/pom.xml test -Dtest=Esm2UiOperationsTest 2>&1 | grep -E "(ORPHAN|root element)"
```

### Phase 2: External Model with Strict XMI ID Comparison (REQUIRED)

```bash
# Strict comparison with ETL baseline using real-world model
mvn test -pl judo-tatami-esm2ui -Dtest=RackInspectBenchmarkTest -Pperformance

# Or for esm2psm
mvn test -pl judo-tatami-esm2psm -Dtest=Esm2PsmExternalModelTest
```

**Why Phase 2 is critical:**
- Simple tests may pass but XMI IDs can still differ
- External model tests catch subtle element ordering issues
- Strict comparison ensures ZETA output matches ETL exactly
- XMI ID differences indicate: wrong discriminators, wrong rules, containment differences

### Workflow Summary

```
Fix Implementation
       │
       ▼
┌──────────────────┐
│ Phase 1: JUnit   │ ◄── Fast iteration
│ Simple tests     │
└────────┬─────────┘
         │ Pass?
         ▼
┌──────────────────┐
│ Phase 2: Strict  │ ◄── MUST pass before done
│ XMI ID Compare   │
└────────┬─────────┘
         │ Pass?
         ▼
┌──────────────────┐
│ Document results │
│ in PATTERNS.md   │
└──────────────────┘
```

---

## Performance Testing

```bash
# Run performance tests
mvn test -pl judo-tatami-psm2asm -Dtest=RackInspectPerformanceTest -Pperformance

# Run all performance tests
mvn test -Pperformance -Dgroups=performance
```

Expected results:
- **Psm2Asm**: ~30-45x faster than ETL
- **Rdbms2Liquibase**: ~40-50x faster than ETL

---

## Adding New Zeta Rules

1. Add rule name constant to `*RuleNames.java`
2. Implement rule in appropriate `*Rules.java` class
3. Choose correct annotations:
   - `@Greedy` for auto-execution
   - `@Lazy @Greedy` for ETL `@lazy` rules that need `equivalent()` lookup
   - `@Lazy` only if orphan prevention is needed
   - `@Detached` for contained-only elements
   - `@Guard` for rules that should only run for specific sources
4. Register the rules class in transformation initialization
5. Run Phase 1 tests, then Phase 2 strict comparison

---

# ETL to Zeta Conversion Patterns

## Rule Declaration

**ETL:**
```etl
rule CreateStringType
    transform s: ESM!StringType
    to t: JUDOPSM!StringType
    extends CreateNamespaceElement {
      t.setId("(esm/" + s.getId() + ")/StringType");
      t.maxLength = s.maxLength;
      t.regExp = s.regExp;
      log.debug("Created StringType: " + t.name);
}
```

**Zeta:**
```java
@TransformRule(
    name = CREATE_STRING_TYPE,
    description = "Transform ESM StringType to PSM StringType"
)
@Primary
@Extends(CREATE_NAMESPACE_ELEMENT)
@Transform(type = StringType.class)
@Guard(method = "isStringType")
public TransformFunction<StringType, hu.blackbelt.judo.meta.psm.type.StringType> createStringType() {
    return (source, ctx) -> {
        hu.blackbelt.judo.meta.psm.type.StringType target =
                createForNamespaceElement(source, ctx, hu.blackbelt.judo.meta.psm.type.StringType.class);

        target.setMaxLength(source.getMaxLength());
        target.setRegExp(source.getRegExp());

        setElementId(target, source, SUFFIX_STRING_TYPE);

        LOG.debug("Created StringType: {}", target.getName());

        return target;
    };
}
```

## Guard Conditions

**ETL (inline guard):**
```etl
rule CreateMeasure
    transform s: ESM!Measure
    to t: JUDOPSM!Measure
    extends CreateNamespaceElement {
        guard: s.terms.isEmpty()
        // ...
}
```

**Zeta (method reference):**
```java
@TransformRule(name = "CreateMeasure", description = "Transform ESM Measure to PSM Measure")
@Guard(method = "isNonDerivedMeasure")
public TransformFunction<Measure, hu.blackbelt.judo.meta.psm.measure.Measure> createMeasure() {
    return (source, ctx) -> { /* ... */ };
}

// Guard method
public boolean isNonDerivedMeasure(EObject eObject, TransformationContext ctx) {
    if (!(eObject instanceof Measure)) {
        return false;
    }
    Measure measure = (Measure) eObject;
    return measure.getTerms().isEmpty();
}
```

## Context Attributes

**ETL:**
```etl
guard: generateActors and s.principal.isDefined()
```

**Zeta:**
```java
public boolean isUnmappedActorType(EObject eObject, TransformationContext ctx) {
    Boolean generateActors = ctx.getAttribute("generateActors");
    if (generateActors != null && !generateActors) {
        return false;
    }
    ActorType actor = (ActorType) eObject;
    return actor.getPrincipal() != null && !isMapped(actor.getPrincipal());
}
```

## Element ID Setting

**ETL:**
```etl
t.setId("(esm/" + s.getId() + ")/StringType");
```

**Zeta:**
```java
// Using helper method
setElementId(target, source, SUFFIX_STRING_TYPE);

// Helper method in TransformationHelper.java:
public static void setElementId(EObject target, EObject source, String suffix) {
    String id = "(esm/" + getEsmId(source) + ")/" + suffix;
    setXmiId(target, id);
}
```

## Equivalent/Resolution Lookup

**ETL:**
```etl
// Named rule equivalent
s.equivalent("CreateModel")

// Default equivalent
s.getPSMEquivalent()

// Type-specific equivalent
s.eContainer.getPSMEquivalent().packages.add(t);
```

**Zeta:**
```java
// Named rule lookup
ctx.executeParentRule("CreateModel", source);

// Type-specific equivalent via context
ctx.equivalent(source, TargetType.class);

// Extension method pattern
EsmModelExtensions.getPSMEquivalent(source, ctx);
EsmPackageExtensions.getPSMEquivalent((Package) container, ctx);
```

## Creating New Elements

**ETL:**
```etl
var security = new JUDOPSM!TransferObjectRelation();
security.setId("(esm/" + s.getId() + ")/MetadataType/Security");
security.name = "security";
```

**Zeta:**
```java
// For elements that need to be added to resource root
TransferObjectRelation security = ctx.createTarget(TransferObjectRelation.class);
// Note: ctx.createTarget() automatically adds to Resource.contents!

// For contained elements (use @Detached rule or ctx.create if available)
TransferObjectRelation security = ctx.create(TransferObjectRelation.class);
setElementId(security, source, "MetadataType/Security");
security.setName("security");
```

## Collection Operations

**ETL (collect):**
```etl
t.mimeTypes = s.mimeTypes.collect(m | m.type + "/" + m.subType);
```

**Zeta:**
```java
for (MimeType mimeType : source.getMimeTypes()) {
    target.getMimeTypes().add(mimeType.getType() + "/" + mimeType.getSubType());
}
```

**ETL (exists/select):**
```etl
s.attributes.exists(a | a.binding == attribute and a.defaultValue.isDefined())
```

**Zeta:**
```java
source.getAttributes().stream()
    .anyMatch(a -> a.getBinding() == attribute && a.getDefaultValue() != null);
```

## Type Checks

**ETL:**
```etl
s.isKindOf(ESM!EntityType)    // instanceof (includes subtypes)
s.isTypeOf(ESM!EntityType)    // exact type match
```

**Zeta:**
```java
source instanceof EntityType                    // isKindOf equivalent
source.getClass().equals(EntityType.class)      // isTypeOf equivalent
```

## Null Checks

**ETL:**
```etl
s.isDefined()      // not null
s.isUndefined()    // null
```

**Zeta:**
```java
source != null     // isDefined
source == null     // isUndefined
```

## Thread-Safe Collection Operations

When running in parallel mode, EMF ELists are not thread-safe. Use synchronized helpers:

```java
// In TransformationHelper.java:
public static void addToPackage(Package pkg, NamespaceElement element) {
    if (pkg != null && element != null) {
        synchronized (pkg.getElements()) {
            pkg.getElements().add(element);
        }
    }
}

public static void addPackageToModel(Model model, Package pkg) {
    if (model != null && pkg != null) {
        synchronized (model.getPackages()) {
            model.getPackages().add(pkg);
        }
    }
}
```

## Helper Classes Structure

Each transformation module typically has these extension/helper classes:

```
zeta/extensions/
├── TransformationHelper.java          # ID handling, thread-safe adds, createAndRegister
├── Esm<Type>Extensions.java           # Type-specific equivalent lookups
│   ├── EsmModelExtensions.java
│   ├── EsmPackageExtensions.java
│   ├── EsmEntityTypeExtensions.java
│   ├── EsmTransferObjectTypeExtensions.java
│   └── EsmTypeExtensions.java
└── EsmNamespaceElementExtensions.java # Parent namespace resolution
```

## Rule Name Constants

Define rule names as constants for type safety:

```java
public final class Esm2PsmTransformationRuleNames {
    // Namespace rules
    public static final String CREATE_NAMED_ELEMENT = "CreateNamedElement";
    public static final String CREATE_NAMESPACE_ELEMENT = "CreateNamespaceElement";
    public static final String CREATE_MODEL = "CreateModel";
    public static final String CREATE_PACKAGE = "CreatePackage";

    // Suffixes for ID generation
    public static final String SUFFIX_MODEL = "Model";
    public static final String SUFFIX_PACKAGE = "Package";
    public static final String SUFFIX_STRING_TYPE = "StringType";
    // ...
}
```

---

## Version History

| Date | Changes |
|------|---------|
| 2026-01-16 | Updated with learnings from TRANSFORMATION_PATTERNS.md: @lazy vs @Lazy @Greedy differences, @Detached annotation, orphan handling, testing workflow |
| 2026-01-16 | Initial extraction from AGENTS.md |
