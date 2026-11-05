# Zeta PSM2ASM: Missing Parameterized Annotation Rules & Test Coverage Gap

## Status

- **Bug**: Fixed in `judo-tatami-base` (TransferObjectRules.java, StaticRules.java)
- **Test gap**: Open — programmatic Demo model does not exercise parameterized expression paths

## Problem Summary

The Zeta PSM2ASM transformation was missing `parameterized` annotations on `TransferAttribute` and `TransferObjectRelation` elements when the binding had a parameterized getter expression. This single omission caused a **cascading failure** that killed the entire downstream pipeline (Expression, Script, RDBMS, Liquibase).

The bug went undetected by the existing STRICT comparison test (`Psm2AsmDualTransformationTest`) because it uses a programmatic `Demo` model that contains **no parameterized getter expressions**. The guard conditions that trigger the missing rules were never exercised.

## The Two Missing Rules

| ETL Rule | Source Type | Guard | Creates |
|----------|------------|-------|---------|
| `CreateTransferAttributeParameterizedAnnotation` | `TransferAttribute` | `binding instanceof PrimitiveAccessor && parameterType != null` | `ExtendedMetadata/parameterized` on EAttribute |
| `CreateTransferObjectRelationParameterizedAnnotation` | `TransferObjectRelation` | `binding instanceof ReferenceAccessor && parameterType != null` | `ExtendedMetadata/parameterized` on EReference |

The **static** equivalents in `StaticRules.java` were implemented correctly — only the transfer object variants were missing.

## Impact Cascade

```
Missing parameterized annotation on TransferAttribute/TransferObjectRelation
  ↓
ASM model: 16 annotation differences vs ETL (STRICT mode)
  ↓
Asm2ExpressionWork calls AsmModelAdapter.getTransferAttributeParameterType()
  → looks for "parameterized" annotation with "type" detail → NOT FOUND → returns null
  ↓
JqlExpressionBuilder gets null inputParameterType
  → JqlNavigationTransformer.findBase("input") → resolveVariable("input") fails
  ↓
"Unknown symbol: input" → JqlExpressionBuildException
  ↓
Asm2ExpressionWork fails → SequentialFlow stops
  ↓
Keycloak, Script, RDBMS, Liquibase stages all SKIPPED
```

## Affected Elements (Real Northwind Model)

These elements have parameterized getter expressions that require the annotation:

| Transfer Object | Feature | Parameter Type | Binding Type |
|----------------|---------|---------------|--------------|
| `AuthInternalAP` | `internationalOrdersFrom` | `TimestampQueryParameter` | ReferenceAccessor |
| `InternationalOrderInfo` | `heavyProducts` | `WeightQueryParameter` | ReferenceAccessor |
| `InternationalOrderInfo` | `hasMoreProductsThan` | `IntegerQueryParameter` | ReferenceAccessor |
| `OrderInfo` | `heavyProducts` | `WeightQueryParameter` | ReferenceAccessor |
| `OrderInfo` | `hasMoreProductsThan` | `IntegerQueryParameter` | ReferenceAccessor |

Each missing annotation manifests as 2 diffs in STRICT comparison (annotation list size mismatch + missing annotation element), totaling **16 annotation differences**.

## Root Cause Analysis

### Bug 1 — Inline parameterized annotation with wrong guard scope

ETL defines the parameterized annotation rules as **standalone rules** with broad guards:

```
rule CreateTransferAttributeParameterizedAnnotation
    transform s : JUDOPSM!TransferAttribute
    to t : ASM!EAnnotation {
        guard: s.binding.isDefined()
           and s.binding.isKindOf(JUDOPSM!PrimitiveAccessor)
           and s.binding.getterExpression.parameterType.isDefined()
    }
```

The guard checks **only** binding type + parameterType existence. It does NOT check the container type.

Zeta initially **inlined** this logic inside `createDataReferenceBinding()` and `createNavigationReferenceBinding()`, which have **stricter guards** that also check container type:

```java
// hasDataBinding guard (STRICTER than ETL):
(container instanceof UnmappedTransferObjectType && binding instanceof PrimitiveAccessor) ||
(container instanceof MappedTransferObjectType && binding instanceof StaticData)
```

This missed cases where a `MappedTransferObjectType` has a `PrimitiveAccessor` or `ReferenceAccessor` binding (as opposed to StaticData/StaticNavigation). In those cases, the ETL standalone rule fires, but the Zeta inlined code is never reached.

### Bug 2 — Wrong equivalent lookup in StaticRules

`StaticRules.java` used a named-rule lookup for the parameter type:

```java
// WRONG — only finds EntityType results:
EClass paramType = ctx.equivalent(parameterType, CREATE_ENTITY_CLASS);

// CORRECT — finds any TransferObjectType → EClass mapping:
EClass paramType = ctx.equivalent(parameterType, EClass.class);
```

The `parameterType` is typically an `UnmappedTransferObjectType` (like `IntegerQueryParameter`), not an `EntityType`. The named rule `CREATE_ENTITY_CLASS` never matches, so `paramType` was always `null`.

## Fix Applied

### Fix 1 — Standalone parameterized rules (TransferObjectRules.java)

Extracted inline code into two standalone `@Greedy` rules matching ETL guards exactly:

```java
@TransformRule(name = CREATE_TRANSFER_ATTRIBUTE_PARAMETERIZED_ANNOTATION)
@Guard(method = "hasPrimitiveAccessorWithParameterType")
@Transform(type = TransferAttribute.class)
@To(type = EAnnotation.class)
@Greedy
public TransformFunction<TransferAttribute, EAnnotation>
        createTransferAttributeParameterizedAnnotation() { ... }

@TransformRule(name = CREATE_TRANSFER_OBJECT_RELATION_PARAMETERIZED_ANNOTATION)
@Guard(method = "hasReferenceAccessorWithParameterType")
@Transform(type = TransferObjectRelation.class)
@To(type = EAnnotation.class)
@Greedy
public TransformFunction<TransferObjectRelation, EAnnotation>
        createTransferObjectRelationParameterizedAnnotation() { ... }
```

### Fix 2 — Type-based equivalent lookup (StaticRules.java)

Changed from named-rule to type-based equivalent (2 occurrences):

```java
// Before:
ctx.equivalent(parameterType, CREATE_ENTITY_CLASS)

// After:
ctx.equivalent(parameterType, EClass.class)
```

## Why STRICT Comparison Didn't Catch It

```
┌─────────────────────────────────────────────────────────────────────┐
│               THE TEST COVERAGE GAP                                 │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  Psm2AsmDualTransformationTest (STRICT comparison)                 │
│    ↓                                                                │
│  Uses: hu.blackbelt.model.northwind.Demo.fullDemo()                │
│    ↓                                                                │
│  The programmatic Demo model has NO parameterized getter            │
│  expressions (no withParameterType() calls anywhere)               │
│    ↓                                                                │
│  Guard: binding.getterExpression.parameterType.isDefined()          │
│    → ALWAYS FALSE for this model                                   │
│    ↓                                                                │
│  Missing Zeta rules never fire. ETL rules never fire either.       │
│    ↓                                                                │
│  Both produce identical output → STRICT comparison: PASS           │
│                                                                     │
│  ═══════════════════════════════════════════════════════════════    │
│                                                                     │
│  REAL Northwind (compiled from JUDO DSL, in judo-tatami-tests)     │
│    ↓                                                                │
│  HAS parameterized getter expressions:                              │
│    - internationalOrdersFrom(TimestampQueryParameter)               │
│    - heavyProducts(WeightQueryParameter)                            │
│    - hasMoreProductsThan(IntegerQueryParameter)                     │
│    ↓                                                                │
│  Guard fires → ETL creates annotations → Zeta doesn't             │
│    ↓                                                                │
│  16 diffs → cascade → "Unknown symbol: input"                      │
│                                                                     │
│  But this model is only tested via full pipeline (Zeta-only)       │
│  or via Psm2AsmDiscoveryComparisonTest (tagged "performance",      │
│  not in standard CI)                                                │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### Model Coverage Matrix

| Model | Parameterized Expressions | DUAL Comparison Test | In CI | Bug Detectable |
|-------|--------------------------|---------------------|-------|----------------|
| `Demo.fullDemo()` (programmatic) | **None** | `Psm2AsmDualTransformationTest` | Yes | No |
| Real Northwind (DSL-compiled) | **5+ features** | None | - | - |
| External models (discovery) | Varies | `Psm2AsmDiscoveryComparisonTest` | No (`@Tag("performance")`) | Yes, but not run |

The programmatic `Demo` model is a simplified representation that covers the common transformation paths but misses edge cases like parameterized expressions. The real DSL-compiled models exercise these paths, but no DUAL ETL-vs-Zeta comparison runs against them in CI.

## Lesson Learned

### 1. Don't inline standalone ETL rules into rules with narrower guards

When porting ETL rules to Zeta, each standalone rule should become a standalone `@Greedy` Zeta rule with an equivalent guard. Inlining rule A's logic inside rule B inherits B's guard constraints, silently dropping elements that pass A's guard but not B's.

```
CORRECT:
  ETL: rule A (guard: X)        → Zeta: standalone @Greedy rule A (guard: X)
  ETL: rule B (guard: X and Y)  → Zeta: standalone @Greedy rule B (guard: X and Y)

ANTI-PATTERN:
  ETL: rule A (guard: X)        → Zeta: inlined inside rule B
  ETL: rule B (guard: X and Y)  → Zeta: rule B contains A's logic
                                         ↑ A's logic only runs when Y is also true!
```

### 2. Programmatic test models create false confidence

The `Demo.fullDemo()` model passes STRICT comparison but doesn't exercise all guard paths. A comparison test that always passes provides no signal — it creates the **illusion** of coverage while real-world models diverge silently.

### 3. External model comparison tests should be in CI

`Psm2AsmDiscoveryComparisonTest` (tagged `performance`) would have caught this bug if it ran against any model with parameterized expressions. Moving at least one such model into the standard test suite would close the coverage gap.

## Recommendations

1. **Add parameterized expressions to Demo model**: Add at least one `TransferAttribute` and one `TransferObjectRelation` with `withParameterType()` to `Demo.fullDemo()` so that `Psm2AsmDualTransformationTest` exercises the parameterized annotation rules.

2. **Run discovery comparison in CI**: Either untag `Psm2AsmDiscoveryComparisonTest` from `performance` or create a dedicated CI-enabled test that runs DUAL comparison against the real Northwind model.

3. **Systematic ETL-to-Zeta guard audit**: Compare every ETL rule's guard with its Zeta equivalent to identify other cases where Zeta guards are stricter than ETL. The pattern (inlining into stricter-guarded rules) may have been applied elsewhere.

## Pipeline Comparison Results After Fix

| Stage | Before Fix | After Fix |
|-------|-----------|-----------|
| PSM | EQUIVALENT | EQUIVALENT |
| ASM | 16 differences | **EQUIVALENT** |
| Measure | EQUIVALENT | EQUIVALENT |
| Keycloak | EQUIVALENT | **EQUIVALENT** |
| Expression | SKIPPED (crash) | DIFFERENT (ordering) |
| Script | SKIPPED (crash) | DIFFERENT (24 diffs) |
| RDBMS | SKIPPED (crash) | DIFFERENT (XMI ID naming) |
| Liquibase | SKIPPED (crash) | DIFFERENT (XMI ID naming) |

## Files Modified

- `judo-tatami-base/judo-tatami-psm2asm/src/main/java/.../zeta/rules/TransferObjectRules.java`
  - Removed inline parameterized code from `createDataReferenceBinding()`
  - Removed inline parameterized code from `createNavigationReferenceBinding()`
  - Added `createTransferAttributeParameterizedAnnotation()` rule + guard
  - Added `createTransferObjectRelationParameterizedAnnotation()` rule + guard

- `judo-tatami-base/judo-tatami-psm2asm/src/main/java/.../zeta/rules/StaticRules.java`
  - Changed `ctx.equivalent(parameterType, CREATE_ENTITY_CLASS)` to
    `ctx.equivalent(parameterType, EClass.class)` (2 occurrences)

## Related

- Existing bug report: `judo-tatami-base/docs/zeta-parameterized-annotation-bug.md`
- ETL source: `transferObject.etl` lines 265-285 and 335-355
- ETL source: `static.etl` lines 60-81 and 247-268
- Similar pattern: `docs/zeta-extends-primary-rules.md` (guard bypass via @Extends)
- MappedActorType cache pollution: same class of bug (Zeta divergence undetected by synthetic tests)
