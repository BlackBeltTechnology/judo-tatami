# `feature.xml`

Declares Karaf feature repositories and bundle sets for `judo-tatami-meta-*`, `judo-tatami-core`, `judo-tatami-esm2psm`, validation suites, script-to-operation adapters, and ETL add-ons. Verified by `karaf:verify` (list in `../../../pom.xml`): 42 features pass.

## Epsilon-free core

- `epsilon-runtime` removed from `judo-tatami-core` and all `judo-tatami-meta-*` (incl. `judo-tatami-meta-psm`, 3-space indent).
- Explicit prerequisites replace what `epsilon-runtime` pulled transitively: meta features `eclipse-emf` + `guava-30` (`meta-keycloak` also `jackson-core`); core `eclipse-emf`, `guava-30`, `jackson-core`, `apache-commons-io`, `apache-commons-lang3`.
- `epsilon-runtime` kept on `judo-tatami-meta-script-asm` (released judo-meta-script <= 1.0.2 imports Epsilon MANDATORY) and on the `-etl` features.
- Closure: `judo-tatami-psm2asm`, `-core`, `-esm2psm` have no Epsilon.

## ETL add-on features

- `judo-tatami-util-etl` — bundle `judo-tatami-util-etl` (`${judo-tatami-base-version}`), requires `judo-tatami-util`.
- `judo-tatami-esm2psm` — Epsilon-free: does not pull `judo-tatami-util-etl`.
- NEW `-etl`: `judo-tatami-psm2asm-etl`, `-psm2measure-etl`, `-asm2rdbms-etl`, `-asm2keycloak-etl`, `-rdbms2liquibase-etl`; `judo-tatami-validation-{psm,asm,esm,expression-asm,expression-psm,expression-esm}-etl`.
- Each `-etl` = core feature + `judo-tatami-util-etl` + `epsilon-runtime` + add-on bundle. Existing `judo-tatami-esm2psm-etl` (bundle registers `Esm2PsmEtlEngine` via DS) follows same shape.
- NEW umbrella `judo-tatami-etl` = all `-etl` features incl. `judo-tatami-esm2psm-etl`.
- `pom.xml` verify list gained all of the above.
- Karaf mode switch + late ETL install proven by `judo-tatami-osgi-itest`.

See change: split-etl-artifacts.
