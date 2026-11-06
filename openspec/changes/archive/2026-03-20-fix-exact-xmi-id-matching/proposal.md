## Why

The XMI ID comparison test (`compareXmiIds` with `exactMatch=true`) still fails with 2 differences after the `merge-create-target-with-id` refactor. Two root causes remain: (1) the new `createTargetWithId` helpers have a subtle race window because they call `createTarget()` then `setElementId()` separately, and (2) `OperationBody` discriminated clones are assembled with entity discriminators in different order between ETL and Zeta, producing mismatched ID chains.

## What Changes

- **`createTargetWithId` and `createTargetWithRawId` become atomic** — delegate to `ctx.createTarget(type, id)` (the overload that sets the ID at creation time) instead of the two-step `createTarget() + setElementId()` sequence.
- **OperationBody discriminator ordering fixed** — the Zeta rules that iterate over entity types and call `CreateDefaultMappedTransferObjectTypeForEntity` must iterate in a sorted, deterministic order matching ETL's tree-traversal order.

## Capabilities

### New Capabilities

### Modified Capabilities
- `create-target-with-id`: Helper methods now use the atomic `ctx.createTarget(type, id)` overload, eliminating the post-creation ID mutation and its associated race window.

## Impact

- `TransformationHelper.java` — `createTargetWithId` and `createTargetWithRawId` implementations updated.
- `OperationRules.java` — iteration over entity types sorted before `executeParentRule("CreateDefaultMappedTransferObjectTypeForEntity")` calls.
- `Esm2PsmEtlZetaComparisonTest#compareXmiIds` passes with 0 differences after the fix.
