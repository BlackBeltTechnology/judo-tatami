# AGENTS.md — `hu.blackbelt.judo.tatami.workflow.maven.plugin`

Maven goals that drive the tatami transformation pipeline from a POM.

| File | Purpose |
|---|---|
| `DefaultWorkflowMojo.java` | Goal `default-workflow`. Preloads already-built pipeline artifacts (esm/psm/asm/measure/script/expression/keycloak/rdbms) into one `TransformationContext`, then runs the remaining `DefaultWorkflow` steps. → see `DefaultWorkflowMojo.AGENTS.md` Parameter `ignoreAsm2Query` (property `ignoreAsm2Query`, default `false`) on this and the two mojos below. See change: persisted-query-model. |
| `DialectParam.java` | Value holder for one entry of `DefaultWorkflowMojo`'s `<dialects>` map. Exports `getRdbms`/`setRdbms`, `getLiquibase`/`setLiquibase`, `getAsm2rdbmsTrace`/`setAsm2rdbmsTrace` — each a model URL string Maven injects by field name. Mojo loads the RDBMS model only when `rdbms` AND `asm2rdbmsTrace` are both set; `liquibase` loads independently. |
| `EsmDefaultWorkflowMojo.java` | Goal `esm-default-workflow`, phase `compile`; drives `EsmDefaultWorkflow` from `esmModelFile` or a reflective no-arg generator pair, installing `URLClassLoader` as thread context loader first. → see `EsmDefaultWorkflowMojo.AGENTS.md` |
| `PsmDefaultWorkflowMojo.java` | Goal `psm-default-workflow`, phase `compile`. Same shape as `EsmDefaultWorkflowMojo` but entry point is `PsmDefaultWorkflow`, so `esm2psm` is skipped entirely: input is `psmModelFile` or the reflective `psmGeneratorClassName`/`psmGeneratorMethodName` pair. Exposes no `ignoreEsm2Psm` parameter. Setup, execution and save failures each surface as a distinct `MojoFailureException` message. |
