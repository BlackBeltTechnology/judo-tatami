# AGENTS.md — `judo-tatami-expression-esm-validation/src/test/java/hu/blackbelt/judo/tatami/expression/esm/validation`

Core (Epsilon-free) tests of expression-on-ESM validation. The parameterized EPSILON/ZETA workflow test lives in `judo-tatami-expression-esm-validation-etl`.

| File | Purpose |
| --- | --- |
| `ExpressionValidationOnEsmWorkEtlMissingTest.java` | Without add-on `judo-tatami-expression-esm-validation-etl`: `EPSILON` mode fails with `EtlEngineMissingException` naming `hu.blackbelt.judo.tatami:judo-tatami-expression-esm-validation-etl`; `ZETA` runs. See change: split-etl-artifacts. |
| `ExpressionValidationOnEsmWorkNoFallbackTest.java` | TP-33: `ZETA` on the Northwind ESM + empty expression model without the ETL add-on runs the Java validation, logs no "falling back" / "Epsilon". See change: yaml-pipeline-adoption-blockers. |
