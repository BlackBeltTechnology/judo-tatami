# `Esm2PsmWork.java`

`AbstractTransformationWork` step. `execute()` demands an `EsmModel` in the `TransformationContext` — absent one throws `IllegalArgumentException` — builds a `PsmModel` when missing, then routes on `Esm2PsmWorkParameter.transformationMode` (default `ZETA`; `UnsupportedOperationException` falls back to ETL) and puts the trace back into the context.
`main(esm, name, psm, validate)` runs it as a one-step workflow.