# `EsmDefaultWorkflowMojo.java`

Goal `esm-default-workflow`, phase `compile`.

Drives `EsmDefaultWorkflow` from `esmModelFile`, or from a reflective no-arg call to `esmGeneratorMethodName` on a new `esmGeneratorClassName` instance — generator pair wins when both names non-empty, else `esmModelFile` must exist.

Installs `URLClassLoader` over project+plugin classpath as thread context loader first.

On `IllegalStateException` it still saves models, then rethrows.

Parameter `ignoreAsm2Query` (default `false`) forwarded to `DefaultWorkflowSetupParameters`. See change: persisted-query-model.
