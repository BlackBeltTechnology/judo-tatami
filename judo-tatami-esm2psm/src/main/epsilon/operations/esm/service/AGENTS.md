# AGENTS.md — `judo-tatami-esm2psm/src/main/epsilon/operations/esm/service`

Equivalent-resolution and capability-predicate operations for the ESM service
layer: transfer object types, their attributes and relations, operations and
input parameters. Every `getPSM*Equivalent()` here selects an ETL rule name by
branching on `memberType` / `operationType` / mapped-ness, so a rule rename in
the transformation modules silently turns a resolution into undefined.

| File | Purpose |
|---|---|
| `_importService.eol` | Entry import of the service operation library; imports `operation.eol`, `transferAttribute.eol`, `transferObjectRelation.eol`, `transferObjectType.eol`, `parameter.eol`. A new service operation file is invisible until listed here. |
| `operation.eol` | Resolves `ESM!Operation` to a `JUDOPSM!OperationDeclaration`. Exports `getPSMEquivalent()` and `getPSMTransferOperationEquivalent()`, both five-way branches over `operationType` × whether `eContainer` is an `ESM!EntityType`, each `throw "Unsupported operation type"` on an uncovered combination. Also `isUpdateAllowed()`/`isDeleteAllowed()`, false when `output` undefined. |
| `parameter.eol` | Resolves an input parameter's range accessor. Exports `@cached ESM!Parameter.getPSMRangeEquivalent(): JUDOPSM!ReferenceAccessor`, choosing `CreateNavigationPropertyForInputParameterRange` when the grandparent (`eContainer().eContainer()`) is mapped, else `CreateStaticNavigationForInputParameterRange`. Two container hops — parameter lives under the operation. |
| `transferAttribute.eol` | Resolves a data member to its PSM transfer attribute. Exports `getPSMTransferAttributeEquivalent()` branching on entity vs plain transfer object container and on STORED/DERIVED/MAPPED, and `isSortable()` — TRANSIENT never sortable, MAPPED requires a defined non-TRANSIENT binding, DERIVED requires a mapped container, and the type must be String/Numeric/Date/Timestamp/Time/Boolean/Enumeration. |
| `transferObjectRelation.eol` | Resolves relation members to PSM transfer object relations plus the service-capability predicates. Exports the `OneWayRelationMember`/`TwoWayRelationMember` `getPSMTransferObjectRelationEquivalent()` pair and the `esmUtils`-backed capability predicates. → see `transferObjectRelation.eol.AGENTS.md` |
| `transferObjectType.eol` | Resolves transfer object types and their supported services. Exports `getPSMEquivalent()` (`mapping` defined → `CreateMappedTransferObjectType`, else unmapped), `getPSMTransferObjectTypeEquivalent()` redirecting a pure `ESM!EntityType` to `CreateDefaultMappedTransferObjectTypeForEntity`, `getAllRelations()` (super types + self, flattened), `isRefresh`/`isUpdate`/`isDeleteSupported`. `getAllRelations` is `@cache`, not `@cached`. |
