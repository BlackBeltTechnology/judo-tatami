# AGENTS.md — `judo-tatami-esm2psm-etl/src/main/epsilon/transformations/psm/modules/derived`

ETL transformation rules mapping ESM derived elements, accessors, expressions, and range/navigation properties to JUDOPSM model elements.

| File | Purpose |
| --- | --- |
| `expressionType.etl` | ESM constraints/accessors → JUDOPSM expression types. Exports `CreateLogicalExpressionTypeForInvariantConstraint`, getter rules for data properties, ranges, bindings, and `CreateFilterExpressionForMappedActorType`. → see `expressionType.etl.AGENTS.md` |
| `primitiveAccessor.etl` | Derived ESM data members/static data → JUDOPSM `DataProperty`/`StaticData` with getters. Exports `CreateDataProperty`, `CreateStaticData`, and the ForTransferAttribute... binding/default variants. → see `primitiveAccessor.etl.AGENTS.md` |
| `referenceAccessor.etl` | Derived ESM relations/static navigations/ranges/bindings → JUDOPSM `NavigationProperty`, `StaticNavigation`, `Cardinality`. Exports `CreateNavigationProperty`, `CreateStaticNavigation`, and their range/binding variants. → see `referenceAccessor.etl.AGENTS.md` |
