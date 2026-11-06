# AGENTS.md — `hu.blackbelt.judo.tatami.workflow.osgi`

Declarative-Services wiring that turns a published `PsmModel` service into a running PSM
transformation workflow and publishes every produced model/trace/operation bundle back into the
OSGi registry.

| File | Purpose |
|---|---|
| `AbstractTransformationContextRegistrationService.java` | Base for OSGi publication of workflow output; exports `activate(BundleContext)`, model/trace/context register/unregister pairs, `registerInputStreamAsBundle`/`ungisterInputStream`. → see `AbstractTransformationContextRegistrationService.AGENTS.md` |
| `DefaultTransformationContextRegistrationService.java` | `@Component(property="implementation=default", immediate=true)` publishing `TransformationContextRegistrationService`. → see `DefaultTransformationContextRegistrationService.AGENTS.md` |
| `PsmWorkflowDefaultPsmModelTracker.java` | `AbstractModelTracker<PsmModel>`, `ConfigurationPolicy.REQUIRE`. → see `PsmWorkflowDefaultPsmModelTracker.AGENTS.md` |
| `PsmWorkflowDefaultPsmModelTrackerConfiguration.java` | Metatype OCD for `PsmWorkflowDefaultPsmModelTracker`; declares `transformationContextRegistrationServiceFilter()`, `sqlDialect()`, save toggles and the `ignore*` set. → see `PsmWorkflowDefaultPsmModelTrackerConfiguration.AGENTS.md` |
| `PsmWorkflowProcess.java` | One workflow run per tracked PSM model. → see `PsmWorkflowProcess.AGENTS.md` |
| `PsmWorkflowProcessConfiguration.java` | Metatype OCD for `PsmWorkflowProcess`; superset of tracker OCD adding `enableMetrics()`, `stringMaxLength()`, `ignoreAsm2Keycloak()`; `ignoreAsm2Query()` (default `true`, the stage is off in Karaf). See change: persisted-query-model. → see `PsmWorkflowProcessConfiguration.AGENTS.md` |
| `TransformationContextRegistrationService.java` | Service contract the workflow process depends on: `registerTransformationContext(TransformationContext, String sqlDialect)` and its `unregister` counterpart. The `sqlDialect` argument selects which RDBMS/Liquibase variant of the context gets published; implementations must accept the same dialect string on both calls or the unregister misses. |
