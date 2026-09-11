# AGENTS.md — `judo-tatami-esm2psm/src/main/epsilon/operations`

Root of the shared EOL operation library used by the ESM→PSM ETL transformation:
element identity, cached discriminated equivalents, and the import aggregator.

| File | Purpose |
|---|---|
| `_importAll.eol` | Aggregator pulling the whole operation library into one import. Imports `id.eol`, `equivalentDiscriminated.eol` and `esm/_importAll.eol`. Transformation modules import this file only; adding an operation file here is required for it to be visible to ETL rules. |
| `equivalentDiscriminated.eol` | Resolves one source element to several PSM targets under distinct discriminator IDs. Exports `Any.equivalentDiscriminated(transformation, id, discriminator)` and its 2-arg form defaulting id to `(esm/<id>)/<transformation>`. Looks up `__cacheMap` by `<id>/(discriminator/<d>)`, else calls `equivalent(transformation)` and `ecoreUtil.copy` when that instance already owns another ID. Throws on undefined self or cached ID mismatch. |
| `id.eol` | Element identity over the EMF resource. Exports `Any.getId()`, `Any.setId(id)`, and `normalizeCompoundImplId(baseId, subClassId)` delegating to Native `hu.blackbelt.judo.tatami.esm2psm.zeta.extensions.TransformationHelper`. `setId` rewrites `__originalMap`/`__cacheMap` entries; both throw when self is undefined or not yet attached to an `eResource`. |
