# AGENTS.md — `judo-tatami-script2operation/src/test/java/hu/blackbelt/judo/tatami/script2operation`

Integration and workflow tests validating Script-to-Operation metamodel transformations across engines.

| File | Purpose |
| --- | --- |
| `Script2OperationTest.java` | Integration test exercising direct `executeScript2OperationGeneration` against Northwind demo models. Exports `setUp()`, `testExecuteScript2OperationGeneration()`. Initializes PSM, ASM, Measure, and Script models; asserts operations are generated on ASM elements. |
| `Script2OperationWorkTest.java` | Parameterized workflow test executing `Script2OperationWork` across ETL and ZETA transformation modes. Exports `transformationModes()`, `setUp()`, parameterized test runners. Requires pre-transformed ScriptModel and ASM model in `TransformationContext`; asserts `WorkStatus.COMPLETED`. |
