# AGENTS.md — `judo-tatami-esm-validation/src/main/java/hu/blackbelt/judo/tatami/esm/validation`

Workflow entry point that validates an ESM model with either the Epsilon EVL
engine, the Java Zeta engine, or both.

| File | Purpose |
|---|---|
| `EsmValidationWork.java` | Runs ESM validation as a workflow step. Extends `AbstractTransformationWork`; exports `execute()` and nested builder `EsmValidationWorkParameter` (defaults `validationMode` to `ZETA`). `execute()` throws `IllegalArgumentException` when no `EsmModel` sits in `TransformationContext`. ZETA falls back to Epsilon on `UnsupportedOperationException`; DUAL runs Epsilon then Zeta, swallowing Zeta failures. |
| `EsmValidationZeta.java` | Zeta (plain Java) counterpart of the Epsilon EVL ESM validator. Exports static `validateEsm(EsmValidationZetaParameter)` plus builder `esmValidationZetaParameter()` taking `esmModel` and optional `log`. Body is a placeholder: logs model name, then always throws `UnsupportedOperationException` until `judo-zeta` `@Constraint`/`@Critique` deps land. Callers must handle that throw. |
| `ValidationMode.java` | Enum selecting which validation engine `EsmValidationWork` drives. Constants `EPSILON` (EVL only), `ZETA` (Java engine only), `DUAL` (both, results compared). Adding a constant without a matching `switch` branch in `EsmValidationWork.execute()` makes that mode throw `IllegalArgumentException`. |
