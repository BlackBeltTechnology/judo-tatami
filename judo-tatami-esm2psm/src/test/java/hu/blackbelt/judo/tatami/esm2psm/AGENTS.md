# AGENTS.md — `judo-tatami-esm2psm/src/test/java/hu/blackbelt/judo/tatami/esm2psm`

Core (Epsilon-free) tests of the ESM-to-PSM stage. ETL/DUAL and element-mapping tests live in `judo-tatami-esm2psm-etl`.

| File | Purpose |
| --- | --- |
| `Esm2PsmZetaParallelRequestTest.java` | Parallel request = sequential result (element multiset by XMI id) and no cross-reference to an uncontained element. Northwind always; rackinspect via `../../../../rackinspect/model/rackinspect.model` (skipped when absent) reproduces the race. See change: split-etl-artifacts. |
| `Esm2PsmZetaGetterParameterTypeTest.java` | Zeta inline derived getters carry `parameterType` = PSM equivalent of ESM query `input`: plain input, inherited input, derived relation. Failed before `DataRules` fix (asm2expression "Unknown symbol: input"). See change: split-etl-artifacts (esm-itest Zeta fixes). |
| `Esm2PsmWorkEtlMissingTest.java` | `Esm2PsmWork` in `ETL` mode without the add-on on classpath throws `EtlEngineMissingException` naming `hu.blackbelt.judo.tatami:judo-tatami-esm2psm-etl`; `ZETA` runs on a minimal ESM `Model`. See change: split-etl-artifacts. |
| `XmiIdAnalysisTest.java` | Diagnostic test inspecting XMLResource XMI ID stability and element serialization across generated PSM models. Exports conditional `@Test` runner. Requires pre-existing model files on disk; inspects `XMLResource` ID maps. |
