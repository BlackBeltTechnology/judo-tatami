# AGENTS.md — `judo-tatami-esm2psm-etl/src/main/epsilon/operations/esm/data`

EOL operation library resolving ESM data-model elements to their generated JUDOPSM
counterparts during the ESM→PSM ETL run.

| File | Purpose |
|---|---|
| `_importData.eol` | Aggregator import point for data operations. Imports `entityType.eol` and `associationEnd.eol` only; declares no operation itself. Transformation modules import this file instead of the individual ones, so a new data operation file is invisible until listed here. |
| `associationEnd.eol` | Resolves an ESM relation to its PSM association end. Exports `@cached operation ESM!TwoWayRelationMember getPSMEquivalent(): JUDOPSM!AssociationEnd`, delegating to `self.equivalent("CreateAssociationEndWithPartner")`. Returns null unless that named ETL rule already ran on `self`; `@cached` freezes the first result per element. |
| `entityType.eol` | Resolves an ESM entity to its PSM entity type. Exports `@cached operation ESM!EntityType getPSMEquivalent(): JUDOPSM!EntityType`, delegating to `self.equivalent("CreateEntityType")`. Depends on rule name `CreateEntityType` staying in sync with the ETL module; renaming that rule silently yields null. |
