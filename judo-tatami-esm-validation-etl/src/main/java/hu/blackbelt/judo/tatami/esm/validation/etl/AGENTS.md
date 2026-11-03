# judo-tatami-esm-validation-etl/src/main/java/hu/blackbelt/judo/tatami/esm/validation/etl
EVL engine of ESM validation. Sub-package `.etl` keeps core and add-on split-package free.
| File | Purpose |
|---|---|
| `EsmValidationEtlEngineImpl.java` | Implements core `EsmValidationEtlEngine`. `validate(EsmModel, Logger)` wraps `log` (falls back to own SLF4J logger when `null`) in `StringBuilderLogger`, runs `EsmEpsilonValidator.validateEsm(logger, esmModel, calculateEsmValidationScriptURI())`. Loaded by `ServiceLoader` or `EsmValidationEtlEngineComponent`. See change: split-etl-artifacts. |
