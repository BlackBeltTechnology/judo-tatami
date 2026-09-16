# AGENTS.md — `judo-tatami-expression-esm-validation/src/test/java/hu/blackbelt/judo/tatami/expression/esm/validation`

Workflow validation tests verifying expression models against ESM structures across engines.

| File | Purpose |
| --- | --- |
| `ExpressionValidationOnEsmWorkTest.java` | Parameterized test evaluating `ExpressionValidationOnEsmWork` with EPSILON and ZETA validation engines on generated expressions. Exports `validationModes()`, `@BeforeEach` setup, parameterized test method. Requires loaded ESM, PSM, ASM, Measure, and Expression models inside `TransformationContext`; asserts `WorkStatus.COMPLETED`. |
