# `judo-tatami-asm2script/src/main/java/hu/blackbelt/judo/tatami/asm2script/osgi` — OSGi wiring for the asm2script transformation

| File | Purpose |
|---|---|
| `Asm2ScriptTranformationSerivce.java` | OSGi `@Component(immediate = true)` published under its own type; exports `install(AsmModel, MeasureModel)` returning a fresh `ScriptModel` named/versioned from the ASM model. Logs through SLF4J only (`debug` on success, `error` with the exception before rethrow — the exception always propagates); the never-used Epsilon `StringBuilderLogger`/`LogLevel` is gone. Note the misspelled type name, kept for OSGi service identity. See change: split-etl-artifacts. |
| `Asm2ScriptTransformationModelServiceTracker.java` | `AbstractModelPairTracker<AsmModel, MeasureModel>` that registers a `ScriptModel` service per tracked ASM/measure pair. `@Activate`/`@Deactivate` open and close the tracker on the `ComponentContext` bundle context; `configurationPolicy = REQUIRE` means no config, no tracking. Keyed by `asmModel.getName()`: a duplicate key is logged and skipped, and `install` swallows transformation failures (logs, no rethrow), so absence of a `ScriptModel` is the only signal. |
