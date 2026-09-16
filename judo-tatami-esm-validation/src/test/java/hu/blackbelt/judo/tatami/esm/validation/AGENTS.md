# AGENTS.md — `judo-tatami-esm-validation/src/test/java/hu/blackbelt/judo/tatami/esm/validation`

Workflow validation tests checking ESM model consistency across validation engines.

| File | Purpose |
| --- | --- |
| `EsmValidationWorkTest.java` | Parameterized test evaluating `EsmValidationWork` execution using EPSILON and ZETA validation modes against the Northwind ESM model. Exports `validationModes()`, `setUp()`, `testSimpleWorkflow(ValidationMode)`. Requires loaded `EsmModel` in `TransformationContext`; asserts pipeline returns `WorkStatus.COMPLETED`. |
