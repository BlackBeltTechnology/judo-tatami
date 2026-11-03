# `entityType.etl`

Declares `CreateEntityType` (`ESM!EntityType` → `JUDOPSM!EntityType`, extends `CreateNamespaceElement`), id `(esm/<id>)/EntityType`.
Copies `abstract`, resolves every `s.generalizations` target through `getPSMEquivalent()` into `superEntityTypes`, and sets `defaultRepresentation` from the equivalent `CreateDefaultMappedTransferObjectTypeForEntity`.
Contract: supertypes must be transformable or `superEntityTypes` gets nulls.