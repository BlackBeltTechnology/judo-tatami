# AGENTS.md — `judo-tatami-esm-validation/src/test/java/hu/blackbelt/judo/tatami/esm/validation`

Core (Epsilon-free) tests of ESM validation. EPSILON/ZETA parameterized workflow test lives in `judo-tatami-esm-validation-etl`.

| File | Purpose |
| --- | --- |
| `EsmValidationWorkEtlMissingTest.java` | Without add-on `judo-tatami-esm-validation-etl`: `EPSILON` mode fails with `EtlEngineMissingException` naming `hu.blackbelt.judo.tatami:judo-tatami-esm-validation-etl`; `ZETA` runs on a minimal ESM model without throwing. See change: split-etl-artifacts. |
