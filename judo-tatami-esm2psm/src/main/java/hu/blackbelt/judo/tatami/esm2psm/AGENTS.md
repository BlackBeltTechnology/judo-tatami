# AGENTS.md — `judo-tatami-esm2psm/src/main/java/hu/blackbelt/judo/tatami/esm2psm`

ESM → PSM transformation entry points. Two engines live side by side: the legacy
Epsilon ETL path and the Java-native Zeta path, selected per call by
`TransformationMode`.

| File | Purpose |
|---|---|
| `Esm2Psm.java` | Engine-selecting facade: `executeEsm2PsmTransformation(Esm2PsmParameter)` switches on `transformationMode` (`ZETA` → `Esm2PsmZeta`, `ETL` → `esmToPsm.etl`, `DUAL` → ETL); `calculateEsm2PsmTransformationScriptURI()` resolves the script. → see `Esm2Psm.java.AGENTS.md` |
| `Esm2PsmTransformationTrace.java` | `TransformationTrace` holding `esmModel` + `psmModel` and exactly one trace — ETL `Map<EObject,List<EObject>>` or Zeta `TransformationTrace`; `isZetaTrace()` tells which, `getTransformationTrace()` flattens Zeta entries into the legacy map. `fromModelsAndTrace(...)` sniffs the first non-whitespace byte to choose JSON (Zeta) or XMI (ETL). Source type other than `EsmModel` throws. |
| `Esm2PsmWork.java` | `AbstractTransformationWork` step: `execute()` needs an `EsmModel` in the `TransformationContext` (else throws), builds a `PsmModel` when missing, routes on `transformationMode` (default `ZETA`), puts the trace back; `main(esm, name, psm, validate)` runs it one-step. → see `Esm2PsmWork.java.AGENTS.md` |
| `Esm2PsmZeta.java` | Zeta engine driver: registers the eight ESM rule classes, runs `TransformationExecutor` in ETL-compatibility mode, post-processes. → see `Esm2PsmZeta.java.AGENTS.md` |
