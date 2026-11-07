# `sequence.etl`

Sequence rules. `@abstract CreateSequence` narrows `initialValue`, `increment`, `maximumValue` to `longValue()` and copies `cyclic`.
`CreateEntitySequence` (`ESM!EntitySequence` → `JUDOPSM!EntitySequence`) appends to the owning entity's `sequences`; `CreateNamespaceSequence` appends to the owning namespace's `elements`. Both copy `name` / `documentation` and stamp `(esm/<id>)/EntitySequence` or `/NamespaceSequence`.
Imports only `_importAll.eol` — it does not extend `CreateNamedElement`, so naming is set explicitly here.