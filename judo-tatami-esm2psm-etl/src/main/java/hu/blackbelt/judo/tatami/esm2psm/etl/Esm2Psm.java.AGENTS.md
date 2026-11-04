# `Esm2Psm.java`

Engine-selecting facade, moved from core to this add-on (package `hu.blackbelt.judo.tatami.esm2psm.etl`). `executeEsm2PsmTransformation(Esm2PsmParameter)` switches on its own `transformationMode` (default `ZETA`): `ZETA` delegates to core `Esm2PsmZeta`, `ETL` runs `esmToPsm.etl` through an Epsilon `ExecutionContext`, `DUAL` warns and falls back to ETL, anything else throws `IllegalArgumentException`.
`calculateEsm2PsmTransformationScriptURI()` resolves `tatami/esm2psm/transformations/psm/` (`SCRIPT_ROOT_TATAMI_ESM_2_PSM`) in dirs, jars, and bundles.
Used by `Esm2PsmEtlEngineImpl` (core `Esm2PsmWork` ETL path) and directly by tests and by `runtime/judo-runtime-core-esm-itest` (`JudoRuntimeFixture`, `RequestConverterTest`).

ETL trace extraction imports `hu.blackbelt.judo.tatami.util.etl.EtlTransformationTraceExtractor` (`judo-tatami-util-etl`; Karaf feature `judo-tatami-util-etl`, pulled by feature `judo-tatami-esm2psm-etl`).

See change: split-etl-artifacts.
