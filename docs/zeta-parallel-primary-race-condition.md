# Zeta Framework Bug Report: @Primary Rule Duplicate Execution in Parallel Mode

## Summary

In parallel mode, `@Primary` rules can be executed multiple times for the same source element, creating duplicate target elements. This breaks the fundamental guarantee that each source element produces exactly one target element per rule.

## Affected Version

- `1.0.0.20260104_190813_6d26d11a_feature_JNG_6349_AddZetaValidatiob` (latest - REGRESSION)
- `1.0.0.20260104_150012_6d24b690_feature_JNG_6349_AddZetaValidatiob`
- `1.0.0.20260103_165621_ed513784_feature_JNG_6349_AddZetaValidatiob`

## Symptoms

**Failure Rate**: ~75% (6/8 runs failed in latest version)

### Version 1.0.0.20260104_190813 (REGRESSION)

```
Run 1: SUCCESS (12.57x faster)
Run 2: SUCCESS (11.27x faster)
Run 3: FAIL - Cardinality +2, TransferAttribute +2 (duplicates)
Run 4: FAIL - Cardinality -89, EnumerationMember -38 (MISSING elements!)
Run 5-8: ERROR (test failures)
```

**NEW ISSUE**: This version now causes **MISSING elements** (negative diff), not just duplicates.
This is a significant regression - the race condition is now causing data loss.

### Previous Version 1.0.0.20260104_150012

```
Run 9 (example failure):
  ETL elements:  22,134
  Zeta elements: 22,141    (7 extra elements)

Element types with duplicates:
  Cardinality ETL=6298 Zeta=6300 diff=2
```

The race condition affects multiple element types, not just Model. Each run may produce different duplicates depending on thread timing.

## Reproduction

### Test Case

```java
// RackInspectEsm2PsmComparisonTest.java
executeEsm2PsmTransformation(esm2PsmParameter()
        .esmModel(esmModel)
        .psmModel(zetaPsmModel)
        .parallel(true)  // FAILS - duplicate Model
        .transformationMode(TransformationMode.ZETA));
```

### Results

| Mode | Result | Model Count |
|------|--------|-------------|
| `parallel(false)` | ✅ PASS | 1 |
| `parallel(true)` | ❌ FAIL | 2 (duplicate) |

## Root Cause Analysis

### The Problematic Rule

```java
// NamespaceRules.java:129
@TransformRule(name = SUFFIX_MODEL)
@Transform(type = Model.class)
@Primary
@Extends(CREATE_NAMED_ELEMENT)
@Guard(method = "isModel")
public TransformFunction<Model, hu.blackbelt.judo.meta.psm.namespace.Model> createModel() {
    return (source, ctx) -> {
        hu.blackbelt.judo.meta.psm.namespace.Model target =
                createForNamedElement(source, ctx, hu.blackbelt.judo.meta.psm.namespace.Model.class);
        ctx.addToResource(target);
        target.setVersion(source.getVersion());
        return target;
    };
}
```

### Race Condition Scenario

```
Time    Thread A                          Thread B
────    ────────                          ────────
T1      Processing Package:entities       Processing Package:services
T2      Needs parent Model                Needs parent Model
T3      Calls getPSMEquivalent(Model)     Calls getPSMEquivalent(Model)
T4      → executeParentRule("Model")      → executeParentRule("Model")
T5      Framework checks cache: MISS      Framework checks cache: MISS
T6      Starts executing createModel()    Starts executing createModel()
T7      Creates Model target #1           Creates Model target #2
T8      Adds to cache                     Adds to cache (overwrites?)
T9      Returns Model #1                  Returns Model #2
T10     Adds package to Model #1          Adds package to Model #2
────    ────────                          ────────
Result: TWO Model elements in resource, packages split between them
```

### Call Chain Leading to Race

```
createPackage()
  └── EsmModelExtensions.getPSMEquivalent(container, ctx)
        └── ctx.executeParentRule(SUFFIX_MODEL, self)  // Line 63
              └── [RACE CONDITION HERE]
                    └── createModel() executed TWICE
```

### Additional Concern: Two Access Patterns for Model

Investigation found two different methods are used to access the Model target:

**Pattern 1: executeParentRule()** (EsmModelExtensions.java:63)
```java
// Called by getPSMEquivalent() from createPackage() and other primary rules
ctx.executeParentRule(SUFFIX_MODEL, self);
```
Call sites: `EsmPackageExtensions.java:111`, `EsmNamespaceElementExtensions.java:102`, `NamespaceRules.java:187`

**Pattern 2: ctx.equivalent()** (NamespaceRules.java:232, 273, 314)
```java
// Called by @Lazy rules to get the parent Model
ctx.equivalent(source, hu.blackbelt.judo.meta.psm.namespace.Model.class);
```
Call sites: `createGeneratedNavigationRootPackage()`, `createGeneratedDefaultTransferObjectTypeRootPackage()`, `createExtensionRootPackage()`

**Potential Issue**: If `executeParentRule(ruleName, source)` and `equivalent(source, targetType)`
use different cache keys or different caches, they may not find each other's cached results,
allowing the Model rule to execute multiple times.

## Expected Behavior

The Zeta framework should guarantee that `@Primary` rules are executed **exactly once** per source element, even in parallel mode. This requires:

1. **Atomic check-and-execute**: Before executing a rule, atomically check if execution is already in progress or completed
2. **Wait for in-flight execution**: If another thread is executing the same rule for the same source, wait for completion instead of starting a new execution
3. **Return cached result**: Always return the same target instance for the same (source, rule) pair

## Proposed Fix

### Option 1: Lock on (source, ruleName) pair

```java
// In TransformationExecutor or TransformationContext
public <T> T executeRule(String ruleName, EObject source) {
    RuleKey key = new RuleKey(source, ruleName);

    // Check cache first (fast path)
    T cached = cache.get(key);
    if (cached != null) return cached;

    // Acquire lock for this specific (source, rule) pair
    synchronized (getLockFor(key)) {
        // Double-check after acquiring lock
        cached = cache.get(key);
        if (cached != null) return cached;

        // Execute rule and cache result
        T result = doExecuteRule(ruleName, source);
        cache.put(key, result);
        return result;
    }
}
```

### Option 2: Use CompletableFuture for in-flight tracking

```java
private ConcurrentMap<RuleKey, CompletableFuture<Object>> inFlight = new ConcurrentHashMap<>();

public <T> T executeRule(String ruleName, EObject source) {
    RuleKey key = new RuleKey(source, ruleName);

    CompletableFuture<Object> future = inFlight.computeIfAbsent(key, k -> {
        return CompletableFuture.supplyAsync(() -> doExecuteRule(ruleName, source));
    });

    try {
        return (T) future.get();
    } finally {
        inFlight.remove(key, future);
    }
}
```

## Affected Methods

The following methods likely need synchronization:

1. `TransformationContext.executeParentRule(String ruleName, EObject source)`
2. `TransformationContext.equivalent(EObject source, Class<T> targetType)`
3. `TransformationExecutor.executeRule()` (or equivalent internal method)

## Workaround

Until the framework is fixed, use sequential mode:

```java
.parallel(false)  // Sequential mode - parallel has duplicate Model race condition
```

Sequential mode provides ~10x speedup over ETL (vs ~13x for parallel), which is still a significant improvement.

## Stability Test Results (Version 1.0.0.20260104_150012)

20-run stability test on RackInspect production model (22,134 elements):

```
Run  1: PASS - 22,134 elements
Run  2: PASS - 22,134 elements
Run  3: FAIL - ERROR
Run  4: PASS - 22,134 elements
Run  5: PASS - 22,134 elements
Run  6: PASS - 22,134 elements
Run  7: PASS - 22,134 elements
Run  8: PASS - 22,134 elements
Run  9: FAIL - 22,141 elements (Cardinality diff=2)
Run 10: PASS - 22,134 elements
Run 11: FAIL - ERROR
Run 12: FAIL - ERROR
Run 13: FAIL - ERROR
Run 14: PASS - 22,134 elements
Run 15: PASS - 22,134 elements
Run 16: PASS - 22,134 elements
Run 17: PASS - 22,134 elements
Run 18: PASS - 22,134 elements
Run 19: FAIL - ERROR
Run 20: PASS - 22,134 elements

Result: 15/20 PASS (75%), 5/20 FAIL (25%)
```

## Test Commands

```bash
# Run stability test (20 iterations)
for i in {1..20}; do echo "Run $i:"; \
  mvn test -pl judo-tatami-esm2psm \
    -Dtest=RackInspectEsm2PsmComparisonTest#compareEtlAndZetaTransformations \
    -q 2>&1 | grep -E "(elements|PASS|FAIL|diff=)"; done

# Single run with parallel mode
mvn test -pl judo-tatami-esm2psm \
    -Dtest=RackInspectEsm2PsmComparisonTest#compareEtlAndZetaTransformations \
    -Djudo.test.comparison.xmiIds=true

# Verify sequential mode works (100% stable)
# (modify test to use .parallel(false) first)
```

## Related Issues

- Previous race condition (fixed): Missing packages (`entities`, `services`) due to `executeParentRule()` returning null
- Current issue: Duplicate Model due to lack of execution deduplication

## References

- Test file: `judo-tatami-esm2psm/src/test/java/.../RackInspectEsm2PsmComparisonTest.java`
- Model rule: `judo-tatami-esm2psm/src/main/java/.../zeta/rules/NamespaceRules.java:129`
- Extension calling executeParentRule: `judo-tatami-esm2psm/src/main/java/.../zeta/extensions/EsmModelExtensions.java:63`
