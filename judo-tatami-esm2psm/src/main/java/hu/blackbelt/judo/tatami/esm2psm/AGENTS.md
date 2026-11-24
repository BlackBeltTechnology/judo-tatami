# AGENTS.md — `judo-tatami-esm2psm/src/main/java/hu/blackbelt/judo/tatami/esm2psm`

ESM → PSM transformation core. Epsilon-free: runs Zeta in-process; the legacy ETL
engine lives in add-on `judo-tatami-esm2psm-etl` (entry `.etl.Esm2Psm`, scripts) and
is reached only through `Esm2PsmEtlEngine` + `EtlEngineRegistry`.

| File | Purpose |
|---|---|
| `Esm2PsmEtlEngine.java` | SPI for the ETL engine. `ARTIFACT_COORDINATES = "hu.blackbelt.judo.tatami:judo-tatami-esm2psm-etl"`; `Esm2PsmTransformationTrace execute(EsmModel, PsmModel, Logger, Esm2PsmWork.Esm2PsmWorkParameter)`. Implemented by add-on `Esm2PsmEtlEngineImpl`; resolved via `EtlEngineRegistry.require(...)`. See change: split-etl-artifacts. |
| `Esm2PsmTransformationTrace.java` | `TransformationTrace` holding `esmModel` + `psmModel` and exactly one trace — ETL `Map<EObject,List<EObject>>` or Zeta `TransformationTrace`; `isZetaTrace()` tells which, `getTransformationTrace()` flattens Zeta entries into the legacy map, deduping targets per source (identity; Zeta emits one entry per (source, rule[, discriminator])). `fromModelsAndTrace(...)` sniffs the first non-whitespace byte to choose JSON (Zeta) or XMI (ETL). Source type other than `EsmModel` throws. See change: split-etl-artifacts (esm-itest Zeta fixes). |
| `Esm2PsmWork.java` | `AbstractTransformationWork` step; routes on `transformationMode` (default `ZETA`); ETL + Zeta→ETL fallback go through `EtlEngineRegistry` (`Esm2PsmEtlEngine`). Ctors `(ctx)`, `(ctx, Esm2PsmWorkParameter)`. → see `Esm2PsmWork.java.AGENTS.md` See change: split-etl-artifacts, yaml-pipeline-adoption-blockers (dead Zeta→ETL `UnsupportedOperationException` catch removed). |
| `Esm2PsmZeta.java` | Zeta engine driver: registers the eight ESM rule classes, runs `TransformationExecutor` in ETL-compatibility mode, always sequential (`effectiveParallel` → false), post-processes. → see `Esm2PsmZeta.java.AGENTS.md` After `executor.transform` runs `Esm2PsmCanonicalOrder.apply(ctx, sourceElements, psmResource)` before `applyPendingXmiIds`; pass 2 warns on containment-position ids (`isPositionalId`), exposes `getLastPositionalIds()`. See change: deterministic-zeta-esm2psm (JNG-6431) |
