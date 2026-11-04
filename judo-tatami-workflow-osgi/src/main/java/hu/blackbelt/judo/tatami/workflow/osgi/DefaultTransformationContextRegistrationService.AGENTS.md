# `DefaultTransformationContextRegistrationService.java`

`@Component(property = "implementation=default", immediate = true, service =
TransformationContextRegistrationService.class)`, extends
`AbstractTransformationContextRegistrationService`.

Fans one finished `TransformationContext` out into individual OSGi services.

Exports typed pairs that delegate to the inherited `registerModel`/`unregisterModel` using each
model's own `toDictionary()` as service properties: `registerEsmModel`, `registerPsmModel`,
`registerAsmModel`, `registerMeasureModel`, `registerRdbmsModel`, `registerExpressionModel`,
`registerScriptModel`, `registerLiquibaseModel`, `registerKeycloakModel` (each with an
`unregister…` twin), plus `registerOperation(InputStream)` / `unregisterOperation(InputStream)`
which install and uninstall the script-operation bundle.

`registerTransformationContext(TransformationContext, String sqlDialect)` is the entry point. It
publishes, in order: `AsmModel`, `MeasureModel`, `ExpressionModel`, `ScriptModel`, the dialect's
`RdbmsModel` and `LiquibaseModel` (resolved through `Asm2RdbmsWork.getRdbmsModel` and
`Rdbms2LiquibaseWork.getLiquibaseModel`), `KeycloakModel`, the operation bundle stream from
`Script2OperationWork.getOperationStream`, then the traces `Esm2PsmTransformationTrace`,
`Psm2AsmTransformationTrace`, `Psm2MeasureTransformationTrace`, the `Asm2Rdbms` trace for the
dialect and `Asm2KeycloakTransformationTrace`. Finally it registers the `TransformationContext`
itself under property `name = <modelName>`.

Contracts a caller can violate:

- ESM and PSM registration are deliberately commented out of the context fan-out — the incoming
  `PsmModel` is already a registered service (it is what the tracker reacted to), so re-publishing
  it would loop. `registerPsmModel` still exists for direct callers.
- `unregisterTransformationContext` must be called with the SAME `sqlDialect` string, otherwise the
  RDBMS/Liquibase/Asm2Rdbms-trace lookups resolve to nothing and those services leak. It also looks
  the Liquibase model up as `transformationContext.get(LiquibaseModel.class, "liquibase:" +
  sqlDialect)` while registration used `getLiquibaseModel(...)` — the key must match that pattern.
- `registerRdbmsModel` is invoked twice inside the register path (once with the models, once again
  before the traces), so the second call overwrites the first entry in `serviceRegistrationMap`.
- Operation-bundle install throws `BundleException`/`IOException`; those are routed through
  `ThrowingCosumerWrapper.throwingConsumerWrapper`, so failures surface as unchecked exceptions out
  of the registration call, aborting the remaining registrations.
