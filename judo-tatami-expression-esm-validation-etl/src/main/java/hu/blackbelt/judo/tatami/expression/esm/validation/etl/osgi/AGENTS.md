# judo-tatami-expression-esm-validation-etl/src/main/java/hu/blackbelt/judo/tatami/expression/esm/validation/etl/osgi
OSGi wiring of the ETL add-on.
| File | Purpose |
|---|---|
| `ExpressionValidationOnEsmEtlEngineComponent.java` | DS `@Component(immediate = true)`; `activate()` registers `ExpressionValidationOnEsmEtlEngineImpl` via `EtlEngineRegistry.register(ExpressionValidationOnEsmEtlEngine.class, engine)`; `deactivate()` unregisters. Makes the engine visible to core bundle in Karaf. See change: split-etl-artifacts. |
