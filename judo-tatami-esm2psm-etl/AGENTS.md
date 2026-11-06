# judo-tatami-esm2psm-etl — module agent doctrine

ETL add-on for the ESM→PSM stage. Epsilon reaches a classpath only through this artifact; core `judo-tatami-esm2psm` is Epsilon-free and runs Zeta by default.

## Contents

- `src/main/java/.../esm2psm/etl/Esm2Psm.java` — ETL entry point, moved from core; package `hu.blackbelt.judo.tatami.esm2psm.etl`. Still dual-mode via its own `transformationMode` param (default `ZETA`); ETL branch uses Epsilon.
- `src/main/java/.../esm2psm/etl/Esm2PsmEtlEngineImpl.java` — implements core `Esm2PsmEtlEngine`; runs `Esm2Psm.executeEsm2PsmTransformation` with `transformationMode(ETL)`.
- `src/main/java/.../esm2psm/etl/osgi/Esm2PsmEtlEngineComponent.java` — DS component; registers the engine in `EtlEngineRegistry` on activate (script root = bundle entry `/tatami/esm2psm/transformations/psm/esmToPsm.etl` resolved to `.`), unregisters on deactivate.
- `src/main/resources/META-INF/services/hu.blackbelt.judo.tatami.esm2psm.Esm2PsmEtlEngine` — `ServiceLoader` registration.
- `src/main/epsilon/**` — ETL/EOL scripts, moved from core; pom copies them to `target/classes/tatami/esm2psm` and sets the `Esm2Psm-Transformation-ScriptRoot` bundle header.
- `src/test/java/**`, `src/test/resources/**` — ETL, dual-engine (ETL vs Zeta) and perf tests + fixtures, moved from core; `XmiIdAnalysisTest` and `Esm2PsmWorkEtlMissingTest` stay in core.

## Discovery

Plain Java and Spring Boot: `ServiceLoader` via `META-INF/services`. Karaf: DS component (`ServiceLoader` does not cross bundle class loaders); feature `judo-tatami-esm2psm-etl` (esm2psm + util-etl + epsilon-runtime + this bundle). Core `Esm2PsmWork` resolves the engine only in `ETL` mode or on the Zeta→ETL fallback via `EtlEngineRegistry.require(Esm2PsmEtlEngine.class, Esm2PsmEtlEngine.ARTIFACT_COORDINATES)`; a missing add-on throws `EtlEngineMissingException` naming `hu.blackbelt.judo.tatami:judo-tatami-esm2psm-etl`. The workflow default is ZETA; ETL users add this artifact.

## Invariants

- Core never imports `.etl` classes; the dependency points `-etl` → core only.
- Package stays `.etl` (sub-package of core) to avoid an OSGi split package.
- Tests drive `etl.Esm2Psm`; `new Esm2PsmWork(ctx)` is one-arg.
- Callers needing the ETL entry (`runtime/judo-runtime-core-esm-itest`) depend on this artifact.

Doc discipline: see repo root `../AGENTS.md`. See change: split-etl-artifacts.
