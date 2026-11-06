# AGENTS.md — `judo-tatami-expression-esm-validation-etl/src/test/java/hu/blackbelt/judo/tatami/expression/esm/validation`

Workflow validation tests verifying expression models against ESM structures across engines (moved from core `judo-tatami-expression-esm-validation`).

| File | Purpose |
| --- | --- |
| `ExpressionValidationOnEsmWorkTest.java` | Parameterized test evaluating `ExpressionValidationOnEsmWork` with EPSILON and ZETA validation engines on generated expressions. Exports `validationModes()`, `@BeforeEach` setup, parameterized test method. Needs ESM, PSM, ASM, Measure and Expression models in `TransformationContext`; asserts `WorkStatus.COMPLETED`. Pre-existing `@Disabled`. Imports `hu.blackbelt.judo.tatami.esm2psm.etl.Esm2Psm` and `Psm2Asm`/`Psm2Measure` ETL entry points from `-etl` artifacts (test scope, package `.etl`). See change: split-etl-artifacts. |
