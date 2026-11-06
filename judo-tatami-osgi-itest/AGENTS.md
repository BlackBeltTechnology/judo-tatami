# judo-tatami-osgi-itest — module agent doctrine

Test-only Pax Exam module (packaging `jar`; `maven.install.skip` + `maven.deploy.skip`). Proves in a real Karaf container that core features run Zeta without Epsilon and that a late `-etl` feature install plus a ConfigurationAdmin PID switches the engine to ETL. Listed in `judo-tatami` reactor `modules` profile after `judo-tatami-karaf-features`.

## Contents

- `pom.xml` — Pax Exam 4.13.5 Karaf container; `apache-karaf` zip `${karaf-version}` (4.4.7); Karaf features core API; test-scope `judo-tatami-psm2asm`; `judo-tatami-karaf-features` xml/features deps for reactor build order; `surefire-junit47`.
- `src/test/resources/test-features.xml` — filtered. Repositories = karaf-features descriptors + epsilon features + `judo-tatami-karaf-features`. Feature `test` = `wrap`, `scr`, `config` prerequisites + `judo-tatami-psm2asm`.
- `src/test/java/hu/blackbelt/judo/tatami/osgi/itest/` — `TransformationModeKarafITest`.

## Test flow (JUnit4, PaxExam `PerClass`, `NAME_ASCENDING`; passes 2/2)

- `a_coreFeatureOnlyRunsZetaWithoutEpsilon` — no bundle with "epsilon" in symbolic name; no `Psm2AsmEtlEngine` in `EtlEngineRegistry`; mode ZETA; `Psm2AsmWork` on minimal PSM → non-empty ASM.
- `b_lateEtlFeatureAndPidSwitchToEtl` — `FeaturesService.installFeature("judo-tatami-psm2asm-etl", NoAutoRefreshBundles)`; wait for DS-registered engine; ConfigurationAdmin PID `hu.blackbelt.judo.tatami.transformation` `mode=ETL`; wait `TransformationMode.fromSystemProperty()==ETL`; counting decorator sees 1 ETL call; delete PID → ZETA.

## Invariants

- Order matters: `b_` depends on `a_` container state (PerClass). Keep `NAME_ASCENDING`.
- Install with `NoAutoRefreshBundles`; a refresh invalidates the probe bundle wiring.
- Do not add Epsilon to `test` feature; test `a_` asserts its absence.

Doc discipline: see repo root `../AGENTS.md`. See change: split-etl-artifacts.
