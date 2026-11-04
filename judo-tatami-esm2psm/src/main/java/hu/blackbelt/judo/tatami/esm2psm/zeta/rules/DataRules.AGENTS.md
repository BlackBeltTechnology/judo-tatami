# `DataRules.java`

Transforms ESM entities, attributes, relations, sequences, and invariants into PSM structural elements. Exports `createEntityType`, `createPrimitiveTypedElement`, `createContainment`, `createAssociationEndWithPartner`, `createEntitySequence`, `createInvariantConstraint`.

Inline-built derived getters (`GetterExpressionForDataProperty` → `DataExpressionType`, `GetterExpressionForNavigationProperty` → `ReferenceExpressionType`) set `parameterType` from `source.getInput()` via `EsmTransferObjectTypeExtensions.getPSMTransferObjectTypeEquivalent(input, ctx)`; skipped when input or equivalent is null. ETL parity: `expressionType.etl` `t.parameterType = s.input.getPSMTransferObjectTypeEquivalent()`; `ServiceRules` already did this. Before: parameterized entity query getters lost input type → asm2expression "Unknown symbol: input".

Test: `Esm2PsmZetaGetterParameterTypeTest` (plain input, inherited input, derived relation).

See change: split-etl-artifacts (esm-itest Zeta fixes).
