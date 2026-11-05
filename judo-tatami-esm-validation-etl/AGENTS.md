# judo-tatami-esm-validation-etl — module agent doctrine

ETL add-on for ESM validation. Epsilon (EVL) reaches a classpath only through this artifact; core `judo-tatami-esm-validation` is Epsilon-free and runs Zeta by default.

## Contents

- `src/main/java/.../esm/validation/etl/EsmValidationEtlEngineImpl.java` — implements core `EsmValidationEtlEngine`; former EVL body (`StringBuilderLogger` + `EsmEpsilonValidator.validateEsm`).
- `src/main/java/.../esm/validation/etl/osgi/EsmValidationEtlEngineComponent.java` — DS component; registers/unregisters the engine in `EtlEngineRegistry`.
- `src/main/resources/META-INF/services/hu.blackbelt.judo.tatami.esm.validation.EsmValidationEtlEngine` — `ServiceLoader` registration.
- `src/test/java/**` — `EsmValidationWorkTest` (EPSILON + ZETA), moved from core.

## Discovery

Plain Java and Spring Boot: `ServiceLoader` via `META-INF/services`. Karaf: DS component. Core `EsmValidationWork` resolves the engine for EPSILON, DUAL and the Zeta→Epsilon fallback via `EtlEngineRegistry.require(EsmValidationEtlEngine.class, EsmValidationEtlEngine.ARTIFACT_COORDINATES)`; missing add-on throws `EtlEngineMissingException` naming `hu.blackbelt.judo.tatami:judo-tatami-esm-validation-etl`.

## Invariants

- Core never imports `.etl` classes; dependency points `-etl` → core only.
- Package stays `.etl` (sub-package of core) to avoid an OSGi split package.

Doc discipline: see repo root `../AGENTS.md`. See change: split-etl-artifacts.
