## ADDED Requirements

### Requirement: createTargetWithId merges target creation and suffix-based ID assignment
`TransformationHelper` SHALL provide a static method `createTargetWithId(ctx, targetType, source, suffix)` that creates a target element via `ctx.createTarget(targetType)` and immediately sets its XMI ID to `"(esm/<source-id>)/<suffix>"` via `ctx.setElementId()`, returning the created element.

#### Scenario: Creates element with correct ETL-compatible ID
- **WHEN** `createTargetWithId(ctx, EntityType.class, sourceEntity, "EntityType")` is called
- **THEN** the returned element is an instance of `EntityType`
- **THEN** its XMI ID equals `"(esm/<sourceEntity-xmi-id>)/EntityType"`

#### Scenario: Delegates to existing setElementId logic
- **WHEN** the helper is called with a valid source and suffix
- **THEN** the ID format matches exactly what `setElementId(target, source, suffix, ctx)` produces

### Requirement: createTargetWithRawId merges target creation and raw ID assignment
`TransformationHelper` SHALL provide a static method `createTargetWithRawId(ctx, targetType, rawId)` that creates a target element via `ctx.createTarget(targetType)` and immediately sets its XMI ID to the given raw string via `ctx.setElementId()`, returning the created element.

#### Scenario: Creates element with the provided raw ID
- **WHEN** `createTargetWithRawId(ctx, Package.class, "(esm/_abc)/_generated_navigations")` is called
- **THEN** the returned element is an instance of `Package`
- **THEN** its XMI ID equals `"(esm/_abc)/_generated_navigations"`

### Requirement: All bare createTarget+setElementId pairs in rule files are replaced
Every call site in `ActorRules`, `DataRules`, `MeasureRules`, `NamespaceRules`, `TypeRules`, `OperationRules`, and `ExpressionTypeRules` where `ctx.createTarget()` is immediately followed by `setElementId()` SHALL be replaced with the appropriate helper. `createAndRegisterWithRuleName` / `createAndRegister` call sites SHALL remain unchanged.

#### Scenario: No bare createTarget + setElementId pairs remain in rule files
- **WHEN** the rule files are inspected after the refactor
- **THEN** no `ctx.createTarget()` call is immediately followed by a separate `setElementId()` call on the same variable
