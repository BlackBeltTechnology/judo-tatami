# AGENTS.md — `judo-tatami-esm2psm/src/main/java/hu/blackbelt/judo/tatami/esm2psm`

ESM → PSM transformation entry points. Two engines live side by side: the legacy
Epsilon ETL path and the Java-native Zeta path, selected per call by
`TransformationMode`.

| File | Purpose |
|---|---|
| `Esm2Psm.java` | Engine-selecting facade. `executeEsm2PsmTransformation(Esm2PsmParameter)` switches on `transformationMode`: `ZETA` delegates to `Esm2PsmZeta`, `ETL` runs `esmToPsm.etl` through an Epsilon `ExecutionContext`, `DUAL` warns and falls back to ETL, anything else throws `IllegalArgumentException`. `calculateEsm2PsmTransformationScriptURI()` resolves `tatami/esm2psm/transformations/psm/` in dirs, jars, and bundles. |
| `Esm2PsmTransformationTrace.java` | `TransformationTrace` holding `esmModel` + `psmModel` and exactly one trace — ETL `Map<EObject,List<EObject>>` or Zeta `TransformationTrace`; `isZetaTrace()` tells which, `getTransformationTrace()` flattens Zeta entries into the legacy map. `fromModelsAndTrace(...)` sniffs the first non-whitespace byte to choose JSON (Zeta) or XMI (ETL). Source type other than `EsmModel` throws. |
| `Esm2PsmWork.java` | `AbstractTransformationWork` step. `execute()` demands an `EsmModel` in the `TransformationContext` — absent one throws `IllegalArgumentException` — builds a `PsmModel` when missing, then routes on `Esm2PsmWorkParameter.transformationMode` (default `ZETA`; `UnsupportedOperationException` falls back to ETL) and puts the trace back into the context. `main(esm, name, psm, validate)` runs it as a one-step workflow. |
| `Esm2PsmZeta.java` | Zeta engine driver: registers the eight ESM rule classes, runs `TransformationExecutor` in ETL-compatibility mode, post-processes. → see `Esm2PsmZeta.java.AGENTS.md` |
