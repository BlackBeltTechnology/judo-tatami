# judo-tatami-esm2psm-etl/src/main/java/hu/blackbelt/judo/tatami/esm2psm/etl
ETL entry point of the ESM→PSM stage plus its engine adapter. Sub-package `.etl` keeps core and add-on split-package free.
| File | Purpose |
|---|---|
| `Esm2Psm.java` | Engine-selecting facade (moved from core, package `.etl`). → see `Esm2Psm.java.AGENTS.md` See change: split-etl-artifacts. |
| `Esm2PsmEtlEngineImpl.java` | Implements core `Esm2PsmEtlEngine`. Ctor `()` resolves scripts via `Esm2Psm.calculateEsm2PsmTransformationScriptURI()`; ctor `(URI scriptRoot)` for OSGi. `execute(...)` runs `Esm2Psm.executeEsm2PsmTransformation` with `transformationMode(ETL)` and the Work parameter values; `log` may be `null`. Loaded by `ServiceLoader` or `Esm2PsmEtlEngineComponent`. See change: split-etl-artifacts. |
