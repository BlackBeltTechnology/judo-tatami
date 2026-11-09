# `OperationRules.java`

Transforms ESM operations and access points into PSM bound, instance, transfer, and range operations including validation, list, and export variants.

Exports `createBoundOperation`, `createOperationBody`, `createInstanceOperation`, `createListOperationForRelation`, `createRefreshOperationForTransferObjectType`, and `createUpdateOperationForTransferObjectType`.

Generates synthetic CRUD operations for relation features.

Ids (JNG-6431): every list member needs a rule-based id — `CreateExportOperationForRelation` sets `(esm/<rel>)/ExportOperationForRelation[/Input|/Output][/Cardinality]`; `CreateInPlaceUnboundOperation` reuses `CreateParameter` results instead of inline parameters. See change: deterministic-zeta-esm2psm
