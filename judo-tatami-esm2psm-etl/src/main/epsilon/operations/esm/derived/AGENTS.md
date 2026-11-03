# AGENTS.md — `judo-tatami-esm2psm-etl/src/main/epsilon/operations/esm/derived`

Accessor-resolution operations for derived/default-valued ESM members: decides
whether a member's default or range expression lands on a mapped transfer object
(data/navigation property) or on an unmapped one (static data/navigation).

| File | Purpose |
|---|---|
| `_importDerived.eol` | Entry import of the derived operation library; imports `referenceAccessor.eol` and `primitiveAccessor.eol` only. `esm/_importAll.eol` loads this file, so a new derived operation file stays invisible until listed here. |
| `primitiveAccessor.eol` | Attribute-side accessor rules. Exports `@cached` `ESM!DataMember.getPSMDefaultEquivalent()` branching on `eContainer().isMapped()` between `CreateDataPropertyForTransferAttributeDefaultValue` and `CreateStaticDataForTransferAttributeDefaultValue`, plus `isNotDerived()`, `isDefaultExpressionSupported()` and `isGetUploadTokenSupported()`. A MAPPED member bound to a DERIVED member counts as derived. |
| `referenceAccessor.eol` | Relation-side accessor rules. Exports `@cached` `ESM!RelationFeature.getPSMRangeEquivalent()` and `getPSMDefaultEquivalent()`, each branching on `eContainer().isMapped()` between navigation-property and static-navigation rule names, plus `isNotDerived()` and `isDefaultExpressionSupported()` — supported only when `target.isMapped()` and the trimmed expression is non-empty. |
