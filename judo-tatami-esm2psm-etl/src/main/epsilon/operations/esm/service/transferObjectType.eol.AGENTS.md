# `transferObjectType.eol`

Resolves transfer object types and their supported services.
Exports `getPSMEquivalent()` (`mapping` defined → `CreateMappedTransferObjectType`, else unmapped), `getPSMTransferObjectTypeEquivalent()` redirecting a pure `ESM!EntityType` to `CreateDefaultMappedTransferObjectTypeForEntity`, `getAllRelations()` (super types + self, flattened), `isRefresh`/`isUpdate`/`isDeleteSupported`.
`getAllRelations` is `@cache`, not `@cached`.