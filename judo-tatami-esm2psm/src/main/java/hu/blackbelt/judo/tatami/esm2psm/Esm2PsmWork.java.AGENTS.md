# `Esm2PsmWork.java`

`AbstractTransformationWork` step. `execute()` demands an `EsmModel` in the `TransformationContext` — absent one throws `IllegalArgumentException` — builds a `PsmModel` when missing, then routes on `Esm2PsmWorkParameter.transformationMode` (default `ZETA`) and puts the trace back into the context.
`ETL` mode, and the Zeta→ETL fallback (Zeta throws `UnsupportedOperationException`), resolve the engine with `EtlEngineRegistry.require(Esm2PsmEtlEngine.class, Esm2PsmEtlEngine.ARTIFACT_COORDINATES)`. Add-on `judo-tatami-esm2psm-etl` missing → `EtlEngineMissingException` naming the artifact. Core has no Epsilon dependency.
Ctors: `(ctx)` and `(ctx, Esm2PsmWorkParameter)`; the script-URI ctors are removed (script root belongs to the add-on engine, `Esm2PsmEtlEngineImpl`).
`main(esm, name, psm, validate)` runs it as a one-step workflow; validation uses `esmModel.isValid()` (was `EsmEpsilonValidator`).

See change: split-etl-artifacts.
