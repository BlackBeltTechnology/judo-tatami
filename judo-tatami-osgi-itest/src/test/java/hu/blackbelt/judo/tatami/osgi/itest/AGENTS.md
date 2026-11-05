# AGENTS.md — `judo-tatami-osgi-itest/src/test/java/hu/blackbelt/judo/tatami/osgi/itest`

Pax Exam Karaf integration tests for Zeta/ETL transformation-mode switching.

| File | Purpose |
| --- | --- |
| `TransformationModeKarafITest.java` | JUnit4 PaxExam `PerClass`, `NAME_ASCENDING`. `a_coreFeatureOnlyRunsZetaWithoutEpsilon`: no epsilon bundle, no `Psm2AsmEtlEngine`, ZETA, `Psm2AsmWork` yields ASM. `b_lateEtlFeatureAndPidSwitchToEtl`: installs `judo-tatami-psm2asm-etl` (`NoAutoRefreshBundles`), PID `hu.blackbelt.judo.tatami.transformation` `mode=ETL` → 1 ETL call; delete PID → ZETA. See change: split-etl-artifacts. |
