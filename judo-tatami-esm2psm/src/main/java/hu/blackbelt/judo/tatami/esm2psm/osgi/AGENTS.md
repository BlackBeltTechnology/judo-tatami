# AGENTS.md — `judo-tatami-esm2psm/src/main/java/hu/blackbelt/judo/tatami/esm2psm/osgi`

OSGi wiring of the ESM → PSM transformation: a tracker watching `EsmModel`
services and the transformation service it delegates to.

| File | Purpose |
|---|---|
| `Esm2PsmTransformationEsmModelTracker.java` | `AbstractModelTracker<EsmModel>` `@Component` (`configurationPolicy = REQUIRE`) reacting to `EsmModel` service arrivals. `install` runs `Esm2PsmTransformationService.install` and registers the resulting `PsmModel` under `psmModel.toDictionary()`; `uninstall` unregisters and drops both maps. Keyed by `esmModel.getName()` — a duplicate name is logged and skipped, never transformed twice. |
| `Esm2PsmTransformationService.java` | `@Component(service = Esm2PsmTransformationService.class)` running the ETL transformation inside the container. `install(EsmModel)` builds an empty `PsmModel`, resolves the script from bundle entry `/tatami/esm2psm/transformations/psm/esmToPsm.etl`, and registers the produced `Esm2PsmTransformationTrace` as a `TransformationTrace` service. Failure rethrows after dumping the `StringBuilderLogger` buffer in red. |
