# AGENTS.md — `judo-tatami-esm2psm-etl/src/main/epsilon/operations/esm/namespace`

Equivalent-resolution operations for ESM namespaces: the primary model/package
mirror plus the two synthetic package trees (generated default transfer objects,
extensions) that the ESM→PSM transformation creates alongside it.

| File | Purpose |
|---|---|
| `_importNamespace.eol` | Entry import of the namespace operation library; imports `namespace.eol` only. `esm/_importAll.eol` loads this file, so a new namespace operation file must be added here to be visible. |
| `namespace.eol` | Resolves namespaces to three parallel PSM package trees via `getPSMEquivalent()` on `ESM!Model`/`ESM!Package` plus the generated-DTO and extension namespace equivalents. → see `namespace.eol.AGENTS.md` |
