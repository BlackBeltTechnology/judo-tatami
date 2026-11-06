# `esmToPsm.etl`

Root ETL module of the ESM→PSM transformation. It declares no rule of its own —
it imports every rule module and owns the `pre` / `post` blocks that frame the run.

## Imports (the rule set of the run)

`modules/namespace/namespace.etl`, `modules/type/type.etl`,
`modules/constraint/invariantConstraint.etl`, `modules/data/entityType.etl`,
`modules/data/primitiveTypedElement.etl`, `modules/data/referenceTypedElement.etl`,
`modules/data/sequence.etl`, `modules/measure/measure.etl`,
`modules/derived/expressionType.etl`, `modules/derived/primitiveAccessor.etl`,
`modules/derived/referenceAccessor.etl`, `modules/service/transferObjectType.etl`,
`modules/service/transferAttribute.etl`, `modules/service/transferObjectRelation.etl`,
`modules/service/operation.etl`, `modules/actor/actorType.etl`.

Removing or renaming an import silently drops those rules from the transformation.

## `pre`

Seeds `__cacheMap` and `__originalMap` as `ConcurrentMap` instances used by the
equivalence/caching helpers of the imported modules.

## `post` — inheritance flattening

Uses native `org.eclipse.emf.ecore.util.EcoreUtil` for copying.

For each `ESM!TransferObjectType` and each descendant returned by
`esmUtils.getAllDescendantsOfTransferObjectType`:

- copies missing `attributes` and `relations` of the PSM equivalent into the
  subclass, skipping any whose `name` already exists on the subclass;
- copies operations, excluding behaviours `REFRESH`, `UPDATE_INSTANCE`,
  `VALIDATE_UPDATE`, `DELETE_INSTANCE`, `GET_PRINCIPAL`, `GET_METADATA`,
  `GET_TEMPLATE`; a cloned `UnboundOperation` with `initializer == true` is
  demoted to `initializer = false`;
- copies missing `CreateQueryOrderingEnumeration` members and
  `CreateQueryCustomizerType` relations onto the subclass equivalents.

Every clone is re-stamped `"(<sourceId>)_(<subclassId>)"` — including nested
`cardinality`, `input`, `output`, `behaviour` and `faults` elements — so xmiids
stay unique. Compound operation implementation ids go through
`normalizeCompoundImplId(id, subclassId)`, which sorts discriminator segments so
the id does not depend on traversal order.

Static bindings (`JUDOPSM!StaticData`, `JUDOPSM!StaticNavigation`) on a mapped
subclass are re-pointed at a per-subclass `DataProperty` / `NavigationProperty`
named `_<name>_<ownerFQName with "::" replaced by "_">`, reused when one already
exists on the mapping target.

## `post` — fixups

- rebinds `TransferOperationBehaviour.owner` to the containing type's own
  relation (`TransferObjectRelation` owners) or own operation
  (`VALIDATE_OPERATION_INPUT`), matched by `name`;
- any `EnumerationType` holding a member with `ordinal == -1` gets sequential
  ordinals assigned from `0` across all its members.

## Contracts

- Guarded by the globals `generateDefaultTransferObjectTypes` and
  `generateBehaviours`; when false, the corresponding equivalents are `null` and
  the matching flattening branch is skipped.
- Flattening runs in `post`, so it observes the fully transformed PSM model —
  rules must not rely on subclass members existing during the rule phase.
