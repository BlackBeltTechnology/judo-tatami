# AGENTS.md — `judo-tatami-esm-validation/src/main/java/hu/blackbelt/judo/tatami/esm/validation`

Workflow entry point that validates an ESM model with the Java Zeta engine, the
Epsilon EVL engine (via add-on `judo-tatami-esm-validation-etl`), or both. Core is Epsilon-free.

| File | Purpose |
|---|---|
| `EsmValidationEtlEngine.java` | SPI for the EVL engine: `validate(EsmModel, Logger)`; `ARTIFACT_COORDINATES = "hu.blackbelt.judo.tatami:judo-tatami-esm-validation-etl"`. Implemented by add-on `EsmValidationEtlEngineImpl`. See change: split-etl-artifacts. |
| `EsmValidationWork.java` | Runs ESM validation as a workflow step. Extends `AbstractTransformationWork`; nested builder `EsmValidationWorkParameter` (default `validationMode` `ZETA`). `execute()` throws `IllegalArgumentException` without `EsmModel` in context. `executeEpsilon` (EPSILON, DUAL, Zeta→Epsilon fallback) calls `EtlEngineRegistry.require(EsmValidationEtlEngine.class, …).validate(…, log)`; add-on missing → `EtlEngineMissingException` naming artifact. DUAL runs Epsilon then Zeta, swallowing Zeta failures. See change: split-etl-artifacts. `executeZeta` calls `EsmValidationZeta` directly: the dead `UnsupportedOperationException` catch ("falling back to Epsilon") is removed. See change: yaml-pipeline-adoption-blockers. |
| `EsmValidationZeta.java` | Zeta (plain Java) ESM validation. Static `validateEsm(EsmValidationZetaParameter)` (builder `esmValidationZetaParameter()`: `esmModel`, optional `log`) calls `hu.blackbelt.judo.meta.esm.validation.EsmValidator.validateEsm(logger, esmModel)` (Java rules from judo-meta-esm); throws `EsmModel.EsmValidationException` on errors. No longer a stub: ZETA no longer falls back to EVL. See change: split-etl-artifacts. |
| `ValidationMode.java` | Enum selecting which validation engine `EsmValidationWork` drives. Constants `EPSILON` (EVL only), `ZETA` (Java engine only), `DUAL` (both, results compared). Adding a constant without a matching `switch` branch in `EsmValidationWork.execute()` makes that mode throw `IllegalArgumentException`. |
