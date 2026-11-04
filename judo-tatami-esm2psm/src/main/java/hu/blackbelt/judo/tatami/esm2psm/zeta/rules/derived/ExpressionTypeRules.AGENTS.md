# `ExpressionTypeRules.java`

Builds lazy PSM `DataExpressionType`, `ReferenceExpressionType`, and `LogicalExpressionType` instances for invariant constraints, getter expressions, transfer attribute defaults, and actor type filters.

Exports rule methods `createLogicalExpressionTypeForInvariantConstraint`, `createGetterExpressionForDataProperty`, `createGetterExpressionForNavigationProperty`, and `createFilterExpressionForMappedActorType`.

Invoked on-demand by structural transformation rules via `ctx.equivalent()`.