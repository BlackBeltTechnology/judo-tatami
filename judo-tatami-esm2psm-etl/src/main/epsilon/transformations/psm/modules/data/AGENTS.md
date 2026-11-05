# AGENTS.md — esm2psm ETL data module

| File | Purpose |
|---|---|
| `entityType.etl` | Declares `CreateEntityType` (`ESM!EntityType` → `JUDOPSM!EntityType`, id `(esm/<id>)/EntityType`); maps `superEntityTypes` via `getPSMEquivalent()`, `defaultRepresentation` from `CreateDefaultMappedTransferObjectTypeForEntity`. → see `entityType.etl.AGENTS.md` |
| `primitiveTypedElement.etl` | Attribute side: `@abstract CreatePrimitiveTypedElement` maps `dataType` via `getPSMEquivalent()`; `CreateAttribute` (`memberType == STORED`) appends to container's PSM `attributes`. → see `primitiveTypedElement.etl.AGENTS.md` |
| `referenceTypedElement.etl` | Relation side: `@lazy @greedy CreateCardinalityForReferenceTypedElement` shares `JUDOPSM!Cardinality`; `CreateContainment`, `CreateAssociationEndWithPartner`/`WithoutPartner` append to `s.eContainer.getPSMEquivalent()` relations. → see `referenceTypedElement.etl.AGENTS.md` |
| `sequence.etl` | Sequence rules: `@abstract CreateSequence` narrows counter attrs to `longValue()`; `CreateEntitySequence`/`CreateNamespaceSequence` stamp `(esm/<id>)/EntitySequence` or `/NamespaceSequence` and append to owner. → see `sequence.etl.AGENTS.md` |
