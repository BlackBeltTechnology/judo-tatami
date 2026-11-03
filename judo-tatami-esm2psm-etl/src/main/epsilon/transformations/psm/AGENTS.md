# AGENTS.md — esm2psm ETL entry point

| File | Purpose |
|---|---|
| `esmToPsm.etl` | Root ETL module of ESM→PSM: imports every rule module under `modules/`, declares no rule itself, and owns `pre` (seeds `__cacheMap` / `__originalMap`) plus the `post` inheritance-flattening pass that copies attributes, relations and operations down to transfer-object descendants with re-stamped xmiids. → see `esmToPsm.etl.AGENTS.md` |
