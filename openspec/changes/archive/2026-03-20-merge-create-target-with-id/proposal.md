## Why

Every `ctx.createTarget(Type.class)` call in the ESM→PSM Zeta rule files is immediately followed by a `setElementId()` call to assign an ETL-compatible XMI ID. These two steps are inseparable yet written as separate statements ~30 times across the codebase, increasing noise and the chance of forgetting the ID assignment.

## What Changes

- Add `createTargetWithId(ctx, targetType, source, suffix)` to `TransformationHelper` — creates a target and sets its structured `(esm/<source-id>)/<suffix>` ID in one call.
- Add `createTargetWithRawId(ctx, targetType, rawId)` to `TransformationHelper` — creates a target and sets a raw pre-computed ID in one call.
- Replace all paired `createTarget` + `setElementId` call sites in rule files with the new helpers.

## Capabilities

### New Capabilities
- `create-target-with-id`: A pair of helper methods on `TransformationHelper` that merge target creation and XMI ID assignment into a single call, eliminating the repeated two-step pattern.

### Modified Capabilities

## Impact

- `TransformationHelper.java` — two new methods added.
- `ActorRules.java`, `DataRules.java`, `MeasureRules.java`, `NamespaceRules.java`, `TypeRules.java`, `OperationRules.java`, `ExpressionTypeRules.java` — call sites updated.
- No behaviour change; purely a refactor.
