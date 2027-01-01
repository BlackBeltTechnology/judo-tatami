# `feature.xml`

Declares Karaf feature repositories and bundle sets for `judo-tatami-meta-*`, `judo-tatami-core`, `judo-tatami-esm2psm`, validation suites, script-to-operation adapters, and ETL add-ons. Verified by `karaf:verify` (list in `../../../pom.xml`): 42 features pass.

## Epsilon-free core

- `epsilon-runtime` removed from `judo-tatami-core` and all `judo-tatami-meta-*` (incl. `judo-tatami-meta-psm`, 3-space indent).
- Explicit prerequisites replace what `epsilon-runtime` pulled transitively: meta features `eclipse-emf` + `guava-33` (`meta-keycloak` also `jackson-core`); core `eclipse-emf`, `guava-33`, `jackson-core`, `apache-commons-io`, `apache-commons-lang3`.
- `judo-tatami-meta-script-asm` no longer requires `epsilon-runtime`: judo-meta-script adapter-script-asm/-esm manifests dropped 6 unused Epsilon Import-Package entries; built bundles import no Epsilon. Needs judo-meta-script build with that fix (released 1.0.2.20260511 develop still imports Epsilon mandatory).
- `epsilon-runtime` remains only on the `-etl` features.
- Closure: `judo-tatami-psm2asm`, `-core`, `-esm2psm`, `-workflow`, `-meta-script-asm` have no Epsilon; only `-etl` features / `judo-tatami-etl` umbrella bring it.
- Verified: `karaf:verify` 42/42; `TransformationModeKarafITest` 2/2.

## ETL add-on features

- `judo-tatami-util-etl` — bundle `judo-tatami-util-etl` (`${judo-tatami-base-version}`), requires `judo-tatami-util`.
- `judo-tatami-esm2psm` — Epsilon-free: does not pull `judo-tatami-util-etl`.
- NEW `-etl`: `judo-tatami-psm2asm-etl`, `-psm2measure-etl`, `-asm2rdbms-etl`, `-asm2keycloak-etl`, `-rdbms2liquibase-etl`; `judo-tatami-validation-{psm,asm,esm,expression-asm,expression-psm,expression-esm}-etl`.
- Each `-etl` = core feature + `judo-tatami-util-etl` + `epsilon-runtime` + add-on bundle. Existing `judo-tatami-esm2psm-etl` (bundle registers `Esm2PsmEtlEngine` via DS) follows same shape.
- NEW umbrella `judo-tatami-etl` = all `-etl` features incl. `judo-tatami-esm2psm-etl`.
- `pom.xml` verify list gained all of the above.
- Karaf mode switch + late ETL install proven by `judo-tatami-osgi-itest`.

## Query model features

- `judo-tatami-meta-query` — modelled on `judo-tatami-meta-asm`: `eclipse-emf`, `osgi-utils`, `guava-33`, the three `judo.zeta` bundles, `hu.blackbelt.judo.meta.query.osgi` (`${judo-meta-query-version}`).
- `judo-tatami-asm2query` — modelled on `judo-tatami-asm2expression`: meta asm / query / expression / measure / jql, core, `judo-tatami-meta-expression-asm`, `judo-tatami-asm2expression`, bundle `judo-tatami-asm2query` (`${judo-tatami-base-version}`). No `osgi.service` capability: the work only fills the context.
- `judo-tatami-workflow` requires `judo-tatami-asm2query` (the workflow bundle imports `hu.blackbelt.judo.meta.query.runtime`). `pom.xml` verify list and bundle dependencies gained both. Platform keeps its own copy (D9).

See change: split-etl-artifacts, persisted-query-model.

- **JNG-6488** Guava/Guice features: `guava-33` (was `guava-30`), `guice` = `guice-6`.
- **JNG-6548** Karaf 4.5/Jakarta: `cxf-jackson` removed from `judo-tatami-meta-keycloak` and `judo-tatami-core`.
