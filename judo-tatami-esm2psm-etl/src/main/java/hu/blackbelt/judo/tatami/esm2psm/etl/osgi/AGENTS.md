# judo-tatami-esm2psm-etl/src/main/java/hu/blackbelt/judo/tatami/esm2psm/etl/osgi
OSGi wiring of the ETL add-on.
| File | Purpose |
|---|---|
| `Esm2PsmEtlEngineComponent.java` | DS `@Component(immediate = true)`; `activate(BundleContext)` resolves bundle entry `/tatami/esm2psm/transformations/psm/esmToPsm.etl` to `.`, builds `Esm2PsmEtlEngineImpl(scriptRoot)`, calls `EtlEngineRegistry.register(Esm2PsmEtlEngine.class, engine)`; `deactivate()` unregisters. Makes the engine visible to core bundle in Karaf. See change: split-etl-artifacts. |
