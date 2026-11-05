# AGENTS.md — `judo-tatami-esm2psm-etl/src/main/epsilon/operations/esm/actor`

Equivalent-resolution operations for ESM actors: picks which ETL rule produced
the PSM counterpart of an `ActorType` or one of its `Access` members.

| File | Purpose |
|---|---|
| `_importActor.eol` | Entry import of the actor operation library; imports `actorType.eol` only. `esm/_importAll.eol` loads this file, so a new actor operation file must be added here to be visible. |
| `actorType.eol` | Maps ESM actor elements to PSM equivalents by rule name; `ESM!ActorType.getPSMEquivalent()` branches on defined/mapped `principal`; rule names must match the ETL module or `equivalent` yields undefined. → see `actorType.eol.AGENTS.md` |
