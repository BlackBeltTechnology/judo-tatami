# AGENTS.md — `judo-tatami-asm2script/src/test/java/hu/blackbelt/judo/tatami/asm2script`

Integration and unit tests verifying ASM-to-Script model transformations across engine modes.

| File | Purpose |
| --- | --- |
| `Asm2ScriptTest.java` | Integration test exercising direct `executeAsm2Script` transformation using Northwind demo models. Exports `setUp()`, `testExecuteAsm2ExpressionGeneration()`. Initializes PSM, ASM, Measure, and Script metamodels; verifies valid script model generation and file serialization. Test imports `Psm2Asm`/`Psm2Measure` ETL entry points from `-etl` artifacts (test scope, package `.etl`). See change: split-etl-artifacts. |
| `Asm2ScriptWorkJavaImplementationTest.java` | `Asm2ScriptWork` Java-only stage on Northwind ASM + measure: TP-12 default (ZETA) populates the script model, INFO "(Java implementation)" once, no WARN/ERROR, no "falling back"; TP-13 ETL and DUAL give the ZETA script content count, one INFO line, no WARN, no Zeta line, DEBUG only in DUAL. See change: yaml-pipeline-adoption-blockers. |
| `Asm2ScriptWorkTest.java` | Parameterized workflow test executing `Asm2ScriptWork` across ETL and ZETA transformation modes. Exports `transformationModes()`, `setUp()`, parameterized test runners. Requires pre-transformed ASM and Measure models loaded into `TransformationContext`; asserts `WorkStatus.COMPLETED`. Test imports `Psm2Asm`/`Psm2Measure` ETL entry points from `-etl` artifacts (test scope, package `.etl`). See change: split-etl-artifacts. |
