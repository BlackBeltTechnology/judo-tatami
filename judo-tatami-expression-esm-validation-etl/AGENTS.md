# judo-tatami-expression-esm-validation-etl — module agent doctrine

ETL add-on for expression-on-ESM validation. Epsilon (EVL) reaches a classpath only through this artifact; core `judo-tatami-expression-esm-validation` is Epsilon-free and runs Zeta by default.

## Contents

- `src/main/java/.../expression/esm/validation/etl/ExpressionValidationOnEsmEtlEngineImpl.java` — implements core `ExpressionValidationOnEsmEtlEngine`; former EVL body (`StringBuilderLogger` + `ExpressionValidatorOnEsm.validateExpressionOnEsm`).
- `src/main/java/.../expression/esm/validation/etl/osgi/ExpressionValidationOnEsmEtlEngineComponent.java` — DS component; registers/unregisters the engine in `EtlEngineRegistry`.
- `src/main/resources/META-INF/services/hu.blackbelt.judo.tatami.expression.esm.validation.ExpressionValidationOnEsmEtlEngine` — `ServiceLoader` registration.
- `src/test/java/**` — `ExpressionValidationOnEsmWorkTest` (EPSILON + ZETA; `@Disabled`), moved from core.

## Discovery

Plain Java and Spring Boot: `ServiceLoader` via `META-INF/services`. Karaf: DS component. Core `ExpressionValidationOnEsmWork` resolves the engine for EPSILON, DUAL and the Zeta→Epsilon fallback via `EtlEngineRegistry.require(ExpressionValidationOnEsmEtlEngine.class, ExpressionValidationOnEsmEtlEngine.ARTIFACT_COORDINATES)`; missing add-on throws `EtlEngineMissingException` naming `hu.blackbelt.judo.tatami:judo-tatami-expression-esm-validation-etl`.

## Invariants

- Core never imports `.etl` classes; dependency points `-etl` → core only.
- Package stays `.etl` (sub-package of core) to avoid an OSGi split package.

Doc discipline: see repo root `../AGENTS.md`. See change: split-etl-artifacts.
