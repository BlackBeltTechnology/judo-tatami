# AGENTS.md — `judo-tatami-esm-validation/src/test/java/hu/blackbelt/judo/tatami/esm/validation`

Core (Epsilon-free) tests of ESM validation. EPSILON/ZETA parameterized workflow test lives in `judo-tatami-esm-validation-etl`.

| File | Purpose |
| --- | --- |
| `EsmValidationWorkEtlMissingTest.java` | Without add-on `judo-tatami-esm-validation-etl`: `EPSILON` mode fails with `EtlEngineMissingException` naming `hu.blackbelt.judo.tatami:judo-tatami-esm-validation-etl`; `ZETA` runs on a minimal ESM model without throwing. See change: split-etl-artifacts. |
| `EsmValidationWorkNoFallbackTest.java` | TP-16: `ZETA` on the Northwind ESM without the ETL add-on runs the Java validator ("Starting/completed Zeta ESM validation" logged), throws nothing, logs no "falling back" / "Epsilon" and no WARN. See change: yaml-pipeline-adoption-blockers. |
