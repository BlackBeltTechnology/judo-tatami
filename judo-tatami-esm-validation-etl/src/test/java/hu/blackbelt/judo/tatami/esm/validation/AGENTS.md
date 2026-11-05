# AGENTS.md — `judo-tatami-esm-validation-etl/src/test/java/hu/blackbelt/judo/tatami/esm/validation`

Workflow validation tests checking ESM model consistency across validation engines (moved from core `judo-tatami-esm-validation`).

| File | Purpose |
| --- | --- |
| `EsmValidationWorkTest.java` | Parameterized test evaluating `EsmValidationWork` execution using EPSILON and ZETA validation modes against the Northwind ESM model. Exports `validationModes()`, `setUp()`, `testSimpleWorkflow(ValidationMode)`. Requires loaded `EsmModel` in `TransformationContext`; asserts pipeline returns `WorkStatus.COMPLETED`. EPSILON resolves the engine from this add-on. See change: split-etl-artifacts. |
