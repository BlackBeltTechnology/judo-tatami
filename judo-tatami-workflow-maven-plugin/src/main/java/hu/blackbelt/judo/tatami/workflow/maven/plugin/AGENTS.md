# AGENTS.md — `hu.blackbelt.judo.tatami.workflow.maven.plugin`

Maven goals that drive the tatami transformation pipeline from a POM.

| File | Purpose |
|---|---|
| `DefaultWorkflowMojo.java` | Goal `default-workflow`. Preloads already-built pipeline artifacts (esm/psm/asm/measure/script/expression/keycloak/rdbms) into one `TransformationContext`, then runs the remaining `DefaultWorkflow` steps. → see `DefaultWorkflowMojo.AGENTS.md` |
| `DialectParam.java` | Value holder for one entry of `DefaultWorkflowMojo`'s `<dialects>` map. Exports `getRdbms`/`setRdbms`, `getLiquibase`/`setLiquibase`, `getAsm2rdbmsTrace`/`setAsm2rdbmsTrace` — each a model URL string Maven injects by field name. Mojo loads the RDBMS model only when `rdbms` AND `asm2rdbmsTrace` are both set; `liquibase` loads independently. |
| `EsmDefaultWorkflowMojo.java` | Goal `esm-default-workflow`, phase `compile`. Drives `EsmDefaultWorkflow` from `esmModelFile`, or from a reflective no-arg call to `esmGeneratorMethodName` on a new `esmGeneratorClassName` instance — generator pair wins when both names non-empty, else `esmModelFile` must exist. Installs `URLClassLoader` over project+plugin classpath as thread context loader first. On `IllegalStateException` it still saves models, then rethrows. |
| `PsmDefaultWorkflowMojo.java` | Goal `psm-default-workflow`, phase `compile`. Same shape as `EsmDefaultWorkflowMojo` but entry point is `PsmDefaultWorkflow`, so `esm2psm` is skipped entirely: input is `psmModelFile` or the reflective `psmGeneratorClassName`/`psmGeneratorMethodName` pair. Exposes no `ignoreEsm2Psm` parameter. Setup, execution and save failures each surface as a distinct `MojoFailureException` message. |
