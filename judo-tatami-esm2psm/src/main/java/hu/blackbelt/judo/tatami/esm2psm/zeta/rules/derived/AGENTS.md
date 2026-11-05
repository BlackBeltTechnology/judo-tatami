# AGENTS.md — `judo-tatami-esm2psm/src/main/java/hu/blackbelt/judo/tatami/esm2psm/zeta/rules/derived`

Zeta transformation rules creating PSM derived expression types and accessors for properties, relations, constraints, and actor filters.

| File | Purpose |
| --- | --- |
| `ExpressionTypeRules.java` | Builds lazy PSM `DataExpressionType`/`ReferenceExpressionType`/`LogicalExpressionType` for constraints, getters, defaults, and actor filters; exports `createLogicalExpressionTypeForInvariantConstraint`; invoked on-demand via `ctx.equivalent()`. → see `ExpressionTypeRules.AGENTS.md` |
| `package-info.java` | Declares package `hu.blackbelt.judo.tatami.esm2psm.zeta.rules.derived` documentation describing ETL module parity for expression types, primitive accessors, and reference accessors. |
