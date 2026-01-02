# Zeta Framework Parallel Execution Fixes Specification

## Overview

This document specifies the fixes required in the Zeta Transformation Framework to enable correct parallel execution for large-scale model transformations.

**Current Zeta Version:** 1.0.0.20260102_171606

**Status:** ✅ **PARALLEL MODE WORKING** - All issues resolved!

## Test Results (Version 1.0.0.20260102_171606)

| Model | Expected | Actual | Speedup | Status |
|-------|----------|--------|---------|--------|
| Northwind | 3,660 | 3,660 | ~15x | ✅ Pass |
| RackInspect | 22,134 | 22,134 | 12.7-15.8x | ✅ Pass (3/3 runs) |

### RackInspect Parallel Mode Results (3 consecutive runs)

| Run | ETL Time | Zeta Time | Speedup | Elements | Status |
|-----|----------|-----------|---------|----------|--------|
| 1 | 34,176 ms | 2,159 ms | **15.83x** | 22,134 | ✅ Structurally equivalent |
| 2 | 25,059 ms | 1,917 ms | **13.07x** | 22,134 | ✅ Structurally equivalent |
| 3 | 23,296 ms | 1,835 ms | **12.70x** | 22,134 | ✅ Structurally equivalent |

All runs produce **100% deterministic, structurally equivalent results**.

---

## Historical Test Results

### Version 1.0.0.20260102_141328 (Race Condition - Fixed)

| Model | Expected | Actual | Status |
|-------|----------|--------|--------|
| Northwind | 3,660 | 3,660 | ✅ Pass |
| RackInspect | 22,134 | 22,138-22,148 | ❌ Non-deterministic (+4 to +14 duplicates) |

The atomic cache lookup fix was incomplete.

## Issue Summary

| Issue | Severity | Component | Description |
|-------|----------|-----------|-------------|
| #1 | Critical | ElementResolutionCache | Non-atomic cache lookup causes duplicate element creation |
| #2 | Critical | DeferredEObject | Proxied objects in resource cause serialization failure |
| #3 | Medium | OperationQueue | Proxy references not unwrapped before commit |

---

## Issue #1: Non-Atomic Cache Lookup

### Problem

In `TransformationExecutor.executeEagerRulesFor()`, the cache lookup and rule execution are not atomic:

```java
// Current code (TransformationExecutor.java, lines ~714-742)
private void executeEagerRulesFor(EObject source) {
    for (TransformRuleDescriptor rule : rules) {
        // Check if already transformed (idempotent)
        EObject cached = context.getElementResolutionCache().getByRule(source, rule.getName());
        if (cached != null) continue;  // <-- Race window starts here

        // ... guard checks ...

        // Execute rule and cache result
        EObject target = rule.execute(source, context);  // <-- Multiple threads execute
        if (target != null) {
            context.getElementResolutionCache().addMapping(
                    source, rule.getName(), target, rule.isPrimary());
        }
    }
}
```

**Race Condition:**
1. Thread A checks cache for (source S, rule R) → cache miss
2. Thread B checks cache for (source S, rule R) → cache miss
3. Thread A executes rule, creates target T1
4. Thread B executes rule, creates target T2 (duplicate!)
5. Both add to cache (last one wins, but both T1 and T2 exist in model)

### Evidence

```
RackInspect model:
- Expected: 22,134 elements
- Actual:   22,147 elements (parallel mode)
- Duplicates: +13 elements
```

### Required Fix

Implement atomic get-or-create pattern in `ElementResolutionCache`:

```java
// File: ElementResolutionCache.java

/**
 * Atomically get existing element or create new one.
 * Uses per-(source, ruleName) locking to prevent duplicate creation
 * while allowing unrelated transformations to proceed in parallel.
 *
 * @param source the source element
 * @param ruleName the rule name
 * @param creator supplier to create the element if not cached
 * @param <T> the target type
 * @return the cached or newly created element
 */
public <T extends EObject> T getOrCreate(
        EObject source,
        String ruleName,
        Supplier<T> creator) {

    CacheKey key = new CacheKey(source, ruleName);

    // Fast path: check cache without locking
    T cached = getByRule(source, ruleName);
    if (cached != null) {
        return cached;
    }

    // Slow path: acquire lock for this specific (source, rule) pair
    ReentrantLock lock = locks.computeIfAbsent(key, k -> new ReentrantLock());
    lock.lock();
    try {
        // Double-check after acquiring lock
        cached = getByRule(source, ruleName);
        if (cached != null) {
            return cached;
        }

        // Create element while holding lock
        T result = creator.get();
        if (result != null) {
            addMapping(source, ruleName, result, false);
        }
        return result;
    } finally {
        lock.unlock();
    }
}

private static class CacheKey {
    final EObject source;
    final String ruleName;

    CacheKey(EObject source, String ruleName) {
        this.source = source;
        this.ruleName = ruleName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CacheKey)) return false;
        CacheKey that = (CacheKey) o;
        return source == that.source && Objects.equals(ruleName, that.ruleName);
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(source) * 31 +
               (ruleName != null ? ruleName.hashCode() : 0);
    }
}

private final ConcurrentHashMap<CacheKey, ReentrantLock> locks = new ConcurrentHashMap<>();
```

### Update TransformationExecutor

```java
// File: TransformationExecutor.java

private void executeEagerRulesFor(EObject source) {
    for (TransformRuleDescriptor rule : rules) {
        // Skip checks...
        if (rule.isLazy() || rule.isAbstract()) continue;

        // Use atomic get-or-create instead of check-then-execute
        context.getElementResolutionCache().getOrCreate(
            source,
            rule.getName(),
            () -> {
                // Guard check inside creator (after lock acquired)
                if (!rule.evaluateGuard(source, context)) {
                    return null;
                }
                if (!rule.appliesTo(source)) {
                    return null;
                }

                // Execute rule
                return rule.execute(source, context);
            }
        );
    }
}
```

---

## Issue #2: Proxy Serialization Failure

### Problem

When deferred writes mode is enabled, `createTarget()` returns proxied EObjects. If these proxies end up in the target resource (via `addToResource()` or staging), EMF serialization fails:

```
java.lang.ClassCastException: class DeferredEList cannot be cast to class InternalEList
    at XMLSaveImpl.saveContainedMany(XMLSaveImpl.java:2410)
```

**Root Cause:**
- `DeferredEObject.createProxy()` wraps EObjects in JDK dynamic proxies
- `getXxxList()` on a proxy returns `DeferredEList` (not `InternalEList`)
- EMF's XMI serializer expects `InternalEList` for containment features

### Evidence

```java
// In DeferredEObject.invoke()
if (methodName.startsWith("get") && feature.isMany()) {
    return getWrappedList(feature);  // Returns DeferredEList
}

// DeferredEList does NOT implement InternalEList
public class DeferredEList<E> implements EList<E> {
    // Missing: InternalEList interface
}
```

### Required Fixes

#### Fix 2a: Unwrap proxies in commitStagedElements()

```java
// File: TransformationContext.java

void commitStagedElements() {
    Resource targetResource = targetResourceSet.getResources().get(0);

    for (StagedElement element : elementsToCommit) {
        EObject obj = element.element;

        // CRITICAL: Unwrap if proxy before adding to resource
        EObject realObj = DeferredEObject.unwrap(obj);

        if (element.isRootElement && realObj.eContainer() == null) {
            targetResource.getContents().add(realObj);
        }
        // ... rest of method
    }
}
```

#### Fix 2b: Unwrap proxies in addToResource()

```java
// File: TransformationContext.java

public void addToResource(EObject element) {
    if (element == null) return;

    // Unwrap if proxy
    EObject realElement = DeferredEObject.unwrap(element);

    if (stagingEnabled.get()) {
        long sequence = creationSequence.getAndIncrement();
        elementOrder.put(realElement, sequence);
        stagedElements.offer(new StagedElement(realElement, true, sequence));
    } else {
        // ... direct add
    }
}
```

#### Fix 2c: Make DeferredEList implement InternalEList (Alternative)

If proxies must remain in the model, `DeferredEList` should implement `InternalEList`:

```java
// File: DeferredEList.java

public class DeferredEList<E> implements EList<E>, InternalEList<E> {

    @Override
    public boolean addAllUnique(Collection<? extends E> collection) {
        // Delegate to real list after unwrapping
        return realList.addAll(unwrapAll(collection));
    }

    @Override
    public void addUnique(E object) {
        realList.add(unwrap(object));
    }

    // ... implement other InternalEList methods
}
```

---

## Issue #3: Proxy References Not Unwrapped

### Problem

When deferred operations are committed, reference values may still be proxies:

```java
// DeferredEObject.handleSet() stores raw value (could be proxy)
private void handleSet(EStructuralFeature feature, Object value) {
    pendingValues.put(feature, value);  // value might be proxy

    if (feature instanceof EReference) {
        EObject refValue = (EObject) value;  // Could be proxy
        queue.add(new EMFOperation.SetReferenceOp(
                delegate, feature, refValue, queue.nextSequence()));
    }
}
```

### Current Partial Fix

`SetReferenceOp.apply()` already unwraps single references:

```java
@Override
public void apply() {
    Object realValue = value;
    if (value instanceof DeferredEObject.ProxyMarker) {
        realValue = ((DeferredEObject.ProxyMarker) value).getDelegate();
    }
    target.eSet(feature, realValue);
}
```

### Required Additional Fixes

#### Fix 3a: Unwrap in DeferredEList operations

```java
// File: DeferredEList.java

@Override
public boolean add(E element) {
    // Unwrap before recording operation
    E realElement = DeferredEObject.unwrap(element);

    queue.add(new EMFOperation.AddToListOp(
            owner, feature, realElement, -1, queue.nextSequence()));

    // Also unwrap for pending values (read-after-write consistency)
    pendingAdditions.add(realElement);
    return true;
}
```

#### Fix 3b: Comprehensive unwrap in commit phase

```java
// File: TransformationContext.java

public int commitDeferredOperations() {
    int applied = operationQueue.commit();

    // After commit, ensure no proxies remain in the model
    unwrapAllProxiesInModel();

    return applied;
}

private void unwrapAllProxiesInModel() {
    if (targetResourceSet.getResources().isEmpty()) return;

    Resource resource = targetResourceSet.getResources().get(0);
    TreeIterator<EObject> iterator = resource.getAllContents();

    while (iterator.hasNext()) {
        EObject element = iterator.next();

        // Check all references for proxies
        for (EReference ref : element.eClass().getEAllReferences()) {
            if (ref.isMany()) {
                EList<EObject> list = (EList<EObject>) element.eGet(ref);
                for (int i = 0; i < list.size(); i++) {
                    EObject item = list.get(i);
                    if (item instanceof DeferredEObject.ProxyMarker) {
                        list.set(i, ((DeferredEObject.ProxyMarker) item).getDelegate());
                    }
                }
            } else {
                Object value = element.eGet(ref);
                if (value instanceof DeferredEObject.ProxyMarker) {
                    element.eSet(ref, ((DeferredEObject.ProxyMarker) value).getDelegate());
                }
            }
        }
    }
}
```

---

## Testing Requirements

### Test 1: Atomic Cache Operations

```java
@Test
void getOrCreateIsAtomicUnderConcurrentAccess() throws Exception {
    ElementResolutionCache cache = new ElementResolutionCache();
    EObject source = createTestElement();
    AtomicInteger creationCount = new AtomicInteger(0);

    // Run 100 threads trying to create for same (source, rule)
    ExecutorService executor = Executors.newFixedThreadPool(100);
    List<Future<EObject>> futures = new ArrayList<>();

    for (int i = 0; i < 100; i++) {
        futures.add(executor.submit(() ->
            cache.getOrCreate(source, "TestRule", () -> {
                creationCount.incrementAndGet();
                return createTargetElement();
            })
        ));
    }

    // All should return the same instance
    Set<EObject> results = futures.stream()
            .map(f -> f.get())
            .collect(Collectors.toSet());

    assertEquals(1, results.size(), "All threads should get same instance");
    assertEquals(1, creationCount.get(), "Creator should only be called once");
}
```

### Test 2: No Proxies in Serialized Model

```java
@Test
void modelContainsNoProxiesAfterCommit() throws Exception {
    TransformationContext ctx = createContext();
    ctx.enableDeferredWrites();

    // Run transformation
    runTransformation(ctx);
    ctx.commitDeferredOperations();

    // Verify no proxies in model
    Resource resource = ctx.getTargetResourceSet().getResources().get(0);
    TreeIterator<EObject> iterator = resource.getAllContents();

    while (iterator.hasNext()) {
        EObject element = iterator.next();
        assertFalse(element instanceof DeferredEObject.ProxyMarker,
                "Element should not be a proxy: " + element);

        for (EReference ref : element.eClass().getEAllReferences()) {
            Object value = element.eGet(ref);
            if (value instanceof EObject) {
                assertFalse(value instanceof DeferredEObject.ProxyMarker,
                        "Reference value should not be a proxy");
            }
        }
    }

    // Verify serialization works
    assertDoesNotThrow(() -> resource.save(null));
}
```

### Test 3: Parallel Mode Element Count

```java
@Test
void parallelModeProducesCorrectElementCount() throws Exception {
    // Run sequential
    int sequentialCount = runTransformation(parallel=false);

    // Run parallel multiple times
    for (int i = 0; i < 10; i++) {
        int parallelCount = runTransformation(parallel=true);
        assertEquals(sequentialCount, parallelCount,
                "Parallel run " + i + " should produce same element count");
    }
}
```

---

## Implementation Priority

| Priority | Fix | Effort | Impact |
|----------|-----|--------|--------|
| 1 | #1: Atomic getOrCreate() | Medium | Critical - Fixes duplicate elements |
| 2 | #2a: Unwrap in commitStagedElements() | Low | Critical - Enables deferred writes |
| 3 | #2b: Unwrap in addToResource() | Low | High - Prevents proxy leakage |
| 4 | #3b: Post-commit proxy cleanup | Medium | Medium - Safety net |
| 5 | #2c: InternalEList implementation | High | Low - Alternative approach |

---

## Success Criteria

1. **Correctness:** Parallel mode produces identical element count to sequential mode
2. **No duplicates:** Same source element always maps to same target element
3. **Serializable:** Model can be saved without ClassCastException
4. **Deterministic:** Multiple parallel runs produce identical results
5. **Performance:** Parallel mode is at least 2x faster than sequential

---

## Appendix: Affected Files

| File | Changes Required |
|------|------------------|
| `ElementResolutionCache.java` | Add `getOrCreate()` method with per-key locking |
| `TransformationExecutor.java` | Use `getOrCreate()` instead of check-then-execute |
| `TransformationContext.java` | Unwrap proxies in `addToResource()`, `commitStagedElements()`, add `unwrapAllProxiesInModel()` |
| `DeferredEList.java` | Unwrap elements before recording operations |
| `DeferredEObject.java` | (No changes needed - unwrap() already exists) |
