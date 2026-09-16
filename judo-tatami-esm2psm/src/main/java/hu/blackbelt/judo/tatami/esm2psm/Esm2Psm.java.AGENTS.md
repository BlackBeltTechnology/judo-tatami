# `Esm2Psm.java`

Engine-selecting facade. `executeEsm2PsmTransformation(Esm2PsmParameter)` switches on `transformationMode`: `ZETA` delegates to `Esm2PsmZeta`, `ETL` runs `esmToPsm.etl` through an Epsilon `ExecutionContext`, `DUAL` warns and falls back to ETL, anything else throws `IllegalArgumentException`.
`calculateEsm2PsmTransformationScriptURI()` resolves `tatami/esm2psm/transformations/psm/` in dirs, jars, and bundles.