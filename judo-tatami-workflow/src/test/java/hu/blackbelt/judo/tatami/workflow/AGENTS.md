# AGENTS.md — `judo-tatami-workflow/src/test/java/hu/blackbelt/judo/tatami/workflow`

Integration tests and fixture builders for end-to-end workflow execution pipelines.

| File | Purpose |
| --- | --- |
| `EsmDefaultWorkflowTest.java` | End-to-end test executing `EsmDefaultWorkflow` from raw ESM model input through PSM, ASM, RDBMS, and Liquibase generation. Exports `@BeforeEach` setup, `@Test` workflow execution assertions. Requires configured test output directory and SQL dialect list; asserts `WorkStatus.COMPLETED` and generated model file presence. |
| `EsmTestModel.java` | Fixture generator constructing and serializing a synthetic test ESM model containing interrelated entities and access points. Exports `createEsmModelAndSave()`, `MODEL_NAME`, `FILE_LOCATION`. Requires writeable output directory; throws `EsmValidationException` on invalid model constraints. |
| `PsmDefaultWorkflowTest.java` | End-to-end test executing `PsmDefaultWorkflow` from PSM model input through ASM, Measure, RDBMS, and Keycloak generation. Exports `@BeforeEach` setup, `@Test` workflow assertions. Verifies multi-dialect model generation and trace artifact generation. |
| `PsmTestModel.java` | Fixture builder creating and serializing a synthetic test PSM model containing entities, attributes, containment, and measured types. Exports `createPsmModelelAndSave()`, `MODEL_NAME`, `FILE_LOCATION`. Throws `PsmValidationException` if generated PSM model violates metamodel constraints. |
