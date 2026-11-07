# AGENTS.md — `judo-tatami-expression-esm-validation/src/main/java/hu/blackbelt/judo/tatami/expression/esm/validation`

Transformation workflow work units and validation engine drivers validating Expression models against ESM targets. Core is Epsilon-free; EVL engine comes from add-on `judo-tatami-expression-esm-validation-etl`.

| File | Purpose |
| --- | --- |
| `ExpressionValidationOnEsmEtlEngine.java` | SPI for the EVL engine: `validate(EsmModel, ExpressionModel, Logger)`; `ARTIFACT_COORDINATES = "hu.blackbelt.judo.tatami:judo-tatami-expression-esm-validation-etl"`. Implemented by add-on `ExpressionValidationOnEsmEtlEngineImpl`. See change: split-etl-artifacts. |
| `ExpressionValidationOnEsmWork.java` | Workflow step validating an expression model against an ESM model; modes `EPSILON`, `ZETA`, `DUAL`. Nested `ExpressionValidationOnEsmWorkParameter`, override `execute()`. Needs `ExpressionModel` and `EsmModel` in `TransformationContext`. ZETA runs `ExpressionValidationOnEsmZeta` only, no EVL fallback. `executeEpsilon` (EPSILON, DUAL) calls `EtlEngineRegistry.require(ExpressionValidationOnEsmEtlEngine.class, …).validate(…, log)`; add-on missing → `EtlEngineMissingException`. DUAL runs Epsilon then Zeta, swallowing Zeta failures. See change: split-etl-artifacts. |
| `ExpressionValidationOnEsmZeta.java` | Zeta expression-on-ESM validation. Exports `ExpressionValidationOnEsmZetaParameter` and static `validateExpressionOnEsm(...)`, which calls `ExpressionZetaValidator.validateExpression(logger, expressionModel, new EsmModelAdapter(esm.getResourceSet(), esm.getResourceSet()))`. No longer a stub (was `UnsupportedOperationException`): ZETA no longer falls back to EVL. See change: split-etl-artifacts. |
| `ValidationMode.java` | Execution mode enumeration for expression-on-ESM validation engines. Exports constants `EPSILON` (Epsilon EVL only), `ZETA` (Zeta Java engine only), and `DUAL` (both engines executed with result comparison). |
