# judo-tatami-esm-validation-etl/src/main/java/hu/blackbelt/judo/tatami/esm/validation/etl/osgi
OSGi wiring of the ETL add-on.
| File | Purpose |
|---|---|
| `EsmValidationEtlEngineComponent.java` | DS `@Component(immediate = true)`; `activate()` registers `EsmValidationEtlEngineImpl` via `EtlEngineRegistry.register(EsmValidationEtlEngine.class, engine)`; `deactivate()` unregisters. Makes the engine visible to core bundle in Karaf. See change: split-etl-artifacts. |
