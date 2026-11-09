## ADDED Requirements

### Requirement: No containment-position XMI ids for rule targets

Every element added to a multi-valued containment list by a Zeta ESM → PSM rule SHALL receive a rule-based XMI id. The fallback that derives `<ancestor id>/<Feature>/<index>` from the containment position SHALL NOT produce any id for the transformed model; `applyPendingXmiIds` SHALL log a warning listing such ids, and `Esm2PsmZeta#getLastPositionalIds()` SHALL return them.

#### Scenario: No positional ids on Northwind and rackinspect
- **WHEN** Northwind (and rackinspect, when available) is transformed with Zeta
- **THEN** `getLastPositionalIds()` is empty

#### Scenario: Export operation for relation has ETL ids
- **WHEN** an ESM RelationFeature with export support is transformed by `CreateExportOperationForRelation`
- **THEN** the BoundOperation has XMI id `(esm/<relation-id>)/ExportOperationForRelation`, its input `…/ExportOperationForRelation/Input` with cardinality `…/Input/Cardinality`, and its output `…/ExportOperationForRelation/Output` with cardinality `…/Output/Cardinality`

#### Scenario: Export transfer operation nested ids use ETL suffixes
- **WHEN** an ESM RelationFeature with export support is transformed by `CreateExportTransferOperationForRelation`
- **THEN** its behaviour, input, output and cardinalities have ids `(esm/<relation-id>)/ExportTransferOperationForRelation/Behaviour`, `/Input`, `/Input/Cardinality`, `/Output`, `/Output/Cardinality`

#### Scenario: In-place unbound operation parameters come from CreateParameter
- **WHEN** a STATIC ESM operation on a non-entity transfer object type is transformed by `CreateInPlaceUnboundOperation`
- **THEN** its input, output and fault parameters have ids `(esm/<parameter-id>)/Parameter` with cardinalities `(esm/<parameter-id>)/CardinalityForParameter`, and each fault cardinality equals the ESM parameter's cardinality
