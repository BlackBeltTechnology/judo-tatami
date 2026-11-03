# `Esm2PsmTransformationService.java`

`@Component(service = Esm2PsmTransformationService.class)` running the transformation inside the container. `install(EsmModel)` builds an empty `PsmModel`, fills a `TransformationContext` (`esmModel`, `psmModel`, `Logger.class` → SLF4J log), runs `new Esm2PsmWork(context).execute()` (default `ZETA`) and registers the `Esm2PsmTransformationTrace` as a `TransformationTrace` service when the context holds one.
No Epsilon and no script URI: ETL mode needs add-on `judo-tatami-esm2psm-etl` (DS component registers the engine). Dead `StringBuilderLogger` removed; failure rethrows.

See change: split-etl-artifacts.
