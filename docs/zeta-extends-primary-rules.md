# Zeta Framework: @Extends with Primary Rules

## Problem Statement

When a `@Primary` rule uses `@Extends` to reference another `@Primary` rule, the Zeta framework may invoke the parent rule automatically, **bypassing the guard check**. This causes duplicate element creation if both rules add elements to the same container.

## Symptoms

- Validation errors like: "Named element X is not unique in its container"
- Duplicate elements in collections (e.g., units added twice to a measure)
- Tests pass with ETL but fail with Zeta

## Root Cause

The Zeta framework's `@Extends` annotation triggers automatic parent rule execution. When the parent is a `@Primary` rule with a guard:

1. Framework matches child rule (guard passes)
2. Framework sees `@Extends(PARENT_RULE)`, invokes parent rule
3. **Parent rule's guard is NOT checked** during this invocation
4. Both child and parent execute, creating duplicates

## Anti-Pattern (DO NOT USE)

```java
// Parent rule - has guard to exclude DurationUnit
@TransformRule(name = CREATE_UNIT)
@Primary
@Transform(type = Unit.class)
@Extends(CREATE_NAMED_ELEMENT)
@Guard(method = "isBasicUnit")  // Returns false for DurationUnit
public TransformFunction<Unit, PsmUnit> createUnit() {
    return (source, ctx) -> {
        PsmUnit target = createForNamedElement(source, ctx, PsmUnit.class);
        // ... set properties ...
        psmMeasure.getUnits().add(target);  // Adds to parent
        return target;
    };
}

// Child rule - WRONG: extends a @Primary rule
@TransformRule(name = "CreateDurationUnit")
@Primary
@Transform(type = DurationUnit.class)
@Extends(CREATE_UNIT)  // <-- PROBLEM: Parent is @Primary, not @Abstract
@Guard(method = "isDurationUnit")
public TransformFunction<DurationUnit, PsmDurationUnit> createDurationUnit() {
    return (source, ctx) -> {
        PsmDurationUnit target = createForNamedElement(source, ctx, PsmDurationUnit.class);
        // ... set properties ...
        psmMeasure.getUnits().add(target);  // Also adds to parent
        return target;
    };
}
```

**Result**: DurationUnit is added twice to `psmMeasure.getUnits()`.

## Correct Pattern

### Option 1: Extend an @Abstract Rule (Recommended)

Change `@Extends` to reference an `@Abstract` rule instead of a `@Primary` rule, and inline the parent logic:

```java
// Parent rule stays unchanged
@TransformRule(name = CREATE_UNIT)
@Primary
@Transform(type = Unit.class)
@Extends(CREATE_NAMED_ELEMENT)
@Guard(method = "isBasicUnit")
public TransformFunction<Unit, PsmUnit> createUnit() {
    return (source, ctx) -> {
        PsmUnit target = createForNamedElement(source, ctx, PsmUnit.class);
        target.setSymbol(source.getSymbol());
        target.setRateDividend(source.getRateDividend());
        target.setRateDivisor(source.getRateDivisor());
        psmMeasure.getUnits().add(target);
        setElementId(target, source, SUFFIX_UNIT, ctx);
        return target;
    };
}

// Child rule - CORRECT: extends @Abstract rule, inlines parent logic
@TransformRule(name = "CreateDurationUnit")
@Primary
@Transform(type = DurationUnit.class)
@Extends(CREATE_NAMED_ELEMENT)  // <-- Extend abstract rule, not primary
@Guard(method = "isDurationUnit")
public TransformFunction<DurationUnit, PsmDurationUnit> createDurationUnit() {
    return (source, ctx) -> {
        // Create target via helper (handles NamedElement properties)
        PsmDurationUnit target = createForNamedElement(source, ctx, PsmDurationUnit.class);

        // Inline CreateUnit logic
        target.setSymbol(source.getSymbol());
        target.setRateDividend(source.getRateDividend());
        target.setRateDivisor(source.getRateDivisor());
        psmMeasure.getUnits().add(target);

        // DurationUnit-specific logic
        target.setUnitType(convertDurationType(source.getUnitType()));

        setElementId(target, source, SUFFIX_DURATION_UNIT, ctx);
        return target;
    };
}
```

### Option 2: Use Helper Methods for Shared Logic

Extract shared logic into helper methods instead of relying on rule inheritance:

```java
// Helper method for unit-specific logic
private void applyUnitProperties(Unit source, PsmUnit target, TransformationContext ctx) {
    target.setSymbol(source.getSymbol());
    target.setRateDividend(source.getRateDividend());
    target.setRateDivisor(source.getRateDivisor());

    EObject container = source.eContainer();
    if (container instanceof Measure) {
        PsmMeasure psmMeasure = ctx.equivalent((Measure) container, PsmMeasure.class);
        if (psmMeasure != null) {
            psmMeasure.getUnits().add(target);
        }
    }
}

// Parent rule
@TransformRule(name = CREATE_UNIT)
@Primary
@Transform(type = Unit.class)
@Extends(CREATE_NAMED_ELEMENT)
@Guard(method = "isBasicUnit")
public TransformFunction<Unit, PsmUnit> createUnit() {
    return (source, ctx) -> {
        PsmUnit target = createForNamedElement(source, ctx, PsmUnit.class);
        applyUnitProperties(source, target, ctx);
        setElementId(target, source, SUFFIX_UNIT, ctx);
        return target;
    };
}

// Child rule
@TransformRule(name = "CreateDurationUnit")
@Primary
@Transform(type = DurationUnit.class)
@Extends(CREATE_NAMED_ELEMENT)
@Guard(method = "isDurationUnit")
public TransformFunction<DurationUnit, PsmDurationUnit> createDurationUnit() {
    return (source, ctx) -> {
        PsmDurationUnit target = createForNamedElement(source, ctx, PsmDurationUnit.class);
        applyUnitProperties(source, target, ctx);  // Reuse helper
        target.setUnitType(convertDurationType(source.getUnitType()));
        setElementId(target, source, SUFFIX_DURATION_UNIT, ctx);
        return target;
    };
}
```

## Rule Hierarchy Guidelines

```
@Abstract Rules (safe to extend)
├── CreateNamedElement        - Sets name, documentation
└── CreateNamespaceElement    - Extends NamedElement, adds to parent namespace

@Primary Rules (DO NOT extend from other @Primary rules)
├── CreateUnit               - Extends CreateNamedElement
├── CreateDurationUnit       - Extends CreateNamedElement (NOT CreateUnit)
├── CreateNumericType        - Extends CreateNamespaceElement
└── CreateMeasuredType       - Extends CreateNamespaceElement (NOT CreateNumericType)
```

## Checklist for New Rules

When creating a child rule that shares logic with a parent:

1. [ ] Is the parent rule `@Abstract`? If yes, safe to use `@Extends`
2. [ ] Is the parent rule `@Primary`? If yes:
   - [ ] Change `@Extends` to reference an `@Abstract` ancestor instead
   - [ ] Inline the parent's logic in the child rule
   - [ ] Or extract shared logic to helper methods
3. [ ] Verify guards are mutually exclusive between parent and child
4. [ ] Run both ETL and Zeta tests to verify no duplicates

## Affected Rules in ESM2PSM

| Child Rule | Original @Extends | Fixed @Extends |
|------------|-------------------|----------------|
| CreateDurationUnit | CREATE_UNIT | CREATE_NAMED_ELEMENT |
| CreateMeasuredType | CREATE_NUMERIC_TYPE | CREATE_NAMESPACE_ELEMENT |

## Testing

After fixing, run comparison tests to ensure ETL and Zeta produce identical output:

```bash
mvn test -pl judo-tatami-esm2psm -Dtest=RackInspectEsm2PsmComparisonTest
mvn test -pl judo-tatami-esm2psm -Dtest=Esm2PsmEtlZetaComparisonTest
```
