# create-target-with-id Specification

## Purpose
TBD - created by archiving change merge-create-target-with-id. Update Purpose after archive.
## Requirements
### Requirement: createTargetWithId merges target creation and suffix-based ID assignment
`TransformationHelper` SHALL provide a static method `createTargetWithId(ctx, targetType, source, suffix)` that creates a target element and sets its XMI ID to `"(esm/<source-id>)/<suffix>"` **atomically** by delegating to `ctx.createTarget(targetType, id)`, returning the created element. The ID SHALL be assigned before the element is visible to any other rule.

#### Scenario: Creates element with correct ETL-compatible ID
- **WHEN** `createTargetWithId(ctx, EntityType.class, sourceEntity, "EntityType")` is called
- **THEN** the returned element is an instance of `EntityType`
- **THEN** its XMI ID equals `"(esm/<sourceEntity-xmi-id>)/EntityType"`

#### Scenario: ID is set atomically at creation time
- **WHEN** `createTargetWithId` is called
- **THEN** the implementation delegates to `ctx.createTarget(targetType, id)` (the overload with ID parameter)
- **THEN** no separate `setElementId` call is made after `createTarget`

### Requirement: createTargetWithRawId merges target creation and raw ID assignment
`TransformationHelper` SHALL provide a static method `createTargetWithRawId(ctx, targetType, rawId)` that creates a target element and sets its XMI ID to the given raw string **atomically** by delegating to `ctx.createTarget(targetType, rawId)`, returning the created element.

#### Scenario: Creates element with the provided raw ID atomically
- **WHEN** `createTargetWithRawId(ctx, Package.class, "(esm/_abc)/_generated_navigations")` is called
- **THEN** the returned element is an instance of `Package`
- **THEN** its XMI ID equals `"(esm/_abc)/_generated_navigations"`
- **THEN** the implementation delegates to `ctx.createTarget(targetType, rawId)` directly

### Requirement: All bare createTarget+setElementId pairs in rule files are replaced
Every call site in `ActorRules`, `DataRules`, `MeasureRules`, `NamespaceRules`, `TypeRules`, `OperationRules`, and `ExpressionTypeRules` where `ctx.createTarget()` is immediately followed by `setElementId()` SHALL be replaced with the appropriate helper. `createAndRegisterWithRuleName` / `createAndRegister` call sites SHALL remain unchanged.

#### Scenario: No bare createTarget + setElementId pairs remain in rule files
- **WHEN** the rule files are inspected after the refactor
- **THEN** no `ctx.createTarget()` call is immediately followed by a separate `setElementId()` call on the same variable

