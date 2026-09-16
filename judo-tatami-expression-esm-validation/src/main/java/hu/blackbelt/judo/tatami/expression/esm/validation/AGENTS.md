# AGENTS.md — `judo-tatami-expression-esm-validation/src/main/java/hu/blackbelt/judo/tatami/expression/esm/validation`

Transformation workflow work units and validation engine drivers validating Expression models against ESM targets.

| File | Purpose |
| --- | --- |
| `ExpressionValidationOnEsmWork.java` | Workflow transformation step running expression model validation against an ESM model using configurable engine modes (`EPSILON`, `ZETA`, or `DUAL`). Exports nested parameter class `ExpressionValidationOnEsmWorkParameter` and override `execute()`. Requires `ExpressionModel` and `EsmModel` present in `TransformationContext`; in `DUAL` mode executes both engines and compares diagnostic results. |
| `ExpressionValidationOnEsmZeta.java` | Zeta-based expression-on-ESM validation runner stub. Exports `ExpressionValidationOnEsmZetaParameter` and static method `validateExpressionOnEsm(ExpressionValidationOnEsmZetaParameter)`. Throws `UnsupportedOperationException` until Zeta validation rules are wired. |
| `ValidationMode.java` | Execution mode enumeration for expression-on-ESM validation engines. Exports constants `EPSILON` (Epsilon EVL only), `ZETA` (Zeta Java engine only), and `DUAL` (both engines executed with result comparison). |
