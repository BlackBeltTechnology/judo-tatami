## Context

The Zeta ESM→PSM rule files follow this invariant: every `ctx.createTarget()` call must be immediately followed by `TransformationHelper.setElementId()` (or `ctx.setElementId()`) to produce an ETL-compatible XMI ID. Without it, the element gets a wrong auto-derived ID that breaks transformation trace resolution.

There are ~30 such pairs across 7 rule files. `TransformationHelper` already has a heavier combined helper (`createAndRegisterWithRuleName`) for the caching + inheritance path, but no lightweight version for the simple non-cached cases.

## Goals / Non-Goals

**Goals:**
- Add two lightweight helpers to `TransformationHelper` that merge the two steps.
- Replace every bare `createTarget` + `setElementId` pair in the rule files.
- Zero behaviour change — purely mechanical refactor.

**Non-Goals:**
- Changing `createAndRegisterWithRuleName` or `createAndRegister` (they already handle this internally).
- Changing `createForNamespaceElement` / `createForNamedElement` (callers set IDs with custom logic after the call; merging would lose that flexibility).
- Changing the ID format or semantics.

## Decisions

**Two overloads, not one**

Rule sites split into two shapes:
1. Suffix-based: `setElementId(target, source, SUFFIX, ctx)` → produces `"(esm/<source-id>)/<suffix>"`
2. Raw string: `ctx.setElementId(target, rawId)` (used in `NamespaceRules` for `_generated_navigations` etc.)

Adding one method per shape avoids overloading on `String` vs `EObject` which would be confusing.

```java
// Shape 1
public static <T extends EObject> T createTargetWithId(
        TransformationContext ctx, Class<T> targetType, EObject source, String suffix)

// Shape 2
public static <T extends EObject> T createTargetWithRawId(
        TransformationContext ctx, Class<T> targetType, String rawId)
```

Both delegate to existing `ctx.createTarget()` and `ctx.setElementId()` — no new logic.

**Placement in TransformationHelper**

These belong alongside `createAndRegister` in the "creation helpers" section of `TransformationHelper`, not in the rule files, to keep the same DRY pattern already established there.

## Risks / Trade-offs

- [Risk] Mechanical search-and-replace across 7 files could miss a site or introduce a typo.
  → Mitigation: Tests already cover transformation output; running the existing test suite after the refactor confirms correctness.

- [Risk] Some `createTarget` calls that intentionally do NOT set an ID (fallback derivation cases) could be wrongly converted.
  → Mitigation: Only convert explicit pairs where `setElementId` immediately follows `createTarget`. Leave standalone `createTarget` calls untouched.

## Open Questions

None — this is a pure refactor with a clear mechanical transformation.
