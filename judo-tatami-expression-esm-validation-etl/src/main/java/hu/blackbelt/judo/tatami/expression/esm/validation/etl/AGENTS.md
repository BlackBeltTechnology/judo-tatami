# judo-tatami-expression-esm-validation-etl/src/main/java/hu/blackbelt/judo/tatami/expression/esm/validation/etl
EVL engine of expression-on-ESM validation. Sub-package `.etl` keeps core and add-on split-package free.
| File | Purpose |
|---|---|
| `ExpressionValidationOnEsmEtlEngineImpl.java` | Implements core `ExpressionValidationOnEsmEtlEngine`. `validate(EsmModel, ExpressionModel, Logger)` wraps `log` in `StringBuilderLogger`, runs `ExpressionValidatorOnEsm.validateExpressionOnEsm`. Loaded by `ServiceLoader` or `ExpressionValidationOnEsmEtlEngineComponent`. See change: split-etl-artifacts. |
