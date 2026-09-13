# `transferObjectRelation.eol`

88 lines. Two equivalent-resolution operations mapping ESM relation members onto
`JUDOPSM!TransferObjectRelation`, plus the service-capability predicate surface
that the ETL modules and templates query per relation.

## Equivalent resolution

`@cached operation ESM!OneWayRelationMember getPSMTransferObjectRelationEquivalent(): JUDOPSM!TransferObjectRelation`

| Container | Condition | Rule name returned |
|---|---|---|
| `ESM!EntityType` | `memberType == STORED` and `isComposition()` | `CreateTransferObjectRelationForDefaultTransferObjectTypeFromOneWayRelationMemberContainment` |
| `ESM!EntityType` | `memberType == STORED`, not composition | `...FromOneWayRelationMemberNotContainment` |
| `ESM!EntityType` | otherwise | `...FromOneWayRelationMemberProperty` |
| `TransferObjectType` (not entity) | `memberType <> MAPPED` | `CreateTransferObjectRelationFromRelationOrProperty` |
| `TransferObjectType` (not entity) | MAPPED, binding is `OneWayRelationMember` STORED | `CreateTransferObjectRelationFromBoundToStoredOneWayRelationMember` |
| `TransferObjectType` (not entity) | MAPPED, binding is `OneWayRelationMember` DERIVED | `CreateTransferObjectRelationFromBoundToDerivedOneWayRelationMember` |
| `TransferObjectType` (not entity) | MAPPED, binding is `TwoWayRelationMember` | `CreateTransferObjectRelationFromBoundToTwoWayRelationMember` |

`@cached operation ESM!TwoWayRelationMember getPSMTransferObjectRelationEquivalent()` is
unconditional → `CreateTransferObjectRelationForDefaultTransferObjectTypeFromTwoWayRelationMember`.

## Capability predicates

All `@cached`, all thin delegations to the `esmUtils` native tool:

- on `ESM!ReferenceTypedElement`: `isGetRangeSupported`, `isListSupported`,
  `isCreateSupported`, `isValidateCreateSupported`, `isSetReferenceSupported`,
  `isUnsetReferenceSupported`, `isAddReferenceSupported`,
  `isRemoveReferenceSupported`, `isExportSupported`
- on `ESM!TransferObjectType`: `isGetTemplateSupported`

## Contracts

- The branch table is not exhaustive: a MAPPED one-way member whose `binding` is
  neither kind, or a member contained in neither an entity nor a transfer object
  type, falls off the end and returns undefined instead of throwing.
- Rule names are string literals resolved through `equivalent(...)`; renaming a
  rule in the `transformations/psm` modules breaks resolution silently.
- `@cached` freezes the first result per element — the predicates must stay pure
  and the model must not be mutated between calls.
- Predicate semantics live in `esmUtils`, not here; changing behaviour means
  changing the Java tool, not this file.
